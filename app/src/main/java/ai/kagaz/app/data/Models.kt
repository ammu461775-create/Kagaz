package ai.kagaz.app.data

data class Item(val id: String, val textHi: String, val textEn: String)
data class Section(val id: String, val labelHi: String, val labelEn: String, val pick: Int, val items: List<Item>)

data class Service(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val department: String,
    val fee: String,
    val processing: String,
    val whereHi: String,
    val lastVerified: String,
    val sourceUrl: String,
    val sections: List<Section>,
    val gotchas: List<String>,
    val faq: List<Pair<String, String>>
) {
    val totalItems: Int get() = sections.sumOf { it.items.size }
}

data class ManifestEntry(
    val id: String, val version: Int,
    val titleHi: String, val titleEn: String, val dept: String
)
