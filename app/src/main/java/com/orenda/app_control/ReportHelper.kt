package com.orenda.app_control

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient

class ReportHelper(private val context: Context) {
    fun print(logs: List<TemperatureEntry>, title: String, period: String) {
        var h = "<html><body style='font-family: Arial; padding: 20px;'>" +
                "<div style='text-align: center; border-bottom: 2px solid #000; margin-bottom: 20px;'>" +
                "<h2>\"Хулигани\" ЕООД</h2><h3>кулинарен магазин \"ОРЕНДА\"</h3></div>" +
                "<h2 style='text-align: center;'>$title</h2><p>Период: $period</p>" +
                "<table border='1' style='width:100%; border-collapse: collapse;'>" +
                "<tr><th>Дата</th><th>Обект</th><th>Стойност</th><th>Служител</th></tr>"
        for (l in logs) {
            val v = if (l.remarks.isNullOrEmpty()) "${l.temperature}C" else l.remarks
            h += "<tr><td>${l.date}</td><td>${l.applianceName}</td><td>$v</td><td>${l.employeeName}</td></tr>"
        }
        h += "</table><p style='margin-top: 30px; text-align: right;'>Подпис: ............</p></body></html>"
        val wv = WebView(context)
        wv.webViewClient = object : WebViewClient() {
            override fun onPageFinished(v: WebView, u: String) {
                val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                pm.print("Дневник", wv.createPrintDocumentAdapter("Дневник"), PrintAttributes.Builder().build())
            }
        }
        wv.loadDataWithBaseURL(null, h, "text/HTML", "UTF-8", null)
    }
}
