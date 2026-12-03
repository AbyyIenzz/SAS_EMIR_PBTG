# POS Toko Sinar Mart

Aplikasi kasir desktop berbasis Java Swing untuk memenuhi SAS Pemrograman Berbasis Teks dan Grafis (XI RPL).
Aplikasi memisahkan antarmuka (GUI) dari logika bisnis, menyimpan data secara lokal dalam JSON, serta
mendukung transaksi saat jaringan terputus dengan pengiriman ulang yang aman (idempoten).

## Cara Menjalankan

1. Buka proyek di NetBeans (Ant), lalu **Run Project**, atau
2. Lewat terminal:
   ```
   ant clean jar
   java -jar dist/SAS_EMIR_PBTG.jar
   ```
3. Data disimpan otomatis pada folder `data/` di direktori kerja (`pengguna.json`, `barang.json`,
   `transaksi.json`, `antrean.json`, `shift.json`, `barangMasuk.json`, `retur.json`, `kasKeluar.json`).
   Hapus folder `data/` bila ingin memulai dari data contoh.

## Akun Demo

| Peran | Nama | ID | Kata sandi |
|-------|------|----|------------|
| Kasir | Rina | KSR-01 | 12345 |
| Admin Gudang | Admin Gudang | ADM-01 | 12345 |
| Pemilik | Pak Budi | PML-01 | 12345 |

## Fitur per Proses Bisnis

- **P1 Data barang dan harga** – admin gudang menambah/mengubah barang, pemilik menetapkan harga jual dan stok
  minimum; barang tidak dijual lagi dinonaktifkan (bukan dihapus); harga lama tersimpan pada detail transaksi.
- **P2 Pengadaan barang masuk** – daftar stok di bawah minimum, pencatatan faktur (jumlah faktur, baik, rusak),
  stok **hanya bertambah setelah pemilik menyetujui**, pembayaran pemasok tunai/utang dengan jatuh tempo.
- **P3 Penjualan kasir** – buka shift dengan modal awal, cari/pilih barang, ubah jumlah, batalkan item,
  subtotal–diskon–total otomatis, transaksi lunas mengurangi stok dan mencetak struk satu kali.
- **P4 Pembayaran** – tunai (kurang ditolak, kelebihan jadi kembalian), QRIS, dan transfer.
- **P5 Retur** – maksimal 2 hari, menyertakan nomor transaksi, diajukan kasir dan **disetujui pemilik**;
  barang layak jual kembali ke stok, barang rusak dicatat sebagai kerugian.
- **P6 Tutup kasir dan pelaporan** – rekap tunai/QRIS/transfer, selisih uang fisik, kas keluar laci
  (pengambilan uang) wajib persetujuan pemilik, laporan harian/mingguan/bulanan (penjualan, laba kotor,
  barang terlaris, stok menipis).

## Aturan Bisnis yang Diuji

1. Harga jual tidak boleh di bawah harga beli tanpa persetujuan pemilik.
2. Transaksi ditolak bila stok tidak cukup.
3. Diskon 5% hanya bila total **di atas** Rp100.000 (tepat Rp100.000 tidak diskon).
4. Tunai kurang dari total ditolak; kelebihan menjadi kembalian.
5. Nomor transaksi otomatis `TRX-yyyymmdd-nnnn`.
6. Transaksi lunas tidak dapat diubah/dihapus; koreksi melalui retur.
7. Retur maksimal 2 hari dan wajib menyertakan nomor transaksi.
8. Barang di bawah stok minimum muncul sebagai peringatan/perlu dipesan.
9. Satu kasir hanya boleh memiliki satu shift terbuka.
10. Hak akses: kasir (transaksi, retur, tutup kasir), admin gudang (barang, pengadaan), pemilik (semua + laporan).

## Struktur Paket

```
sas_emir_pbtg
├── model      : Barang, DetailTransaksi, Transaksi, Pembayaran (Tunai/NonTunai), Shift, Struk,
│                AntreanKirim, LayananServer, Retur, BarangMasuk, KasKeluar
├── service    : LayananAkses, LayananBarang, LayananTransaksi, LayananShift, LayananStruk,
│                LayananSinkronisasi, LayananRetur, LayananPengadaan, LayananKas, KonteksAplikasi
├── storage    : JsonUtil, JsonStore
├── ui         : satu JFrame per layar + panel sebagai kontainer
└── SAS_EMIR_PBTG (entry point)
```

## Pengujian Otomatis

Jalankan:

```
ant test
```

15 unit test (JUnit 4) – semuanya lulus:

