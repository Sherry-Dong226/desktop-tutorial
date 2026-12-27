package com.maison.dining.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.BuildConfig
import com.maison.dining.data.ApiConfig
import com.maison.dining.data.SettingsKeys
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.OutlineButton
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.rememberAiClient
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonError
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import com.maison.dining.ui.theme.MaisonSuccess
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val repository = rememberRepository()
    val aiClient = rememberAiClient()
    val settings by repository.settings.collectAsStateWithLifecycle(emptyList())
    val logs by repository.aiLogs.collectAsStateWithLifecycle(emptyList())
    val dishes by repository.dishes.collectAsStateWithLifecycle(emptyList())
    val orders by repository.allOrders.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()

    val savedConfig = remember(settings) {
        fun value(key: String, fallback: String): String =
            settings.firstOrNull { it.key == key }?.value?.ifBlank { fallback } ?: fallback
        ApiConfig(
            baseUrl = value(SettingsKeys.AI_BASE_URL, SettingsKeys.DEFAULT_BASE_URL),
            apiKey = settings.firstOrNull { it.key == SettingsKeys.AI_API_KEY }?.value.orEmpty(),
            model = value(SettingsKeys.AI_MODEL, SettingsKeys.DEFAULT_MODEL)
        )
    }

    var baseUrl by remember(savedConfig.baseUrl) { mutableStateOf(savedConfig.baseUrl) }
    var apiKey by remember(savedConfig.apiKey) { mutableStateOf(savedConfig.apiKey) }
    var model by remember(savedConfig.model) { mutableStateOf(savedConfig.model) }
    var showKey by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageOk by remember { mutableStateOf(true) }
    var confirmClearLogs by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 30.dp)
    ) {
        item { MaisonTopBar(title = "设置", subtitle = "SETTINGS", onBack = onBack) }

        item {
            MaisonCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column {
                    SectionHeader(title = "AI 服务", eyebrow = "DEEPSEEK / OPENAI 兼容")

                    Spacer(Modifier.height(14.dp))
                    SettingField(
                        label = "接口地址 Base URL",
                        value = baseUrl,
                        placeholder = SettingsKeys.DEFAULT_BASE_URL
                    ) { baseUrl = it.trim() }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it.trim() },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("API Key", color = MaisonMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (showKey) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showKey) "隐藏" else "显示",
                                    tint = MaisonMuted
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaisonGold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                            cursorColor = MaisonGold
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    Spacer(Modifier.height(10.dp))
                    SettingField(
                        label = "模型名",
                        value = model,
                        placeholder = SettingsKeys.DEFAULT_MODEL
                    ) { model = it.trim() }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "默认对接 DeepSeek：https://api.deepseek.com/v1 ，模型 deepseek-chat；也支持其他 OpenAI 兼容服务。Key 只保存在本机。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonMuted
                    )

                    message?.let { text ->
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    (if (messageOk) MaisonSuccess else MaisonError).copy(alpha = 0.10f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (messageOk) MaisonSuccess else MaisonError
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldButton(
                            text = "保存配置",
                            onClick = {
                                scope.launch {
                                    repository.saveApiConfig(ApiConfig(baseUrl, apiKey, model))
                                    messageOk = true
                                    message = "已保存，回到 AI 侍酒师即可生成方案。"
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OutlineButton(
                            text = if (testing) "测试中…" else "测试连接",
                            onClick = {
                                if (testing) return@OutlineButton
                                testing = true
                                message = null
                                scope.launch {
                                    val config = ApiConfig(baseUrl, apiKey, model)
                                    repository.saveApiConfig(config)
                                    val result = aiClient.testConnection(config)
                                    testing = false
                                    result.onSuccess {
                                        messageOk = true
                                        message = it
                                    }.onFailure {
                                        messageOk = false
                                        message = it.message ?: "连接失败"
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !testing
                        )
                    }
                }
            }
        }

        item {
            MaisonCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Column {
                    SectionHeader(title = "本地数据", eyebrow = "STORAGE")
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "菜品 ${dishes.size} 道 · 订单 ${orders.size} 条 · AI 记录 ${logs.size} 条",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "全部保存于本机 Room（SQLite），关闭应用再打开仍然存在。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonMuted
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlineButton(
                            text = "清空 AI 记录",
                            onClick = { confirmClearLogs = true },
                            modifier = Modifier.weight(1f)
                        )
                        OutlineButton(
                            text = "重置示例数据",
                            onClick = { confirmReset = true },
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item {
            MaisonCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column {
                    SectionHeader(title = "关于", eyebrow = "ABOUT")
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "MAISON 私宴 · v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "原生 Android（Kotlin + Jetpack Compose + Room）。AI 侍酒师基于 DeepSeek 对话接口，返回结构化套餐，价格由本机菜单计算。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "隐私：AI 请求只包含人数、预算、口味、忌口与在售菜单，不发送姓名、手机号与订单记录；API Key 仅存本机。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonMuted
                    )
                }
            }
        }
    }

    if (confirmClearLogs) {
        AlertDialog(
            onDismissRequest = { confirmClearLogs = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("清空 AI 记录？", color = MaterialTheme.colorScheme.onBackground) },
            text = { Text("只删除调用日志，不影响订单与菜品。", color = MaisonMuted) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearLogs = false
                    scope.launch {
                        repository.clearAiLogs()
                        message = "AI 记录已清空"
                        messageOk = true
                    }
                }) { Text("清空", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearLogs = false }) { Text("取消", color = MaisonMuted) }
            }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("重置为示例数据？", color = MaterialTheme.colorScheme.onBackground) },
            text = {
                Text(
                    "会清空购物车、订单、订座与 AI 记录，并把菜品与会员恢复为初始示例。操作不可撤销。",
                    color = MaisonMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    scope.launch {
                        repository.resetDemoData()
                        messageOk = true
                        message = "已重置为示例数据"
                    }
                }) { Text("确认重置", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("取消", color = MaisonMuted) }
            }
        )
    }
}

@Composable
private fun SettingField(
    label: String,
    value: String,
    placeholder: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, color = MaisonMuted) },
        placeholder = {
            Text(placeholder, color = MaisonMuted.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaisonGold,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
            cursorColor = MaisonGold
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
    )
}
