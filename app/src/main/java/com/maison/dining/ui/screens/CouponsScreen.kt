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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.data.Coupon
import com.maison.dining.data.CouponCatalog
import com.maison.dining.data.CouponStatus
import com.maison.dining.data.CouponTemplate
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.ErrorCard
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.SmallTag
import com.maison.dining.ui.money
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlinx.coroutines.launch

@Composable
fun CouponsScreen(onBack: () -> Unit) {
    val repository = rememberRepository()
    val member by repository.member.collectAsStateWithLifecycle(null)
    val coupons by repository.coupons.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()

    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val points = member?.points ?: 0

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(title = "我的优惠券", subtitle = "COUPONS", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MaisonCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SectionHeader(title = "我的积分", eyebrow = "POINTS")
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$points",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaisonGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "分",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaisonMuted
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "每消费 ¥10 得 1 分；积分可以直接兑换下面的优惠券，结算时抵扣。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaisonMuted
                        )
                    }
                }
            }

            item { SectionHeader(title = "用积分兑换", eyebrow = "REDEEM") }

            items(CouponCatalog.all) { template ->
                TemplateCard(
                    template = template,
                    points = points,
                    onRedeem = {
                        scope.launch {
                            try {
                                val coupon = repository.redeemCoupon(template)
                                message = "已兑换「${coupon.title}」，券号 ${coupon.code}"
                                error = null
                            } catch (e: Exception) {
                                error = e.message ?: "兑换失败，请稍后重试"
                                message = null
                            }
                        }
                    }
                )
            }

            if (message != null) {
                item {
                    Text(
                        text = message!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaisonGold
                    )
                }
            }
            if (error != null) {
                item { ErrorCard(message = error!!) }
            }

            item { SectionHeader(title = "我的券", eyebrow = "MY COUPONS") }

            if (coupons.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.ConfirmationNumber,
                        title = "还没有优惠券",
                        description = "用上面的积分为自己换一张，结算时就能直接抵扣。"
                    )
                }
            } else {
                items(coupons, key = { it.id }) { coupon -> CouponRow(coupon) }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun TemplateCard(template: CouponTemplate, points: Int, onRedeem: () -> Unit) {
    val affordable = points >= template.pointsCost
    MaisonCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (template.type == "percent") {
                        "满 ¥${template.minSpend} 可用 · ${template.value / 10.0} 折"
                    } else {
                        "满 ¥${template.minSpend} 可用 · 立减 ¥${template.value}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaisonMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${template.pointsCost} 积分" + if (!affordable) "（还差 ${template.pointsCost - points} 分）" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (affordable) MaisonGold else MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.width(10.dp))
            if (affordable) {
                GoldButton(text = "兑换", onClick = onRedeem)
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text("积分不足", color = MaisonMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun CouponRow(coupon: Coupon) {
    val usable = coupon.status == CouponStatus.USABLE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                1.dp,
                if (usable) MaisonGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = coupon.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (usable) MaterialTheme.colorScheme.onBackground else MaisonMuted
                )
                Spacer(Modifier.width(8.dp))
                SmallTag(
                    text = coupon.status,
                    color = if (usable) MaisonGold else MaisonMuted
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = coupon.ruleText,
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "券号 ${coupon.code} · ${coupon.pointsCost} 积分兑换",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
        }
    }
}
