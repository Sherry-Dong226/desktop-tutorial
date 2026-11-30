package com.maison.dining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.ui.ChoiceChip
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.ErrorCard
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import com.maison.dining.util.Notifications
import kotlinx.coroutines.launch

@Composable
fun CheckoutScreen(onBack: () -> Unit, onPlaced: (Long) -> Unit) {
    val repository = rememberRepository()
    val lines by repository.cartLines.collectAsStateWithLifecycle(emptyList())
    val total by repository.cartTotal.collectAsStateWithLifecycle(0)
    val qty by repository.cartQty.collectAsStateWithLifecycle(0)
    val member by repository.member.collectAsStateWithLifecycle(null)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf("堂食") }
    var note by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(title = "确认订单", subtitle = "CHECKOUT", onBack = onBack)

        if (lines.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.ShoppingBag,
                title = "没有可结算的菜品",
                description = "购物车是空的，先回菜单选几道菜吧。",
                actionText = "返回",
                onAction = onBack
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            SectionHeader(title = "用餐方式", eyebrow = "DINING MODE")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip("堂食", mode == "堂食") { mode = "堂食" }
                ChoiceChip("外带", mode == "外带") { mode = "外带" }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "备注", eyebrow = "NOTE")
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(120) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("例如：不吃香菜、上菜慢一点", color = MaisonMuted, style = MaterialTheme.typography.bodyMedium)
                },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaisonGold.copy(alpha = 0.6f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    cursorColor = MaisonGold
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "费用明细", eyebrow = "SUMMARY")
            Spacer(Modifier.height(10.dp))
            MaisonCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row {
                        Text("菜品 $qty 件", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.weight(1f))
                        Text(money(total), color = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Text("预计获得积分", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.weight(1f))
                        Text("${total / 10}", color = MaisonGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Text("当前会员", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                        Spacer(Modifier.weight(1f))
                        Text(member?.name ?: "MAISON 会员", color = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("合计", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.weight(1f))
                        Text(
                            money(total),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaisonGold
                        )
                    }
                }
            }

            if (error != null) {
                Spacer(Modifier.height(14.dp))
                ErrorCard(message = error!!)
            }

            Spacer(Modifier.height(24.dp))
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            GoldButton(
                text = if (submitting) "正在下单…" else "提交订单 · ${money(total)}",
                onClick = {
                    if (submitting) return@GoldButton
                    submitting = true
                    error = null
                    scope.launch {
                        try {
                            val source = repository.pendingOrderSource()
                            val orderId = repository.placeOrder(mode = mode, note = note, source = source)
                            Notifications.orderPlaced(context, orderId)
                            submitting = false
                            onPlaced(orderId)
                        } catch (exception: Exception) {
                            submitting = false
                            error = exception.message ?: "下单失败，请稍后重试。"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                loading = submitting
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaisonMuted,
                    modifier = Modifier.width(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "演示环境：提交后写入本机数据库，可在订单页查看与流转",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }
        }
    }
}
