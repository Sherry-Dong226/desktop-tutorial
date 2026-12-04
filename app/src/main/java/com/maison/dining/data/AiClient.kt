package com.maison.dining.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/* ---------------- 对外模型 ---------------- */

data class ApiConfig(
    val baseUrl: String = SettingsKeys.DEFAULT_BASE_URL,
    val apiKey: String = "",
    val model: String = SettingsKeys.DEFAULT_MODEL
)

data class AiBrief(
    val guests: Int,
    val budgetPerPerson: Int,
    val occasion: String,
    val tastes: List<String>,
    val avoid: String,
    val refine: String = ""
)

data class AiCourse(
    val dishId: String,
    val name: String,
    val price: Int,
    val reason: String
)

data class AiPlan(
    val title: String,
    val summary: String,
    val courses: List<AiCourse>,
    val wine: AiCourse?,
    val pairing: String,
    val tips: String,
    val total: Int,
    val rawJson: String
)

enum class AiErrorType { MISSING_KEY, NETWORK, AUTH, SERVER, PARSE, EMPTY }

sealed class AiResult {
    data class Success(val plan: AiPlan, val latencyMs: Long) : AiResult()
    data class Failure(
        val type: AiErrorType,
        val message: String,
        val latencyMs: Long,
        val raw: String = ""
    ) : AiResult()
}

/**
 * 经营简报：模型读本机数据后给出的结构化结论。
 * 图表用本地数据绘制，模型只负责"解读 + 建议"。
 */
data class BusinessBrief(
    val headline: String,
    val trend: String,
    val highlights: List<String>,
    val actions: List<String>
) {
    val isEmpty: Boolean
        get() = headline.isBlank() && trend.isBlank() && highlights.isEmpty() && actions.isEmpty()
}

/* ---------------- 客户端 ---------------- */

