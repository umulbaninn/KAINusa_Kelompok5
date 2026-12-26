package com.example.kainusa

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.EditText

object LanguageManager {

    var current = "id"
    val dateLocale: java.util.Locale
        get() = if (current == "en") java.util.Locale.ENGLISH else java.util.Locale("id", "ID")

    private val en = mapOf(
        "Beranda" to "Home", "Tiket" to "Tickets", "Profil" to "Profile",
        "Kelola akunmu" to "Manage your account", "Nama lengkap" to "Full name",
        "Email akun" to "Account email", "Nomor HP" to "Phone number",
        "Nomor HP (opsional)" to "Phone number (optional)", "Tanggal lahir" to "Date of birth",
        "Belum diisi" to "Not set", "Edit profil" to "Edit profile",
        "Riwayat pesanan" to "Order history", "Ganti kata sandi" to "Change password",
        "Metode pembayaran saya" to "My payment methods", "Bahasa" to "Language",
        "Keluar dari akun" to "Log out", "Keluar dari akun?" to "Log out?",
        "Keluar" to "Log out", "Batal" to "Cancel", "Simpan" to "Save",
        "Bahasa: Indonesia" to "Language: Indonesian", "Informasi pribadi" to "Personal information",
        "Pengaturan akun" to "Account settings", "Belum ada metode tersimpan" to "No saved methods",
        "Pilih tanggal lahir" to "Select date of birth", "Masukkan kata sandi lama" to "Enter current password",
        "Masukkan kata sandi baru" to "Enter new password", "Ulangi kata sandi baru" to "Confirm new password",
        "Masukkan nama lengkap" to "Enter full name", "Contoh 081234567890" to "Example: 081234567890",
        "Pilih metode yang ingin disimpan" to "Select methods you want to save",
        "Metode tersimpan" to "Saved method", "Informasi pribadi" to "Personal information",
        "Selamat pagi," to "Good morning,", "Selamat siang," to "Good afternoon,",
        "Selamat sore," to "Good afternoon,", "Selamat malam," to "Good evening,",
        "Nama Pengguna" to "User", "Cari tiket" to "Find tickets", "Cari kereta" to "Search trains",
        "Dari" to "From", "Ke" to "To", "Stasiun asal" to "Departure station",
        "Stasiun tujuan" to "Destination station", "Tanggal" to "Date", "Penumpang" to "Passengers",
        "Kelas" to "Class", "Semua" to "All", "Ekonomi" to "Economy", "Bisnis" to "Business",
        "Eksekutif" to "Executive", "Ekonomi premium" to "Premium Economy", "Sekali jalan" to "One way", "Pulang pergi" to "Round trip",
        "Pilih kursi" to "Select seats", "Pilih kursi pulang" to "Select return seats",
        "Data penumpang" to "Passenger details", "Isi sesuai kartu identitas" to "Enter details as shown on the ID",
        "Pembayaran" to "Payment", "Periksa pesananmu" to "Review your order",
        "Metode pembayaran" to "Payment method", "Total" to "Total", "Total bayar" to "Total payment",
        "Lanjut" to "Continue", "Lanjut bayar" to "Continue to payment", "Konfirmasi bayar" to "Confirm payment",
        "Detail pembayaran" to "Payment details", "Petunjuk pembayaran" to "Payment instructions",
        "E-tiket" to "E-ticket", "Tunjukkan kode ini di stasiun" to "Show this code at the station",
        "Lihat riwayat" to "View history", "Pilih" to "Select", "Pilih metode pembayaran terlebih dahulu" to "Please select a payment method first",
        "Virtual Account" to "Virtual Account", "QRIS" to "QRIS", "E-Wallet" to "E-Wallet",
        "Transfer melalui rekening bank" to "Pay through a bank account", "Pembayaran menggunakan kode QR" to "Pay using a QR code",
        "Bayar menggunakan saldo dompet digital" to "Pay using your digital wallet balance",
        "Nomor HP" to "Phone number", "Nomor identitas" to "Identity number", "Nama lengkap wajib diisi" to "Full name is required",
        "Email wajib diisi" to "Email is required", "Kata sandi" to "Password", "Kata sandi wajib diisi" to "Password is required",
        "Kata sandi minimal 6 karakter" to "Password must be at least 6 characters",
        "Konfirmasi kata sandi" to "Confirm password", "Konfirmasi kata sandi tidak sama" to "Passwords do not match",
        "Masuk" to "Log in", "Daftar" to "Register", "Buat akun KAInusa" to "Create a KAInusa account",
        "Belum punya akun? Daftar sekarang" to "Don't have an account? Register now",
        "Sudah punya akun? Masuk" to "Already have an account? Log in", "Lupa kata sandi?" to "Forgot password?",
        "Selamat datang kembali" to "Welcome back", "Jelajah Nusantara" to "Explore the Archipelago",
        "Pilih Perjalananmu" to "Choose Your Journey", "Tiket dalam Genggaman" to "Tickets at Your Fingertips",
        "Lewati" to "Skip", "Mulai Sekarang" to "Get Started", "Lanjut" to "Next",
        "Tujuan populer" to "Popular destinations", "Pencarian terakhir" to "Recent searches",
        "Promo untukmu" to "Promotions for you", "Antar Kota" to "Intercity", "Lokal" to "Local",
        "Komuter" to "Commuter", "Bandara" to "Airport", "Aktif" to "Active", "Selesai" to "Completed",
        "Lunas" to "Paid", "Menunggu bayar" to "Awaiting payment", "Belum diisi" to "Not provided",
        "Metode pembayaran saya" to "My payment methods", "Belum ada metode tersimpan" to "No saved methods",
        "Pilih metode yang ingin disimpan" to "Select methods you want to save",
        "Metode pembayaran berhasil diperbarui" to "Payment methods updated",
        "Kata sandi lama" to "Current password", "Kata sandi baru" to "New password",
        "Ulangi kata sandi baru" to "Confirm new password", "Kata sandi lama salah" to "Current password is incorrect",
        "Kata sandi berhasil diubah" to "Password changed successfully", "Pilih bahasa aplikasi" to "Choose app language",
        "Bahasa Indonesia" to "Indonesian", "Inggris" to "English", "Bahasa berhasil diubah" to "Language updated",
        "Tanggal lahir belum diisi" to "Date of birth not set", "Pilih tanggal lahir" to "Select date of birth",
        "Profil tersimpan" to "Profile saved", "Profil belum bisa disimpan. Coba lagi." to "Could not save profile. Please try again.",
        "Nomor HP (opsional)" to "Phone number (optional)", "Gunakan 8–15 digit, boleh diawali +" to "Use 8–15 digits; may start with +",
        "Konfirmasi" to "Confirm", "Akun berhasil dibuat. Silakan masuk." to "Account created. Please log in.",
        "Email atau kata sandi salah" to "Incorrect email or password", "Format email tidak valid" to "Invalid email format",
        "Email sudah terdaftar atau tidak dapat digunakan" to "Email is already registered or unavailable",
        "Riwayat pesanan" to "Order history", "Semua perjalananmu" to "All your journeys",
        "Informasi pribadi" to "Personal information", "Pengaturan akun" to "Account settings",
        "Metode tersimpan" to "Saved method", "Nomor virtual account otomatis" to "Automatic virtual account number",
        "Scan kode QR" to "Scan the QR code",
        "Promo untukmu" to "Promotions for you", "Tujuan populer" to "Popular destinations",
        "Sisa kursi" to "Seats left", "Pilih tanggal pulang" to "Choose return date",
        "Pilih jumlah penumpang" to "Choose passenger count", "Jumlah penumpang" to "Passenger count",
        "Tersedia" to "Available", "Terisi" to "Occupied", "Dipilih" to "Selected",
        "ARAH DEPAN KERETA" to "FRONT OF TRAIN", "Gerbong 1" to "Coach 1",
        "Gerbong 2" to "Coach 2", "Gerbong 3" to "Coach 3", "Kode booking" to "Booking code",
        "Kode pembayaran" to "Payment code", "Nomor pembayaran" to "Payment number",
        "Nomor virtual account" to "Virtual account number", "Salin nomor pembayaran" to "Copy payment number",
        "Pembayaran berhasil" to "Payment successful", "Pembayaran berhasil" to "Payment successful",
        "E-tiket tersedia setelah pembayaran lunas" to "E-ticket is available after payment is completed",
        "Pencarian terakhir" to "Recent searches", "Pilih kelas perjalanan" to "Choose travel class",
        "Tanggal berangkat sudah lewat" to "Departure date has passed", "Wajib diisi" to "Required",
        "Harus 16 digit" to "Must be 16 digits", "Minimal 6 karakter" to "At least 6 characters",
        "Sesuai KTP" to "As shown on ID", "Contoh promo" to "Sample promotion",
        "Contoh promo kemerdekaan" to "Independence Day promotion", "Contoh promo mudik" to "Homecoming promotion",
        "Contoh promo pengguna baru" to "New user promotion", "Tiket" to "Tickets",
        "Biaya layanan" to "Service fee", "Total yang harus dibayar" to "Total amount due",
        "Ganti metode pembayaran" to "Change payment method", "Bayar" to "Pay",
        "Kembali" to "Back", "Ubah pencarian" to "Change search", "Pulang" to "Return",
        "Berangkat" to "Departure", "Selesaikan dalam" to "Complete in",
        "Tukar" to "Swap", "Jadwal tidak tersedia" to "No schedules available",
        "Ulangi kata sandi" to "Repeat password", "Pilih 1 sampai 4 penumpang" to "Choose 1 to 4 passengers",
        "Pilih stasiun asal dan tujuan yang berbeda" to "Choose different departure and destination stations",
        "Pilih tanggal pulang setelah tanggal berangkat" to "Choose a return date after the departure date",
        "Waktu pembayaran habis. Pesanan dibatalkan." to "Payment time expired. The order was cancelled.",
        "Pembayaran belum dapat dikonfirmasi. Periksa data pesanan." to "Payment could not be confirmed. Check your order details.",
        "Nomor pembayaran berhasil disalin" to "Payment number copied",
        "Kode QR pembayaran" to "Payment QR code", "Kode pembayaran" to "Payment code",
        "Nomor pembayaran" to "Payment number", "Nomor virtual account" to "Virtual account number",
        "Pilih jumlah penumpang" to "Choose passenger count", "Jumlah penumpang" to "Passenger count",
        "Jadwal tidak tersedia" to "No schedules available", "Tukar" to "Swap",
        "/orang" to "/person", "Pilih tanggal pulang" to "Choose return date",
        "Pembayaran berhasil" to "Payment successful", "E-tiket tersedia setelah pembayaran lunas" to "E-ticket is available after payment is completed",
        "Kamu perlu masuk kembali untuk memesan tiket." to "You will need to log in again to book tickets.",
        "Kata sandi akun demo tidak dapat diubah." to "The demo account password cannot be changed.",
        "Kata sandi belum bisa diubah. Coba lagi." to "Password could not be changed. Please try again.",
        "Metode pembayaran berhasil diperbarui" to "Payment methods updated",
        "Pilih metode pembayaran yang ingin disimpan agar lebih mudah digunakan saat memesan tiket." to "Select payment methods to make them easier to use during checkout.",
        "Temukan perjalanan kereta dan jelajahi berbagai kota di Indonesia bersama KAInusa." to "Find train journeys and explore cities across Indonesia with KAInusa.",
        "Tentukan stasiun asal, tujuan, tanggal, kelas, dan kursi sesuai kebutuhanmu." to "Choose your departure station, destination, date, class, and seats.",
        "Pesan perjalanan dengan mudah dan simpan informasi tiketmu dalam satu aplikasi." to "Book your journey easily and keep your ticket information in one app.",
        "Pilih stasiun asal dan tujuan yang berbeda" to "Choose different departure and destination stations",
        "Pilih tanggal pulang setelah tanggal berangkat" to "Choose a return date after the departure date",
        "Pilih 1 sampai 4 penumpang" to "Choose 1 to 4 passengers",
        "Pilih metode pembayaran terlebih dahulu" to "Please select a payment method first",
        "Waktu pembayaran habis. Pesanan dibatalkan." to "Payment time expired. The order was cancelled.",
        "Nomor pembayaran berhasil disalin" to "Payment number copied",
        "Akun berhasil dibuat. Silakan masuk." to "Account created. Please log in.",
        "Email atau kata sandi salah" to "Incorrect email or password",
        "Notifikasi" to "Notifications",
        "Promo dan pembaruan untukmu" to "Promotions and updates for you",
        "Terbaru" to "Latest",
        "Tandai semua dibaca" to "Mark all as read",
        "Belum ada notifikasi." to "No notifications yet.",
        "Baru" to "New",
        "Promo" to "Promotion",
        "Pembaruan aplikasi" to "App update",
        "Promo spesial hari ini!" to "Special promotion today!",
        "Nikmati diskon 20% untuk perjalanan kereta pilihan. Pesan tiketmu sekarang sebelum promo berakhir." to "Enjoy 20% off selected train journeys. Book your ticket now before the promotion ends.",
        "Pembaruan KAInusa tersedia" to "KAInusa update available",
        "Kami telah memperbarui aplikasi untuk meningkatkan kenyamanan penggunaan dan pemesanan tiket. Terima kasih telah menggunakan KAInusa." to "We have updated the app to improve your experience and ticket booking. Thank you for using KAInusa.",
        "Hari ini" to "Today",
        "Semua notifikasi ditandai sudah dibaca" to "All notifications marked as read",
        "Tutup" to "Close",
        "Boarding Pass" to "Boarding Pass",
        "Tunjukkan saat boarding di stasiun" to "Show this at the station when boarding",
        "Tiba" to "Arrival",
        "Cetak Boarding Pass" to "Print Boarding Pass",
        "Lihat Bukti Pembayaran" to "View Payment Receipt",
        "Bukti Pembayaran" to "Payment Receipt",
        "Rincian transaksi tiket KAInusa" to "KAInusa ticket transaction details",
        "Bukti pembayaran berhasil" to "Payment receipt generated",
        "No. bukti" to "Receipt no.",
        "Tanggal pembayaran" to "Payment date",
        "Detail perjalanan" to "Travel details",
        "Rincian pembayaran" to "Payment breakdown",
        "Referensi pembayaran" to "Payment reference",
        "Harga tiket" to "Ticket price",
        "Total dibayar" to "Total paid",
        "LUNAS" to "PAID",
        "MENUNGGU PEMBAYARAN" to "AWAITING PAYMENT",
        "Cetak Bukti Pembayaran" to "Print Payment Receipt",
        "Kembali ke Boarding Pass" to "Back to Boarding Pass",
        "Data penumpang tidak tersedia" to "Passenger details unavailable",
        "Data pesanan tidak tersedia" to "Order details unavailable",
        "Tidak tersedia" to "Not available",
        "Total pembayaran" to "Payment total",
        "Konfirmasi pembayaran" to "Confirm payment",
        "Belum" to "Not yet",
        "Pastikan kamu sudah menyelesaikan pembayaran. Lanjutkan?" to "Make sure you have completed the payment. Continue?",
        "1. Buka aplikasi pembayaran yang mendukung QRIS.\n2. Pilih menu Scan atau Bayar dengan QR.\n3. Pindai kode QR di atas.\n4. Periksa nominal pembayaran sebelum melanjutkan." to "1. Open a payment app that supports QRIS.\n2. Select Scan or Pay with QR.\n3. Scan the QR code above.\n4. Check the payment amount before continuing.",
        "1. Buka aplikasi mobile banking atau internet banking.\n2. Pilih menu Transfer atau Virtual Account.\n3. Masukkan nomor virtual account di atas.\n4. Pastikan nama dan nominal pembayaran sesuai.\n5. Selesaikan pembayaran pada aplikasi bank." to "1. Open your mobile or internet banking app.\n2. Select Transfer or Virtual Account.\n3. Enter the virtual account number above.\n4. Make sure the name and payment amount are correct.\n5. Complete the payment in your banking app.",
        "1. Buka aplikasi \$method.\n2. Pilih menu pembayaran atau tagihan.\n3. Ikuti instruksi pembayaran pada aplikasi.\n4. Pastikan nominal pembayaran sesuai." to "1. Open the \$method app.\n2. Select the payment or bills menu.\n3. Follow the payment instructions in the app.\n4. Make sure the payment amount is correct.",
        "Total" to "Total",
        "Pilih" to "Select",
        "Kursi" to "Seat",
        "Cetak Boarding Pass" to "Print Boarding Pass",
        "Cetak Bukti Pembayaran" to "Print Payment Receipt",
        "TIKET TERKONFIRMASI" to "TICKET CONFIRMED",
        "BOARDING PASS" to "BOARDING PASS",
        "BUKTI PEMBAYARAN" to "PAYMENT RECEIPT",
        "KAInusa · Jelajah Nusantara naik kereta" to "KAInusa · Explore the Archipelago by Train",
        "ASAL" to "FROM", "TUJUAN" to "TO",
        "Nama penumpang" to "Passenger name",
        "KODE BOOKING" to "BOOKING CODE",
        "Pindai QR ini untuk membaca kode booking." to "Scan this QR code to read the booking code.",
        "Tunjukkan boarding pass dan identitas yang sesuai saat proses boarding. Dokumen ini diterbitkan oleh proyek tugas KAInusa, bukan KAI." to "Show this boarding pass and matching identification when boarding. This document is issued by the KAInusa student project, not by KAI.",
        "Dokumen proyek tugas KAInusa, bukan bukti transaksi bank." to "KAInusa student project document, not a bank transaction record.",
        "Nomor HP" to "Phone number",
        "Tanggal lahir" to "Date of birth",
        "Pilih tanggal lahir" to "Select date of birth",
        "Nomor HP wajib diisi" to "Phone number is required",
        "Tanggal lahir wajib dipilih" to "Date of birth is required",
        "Detail promo" to "Promotion details",
        "Promo Pengguna Baru" to "New User Promotion",
        "Promo Mudik Hemat" to "Homecoming Saver Promotion",
        "Promo Weekend Getaway" to "Weekend Getaway Promotion",
        "Promo pengguna baru" to "New user promotion",
        "Promo mudik hemat" to "Homecoming saver promotion",
        "Promo weekend getaway" to "Weekend getaway promotion",
        "Selamat datang di KAInusa! Nikmati potongan harga untuk pemesanan tiket pertamamu. Promo ini ditujukan bagi akun yang belum pernah menyelesaikan transaksi di KAInusa." to "Welcome to KAInusa! Enjoy a discount on your first ticket booking. This offer is for accounts that have never completed a transaction on KAInusa.",
        "Rencanakan perjalanan antarkota bersama keluarga dengan harga tiket yang lebih hemat. Gunakan promo ini untuk perjalanan kereta antarkota selama periode mudik yang ditentukan." to "Plan an intercity trip with your family and save on tickets. Use this offer for intercity train journeys during the specified homecoming period.",
        "Isi akhir pekan dengan perjalanan seru. Dapatkan potongan harga untuk perjalanan yang memiliki tanggal keberangkatan pada hari Sabtu atau Minggu." to "Make your weekend special. Get a discount on journeys departing on Saturday or Sunday.",
        "Diskon hanya dihitung dari subtotal harga tiket, tidak termasuk biaya layanan." to "The discount is calculated only from the ticket subtotal and excludes the service fee.",
        "Diskon 10% dari subtotal harga tiket, maksimal Rp25.000." to "10% off the ticket subtotal, up to Rp25,000.",
        "Minimum subtotal harga tiket Rp100.000, di luar biaya layanan." to "Minimum ticket subtotal Rp100,000, excluding the service fee.",
        "Diskon 15% dari subtotal harga tiket, maksimal Rp50.000." to "15% off the ticket subtotal, up to Rp50,000.",
        "Minimum subtotal harga tiket Rp200.000, di luar biaya layanan." to "Minimum ticket subtotal Rp200,000, excluding the service fee.",
        "Diskon 12% dari subtotal harga tiket, maksimal Rp30.000." to "12% off the ticket subtotal, up to Rp30,000.",
        "Minimum subtotal harga tiket Rp150.000, di luar biaya layanan." to "Minimum ticket subtotal Rp150,000, excluding the service fee.",
        "Satu transaksi hanya dapat menggunakan satu kode promo dan tidak dapat digabungkan dengan promo lain." to "Only one promotion code can be used per transaction and it cannot be combined with another offer.",
        "Pilih layanan, rute, tanggal keberangkatan, dan jumlah penumpang." to "Choose the service, route, departure date, and number of passengers.",
        "Pilih jadwal kereta dan kursi, lalu lengkapi data seluruh penumpang." to "Choose a train schedule and seats, then complete all passenger details.",
        "Pada halaman pembayaran, tekan bagian Pilih promo." to "On the payment page, tap Choose promotion.",
        "Pilih kode promo yang memenuhi syarat. Diskon akan dihitung otomatis dari subtotal harga tiket." to "Choose an eligible promotion code. The discount is calculated automatically from the ticket subtotal.",
        "Periksa rincian diskon dan total akhir, kemudian lanjutkan pembayaran." to "Review the discount details and final total, then continue to payment.",
        "Cara menggunakan" to "How to use",
        "Diskon" to "Discount",
        "Bisa digunakan" to "Available to use",
        "Belum memenuhi syarat" to "Not eligible",
        "Promo sedang dipakai" to "Promotion applied",
        "Promo tidak lagi memenuhi syarat dan telah dihapus." to "The promotion is no longer eligible and has been removed.",
        "Pilih satu promo yang memenuhi syarat. Diskon dihitung dari subtotal harga tiket, tidak termasuk biaya layanan." to "Choose one eligible promotion. The discount is calculated from the ticket subtotal and excludes the service fee.",
        "Promo ini hanya untuk akun yang belum pernah menyelesaikan transaksi." to "This promotion is only for accounts that have never completed a transaction.",
        "Promo sudah berakhir pada 31 Desember 2027." to "This promotion expired on December 31, 2027.",
        "Selamat datang di KAInusa! Nikmati potongan harga untuk pemesanan tiket pertamamu." to "Welcome to KAInusa! Enjoy a discount on your first ticket booking.",
        "Rencanakan perjalanan antarkota bersama keluarga dengan harga tiket yang lebih hemat." to "Plan an intercity trip with your family and save on train tickets.",
        "Isi akhir pekan dengan perjalanan seru. Dapatkan potongan harga untuk keberangkatan Sabtu atau Minggu." to "Make your weekend special. Get a discount for departures on Saturday or Sunday.",
        "Minimum harga tiket" to "Minimum ticket price",
        "Syarat dan ketentuan" to "Terms and conditions",
        "Promo tidak diterapkan dari halaman ini. Pilih promo yang memenuhi syarat pada halaman pembayaran." to "The promotion is not applied on this page. Select an eligible promotion at checkout.",
        "Khusus akun KAInusa yang belum pernah menyelesaikan transaksi." to "Only for KAInusa accounts that have never completed a transaction.",
        "Diskon 10% dari harga tiket, maksimal Rp25.000." to "10% off the ticket price, up to Rp25,000.",
        "Minimum transaksi harga tiket Rp100.000, di luar biaya layanan." to "Minimum ticket subtotal Rp100,000, excluding the service fee.",
        "Berlaku untuk seluruh layanan dan kelas kereta." to "Valid for all train services and classes.",
        "Hanya dapat digunakan satu kali untuk satu akun." to "Can only be used once per account.",
        "Berlaku sampai 31 Desember 2027." to "Valid until December 31, 2027.",
        "Berlaku khusus untuk layanan kereta antarkota." to "Valid only for intercity train services.",
        "Diskon 15% dari harga tiket, maksimal Rp50.000." to "15% off the ticket price, up to Rp50,000.",
        "Minimum transaksi harga tiket Rp200.000, di luar biaya layanan." to "Minimum ticket subtotal Rp200,000, excluding the service fee.",
        "Tanggal keberangkatan 8 Desember 2026 sampai 31 Maret 2027." to "Departure date must be between December 8, 2026 and March 31, 2027.",
        "Berlaku satu kali untuk setiap transaksi." to "Valid once per transaction.",
        "Tidak dapat digabungkan dengan promo lain." to "Cannot be combined with other promotions.",
        "Berlaku untuk tanggal keberangkatan hari Sabtu atau Minggu." to "Valid for departures on Saturday or Sunday.",
        "Diskon 12% dari harga tiket, maksimal Rp30.000." to "12% off the ticket price, up to Rp30,000.",
        "Minimum transaksi harga tiket Rp150.000, di luar biaya layanan." to "Minimum ticket subtotal Rp150,000, excluding the service fee.",
        "Pilih promo" to "Choose a promotion",
        "Gunakan kode promo yang tersedia" to "Use an available promotion code",
        "Diskon promo" to "Promotion discount",
        "Diskon berhasil diterapkan" to "Discount applied",
        "Ganti" to "Change",
        "Hapus promo" to "Remove promotion",
        "Belum ada promo yang memenuhi syarat" to "No eligible promotions",
        "Promo ini hanya untuk transaksi pertama." to "This promotion is only for your first transaction.",
        "Minimum harga tiket Rp100.000." to "Minimum ticket subtotal is Rp100,000.",
        "Promo hanya berlaku untuk kereta antarkota." to "This promotion is only valid for intercity trains.",
        "Tanggal keberangkatan harus 8 Desember 2026–31 Maret 2027." to "Departure must be between December 8, 2026 and March 31, 2027.",
        "Minimum harga tiket Rp200.000." to "Minimum ticket subtotal is Rp200,000.",
        "Promo hanya berlaku untuk keberangkatan Sabtu atau Minggu." to "This promotion is only valid for Saturday or Sunday departures.",
        "Minimum harga tiket Rp150.000." to "Minimum ticket subtotal is Rp150,000.",
        "Promo berhasil digunakan" to "Promotion applied successfully",
        "Promo dihapus" to "Promotion removed",
        "Promo terbaru KAInusa!" to "Latest KAInusa promotions!",
        "Cek promo Pengguna Baru, Mudik Hemat, dan Weekend Getaway di dashboard. Pilih promo yang sesuai syarat pada halaman pembayaran." to "Check New User, Homecoming Saver, and Weekend Getaway promotions on the dashboard. Select an eligible offer on the payment page.",
        "Promo pengguna baru" to "New user promotion",
        "Promo mudik hemat" to "Homecoming saver promotion",
        "Promo weekend getaway" to "Weekend getaway promotion",
        "Data pemesan" to "Booker details", "Nomor KTP (NIK, opsional)" to "ID number (NIK, optional)",
        "Nomor KTP (NIK)" to "ID number (NIK)", "16 digit sesuai KTP" to "16 digits as on your ID", "Nomor KTP wajib diisi" to "ID number is required", "Nomor KTP sudah terdaftar pada akun lain" to "This ID number is already registered to another account", "Nomor KTP harus 16 digit" to "ID number must be 16 digits",
        "Isi nomor KTP di Profil terlebih dahulu" to "Add your ID number in Profile first",
        "Kode promo" to "Promo code", "/orang" to "/person", " /orang" to " /person",
        "Promo belum dapat digunakan." to "This promotion cannot be used yet.",
        "Promo tidak tersedia." to "Promotion not available.", "Kereta" to "Train", "Data" to "Details",
        "Konfirmasi kata sandi wajib diisi" to "Password confirmation is required",
        "Email sudah terdaftar" to "This email is already registered", "Buka Profil" to "Open profile", "Detail tiket" to "Ticket details", "Saya juga penumpang" to "I am also a passenger",
        "E-tiket dan info perjalanan dikaitkan dengan kontak ini." to "Your e-ticket and trip information are linked to this contact.",
        "Email" to "Email", "Tuan" to "Mr.", "Nyonya" to "Mrs.", "KTP" to "ID card", "Paspor" to "Passport",
        "Nomor identitas" to "ID number", "Nomor paspor" to "Passport number", "16 digit" to "16 digits",
        "Pilih dari penumpang tersimpan" to "Choose a saved passenger", "Penumpang tersimpan" to "Saved passengers",
        "Minimal 3 huruf" to "At least 3 letters", "Isi nama lengkap (huruf saja)" to "Enter a full name (letters only)",
        "Nomor paspor 6–9 karakter" to "Passport number must be 6–9 characters",
        "Identitas sama dengan penumpang lain" to "Same ID as another passenger",
        "Batalkan pesanan" to "Cancel booking", "Batalkan pesanan?" to "Cancel booking?",
        "Kursi yang ditahan akan dilepas." to "The held seats will be released.",
        "Pesanan dibatalkan" to "Booking cancelled", "Batalkan tiket" to "Cancel ticket",
        "Batalkan tiket?" to "Cancel ticket?", "Batas waktu pembatalan sudah lewat" to "The cancellation deadline has passed",
        "Tiket berhasil dibatalkan." to "Ticket cancelled successfully.",
        "Tiket dibatalkan" to "Ticket cancelled", "Perjalanan selesai" to "Trip completed",
        "Pesanan sudah kedaluwarsa" to "This booking has expired",
        "Pesanan ini dibatalkan sebelum dibayar" to "This booking was cancelled before payment",
        "Dibatalkan" to "Cancelled", "Kedaluwarsa" to "Expired", "Lunas" to "Paid",
        "Menunggu bayar" to "Awaiting payment", "Semua" to "All", "Aktif" to "Active", "Selesai" to "Completed",
        "Habis" to "Sold out", "Cari nama, kode, atau kota" to "Search name, code, or city",
        "Stasiun asal" to "Departure station", "Stasiun tujuan" to "Destination station",
        "Atur ulang kata sandi" to "Reset password", "Nomor HP saat mendaftar" to "Phone number used at sign-up",
        "Data tidak cocok dengan akun terdaftar" to "The details do not match a registered account",
    )

