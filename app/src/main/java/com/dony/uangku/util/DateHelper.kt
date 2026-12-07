package com.dony.uangku.util

import java.text.SimpleDateFormat
import java.util.*

object DateHelper {
    private val localeId = Locale("id", "ID")

    fun startOfWeekEpoch(referenceEpoch: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance(localeId).apply {
            timeInMillis = referenceEpoch
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun weekRangeEpoch(referenceEpoch: Long = System.currentTimeMillis()): Pair<Long, Long> {
        val start = startOfWeekEpoch(referenceEpoch)
        val end = Calendar.getInstance(localeId).apply {
            timeInMillis = start
            add(Calendar.DAY_OF_YEAR, 6)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
        return start to end
    }

    fun previousWeekRangeEpoch(): Pair<Long, Long> {
        val lastWeekRef = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)
        return weekRangeEpoch(lastWeekRef)
    }

    fun todayRangeEpoch(): Pair<Long, Long> {
        val start = Calendar.getInstance(localeId).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = Calendar.getInstance(localeId).apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
        return start to end
    }

    fun dayRangeInCurrentWeek(dayOffsetFromMonday: Int): Pair<Long, Long> {
        val start = Calendar.getInstance(localeId).apply {
            timeInMillis = startOfWeekEpoch()
            add(Calendar.DAY_OF_YEAR, dayOffsetFromMonday)
        }.timeInMillis
        val end = Calendar.getInstance(localeId).apply {
            timeInMillis = start
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
        return start to end
    }

    fun shortDayName(offsetFromMonday: Int): String {
        return listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").getOrElse(offsetFromMonday) { "" }
    }

    fun formatWeekRangeLabel(): String {
        val (s, e) = weekRangeEpoch()
        val fmt = SimpleDateFormat("d MMM", localeId)
        val yearFmt = SimpleDateFormat("yyyy", localeId)
        return "${fmt.format(Date(s))} – ${fmt.format(Date(e))} ${yearFmt.format(Date(e))}"
    }

    fun formatTime(epoch: Long): String {
        return SimpleDateFormat("EEE, HH:mm", localeId).format(Date(epoch))
    }

    fun isSameDay(epoch1: Long, epoch2: Long): Boolean {
        if (epoch1 <= 0L || epoch2 <= 0L) return false
        val c1 = Calendar.getInstance().apply { timeInMillis = epoch1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = epoch2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    fun isYesterday(lastEpoch: Long, nowEpoch: Long): Boolean {
        if (lastEpoch <= 0L) return false
        val yesterday = Calendar.getInstance().apply {
            timeInMillis = nowEpoch
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis
        return isSameDay(lastEpoch, yesterday)
    }
}