class AiClient(
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun planMenu(
        config: ApiConfig,
        brief: AiBrief,
        dishes: List<Dish>,
        previous: AiPlan? = null
    ): AiResult = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        if (config.apiKey.isBlank()) {
            return@withContext AiResult.Failure(
                AiErrorType.MISSING_KEY,
                "还没有配置 AI 密钥。请到「设置 → AI 服务」填入 DeepSeek API Key 后再试。",
                0
            )
        }

        val available = dishes.filter { it.available }
        if (available.isEmpty()) {
            return@withContext AiResult.Failure(AiErrorType.EMPTY, "菜单里还没有在售菜品，无法生成方案。", 0)
        }

        var lastRaw = ""
        // 第一次正常请求；解析失败时再补一次「纠正提示」
        repeat(2) { attempt ->
            val messages = buildMessages(brief, available, previous, corrective = attempt > 0)
            val outcome = requestCompletion(config, messages, maxTokens = 900)
            val latency = System.currentTimeMillis() - started

            when (outcome) {
                is HttpOutcome.Error -> return@withContext AiResult.Failure(
                    outcome.type, outcome.message, latency, outcome.raw
                )

                is HttpOutcome.Ok -> {
                    lastRaw = outcome.content
                    val parsed = parsePlan(outcome.content, available)
                    if (parsed != null) {
                        return@withContext AiResult.Success(parsed, latency)
                    }
                }
            }
        }

        AiResult.Failure(
            AiErrorType.PARSE,
            "AI 返回的内容不是有效的菜单方案，请重试一次。",
            System.currentTimeMillis() - started,
            lastRaw
        )
    }

    suspend fun testConnection(config: ApiConfig): Result<String> = withContext(Dispatchers.IO) {
        if (config.apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("请先填写 API Key"))
        }
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", "你是连接测试助手。"))
            .put(JSONObject().put("role", "user").put("content", "只回复两个字：正常"))

        when (
            val outcome = requestCompletion(
                config,
                messages,
                maxTokens = 16,
                temperature = 0.0,
                jsonMode = false
            )
        ) {
            is HttpOutcome.Error -> Result.failure(IllegalStateException(outcome.message))
            is HttpOutcome.Ok -> Result.success(
                "连接成功 · ${config.model} · ${outcome.content.trim().take(12)}"
            )
        }
    }

    /**
     * 经营简报：把本机近 7 天的经营数据交给模型，让它给 3 条可执行的建议。
     * 纯文本输出，不走 JSON 模式。
     */
    /**
     * 经营简报：把本机经营数据交给模型，让它按固定 JSON 结构输出
     * 「一句话结论 + 趋势解读 + 3 条发现 + 3 条动作」。
     * 图表（折线/柱状）由界面用本地数据绘制，模型负责解读。
     */
    suspend fun businessBrief(config: ApiConfig, stats: String): Result<BusinessBrief> =
        withContext(Dispatchers.IO) {
            if (config.apiKey.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("还没有配置 AI 密钥。请到「设置 → AI 服务」填入 DeepSeek API Key 后再试。")
                )
            }
            val messages = JSONArray()
                .put(
                    JSONObject().put("role", "system").put(
                        "content",
                        """
                        你是 MAISON 法式餐厅的运营顾问，服务对象是店长。
                        根据给出的经营数据，输出 json（不要 Markdown、不要多余文字），结构：
                        {"headline":"一句话结论(≤24字)","trend":"近 7 天趋势解读(≤90字，要具体到数字与变化方向)","highlights":["发现1","发现2","发现3"],"actions":["动作1","动作2","动作3"]}
                        要求：
                        1. highlights 每条 ≤40 字，必须引用数据里的具体数字（营业额、订单数、销量、评分等）；
                        2. actions 每条 ≤36 字，必须是可执行的具体动作（改菜单/定价/排班/推广），不要空话；
                        3. trend 要说清"哪几天高、哪几天低、为什么可能、下一步看什么"；
                        4. 数据没有提供的信息不要编造。
                        """.trimIndent()
                    )
                )
                .put(JSONObject().put("role", "user").put("content", stats))

            when (
                val outcome = requestCompletion(
                    config,
                    messages,
                    maxTokens = 700,
                    temperature = 0.5,
                    jsonMode = true
                )
            ) {
                is HttpOutcome.Error -> Result.failure(IllegalStateException(outcome.message))
                is HttpOutcome.Ok -> Result.success(parseBrief(outcome.content))
            }
        }

    /** 解析简报 JSON；解析失败时把原文放进 headline，保证界面上仍有内容。 */
    private fun parseBrief(content: String): BusinessBrief {
        val jsonText = extractJson(content)
        val parsed = if (jsonText != null) runCatching { JSONObject(jsonText) }.getOrNull() else null
        if (parsed == null) {
            return BusinessBrief(
                headline = "模型返回的内容无法解析",
                trend = content.trim().take(400),
                highlights = emptyList(),
                actions = emptyList()
            )
        }
        val root = parsed

        fun listOf(key: String): List<String> {
            val arr = root.optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { i ->
                arr.optString(i).trim().ifBlank { null }
            }.take(6)
        }

        return BusinessBrief(
            headline = root.optString("headline").trim(),
            trend = root.optString("trend").trim(),
            highlights = listOf("highlights"),
            actions = listOf("actions")
        )
    }

    /**
     * 自由问答：顾客可以问任何关于菜品、酒水、搭配、忌口的问题。
     * 纯文本回答，走非 JSON 模式；菜单事实由本地传入，模型只负责解释与建议。
     */
    suspend fun ask(
        config: ApiConfig,
        question: String,
        history: List<Pair<String, String>>,
        dishes: List<Dish>
    ): Result<String> = withContext(Dispatchers.IO) {
        if (config.apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("还没有配置 AI 密钥。请到「设置 → AI 服务」填入 DeepSeek API Key 后再试。")
            )
        }

        val menu = dishes.joinToString("\n") { dish ->
            "- ${dish.name}（${dish.nameEn}）｜${Categories.label(dish.category)}｜¥${dish.price}｜" +
                "标签：${dish.tagList.joinToString("、").ifBlank { "无" }}｜${dish.description}"
        }

        val system = """
            你是 MAISON 法式餐厅的驻店侍酒师，语气专业、简短、友好。
            顾客会问你关于菜单、酒水、搭配、忌口、上菜顺序、用餐礼仪的各种问题，请直接回答。
            规则：
            1. 只能依据【本店菜单】里的事实回答，菜单上没有的菜不要编造；不确定就说"建议到店和厨师确认"；
            2. 涉及忌口、过敏、酒精、咖啡因时，要给明确提醒；
            3. 中文回答，2–4 句，不要长篇大论，不要用 Markdown。

            【本店菜单】
            $menu
        """.trimIndent()

        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", system))
        history.takeLast(6).forEach { (q, a) ->
            messages.put(JSONObject().put("role", "user").put("content", q))
            messages.put(JSONObject().put("role", "assistant").put("content", a))
        }
        messages.put(JSONObject().put("role", "user").put("content", question))

        when (
            val outcome = requestCompletion(
                config,
                messages,
                maxTokens = 500,
                temperature = 0.7,
                jsonMode = false
            )
        ) {
            is HttpOutcome.Error -> Result.failure(IllegalStateException(outcome.message))
            is HttpOutcome.Ok -> Result.success(outcome.content.trim())
        }
    }

    /* ---------------- 内部实现 ---------------- */

    private sealed class HttpOutcome {
        data class Ok(val content: String) : HttpOutcome()
        data class Error(
            val type: AiErrorType,
            val message: String,
            val raw: String = ""
        ) : HttpOutcome()
    }

    private fun requestCompletion(
        config: ApiConfig,
        messages: JSONArray,
        maxTokens: Int,
        temperature: Double = 0.7,
        jsonMode: Boolean = true
    ): HttpOutcome {
        val url = config.baseUrl.trimEnd('/') + "/chat/completions"
        val payload = JSONObject().apply {
            put("model", config.model)
            put("messages", messages)
            put("temperature", temperature)
            put("max_tokens", maxTokens)
            // 只有生成套餐时才要求 JSON 输出：DeepSeek 在 json_object 模式下
            // 要求提示词里出现 "json"，探活请求没有该词，带上就会 400。
            if (jsonMode) {
                put("response_format", JSONObject().put("type", "json_object"))
            }
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer ${config.apiKey}")
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()

        return try {
            http.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val type = when (response.code) {
                        401, 403 -> AiErrorType.AUTH
                        else -> AiErrorType.SERVER
                    }
                    val message = when (response.code) {
                        401, 403 -> "API Key 无效或已过期，请到「设置」重新填写。"
                        429 -> "AI 请求过于频繁，请稍后再试。"
                        in 500..599 -> "AI 服务暂时不可用（HTTP ${response.code}），请稍后重试。"
                        else -> "请求失败（HTTP ${response.code}），请检查接口地址与模型名。"
                    }
                    return HttpOutcome.Error(type, message, body.take(500))
                }

                val content = runCatching {
                    JSONObject(body)
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                }.getOrNull()

                if (content.isNullOrBlank()) {
                    HttpOutcome.Error(AiErrorType.PARSE, "AI 返回为空，请重试。", body.take(500))
                } else {
                    HttpOutcome.Ok(content)
                }
            }
        } catch (error: IOException) {
            HttpOutcome.Error(
                AiErrorType.NETWORK,
                "网络连接失败，请检查网络或接口地址后重试。",
                error.message.orEmpty()
            )
        } catch (error: Exception) {
            HttpOutcome.Error(
                AiErrorType.SERVER,
                "调用 AI 时出现异常：${error.message ?: "未知错误"}",
                ""
            )
        }
    }

    private fun buildMessages(
        brief: AiBrief,
        dishes: List<Dish>,
        previous: AiPlan?,
        corrective: Boolean
    ): JSONArray {
        val system = """
            你是 MAISON 法式餐厅的驻店侍酒师兼菜单策划，擅长根据客人的预算、口味与忌口搭配整套菜单。
            规则：
            1. 只能从【菜单】里选择菜品，dishId 必须与菜单完全一致，禁止编造；
            2. 一套方案 3-6 道菜，至少覆盖 2 个分类（前菜/主菜/牛排/甜品/饮品）；
            3. 客人有忌口时必须避开对应标签（含海鲜、含酒精、奶制品、素食需求等）；
            4. 饮品最多 1 杯，可以不选，wineId 用空字符串表示；
            5. 只输出 json，不要 Markdown，不要解释。
            json 结构：
            {"title":"方案名(≤12字)","summary":"一句话说明(≤50字)","courses":[{"dishId":"s1","reason":"推荐理由(≤30字)"}],"wineId":"w1","pairing":"配酒或配饮建议(≤40字)","tips":"上菜顺序或提醒(≤40字)"}
        """.trimIndent()

        val menu = JSONArray()
        dishes.forEach { dish ->
            menu.put(
                JSONObject().apply {
                    put("id", dish.id)
                    put("name", dish.name)
                    put("category", Categories.label(dish.category))
                    put("price", dish.price)
                    put("tags", JSONArray(dish.tagList))
                }
            )
        }

        val userText = buildString {
            appendLine("用餐人数：${brief.guests} 人")
            appendLine("人均预算：${brief.budgetPerPerson} 元")
            appendLine("场合：${brief.occasion}")
            appendLine("口味偏好：${if (brief.tastes.isEmpty()) "无特别偏好" else brief.tastes.joinToString("、")}")
            appendLine("忌口/不吃：${brief.avoid.ifBlank { "无" }}")
            if (previous != null && brief.refine.isNotBlank()) {
                appendLine("上一版方案：${previous.courses.joinToString("、") { it.name }}")
                appendLine("本轮调整要求：${brief.refine}")
            }
            appendLine("菜单（只能使用这些 id）：")
            append(menu.toString())
        }

        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", system))
            .put(JSONObject().put("role", "user").put("content", userText))

        if (corrective) {
            messages.put(
                JSONObject().put("role", "user").put(
                    "content",
                    "你上一次的输出无法解析，或者包含菜单里不存在的 dishId。请严格按结构只输出 JSON，dishId 必须来自菜单。"
                )
            )
        }
        return messages
    }

    private fun parsePlan(content: String, dishes: List<Dish>): AiPlan? {
        val jsonText = extractJson(content) ?: return null
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null

        val dishMap = dishes.associateBy { it.id }
        val courseArray = root.optJSONArray("courses") ?: return null
        val courses = mutableListOf<AiCourse>()
        val seen = mutableSetOf<String>()

        for (index in 0 until courseArray.length()) {
            val item = courseArray.optJSONObject(index) ?: continue
            val id = item.optString("dishId").trim()
            val dish = dishMap[id] ?: continue
            if (!seen.add(id)) continue
            courses.add(
                AiCourse(
                    dishId = dish.id,
                    name = dish.name,
                    price = dish.price,
                    reason = item.optString("reason").trim().ifBlank { "侍酒师推荐" }
                )
            )
        }
        if (courses.isEmpty()) return null

        val wineId = root.optString("wineId").trim()
        val wineDish = dishMap[wineId]?.takeIf { it.category == Categories.DRINK }
        val wine = wineDish?.let {
            AiCourse(it.id, it.name, it.price, "配饮推荐")
        }

        val total = courses.sumOf { it.price } + (wine?.price ?: 0)

        return AiPlan(
            title = root.optString("title").trim().ifBlank { "主厨为你搭配的套餐" },
            summary = root.optString("summary").trim().ifBlank { "根据你的偏好与预算挑选的一套菜单。" },
            courses = courses,
            wine = wine,
            pairing = root.optString("pairing").trim(),
            tips = root.optString("tips").trim(),
            total = total,
            rawJson = content
        )
    }

    private fun extractJson(content: String): String? {
        var text = content.trim()
        if (text.startsWith("```")) {
            text = text.removePrefix("```json").removePrefix("```").trim()
            if (text.endsWith("```")) text = text.dropLast(3).trim()
        }
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        return text.substring(start, end + 1)
    }
}
