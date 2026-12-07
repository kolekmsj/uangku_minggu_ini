package com.dony.uangku.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dony.uangku.data.local.BudgetEntity
import com.dony.uangku.data.local.PengeluaranDenganKategori
import com.dony.uangku.data.local.PengeluaranEntity
import com.dony.uangku.data.local.StreakEntity
import com.dony.uangku.domain.model.CatatResult
import com.dony.uangku.util.CurrencyFormatter
import com.dony.uangku.util.DateHelper

@Composable
fun HomeScreen(
    todayTotal: Long,
    weekTotal: Long,
    budget: BudgetEntity,
    streak: StreakEntity,
    transactions: List<PengeluaranDenganKategori>,
    lastCatatResult: CatatResult?,
    onDismissPopup: () -> Unit,
    onNavigateInput: () -> Unit,
    onNavigateCard: () -> Unit,
    onDeleteTransaction: (PengeluaranEntity) -> Unit
) {
    val sisaHarian = budget.budgetHarian - todayTotal
    val isHemat = sisaHarian >= 0

    val infiniteTransition = rememberInfiniteTransition(label = "mascot")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotScale"
    )

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateInput,
                icon = { Icon(Icons.Default.Add, contentDescription = "Catat") },
                text = { Text("Catat 10 Detik", fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFFEDD5)
                    ) {
                        Text(
                            text = "🔥 Streak: ${streak.jumlahHari} hari",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9A3412)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Text(
                            text = "⚡ ${streak.xpTotal} XP",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(visible = lastCatatResult != null) {
                    lastCatatResult?.let { res ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "🎉 +${res.xpGained} XP Tercatat!",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF065F46)
                                    )
                                    val msg = res.unlockedBadge?.let {
                                        "Lencana baru terbuka: ${it.ikon} ${it.nama}!"
                                    } ?: if (res.isUnderDailyBudget) {
                                        "Mantap! Masih aman di bawah jatah harian."
                                    } else {
                                        "Hari ini lewat jatah harian, besok gas hemat lagi ya!"
                                    }
                                    Text(text = msg, fontSize = 13.sp, color = Color(0xFF047857))
                                }
                                TextButton(onClick = onDismissPopup) {
                                    Text("OK", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isHemat) MaterialTheme.colorScheme.primaryContainer else Color(0xFFFEE2E2)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .scale(scale)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isHemat) "🐱💰" else "😿💸",
                                fontSize = 38.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isHemat) "Sisa jatah hari ini" else "Over budget hari ini",
                            fontSize = 14.sp,
                            color = if (isHemat) Color(0xFF065F46) else Color(0xFF991B1B)
                        )
                        Text(
                            text = CurrencyFormatter.formatRp(kotlin.math.abs(sisaHarian)),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isHemat) Color(0xFF065F46) else Color(0xFFB91C1C)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Terpakai hari ini: ${CurrencyFormatter.formatRp(todayTotal)} / ${CurrencyFormatter.formatRp(budget.budgetHarian)}",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            item {
                val progress = if (budget.budgetMingguan > 0) {
                    (weekTotal.toFloat() / budget.budgetMingguan.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Pengeluaran Minggu Ini", fontSize = 13.sp, color = Color.Gray)
                                Text(
                                    text = "${CurrencyFormatter.formatRp(weekTotal)} / ${CurrencyFormatter.formatRp(budget.budgetMingguan)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            FilledTonalButton(onClick = onNavigateCard) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kartu 9:16")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = if (weekTotal <= budget.budgetMingguan) MaterialTheme.colorScheme.primary else Color(0xFFEF4444)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Catatan Minggu Ini (${transactions.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            if (transactions.isEmpty()) {
                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Text(
                            text = "Belum ada pengeluaran minggu ini. Tap tombol + di bawah untuk check-in 10 detik!",
                            modifier = Modifier.padding(20.dp),
                            color = Color.Gray
                        )
                    }
                }
            } else {
                items(transactions, key = { it.pengeluaran.id }) { item ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.kategori.ikon, fontSize = 26.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.kategori.nama, fontWeight = FontWeight.SemiBold)
                                val sub = buildString {
                                    append(DateHelper.formatTime(item.pengeluaran.tanggal))
                                    if (!item.pengeluaran.catatan.isNullOrBlank()) {
                                        append(" • ${item.pengeluaran.catatan}")
                                    }
                                }
                                Text(sub, fontSize = 12.sp, color = Color.Gray)
                            }
                            Text(
                                text = CurrencyFormatter.formatRp(item.pengeluaran.nominal),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { onDeleteTransaction(item.pengeluaran) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}
