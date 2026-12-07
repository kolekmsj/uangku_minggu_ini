package com.dony.uangku.data.repository

import com.dony.uangku.data.local.*
import com.dony.uangku.domain.model.*
import com.dony.uangku.util.DateHelper
import kotlinx.coroutines.flow.*

class UangkuRepository(
    private val dao: UangkuDao,
    private val settingsStore: SettingsDataStore
) {
    val settings: Flow<UserSettings> = settingsStore.settingsFlow
    val allKategori: Flow<List<KategoriEntity>> = dao.observeAllKategori()
    val streakFlow: Flow<StreakEntity> = dao.observeStreak().map {
        it ?: StreakEntity(1, 0L, 0, 0)
    }
    val pencapaianFlow: Flow<List<PencapaianEntity>> = dao.observePencapaian()

    suspend fun seedInitialData() {
        if (dao.countKategori() == 0) {
            dao.insertAllKategori(
                listOf(
                    KategoriEntity(nama = "Makan & Minum", ikon = "🍔", warna = "#FF7043", bawaan = true),
                    KategoriEntity(nama = "Transport", ikon = "🛵", warna = "#42A5F5", bawaan = true),
                    KategoriEntity(nama = "Jajan & Kopi", ikon = "🧋", warna = "#AB47BC", bawaan = true),
                    KategoriEntity(nama = "Belanja", ikon = "🛍️", warna = "#EC407A", bawaan = true),
                    KategoriEntity(nama = "Tagihan & Pulsa", ikon = "⚡", warna = "#FFA726", bawaan = true),
                    KategoriEntity(nama = "Hiburan", ikon = "🎮", warna = "#26A69A", bawaan = true),
                    KategoriEntity(nama = "Lainnya", ikon = "📦", warna = "#78909C", bawaan = true)
                )
            )
        }
        val monday = DateHelper.startOfWeekEpoch()
        if (dao.getBudgetMingguOnce(monday) == null) {
            val s = settingsStore.settingsFlow.first()
            dao.upsertBudget(
                BudgetEntity(
                    mingguMulai = monday,
                    budgetHarian = s.defaultBudgetHarian,
                    budgetMingguan = s.defaultBudgetMingguan
                )
            )
        }
        if (dao.getStreakOnce() == null) {
            dao.upsertStreak(StreakEntity(1, 0L, 0, 0))
        }
    }

    fun observeTodayTotal(): Flow<Long> {
        val (start, end) = DateHelper.todayRangeEpoch()
        return dao.observeTotalRange(start, end)
    }

    fun observeWeekTotal(): Flow<Long> {
        val (start, end) = DateHelper.weekRangeEpoch()
        return dao.observeTotalRange(start, end)
    }

    fun observeWeekTransactions(): Flow<List<PengeluaranDenganKategori>> {
        val (start, end) = DateHelper.weekRangeEpoch()
        return dao.observePengeluaranRange(start, end)
    }

    fun observeActiveBudget(): Flow<BudgetEntity> {
        val monday = DateHelper.startOfWeekEpoch()
        return combine(
            dao.observeBudgetMinggu(monday),
            settingsStore.settingsFlow
        ) { budget, s ->
            budget ?: BudgetEntity(
                mingguMulai = monday,
                budgetHarian = s.defaultBudgetHarian,
                budgetMingguan = s.defaultBudgetMingguan
            )
        }
    }

    suspend fun saveBudget(harian: Long, mingguan: Long) {
        settingsStore.updateBudget(harian, mingguan)
        val monday = DateHelper.startOfWeekEpoch()
        val existing = dao.getBudgetMingguOnce(monday)
        dao.upsertBudget(
            BudgetEntity(
                id = existing?.id ?: 0,
                mingguMulai = monday,
                budgetHarian = harian,
                budgetMingguan = mingguan
            )
        )
    }

    suspend fun catatPengeluaran(kategoriId: Long, nominal: Long, catatan: String?): CatatResult {
        val now = System.currentTimeMillis()
        dao.insertPengeluaran(
            PengeluaranEntity(
                tanggal = now,
                kategoriId = kategoriId,
                nominal = nominal,
                catatan = catatan?.takeIf { it.isNotBlank() }
            )
        )
        return evaluasiStreakDanXp(now)
    }

    suspend fun hapusPengeluaran(entity: PengeluaranEntity) {
        dao.deletePengeluaran(entity)
    }

    private suspend fun evaluasiStreakDanXp(nowEpoch: Long): CatatResult {
        val (todayStart, todayEnd) = DateHelper.todayRangeEpoch()
        val totalHariIni = dao.getTotalRangeOnce(todayStart, todayEnd)
        val monday = DateHelper.startOfWeekEpoch()
        val budget = dao.getBudgetMingguOnce(monday)
        val budgetHarian = budget?.budgetHarian ?: settingsStore.settingsFlow.first().defaultBudgetHarian

        val currentStreak = dao.getStreakOnce() ?: StreakEntity(1, 0L, 0, 0)
        val sudahCheckInHariIni = DateHelper.isSameDay(currentStreak.tanggalTerakhir, nowEpoch)
        val masihHemat = totalHariIni <= budgetHarian

        var xpDidapat = 15
        var hariBaru = currentStreak.jumlahHari
        var lencanaBaru: LencanaInfo? = null

        if (!sudahCheckInHariIni) {
            if (masihHemat) {
                val lanjutKemarin = DateHelper.isYesterday(currentStreak.tanggalTerakhir, nowEpoch)
                hariBaru = if (lanjutKemarin) currentStreak.jumlahHari + 1 else 1
                xpDidapat += 35
            } else {
                hariBaru = 0
            }
        } else if (!masihHemat && hariBaru > 0) {
            hariBaru = (hariBaru - 1).coerceAtLeast(0)
        }

        val xpTotalBaru = currentStreak.xpTotal + xpDidapat
        dao.upsertStreak(
            StreakEntity(
                id = 1,
                tanggalTerakhir = nowEpoch,
                jumlahHari = hariBaru,
                xpTotal = xpTotalBaru
            )
        )

        val kandidat = listOfNotNull(
            "check_in_pertama".takeIf { true },
            "hemat_3_hari".takeIf { hariBaru >= 3 },
            "hemat_7_hari".takeIf { hariBaru >= 7 },
            "hemat_14_hari".takeIf { hariBaru >= 14 },
            "xp_500".takeIf { xpTotalBaru >= 500 }
        )
        for (kode in kandidat) {
            if (dao.hasLencana(kode) == 0) {
                dao.insertPencapaian(PencapaianEntity(kodeLencana = kode, tanggalDiraih = nowEpoch))
                lencanaBaru = LencanaCatalog.find(kode)
                break
            }
        }

        return CatatResult(
            xpGained = xpDidapat,
            currentStreak = hariBaru,
            isUnderDailyBudget = masihHemat,
            unlockedBadge = lencanaBaru
        )
    }

    suspend fun getWeeklySummary(): WeeklySummary {
        val (weekStart, weekEnd) = DateHelper.weekRangeEpoch()
        val (prevStart, prevEnd) = DateHelper.previousWeekRangeEpoch()

        val transaksiMingguIni = dao.getPengeluaranRangeOnce(weekStart, weekEnd)
        val totalMingguIni = transaksiMingguIni.sumOf { it.pengeluaran.nominal }
        val totalMingguLalu = dao.getTotalRangeOnce(prevStart, prevEnd)

        val monday = DateHelper.startOfWeekEpoch()
        val budget = dao.getBudgetMingguOnce(monday)
        val s = settingsStore.settingsFlow.first()
        val budgetMingguan = budget?.budgetMingguan ?: s.defaultBudgetMingguan
        val budgetHarian = budget?.budgetHarian ?: s.defaultBudgetHarian

        val selisihBudget = budgetMingguan - totalMingguIni
        val persenHemat = if (budgetMingguan > 0) {
            ((selisihBudget.toDouble() / budgetMingguan.toDouble()) * 100.0).toInt()
        } else 0

        val harianList = (0..6).map { dayOffset ->
            val (dStart, dEnd) = DateHelper.dayRangeInCurrentWeek(dayOffset)
            val totalHari = transaksiMingguIni
                .filter { it.pengeluaran.tanggal in dStart..dEnd }
                .sumOf { it.pengeluaran.nominal }
            DailyExpensePoint(
                dayLabel = DateHelper.shortDayName(dayOffset),
                amount = totalHari,
                isOverBudget = totalHari > budgetHarian
            )
        }

        val perKategori = transaksiMingguIni
            .groupBy { it.kategori }
            .mapValues { entry -> entry.value.sumOf { it.pengeluaran.nominal } }
            .toList()
            .sortedByDescending { it.second }

        val terboros = perKategori.firstOrNull()
        val streak = dao.getStreakOnce() ?: StreakEntity(1, 0L, 0, 0)
        val lencana = dao.observePencapaian().first().mapNotNull { LencanaCatalog.find(it.kodeLencana) }

        return WeeklySummary(
            weekRangeLabel = DateHelper.formatWeekRangeLabel(),
            totalMingguIni = totalMingguIni,
            totalMingguLalu = totalMingguLalu,
            budgetMingguan = budgetMingguan,
            budgetHarian = budgetHarian,
            sisaBudget = selisihBudget,
            persenHemat = persenHemat,
            streakHari = streak.jumlahHari,
            xpTotal = streak.xpTotal,
            kategoriTerborosNama = terboros?.first?.nama ?: "Belum ada",
            kategoriTerborosIkon = terboros?.first?.ikon ?: "✨",
            kategoriTerborosTotal = terboros?.second ?: 0L,
            dailyPoints = harianList,
            categoryBreakdown = perKategori.map { CategorySpend(it.first.nama, it.first.ikon, it.first.warna, it.second) },
            lencanaList = lencana
        )
    }
}
