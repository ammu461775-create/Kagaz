package ai.kagaz.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.kagaz.app.data.ContentRepo

@Composable
fun HomeScreen(lang: String, onLang: (String) -> Unit, onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    var q by remember { mutableStateOf("") }
    val all = remember { ContentRepo.all(ctx) }
    val filtered = remember(q) {
        if (q.isBlank()) all else all.filter { (it.titleHi + it.titleEn + it.department).contains(q, true) }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Kagaz", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = { onLang(if (lang == "hi") "en" else "hi") }) {
                Text(if (lang == "hi") "EN" else "हिं")
            }
        }
        Text(
            if (lang == "hi") "सरकारी काम से पहले, पूरा कागज।" else "Every paper, before the office.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = q, onValueChange = { q = it },
            placeholder = { Text(if (lang == "hi") "सेवा खोजें (PAN, पासपोर्ट…)" else "Search a service") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { s ->
                Card(Modifier.fillMaxWidth().clickable { onOpen(s.id) }) {
                    Column(Modifier.padding(14.dp)) {
                        Text(if (lang == "hi") s.titleHi else s.titleEn, style = MaterialTheme.typography.titleMedium)
                        Text(s.department, style = MaterialTheme.typography.bodySmall)
                        Text("${s.totalItems} ${if (lang == "hi") "दस्तावेज़" else "documents"}",
                            style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
