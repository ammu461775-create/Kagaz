package ai.kagaz.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.kagaz.app.data.ContentRepo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceScreen(serviceId: String, lang: String, onBack: () -> Unit, onStart: () -> Unit) {
    val s = ContentRepo.service(LocalContext.current, serviceId) ?: return

    Scaffold(topBar = { TopAppBar(title = { Text(if (lang == "hi") s.titleHi else s.titleEn) }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
            InfoRow(if (lang == "hi") "शुल्क" else "Fee", s.fee)
            InfoRow(if (lang == "hi") "समय" else "Processing", s.processing)
            InfoRow(if (lang == "hi") "कहाँ" else "Where", s.whereHi)
            InfoRow("Verified", s.lastVerified)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                Text(if (lang == "hi") "चेकलिस्ट शुरू करें" else "Start checklist")
            }
            Spacer(Modifier.height(20.dp))
            s.gotchas.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(16.dp))
            Text(s.sourceUrl, style = MaterialTheme.typography.labelSmall)
            Text(
                if (lang == "hi") "अनौपचारिक गाइड — आधिकारिक पोर्टल से पुष्टि करें।"
                else "Unofficial guide — verify on the official portal.",
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onBack) { Text(if (lang == "hi") "वापस" else "Back") }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(90.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
