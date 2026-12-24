package ai.kagaz.app.update

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ai.kagaz.app.data.ContentRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class UpdateWorker(ctx: Context, p: WorkerParameters) : CoroutineWorker(ctx, p) {

    private fun fetchText(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            requestMethod = "GET"
        }
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        runCatching {
            val base = "https://USERNAME.github.io/kagaz/content"
            if (base.contains("USERNAME")) return@withContext Result.success()

            val raw = fetchText("$base/manifest.json")
            val remote = JSONObject(raw).getJSONArray("services")
            val dir = File(applicationContext.filesDir, "content").apply { mkdirs() }
            val local = ContentRepo.manifest(applicationContext).associate { it.id to it.version }

            for (i in 0 until remote.length()) {
                val o = remote.getJSONObject(i)
                val id = o.getString("id")
                val remoteVersion = o.optInt("version", 1)
                if ((local[id] ?: 0) < remoteVersion) {
                    val serviceJson = fetchText("$base/$id.json")
                    File(dir, "$id.json").writeText(serviceJson)
                }
            }
            File(dir, "manifest.json").writeText(raw)
            Result.success()
        }.getOrElse { Result.retry() }
    }
}
