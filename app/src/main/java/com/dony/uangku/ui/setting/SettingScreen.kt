package com.dony.uangku.ui.setting

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dony.uangku.data.repository.UserSettings
import com.dony.uangku.util.ReminderWorker

@Composable
fun SettingScreen(
    settings: UserSettings,
    onSaveBudget: (harian: Long, mingguan: Long) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onUpdateReminder: (enabled: Boolean, hour: Int, minute: Int) -> Unit
) {
    val context = LocalContext.current
    var harianInput by remember(settings.defaultBudgetHarian) {
        mutableStateOf(settings.defaultBudgetHarian.toString())
    }
    var mingguanInput by remember(settings.defaultBudgetMingguan) {
        mutableStateOf(settings.defaultBudgetMingguan.toString())
    }
    var reminderEnabled by remember(settings.reminderEnabled) {
        mutableStateOf(settings.reminderEnabled)
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderWorker.scheduleDailyReminder(context, true, settings.reminderHour, settings.reminderMinute)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Pengaturan Budget & Aplikasi", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Card(shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Target Budget (Rupiah)", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = harianInput,
                    onValueChange = { harianInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Budget Harian (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = mingguanInput,
                    onValueChange = { mingguanInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Budget Mingguan (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(
                    onClick = {
                        val h = harianInput.toLongOrNull() ?: 50_000L
                        val m = mingguanInput.toLongOrNull() ?: (h * 7)
                        onSaveBudget(h, m)
                        Toast.makeText(context, "Budget diperbarui!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Target Budget")
                }
            }
        }

        Card(shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Mode Gelap (Dark Theme)", fontWeight = FontWeight.SemiBold)
                        Text("Nyaman di mata saat catat malam hari", fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.darkTheme,
                        onCheckedChange = onToggleTheme
                    )
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pengingat Check-in Harian", fontWeight = FontWeight.SemiBold)
                        Text("Notifikasi rutin pukul ${String.format("%02d:%02d", settings.reminderHour, settings.reminderMinute)}", fontSize = 12.sp)
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { checked ->
                            reminderEnabled = checked
                            onUpdateReminder(checked, settings.reminderHour, settings.reminderMinute)
                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                ReminderWorker.scheduleDailyReminder(context, checked, settings.reminderHour, settings.reminderMinute)
                            }
                        }
                    )
                }
            }
        }
    }
}
