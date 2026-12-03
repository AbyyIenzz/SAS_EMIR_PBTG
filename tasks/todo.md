# Rencana Implementasi Aplikasi POS Toko Sinar Mart

## Keputusan Arsitektur (perlu konfirmasi)
- **Penyimpanan:** JSON lokal (zero-dependency) via `JsonStore` + `JsonUtil` buatan sendiri, bukan SQLite (tidak ada driver JDBC di classpath). File: `data/barang.json`, `data/transaksi.json`, `data/antrean.json`.
- **Build:** tetap proyek Ant NetBeans yang sudah ada (tidak dikonversi ke Maven). Java 23.
- **JUnit:** JUnit 4.13.2 + Hamcrest yang sudah tersedia di instalasi NetBeans, disalin ke `lib/` dan didaftarkan di `nbproject/project.properties`.
- **GUI:** Swing murni, `CardLayout` pada `MainFrame`, GUI hanya memanggil service; seluruh perhitungan/validasi ada di `model`/`service`.

## Struktur Paket
```
sas_emir_pbtg
├── app/Main.java                      (entry point)
├── model
│   ├── Barang.java
│   ├── Pengguna.java + enum Peran.java (KASIR, ADMIN_GUDANG, PEMILIK)
│   ├── DetailTransaksi.java
│   ├── Transaksi.java
│   ├── Pembayaran.java (abstract) -> PembayaranTunai, PembayaranNonTunai (enum MetodePembayaran)
│   ├── Shift.java
│   ├── Retur.java
│   ├── Struk.java
│   ├── AntreanKirim.java
│   └── LayananServer.java
├── service
│   ├── LayananBarang.java
│   ├── LayananTransaksi.java
│   ├── LayananShift.java
│   ├── LayananRetur.java
│   ├── LayananStruk.java
│   ├── LayananSinkronisasi.java
│   ├── GeneratorNomorTransaksi.java
│   └── SesiAplikasi.java (state sesi, bukan variabel global)
├── storage
│   ├── JsonUtil.java (parser/penulis JSON minimal)
│   └── JsonStore.java (CRUD + atomic write)
└── ui
    ├── MainFrame.java
    ├── LoginPanel.java
    ├── ShiftPanel.java
    ├── TransaksiPanel.java
    ├── RiwayatPanel.java
    ├── TutupShiftPanel.java
    ├── BarangPanel.java (admin gudang)
    ├── LaporanPanel.java (pemilik)
    └── StrukDialog.java (pratinjau + simpan .txt)
test/sas_emir_pbtg/
    └── PosServiceTest.java (minimal 8 test JUnit 4)
```

## Langkah Kerja
1. [ ] Buat model domain + enum + exception (`ValidasiException`) dengan enkapsulasi, pewarisan (`Pembayaran`), polimorfisme (`hitungKembalian`, `formatStruk`).
2. [ ] Buat `JsonUtil`/`JsonStore` untuk persistensi lokal.
3. [ ] Buat layer service: diskon batas >100.000, cek stok, validasi tunai, nomor TRX urut, shift ganda, transaksi lunas terkunci, retur <=2 hari, antrean idempoten dengan UUID + `LayananServer`.
4. [ ] Buat GUI Swing (buka/tutup shift, keranjang, pembayaran, struk, riwayat + status kirim, online/offline, manajemen barang, laporan, kontrol akses per peran).
5. [ ] Konfigurasi JUnit 4 di `project.properties` dan tulis minimal 8 unit test.
6. [ ] Kompilasi + jalankan seluruh test; perbaiki hingga hijau; verifikasi format struk persis contoh.

## Verifikasi
- `javac` seluruh sumber di `src/` dan `test/` (via Ant NetBeans atau manual dengan classpath JUnit).
- Jalankan JUnit: 8 test lulus.
- Bandingkan output `Struk.keTeks()` dengan format pada soal (baris per baris).

## Catatan
- Retur (Tugas 6/aturan 7) disertakan meski tidak ada di daftar Tugas 1–4.
- Tugas 5 tidak ada di soal → tidak dibuat.
- GUI direvisi menjadi satu JFrame per layar sesuai masukan user; JPanel hanya sebagai kontainer internal.

## Review Hasil
- Selesai: model + service + penyimpanan JSON + 7 layar JFrame + struk .txt + 10 unit test JUnit 4.
- Verifikasi: `ant test jar` → BUILD SUCCESSFUL, 10 test lulus, format struk persis contoh soal.
- Output: `dist/SAS_EMIR_PBTG.jar`.
- Masih terbuka dari soal lengkap: P2 pengadaan/barang masuk, persetujuan pemilik pada retur, pencatatan pengeluaran kas tak sah, laporan harian/mingguan/bulanan, README + tabel bukti uji.

## Review Hasil Tahap 2
- P2 pengadaan: `BarangMasuk` + `DetailBarangMasuk` + `LayananPengadaan`; stok hanya bertambah setelah pemilik menyetujui; pembayaran tunai/utang + jatuh tempo.
- P5 retur: baris barang, kondisi layak jual/rusak, status persetujuan pemilik, kerugian barang rusak.
- P6: kas keluar laci wajib persetujuan pemilik; laporan harian/mingguan/bulanan di `LayananTransaksi`.
- UI baru: `PengadaanFrame`, `ReturFrame`; menu, laporan, dan tutup shift diperbarui.
- Dokumentasi: `README.md` berisi cara jalan, akun, aturan, 15 tabel uji, dan daftar screenshot.
- Verifikasi akhir: `ant clean jar test` → BUILD SUCCESSFUL, 15 test lulus, jar `dist/SAS_EMIR_PBTG.jar`.
- Sisa: pengambilan bukti screenshot + rekaman, ZIP sesuai format nama, unggah LMS, inisialisasi Git (perlu izin user).
