package com.dony.uangku.util

import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.dony.uangku.domain.model.CardTemplate
import com.dony.uangku.domain.model.WeeklySummary

object CardRenderer {
    private const val WIDTH = 1080
    private const val HEIGHT = 1920

    fun renderBitmap(summary: WeeklySummary, template: CardTemplate): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        when (template) {
            CardTemplate.MINIMALIS -> drawMinimalis(canvas, summary)
            CardTemplate.STRUK -> drawStruk(canvas, summary)
            CardTemplate.RETRO -> drawRetro(canvas, summary)
            CardTemplate.NEON -> drawNeon(canvas, summary)
            CardTemplate.SKOR -> drawSkor(canvas, summary)
            CardTemplate.BEFORE_AFTER -> drawBeforeAfter(canvas, summary)
            CardTemplate.QUOTE -> drawQuote(canvas, summary)
        }
        return bitmap
    }

    private fun drawMascotBadge(canvas: Canvas, cx: Float, cy: Float, radius: Float, happy: Boolean, accentColor: Int) {
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawCircle(cx, cy, radius, circlePaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        canvas.drawCircle(cx, cy, radius - 8f, ringPaint)

        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = radius * 1.15f
            textAlign = Paint.Align.CENTER
        }
        val mascotEmoji = if (happy) "🐱💰" else "😿💸"
        canvas.drawText(mascotEmoji, cx, cy + (radius * 0.38f), emojiPaint)
    }

    private fun drawMinimalis(canvas: Canvas, s: WeeklySummary) {
        canvas.drawColor(Color.parseColor("#FAF9F6"))

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(80f, 160f, 1000f, 1740f), 48f, 48f, cardPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5E7EB")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(80f, 160f, 1000f, 1740f), 48f, 48f, borderPaint)

        drawMascotBadge(canvas, 540f, 340f, 110f, s.sisaBudget >= 0, Color.parseColor("#E8F5E9"))

        val subPaint = paint(36f, Color.parseColor("#6B7280"), Paint.Align.CENTER)
        canvas.drawText("RECAP MINGGUAN • ${s.weekRangeLabel}", 540f, 520f, subPaint)

        val titlePaint = paint(56f, Color.parseColor("#111827"), Paint.Align.CENTER, bold = true)
        canvas.drawText("Total Pengeluaran", 540f, 610f, titlePaint)

        val heroPaint = paint(96f, Color.parseColor("#059669"), Paint.Align.CENTER, bold = true)
        canvas.drawText(CurrencyFormatter.formatRp(s.totalMingguIni), 540f, 730f, heroPaint)

        val statusText = if (s.sisaBudget >= 0) {
            "Hemat ${s.persenHemat}% (${CurrencyFormatter.formatRp(s.sisaBudget)}) dari budget"
        } else {
            "Melewati budget ${CurrencyFormatter.formatRp(-s.sisaBudget)}"
        }
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (s.sisaBudget >= 0) Color.parseColor("#D1FAE5") else Color.parseColor("#FEE2E2")
        }
        canvas.drawRoundRect(RectF(150f, 790f, 930f, 880f), 45f, 45f, pillPaint)
        val pillText = paint(
            34f,
            if (s.sisaBudget >= 0) Color.parseColor("#065F46") else Color.parseColor("#991B1B"),
            Paint.Align.CENTER,
            bold = true
        )
        canvas.drawText(statusText, 540f, 847f, pillText)

        val linePaint = Paint().apply { color = Color.parseColor("#F3F4F6"); strokeWidth = 3f }
        canvas.drawLine(140f, 960f, 940f, 960f, linePaint)

        drawKeyValueRow(canvas, 1050f, "🔥 Streak Hemat", "${s.streakHari} Hari", Color.parseColor("#111827"))
        drawKeyValueRow(canvas, 1150f, "⚡ Total XP", "${s.xpTotal} XP", Color.parseColor("#111827"))
        drawKeyValueRow(canvas, 1250f, "🎯 Budget Mingguan", CurrencyFormatter.formatRp(s.budgetMingguan), Color.parseColor("#111827"))
        drawKeyValueRow(
            canvas,
            1350f,
            "📌 Paling Boros",
            "${s.kategoriTerborosIkon} ${s.kategoriTerborosNama}",
            Color.parseColor("#111827")
        )

        val footerPaint = paint(32f, Color.parseColor("#9CA3AF"), Paint.Align.CENTER)
        canvas.drawText("Dicatat 10 detik/hari • Uangku Minggu Ini", 540f, 1650f, footerPaint)
    }

    private fun drawStruk(canvas: Canvas, s: WeeklySummary) {
        canvas.drawColor(Color.parseColor("#E5E0D8"))

        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFDF9") }
        val left = 110f
        val right = 970f
        val top = 160f
        val bottom = 1760f
        canvas.drawRect(left, top, right, bottom, paperPaint)

        val toothWidth = 30f
        var x = left
        val zigPath = Path()
        while (x < right) {
            zigPath.moveTo(x, top)
            zigPath.lineTo(x + toothWidth / 2f, top - 20f)
            zigPath.lineTo(x + toothWidth, top)
            zigPath.moveTo(x, bottom)
            zigPath.lineTo(x + toothWidth / 2f, bottom + 20f)
            zigPath.lineTo(x + toothWidth, bottom)
            x += toothWidth
        }
        canvas.drawPath(zigPath, paperPaint)

        val monoCenter = paint(44f, Color.parseColor("#1F2937"), Paint.Align.CENTER, bold = true, mono = true)
        val monoSmall = paint(32f, Color.parseColor("#4B5563"), Paint.Align.CENTER, mono = true)
        canvas.drawText("★ UANGKU MART ★", 540f, 270f, monoCenter)
        canvas.drawText("STRUK RECAP MINGGUAN", 540f, 325f, monoSmall)
        canvas.drawText(s.weekRangeLabel, 540f, 375f, monoSmall)

        drawDashedLine(canvas, 150f, 930f, 425f, Color.parseColor("#9CA3AF"))

        var y = 495f
        val items = s.categoryBreakdown.take(5)
        if (items.isEmpty()) {
            canvas.drawText("BELUM ADA TRANSAKSI", 540f, y, monoSmall)
            y += 70f
        } else {
            for (item in items) {
                drawKeyValueRow(
                    canvas,
                    y,
                    "${item.ikon} ${item.nama.uppercase()}",
                    CurrencyFormatter.formatRp(item.total),
                    Color.parseColor("#1F2937"),
                    mono = true,
                    margin = 155f
                )
                y += 68f
            }
        }

        drawDashedLine(canvas, 150f, 930f, y + 20f, Color.parseColor("#9CA3AF"))
        y += 95f

        drawKeyValueRow(canvas, y, "TOTAL KELUAR", CurrencyFormatter.formatRp(s.totalMingguIni), Color.BLACK, mono = true, bold = true, margin = 155f)
        y += 68f
        drawKeyValueRow(canvas, y, "BUDGET MINGGU", CurrencyFormatter.formatRp(s.budgetMingguan), Color.parseColor("#374151"), mono = true, margin = 155f)
        y += 68f
        val hematLabel = if (s.sisaBudget >= 0) "DISKON HEMAT" else "OVER BUDGET"
        drawKeyValueRow(
            canvas,
            y,
            hematLabel,
            CurrencyFormatter.formatRp(kotlin.math.abs(s.sisaBudget)),
            if (s.sisaBudget >= 0) Color.parseColor("#047857") else Color.parseColor("#B91C1C"),
            mono = true,
            bold = true,
            margin = 155f
        )

        drawDashedLine(canvas, 150f, 930f, y + 55f, Color.parseColor("#9CA3AF"))

        canvas.drawText("STREAK: ${s.streakHari} HARI  |  XP: ${s.xpTotal}", 540f, y + 125f, monoCenter)

        val barPaint = Paint().apply { color = Color.parseColor("#111827") }
        var bx = 250f
        val widths = listOf(6f, 14f, 4f, 10f, 18f, 6f, 12f, 4f, 16f, 8f)
        var idx = 0
        while (bx < 830f) {
            val w = widths[idx % widths.size]
            canvas.drawRect(bx, 1510f, bx + w, 1620f, barPaint)
            bx += w + 10f
            idx++
        }
        canvas.drawText("TERIMA KASIH SUDAH HEMAT!", 540f, 1680f, monoSmall)
    }

    private fun drawRetro(canvas: Canvas, s: WeeklySummary) {
        canvas.drawColor(Color.parseColor("#FDE68A"))

        val shadowPaint = Paint().apply { color = Color.parseColor("#1E1B4B") }
        canvas.drawRect(105f, 185f, 995f, 1755f, shadowPaint)

        val boxPaint = Paint().apply { color = Color.parseColor("#FFFBEB") }
        canvas.drawRect(85f, 165f, 975f, 1735f, boxPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B4B")
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        canvas.drawRect(85f, 165f, 975f, 1735f, borderPaint)

        val headerPaint = Paint().apply { color = Color.parseColor("#F97316") }
        canvas.drawRect(85f, 165f, 975f, 265f, headerPaint)
        canvas.drawRect(85f, 165f, 975f, 265f, borderPaint)

        val winTitle = paint(38f, Color.WHITE, Paint.Align.LEFT, bold = true, mono = true)
        canvas.drawText("UANGKU_98.EXE", 125f, 230f, winTitle)

        drawMascotBadge(canvas, 530f, 420f, 105f, s.sisaBudget >= 0, Color.parseColor("#FDBA74"))

        val bigTitle = paint(52f, Color.parseColor("#1E1B4B"), Paint.Align.CENTER, bold = true, mono = true)
        canvas.drawText("LAPORAN DOMPET", 530f, 600f, bigTitle)

        val amountPaint = paint(88f, Color.parseColor("#DC2626"), Paint.Align.CENTER, bold = true, mono = true)
        canvas.drawText(CurrencyFormatter.formatRp(s.totalMingguIni), 530f, 720f, amountPaint)

        val badgePaint = Paint().apply { color = Color.parseColor("#34D399") }
        canvas.drawRect(150f, 780f, 910f, 880f, badgePaint)
        canvas.drawRect(150f, 780f, 910f, 880f, borderPaint)
        val badgeText = paint(36f, Color.parseColor("#1E1B4B"), Paint.Align.CENTER, bold = true, mono = true)
        canvas.drawText("HEMAT ${s.persenHemat}% • STREAK ${s.streakHari}D", 530f, 843f, badgeText)

        drawKeyValueRow(canvas, 1020f, "BUDGET:", CurrencyFormatter.formatRp(s.budgetMingguan), Color.parseColor("#1E1B4B"), mono = true, bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1120f, "SISA:", CurrencyFormatter.formatRp(s.sisaBudget), Color.parseColor("#1E1B4B"), mono = true, bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1220f, "XP LEVEL:", "${s.xpTotal} PTS", Color.parseColor("#1E1B4B"), mono = true, bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1320f, "TOP SPEND:", s.kategoriTerborosNama, Color.parseColor("#1E1B4B"), mono = true, bold = true, margin = 140f)

        val foot = paint(30f, Color.parseColor("#4B5563"), Paint.Align.CENTER, mono = true)
        canvas.drawText("[ ${s.weekRangeLabel} ]", 530f, 1640f, foot)
    }

    private fun drawNeon(canvas: Canvas, s: WeeklySummary) {
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
                Color.parseColor("#090D16"),
                Color.parseColor("#1E1B4B"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        val neonBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22D3EE")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawRoundRect(RectF(75f, 150f, 1005f, 1770f), 44f, 44f, neonBorder)

        drawMascotBadge(canvas, 540f, 340f, 110f, s.sisaBudget >= 0, Color.parseColor("#164E63"))

        val tagPaint = paint(34f, Color.parseColor("#22D3EE"), Paint.Align.CENTER, bold = true, mono = true)
        canvas.drawText("// WEEKLY SPEND REPORT", 540f, 525f, tagPaint)

        val hero = paint(92f, Color.parseColor("#F472B6"), Paint.Align.CENTER, bold = true)
        canvas.drawText(CurrencyFormatter.formatRp(s.totalMingguIni), 540f, 655f, hero)

        val sub = paint(38f, Color.parseColor("#A5F3FC"), Paint.Align.CENTER)
        canvas.drawText("Budget: ${CurrencyFormatter.formatRp(s.budgetMingguan)} (${s.persenHemat}% hemat)", 540f, 740f, sub)

        drawKeyValueRow(canvas, 920f, "🔥 STREAK", "${s.streakHari} HARI", Color.parseColor("#34D399"), bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1030f, "⚡ POWER XP", "${s.xpTotal} XP", Color.parseColor("#FBBF24"), bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1140f, "💸 TERBOROS", "${s.kategoriTerborosIkon} ${s.kategoriTerborosNama}", Color.WHITE, bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1250f, "📅 PERIODE", s.weekRangeLabel, Color.parseColor("#94A3B8"), margin = 140f)

        val foot = paint(32f, Color.parseColor("#22D3EE"), Paint.Align.CENTER, mono = true)
        canvas.drawText("UANGKU MINGGU INI • V1.0", 540f, 1680f, foot)
    }

    private fun drawSkor(canvas: Canvas, s: WeeklySummary) {
        canvas.drawColor(Color.parseColor("#312E81"))

        val card = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4338CA") }
        canvas.drawRoundRect(RectF(80f, 160f, 1000f, 1760f), 50f, 50f, card)

        val level = (s.xpTotal / 100) + 1
        val lvlPaint = paint(44f, Color.parseColor("#FDE047"), Paint.Align.CENTER, bold = true)
        canvas.drawText("★ PLAYER LEVEL $level ★", 540f, 270f, lvlPaint)

        drawMascotBadge(canvas, 540f, 440f, 115f, s.sisaBudget >= 0, Color.parseColor("#6366F1"))

        val streakHero = paint(84f, Color.WHITE, Paint.Align.CENTER, bold = true)
        canvas.drawText("🔥 ${s.streakHari} HARI STREAK", 540f, 650f, streakHero)

        val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E1B4B") }
        canvas.drawRoundRect(RectF(160f, 710f, 920f, 765f), 28f, 28f, barBg)
        val progressRatio = ((s.xpTotal % 100) / 100f).coerceIn(0.15f, 1f)
        val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#34D399") }
        canvas.drawRoundRect(RectF(160f, 710f, 160f + (760f * progressRatio), 765f), 28f, 28f, barFill)

        val xpLabel = paint(34f, Color.parseColor("#C7D2FE"), Paint.Align.CENTER, bold = true)
        canvas.drawText("TOTAL XP: ${s.xpTotal} XP", 540f, 830f, xpLabel)

        drawKeyValueRow(canvas, 980f, "Keluar Minggu Ini", CurrencyFormatter.formatRp(s.totalMingguIni), Color.WHITE, bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1090f, "Sisa Budget", CurrencyFormatter.formatRp(s.sisaBudget), Color.parseColor("#6EE7B7"), bold = true, margin = 140f)
        drawKeyValueRow(canvas, 1200f, "Lencana Diraih", "${s.lencanaList.size} Lencana", Color.parseColor("#FDE047"), bold = true, margin = 140f)

        val badgesEmoji = s.lencanaList.take(5).joinToString("  ") { it.ikon }.ifEmpty { "🌱" }
        val badgeDisplay = paint(72f, Color.WHITE, Paint.Align.CENTER)
        canvas.drawText(badgesEmoji, 540f, 1380f, badgeDisplay)

        val cta = paint(36f, Color.parseColor("#E0E7FF"), Paint.Align.CENTER, bold = true)
        canvas.drawText("Berapa streak hematmu minggu ini?", 540f, 1660f, cta)
    }

    private fun drawBeforeAfter(canvas: Canvas, s: WeeklySummary) {
        canvas.drawColor(Color.parseColor("#F8FAFC"))

        val title = paint(54f, Color.parseColor("#0F172A"), Paint.Align.CENTER, bold = true)
        canvas.drawText("MINGGU LALU VS SEKARANG", 540f, 240f, title)

        val beforeBox = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEE2E2") }
        canvas.drawRoundRect(RectF(100f, 330f, 980f, 730f), 40f, 40f, beforeBox)
        canvas.drawText("BEFORE (Minggu Lalu)", 540f, 430f, paint(38f, Color.parseColor("#991B1B"), Paint.Align.CENTER, bold = true))
        val prevText = if (s.totalMingguLalu > 0) CurrencyFormatter.formatRp(s.totalMingguLalu) else "Belum tercatat"
        canvas.drawText(prevText, 540f, 570f, paint(78f, Color.parseColor("#DC2626"), Paint.Align.CENTER, bold = true))

        canvas.drawText("⬇️", 540f, 835f, paint(72f, Color.BLACK, Paint.Align.CENTER))

        val afterBox = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D1FAE5") }
        canvas.drawRoundRect(RectF(100f, 900f, 980f, 1340f), 40f, 40f, afterBox)
        canvas.drawText("AFTER (Minggu Ini)", 540f, 1000f, paint(38f, Color.parseColor("#065F46"), Paint.Align.CENTER, bold = true))
        canvas.drawText(CurrencyFormatter.formatRp(s.totalMingguIni), 540f, 1140f, paint(84f, Color.parseColor("#059669"), Paint.Align.CENTER, bold = true))

        val diffMsg = when {
            s.totalMingguLalu <= 0L -> "Hemat ${s.persenHemat}% dari target budget!"
            s.totalMingguIni <= s.totalMingguLalu -> {
                val turun = (((s.totalMingguLalu - s.totalMingguIni).toDouble() / s.totalMingguLalu) * 100).toInt()
                "Turun $turun% lebih hemat dari minggu lalu! 🎉"
            }
            else -> "Naik ${CurrencyFormatter.formatRp(s.totalMingguIni - s.totalMingguLalu)} dari minggu lalu"
        }
        canvas.drawText(diffMsg, 540f, 1255f, paint(34f, Color.parseColor("#065F46"), Paint.Align.CENTER, bold = true))

        drawMascotBadge(canvas, 540f, 1510f, 95f, s.sisaBudget >= 0, Color.parseColor("#E2E8F0"))
        canvas.drawText("Uangku Minggu Ini • ${s.weekRangeLabel}", 540f, 1700f, paint(32f, Color.parseColor("#64748B"), Paint.Align.CENTER))
    }

    private fun drawQuote(canvas: Canvas, s: WeeklySummary) {
        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, HEIGHT.toFloat(),
                Color.parseColor("#FEF3C7"),
                Color.parseColor("#FDE68A"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bg)

        drawMascotBadge(canvas, 540f, 380f, 125f, s.sisaBudget >= 0, Color.WHITE)

        val quote = if (s.sisaBudget >= 0) {
            "\"Bukan soal pelit,\ntapi sadar ke mana\nuangmu pergi.\""
        } else {
            "\"Over budget minggu ini\nbukan akhir segalanya.\nBesok mulai lagi!\""
        }
        val lines = quote.split("\n")
        var qy = 650f
        val qPaint = paint(64f, Color.parseColor("#78350F"), Paint.Align.CENTER, bold = true)
        for (line in lines) {
            canvas.drawText(line, 540f, qy, qPaint)
            qy += 88f
        }

        val box = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(120f, 1020f, 960f, 1450f), 42f, 42f, box)

        canvas.drawText("Total Minggu Ini", 540f, 1120f, paint(36f, Color.parseColor("#92400E"), Paint.Align.CENTER))
        canvas.drawText(CurrencyFormatter.formatRp(s.totalMingguIni), 540f, 1235f, paint(78f, Color.parseColor("#B45309"), Paint.Align.CENTER, bold = true))
        canvas.drawText(
            "🔥 Streak ${s.streakHari} Hari  •  ⚡ ${s.xpTotal} XP",
            540f,
            1355f,
            paint(36f, Color.parseColor("#78350F"), Paint.Align.CENTER, bold = true)
        )

        canvas.drawText("Uangku Minggu Ini", 540f, 1680f, paint(34f, Color.parseColor("#92400E"), Paint.Align.CENTER, bold = true))
    }

    private fun paint(
        size: Float,
        color: Int,
        align: Paint.Align,
        bold: Boolean = false,
        mono: Boolean = false
    ): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            textAlign = align
            typeface = Typeface.create(
                if (mono) Typeface.MONOSPACE else Typeface.SANS_SERIF,
                if (bold) Typeface.BOLD else Typeface.NORMAL
            )
        }
    }

    private fun drawKeyValueRow(
        canvas: Canvas,
        y: Float,
        leftText: String,
        rightText: String,
        color: Int,
        mono: Boolean = false,
        bold: Boolean = false,
        margin: Float = 140f
    ) {
        val leftP = paint(36f, color, Paint.Align.LEFT, bold = bold, mono = mono)
        val rightP = paint(36f, color, Paint.Align.RIGHT, bold = true, mono = mono)
        canvas.drawText(leftText, margin, y, leftP)
        canvas.drawText(rightText, WIDTH - margin, y, rightP)
    }

    private fun drawDashedLine(canvas: Canvas, startX: Float, endX: Float, y: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = 4f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(16f, 12f), 0f)
        }
        val path = Path().apply {
            moveTo(startX, y)
            lineTo(endX, y)
        }
        canvas.drawPath(path, p)
    }

    fun saveBitmapToMediaStore(context: Context, bitmap: Bitmap, template: CardTemplate): Uri? {
        val filename = "Uangku_${template.name}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/UangkuMingguIni")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues) ?: return null
        resolver.openOutputStream(uri)?.use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }
        return uri
    }
}
