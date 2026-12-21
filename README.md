# mywaifu 👑✨ (v1.0.0 Initial Release)

Aplikasi Android modern & minimalis yang dibangun menggunakan **Kotlin Jetpack Compose** dan terhubung ke **Supabase Cloud Service** serta **Go RESTful API** untuk mengelola koleksi waifu, mengukur level kekarbitan/kehaluan, serta mengadu statistik kekarbitan antar pemain.

---

## 🎨 App Icon & Theme Design

Aplikasi ini dilengkapi dengan ikon vektor kustom bertema waifu (mahkota emas, lencana hati, dan kilauan emas) yang elegan:

| App Icon Vector | Primary Colors | Theme |
| :---: | :---: | :---: |
| 👑💖✨ | `#FF80AB`, `#FFB300`, `#211A1E` | Soft Dark & Golden Pink |

---

## 🌟 Fitur Utama Aplikasi (Frontend & Client)

### 1. Supabase Authentication & Otorisasi
- **Login & Register Email**: Pengguna dapat mendaftar dan masuk secara aman.
- **Sesi Token Terenkripsi**: Menyimpan `access_token` JWT secara aman di perangkat lokal.
- **Pengiriman Bearer Token**: Setiap request HTTP ke endpoint Supabase otomatis menyertakan header `Authorization: Bearer <token>`.

### 2. Waifu Collection & Level Badge
- **Galeri Kartu Minimalis**: Menampilkan gambar waifu, nama waifu, dan alasan memilih waifu dalam format grid 2 kolom.
- **Top Badge Tier**: Menampilkan level kekarbitan di pojok kanan atas secara dinamis berdasarkan jumlah waifu tanpa indikator rasio angka (*clean UI*):
  - `0 waifu` = **bebas halu**
  - `1 waifu` = **setia**
  - `2 waifu` = **wibu**
  - `3-5 waifu` = **raja harem**
  - `6-10 waifu` = **karbit pemula**
  - `11-15 waifu` = **karbit asli**
  - `16-20 waifu` = **sesepuh karbit**
  - `>21 waifu` = **dewa anime**
- **Batas Maksimal 30 Waifu**: Tombol penambahan waifu akan otomatis nonaktif ketika batas 30 waifu tercapai.
- **Kompresi Gambar Otomatis**: Setiap foto yang diunggah dikompresi agar berukuran maksimal **1 MB**.

### 3. Adu Kekarbitan & Ekspor JSON
- **Ekspor Data JSON**: Mengunduh data statistik diri sendiri ke dalam format file `<namaplayer>.json`.
- **Impor & Battle Mode**: Mengunggah file JSON milik pemain lain untuk membandingkan statistik jumlah waifu, tier, dan skor kehaluan beserta indikator hasil pertandingan (*Menang*, *Seri*, atau *Kalah*).
- **Penilaian Kata Unik**: Skor kehaluan dihitung secara otomatis dari deskripsi alasan waifu. Kata terduplikasi atau berulang pada waifu yang sama serta tanda baca berulang difilter dan tidak dihitung ulang.

---

## ⚡ Fitur & Arsitektur Backend

Aplikasi ini didukung oleh dua arsitektur backend yang lengkap:

### A. Supabase Cloud Service (Database, Auth, & Storage)
1. **Supabase Auth (`/auth/v1/`)**: Menangani registrasi dan autentikasi pengguna dengan enkripsi password standar industri.
2. **PostgreSQL Database (`public.waifus`)**:
   - Dilengkapi **Row Level Security (RLS)** dengan klausa `auth.uid() = user_id`.
   - Isolasi data penuh: Setiap user hanya dapat mengakses dan mengelola waifu milik mereka sendiri.
3. **Supabase Storage Bucket (`waifu-images`)**:
   - Pengunggahan gambar hemat kuota (maksimal 1 MB per gambar).
   - Penggunaan header `x-upsert: true` untuk mencegah duplikasi file foto.
   - **Auto-Delete Storage**: Saat waifu dihapus dari aplikasi, foto fisik di Supabase Storage otomatis dihapus untuk menghemat ruang penyimpanan.
   - **Auto-Sync Background**: Mengunggah foto/data lokal secara otomatis ke Supabase saat aplikasi dibuka.

### B. Golang RESTful API Microservice (`backend/`)
1. **Golang 1.22 Server**: Server REST API mandiri yang berada di direktori `/backend`.
2. **REST Endpoints**:
   - `GET /api/waifus`: Mengambil daftar waifu.
   - `POST /api/waifus`: Menambah waifu baru dengan validasi file upload multipart maksimal 1 MB.
   - `DELETE /api/waifus`: Menghapus waifu dari database.
   - `GET /api/player/json`: Meng-generate ekspor JSON statistik pemain.
   - `POST /api/battle`: Memproses perbandingan statistik battle antar 2 pemain.
3. **Monorepo Cloud Ready**: Mendukung pembacaan port dinamis `os.Getenv("PORT")` yang siap di-deploy ke Railway, Render, atau Fly.io.

---

## 📱 Tangkapan Layar Aplikasi (Screenshots)

| Tampilan Utama (Waifu List & Level Badge) | Tampilan Adu Kekarbitan (Battle & Export JSON) |
| :---: | :---: |
| ![Main Screen](docs/screenshots/main_screen.png) | ![Battle Screen](docs/screenshots/battle_screen.png) |

---

## 📦 Rilis Aplikasi (APK v1)

File APK siap pakai tanpa Android Studio tersedia untuk rilis v1:
- **Lokasi File APK**: `app/build/outputs/apk/debug/app-debug.apk` (Ukuran ~20 MB)
- **Instalasi**: Langsung diunduh dan diinstal pada perangkat Android versi 7.0 (API 24) ke atas.

---

## 🛠️ Spesifikasi Teknologi

- **Frontend**: Kotlin, Jetpack Compose, Material 3, Coil (Image Loading), Kotlinx Serialization.
- **Backend Service**: Supabase Cloud (PostgreSQL, Auth JWT, Object Storage) & Golang 1.22 RESTful API.
- **Keamanan**: JWT Bearer Token, PostgreSQL Row Level Security (RLS), Auto-Compression <= 1MB.
