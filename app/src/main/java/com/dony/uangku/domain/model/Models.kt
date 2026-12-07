package com.dony.uangku.domain.model

enum class CardTemplate(val title: String, val subtitle: String) {
    MINIMALIS("Minimalis", "Bersih & elegan"),
    STRUK("Struk Belanja", "Estetik ala kasir"),
    RETRO("Retro 90s", "Gaya kaset & pop"),
    NEON("Neon Cyber", "Gelap & menyala"),
    SKOR("Skor Game", "Level & XP harian"),
    BEFORE_AFTER("Before vs After", "Perbandingan minggu lalu"),
    QUOTE("Quote Hemat", "Motivasi santai")
}

data class CatatResult(
    val xpGained: Int,
    val currentStreak: Int,
    val isUnderDailyBudget: Boolean,
    val unlockedBadge: LencanaInfo?
)

data class LencanaInfo(
    val kode: String,
    val nama: String,
    val ikon: String,
    val deskripsi: String
)

object LencanaCatalog {
    val all = listOf(
        LencanaInfo("check_in_pertama", "Langkah Awal", "🌱", "Catat pengeluaran pertamamu"),
        LencanaInfo("hemat_3_hari", "Hemat 3 Hari", "🔥", "3 hari berturut-turut di bawah budget"),
        LencanaInfo("hemat_7_hari", "Hemat 7 Hari", "🏆", "Seminggu penuh anti boncos!"),
        LencanaInfo("hemat_14_hari", "Master Hemat", "👑", "14 hari streak hemat tanpa putus"),
        LencanaInfo("xp_500", "Sultan XP", "⚡", "Kumpulkan 500 XP disiplin finansial")
    )

    fun find(kode: String): LencanaInfo? = all.find { it.kode == kode }
}

data class DailyExpensePoint(
    val dayLabel: String,
    val amount: Long,
    val isOverBudget: Boolean
)

data class CategorySpend(
    val nama: String,
    val ikon: String,
    val warnaHex: String,
    val total: Long
)

data class WeeklySummary(
    val weekRangeLabel: String,
    val totalMingguIni: Long,
    val totalMingguLalu: Long,
    val budgetMingguan: Long,
    val budgetHarian: Long,
    val sisaBudget: Long,
    val persenHemat: Int,
    val streakHari: Int,
    val xpTotal: Int,
    val kategoriTerborosNama: String,
    val kategoriTerborosIkon: String,
    val kategoriTerborosTotal: Long,
    val dailyPoints: List<DailyExpensePoint>,
    val categoryBreakdown: List<CategorySpend>,
    val lencanaList: List<LencanaInfo>
)
