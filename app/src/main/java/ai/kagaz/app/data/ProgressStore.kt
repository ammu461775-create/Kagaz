package ai.kagaz.app.data

import android.content.Context
import ai.kagaz.app.Lang
import org.json.JSONArray
import org.json.JSONObject

class ProgressStore(ctx: Context) {
    private val prefs = ctx.getSharedPreferences(Lang.PREFS, Context.MODE_PRIVATE)

    private fun load(): JSONObject =
        runCatching { JSONObject(prefs.getString(Lang.KEY_PROGRESS, "{}") ?: "{}") }
            .getOrElse { JSONObject() }

    private fun save(o: JSONObject) {
        prefs.edit().putString(Lang.KEY_PROGRESS, o.toString()).apply()
    }

    fun ticked(serviceId: String): Set<String> {
        val arr = load().optJSONArray(serviceId) ?: return emptySet()
        return (0 until arr.length()).map { arr.getString(it) }.toSet()
    }

    fun toggle(serviceId: String, itemId: String) {
        val root = load()
        val set = ticked(serviceId).toMutableSet()
        if (!set.add(itemId)) set.remove(itemId)
        root.put(serviceId, JSONArray(set.toList()))
        save(root)
    }

    fun setOnly(serviceId: String, itemId: String) {
        val root = load()
        root.put(serviceId, JSONArray(listOf(itemId)))
        save(root)
    }

    fun setTicked(serviceId: String, items: Set<String>) {
        val root = load()
        root.put(serviceId, JSONArray(items.toList()))
        save(root)
    }
}
