# Naskah Presentasi Attendance Monitor

Dokumen ini bisa dipakai sebagai pegangan presentasi 15-20 menit untuk UAS Pemrograman Berbasis Mobile.

## Ringkasan Fitur untuk Deskripsi GitHub

Attendance Monitor adalah aplikasi Android Native Java dengan database SQLite lokal untuk monitoring kehadiran pegawai. Aplikasi mengikuti mockup Figma dengan screen Splash, Landing, Login, Sign Up, Dashboard Kehadiran, Lokasi Absen, Success Confirmation, Detail Riwayat, dan Logout. Halaman Lokasi Absen memakai OpenStreetMap/osmdroid, bukan Google Maps, sehingga tidak membutuhkan API key atau credit card.

## Naskah Presentasi 15-20 Menit

### 1. Pembukaan

Assalamualaikum warahmatullahi wabarakatuh. Kami akan mempresentasikan project UAS Pemrograman Berbasis Mobile berjudul Attendance Monitor. Aplikasi ini dibuat menggunakan Android Native dengan bahasa Java, XML layout, dan database lokal SQLite. Aplikasi ini berfungsi untuk monitoring kehadiran pegawai sesuai desain Figma yang diberikan.

### 2. Instalasi dan Konfigurasi Android Studio

Project dibuka melalui Android Studio dengan memilih menu Open lalu memilih folder project. Gradle menggunakan Android Gradle Plugin dan compile SDK 35. Setelah Gradle Sync selesai, aplikasi dapat dijalankan di emulator Android. Project juga menyediakan Gradle Wrapper sehingga build dapat diuji melalui command `./gradlew.bat clean assembleDebug`.

### 3. Emulator yang Digunakan

Untuk demo, gunakan emulator Android dengan API 35 atau API lain yang kompatibel dengan minimum SDK 23. Setelah emulator aktif, klik Run dari Android Studio. Aplikasi akan menampilkan Splash Screen, lalu masuk ke Landing jika belum ada session login.

### 4. Penjelasan Konsep Aplikasi

Attendance Monitor adalah aplikasi absensi pegawai. User dapat login, melihat dashboard kehadiran, melihat jam realtime, mengetahui status absensi hari ini, melakukan CHECK IN dan CHECK OUT berbasis lokasi, membuka riwayat, melihat detail record absensi, dan mendapatkan konfirmasi bahwa data tersimpan ke database lokal.

### 5. Penjelasan Fitur

Pertama, Splash Screen menampilkan branding Attendance Monitor. Kedua, Landing menyediakan tombol Login dan Sign Up. Ketiga, Login membaca akun dari SQLite. Keempat, Dashboard menampilkan sapaan pegawai, tanggal, jam realtime, status hari ini, jam masuk, jam pulang, tombol utama, profil singkat, dan riwayat kehadiran. Tombol utama berubah otomatis menjadi CHECK IN, CHECK OUT, atau ABSENSI SELESAI sesuai data hari ini. Kelima, halaman Lokasi Absen menampilkan peta OpenStreetMap asli, marker lokasi, alamat hasil Android Geocoder, koordinat, catatan opsional, dan tombol CONFIRM. Keenam, Success Screen menampilkan jenis absensi, tanggal, dan jam yang tersimpan. Ketujuh, Detail Riwayat menampilkan data lengkap satu record absensi. Terakhir, logout tersedia dari dashboard.

### 5A. Aturan CHECK IN dan CHECK OUT

Flow absensi dimulai dari Dashboard. Jika user belum absen, tombol menampilkan CHECK IN. Setelah CHECK IN berhasil, status berubah menjadi Sudah Check In dan tombol berubah menjadi CHECK OUT. Setelah CHECK OUT berhasil, tombol menjadi ABSENSI SELESAI dan disabled. CHECK IN sebelum atau tepat jam 08:00 berstatus TEPAT_WAKTU, CHECK IN setelah jam 08:00 berstatus TERLAMBAT, sedangkan CHECK OUT berstatus SELESAI. Aplikasi juga mencegah CHECK OUT sebelum CHECK IN dan mencegah duplikasi CHECK IN atau CHECK OUT pada hari yang sama.

### 6. Penjelasan Database

