package com.example.kainusa

import java.time.DayOfWeek
import java.time.LocalDate

data class PromoDefinition(
    val id: String,
    val title: String,
    val description: String,
    val code: String,
    val percent: Int,
    val maxDiscount: Int,
    val minSpend: Int,
    val terms: List<String>,
    val usageSteps: List<String>,
    val imageRes: Int
) {

    fun discount(ticketSubtotal: Int): Int =
        if (ticketSubtotal < minSpend) 0 else minOf(ticketSubtotal * percent / 100, maxDiscount)
}

object PromoCatalog {
    private val generalExpiry = LocalDate.of(2027, 12, 31)
    private val mudikStart = LocalDate.of(2026, 12, 8)
    private val mudikEnd = LocalDate.of(2027, 3, 31)

    private val standardUsage = listOf(
        "Pilih layanan, rute, tanggal keberangkatan, dan jumlah penumpang.",
        "Pilih jadwal kereta dan kursi, lalu lengkapi data seluruh penumpang.",
        "Pada halaman pembayaran, tekan bagian Pilih promo.",
        "Pilih kode promo yang memenuhi syarat. Diskon akan dihitung otomatis dari subtotal harga tiket.",
        "Periksa rincian diskon dan total akhir, kemudian lanjutkan pembayaran."
    )

    val items = listOf(
        PromoDefinition(
            id = "new_user",
            title = "Promo Pengguna Baru",
            description = "Selamat datang di KAInusa! Nikmati potongan harga untuk pemesanan tiket pertamamu. Promo ini ditujukan bagi akun yang belum pernah menyelesaikan transaksi di KAInusa.",
            code = "NEW10",
            percent = 10,
            maxDiscount = 25_000,
            minSpend = 100_000,
            terms = listOf(
                "Khusus akun KAInusa yang belum pernah menyelesaikan transaksi.",
                "Diskon 10% dari subtotal harga tiket, maksimal Rp25.000.",
                "Minimum subtotal harga tiket Rp100.000, di luar biaya layanan.",
                "Berlaku untuk seluruh layanan dan kelas kereta.",
                "Hanya dapat digunakan satu kali untuk satu akun.",
                "Satu transaksi hanya dapat menggunakan satu kode promo dan tidak dapat digabungkan dengan promo lain.",
                "Berlaku sampai 31 Desember 2027."
            ),
            usageSteps = standardUsage,
            imageRes = R.drawable.promo_pengguna_baru
        ),
        PromoDefinition(
            id = "mudik",
            title = "Promo Mudik Hemat",
            description = "Rencanakan perjalanan antarkota bersama keluarga dengan harga tiket yang lebih hemat. Gunakan promo ini untuk perjalanan kereta antarkota selama periode mudik yang ditentukan.",
            code = "MUDIK15",
            percent = 15,
            maxDiscount = 50_000,
            minSpend = 200_000,
            terms = listOf(
                "Berlaku khusus untuk layanan kereta antarkota.",
                "Diskon 15% dari subtotal harga tiket, maksimal Rp50.000.",
                "Minimum subtotal harga tiket Rp200.000, di luar biaya layanan.",
                "Tanggal keberangkatan 8 Desember 2026 sampai 31 Maret 2027.",
                "Berlaku satu kali untuk setiap transaksi.",
                "Satu transaksi hanya dapat menggunakan satu kode promo dan tidak dapat digabungkan dengan promo lain."
            ),
            usageSteps = standardUsage,
            imageRes = R.drawable.promo_mudik
        ),
        PromoDefinition(
            id = "weekend",
            title = "Promo Weekend Getaway",
            description = "Isi akhir pekan dengan perjalanan seru. Dapatkan potongan harga untuk perjalanan yang memiliki tanggal keberangkatan pada hari Sabtu atau Minggu.",
            code = "WEEKEND12",
            percent = 12,
            maxDiscount = 30_000,
            minSpend = 150_000,
            terms = listOf(
                "Berlaku untuk tanggal keberangkatan hari Sabtu atau Minggu.",
                "Diskon 12% dari subtotal harga tiket, maksimal Rp30.000.",
                "Minimum subtotal harga tiket Rp150.000, di luar biaya layanan.",
                "Berlaku untuk seluruh layanan dan kelas kereta.",
                "Berlaku sampai 31 Desember 2027.",
                "Satu transaksi hanya dapat menggunakan satu kode promo dan tidak dapat digabungkan dengan promo lain."
            ),
            usageSteps = standardUsage,
            imageRes = R.drawable.promo_weekend
        )
    )

    fun find(id: String?): PromoDefinition? = items.firstOrNull { it.id == id }

    fun imageFor(promo: PromoDefinition, language: String): Int {
        if (language != "en") return promo.imageRes
        return when (promo.id) {
            "new_user" -> R.drawable.promo_pengguna_baru_en
            "mudik" -> R.drawable.promo_mudik_en
            "weekend" -> R.drawable.promo_weekend_en
            else -> promo.imageRes
        }
    }

    private fun hasCompletedTransaction(vm: BookingViewModel, store: DemoStore): Boolean {

        return (vm.orders + store.readOrders())
            .distinctBy { it.code }
            .filter { it.code != vm.holdCode }
            .any {
                it.status == OrderStatus.LUNAS || it.status == OrderStatus.SELESAI || it.paidAt > 0L ||
                    (it.status == OrderStatus.MENUNGGU && it.promoCode == "NEW10")
            }
    }

    fun isEligible(promo: PromoDefinition, vm: BookingViewModel, store: DemoStore): Boolean {
        val subtotal = vm.ticketTotal
        if (subtotal < promo.minSpend) return false

        return when (promo.id) {
            "new_user" -> !hasCompletedTransaction(vm, store) && !LocalDate.now().isAfter(generalExpiry)
            "mudik" -> vm.service == Service.INTERCITY &&
                !vm.date.isBefore(mudikStart) && !vm.date.isAfter(mudikEnd)
            "weekend" -> vm.date.dayOfWeek in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) &&
                !LocalDate.now().isAfter(generalExpiry)
            else -> false
        }
    }

    fun unavailableReason(promo: PromoDefinition, vm: BookingViewModel, store: DemoStore): String {
        return when (promo.id) {
            "new_user" -> when {
                hasCompletedTransaction(vm, store) -> "Promo ini hanya untuk akun yang belum pernah menyelesaikan transaksi."
                LocalDate.now().isAfter(generalExpiry) -> "Promo sudah berakhir pada 31 Desember 2027."
                vm.ticketTotal < promo.minSpend -> "Minimum harga tiket Rp100.000."
                else -> "Promo belum dapat digunakan."
            }
            "mudik" -> when {
                vm.service != Service.INTERCITY -> "Promo hanya berlaku untuk kereta antarkota."
                vm.date.isBefore(mudikStart) || vm.date.isAfter(mudikEnd) ->
                    "Tanggal keberangkatan harus 8 Desember 2026–31 Maret 2027."
                vm.ticketTotal < promo.minSpend -> "Minimum harga tiket Rp200.000."
                else -> "Promo belum dapat digunakan."
            }
            "weekend" -> when {
                LocalDate.now().isAfter(generalExpiry) -> "Promo sudah berakhir pada 31 Desember 2027."
                vm.date.dayOfWeek !in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) ->
                    "Promo hanya berlaku untuk keberangkatan Sabtu atau Minggu."
                vm.ticketTotal < promo.minSpend -> "Minimum harga tiket Rp150.000."
                else -> "Promo belum dapat digunakan."
            }
            else -> "Promo tidak tersedia."
        }
    }
}
