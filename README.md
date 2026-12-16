# LaundryKu: Sistem Manajemen Laundry

Project UAS Praktikum Pemrograman Berorientasi Objek. Aplikasi console Java tanpa library eksternal, terdiri dari 15 file sumber (12 class dan 3 interface), sekitar 800 baris kode.

## Fitur

- Katalog layanan kiloan dan satuan.
- Pencatatan order dengan banyak item per nota.
- Diskon otomatis 10% untuk pelanggan member.
- Status cucian berurutan: Diterima, Sedang Dicuci, Siap Diambil, Selesai.
- Pembayaran tunai (dengan kembalian) atau QRIS.
- Laporan pendapatan, omzet per layanan, dan rekap metode pembayaran.
- Menu khusus untuk menunjukkan polymorphism.

## Alur bisnis

1. Terima cucian: pilih pelanggan, pilih layanan, isi berat atau jumlah, lalu subtotal dihitung otomatis.
2. Proses status: Diterima, Sedang Dicuci, Siap Diambil, Selesai. Status tidak bisa melompat atau mundur.
3. Pembayaran: hanya saat Siap Diambil, bisa tunai atau QRIS. Member mendapat diskon 10%, pelanggan reguler tidak.

## Struktur

```
.
├── laundry/                  15 file sumber Java
├── docs/
│   ├── LaundryKu-UML.drawio  diagram UML yang bisa diedit
│   └── LaundryKu-UML.png     gambar diagram UML
├── Output-Program.txt        contoh transkrip satu sesi program
├── README.md
└── .gitignore
```

## Menjalankan

Butuh JDK 8 atau lebih baru, dan `javac` sudah ada di PATH. Jalankan dari folder utama project lewat Command Prompt:

```bat
javac -encoding UTF-8 -d bin laundry\*.java
java -cp bin Main
```

Folder `bin` dibuat otomatis oleh `javac`. Untuk menjalankan ulang tanpa compile ulang, cukup perintah `java -cp bin Main`.

## Menu

| Menu | Fungsi |
|---|---|
| 1 | Katalog layanan dan pelanggan |
| 2 | Buat order (alur terima cucian) |
| 3 | Proses status cucian |
| 4 | Pembayaran dan struk |
| 5 | Laporan |
| 6 | Bukti polymorphism |
| 0 | Keluar |

## Konsep OOP yang dipakai

| Konsep | Penerapan |
|---|---|
| Inheritance | `LaundryKiloan` dan `LaundrySatuan` turunan `Layanan` |
| Abstract class | `Layanan`, dengan method abstrak `getSatuan()` dan `hitungBiaya()` |
| Interface | `Printable`, `Diskon`, `MetodePembayaran` |
| Polymorphism | `hitungBiaya()`, `cetakInfo()`, dan `bayar()` dipanggil lewat tipe induk atau interface |
| Composition | `OrderLaundry` memiliki dan membuat `ItemOrder` |
| Aggregation | `Main` menampung katalog layanan, pelanggan, dan order |
| Association | `OrderLaundry` menyimpan `Pelanggan` dan `Status` |
| Dependency | `OrderLaundry` hanya bergantung pada interface `Diskon` dan `MetodePembayaran` |
| Enum | `Status` menjaga urutan perpindahan status |
| Collection | `List` untuk data utama, `Map` untuk laporan |
| Design pattern | Strategy pada diskon dan metode pembayaran |

## Data contoh

Saat program mulai, tersedia 4 layanan, 2 pelanggan, dan 1 order contoh:

- Budi Santoso (member): 3,5 kg Cuci Setrika, subtotal Rp35.000, diskon Rp3.500, total Rp31.500.
- Siti Aminah (reguler): 3,2 kg Cuci Kering dan 1,2 pcs Bed Cover, total Rp74.500.

Laporan pada contoh transkrip menunjukkan 2 order lunas dengan pendapatan Rp106.000. Data hanya disimpan di memori, jadi kembali ke contoh awal setiap program dijalankan ulang.

## Output

`Output-Program.txt` berisi transkrip satu sesi lengkap, termasuk baris input yang diketik pengguna. Nomor referensi QRIS memakai timestamp sehingga berubah pada setiap sesi baru.
