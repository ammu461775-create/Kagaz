package ai.kagaz.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.kagaz.app.data.ContentRepo
import ai.kagaz.app.data.ProgressStore
import ai.kagaz.app.data.Section

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(serviceId: String, lang: String, onBack: () -> Unit, onReady: () -> Unit) {
    val ctx = LocalContext.current
    val s = ContentRepo.service(ctx, serviceId) ?: return
    val store = remember { ProgressStore(ctx) }
    var ticked by remember { mutableStateOf(store.ticked(serviceId)) }

    fun sectionKey(sec: Section, itemId: String) = "${sec.id}:$itemId"

    fun isChecked(sec: Section, itemId: String): Boolean {
        val scoped = sectionKey(sec, itemId)
        return scoped in ticked || (sec.pick != 1 && itemId in ticked)
    }

    fun toggle(sec: Section, itemId: String) {
        val current = ticked.toMutableSet()
        if (sec.pick == 1) {
            val sectionIds = sec.items.map { it.id }.toSet()
            val sectionScoped = sec.items.map { sectionKey(sec, it.id) }.toSet()
            current.removeAll(sectionIds)
            current.removeAll(sectionScoped)
            current.add(sectionKey(sec, itemId))
        } else {
            val key = sectionKey(sec, itemId)
            if (key in current || itemId in current) {
                current.remove(key)
                current.remove(itemId)
            } else {
                current.add(key)
            }
        }
        ticked = current
        // Keep ProgressStore in sync if it has setTicked; otherwise see note below
        store.setTicked(serviceId, current)
    }

    val canReady = s.sections.all { sec ->
        sec.items.any { item -> isChecked(sec, item.id) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopAppBar(title = { Text(if (lang == "hi") s.titleHi else s.titleEn) }) },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${ticked.size}/${s.totalItems}", modifier = Modifier.weight(1f))
                    Button(onClick = onReady, enabled = canReady) {
                        Text(if (lang == "hi") "तैयार" else "Ready")
                    }
                }
            }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp)
        ) {
            s.sections.forEach { sec ->
                item(key = "h_${sec.id}") {
                    Text(
                        (if (lang == "hi") sec.labelHi else sec.labelEn) + if (sec.pick == 1) " (1)" else "",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
                    )
                }
                items(sec.items, key = { item -> "${sec.id}_${item.id}" }) { item ->
                    val checked = isChecked(sec, item.id)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { toggle(sec, item.id) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (sec.pick == 1) {
                            RadioButton(selected = checked, onClick = { toggle(sec, item.id) })
                        } else {
                            Checkbox(checked = checked, onCheckedChange = { toggle(sec, item.id) })
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == "hi") item.textHi else item.textEn, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
            item {
                TextButton(onClick = onBack) { Text(if (lang == "hi") "वापस" else "Back") }
            }
        }
    }
}
