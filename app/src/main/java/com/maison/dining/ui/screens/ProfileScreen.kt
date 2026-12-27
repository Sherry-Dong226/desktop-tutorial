package com.maison.dining.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.ui.OperatorLoginDialog
import com.maison.dining.ui.OperatorSession
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.maison.dining.BuildConfig
import com.maison.dining.data.Member
import com.maison.dining.data.MemberLevel
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.Routes
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.SmallTag
import com.maison.dining.ui.StatTile
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(onNavigate: (String) -> Unit) {
    var showOperatorLogin by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showChangePassword by remember { mutableStateOf(false) }
    var editError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val repository = rememberRepository()
    val member by repository.member.collectAsStateWithLifecycle(null)
    val orderCount by repository.myOrderCount.collectAsStateWithLifecycle(0)
    val waiting by repository.waitingReservations.collectAsStateWithLifecycle(0)
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item { MaisonTopBar(title = "我的", subtitle = "MEMBER") }

        item {
            val data = member
            if (data == null) {
                Text(
                    text = "正在读取会员信息…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaisonMuted,
                    modifier = Modifier.padding(20.dp)
                )
            } else {
                MemberCard(data = data, onEdit = {
                    editError = null
                    editing = true
                })
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("订单数", "$orderCount", Modifier.weight(1f))
                StatTile("累计消费", money(member?.totalSpend ?: 0), Modifier.weight(1f))
                StatTile("待到店", "$waiting 桌", Modifier.weight(1f))
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(title = "我的服务", eyebrow = "SERVICES")
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                ) {
                    EntryRow("我的订单", Icons.Filled.ReceiptLong) { onNavigate(Routes.ORDERS) }
                    Divider()
                    EntryRow("我的订座", Icons.Filled.EventSeat) { onNavigate(Routes.RESERVATIONS) }
                    Divider()
                    EntryRow("我的优惠券", Icons.Filled.ConfirmationNumber) { onNavigate(Routes.COUPONS) }
                    Divider()
                    EntryRow("AI 侍酒师", Icons.Filled.AutoAwesome) { onNavigate(Routes.AI) }
                    Divider()
                    EntryRow("后厨管理", Icons.Filled.Kitchen) {
                        // 每次进入都要输密码
                        password = ""
                        passwordError = null
                        showOperatorLogin = true
                    }
                    Divider()
                    EntryRow("设置与关于", Icons.Filled.Settings) { onNavigate(Routes.SETTINGS) }
                    Divider()
                    EntryRow("修改密码", Icons.Filled.Lock) { showChangePassword = true }
                    Divider()
                    EntryRow(
                        title = "退出登录",
                        icon = Icons.Filled.Logout,
                        tint = MaterialTheme.colorScheme.error,
                        textColor = MaterialTheme.colorScheme.error
                    ) { showLogoutConfirm = true }
                }
            }
        }

        item {
            Text(
                text = "数据保存在本机 Room 数据库 · MAISON v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    if (editing && member != null) {
        EditMemberDialog(
            member = member!!,
            externalError = editError,
            onDismiss = { editing = false },
            onSave = { name, phone ->
                scope.launch {
                    runCatching { repository.updateMemberProfile(name, phone) }
                        .onSuccess {
                            editError = null
                            editing = false
                        }
                        .onFailure { editError = it.message ?: "保存失败，请重试" }
                }
            }
        )
    }
    if (showOperatorLogin) {
        OperatorLoginDialog(
            onDismiss = { showOperatorLogin = false },
            onSuccess = {
                showOperatorLogin = false
                onNavigate(Routes.KITCHEN)
            }
        )
    }
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("退出登录？", color = MaterialTheme.colorScheme.onBackground) },
            text = {
                Text(
                    "退出后需要重新输入手机号和密码登录；本机里的订单、积分和优惠券不会删除，下次登录还能看到。",
                    color = MaisonMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    scope.launch { repository.logout() }
                }) {
                    Text(
                        "退出登录",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("取消", color = MaisonMuted)
                }
            }
        )
    }
    if (showChangePassword) {
        ChangePasswordDialog(
            onDismiss = { showChangePassword = false },
            onChange = { old, new, done ->
                scope.launch {
                    val result = repository.changePassword(old, new)
                    done(result.exceptionOrNull()?.message)
                    if (result.isSuccess) {
                        Toast.makeText(context, "密码已修改", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

}

@Composable
private fun MemberCard(data: Member, onEdit: () -> Unit) {
    val level = MemberLevel.levelOf(data.totalSpend)
    val threshold = MemberLevel.nextThreshold(data.totalSpend)
    val progress = when (level) {
        "L'Etoile" -> 1f
        "Signature" -> ((data.totalSpend - 5000f) / 15000f).coerceIn(0f, 1f)
        else -> (data.totalSpend / 5000f).coerceIn(0f, 1f)
    }

    MaisonCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        border = BorderStroke(1.dp, MaisonGold.copy(alpha = 0.45f))
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaisonGold.copy(alpha = 0.14f))
                        .border(1.dp, MaisonGold.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = data.name.take(1),
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        color = MaisonGold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = data.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.width(8.dp))
                        SmallTag(level, MaisonGold)
                    }
                    Text(
                        text = data.phone,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonMuted
                    )
                }
                TextButton(onClick = onEdit) {
                    Text("编辑", color = MaisonGold, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(16.dp))
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text("积分", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                    Text(
                        text = "${data.points}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaisonGold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("累计消费", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                    Text(
                        text = money(data.totalSpend),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaisonGold,
                trackColor = MaterialTheme.colorScheme.outline,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (threshold == 0) {
                    "已是最高等级 · 感谢一路同行"
                } else {
                    "再消费 ${money(threshold - data.totalSpend)} 可升级至 " +
                        if (threshold == 5000) "Signature" else "L'Etoile"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
        }
    }
}

@Composable
private fun EntryRow(
    title: String,
    icon: ImageVector,
    tint: Color = MaisonGold,
    textColor: Color = MaterialTheme.colorScheme.onBackground,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaisonMuted
        )
    }
}

@Composable
private fun Divider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 47.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    )
}

