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
        val query = q.trim()
        if (query.isEmpty()) {
            all
        } else {
            val tokens = query.split(Regex("\\s+")).filter { it.isNotEmpty() }
            all.filter { item ->
                val haystack = "${item.id} ${item.titleHi} ${item.titleEn} ${item.department}"
                tokens.all { token -> haystack.contains(token, ignoreCase = true) }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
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
            value = q,
            onValueChange = { q = it },
            placeholder = { Text(if (lang == "hi") "सेवा खोजें (PAN, पासपोर्ट…)" else "Search a service") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            Text(
                if (lang == "hi") "कोई सेवा नहीं मिली। अभी सिर्फ PAN कार्ड उपलब्ध है।"
                else "No service found. Only PAN card is available right now.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { s ->
                    Card(Modifier.fillMaxWidth().clickable { onOpen(s.id) }) {
                        Column(Modifier.padding(14.dp)) {
                            Text(if (lang == "hi") s.titleHi else s.titleEn, style = MaterialTheme.typography.titleMedium)
                            Text(s.department, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${s.totalItems} ${if (lang == "hi") "दस्तावेज़" else "documents"}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