Database dikelola oleh `DatabaseHelper` yang extends `SQLiteOpenHelper`. Tabel utama adalah `users` dan `attendance`. Tabel `users` menyimpan akun pegawai, email, password, nomor pegawai, dan role. Tabel `attendance` menyimpan `user_id`, `attendance_date`, `attendance_time`, `attendance_type`, `latitude`, `longitude`, `address`, `note`, `status`, dan `created_at`. Struktur SQL juga tersedia di `database/community_app.sql`.

### 6A. Penjelasan OpenStreetMap

Aplikasi memakai library `osmdroid` untuk menampilkan tile OpenStreetMap. Alasan memakai OpenStreetMap adalah tidak membutuhkan Google Maps API key, tidak membutuhkan billing, dan tetap dapat menampilkan peta interaktif. Lokasi user diambil memakai `LocationManager` bawaan Android setelah permission lokasi disetujui. Setelah koordinat didapat, aplikasi menampilkan marker pada map dan memanggil Android `Geocoder` untuk mengubah latitude-longitude menjadi alamat. Jika Geocoder gagal, aplikasi menampilkan fallback berupa teks koordinat. User juga bisa tap map untuk memilih titik manual, lalu marker, alamat, dan koordinat diperbarui.

### 7. Penjelasan Struktur Kode

Package `activity` berisi halaman aplikasi seperti `SplashActivity`, `LandingActivity`, `LoginActivity`, `RegisterActivity`, `HomeActivity`, `AttendanceLocationActivity`, `AttendanceSuccessActivity`, dan `AttendanceDetailActivity`. Package `adapter` berisi `AttendanceAdapter` untuk menampilkan riwayat absensi ke RecyclerView dan membuka detail saat item diklik. Package `model` berisi `User` dan `AttendanceRecord`. Package `database` berisi `DatabaseHelper` dan `SessionManager`.

### 8. Demo Alur Absensi

Untuk demo, login menggunakan akun `bujang@attendance.id` dengan password `admin123`. Setelah masuk dashboard, tampil status Belum Absen dan tombol CHECK IN. Tekan CHECK IN untuk membuka halaman lokasi. Izinkan akses lokasi, lalu marker akan tampil pada OpenStreetMap. User juga dapat tap peta untuk memilih titik lain. Setelah alamat tampil, isi catatan opsional jika diperlukan, lalu tekan CONFIRM. Data `user_id`, tanggal, jam, `attendance_type`, latitude, longitude, address, note, status, dan created_at akan tersimpan ke SQLite. Aplikasi membuka halaman Success, lalu tekan Home untuk kembali ke dashboard. Status berubah menjadi Sudah Check In dan tombol berubah menjadi CHECK OUT. Ulangi proses untuk CHECK OUT. Setelah itu tombol menjadi ABSENSI SELESAI. Klik salah satu item riwayat untuk menampilkan Detail Riwayat.

### 9. Penutup

Kesimpulannya, aplikasi Attendance Monitor sudah mengikuti fitur utama dari Figma, menggunakan Android Native Java, XML layout, SQLite lokal, OpenStreetMap/osmdroid tanpa Google Maps API key, RecyclerView untuk riwayat, serta dokumentasi database dan feature map. Terima kasih.

## Pembagian Penjelasan Kode untuk 2 Anggota

### Anggota 1

- Menjelaskan analisis Figma di `docs/FEATURE_MAP.md`.
- Menjelaskan konfigurasi project: `settings.gradle`, `build.gradle`, `app/build.gradle`, dan `gradle.properties`.
- Menjelaskan `AndroidManifest.xml` dan alur Activity.
- Menjelaskan layout XML untuk Splash, Landing, Login, Register, Home, Success, dan Detail Riwayat.
- Menjelaskan session login/logout di `SessionManager`.

### Anggota 2

- Menjelaskan `DatabaseHelper`: pembuatan tabel, dummy data, login, register, aturan CHECK IN/CHECK OUT, dan penyimpanan absensi berbasis koordinat.
- Menjelaskan model `User` dan `AttendanceRecord`.
- Menjelaskan `AttendanceAdapter` sebagai penghubung data SQLite ke RecyclerView.
- Menjelaskan `AttendanceLocationActivity`, OpenStreetMap/osmdroid, Android Geocoder, `AttendanceSuccessActivity`, `AttendanceDetailActivity`, dan demo penyimpanan absensi ke SQLite.
