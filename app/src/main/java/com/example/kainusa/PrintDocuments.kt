package com.example.kainusa

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.util.Base64
import android.webkit.WebView
import android.webkit.WebViewClient
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DocumentPrinter {
    private fun language(context: Context) =
        context.getSharedPreferences("kainusa_demo", Context.MODE_PRIVATE).getString("language", "id") ?: "id"
    private fun tr(context: Context, value: String) = LanguageManager.text(value, language(context))

    fun printBoardingPass(context: Context, order: Order) {
        val en = language(context) == "en"
        val seats = order.seats.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val passengers = if (order.passengerNames.isEmpty()) {
            "<tr><td colspan=\"2\">${e(tr(context, "Data penumpang tidak tersedia"))}</td></tr>"
        } else order.passengerNames.mapIndexed { index, name ->
            val seat = seats.getOrNull(index).orEmpty()
            "<tr><td>${e(name)}</td><td>${e(seat)}</td></tr>"
        }.joinToString("")

        val locale = if (en) java.util.Locale.ENGLISH else LOCALE_ID
        val date = order.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale))
        val qrImage = qrDataUri(order.code)
        val html = page(
            title = "${tr(context, "Boarding Pass")} ${order.code}",
            heading = tr(context, "BOARDING PASS"),
            subtitle = tr(context, "KAInusa · Jelajah Nusantara naik kereta"),
            body = """
                <div class="status">TIKET TERKONFIRMASI</div>
                <div class="route"><div><small>${e(tr(context, "ASAL"))}</small><strong>${e(order.from.name)}</strong><b>${e(order.from.code)}</b></div><div class="arrow">→</div><div><small>${e(tr(context, "TUJUAN"))}</small><strong>${e(order.to.name)}</strong><b>${e(order.to.code)}</b></div></div>
                <div class="grid">
                  ${cell(tr(context, "Kereta"), order.trainName)}${cell(tr(context, "Kelas"), order.kelas)}
                  ${cell(tr(context, "Tanggal"), date)}${cell(tr(context, "Berangkat"), order.depart)}
                  ${cell(tr(context, "Tiba"), order.arrival.ifBlank { "-" })}${cell(tr(context, "Kursi"), order.seats)}
                </div>
                <h3>${e(tr(context, "Data penumpang"))}</h3>
                <table><thead><tr><th>${e(tr(context, "Nama penumpang"))}</th><th>${e(tr(context, "Kursi"))}</th></tr></thead><tbody>$passengers</tbody></table>
                <div class="code"><small>${e(tr(context, "KODE BOOKING"))}</small><strong>${e(order.code)}</strong><img class="qr-image" src="$qrImage" alt="QR booking ${e(order.code)}"/><div class="qr-note">${e(tr(context, "Pindai QR ini untuk membaca kode booking."))}</div></div>
                <p class="note">${e(tr(context, "Tunjukkan boarding pass dan identitas yang sesuai saat proses boarding. Dokumen ini diterbitkan oleh proyek tugas KAInusa, bukan KAI."))}</p>
            """.trimIndent()
        )
        printHtml(context, "${tr(context, "Boarding Pass")} ${order.code}", html)
    }

    fun printPaymentReceipt(context: Context, order: Order) {
        val en = language(context) == "en"
        val locale = if (en) java.util.Locale.ENGLISH else LOCALE_ID
        val paidAt = if (order.paidAt > 0L) {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(order.paidAt), ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", locale))
        } else tr(context, "Tidak tersedia")
        val subtotal = (order.total + order.discountAmount - SERVICE_FEE).coerceAtLeast(0)
        val status = when (order.status) {
            OrderStatus.MENUNGGU -> tr(context, "MENUNGGU PEMBAYARAN")
            OrderStatus.KEDALUWARSA -> tr(context, "Kedaluwarsa")
            OrderStatus.DIBATALKAN -> "${tr(context, "Dibatalkan")} · ${rupiah(order.refundAmount)}"
            else -> tr(context, "LUNAS")
        }
        val html = page(
            title = "${tr(context, "Bukti Pembayaran")} PAY-${order.code}",
            heading = tr(context, "BUKTI PEMBAYARAN"),
            subtitle = tr(context, "KAInusa · Jelajah Nusantara naik kereta"),
            body = """
                <div class="status">${e(status)}</div>
                <div class="meta"><b>${e(tr(context, "No. bukti"))}:</b> PAY-${e(order.code)}<br/><b>${e(tr(context, "Tanggal pembayaran"))}:</b> ${e(paidAt)}</div>
                <h3>${e(tr(context, "Detail perjalanan"))}</h3>
                <div class="route"><div><small>${e(tr(context, "ASAL"))}</small><strong>${e(order.from.name)}</strong><b>${e(order.from.code)}</b></div><div class="arrow">→</div><div><small>${e(tr(context, "TUJUAN"))}</small><strong>${e(order.to.name)}</strong><b>${e(order.to.code)}</b></div></div>
                <div class="grid">
                  ${cell(tr(context, "Kereta"), order.trainName)}${cell(tr(context, "Kelas"), order.kelas)}
                  ${cell(tr(context, "Tanggal"), order.date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)))}${cell(tr(context, "Berangkat"), order.depart)}
                  ${cell(tr(context, "Kursi"), order.seats)}${cell(tr(context, "Kode booking"), order.code)}
                </div>
                <h3>${e(tr(context, "Rincian pembayaran"))}</h3>
                <table><tbody>
                  <tr><td>${e(tr(context, "Metode pembayaran"))}</td><td class="right">${e(order.method.ifBlank { "-" })}</td></tr>
                  <tr><td>${e(tr(context, "Referensi pembayaran"))}</td><td class="right">${e(order.paymentReference.ifBlank { "-" })}</td></tr>
                  <tr><td>${e(tr(context, "Harga tiket"))}</td><td class="right">${rupiah(subtotal)}</td></tr>
                  ${if (order.discountAmount > 0) "<tr><td>${e(tr(context, "Promo"))} (${e(order.promoCode)})</td><td class=\"right\">-${rupiah(order.discountAmount)}</td></tr>" else ""}
                  <tr><td>${e(tr(context, "Biaya layanan"))}</td><td class="right">${rupiah(SERVICE_FEE)}</td></tr>
                  <tr class="total"><td>${e(tr(context, "Total dibayar"))}</td><td class="right">${rupiah(order.total)}</td></tr>
                </tbody></table>
                <p class="note">${e(tr(context, "Dokumen proyek tugas KAInusa, bukan bukti transaksi bank."))}</p>
            """.trimIndent()
        )
        printHtml(context, "${tr(context, "Bukti Pembayaran")} PAY-${order.code}", html)
    }

    private fun qrDataUri(value: String): String {
        val matrix = QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 320, 320)
        val bitmap = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                bitmap.setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
            }
        }
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        bitmap.recycle()
        return "data:image/png;base64," + Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
    }

    private fun cell(label: String, value: String): String =
        "<div class=\"cell\"><small>${e(label)}</small><strong>${e(value)}</strong></div>"

    private fun e(value: String): String = TextUtils.htmlEncode(value)

    private fun page(title: String, heading: String, subtitle: String, body: String): String = """
        <!doctype html><html><head><meta charset="utf-8"/><meta name="viewport" content="width=device-width, initial-scale=1"/>
        <title>${e(title)}</title><style>
        @page { size: A4; margin: 18mm; }
        * { box-sizing: border-box; }
        body { font-family: Arial, sans-serif; color: #172554; margin: 0; font-size: 12px; }
        .brand { color: #1847ba; font-size: 13px; font-weight: 800; letter-spacing: 1px; }
        h1 { color: #1847ba; font-size: 24px; margin: 8px 0 4px; }
        .subtitle { color: #64748b; margin-bottom: 22px; }
        .status { display: inline-block; background: #ddf3e4; color: #1b5e37; border-radius: 5px; padding: 8px 12px; font-weight: 700; margin-bottom: 18px; }
        .route { display: flex; align-items: center; justify-content: space-between; border: 1px solid #cbd5e1; border-radius: 10px; padding: 18px; margin-bottom: 16px; }
        .route div { width: 42%; } .route small, .cell small { display: block; color: #64748b; font-size: 10px; margin-bottom: 5px; }
        .route strong { display: block; font-size: 16px; } .route b { display: block; color: #1847ba; font-size: 20px; margin-top: 3px; }
        .route .arrow { width: 12%; text-align: center; color: #ff8a1f; font-size: 24px; }
        .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin: 14px 0 20px; }
        .cell { border: 1px solid #e2e8f0; border-radius: 7px; padding: 10px; min-height: 52px; }
        .cell strong { font-size: 13px; }
        h3 { font-size: 14px; margin: 20px 0 9px; }
        table { width: 100%; border-collapse: collapse; margin: 8px 0 16px; }
        th, td { border-bottom: 1px solid #e2e8f0; padding: 10px 8px; text-align: left; }
        th { background: #eff4ff; color: #172554; }
        .right { text-align: right; } .total td { font-weight: 800; font-size: 15px; color: #1847ba; border-top: 2px solid #1847ba; }
        .code { text-align: center; background: #eff4ff; border-radius: 10px; padding: 18px; margin-top: 18px; }
        .code small { display: block; color: #64748b; } .code strong { display: block; font-size: 28px; letter-spacing: 5px; color: #1847ba; margin: 7px 0; }
        .qr-image { display: block; width: 150px; height: 150px; margin: 12px auto 6px; }
        .qr-note, .note, .meta { color: #64748b; line-height: 1.6; } .note { margin-top: 22px; font-size: 10px; }
        </style></head><body>
        <div class="brand">KAInusa</div><h1>${e(heading)}</h1><div class="subtitle">${e(subtitle)}</div>
        $body
        </body></html>
    """.trimIndent()

    private fun printHtml(context: Context, jobName: String, html: String) {
        val webView = WebView(context)
        webView.setBackgroundColor(Color.WHITE)
        webView.settings.javaScriptEnabled = false
        webView.webViewClient = object : WebViewClient() {
            private var submitted = false
            override fun onPageFinished(view: WebView, url: String?) {
                if (submitted) return
                submitted = true
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = view.createPrintDocumentAdapter(jobName)
                val attributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                    .build()
                printManager.print(jobName, adapter, attributes)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
