package ai.kagaz.app.update

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ai.kagaz.app.data.ContentRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.URL

class UpdateWorker(ctx: Context, p: WorkerParameters) : CoroutineWorker(ctx, p) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        runCatching {
            val base = "https://USERNAME.github.io/kagaz/content"
            val raw = URL("$base/manifest.json").readText()
            val remote = JSONObject(raw).getJSONArray("services")
            val dir = File(applicationContext.filesDir, "content").apply { mkdirs() }
            val local = ContentRepo.manifest(applicationContext).associate { it.id to it.version }

            for (i in 0 until remote.length()) {
                val o = remote.getJSONObject(i)
                val id = o.getString("id")
                if ((local[id] ?: 0) < o.optInt("version", 1)) {
                    File(dir, "$id.json").writeText(URL("$base/$id.json").readText())
                }
            }
            File(dir, "manifest.json").writeText(raw)
            Result.success()
        }.getOrElse { Result.retry() }
    }
}