| No | Nama uji | Yang dibuktikan |
|----|----------|-----------------|
| 1 | diskonTidakDiberikanPadaTepatSeratusRibu | Batas diskon tepat Rp100.000 |
| 2 | diskonLimaPersenDiberikanDiAtasSeratusRibu | Subtotal 119.000 → diskon 5.950 → total 113.050 |
| 3 | transaksiDitolakJikaStokTidakCukup | Aturan 2 |
| 4 | pembayaranTunaiKurangDitolakDanKelebihanJadiKembalian | Aturan 4 dan kembalian 52.000 |
| 5 | shiftKeduaOlehKasirSamaDitolak | Aturan 9 |
| 6 | formatStrukSesuaiContohSoal | Struk identik contoh + nomor TRX-20261205-0007 |
| 7 | sinkronisasiUlangTidakMenciptakanTransaksiGanda | Offline → antre → online, kirim ulang tetap 1 |
| 8 | nomorTransaksiOtomatisBerurutan | TRX…-0001/0002/0003 |
| 9 | transaksiLunasTidakBisaDiubahAtauDihapus | Aturan 6 |
| 10 | returDitolakLebihDariDuaHari | Aturan 7 |
| 11 | barangMasukTidakMenambahStokSebelumDisetujuiPemilik | Bukti 3 (24 faktur, 22 baik, 2 rusak) |
| 12 | returBarangLayakJualMenambahStokSetelahDisetujui | Retur layak jual |
| 13 | returBarangRusakDicatatSebagaiKerugian | Retur rusak → kerugian |
| 14 | kasKeluarHanyaMengurangiUangDiharapkanSetelahDisetujui | Bukti 5 (ambil Rp5.000) |
| 15 | laporanPeriodeMenghitungPenjualanHariIni | Laporan harian |

## Daftar Screenshot Bukti Uji

Simpan dengan nama berurutan, mis. `bukti-01-login-kasir.png`:

1. **Login tiga peran** – layar login ( bisa 1 gambar) dan menu setelah login sebagai kasir, admin gudang, pemilik.
2. **Buka shift** – input modal awal Rp200.000, shift terbuka.
3. **Transaksi contoh soal** – keranjang Beras 5 kg 1×, Minyak 1 L 2×, Teh Botol 3×; tampil subtotal 119.000,
   diskon 5% 5.950, total 113.050; pesan “pembayaran berhasil” dengan tunai 120.000 dan kembali 6.950.
4. **Struk** – pratinjau struk dan file `.txt` tersimpan; percobaan cetak kedua menampilkan pesan sudah dicetak.
5. **Indikator offline** – status merah “Offline” dan transaksi masuk antrean (Riwayat: Menunggu kirim).
6. **Sinkronisasi** – tombol sinkron saat online; dialog “Terkirim: 1, Duplikat diabaikan: 0”.
7. **Kirim ulang aman** – klik sinkron lagi; dialog “Terkirim: 0, Duplikat diabaikan: 1” dan jumlah transaksi
   di server/riwayat tetap satu (bukti Bukti 1–2 tidak lagi ganda).
8. **Pengadaan** – admin mencatat faktur 24/22/2; status “Menunggu persetujuan” dan stok belum berubah;
   setelah pemilik klik Setujui, stok bertambah 22.
9. **Retur** – kasir mengajukan retur 1 barang; status menunggu; pemilik menyetujui; untuk “Layak jual” stok
   bertambah, untuk “Rusak” stok tetap dan total kerugian bertambah.
10. **Kas keluar** – ajukan “ambil Rp5.000”, pemilik menyetujui; “Kas keluar disetujui” dan “Uang seharusnya”
    turun; lalu tutup shift menampilkan selisih.
11. **Tutup shift** – rekap tunai/QRIS/transfer, uang fisik, selisih, pesan shift terkunci.
12. **Laporan** – pilih Harian, Mingguan, dan Bulanan; tampil rentang tanggal, total penjualan, laba kotor,
    tunai/QRIS/transfer, barang terlaris, dan stok menipis.
13. **Barang & stok** – daftar barang, perubahan harga/stok oleh admin, penandaan nonaktif.
14. **Hasil unit test** – tangkapan layar output `ant test` yang menampilkan `Tests run: 15, Failures: 0`.

## Catatan Pengumpulan

- Kompres folder proyek menjadi `NamaLengkap_SAS_PTG_XIRPL.zip` lalu unggah ke BiSmart LMS.
- Untuk dokumentasi GitHub: inisialisasi repositori, commit bertahap per fitur, dan cantumkan tautan pada laporan.
