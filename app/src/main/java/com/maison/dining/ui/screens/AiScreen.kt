package com.maison.dining.ui.screens

import androidx.compose.ui.unit.sp
import com.maison.dining.ui.vm.QaMessage
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.ui.ChoiceChip
import com.maison.dining.ui.ErrorCard
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.OutlineButton
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.SmallTag
import com.maison.dining.ui.StepButton
import com.maison.dining.ui.appViewModel
import com.maison.dining.ui.formatTime
import com.maison.dining.ui.money
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import com.maison.dining.ui.theme.MaisonSuccess
import com.maison.dining.ui.vm.AiViewModel
import kotlinx.coroutines.launch

private val budgets = listOf(300, 600, 1000, 1500)
private val occasions = listOf("约会", "商务", "家庭", "独享")
private val tasteOptions = listOf("清爽", "浓郁", "海鲜", "牛排", "素食", "小酌")

@Composable
fun AiScreen(onOpenSettings: () -> Unit, onGoCart: () -> Unit) {
    val viewModel: AiViewModel = appViewModel { AiViewModel(it.repository, it.aiClient) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { viewModel.refreshConfig() }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(bottom = 30.dp)
        ) {
            item {
                MaisonTopBar(
                    title = "AI 侍酒师",
                    subtitle = "SOMMELIER AI",
                    actions = {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable { onOpenSettings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "AI 设置",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }

            item {
                Text(
                    text = "说出这顿饭的条件，我会从当季菜单里挑出一整套搭配，并给出每一道菜的理由。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaisonMuted,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(16.dp))
            }

            if (state.missingKey) {
                item {
                    MaisonCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaisonGold.copy(alpha = 0.45f))
                    ) {
                        Column {
                            Text(
                                text = "还没有配置 AI 服务",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "到设置里填入 DeepSeek（或其他 OpenAI 兼容服务）的 API Key，回来就能生成方案。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaisonMuted
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlineButton(text = "去设置", onClick = onOpenSettings)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            item {
                MaisonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column {
                        SectionHeader(title = "告诉我这顿饭", eyebrow = "BRIEF")

                        Spacer(Modifier.height(16.dp))
                        Text("用餐人数", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StepButton("−", state.guests > 1, onClick = { viewModel.setGuests(state.guests - 1) })
                            Text(
                                text = "${state.guests} 人",
                                modifier = Modifier.width(64.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground,
                                style = MaterialTheme.typography.titleMedium
                            )
                            StepButton("+", state.guests < 12, { viewModel.setGuests(state.guests + 1) }, filled = true)
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("人均预算", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            budgets.forEach { value ->
                                ChoiceChip("¥$value", state.budget == value) {
                                    viewModel.setBudget(value)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("场合", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            occasions.forEach { value ->
                                ChoiceChip(value, state.occasion == value) {
                                    viewModel.setOccasion(value)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("口味偏好（可多选）", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tasteOptions.take(3).forEach { value ->
                                ChoiceChip(value, value in state.tastes) { viewModel.toggleTaste(value) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tasteOptions.drop(3).forEach { value ->
                                ChoiceChip(value, value in state.tastes) { viewModel.toggleTaste(value) }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("忌口 / 不吃", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = state.avoid,
                            onValueChange = viewModel::setAvoid,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    "例如：不吃生食、对坚果过敏",
                                    color = MaisonMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaisonGold.copy(alpha = 0.6f),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                                cursorColor = MaisonGold
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                        )

                        Spacer(Modifier.height(18.dp))
                        GoldButton(
                            text = if (state.loading) "侍酒师正在搭配…" else "生成一桌菜单",
                            onClick = { viewModel.generate() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.missingKey,
                            loading = state.loading
                        )
                    }
                }
            }

            if (state.error != null && !state.missingKey) {
                item {
                    Spacer(Modifier.height(14.dp))
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ErrorCard(
                            message = state.error!!,
                            onRetry = { viewModel.generate() }
                        )
                    }
                }
            }

            state.plan?.let { plan ->
                item {
                    Spacer(Modifier.height(18.dp))
                    Row(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader(
                            title = "为你搭配的方案",
                            eyebrow = "PROPOSAL",
                            trailing = { SmallTag("AI 生成", MaisonGold) }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                item {
                    MaisonCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaisonGold.copy(alpha = 0.45f))
                    ) {
                        Column {
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = plan.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaisonMuted
                            )
                            Spacer(Modifier.height(14.dp))

                            plan.courses.forEach { course ->
                                Row(
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = course.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = course.reason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaisonMuted
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = money(course.price),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaisonGold
                                    )
                                }
                            }

                            plan.wine?.let { wine ->
                                Row(
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = wine.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            SmallTag("配饮", MaisonGold)
                                        }
                                        if (plan.pairing.isNotBlank()) {
                                            Text(
                                                text = plan.pairing,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaisonMuted
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = money(wine.price),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaisonGold
                                    )
                                }
                            }

                            if (plan.tips.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "上菜建议 · ${plan.tips}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaisonMuted
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "合计",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = money(plan.total),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaisonGold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "价格由本机菜单计算，AI 只负责挑选与解释。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaisonMuted
                            )

                            Spacer(Modifier.height(14.dp))
                            GoldButton(
                                text = "加入购物车",
                                onClick = {
                                    viewModel.addPlanToCart {
                                        scope.launch {
                                            snackbar.showSnackbar("已把套餐加入购物车")
                                            onGoCart()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(14.dp))
                    MaisonCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column {
                            Text(
                                text = "想调整？",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = state.refine,
                                onValueChange = viewModel::setRefine,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        "例如：换成更清淡的、去掉酒精、加一道甜品",
                                        color = MaisonMuted,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaisonGold.copy(alpha = 0.6f),
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    cursorColor = MaisonGold
                                )
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlineButton(
                                text = if (state.loading) "调整中…" else "按这个要求再调一版",
                                onClick = {
                                    if (state.refine.isBlank()) {
                                        scope.launch { snackbar.showSnackbar("先写一句想怎么调整") }
                                    } else {
                                        viewModel.generate(state.refine)
                                    }
                                },
                                enabled = !state.loading,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(18.dp))
                MaisonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column {
                        Text(
                            text = "向侍酒师提问",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "关于菜品、酒水、搭配、忌口、上菜顺序……有任何想咨询的问题，都可以直接问我。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaisonMuted,
                            lineHeight = 18.sp
                        )
                        if (state.qaMessages.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            state.qaMessages.takeLast(6).forEach { message ->
                                QaBubble(message)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.qaInput,
                            onValueChange = viewModel::setQaInput,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    "例如：生蚝和龙虾点哪个更合适？不吃生食该怎么点？",
                                    color = MaisonMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaisonGold.copy(alpha = 0.6f),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                                cursorColor = MaisonGold
                            )
                        )
                        Spacer(Modifier.height(10.dp))
                        GoldButton(
                            text = "发送问题",
                            onClick = { viewModel.askQuestion() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = state.qaInput.isNotBlank() && !state.qaLoading,
                            loading = state.qaLoading
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
                Row(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "AI 记录", eyebrow = "HISTORY")
                }
                Spacer(Modifier.height(10.dp))
            }

            if (state.logs.isEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = MaisonMuted)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "还没有调用记录，生成一次方案后会出现在这里。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaisonMuted
                        )
                    }
                }
            } else {
                items(state.logs.take(10), key = { it.id }) { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (log.success) MaisonSuccess else MaterialTheme.colorScheme.error)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.requestSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (log.success) {
                                    "${log.model} · ${log.latencyMs} ms"
                                } else {
                                    "${log.model} · ${log.error}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaisonMuted
                            )
                        }
                        Text(
                            text = formatTime(log.createdAt).takeLast(5),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaisonMuted
                        )
                    }
                }
            }

            item {
                Text(
                    text = "AI 只会从门店在售菜单中挑选；调用失败时可重试，或直接手动点餐。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
                )
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) { data ->
            Snackbar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) { Text(data.visuals.message) }
        }
    }
}

/* ------------------------- 自由问答气泡 ------------------------- */

@Composable
private fun QaBubble(message: QaMessage) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = "你：" + message.question,
            style = MaterialTheme.typography.bodySmall,
            color = MaisonGold
        )
        Spacer(Modifier.height(3.dp))
        when {
            message.error != null -> Text(
                text = message.error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )

            message.answer != null -> Text(
                text = message.answer,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                lineHeight = 21.sp
            )

            else -> Text(
                text = "侍酒师正在思考…",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
        }
    }
}
