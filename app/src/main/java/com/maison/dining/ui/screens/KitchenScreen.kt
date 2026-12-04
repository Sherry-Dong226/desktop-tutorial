package com.maison.dining.ui.screens

import androidx.compose.foundation.layout.fillMaxHeight
import com.maison.dining.data.DishSold
import com.maison.dining.data.BusinessBrief
import com.maison.dining.ui.OperatorSession
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.ui.MaisonCard
import androidx.compose.ui.unit.sp
import com.maison.dining.ui.rememberAiClient
import androidx.compose.foundation.layout.RowScope
import com.maison.dining.data.DishRatingSummary
import com.maison.dining.data.DailyTotal
import com.maison.dining.data.Categories
import com.maison.dining.data.Dish
import com.maison.dining.ui.ChoiceChip
import com.maison.dining.ui.DishArtwork
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.SmallTag
import com.maison.dining.ui.StatTile
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlinx.coroutines.launch

@Composable
fun KitchenScreen(onBack: () -> Unit) {
    val repository = rememberRepository()
    val dishes by repository.dishes.collectAsStateWithLifecycle(emptyList())
    val orderCount by repository.orderCount.collectAsStateWithLifecycle(0)
    val revenue by repository.revenue.collectAsStateWithLifecycle(0)
    val topDishes by repository.topDishes.collectAsStateWithLifecycle(emptyList())
    val averageRating by repository.averageRating.collectAsStateWithLifecycle(null)
    val ratingCount by repository.reviewCount.collectAsStateWithLifecycle(0)
    val weekStart = remember { weekStartMillis() }
    val dailyTotals by repository.dailyTotals(weekStart).collectAsStateWithLifecycle(emptyList())
    val todayStart = remember { startOfTodayMillis() }
    val todayRevenue by repository.revenueSince(todayStart).collectAsStateWithLifecycle(0)
    val soldToday by repository.soldSince(todayStart).collectAsStateWithLifecycle(emptyList())
    val soldMap = remember(soldToday) { soldToday.associate { it.dishId to it.qty } }
    val weekPoints = remember(dailyTotals) { buildWeekPoints(dailyTotals) }
    val dishRatings by repository.dishRatings.collectAsStateWithLifecycle(emptyList())
    val ratingMap = dishRatings.associateBy { it.dishId }

    val aiClient = rememberAiClient()
    var brief by remember { mutableStateOf<BusinessBrief?>(null) }
    var briefLoading by remember { mutableStateOf(false) }
    var briefError by remember { mutableStateOf<String?>(null) }
    val weekTotal = weekPoints.sumOf { it.second }
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Dish?>(null) }
    var creating by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Dish?>(null) }

    val filtered = dishes.filter {
        query.isBlank() ||
            it.name.contains(query, true) ||
            it.nameEn.contains(query, true) ||
            Categories.label(it.category).contains(query, true)
    }

    // 离开后厨就自动上锁：下次进入必须重新输入店长密码
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { OperatorSession.lock() }
    }

    if (!OperatorSession.unlocked) {
        Column(modifier = Modifier.fillMaxSize()) {
            MaisonTopBar(title = "后厨管理", subtitle = "KITCHEN", onBack = onBack)
            EmptyState(
                icon = Icons.Filled.Lock,
                title = "需要店长身份",
                description = "后厨管理与 AI 经营简报属于经营者视角。请从首页或「我的 → 后厨管理」输入店长密码后进入。",
                actionText = "返回",
                onAction = onBack
            )
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(
            title = "后厨管理",
            subtitle = "KITCHEN",
            onBack = onBack,
            actions = {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable {
                            OperatorSession.lock()
                            onBack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.LockOpen,
                        contentDescription = "退出店长视角",
                        tint = MaisonMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaisonGold)
                        .clickable { creating = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "新增菜品",
                        tint = androidx.compose.ui.graphics.Color(0xFF1A1409)
                    )
                }
            }
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("今日营业", money(todayRevenue), Modifier.weight(1f))
                StatTile("今日销量", "${soldToday.sumOf { it.qty }} 份", Modifier.weight(1f))
                StatTile("今日沽清", "${dishes.count { it.soldOut }}", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("累计订单", "$orderCount", Modifier.weight(1f))
                StatTile("累计营业额", money(revenue), Modifier.weight(1f))
                StatTile(
                    "顾客评分",
                    if (ratingCount > 0) "%.1f".format(averageRating ?: 0.0) + "（$ratingCount）" else "暂无",
                    Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("在售菜品", "${dishes.count { it.available }} 道", Modifier.weight(1f))
                StatTile("近 7 日", money(weekTotal), Modifier.weight(1f))
                StatTile("今日单价均值", money(if (soldToday.sumOf { it.qty } > 0) todayRevenue / soldToday.sumOf { it.qty } else 0), Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "近 7 天营业额",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
            Spacer(Modifier.height(6.dp))
            WeekTrendChart(points = weekPoints)
            if (topDishes.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "销量 Top3：" + topDishes.joinToString(" · ") { "${it.dishName}×${it.qty}" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            singleLine = true,
            placeholder = { Text("搜索菜品 / 分类", color = MaisonMuted, style = MaterialTheme.typography.bodyMedium) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaisonMuted) },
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

        if (filtered.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Kitchen,
                title = if (dishes.isEmpty()) "还没有菜品" else "没有匹配的菜品",
                description = if (dishes.isEmpty()) {
                    "点右上角「+」添加第一道菜，保存后会立刻出现在菜单里。"
                } else {
                    "换个关键词试试，或者清空搜索。"
                },
                actionText = if (dishes.isEmpty()) "新增菜品" else "清空搜索",
                onAction = {
                    if (dishes.isEmpty()) creating = true else query = ""
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "ai_brief") {
                    MaisonCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "AI 经营简报",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        SmallTag("店长视角", MaisonGold)
                                    }
                                    Text(
                                        text = "只给经营者看：读近 7 天本机经营数据，给 3 条建议；顾客点餐流程里不会出现",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaisonMuted
                                    )
                                }
                                if (briefLoading) {
                                    Text(
                                        text = "生成中…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaisonGold
                                    )
                                } else {
                                    GoldButton(
                                        text = if (brief == null) "生成" else "重生成",
                                        onClick = {
                                            briefLoading = true
                                            briefError = null
                                            scope.launch {
                                                try {
                                                    val config = repository.apiConfig()
                                                    val top = if (topDishes.isEmpty()) "暂无" else
                                                        topDishes.joinToString("、") { "${it.dishName}×${it.qty}" }
                                                    val soldOut = dishes.count { it.soldOut }
                                                    val stats = buildString {
                                                        appendLine("餐厅：MAISON 私宴（法式，上海）")
                                                        appendLine("统计区间：近 7 天")
                                                        appendLine("订单数：$orderCount 单，营业收入：¥$revenue")
                                                        appendLine("近 7 日营业额（按天）：" +
                                                            weekPoints.joinToString("、") { "${it.first} ¥${it.second}" })
                                                        appendLine("销量 Top3：$top")
                                                        appendLine(
                                                            "顾客评分：" + if (ratingCount > 0)
                                                                "%.1f 分（%d 条）".format(averageRating ?: 0.0, ratingCount)
                                                            else "暂无评分"
                                                        )
                                                        appendLine("在售菜品：${dishes.count { it.available }} 道，今日沽清：$soldOut 道")
                                                        appendLine("今日营业：¥$todayRevenue，今日销量：" +
                                                            soldToday.take(5).joinToString("、") { "${it.dishName}×${it.qty}" })
                                                        append("请据此给出 3 条经营建议。")
                                                    }
                                                    aiClient.businessBrief(config, stats)
                                                        .onSuccess { brief = it }
                                                        .onFailure { briefError = it.message ?: "生成失败，请重试" }
                                                } catch (e: Exception) {
                                                    briefError = e.message ?: "生成失败，请重试"
                                                } finally {
                                                    briefLoading = false
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                            val report = brief
                            if (report != null) {
                                Spacer(Modifier.height(12.dp))

                                // 折线图：近 7 天营业额（本地数据，模型负责解读）
                                Text(
                                    text = "近 7 天营业额",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaisonMuted
                                )
                                Spacer(Modifier.height(6.dp))
                                MiniLineChart(points = weekPoints)

                                if (soldToday.isNotEmpty()) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "今日销量 Top${minOf(5, soldToday.size)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaisonMuted
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    TopDishBars(items = soldToday.take(5))
                                }

                                Spacer(Modifier.height(12.dp))
                                if (report.headline.isNotBlank()) {
                                    Text(
                                        text = report.headline,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaisonGold
                                    )
                                }
                                if (report.trend.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = report.trend,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                                        lineHeight = 21.sp
                                    )
                                }
                                if (report.highlights.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "数据发现",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaisonMuted
                                    )
                                    report.highlights.forEach { item ->
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "· $item",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.86f),
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                                if (report.actions.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "建议动作",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaisonMuted
                                    )
                                    report.actions.forEachIndexed { index, item ->
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "${index + 1}. $item",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            }
                            if (briefError != null) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = briefError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                items(filtered, key = { it.id }) { dish ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DishArtwork(dish, Modifier.size(52.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = dish.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (dish.signature) {
                                    Spacer(Modifier.width(6.dp))
                                    SmallTag("招牌", MaisonGold)
                                }
                                if (!dish.available) {
                                    Spacer(Modifier.width(6.dp))
                                    SmallTag("已下架", MaterialTheme.colorScheme.error)
                                }
                                if (dish.soldOut) {
                                    Spacer(Modifier.width(6.dp))
                                    SmallTag("售罄", MaterialTheme.colorScheme.error)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${Categories.label(dish.category)} · ${money(dish.price)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaisonMuted
                                )
                                Spacer(Modifier.width(8.dp))
                                val soldQty = soldMap[dish.id] ?: 0
                                Text(
                                    text = "今日 $soldQty 份",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (soldQty > 0) MaisonGold else MaisonMuted
                                )
                                Spacer(Modifier.width(8.dp))
                                val summary = ratingMap[dish.id]
                                if (summary != null && summary.count > 0) {
                                    Text(
                                        text = "★ %.1f".format(summary.average),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaisonGold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (dish.soldOut) "恢复供应" else "今日沽清",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (dish.soldOut) MaisonGold else MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            scope.launch { repository.setDishSoldOut(dish.id, !dish.soldOut) }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Switch(
                            checked = dish.available,
                            onCheckedChange = { checked ->
                                scope.launch { repository.saveDish(dish.copy(available = checked)) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = androidx.compose.ui.graphics.Color(0xFF1A1409),
                                checkedTrackColor = MaisonGold,
                                uncheckedThumbColor = MaisonMuted,
                                uncheckedTrackColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable { editing = dish },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "编辑",
                                    tint = MaisonMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable { pendingDelete = dish },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "删除",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        DishEditorDialog(
            dish = Dish(
                id = "",
                name = "",
                nameEn = "",
                category = Categories.MAIN,
                price = 0,
                description = "",
                tags = "",
                available = true,
                signature = false
            ),
            isNew = true,
            onDismiss = { creating = false },
            onSave = { newDish ->
                scope.launch {
                    repository.saveDish(
                        newDish.copy(id = "d" + System.currentTimeMillis().toString(36))
                    )
                    creating = false
                }
            }
        )
    }

    editing?.let { dish ->
        DishEditorDialog(
            dish = dish,
            isNew = false,
            onDismiss = { editing = null },
            onSave = { updated ->
                scope.launch {
                    repository.saveDish(updated)
                    editing = null
                }
            }
        )
    }

    pendingDelete?.let { dish ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("删除「${dish.name}」？", color = MaterialTheme.colorScheme.onBackground) },
            text = { Text("删除后菜单里不再显示，历史订单里的记录会保留。", color = MaisonMuted) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.deleteDish(dish.id) }
                    pendingDelete = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消", color = MaisonMuted) }
            }
        )
    }
}

@Composable
private fun DishEditorDialog(
    dish: Dish,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (Dish) -> Unit
) {
    var name by remember { mutableStateOf(dish.name) }
    var nameEn by remember { mutableStateOf(dish.nameEn) }
    var category by remember { mutableStateOf(dish.category) }
    var priceText by remember { mutableStateOf(if (dish.price > 0) dish.price.toString() else "") }
    var description by remember { mutableStateOf(dish.description) }
    var detail by remember { mutableStateOf(dish.detail) }
    var tags by remember { mutableStateOf(dish.tags) }
    var available by remember { mutableStateOf(dish.available) }
    var signature by remember { mutableStateOf(dish.signature) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = {
            Text(
                text = if (isNew) "新增菜品" else "编辑菜品",
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(top = 4.dp)
            ) {
                EditorField("名称", name) { name = it.take(20) }
                Spacer(Modifier.height(10.dp))
                EditorField("英文名", nameEn) { nameEn = it.take(40) }
                Spacer(Modifier.height(10.dp))
                Text("分类", style = MaterialTheme.typography.bodySmall, color = MaisonMuted)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Categories.ordered) { key ->
                        ChoiceChip(Categories.label(key), category == key) { category = key }
                    }
                }
                Spacer(Modifier.height(10.dp))
                EditorField("价格（元）", priceText, KeyboardType.Number) {
                    priceText = it.filter { ch -> ch.isDigit() }.take(6)
                }
                Spacer(Modifier.height(10.dp))
                EditorField("描述", description, multiline = true) { description = it.take(80) }
                Spacer(Modifier.height(10.dp))
                EditorField("详细介绍（3–4 行，详情页展示）", detail, multiline = true) {
                    detail = it.take(240)
                }
                Spacer(Modifier.height(10.dp))
                EditorField("标签（逗号分隔）", tags) { tags = it.take(60) }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "在售",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = available,
                        onCheckedChange = { available = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = androidx.compose.ui.graphics.Color(0xFF1A1409),
                            checkedTrackColor = MaisonGold,
                            uncheckedThumbColor = MaisonMuted,
                            uncheckedTrackColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "设为招牌菜",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = signature,
                        onCheckedChange = { signature = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = androidx.compose.ui.graphics.Color(0xFF1A1409),
                            checkedTrackColor = MaisonGold,
                            uncheckedThumbColor = MaisonMuted,
                            uncheckedTrackColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            GoldButton(
                text = "保存",
                onClick = {
                    val price = priceText.toIntOrNull() ?: 0
                    when {
                        name.isBlank() -> error = "请填写菜品名称"
                        price <= 0 -> error = "请填写正确的价格"
                        else -> onSave(
                            dish.copy(
                                name = name.trim(),
                                nameEn = nameEn.trim(),
                                category = category,
                                price = price,
                                description = description.trim(),
                                detail = detail.trim(),
                                tags = tags.trim(),
                                available = available,
                                signature = signature
                            )
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = MaisonMuted) }
        }
    )
}

@Composable
private fun EditorField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    multiline: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, color = MaisonMuted) },
        singleLine = !multiline,
        minLines = if (multiline) 2 else 1,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = ImeAction.Next
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaisonGold,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
            cursorColor = MaisonGold
        )
    )
}

/* ------------------------- 近 7 天营业额趋势 ------------------------- */

@Composable
private fun WeekTrendChart(points: List<Pair<String, Int>>, modifier: Modifier = Modifier) {
    val max = (points.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        points.forEach { point ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((4 + 34 * point.second / max).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (point.second > 0) MaisonGold.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.outline
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = point.first,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaisonMuted
                )
            }
        }
    }
}

private fun weekStartMillis(): Long =
    java.time.LocalDate.now().minusDays(6)
        .atStartOfDay(java.time.ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

private fun buildWeekPoints(daily: List<DailyTotal>): List<Pair<String, Int>> {
    val byDay = daily.associate { it.day to it.total }
    return (6 downTo 0).map { offset ->
        val date = java.time.LocalDate.now().minusDays(offset.toLong())
        "${date.monthValue}/${date.dayOfMonth}" to (byDay[date.toString()] ?: 0)
    }
}

/** 今日 0 点的时间戳：今日营业、今日销量都从这一刻算起。 */
private fun startOfTodayMillis(): Long =
    java.time.LocalDate.now()
        .atStartOfDay(java.time.ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

/* ------------------------- 折线图（近 7 天营业额） ------------------------- */

@Composable
private fun MiniLineChart(points: List<Pair<String, Int>>, modifier: Modifier = Modifier) {
    val max = (points.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Column(modifier = modifier.fillMaxWidth()) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxWidth().height(112.dp)) {
            if (points.size < 2) return@Canvas
            val padTop = 12.dp.toPx()
            val padBottom = 8.dp.toPx()
            val usable = (size.height - padTop - padBottom).coerceAtLeast(1f)
            val stepX = size.width / (points.size - 1)
            val pts = points.mapIndexed { index, point ->
                androidx.compose.ui.geometry.Offset(
                    index * stepX,
                    padTop + usable * (1f - point.second.toFloat() / max)
                )
            }

            // 三条横向网格
            for (g in 0..2) {
                val y = padTop + usable * g / 2f
                drawLine(
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.07f),
                    start = androidx.compose.ui.geometry.Offset(0f, y),
                    end = androidx.compose.ui.geometry.Offset(size.width, y),
                    strokeWidth = 1f
                )
            }

            // 折线下方渐变
            val area = androidx.compose.ui.graphics.Path().apply {
                moveTo(pts.first().x, size.height)
                pts.forEach { lineTo(it.x, it.y) }
                lineTo(pts.last().x, size.height)
                close()
            }
            drawPath(
                path = area,
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(MaisonGold.copy(alpha = 0.32f), androidx.compose.ui.graphics.Color.Transparent)
                )
            )

            // 折线
            val line = androidx.compose.ui.graphics.Path().apply {
                moveTo(pts.first().x, pts.first().y)
                pts.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = line,
                color = MaisonGold,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 2.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            // 数据点
            pts.forEach { point ->
                drawCircle(color = MaisonGold, radius = 3.dp.toPx(), center = point)
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { point ->
                Text(
                    text = point.first,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaisonMuted,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/* ------------------------- 今日销量条形图 ------------------------- */

@Composable
private fun TopDishBars(items: List<DishSold>, modifier: Modifier = Modifier) {
    val max = (items.maxOfOrNull { it.qty } ?: 1).coerceAtLeast(1)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.dishName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.width(92.dp)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(item.qty.toFloat() / max)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaisonGold)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${item.qty} 份",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaisonGold
                )
            }
        }
    }
}
