package com.maison.dining.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.ui.DishArtwork
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.StepButton
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlinx.coroutines.launch

@Composable
fun CartScreen(onBack: () -> Unit, onCheckout: () -> Unit) {
    val repository = rememberRepository()
    val lines by repository.cartLines.collectAsStateWithLifecycle(emptyList())
    val total by repository.cartTotal.collectAsStateWithLifecycle(0)
    val qty by repository.cartQty.collectAsStateWithLifecycle(0)
    val scope = rememberCoroutineScope()
    var showClearDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(
            title = "购物车",
            subtitle = "CART",
            onBack = onBack,
            actions = {
                if (lines.isNotEmpty()) {
                    TextButton(onClick = { showClearDialog = true }) {
                        Text("清空", color = MaisonMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        )

        if (lines.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.ShoppingBag,
                title = "购物车还是空的",
                description = "去菜单挑几道菜，或者让 AI 侍酒师直接替你配一桌。",
                actionText = "去点餐",
                onAction = onBack
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(lines, key = { it.item.dishId }) { line ->
                    val dish = line.dish ?: return@items
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DishArtwork(dish, Modifier.size(56.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dish.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${money(dish.price)} / 份",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaisonMuted
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StepButton("−", true, onClick = { scope.launch { repository.addToCart(dish.id, -1) } })
                                Text(
                                    text = line.item.qty.toString(),
                                    modifier = Modifier.width(34.dp),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                StepButton("+", true, { scope.launch { repository.addToCart(dish.id, 1) } }, filled = true)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = money(dish.price * line.item.qty),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaisonGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable { scope.launch { repository.setCartQty(dish.id, 0) } },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "删除",
                                    tint = MaisonMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaisonGold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row {
                    Text("共 $qty 件", style = MaterialTheme.typography.bodyMedium, color = MaisonMuted)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = money(total),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaisonGold
                    )
                }
                Spacer(Modifier.height(12.dp))
                GoldButton(
                    text = "去结算",
                    onClick = onCheckout,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("清空购物车？", color = MaterialTheme.colorScheme.onBackground) },
            text = { Text("已选的菜品会全部移除，这个操作不可撤销。", color = MaisonMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    scope.launch { repository.clearCart() }
                }) { Text("清空", color = MaisonGold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("取消", color = MaisonMuted)
                }
            }
        )
    }
}
