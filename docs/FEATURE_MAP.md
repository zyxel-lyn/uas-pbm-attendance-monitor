# Feature Map UAS PBM Community App

## 1. Daftar Screen dari Figma

- Screen 1:
  - Nama: Splash Screen / Logo Attendance Monitor
  - Fungsi: Menampilkan identitas aplikasi saat pertama dibuka sebelum user masuk ke halaman awal.
  - Tombol/Menu: Tidak ada tombol.
  - Data yang ditampilkan: Logo Attendance Monitor, teks "Attendance Monitor", teks "Powered by Power F".

- Screen 2:
  - Nama: Landing / Welcome
  - Fungsi: Halaman pilihan awal untuk masuk atau membuat akun.
  - Tombol/Menu: Tombol `Login`, tombol `Sign Up`.
  - Data yang ditampilkan: Logo Attendance Monitor, teks "Sistem Monitoring Kehadiran", teks "Powered by Power F".

- Screen 3:
  - Nama: Login
  - Fungsi: Form masuk agar user dapat membuka halaman absensi.
  - Tombol/Menu: `Back`, field `Email`, field `Password`, ikon tampil/sembunyikan password, link `Lupa Password`, tombol `Login`, link `Sign Up`.
  - Data yang ditampilkan: Foto header meeting, logo Attendance Monitor, judul "SELAMAT DATANG", subtitle "Masuk Untuk Melanjutkan".

- Screen 4:
  - Nama: Home / Dashboard Kehadiran
  - Fungsi: Menampilkan profil user, jam saat ini, jadwal kerja, tombol absensi, dan riwayat kehadiran.
  - Tombol/Menu: Ikon logout, tombol `ABSENSI`.
  - Data yang ditampilkan: Foto/avatar user, nama user, ID dan jabatan, status "kehadiran", jam saat ini, tanggal hari ini, jam kerja, daftar riwayat kehadiran.

- Screen 5:
  - Nama: Lokasi Absen / Konfirmasi Lokasi
  - Fungsi: Menampilkan lokasi absen dan catatan opsional sebelum menyimpan absensi.
  - Tombol/Menu: `Back`, field/area `Catatan (Optional)`, tombol `CONFIRM`.
  - Data yang ditampilkan: Peta OpenStreetMap interaktif, marker lokasi, judul "Lokasi Absen", alamat hasil Android Geocoder, koordinat internal, catatan opsional.

- Screen 6:
  - Nama: Success / Keterangan Absensi
  - Fungsi: Memberi konfirmasi bahwa absensi berhasil disimpan.
  - Tombol/Menu: `Back`, tombol `Home`.
  - Data yang ditampilkan: Tampilan peta, ikon centang, judul "Keterangan", teks "Absensi telah tersimpan di Database".

## 2. Alur Navigasi

Splash Screen -> Landing / Welcome

Landing / Welcome -> Login

Landing / Welcome -> Sign Up pendukung akun

Login -> Home / Dashboard Kehadiran

Login -> Landing / Welcome melalui tombol Back

Login -> Sign Up pendukung akun melalui link Sign Up

Home / Dashboard Kehadiran -> Lokasi Absen melalui tombol ABSENSI

Home / Dashboard Kehadiran -> Landing / Welcome melalui ikon logout

Lokasi Absen -> Home / Dashboard Kehadiran melalui tombol Back

Lokasi Absen -> Success / Keterangan Absensi melalui tombol CONFIRM

Success / Keterangan Absensi -> Home / Dashboard Kehadiran melalui tombol Home

Success / Keterangan Absensi -> Lokasi Absen atau Home melalui tombol Back, tergantung stack Activity.

## 3. Fitur Asli dari Figma

- Splash screen dengan branding Attendance Monitor.
- Halaman awal dengan pilihan Login dan Sign Up.
- Login memakai email dan password.
- Tombol/tautan lupa password.
- Dashboard monitoring kehadiran.
- Informasi profil user: avatar, nama, nomor/ID, dan jabatan.
- Informasi jam saat ini dan tanggal.
- Informasi jam kerja.
- Tombol absensi.
- Riwayat kehadiran.
- Halaman lokasi absen dengan peta, alamat, catatan opsional, dan tombol confirm.
- Peta lokasi memakai OpenStreetMap/osmdroid, bukan Google Maps.
- Halaman sukses/keterangan bahwa absensi tersimpan di database.
- Logout dari dashboard.

## 4. Fitur Project Lama yang Tidak Sesuai

- Tema "Community Hub" tidak sesuai dengan Figma Attendance Monitor.
- Daftar postingan komunitas tidak terlihat di Figma.
- Detail postingan tidak terlihat di Figma.
- Tambah postingan, edit postingan, dan hapus postingan bukan fitur utama Figma.
- Daftar event/kegiatan komunitas tidak terlihat di Figma.
- Detail event/kegiatan tidak terlihat di Figma.
- Profil pengguna terpisah tidak terlihat di Figma; informasi profil harus berada di dashboard kehadiran.
- Database lama `posts` dan `events` tidak sesuai kebutuhan utama Figma.
- README dan naskah presentasi lama masih menjelaskan aplikasi komunitas, sehingga harus diganti menjadi Attendance Monitor.

## 5. Perubahan yang Harus Dilakukan

- Ubah identitas aplikasi dari Community Hub menjadi Attendance Monitor.
- Sesuaikan `AndroidManifest.xml` agar Activity utama mengikuti alur Figma: Splash, Landing, Login, Sign Up pendukung, Home, Lokasi Absen, Success.
- Hapus atau sembunyikan Activity lama yang tidak sesuai: postingan, event, profil komunitas.
- Ubah `DatabaseHelper` agar tabel utama mengikuti fitur Figma:
  - `users` untuk akun dan profil pegawai.
  - `attendance` untuk absensi dan riwayat kehadiran.
- Ubah file SQL `database/community_app.sql` agar tidak lagi memakai `posts` dan `events`, tetapi memakai `users` dan `attendance`.
- Buat/ubah layout XML:
  - `activity_splash.xml` sesuai splash logo Attendance Monitor.
  - `activity_landing.xml` sesuai halaman pilihan Login/Sign Up.
  - `activity_login.xml` sesuai login Figma.
  - `activity_register.xml` sebagai screen pendukung tombol Sign Up.
  - `activity_home.xml` menjadi dashboard kehadiran.
  - `activity_attendance_location.xml` untuk konfirmasi lokasi absen.
  - `activity_attendance_success.xml` untuk sukses absensi.
  - `item_attendance.xml` untuk riwayat kehadiran.
- Buat adapter/model baru untuk riwayat kehadiran jika diperlukan.
- Sesuaikan warna utama menjadi cyan dan lime seperti Figma.
- Gunakan gambar/drawable placeholder lokal untuk logo, avatar, meeting header, dan peta jika asset Figma tidak tersedia.
- Sesuaikan README.md agar menjelaskan Attendance Monitor.
- Sesuaikan docs/PRESENTASI.md agar alur presentasi menjelaskan absensi, lokasi, dan riwayat kehadiran.
- Jalankan `.\gradlew.bat clean assembleDebug` dan `.\gradlew.bat lintDebug`.
