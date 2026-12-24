Package ai.kagaz.app.ui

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

@Composable
fun ChecklistScreen(serviceId: String, lang: String, onBack: () -> Unit, onReady: () -> Unit) {
    val ctx = LocalContext.current
    val s = ContentRepo.service(ctx, serviceId) ?: return
    val store = remember { ProgressStore(ctx) }
    var ticked by remember { mutableStateOf(store.ticked(serviceId)) }

    fun toggle(id: String, pickOne: Boolean) {
        if (pickOne) store.setOnly(serviceId, id) else store.toggle(serviceId, id)
        ticked = store.ticked(serviceId)
    }

    val canReady = s.sections.all { sec -> sec.items.any { it.id in ticked } }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (lang == "hi") s.titleHi else s.titleEn) }) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${ticked.size}/${s.totalItems}", modifier = Modifier.weight(1f))
                    Button(onClick = onReady, enabled = canReady) {
                        Text(if (lang == "hi") "तैयार" else "Ready")
                    }
                }
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            s.sections.forEach { sec ->
                item(key = "h_${sec.id}") {
                    Text(
                        (if (lang == "hi") sec.labelHi else sec.labelEn) + if (sec.pick == 1) " (1)" else "",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
                    )
                }
                items(sec.items, key = { it.id }) { it ->
                    Row(
                        Modifier.fillMaxWidth().clickable { toggle(it.id, sec.pick == 1) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (sec.pick == 1) RadioButton(it.id in ticked, onClick = { toggle(it.id, true) })
                        else Checkbox(it.id in ticked, onCheckedChange = { toggle(it.id, false) })
                        Text(if (lang == "hi") it.textHi else it.textEn, style = MaterialTheme.typography.bodyMedium)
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
