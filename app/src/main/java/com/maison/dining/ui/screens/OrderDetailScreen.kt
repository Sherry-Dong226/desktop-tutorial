package com.maison.dining.ui.screens

import android.widget.Toast
import android.content.Context
import android.content.ClipboardManager
import android.content.ClipData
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import com.maison.dining.data.OrderWithItems
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.shape.CircleShape
import android.content.Intent
import com.maison.dining.ui.ChoiceChip
import com.maison.dining.data.ReviewTags
import com.maison.dining.data.Review
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import com.maison.dining.data.Order
import com.maison.dining.data.OrderStatus
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.OutlineButton
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.StatusPill
import com.maison.dining.ui.formatTime
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import com.maison.dining.util.Notifications
import kotlinx.coroutines.launch

@Composable
fun OrderDetailScreen(orderId: Long, onBack: () -> Unit) {
    val repository = rememberRepository()
    val orderFlow = remember(orderId) { repository.order(orderId) }
    val data by orderFlow.collectAsStateWithLifecycle(null)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showCancel by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showReview by remember { mutableStateOf(false) }
    val reviewFlow = remember(orderId) { repository.reviewFor(orderId) }
    val review by reviewFlow.collectAsStateWithLifecycle(null)

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(
            title = "订单详情",
            subtitle = "ORDER #$orderId",
            onBack = onBack,
            actions = {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable { data?.let { shareTicket(context, it) } },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "分享小票",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        val item = data
        if (item == null) {
            EmptyState(
                icon = Icons.Filled.ReceiptLong,
                title = "订单不存在",
                description = "这条订单可能已经被删除，返回订单列表看看。",
                actionText = "返回",
                onAction = onBack
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { StatusCard(item.order, onBack) }

            item {
                MaisonCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SectionHeader(title = "菜品", eyebrow = "ITEMS")
                        Spacer(Modifier.height(12.dp))
                        item.items.forEach { line ->
                            Row(modifier = Modifier.padding(vertical = 5.dp)) {
                                Text(
                                    text = "${line.dishName} × ${line.qty}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = money(line.unitPrice * line.qty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaisonMuted
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                        if (item.order.discount > 0) {
                            Spacer(Modifier.height(8.dp))
                            Row {
                                Text(
                                    text = "优惠抵扣",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaisonMuted
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = "-${money(item.order.discount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaisonGold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row {
                            Text(
                                text = "合计",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = money(item.order.total),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaisonGold
                            )
                        }
                    }
                }
            }

            item {
                MaisonCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SectionHeader(title = "订单信息", eyebrow = "INFO")
                        Spacer(Modifier.height(10.dp))
                        InfoRow("下单时间", formatTime(item.order.createdAt))
                        InfoRow("用餐方式", item.order.mode)
                        InfoRow("订单来源", item.order.source)
                        InfoRow("获得积分", "${item.order.pointsEarned}")
                        if (item.order.note.isNotBlank()) {
                            InfoRow("备注", item.order.note)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(4.dp)) }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            when (item.order.status) {
                OrderStatus.PLACED -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlineButton(
                            text = "取消订单",
                            onClick = { showCancel = true },
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.error
                        )
                        GoldButton(
                            text = "开始制作",
                            onClick = {
                                scope.launch {
                                    repository.updateOrderStatus(orderId, OrderStatus.COOKING)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OrderStatus.COOKING -> {
                    GoldButton(
                        text = "标记为已完成",
                        onClick = {
                            scope.launch {
                                repository.updateOrderStatus(orderId, OrderStatus.DONE)
                                Notifications.orderDone(context, orderId)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                else -> {
                    if (item.order.status == OrderStatus.DONE) {
                        if (review == null) {
                            GoldButton(
                                text = "评价这一单",
                                onClick = { showReview = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            ReviewSummary(review = review!!)
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    OutlineButton(
                        text = "删除这条记录",
                        onClick = { showDelete = true },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showReview) {
        ReviewDialog(
            onDismiss = { showReview = false },
            onSubmit = { rating, tags, comment ->
                scope.launch {
                    repository.submitReview(orderId, rating, tags, comment)
                    showReview = false
                }
            }
        )
    }

    if (showCancel) {
        AlertDialog(
            onDismissRequest = { showCancel = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("取消订单？", color = MaterialTheme.colorScheme.onBackground) },
            text = { Text("取消后菜品不会制作，积分与消费额会退回。", color = MaisonMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showCancel = false
                    scope.launch { repository.cancelOrder(orderId) }
                }) { Text("确认取消", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showCancel = false }) { Text("再想想", color = MaisonMuted) }
            }
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("删除订单记录？", color = MaterialTheme.colorScheme.onBackground) },
            text = { Text("删除后这条订单不会再出现在列表里，操作不可撤销。", color = MaisonMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    scope.launch {
                        repository.deleteOrder(orderId)
                        onBack()
                    }
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("取消", color = MaisonMuted) }
            }
        )
    }
}

@Composable
private fun StatusCard(order: Order, onBack: () -> Unit) {
    MaisonCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "订单 #${order.id}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(order.status)
            }
            Spacer(Modifier.height(12.dp))
            if (order.status == OrderStatus.CANCELED) {
                Text(
                    text = "该订单已取消，积分与消费额已回退。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                val progress = when (order.status) {
                    OrderStatus.PLACED -> 0.18f
                    OrderStatus.COOKING -> 0.62f
                    else -> 1f
                }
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
                Row {
                    Text("已下单", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                    Spacer(Modifier.weight(1f))
                    Text("制作中", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                    Spacer(Modifier.weight(1f))
                    Text("已完成", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaisonMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Medium
        )
    }
}

/* ------------------------- 订单评价 ------------------------- */

@Composable
private fun ReviewSummary(review: Review) {
    MaisonCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            SectionHeader(title = "我的评价", eyebrow = "REVIEW")
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "★".repeat(review.rating) + "☆".repeat(5 - review.rating),
                    color = MaisonGold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatTime(review.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }
            if (review.tagList.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = review.tagList.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }
            if (review.comment.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun ReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, List<String>, String) -> Unit
) {
    var rating by remember { mutableStateOf(5) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = { Text("评价这一单", color = MaterialTheme.colorScheme.onBackground) },
        text = {
            Column {
                Text("打几分？", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { star ->
                        Text(
                            text = if (star <= rating) "★" else "☆",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (star <= rating) MaisonGold else MaisonMuted,
                            modifier = Modifier.clickable { rating = star }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("印象如何？", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReviewTags.all.take(3).forEach { tag ->
                        ChoiceChip(tag, selected.contains(tag)) {
                            selected = if (selected.contains(tag)) selected - tag else selected + tag
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReviewTags.all.drop(3).forEach { tag ->
                        ChoiceChip(tag, selected.contains(tag)) {
                            selected = if (selected.contains(tag)) selected - tag else selected + tag
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it.take(120) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "说点什么（可选）",
                            color = MaisonMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaisonGold.copy(alpha = 0.6f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaisonGold
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(rating, selected.toList(), comment) }) {
                Text("提交评价", color = MaisonGold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = MaisonMuted) }
        }
    )
}

/* ------------------------- 分享小票 ------------------------- */

private fun shareTicket(context: android.content.Context, item: OrderWithItems) {
    val text = buildString {
        appendLine("MAISON 私宴 · 订单 #${item.order.id}")
        appendLine(
            listOf(
                formatTime(item.order.createdAt),
                item.order.mode,
                item.order.source
            ).joinToString(" · ")
        )
        appendLine("————————————")
        item.items.forEach { line ->
            appendLine("${line.dishName} × ${line.qty}    ${money(line.unitPrice * line.qty)}")
        }
        if (item.order.discount > 0) {
            appendLine("优惠抵扣    -${money(item.order.discount)}")
        }
        appendLine("————————————")
        appendLine("合计 ${money(item.order.total)}（获得积分 ${item.order.pointsEarned}）")
        if (item.order.note.isNotBlank()) {
            appendLine("备注：${item.order.note}")
        }
    }
    // 先写入剪贴板：模拟器或没有分享目标时也不会"什么都没发生"
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("MAISON 小票", text))

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "MAISON 私宴 · 订单 #${item.order.id}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    // 桌面上不一定有能接 share 的应用（模拟器常见），先探测再决定是否弹面板
    val canShare = context.packageManager
        .queryIntentActivities(intent, 0)
        .isNotEmpty()
    if (canShare) {
        context.startActivity(Intent.createChooser(intent, "分享小票"))
        Toast.makeText(context, "小票已复制到剪贴板", Toast.LENGTH_SHORT).show()
    } else {
        Toast.makeText(context, "小票已复制到剪贴板，可粘贴到任意应用", Toast.LENGTH_LONG).show()
    }
}