    fun text(value: String, language: String): String = if (language == "en") en[value] ?: translateDynamic(value) else value

    private fun translateDynamic(value: String): String {
        val trip = Regex("^(Berangkat|Pulang) · (.+) · (\\d+) penumpang$").matchEntire(value)
        if (trip != null) {
            val (leg, date, count) = trip.destructured
            return "${if (leg == "Pulang") "Return" else "Departure"} · $date · $count passengers"
        }
        if (value.startsWith("Pulang: ")) return "Return: " + value.removePrefix("Pulang: ")
        val fare = Regex("^(\\d+) tiket × (Rp.+)$").matchEntire(value)
        if (fare != null) return "${fare.groupValues[1]} tickets × ${fare.groupValues[2]}"
        val coach = Regex("^Gerbong (\\d+)$").matchEntire(value)
        if (coach != null) return "Coach ${coach.groupValues[1]}"
        val page = Regex("^Halaman (\\d+) dari (\\d+)$").matchEntire(value)
        if (page != null) return "Page ${page.groupValues[1]} of ${page.groupValues[2]}"
        if (value.startsWith("Buka pilihan ")) return "Open " + value.removePrefix("Buka pilihan ") + " options"
        if (value.startsWith("QR kode booking ")) return "Booking QR code " + value.removePrefix("QR kode booking ")
        val passenger = Regex("^Penumpang (\\d+)$").matchEntire(value)
        if (passenger != null) return "Passenger ${passenger.groupValues[1]}"
        val count = Regex("^(\\d+) orang$").matchEntire(value)
        if (count != null) return "${count.groupValues[1]} passengers"
        val seats = Regex("^Sisa (\\d+) kursi$").matchEntire(value)
        if (seats != null) return "${seats.groupValues[1]} seats left"
        val complete = Regex("^Selesaikan dalam (.+)$").matchEntire(value)
        if (complete != null) return "Complete in ${complete.groupValues[1]}"
        val provider = Regex("^Pembayaran melalui (.+)$").matchEntire(value)
        if (provider != null) return "Payment through ${provider.groupValues[1]}"
        val from = Regex("^mulai (Rp.+)$").matchEntire(value)
        if (from != null) return "from ${from.groupValues[1]}"
        val otpEmail = Regex("^Masukkan kode 6 digit yang dikirim ke (.+)\\. Kode berlaku selama 5 menit\\.$").matchEntire(value)
        if (otpEmail != null) return "Enter the 6-digit code sent to ${otpEmail.groupValues[1]}. The code expires in 5 minutes."
        val chooseSeats = Regex("^Pilih (\\d+) kursi$").matchEntire(value)
        if (chooseSeats != null) return "Select ${chooseSeats.groupValues[1]} seats"
        val selectedSeats = Regex("^(\\d+) kursi · (.+)$").matchEntire(value)
        if (selectedSeats != null) return "${selectedSeats.groupValues[1]} seats · ${selectedSeats.groupValues[2]}"
        val seat = Regex("^Kursi (.+)$").matchEntire(value)
        if (seat != null) return "Seat ${seat.groupValues[1]}"
        if (value.startsWith("1. Buka aplikasi ") && value.contains("menu pembayaran atau tagihan")) {
            val app = value.substringAfter("1. Buka aplikasi ").substringBefore(".")
            return "1. Open the $app app.\n2. Select the payment or bills menu.\n3. Follow the payment instructions in the app.\n4. Make sure the payment amount is correct."
        }
        return value
    }

    fun apply(root: View, language: String) {
        if (language != "en") return
        fun visit(view: View) {
            if (view is EditText) {
                view.hint?.toString()?.let { hint ->
                    val translatedHint = text(hint, language)
                    if (translatedHint != hint) view.hint = translatedHint
                }
            } else if (view is TextView) {
                val original = view.text?.toString().orEmpty()
                val translated = text(original, language)
                if (translated != original) view.text = translated
                view.contentDescription?.toString()?.let { desc ->
                    val translatedDesc = text(desc, language)
                    if (translatedDesc != desc) view.contentDescription = translatedDesc
                }
            }
            if (view is ViewGroup) for (i in 0 until view.childCount) visit(view.getChildAt(i))
        }
        visit(root)
    }
}
