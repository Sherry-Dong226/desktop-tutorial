package com.maison.dining.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maison.dining.data.Reservation
import com.maison.dining.data.ReservationStatus
import com.maison.dining.ui.EmptyState
import com.maison.dining.ui.MaisonTopBar
import com.maison.dining.ui.OutlineButton
import com.maison.dining.ui.StatusPill
import com.maison.dining.ui.rememberRepository
import com.maison.dining.ui.theme.MaisonGold
import com.maison.dining.ui.theme.MaisonMuted
import kotlinx.coroutines.launch

@Composable
fun ReservationsScreen(onBack: () -> Unit) {
    val repository = rememberRepository()
    val reservations by repository.reservations.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var pendingDelete by remember { mutableStateOf<Reservation?>(null) }
    var pendingCancel by remember { mutableStateOf<Reservation?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        MaisonTopBar(title = "我的订座", subtitle = "RESERVATIONS", onBack = onBack)

        if (reservations.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.EventSeat,
                title = "还没有订座",
                description = "在首页点「订座」，选门店、日期和人数，提交后会出现在这里。",
                actionText = "返回",
                onAction = onBack
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reservations, key = { it.id }) { reservation ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${reservation.date}  ${reservation.time}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${reservation.store} · ${reservation.guests} 位",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaisonMuted
                                )
                            }
                            StatusPill(reservation.status)
                        }
                        if (reservation.note.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "备注：${reservation.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaisonMuted
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (reservation.status == ReservationStatus.WAITING) {
                                OutlineButton(
                                    text = "标记到店",
                                    onClick = {
                                        scope.launch {
                                            repository.updateReservationStatus(
                                                reservation.id,
                                                ReservationStatus.ARRIVED
                                            )
                                        }
                                    }
                                )
                                OutlineButton(
                                    text = "取消订座",
                                    onClick = { pendingCancel = reservation },
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                OutlineButton(
                                    text = "删除记录",
                                    onClick = { pendingDelete = reservation },
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingCancel?.let { reservation ->
        AlertDialog(
            onDismissRequest = { pendingCancel = null },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("取消这次订座？", color = MaterialTheme.colorScheme.onBackground) },
            text = {
                Text(
                    "${reservation.date} ${reservation.time} · ${reservation.store}",
                    color = MaisonMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repository.updateReservationStatus(reservation.id, ReservationStatus.CANCELED)
                    }
                    pendingCancel = null
                }) { Text("确认取消", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancel = null }) { Text("再想想", color = MaisonMuted) }
            }
        )
    }

    pendingDelete?.let { reservation ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("删除这条记录？", color = MaterialTheme.colorScheme.onBackground) },
            text = { Text("删除后不可恢复。", color = MaisonMuted) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.deleteReservation(reservation.id) }
                    pendingDelete = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消", color = MaisonMuted) }
            }
        )
    }
}