@Composable
private fun EditMemberDialog(
    member: Member,
    externalError: String? = null,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(member.name) }
    var phone by remember { mutableStateOf(member.phone) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = { Text("编辑会员资料", color = MaterialTheme.colorScheme.onBackground) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(20) },
                    label = { Text("称呼", color = MaisonMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaisonGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaisonGold
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.take(20) },
                    label = { Text("手机号", color = MaisonMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaisonGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaisonGold
                    )
                )
                val shownError = error ?: externalError
                if (shownError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(shownError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) {
                    error = "称呼不能为空"
                } else {
                    onSave(name, phone)
                }
            }) { Text("保存", color = MaisonGold, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = MaisonMuted) }
        }
    )
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onChange: (String, String, (String?) -> Unit) -> Unit
) {
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = { Text("修改密码", color = MaterialTheme.colorScheme.onBackground) },
        text = {
            Column {
                OutlinedTextField(
                    value = old,
                    onValueChange = { old = it.take(32) },
                    label = { Text("当前密码", color = MaisonMuted) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaisonGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaisonGold
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = new,
                    onValueChange = { new = it.take(32) },
                    label = { Text("新密码（至少 6 位）", color = MaisonMuted) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaisonGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaisonGold
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it.take(32) },
                    label = { Text("确认新密码", color = MaisonMuted) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaisonGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaisonGold
                    )
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    if (saving) return@TextButton
                    when {
                        old.isBlank() -> error = "请输入当前密码"
                        new.length < 6 -> error = "新密码至少 6 位"
                        new != confirm -> error = "两次输入的新密码不一致"
                        else -> {
                            error = null
                            saving = true
                            onChange(old, new) { message ->
                                saving = false
                                if (message != null) error = message else onDismiss()
                            }
                        }
                    }
                }
            ) { Text("保存", color = MaisonGold, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = MaisonMuted) }
        }
    )
}