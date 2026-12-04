package com.maison.dining.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.data.TablePlan
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.maison.dining.ui.ChoiceChip
import com.maison.dining.ui.GoldButton
import com.maison.dining.ui.MaisonCard
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.SectionHeader
import com.maison.dining.ui.StepButton
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import com.maison.dining.util.Notifications
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val stores = listOf("外滩源店", "静安店", "西湖店")
private val times = listOf("11:30", "12:00", "12:30", "17:30", "18:00", "18:30", "19:00", "19:30", "20:00")

@Composable
fun ReservationScreen(onBack: () -> Unit, onDone: () -> Unit) {
    val repository = rememberRepository()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val days = remember {
        (1..14).map { offset ->
            val date = LocalDate.now().plusDays(offset.toLong())
            date to date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA)
        }
    }
    var store by remember { mutableStateOf(stores.first()) }
    var date by remember { mutableStateOf(days.first().first) }
    var time by remember { mutableStateOf("18:30") }
    var guests by remember { mutableIntStateOf(2) }
    var note by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }

    // 当前门店 + 日期 + 时段的已有订座，用来算余位
    val isoDate = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val slotReservations by repository.reservationsAt(store, isoDate, time)
        .collectAsStateWithLifecycle(emptyList())
    val takenByKind = remember(slotReservations) {
        slotReservations.groupingBy { TablePlan.kindOf(it.guests) }.eachCount()
    }
    val chosenKind = TablePlan.kindFor(guests)
    val chosenLeft = (chosenKind.total - (takenByKind[chosenKind.key] ?: 0)).coerceAtLeast(0)

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(title = "在线订座", subtitle = "RESERVATION", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            SectionHeader(title = "选择门店", eyebrow = "STORE")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                stores.forEach { value ->
                    ChoiceChip(value, store == value) { store = value }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "日期", eyebrow = "DATE")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(days.size) { index ->
                    val (value, weekday) = days[index]
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ChoiceChip(
                            text = value.format(DateTimeFormatter.ofPattern("MM-dd")) + " " + weekday,
                            selected = date == value
                        ) { date = value }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "时间", eyebrow = "TIME")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                times.take(4).forEach { value ->
                    ChoiceChip(value, time == value) { time = value }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                times.drop(4).forEach { value ->
                    ChoiceChip(value, time == value) { time = value }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "余位", eyebrow = "TABLES")
            Spacer(Modifier.height(4.dp))
            Text(
                text = "当前时段还能订的桌位（已扣除其他客人的订座）",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TablePlan.kinds.forEach { kind ->
                    val taken = takenByKind[kind.key] ?: 0
                    val left = (kind.total - taken).coerceAtLeast(0)
                    val selected = chosenKind.key == kind.key
                    val enabled = left > 0
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) MaisonGold.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                if (selected) MaisonGold else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = enabled) { guests = kind.seats.coerceAtMost(12) }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = kind.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (enabled) MaterialTheme.colorScheme.onBackground else MaisonMuted
                        )
                        Text(
                            text = kind.hint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaisonMuted
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (enabled) "余 $left / ${kind.total}" else "已订满",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (!enabled) MaterialTheme.colorScheme.error
                            else if (left <= 1) MaisonGold
                            else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "人数", eyebrow = "GUESTS")
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepButton("−", guests > 1, onClick = { guests -= 1 })
                Text(
                    text = "$guests 位",
                    modifier = Modifier.width(70.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                StepButton("+", guests < 12, { guests += 1 }, filled = true)
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "备注", eyebrow = "NOTE")
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(80) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("例如：靠窗位置、有小朋友同行", color = MaisonMuted, style = MaterialTheme.typography.bodyMedium)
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

            Spacer(Modifier.height(20.dp))
            MaisonCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$store · ${date.format(DateTimeFormatter.ofPattern("MM-dd"))} $time",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$guests 位 · 我们将为你保留 15 分钟",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaisonMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            GoldButton(
                text = if (submitting) "正在提交…" else "确认订座",
                onClick = {
                    if (submitting) return@GoldButton
                    submitting = true
                    scope.launch {
                        repository.addReservation(
                            date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                            time = time,
                            guests = guests,
                            store = store,
                            note = note
                        )
                        Notifications.reservationCreated(
                            context,
                            date.format(DateTimeFormatter.ofPattern("MM-dd")),
                            time
                        )
                        submitting = false
                        showSuccess = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = chosenLeft > 0 && !submitting,
                loading = submitting
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (chosenLeft > 0) "提交后会写入本机数据库，可在「我的订座」里查看或取消。"
                else "当前时段${chosenKind.label}已订满，换一个时段或桌型即可继续。",
                style = MaterialTheme.typography.bodySmall,
                color = MaisonMuted
            )
        }
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("订座已提交", color = MaterialTheme.colorScheme.onBackground) },
            text = {
                Text(
                    "$store · ${date.format(DateTimeFormatter.ofPattern("MM-dd"))} $time · $guests 位\n到店报手机号即可。",
                    color = MaisonMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSuccess = false
                    onDone()
                }) { Text("查看我的订座", color = MaisonGold) }
            }
        )
    }
}
