package com.maison.dining.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maison.dining.data.AiBrief
import com.maison.dining.data.AiClient
import com.maison.dining.data.AiErrorType
import com.maison.dining.data.AiLog
import com.maison.dining.data.AiPlan
import com.maison.dining.data.AiResult
import com.maison.dining.data.ApiConfig
import com.maison.dining.data.MaisonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QaMessage(
    val question: String,
    val answer: String? = null,
    val error: String? = null
)

data class AiUiState(
    val guests: Int = 2,
    val budget: Int = 600,
    val occasion: String = "约会",
    val tastes: Set<String> = setOf("海鲜"),
    val avoid: String = "",
    val loading: Boolean = false,
    val plan: AiPlan? = null,
    val error: String? = null,
    val missingKey: Boolean = false,
    val refine: String = "",
    val lastBrief: AiBrief? = null,
    val logs: List<AiLog> = emptyList(),
    val qaInput: String = "",
    val qaMessages: List<QaMessage> = emptyList(),
    val qaLoading: Boolean = false
)

class AiViewModel(
    private val repository: MaisonRepository,
    private val aiClient: AiClient
) : ViewModel() {

    private val _state = MutableStateFlow(AiUiState())
    val state = _state.asStateFlow()

    private var config = ApiConfig()

    init {
        refreshConfig()
        viewModelScope.launch {
            repository.aiLogs.collect { logs ->
                _state.update { it.copy(logs = logs) }
            }
        }
    }

    fun refreshConfig() {
        viewModelScope.launch {
            config = repository.apiConfig()
            _state.update { it.copy(missingKey = config.apiKey.isBlank()) }
        }
    }

    fun setGuests(value: Int) {
        _state.update { it.copy(guests = value.coerceIn(1, 12)) }
    }

    fun setBudget(value: Int) {
        _state.update { it.copy(budget = value) }
    }

    fun setOccasion(value: String) {
        _state.update { it.copy(occasion = value) }
    }

    fun toggleTaste(value: String) {
        _state.update { current ->
            val next = current.tastes.toMutableSet()
            if (!next.add(value)) next.remove(value)
            current.copy(tastes = next)
        }
    }

    fun setAvoid(value: String) {
        _state.update { it.copy(avoid = value.take(60)) }
    }

    fun setRefine(value: String) {
        _state.update { it.copy(refine = value.take(60)) }
    }

    fun clearPlan() {
        _state.update { it.copy(plan = null, error = null) }
    }

    /** refine 不为空时，表示在上一版方案上继续调整（多轮上下文） */
    fun generate(refine: String? = null) {
        if (_state.value.loading) return
        val current = _state.value
        val brief = AiBrief(
            guests = current.guests,
            budgetPerPerson = current.budget,
            occasion = current.occasion,
            tastes = current.tastes.toList(),
            avoid = current.avoid,
            refine = refine.orEmpty()
        )
        val previous = if (refine.isNullOrBlank()) null else current.plan

        _state.update { it.copy(loading = true, error = null, refine = refine.orEmpty()) }

        viewModelScope.launch {
            config = repository.apiConfig()
            if (config.apiKey.isBlank()) {
                _state.update {
                    it.copy(
                        loading = false,
                        missingKey = true,
                        error = "还没有配置 AI 密钥，请到「设置 → AI 服务」填入 API Key。"
                    )
                }
                return@launch
            }

            val dishes = repository.availableDishList().filter { !it.soldOut }
            val result = aiClient.planMenu(config, brief, dishes, previous)

            when (result) {
                is AiResult.Success -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            missingKey = false,
                            error = null,
                            plan = result.plan,
                            lastBrief = brief
                        )
                    }
                    repository.logAi(
                        AiLog(
                            createdAt = System.currentTimeMillis(),
                            model = config.model,
                            requestSummary = summary(brief),
                            responseJson = result.plan.rawJson,
                            success = true,
                            latencyMs = result.latencyMs,
                            error = ""
                        )
                    )
                }

                is AiResult.Failure -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            missingKey = result.type == AiErrorType.MISSING_KEY,
                            error = result.message
                        )
                    }
                    repository.logAi(
                        AiLog(
                            createdAt = System.currentTimeMillis(),
                            model = config.model,
                            requestSummary = summary(brief),
                            responseJson = result.raw,
                            success = false,
                            latencyMs = result.latencyMs,
                            error = result.message
                        )
                    )
                }
            }
        }
    }

    fun setQaInput(value: String) {
        _state.update { it.copy(qaInput = value.take(120)) }
    }

    /** 自由提问：顾客问什么答什么，上下文保留最近 6 轮。 */
    fun askQuestion() {
        val current = _state.value
        val question = current.qaInput.trim()
        if (question.isEmpty() || current.qaLoading) return

        _state.update {
            it.copy(
                qaInput = "",
                qaLoading = true,
                qaMessages = it.qaMessages + QaMessage(question = question)
            )
        }

        viewModelScope.launch {
            config = repository.apiConfig()
            if (config.apiKey.isBlank()) {
                _state.update { it.copy(qaLoading = false, missingKey = true) }
                finishQa(question, error = "还没有配置 AI 密钥，请到「设置 → AI 服务」填入 API Key。")
                return@launch
            }
            val dishes = repository.availableDishList()
            val history = _state.value.qaMessages
                .filter { it.answer != null }
                .map { it.question to it.answer!! }
            aiClient.ask(config, question, history, dishes)
                .onSuccess { finishQa(question, answer = it) }
                .onFailure { finishQa(question, error = it.message ?: "回答失败，请重试") }
        }
    }

    private fun finishQa(question: String, answer: String? = null, error: String? = null) {
        _state.update { state ->
            val list = state.qaMessages.toMutableList()
            val index = list.indexOfLast { it.question == question }
            if (index >= 0) list[index] = list[index].copy(answer = answer, error = error)
            state.copy(qaMessages = list, qaLoading = false)
        }
    }

    fun addPlanToCart(onDone: () -> Unit) {
        val plan = _state.value.plan ?: return
        viewModelScope.launch {
            repository.clearCart()
            plan.courses.forEach { repository.addToCart(it.dishId, 1) }
            plan.wine?.let { repository.addToCart(it.dishId, 1) }
            repository.setPendingOrderSource(com.maison.dining.data.SettingsKeys.SOURCE_AI)
            onDone()
        }
    }

    private fun summary(brief: AiBrief): String {
        return "${brief.guests}人 · 人均¥${brief.budgetPerPerson} · ${brief.occasion} · " +
            (brief.tastes.joinToString("、").ifBlank { "无偏好" }) +
            (if (brief.avoid.isBlank()) "" else " · 忌口：${brief.avoid}") +
            (if (brief.refine.isBlank()) "" else " · 调整：${brief.refine}")
    }
}
