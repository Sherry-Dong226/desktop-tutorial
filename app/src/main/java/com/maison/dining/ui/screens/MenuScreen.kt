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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.ui.DishDetailSheet
import com.maison.dining.data.DishRatingSummary
import com.maison.dining.data.Categories
import com.maison.dining.data.Dish
import com.maison.dining.ui.ChoiceChip
import com.maison.dining.ui.DishArtwork
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.SmallTag
import com.maison.dining.ui.StepButton
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlinx.coroutines.launch

@Composable
fun MenuScreen(onOpenCart: () -> Unit) {
    val repository = rememberRepository()
    val dishes by repository.availableDishes.collectAsStateWithLifecycle(emptyList())
    val cartLines by repository.cartLines.collectAsStateWithLifecycle(emptyList())
    val cartTotal by repository.cartTotal.collectAsStateWithLifecycle(0)
    val cartQty by repository.cartQty.collectAsStateWithLifecycle(0)

    val dishRatings by repository.dishRatings.collectAsStateWithLifecycle(emptyList())
    val ratingMap = dishRatings.associateBy { it.dishId }

    val qtyMap = cartLines.associate { it.item.dishId to it.item.qty }
    var category by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }
    var detailDish by remember { mutableStateOf<Dish?>(null) }
    val scope = rememberCoroutineScope()

    val filtered = dishes.filter { dish ->
        val matchCategory = category == "all" || dish.category == category
        val keyword = query.trim()
        val matchQuery = keyword.isBlank() ||
            dish.name.contains(keyword, ignoreCase = true) ||
            dish.nameEn.contains(keyword, ignoreCase = true) ||
            dish.description.contains(keyword, ignoreCase = true)
        matchCategory && matchQuery
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (cartQty > 0) 108.dp else 24.dp)
        ) {
            item {
                MaisonTopBar(
                    title = "菜单",
                    subtitle = "MENU · 当季",
                    actions = {
                        CartButton(count = cartQty, onClick = onOpenCart)
                    }
                )
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    singleLine = true,
                    placeholder = {
                        Text("搜索菜名 / 食材", color = MaisonMuted, style = MaterialTheme.typography.bodyMedium)
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MaisonMuted)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaisonGold.copy(alpha = 0.6f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaisonGold
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        ChoiceChip("全部", category == "all") { category = "all" }
                    }
                    items(Categories.ordered) { key ->
                        ChoiceChip(Categories.label(key), category == key) { category = key }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.RestaurantMenu,
                        title = "没有找到菜品",
                        description = if (dishes.isEmpty()) {
                            "后厨还没有上架任何菜品，请到「后厨管理」添加。"
                        } else {
                            "换个关键词，或者切换到「全部」看看。"
                        },
                        actionText = if (dishes.isNotEmpty()) "清空筛选" else null,
                        onAction = {
                            query = ""
                            category = "all"
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { dish ->
                    DishRow(
                        dish = dish,
                        qty = qtyMap[dish.id] ?: 0,
                        rating = ratingMap[dish.id],
                        onOpen = { detailDish = dish },
                        onAdd = {
                            scope.launch {
                                repository.addToCart(
                                    dish.id,
                                    1,
                                    source = com.maison.dining.data.SettingsKeys.SOURCE_MANUAL
                                )
                            }
                        },
                        onMinus = { scope.launch { repository.addToCart(dish.id, -1) } }
                    )
                }
            }
        }

        if (cartQty > 0) {
            CartBar(
                qty = cartQty,
                total = cartTotal,
                onOpenCart = onOpenCart,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }
    }

    detailDish?.let { dish ->
        DishDetailSheet(
            dish = dish,
            summary = ratingMap[dish.id],
            onRate = { stars -> scope.launch { repository.rateDish(dish.id, stars) } },
            onAdd = {
                scope.launch {
                    repository.addToCart(
                        dish.id,
                        1,
                        source = com.maison.dining.data.SettingsKeys.SOURCE_MANUAL
                    )
                }
                detailDish = null
            },
            onDismiss = { detailDish = null }
        )
    }
}

@Composable
private fun CartButton(count: Int, onClick: () -> Unit) {
    Box {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.ShoppingBag,
                contentDescription = "购物车",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp)
            )
        }
        if (count > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaisonGold),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (count > 99) "99" else count.toString(),
                    color = androidx.compose.ui.graphics.Color(0xFF1A1409),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun DishRow(
    dish: Dish,
    qty: Int,
    rating: DishRatingSummary?,
    onOpen: () -> Unit,
    onAdd: () -> Unit,
    onMinus: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        DishArtwork(dish = dish, modifier = Modifier.size(64.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (dish.signature) {
                    Spacer(Modifier.width(6.dp))
                    SmallTag("招牌", MaisonGold)
                }
                if (dish.soldOut) {
                    Spacer(Modifier.width(6.dp))
                    SmallTag("售罄", MaterialTheme.colorScheme.error)
                }
            }
            Text(
                text = dish.nameEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = dish.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (rating != null && rating.count > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "★ %.1f · %d 人评".format(rating.average, rating.count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonGold
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = money(dish.price),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaisonGold,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                if (dish.soldOut) {
                    Text(
                        text = "今日售罄",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (qty > 0) {
                    StepButton(text = "−", enabled = true, onClick = onMinus)
                    Text(
                        text = qty.toString(),
                        modifier = Modifier.width(30.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    StepButton(text = "+", enabled = true, onClick = onAdd, filled = true)
                } else {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaisonGold)
                            .clickable { onAdd() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "加入购物车",
                            tint = androidx.compose.ui.graphics.Color(0xFF1A1409),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartBar(
    qty: Int,
    total: Int,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaisonGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "已选 $qty 件",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
            Text(
                text = money(total),
                style = MaterialTheme.typography.titleLarge,
                color = MaisonGold
            )
        }
        GoldButton(text = "去结算", onClick = onOpenCart)
    }
}
