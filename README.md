# Duitify

**Take Control of Your Money.**

Duitify adalah aplikasi pencatat keuangan pribadi berbasis Android yang membantu pengguna mengelola pemasukan dan pengeluaran, memantau kondisi keuangan, serta memahami kebiasaan transaksi melalui ringkasan dan statistik keuangan.

## Fitur Utama

- **Dashboard** — Ringkasan saldo, pemasukan, pengeluaran, dan kondisi keuangan.
- **Manajemen Transaksi** — Tambah, lihat, ubah, dan hapus transaksi pemasukan maupun pengeluaran.
- **Riwayat Transaksi** — Telusuri transaksi dengan pencarian dan penyaringan.
- **Kategori** — Kelola dan lihat kategori transaksi.
- **Statistik Keuangan** — Pantau pola pemasukan dan pengeluaran melalui visualisasi data.
- **Laporan Bulanan** — Lihat rangkuman aktivitas keuangan berdasarkan bulan.
- **Manajemen Akun** — Registrasi, login, dan pengelolaan informasi profil.
- **Pengaturan Aplikasi** — Pilihan tema terang, gelap, atau mengikuti sistem.
- **Dukungan Multi-Mata Uang** — IDR, USD, SGD, dan MYR.

## Teknologi

Duitify dikembangkan menggunakan:

- **Kotlin** — Bahasa pemrograman utama.
- **Jetpack Compose** — Pembuatan antarmuka pengguna.
- **Material 3** — Komponen dan sistem desain antarmuka.
- **Room** — Penyimpanan data lokal.
- **DataStore** — Penyimpanan preferensi aplikasi.
- **ViewModel** — Pengelolaan state dan logika antarmuka.
- **Kotlin Coroutines & Flow** — Pengelolaan operasi asinkron dan aliran data.
- **Gradle** — Sistem build aplikasi.

## Arsitektur

Duitify menggunakan pemisahan tanggung jawab dengan pendekatan:

```text
UI (Jetpack Compose)
        |
        v
    ViewModel
        |
        v
   Repository
        |
        v
   Room Database
```

Pendekatan ini membantu memisahkan tampilan, pengelolaan state, akses data, dan penyimpanan lokal.

## Persyaratan Pengembangan

Untuk menjalankan project ini, siapkan:

- JDK 21
- Android SDK
- Android SDK Platform 37
- Gradle Wrapper yang tersedia di repository

## Menjalankan Project

1. Clone repository:

   ```bash
   git clone https://github.com/ZaydanPratama/Duitify.git
   ```

2. Masuk ke direktori project:

   ```bash
   cd Duitify
   ```

3. Bangun aplikasi menggunakan Gradle Wrapper:

   **Windows (PowerShell):**

   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```

   **macOS / Linux:**

   ```bash
   ./gradlew :app:assembleDebug
   ```

4. Untuk memasang aplikasi pada perangkat atau emulator Android yang terhubung:

   **Windows:**

   ```powershell
   .\gradlew.bat :app:installDebug
   ```

## Mata Uang yang Didukung

Duitify mendukung empat pilihan mata uang:

| Kode | Mata Uang |
|---|---|
| IDR | Indonesian Rupiah |
| USD | US Dollar |
| SGD | Singapore Dollar |
| MYR | Malaysian Ringgit |

Mata uang dipilih ketika pengguna membuat akun dan digunakan sebagai acuan tampilan nominal transaksi.

## Pengembang

Dikembangkan oleh:

- **Muhammad Zaydan Anugrah Pratama**
- **Reza**

## Status Project

Duitify dikembangkan sebagai proyek akademik untuk pengembangan aplikasi perangkat bergerak Android.

---

**Duitify — Take Control of Your Money.**