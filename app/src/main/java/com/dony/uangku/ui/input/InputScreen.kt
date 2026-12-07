package com.dony.uangku.ui.input

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dony.uangku.data.local.KategoriEntity
import com.dony.uangku.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    categories: List<KategoriEntity>,
    onBack: () -> Unit,
    onSave: (kategoriId: Long, nominal: Long, catatan: String?) -> Unit
) {
    var amountText by remember { mutableStateOf("0") }
    var selectedCategoryId by remember(categories) {
        mutableStateOf(categories.firstOrNull()?.id ?: 1L)
    }
    var note by remember { mutableStateOf("") }

    val nominal = amountText.toLongOrNull() ?: 0L

    fun appendDigit(d: String) {
        if (amountText.length >= 10) return
        amountText = if (amountText == "0") {
            if (d == "0" || d == "000") "0" else d
        } else {
            amountText + d
        }
    }

    fun backspace() {
        amountText = if (amountText.length <= 1) "0" else amountText.dropLast(1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catat Cepat (10 Detik)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("Nominal Pengeluaran", fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            text = CurrencyFormatter.formatRp(nominal),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Text("Pilih Kategori", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { kat ->
                        val selected = kat.id == selectedCategoryId
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategoryId = kat.id },
                            label = { Text("${kat.ikon} ${kat.nama}") }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Catatan opsional (mis. Kopi susu, Nasi padang)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("000", "0", "DEL")
                )
                for (row in rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (key in row) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        if (key == "DEL") backspace() else appendDigit(key)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "DEL") {
                                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Hapus")
                                } else {
                                    Text(key, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (nominal > 0L) {
                            onSave(selectedCategoryId, nominal, note)
                        }
                    },
                    enabled = nominal > 0L,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Simpan & Klaim +XP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
