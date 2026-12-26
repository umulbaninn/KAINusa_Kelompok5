# KAI Nusantara (KAInusa)

Aplikasi Android simulasi pemesanan tiket kereta api, dibuat dengan Kotlin. Proyek Kelompok 5.

> Ini aplikasi demo. Jadwal, harga, dan pembayaran hanya simulasi, dan data disimpan lokal di perangkat (SharedPreferences). Jangan masukkan data pribadi atau kata sandi asli.

## Fitur

- Daftar, masuk, lupa kata sandi, ganti kata sandi, dan edit profil
- Layanan Antar Kota, Lokal, Komuter, LRT, dan Kereta Bandara
- Pencarian jadwal, pemilihan kursi, dan data penumpang
- Simulasi pembayaran dengan batas waktu 15 menit
- Kode promo: `NEW10`, `MUDIK15`, `WEEKEND12`
- E-tiket dengan kode QR, bukti pembayaran, dan cetak dokumen
- Riwayat tiket dan pembatalan (paling lambat 30 menit sebelum berangkat, potongan 25%, biaya layanan tidak dikembalikan)
- Notifikasi di dalam aplikasi
- Bahasa Indonesia dan Inggris

## Teknologi

- Kotlin, XML layout, View Binding
- Satu Activity dengan beberapa Fragment
- Material Components, RecyclerView, ViewPager2
- ZXing (kode QR)
- Android Gradle Plugin 9.4.1
- minSdk 26 (Android 8.0), targetSdk dan compileSdk 37

## Cara Menjalankan

1. Clone repository:
   ```bash
   git clone https://github.com/umulbaninn/KAINusa_Kelompok5.git
   ```
2. Buka foldernya di Android Studio versi terbaru yang mendukung Android Gradle Plugin 9.4.1.
3. Tunggu Gradle Sync selesai (butuh internet). Pasang Android SDK 37 jika diminta.
4. Pilih emulator atau HP (Android 8.0 ke atas), lalu klik **Run**.

## Akun Demo

| Email | Kata sandi |
|---|---|
| `demo@kainusa.test` | `kainusa123` |

## Struktur Kode

Lokasi: `app/src/main/java/com/example/kainusa/`

| File | Isi |
|---|---|
| `MainActivity.kt` | Activity utama dan navigasi |
| `AuthFragments.kt` | Splash, login, daftar, profil |
| `HomeFragments.kt` | Beranda dan pencarian |
| `BookingFragments.kt` | Jadwal, kursi, penumpang, pembayaran |
| `TicketFragments.kt` | Tiket, bukti bayar, riwayat |
| `Schedules.kt` | Stasiun, layanan, dan jadwal |
| `BookingRules.kt` | Aturan pesanan, pembatalan, validasi |
| `PromoCatalog.kt` | Daftar dan syarat promo |
| `DemoStore.kt` | Penyimpanan data lokal |

## Anggota Kelompok 5

| Nama | NIM |
|---|---|
| (Umul Banin) | (1224023) |
| (Zaky Permana Sidiq) | (1224015) |
| (Diva Anastasya) | (1224026) |
