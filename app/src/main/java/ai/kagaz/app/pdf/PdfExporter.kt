package ai.kagaz.app.pdf

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import ai.kagaz.app.data.Service

object PdfExporter {

    fun export(ctx: Context, s: Service, ticked: Set<String>, pendingOnly: Boolean, watermark: Boolean) {
        val html = buildHtml(s, ticked, pendingOnly, watermark)
        val web = WebView(ctx)
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                view.layout(0, 0, 1240, 1754)
                val mgr = ctx.getSystemService(Context.PRINT_SERVICE) as PrintManager
                mgr.print(
                    "Kagaz-${s.id}",
                    view.createPrintDocumentAdapter("Kagaz-${s.id}"),
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                )
            }
        }
        web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun buildHtml(s: Service, ticked: Set<String>, pendingOnly: Boolean, watermark: Boolean): String {
        val sb = StringBuilder()
        sb.append("<html><head><meta charset='utf-8'><style>")
        sb.append("body{font-family:sans-serif;padding:24px;color:#111}")
        sb.append("h1{font-size:20px;margin:0 0 4px}.muted{color:#666;font-size:12px}")
        sb.append("h2{font-size:14px;margin:18px 0 6px;border-bottom:1px solid #ddd}")
        sb.append("ul{margin:0;padding-left:18px}li{margin:3px 0;font-size:13px}")
        sb.append(".tick{color:#2e7d32;font-weight:bold}")
        sb.append(".wm{position:fixed;bottom:8px;right:8px;font-size:10px;color:#aaa}")
        sb.append("</style></head><body>")
        sb.append("<h1>${esc(s.titleHi)}</h1>")
        sb.append("<div class='muted'>${esc(s.department)} · ${esc(s.fee)} · ${esc(s.processing)}</div>")
        sb.append("<div class='muted'>${esc(s.whereHi)}</div>")
        sb.append("<div class='muted'>${esc(s.sourceUrl)} · ${esc(s.lastVerified)}</div>")
        for (sec in s.sections) {
            val items = sec.items.filter { !pendingOnly || it.id !in ticked }
            if (items.isEmpty()) continue
            sb.append("<h2>${esc(sec.labelHi)}${if (sec.pick == 1) " (एक)" else ""}</h2><ul>")
            for (it in items) {
                sb.append("<li>${if (it.id in ticked) "<span class='tick'>✓</span>" else "☐"} ${esc(it.textHi)}</li>")
            }
            sb.append("</ul>")
        }
        if (s.gotchas.isNotEmpty()) {
            sb.append("<h2>ध्यान दें</h2><ul>")
            s.gotchas.forEach { sb.append("<li>${esc(it)}</li>") }
            sb.append("</ul>")
        }
        sb.append("<p class='muted'>अनौपचारिक गाइड — आधिकारिक पोर्टल से पुष्टि करें।</p>")
        if (watermark) sb.append("<div class='wm'>Kagaz · free</div>")
        sb.append("</body></html>")
        return sb.toString()
    }

    private fun esc(x: String) =
        x.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
