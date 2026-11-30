package com.maison.dining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.data.OrderWithItems
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.StatusPill
import com.maison.dining.ui.formatTime
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted

@Composable
fun OrdersScreen(onOpenOrder: (Long) -> Unit, onGoMenu: () -> Unit) {
    val repository = rememberRepository()
    val orders by repository.orders.collectAsStateWithLifecycle(emptyList())

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(title = "我的订单", subtitle = "ORDERS")

        if (orders.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.ReceiptLong,
                title = "还没有订单",
                description = "点几道菜，或者让 AI 侍酒师替你配一桌。下单后会在这里看到进度。",
                actionText = "去菜单看看",
                onAction = onGoMenu
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders, key = { it.order.id }) { item ->
                    OrderCard(item = item, onClick = { onOpenOrder(item.order.id) })
                }
            }
        }
    }
}

@Composable
private fun OrderCard(item: OrderWithItems, onClick: () -> Unit) {
    val order = item.order
    MaisonCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "订单 #${order.id}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = formatTime(order.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonMuted
                    )
                }
                StatusPill(order.status)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.items.take(3).joinToString("、") { "${it.dishName}×${it.qty}" } +
                    if (item.items.size > 3) " 等 ${item.items.size} 道菜" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaisonMuted
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = order.mode + " · " + order.source,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = money(order.total),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaisonGold
                )
            }
        }
    }
}
