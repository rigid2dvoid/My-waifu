# mywaifu 👑✨

Aplikasi Android modern & minimalis yang dibangun menggunakan **Kotlin Jetpack Compose** untuk mengelola koleksi waifu, mengukur level kekarbitan/kehaluan, serta mengadu statistik kekarbitan antar pemain.

---

## 🎨 App Icon Design

Aplikasi ini dilengkapi dengan ikon kustom bertema waifu (mahkota emas, lencana hati, dan kilauan emas) yang elegan:

| App Icon Vector | Primary Colors | Theme |
| :---: | :---: | :---: |
| 👑💖✨ | `#FF80AB`, `#FFB300`, `#211A1E` | Soft Dark & Golden Pink |

---

## 🌟 Fitur Utama

### 1. Waifu Collection & Level Badge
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

### 2. Adu Kekarbitan & Ekspor JSON
- **Ekspor Data JSON**: Mengunduh data statistik diri sendiri ke dalam format file `<namaplayer>.json`.
- **Impor & Battle Mode**: Mengunggah file JSON milik pemain lain untuk membandingkan statistik jumlah waifu, tier, dan skor kehaluan beserta indikator hasil pertandingan (*Menang*, *Seri*, atau *Kalah*).
- **Penilaian Kata Unik**: Skor kehaluan dihitung secara otomatis dari deskripsi alasan waifu. Kata terduplikasi atau berulang pada waifu yang sama serta tanda baca berulang difilter dan tidak dihitung ulang.

---

## 📱 Tangkapan Layar Aplikasi (Screenshots)

| Tampilan Utama (Waifu List & Level Badge) | Tampilan Adu Kekarbitan (Battle & Export JSON) |
| :---: | :---: |
| ![Main Screen](docs/screenshots/main_screen.png) | ![Battle Screen](docs/screenshots/battle_screen.png) |

---

## 🛠️ Spesifikasi Teknologi

- **Frontend**: Kotlin, Jetpack Compose, Material 3, Coil (Image Loading), Kotlinx Serialization.
- **Backend (Go)**: Golang 1.22 RESTful API, Multipart Image Handler (Max 1MB), Pure JSON Serializer.
- **Database & Storage**: Supabase Database (PostgreSQL) & Supabase Storage Bucket.
