package com.maison.dining.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.BuildConfig
import com.maison.dining.data.Categories
import com.maison.dining.data.Dish
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.OutlineButton
import com.maison.dining.ui.Routes
import com.maison.dining.ui.OperatorLoginDialog
import com.maison.dining.ui.OperatorSession
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.AssetPhoto
import com.maison.dining.ui.StatTile
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.CategoryColors
import com.maison.dining.ui.theme.MaisonBlack
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    var showOperatorLogin by remember { mutableStateOf(false) }
    val repository = rememberRepository()
    val dishes by repository.availableDishes.collectAsStateWithLifecycle(emptyList())
    val member by repository.member.collectAsStateWithLifecycle(null)
    val waiting by repository.waitingReservations.collectAsStateWithLifecycle(0)
    val orderCount by repository.orderCount.collectAsStateWithLifecycle(0)

    val signature = dishes.filter { it.signature }.take(4)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaisonBlack, Color(0xFF0B0A08), MaisonBlack)
                )
            ),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item { HomeTopBar(onReserve = { onNavigate(Routes.RESERVATION_NEW) }) }

        item {
            HeroSection(
                onOrder = { onNavigate(Routes.MENU) },
                onAi = { onNavigate(Routes.AI) }
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("在售菜品", "${dishes.size} 道", Modifier.weight(1f))
                StatTile("待到店", "$waiting 桌", Modifier.weight(1f))
                StatTile("我的积分", "${member?.points ?: 0}", Modifier.weight(1f))
            }
        }

        item { AiBanner(onClick = { onNavigate(Routes.AI) }) }

        if (signature.isNotEmpty()) {
            item {
                SignatureSection(
                    dishes = signature,
                    onAll = { onNavigate(Routes.MENU) }
                )
            }
        }

        item {
            QuickActions(
                onReserve = { onNavigate(Routes.RESERVATION_NEW) },
                onOrders = { onNavigate(Routes.ORDERS) },
                onKitchen = {
                    if (OperatorSession.unlocked) {
                        onNavigate(Routes.KITCHEN)
                    } else {
                        showOperatorLogin = true
                    }
                },
                onSettings = { onNavigate(Routes.SETTINGS) }
            )
        }

        item { AtmosphereSection() }

        if (orderCount == 0) {
            item { FirstVisitTip(onClick = { onNavigate(Routes.AI) }) }
        }

        item {
            Text(
                text = "MAISON · 数据保存在本机 · v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 26.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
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
}

@Composable
private fun HomeTopBar(onReserve: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .border(1.dp, MaisonGold.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                .background(MaisonGold.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Text("M", fontFamily = FontFamily.Serif, color = MaisonGold, fontSize = 18.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "MAISON",
                fontFamily = FontFamily.Serif,
                letterSpacing = 3.sp,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "法式餐厅 · 私宴策划",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
        }
        OutlineButton(text = "订座", onClick = onReserve)
    }
}

@Composable
private fun HeroSection(onOrder: () -> Unit, onAi: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(320.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        AssetPhoto(
            name = "heroDining.jpg",
            modifier = Modifier.fillMaxSize(),
            contentDescription = "MAISON 用餐大厅"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC0D0D0D), Color(0xF20D0D0D))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Text(
                text = "EST. 2014 · SHANGHAI",
                style = MaterialTheme.typography.labelSmall,
                color = MaisonGold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "MAISON",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(46.dp)
                    .height(2.dp)
                    .background(MaisonGold)
            )
            Text(
                text = "以食材为本的法式餐厅，用最克制的调味，留住食物本来的味道。",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD8D2C7)
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldButton(text = "开始点餐", onClick = onOrder, modifier = Modifier.weight(1f))
                OutlineButton(text = "AI 配餐", onClick = onAi, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AiBanner(onClick: () -> Unit) {
    MaisonCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onClick() },
        border = BorderStroke(1.dp, MaisonGold.copy(alpha = 0.45f))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaisonGold.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaisonGold)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "让 AI 侍酒师配一桌",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "说出人数、预算与忌口，30 秒生成整套菜单",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }
            Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = MaisonGold)
        }
    }
}

@Composable
private fun SignatureSection(dishes: List<Dish>, onAll: () -> Unit) {
    Column(modifier = Modifier.padding(top = 26.dp)) {
        Row(modifier = Modifier.padding(horizontal = 20.dp)) {
            SectionHeader(
                title = "招牌菜",
                eyebrow = "SIGNATURE",
                trailing = {
                    TextButton(onClick = onAll) {
                        Text("全部菜单", color = MaisonGold, style = MaterialTheme.typography.bodySmall)
                    }
                }
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(dishes, key = { it.id }) { dish ->
                SignatureCard(dish = dish, onClick = onAll)
            }
        }
    }
}

@Composable
private fun SignatureCard(dish: Dish, onClick: () -> Unit) {
    val tint = CategoryColors[dish.category] ?: MaisonGold
    Column(
        modifier = Modifier
            .width(170.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .background(
                    Brush.linearGradient(
                        listOf(tint.copy(alpha = 0.35f), MaterialTheme.colorScheme.surfaceVariant)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (dish.imageAsset.isNotBlank()) {
                coil.compose.AsyncImage(
                    model = "file:///android_asset/images/${dish.imageAsset}",
                    contentDescription = dish.name,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = dish.name.take(1),
                    fontFamily = FontFamily.Serif,
                    fontSize = 40.sp,
                    color = tint
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = dish.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = Categories.label(dish.category),
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = money(dish.price),
                style = MaterialTheme.typography.titleMedium,
                color = MaisonGold,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickActions(
    onReserve: () -> Unit,
    onOrders: () -> Unit,
    onKitchen: () -> Unit,
    onSettings: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 26.dp)) {
        SectionHeader(title = "快捷入口", eyebrow = "SHORTCUTS")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard("在线订座", "3 家门店可选", Icons.Filled.EventSeat, Modifier.weight(1f), onReserve)
            QuickCard("我的订单", "进度与历史", Icons.Filled.ReceiptLong, Modifier.weight(1f), onOrders)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard("后厨管理", "如果你是经营者，请进", Icons.Filled.Kitchen, Modifier.weight(1f), onKitchen)
            QuickCard("设置", "AI Key 与数据", Icons.Filled.Settings, Modifier.weight(1f), onSettings)
        }
    }
}

@Composable
private fun QuickCard(
    title: String,
    desc: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    MaisonCard(modifier = modifier.clickable { onClick() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaisonGold, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
            }
        }
    }
}

@Composable
private fun AtmosphereSection() {
    Column(modifier = Modifier.padding(top = 2.dp)) {
        Row(modifier = Modifier.padding(horizontal = 20.dp)) {
            SectionHeader(title = "空间", eyebrow = "ATMOSPHERE")
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    AssetPhoto("interiorHall.jpg", Modifier.fillMaxSize(), "大厅")
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color(0xB30D0D0D)))
                            )
                    )
                    Text(
                        "大厅",
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(140.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    AssetPhoto("bar.jpg", Modifier.fillMaxSize(), "吧台")
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color(0xB30D0D0D)))
                            )
                    )
                    Text(
                        "吧台",
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun FirstVisitTip(onClick: () -> Unit) {
    MaisonCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column {
            Text(
                text = "第一次来？",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "先去「AI 侍酒师」说出人数、预算和忌口，让它替你点一桌；也可以直接翻菜单。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaisonMuted
            )
            Spacer(Modifier.height(14.dp))
            OutlineButton(text = "试试 AI 配餐", onClick = onClick)
        }
    }
}
