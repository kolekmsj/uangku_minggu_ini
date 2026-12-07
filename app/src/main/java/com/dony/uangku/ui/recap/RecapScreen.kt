package com.dony.uangku.ui.recap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dony.uangku.domain.model.DailyExpensePoint
import com.dony.uangku.domain.model.LencanaCatalog
import com.dony.uangku.domain.model.WeeklySummary
import com.dony.uangku.util.CurrencyFormatter

@Composable
fun RecapScreen(
    summary: WeeklySummary?,
    onRefresh: () -> Unit,
    onCreateCard: () -> Unit
) {
    LaunchedEffect(Unit) { onRefresh() }

    if (summary == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Ringkasan Mingguan", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(summary.weekRangeLabel, fontSize = 13.sp, color = Color.Gray)
                }
                Button(onClick = onCreateCard) {
                    Text("Buat Kartu")
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Minggu Ini", color = Color.Gray)
                        Text(CurrencyFormatter.formatRp(summary.totalMingguIni), fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sisa / Selisih Budget", color = Color.Gray)
                        Text(
                            text = CurrencyFormatter.formatRp(summary.sisaBudget),
                            fontWeight = FontWeight.Bold,
                            color = if (summary.sisaBudget >= 0) Color(0xFF059669) else Color(0xFFDC2626)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kategori Terboros", color = Color.Gray)
                        Text(
                            "${summary.kategoriTerborosIkon} ${summary.kategoriTerborosNama} (${CurrencyFormatter.formatShort(summary.kategoriTerborosTotal)})",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Grafik Pengeluaran 7 Hari", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "Merah = melewati batas harian (${CurrencyFormatter.formatShort(summary.budgetHarian)})",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    WeeklyBarChart(
                        points = summary.dailyPoints,
                        dailyLimit = summary.budgetHarian
                    )
                }
            }
        }

        item {
            Text("Lencana Pencapaian", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        items(LencanaCatalog.all) { badge ->
            val unlocked = summary.lencanaList.any { it.kode == badge.kode }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (unlocked) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (unlocked) badge.ikon else "🔒", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(badge.nama, fontWeight = FontWeight.Bold)
                        Text(badge.deskripsi, fontSize = 12.sp, color = Color.Gray)
                    }
                    if (unlocked) {
                        Text("DIRAIH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(points: List<DailyExpensePoint>, dailyLimit: Long) {
    val maxVal = maxOf(points.maxOfOrNull { it.amount } ?: 0L, dailyLimit, 1L).toFloat()

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val barCount = points.size.coerceAtLeast(1)
            val space = size.width / (barCount * 2f)
            val barWidth = space

            val limitY = size.height * (1f - (dailyLimit.toFloat() / maxVal))
            drawLine(
                color = Color(0xFFF59E0B),
                start = Offset(0f, limitY),
                end = Offset(size.width, limitY),
                strokeWidth = 3f
            )

            points.forEachIndexed { index, point ->
                val ratio = (point.amount.toFloat() / maxVal).coerceIn(0.04f, 1f)
                val barHeight = size.height * ratio
                val left = (index * 2 + 0.5f) * space
                val top = size.height - barHeight

                drawRoundRect(
                    color = if (point.isOverBudget) Color(0xFFEF4444) else Color(0xFF10B981),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(pt.dayLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(CurrencyFormatter.formatShort(pt.amount), fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}
