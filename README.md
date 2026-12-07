# Uangku Minggu Ini (Android Native - Kotlin + Jetpack Compose)

Aplikasi pencatat pengeluaran 10 detik/hari dengan gamifikasi streak, XP, lencana, grafik mingguan, dan generator kartu recap 9:16 (7 template) siap bagikan ke TikTok / Instagram Story.

## Fitur Utama
- **100% Offline (Room SQLite + DataStore Preferences)** tanpa biaya server.
- **Layar Home & Maskot Animasi**: Menampilkan sisa jatah harian, progress mingguan, streak, dan XP.
- **Input Cepat 10 Detik**: Keypad angka khusus (`000`, `0`, `DEL`), pilihan kategori, dan catatan opsional.
- **Ringkasan Mingguan & Grafik 7 Hari**: Grafik batang dengan indikator batas harian serta daftar lencana.
- **Generator Kartu 9:16 (1080x1920 px)**: 7 template (`Minimalis`, `Struk Belanja`, `Retro 90s`, `Neon Cyber`, `Skor Game`, `Before vs After`, `Quote Hemat`) dengan simpan PNG ke Galeri dan Android Share Sheet.
- **Pengingat Harian**: Dijadwalkan otomatis menggunakan `WorkManager`.

## Cara Build APK via GitHub Actions
1. Ekstrak file ZIP ini lalu unggah seluruh isinya ke root repositori GitHub.
2. Buka tab **Actions** dan jalankan workflow **Build Uangku APK**.
3. Setelah selesai, unduh artefak **`UangkuMingguIni-debug`** yang berisi file `app-debug.apk`.
