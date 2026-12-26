package com.example.kainusa

data class AppNotification(
    val id: String,
    val category: String,
    val title: String,
    val message: String,
    val timeLabel: String
)

object NotificationCatalog {
    val items = listOf(
        AppNotification(
            id = "promo_hari_ini",
            category = "Promo",
            title = "Promo terbaru KAInusa!",
            message = "Cek promo Pengguna Baru, Mudik Hemat, dan Weekend Getaway di dashboard. Pilih promo yang sesuai syarat pada halaman pembayaran.",
            timeLabel = "Hari ini"
        ),
        AppNotification(
            id = "pembaruan_aplikasi",
            category = "Pembaruan aplikasi",
            title = "Pembaruan KAInusa tersedia",
            message = "Kami telah memperbarui aplikasi untuk meningkatkan kenyamanan penggunaan dan pemesanan tiket. Terima kasih telah menggunakan KAInusa.",
            timeLabel = "Hari ini"
        )
    )
}
