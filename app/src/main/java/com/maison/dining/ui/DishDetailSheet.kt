package com.maison.dining.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.maison.dining.data.Categories
import com.maison.dining.data.Dish
import com.maison.dining.data.DishRatingSummary
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlin.math.roundToInt

/**
 * 菜品详情弹层：大图 + 详细介绍（3–4 行）+ 星级评分 + 加购。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DishDetailSheet(
    dish: Dish,
    summary: DishRatingSummary?,
    onRate: (Int) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var myRating by remember { mutableStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (dish.imageAsset.isNotBlank()) {
                    // 菜品图是 1:1 的方图：容器也用正方形，整张图完整显示，不会被裁掉上下
                    AsyncImage(
                        model = "file:///android_asset/images/${dish.imageAsset}",
                        contentDescription = dish.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Text(dish.name.take(1), fontSize = 44.sp, color = MaisonMuted)
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (dish.signature) {
                    Spacer(Modifier.width(8.dp))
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

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StarStrip(value = summary?.average ?: 0.0)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (summary != null && summary.count > 0) {
                        "%.1f 分 · %d 人评分".format(summary.average, summary.count)
                    } else {
                        "还没有评分，来做第一个"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = dish.detail.ifBlank { dish.description },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.86f),
                lineHeight = 23.sp
            )

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = money(dish.price),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaisonGold,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = Categories.label(dish.category),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }
            if (dish.tagList.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = dish.tagList.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = if (myRating == 0) "给这道菜打分" else "已评 $myRating 星，可再点一次修改",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { star ->
                    Text(
                        text = if (star <= myRating) "★" else "☆",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (star <= myRating) MaisonGold else MaisonMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                myRating = star
                                onRate(star)
                            }
                            .padding(4.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            if (dish.soldOut) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("今日售罄，明天再来", color = MaisonMuted)
                }
            } else {
                GoldButton(
                    text = "加入购物车 · ${money(dish.price)}",
                    onClick = { onAdd() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StarStrip(value: Double) {
    val rounded = value.roundToInt()
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        (1..5).forEach { i ->
            Text(
                text = if (i <= rounded) "★" else "☆",
                color = if (i <= rounded) MaisonGold else MaisonMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
