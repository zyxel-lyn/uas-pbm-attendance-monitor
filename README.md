# Attendance Monitor - UAS Pemrograman Berbasis Mobile

Attendance Monitor adalah aplikasi Android Native berbasis Java untuk monitoring kehadiran pegawai. Project ini mengikuti mockup Figma yang tersedia di `docs/figma`, dengan fitur utama login, dashboard status kehadiran, CHECK IN, CHECK OUT, riwayat dan detail absensi, konfirmasi lokasi memakai OpenStreetMap/osmdroid, dan penyimpanan data ke SQLite.

## Link Figma

[UTS Pemro Mobile - Attendance Monitor](https://www.figma.com/design/iBvoktk0aDBXz36s4lFrPg/UTS-Pemro-Mobile--Community-?node-id=0-1&t=f9RkeForlvEJ5146-1)

Analisis screen dan alur fitur tersedia di `docs/FEATURE_MAP.md`.

## Ringkasan Fitur untuk GitHub

Aplikasi Attendance Monitor menampilkan alur absensi pegawai sesuai Figma: Splash Screen, Landing, Login, Sign Up, Dashboard status kehadiran, CHECK IN, CHECK OUT, Lokasi Absen dengan OpenStreetMap, Success Confirmation, Detail Riwayat, dan Logout. Data user, tanggal, jam, jenis absensi, latitude, longitude, alamat, catatan, status, dan waktu pembuatan record disimpan secara lokal menggunakan SQLite.

## Fitur Aplikasi

- Splash Screen dengan branding Attendance Monitor.
- Landing page dengan tombol Login dan Sign Up.
- Login menggunakan email dan password.
- Register pendukung untuk tombol Sign Up.
- Dashboard kehadiran berisi sapaan pegawai, tanggal, jam realtime, status hari ini, jam masuk, jam pulang, tombol utama, profil singkat, dan riwayat kehadiran.
- Tombol utama otomatis berubah menjadi `CHECK IN`, `CHECK OUT`, atau `ABSENSI SELESAI`.
- Aturan absensi: CHECK IN sebelum atau tepat jam 08:00 berstatus `TEPAT_WAKTU`, CHECK IN setelah jam 08:00 berstatus `TERLAMBAT`, dan CHECK OUT berstatus `SELESAI`.
- User tidak bisa CHECK OUT sebelum CHECK IN, tidak bisa CHECK IN dua kali, dan tidak bisa CHECK OUT dua kali pada tanggal yang sama.
- Konfirmasi lokasi absen memakai peta OpenStreetMap interaktif.
- User dapat memakai lokasi perangkat atau tap peta untuk memilih titik lain.
- Reverse geocoding memakai Android Geocoder, bukan Google Geocoding API.
- Konfirmasi lokasi absen menyimpan jenis absensi, latitude, longitude, alamat, status, dan catatan opsional.
- Success screen menampilkan jenis absensi, tanggal, dan jam setelah data tersimpan.
- Detail Riwayat menampilkan tanggal, jam, jenis absensi, status, alamat lengkap, latitude, longitude, dan catatan.
- Logout dari dashboard.
- SQLite lokal untuk user dan attendance.

## Teknologi yang Digunakan

- Android Native
- Java
- XML Layout
- SQLite
- SQLiteOpenHelper
- RecyclerView
- Material Components
- OpenStreetMap / osmdroid
- Android LocationManager
- Android Geocoder
- Gradle Android Plugin

## Catatan Maps

Project ini memakai `org.osmdroid:osmdroid-android:6.1.20` dengan tile OpenStreetMap. Aplikasi tidak membutuhkan API key peta, billing layanan peta, atau credit card.

Permission lokasi yang digunakan:

```xml
android.permission.INTERNET
android.permission.ACCESS_FINE_LOCATION
android.permission.ACCESS_COARSE_LOCATION
```

## Struktur Folder

```text
app/src/main/java/com/community/uaspbm/activity
app/src/main/java/com/community/uaspbm/adapter
app/src/main/java/com/community/uaspbm/model
app/src/main/java/com/community/uaspbm/database
app/src/main/res/layout
app/src/main/res/drawable
app/src/main/res/values
database/community_app.sql
docs/FEATURE_MAP.md
docs/PRESENTASI.md
README.md
```

## Struktur Database

### Tabel `users`

```sql
id INTEGER PRIMARY KEY AUTOINCREMENT
name TEXT
email TEXT UNIQUE
password TEXT
employee_number TEXT
role TEXT
```

### Tabel `attendance`

```sql
id INTEGER PRIMARY KEY AUTOINCREMENT
user_id INTEGER
attendance_date TEXT
attendance_time TEXT
attendance_type TEXT
latitude REAL
longitude REAL
address TEXT
note TEXT
status TEXT
created_at TEXT
```

File SQL lengkap tersedia di `database/community_app.sql`.

## Akun Dummy

```text
Email    : bujang@attendance.id
Password : admin123
```

## Cara Instalasi dan Menjalankan Project

1. Buka Android Studio.
2. Pilih `Open`, lalu arahkan ke folder project ini.
3. Tunggu proses Gradle Sync selesai.
4. Jika diminta, install Android SDK sesuai `compileSdk 35`.
5. Jalankan emulator Android, misalnya Pixel API 35.
6. Klik tombol `Run`.

Build dari terminal Windows:

```bash
./gradlew.bat clean assembleDebug
./gradlew.bat lintDebug
```

## Cara Menggunakan Aplikasi

1. Jalankan aplikasi dan tunggu Splash Screen.
2. Pada Landing, pilih Login.
3. Masuk memakai akun dummy atau daftar melalui Sign Up.
4. Di Dashboard, lihat status hari ini, jam masuk, jam pulang, profil pegawai, dan riwayat kehadiran.
5. Tekan tombol `CHECK IN` jika belum absen.
6. Pada halaman Lokasi Absen, izinkan akses lokasi jika diminta.
7. Tunggu marker muncul atau tap titik lain di peta OpenStreetMap.
8. Isi catatan opsional jika diperlukan.
9. Tekan `CONFIRM` untuk menyimpan CHECK IN ke SQLite.
10. Halaman Success akan menampilkan pesan bahwa data tersimpan.
11. Tekan `Home` untuk kembali ke Dashboard, lalu tombol berubah menjadi `CHECK OUT`.
12. Ulangi alur lokasi untuk CHECK OUT.
13. Klik item riwayat untuk membuka Detail Riwayat.
14. Gunakan ikon logout di Dashboard untuk keluar.

## Anggota Kelompok

1. Wildanun Mukhallid
2. Anggota 2

Silakan sesuaikan nama anggota sebelum upload ke GitHub.

## Screenshot Aplikasi

Gunakan placeholder berikut sampai screenshot asli dari emulator ditambahkan:

```text
screenshots/splash.png
screenshots/landing.png
screenshots/login.png
screenshots/register.png
screenshots/home-attendance.png
screenshots/location-attendance.png
screenshots/success-attendance.png
screenshots/detail-attendance.png
```

## Dokumen Pendukung

- `docs/FEATURE_MAP.md`: pemetaan fitur berdasarkan frame Figma.
- `docs/PRESENTASI.md`: naskah presentasi 15-20 menit dan pembagian penjelasan kode.
