package ai.kagaz.app.data

import android.content.Context
import org.json.JSONObject
import java.io.File

object ContentRepo {

    private fun readJson(ctx: Context, name: String): String? {
        val cached = File(File(ctx.filesDir, "content"), name)
        if (cached.exists()) return cached.readText()
        return runCatching {
            ctx.assets.open("content/$name").bufferedReader().use { it.readText() }
        }.getOrNull()
    }

    fun manifest(ctx: Context): List<ManifestEntry> {
        val raw = readJson(ctx, "manifest.json") ?: return emptyList()
        val arr = JSONObject(raw).getJSONArray("services")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ManifestEntry(
                o.getString("id"), o.optInt("version", 1),
                o.optString("title_hi"), o.optString("title_en"), o.optString("dept")
            )
        }
    }

    fun service(ctx: Context, id: String): Service? {
        val raw = readJson(ctx, "$id.json") ?: return null
        val o = JSONObject(raw)
        val secArr = o.getJSONArray("sections")
        val sections = (0 until secArr.length()).map { i ->
            val s = secArr.getJSONObject(i)
            val itArr = s.getJSONArray("items")
            Section(
                s.getString("id"), s.optString("label_hi"), s.optString("label_en"), s.optInt("pick", 0),
                (0 until itArr.length()).map { j ->
                    val it = itArr.getJSONObject(j)
                    Item(it.getString("id"), it.optString("text_hi"), it.optString("text_en"))
                }
            )
        }
        val g = o.optJSONArray("gotchas_hi")
        val gotchas = if (g == null) emptyList() else (0 until g.length()).map { g.getString(it) }
        val f = o.optJSONArray("faq")
        val faq = if (f == null) emptyList() else (0 until f.length()).map {
            val x = f.getJSONObject(it); x.optString("q_hi") to x.optString("a_hi")
        }
        return Service(
            o.getString("service_id"), o.optString("title_hi"), o.optString("title_en"),
            o.optString("department"), o.optString("fee"), o.optString("processing"),
            o.optString("where_hi"), o.optString("last_verified"), o.optString("source_url"),
            sections, gotchas, faq
        )
    }

    fun all(ctx: Context): List<Service> = manifest(ctx).mapNotNull { service(ctx, it.id) }
}
