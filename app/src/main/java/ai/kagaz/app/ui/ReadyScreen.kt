package ai.kagaz.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.kagaz.app.data.ContentRepo
import ai.kagaz.app.data.ProgressStore
import ai.kagaz.app.pdf.PdfExporter

@Composable
fun ReadyScreen(serviceId: String, lang: String, isPro: Boolean, onBack: () -> Unit, onBuy: () -> Unit) {
    val ctx = LocalContext.current
    val s = ContentRepo.service(ctx, serviceId) ?: return
    val store = remember { ProgressStore(ctx) }

    fun export(pendingOnly: Boolean) {
        PdfExporter.export(ctx, s, store.ticked(serviceId), pendingOnly, watermark = !isPro)
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(if (lang == "hi") "तैयार" else "Ready", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            if (lang == "hi") "पूरा कागज ले जाएँ। एक भी कम न हो।" else "Carry every paper. Don't miss one.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))
        Button({ export(false) }, Modifier.fillMaxWidth()) {
            Text(if (lang == "hi") "पूरी चेकलिस्ट (PDF/प्रिंट)" else "Full checklist (PDF/print)")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton({ export(true) }, Modifier.fillMaxWidth()) {
            Text(if (lang == "hi") "सिर्फ बाकी दस्तावेज़" else "Only pending")
        }
        if (!isPro) {
            Spacer(Modifier.height(20.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(if (lang == "hi") "Pro — ₹99 एक बार" else "Pro — ₹99 once")
                    Text(
                        if (lang == "hi") "PDF वॉटरमार्क हटेगा, अनलिमिटेड एक्सपोर्ट।"
                        else "Removes watermark, unlimited exports.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onBuy) { Text(if (lang == "hi") "Pro लें" else "Get Pro") }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onBack) { Text(if (lang == "hi") "वापस" else "Back") }
    }
}
