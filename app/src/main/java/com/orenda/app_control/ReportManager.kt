package com.orenda.app_control

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient

class ReportManager(private val context: Context) {

    fun share(logs: List<TemperatureEntry>, title: String) {
        val txt = logs.joinToString("\n") { "${it.date} | ${it.applianceName} | ${if (it.temperature != 0.0) it.temperature.toString() + "C" else it.remarks} | ${it.employeeName}" }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$txt")
        }
        context.startActivity(Intent.createChooser(intent, "Сподели"))
    }

    fun print(logs: List<TemperatureEntry>, tabName: String, period: String) {
        var h = "<html><body style='font-family: Arial; padding: 20px;'>"
        h += "<div style='text-align: center; border-bottom: 2px solid #000; margin-bottom: 20px;'>"
        h += "<h2>\"Хулигани\" ЕООД</h2><h3>кулинарен магазин \"ОРЕНДА\"</h3></div>"
        h += "<h2 style='text-align: center;'>$tabName</h2><p>Период: $period</p>"
        h += "<table border='1' style='width:100%; border-collapse: collapse;'><tr><th>Дата</th><th>Обект</th><th>Стойност</th><th>Служител</th></tr>"
        for (l in logs) {
            val v = if (l.temperature != 0.0) "${l.temperature}C" else l.remarks ?: "OK"
            h += "<tr><td>${l.date}</td><td>${l.applianceName}</td><td>$v</td><td>${l.employeeName}</td></tr>"
        }
        h += "</table><p style='margin-top: 30px; text-align: right;'>Подпис: ............................</p></body></html>"
        
        val wv = WebView(context)
        wv.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                pm.print("Дневник_Оренда", wv.createPrintDocumentAdapter("Дневник"), PrintAttributes.Builder().build())
            }
        }
        wv.loadDataWithBaseURL(null, h, "text/HTML", "UTF-8", null)
    }
}
