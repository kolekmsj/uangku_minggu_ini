package com.dony.uangku.ui.card

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dony.uangku.domain.model.CardTemplate
import com.dony.uangku.domain.model.WeeklySummary
import com.dony.uangku.domain.usecase.BuatKartuUseCase
import kotlinx.coroutines.launch

@Composable
fun CardShareScreen(
    summary: WeeklySummary?,
    onLoadSummary: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val buatKartuUseCase = remember { BuatKartuUseCase(context) }

    var selectedTemplate by remember { mutableStateOf(CardTemplate.STRUK) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onLoadSummary() }

    LaunchedEffect(summary, selectedTemplate) {
        if (summary != null) {
            isRendering = true
            previewBitmap = buatKartuUseCase.renderPreview(summary, selectedTemplate)
            isRendering = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Generator Kartu 9:16", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Siap posting ke TikTok, IG Story, atau WhatsApp", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CardTemplate.entries) { tpl ->
                    FilterChip(
                        selected = tpl == selectedTemplate,
                        onClick = { selectedTemplate = tpl },
                        label = { Text(tpl.title) }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isRendering || previewBitmap == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Membuat kartu...")
                }
            } else {
                Image(
                    bitmap = previewBitmap!!.asImageBitmap(),
                    contentDescription = "Preview Kartu ${selectedTemplate.title}",
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val s = summary ?: return@OutlinedButton
                    scope.launch {
                        isRendering = true
                        val uri = buatKartuUseCase.renderAndSaveToGallery(s, selectedTemplate)
                        isRendering = false
                        val msg = if (uri != null) "Tersimpan di Pictures/UangkuMingguIni" else "Gagal menyimpan gambar"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Simpan PNG")
            }

            Button(
                onClick = {
                    val s = summary ?: return@Button
                    scope.launch {
                        isRendering = true
                        val uri = buatKartuUseCase.renderAndSaveToGallery(s, selectedTemplate)
                        isRendering = false
                        if (uri != null) {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Recap hemat mingguanku di Uangku Minggu Ini! Streak ${s.streakHari} hari 🔥"
                                )
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Kartu ke..."))
                        }
                    }
                },
                modifier = Modifier
                    .weight(1.3f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Bagikan Sekarang", fontWeight = FontWeight.Bold)
            }
        }
    }
}
