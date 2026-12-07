package com.dony.uangku.domain.usecase

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.dony.uangku.data.repository.UangkuRepository
import com.dony.uangku.domain.model.CardTemplate
import com.dony.uangku.domain.model.WeeklySummary
import com.dony.uangku.util.CardRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HitungHematUseCase(private val repo: UangkuRepository) {
    suspend operator fun invoke(): WeeklySummary = repo.getWeeklySummary()
}

class BuatKartuUseCase(private val context: Context) {
    suspend fun renderPreview(summary: WeeklySummary, template: CardTemplate): Bitmap =
        withContext(Dispatchers.Default) {
            CardRenderer.renderBitmap(summary, template)
        }

    suspend fun renderAndSaveToGallery(summary: WeeklySummary, template: CardTemplate): Uri? =
        withContext(Dispatchers.Default) {
            val bitmap = CardRenderer.renderBitmap(summary, template)
            CardRenderer.saveBitmapToMediaStore(context, bitmap, template)
        }
}
