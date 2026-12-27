package com.maison.dining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maison.dining.BuildConfig
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlinx.coroutines.launch

/**
 * 本机账号登录 / 注册页。
 * 账号与密码只保存在本机 Room 数据库；每个人用手机号 + 密码登录自己的账号，
 * 各自看到自己的订单、积分、优惠券、订座与购物车。
 */
@Composable
fun LoginScreen() {
    val repository = rememberRepository()
    val scope = rememberCoroutineScope()
    var register by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun submit() {
        if (loading) return
        error = null
        if (register && password != confirm) {
            error = "两次输入的密码不一致"
            return
        }
        loading = true
        scope.launch {
            val result = if (register) {
                repository.register(name, phone, password)
            } else {
                repository.login(phone, password)
            }
            result.onFailure {
                error = it.message ?: "操作失败，请重试"
                loading = false
            }
            result.onSuccess { loading = false }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 34.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaisonGold.copy(alpha = 0.7f), CircleShape)
                            .background(MaisonGold.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "M",
                            fontFamily = FontFamily.Serif,
                            fontSize = 28.sp,
                            color = MaisonGold
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "MAISON 私宴",
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 6.sp,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "法式餐厅 · 会员账号",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonMuted
                    )
                }
            }

            item {
                MaisonCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaisonGold.copy(alpha = 0.4f))
                ) {
                    Column {
                        Text(
                            text = if (register) "注册新账号" else "登录",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (register) {
                                "注册后自动登录；以后用手机号和密码进入自己的账号。"
                            } else {
                                "用手机号和密码登录；每个账号的订单、积分、优惠券、订座互相独立。"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaisonMuted,
                            lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        if (register) {
                            LoginField(
                                value = name,
                                onValueChange = { name = it.take(20) },
                                label = "称呼",
                                keyboardType = KeyboardType.Text
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        LoginField(
                            value = phone,
                            onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(20) },
                            label = "手机号",
                            keyboardType = KeyboardType.Phone
                        )
                        Spacer(Modifier.height(10.dp))
                        LoginField(
                            value = password,
                            onValueChange = { password = it.take(32) },
                            label = "密码",
                            keyboardType = KeyboardType.Password,
                            password = true,
                            imeAction = if (register) ImeAction.Next else ImeAction.Done
                        )
                        if (register) {
                            Spacer(Modifier.height(10.dp))
                            LoginField(
                                value = confirm,
                                onValueChange = { confirm = it.take(32) },
                                label = "确认密码",
                                keyboardType = KeyboardType.Password,
                                password = true
                            )
                        }

                        if (error != null) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = error!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        GoldButton(
                            text = if (loading) "请稍候…" else if (register) "注册并登录" else "登录",
                            onClick = { submit() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !loading && phone.isNotBlank() && password.isNotBlank() &&
                                (!register || (name.isNotBlank() && confirm.isNotBlank())),
                            loading = loading
                        )
                        Spacer(Modifier.height(4.dp))
                        TextButton(
                            onClick = {
                                register = !register
                                error = null
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = if (register) "已有账号？返回登录" else "还没有账号？立即注册",
                                color = MaisonGold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            item {
                MaisonCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(
                            text = "关于账号",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "· 账号数据只保存在这台手机的本机数据库，不上传服务器。\n" +
                                "· 初始示例账号：手机号 13800008866，密码 123456。\n" +
                                "· 退出登录后数据仍保留，下次登录还能看到自己的订单与积分。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaisonMuted,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            item {
                Text(
                    text = "MAISON v${BuildConfig.VERSION_NAME} · 本机账号",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType,
    password: Boolean = false,
    imeAction: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = MaisonMuted) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaisonGold,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
            cursorColor = MaisonGold
        )
    )
}
