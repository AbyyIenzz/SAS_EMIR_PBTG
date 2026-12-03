# LKPD SAS — POS Toko Sinar Mart (Panduan Cepat)

Dokumen ini menandai **mana yang perlu di-SS** dan **kode mana yang ditempel**.
Setiap blok kode diberi label **📄 FILE** tepat di atasnya, jadi tinggal **blok → Ctrl+C → paste**.

Semua gambar disimpan di folder `docs/bukti/` dengan nama yang sudah ditentukan,
sehingga tautan di bawah otomatis tampil setelah file dimasukkan.

**Keterangan:** 📸 = screenshot · 📄 = file sumber kode · ✅ = sudah diisi

**Cara pakai (5 langkah):**
1. Jalankan aplikasi (`java -jar dist/SAS_EMIR_PBTG.jar` atau Run di NetBeans).
2. Ikuti langkah tiap kasus, ambil gambar dengan `Win + Shift + S`.
3. Simpan ke `docs/bukti/` **sesuai nama file** yang tertulis (contoh `01-transaksi-bukti1.png`).
4. Untuk kode: lihat label **📄 FILE** di atas blok, copy blok kodenya saja.
5. Cek daftar di bagian **Checklist Screenshot** di paling bawah.

### Ambil screenshot cepat (opsional)

Daripada `Win+Shift+S` lalu rename manual, jalankan dari folder project:

```powershell
.\tools\ss.ps1 08-buka-shift
```

Script menunggu 5 detik — klik jendela aplikasi — lalu menyimpan otomatis ke
`docs/bukti/08-buka-shift.png`. Nama file diisi tanpa `.png`. Butuh layar penuh? tambah `-LayarPenuh`.
Nama file yang dipakai ada di tabel tiap tugas / checklist di bawah.

> Login demo (semua password `12345`): `KSR-01` Rina (kasir), `ADM-01` Admin Gudang, `PML-01` Pak Budi (pemilik).

---

## Tugas 1 — Konsep OOP

> Catatan: bagian **a dan b** tidak terlihat pada template yang dikirim, jadi belum ditandai.
> Tambahkan sesuai LKPD asli. Bagian **c–f** di bawah sudah lengkap.

### c. Kode kelas Transaksi dan interaksinya dengan Barang ✅ (kode)
📸 Tidak perlu screenshot.

📄 **FILE:** `src/sas_emir_pbtg/model/Transaksi.java` — method `tambahItem` (baris 120–136)

```java
public void tambahItem(Barang barang, int jumlah) throws ValidasiException {
    pastikanBelumLunas();
    if (barang == null) {
        throw new ValidasiException("Barang tidak boleh kosong");
    }
    if (jumlah <= 0) {
        throw new ValidasiException("Jumlah barang harus positif");
    }
    barang.kurangiStok(jumlah);
    DetailTransaksi ada = cariItem(barang.getKode());
    if (ada == null) {
        items.add(new DetailTransaksi(barang, jumlah));
    } else {
        items.remove(ada);
        items.add(new DetailTransaksi(barang, ada.getJumlah() + jumlah));
    }
}
```

📄 **FILE:** `src/sas_emir_pbtg/model/Barang.java` — method `kurangiStok` (baris 136–144)

```java
public void kurangiStok(int jumlah) throws ValidasiException {
    if (jumlah <= 0) {
        throw new ValidasiException("Jumlah pengurangan stok harus positif");
    }
    if (jumlah > stok) {
        throw new ValidasiException("Stok " + nama + " tidak mencukupi. Tersedia: " + stok);
    }
    this.stok -= jumlah;
}
```

### d. Kode pewarisan Pembayaran (Tunai dan NonTunai) ✅ (kode)
📸 Tidak perlu screenshot.

📄 **FILE:** `src/sas_emir_pbtg/model/Pembayaran.java` — kelas abstrak

```java
package sas_emir_pbtg.model;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class Pembayaran {

    private final long jumlahDibayar;

    protected Pembayaran(long jumlahDibayar) {
        this.jumlahDibayar = jumlahDibayar;
    }

    public long getJumlahDibayar() {
        return jumlahDibayar;
    }

    public abstract void validasi(long total) throws ValidasiException;

    public abstract long kembalian(long total);

    public abstract String getNamaMetode();

    public abstract String getKodeMetode();

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("metode", getKodeMetode());
        data.put("jumlahDibayar", jumlahDibayar);
        return data;
    }

    public static Pembayaran dariMap(Map<String, Object> data) throws ValidasiException {
        String metode = String.valueOf(data.get("metode"));
        long jumlah = FormatUang.dariMap(data, "jumlahDibayar");
        if ("TUNAI".equals(metode)) {
            return new PembayaranTunai(jumlah);
        }
        if ("QRIS".equals(metode)) {
            return new PembayaranNonTunai(PembayaranNonTunai.Metode.QRIS, jumlah);
        }
        if ("TRANSFER".equals(metode)) {
            return new PembayaranNonTunai(PembayaranNonTunai.Metode.TRANSFER, jumlah);
        }
        throw new ValidasiException("Metode pembayaran tidak dikenal: " + metode);
    }
}
```

📄 **FILE:** `src/sas_emir_pbtg/model/PembayaranTunai.java` — kelas turunan

```java
package sas_emir_pbtg.model;

public class PembayaranTunai extends Pembayaran {

    public PembayaranTunai(long jumlahDibayar) {
        super(jumlahDibayar);
    }

    @Override
    public void validasi(long total) throws ValidasiException {
        if (getJumlahDibayar() < total) {
            throw new ValidasiException("Pembayaran tunai kurang. Total " + FormatUang.rupiah(total)
                    + ", dibayar " + FormatUang.rupiah(getJumlahDibayar()));
        }
    }

    @Override
    public long kembalian(long total) {
        return getJumlahDibayar() - total;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String getKodeMetode() {
        return "TUNAI";
    }
}
```

📄 **FILE:** `src/sas_emir_pbtg/model/PembayaranNonTunai.java` — kelas turunan

```java
package sas_emir_pbtg.model;

public class PembayaranNonTunai extends Pembayaran {

    public enum Metode {
        QRIS,
        TRANSFER
    }

    private final Metode metode;

    public PembayaranNonTunai(Metode metode, long jumlahDibayar) throws ValidasiException {
        super(jumlahDibayar);
        if (metode == null) {
            throw new ValidasiException("Metode pembayaran wajib dipilih");
        }
        this.metode = metode;
    }

    public Metode getMetode() {
        return metode;
    }

    @Override
    public void validasi(long total) throws ValidasiException {
        if (getJumlahDibayar() != total) {
            throw new ValidasiException("Nominal " + getNamaMetode() + " harus sama persis dengan total "
                    + FormatUang.rupiah(total));
        }
    }

    @Override
    public long kembalian(long total) {
        return 0;
    }

    @Override
    public String getNamaMetode() {
        return metode == Metode.QRIS ? "QRIS" : "Transfer";
    }

    @Override
    public String getKodeMetode() {
        return metode.name();
    }
}
```

### e. Bukti GUI hanya memanggil objek (tanpa logika bisnis) ✅ (kode)
📸 Tidak perlu screenshot.

📄 **FILE:** `src/sas_emir_pbtg/ui/TransaksiPanel.java` — pemasangan listener (baris 119–121)

```java
tombolCari.addActionListener(e -> pilihBarang());
tombolTambah.addActionListener(e -> tambahKeKeranjang());
tombolBatal.addActionListener(e -> batalSatuItem());
```

📄 **FILE:** `src/sas_emir_pbtg/ui/TransaksiPanel.java` — handler `bayar()` (baris 254–273)

```java
private void bayar() {
    Transaksi t = sesi.getTransaksi();
    if (t == null || t.isLunas()) {
        JOptionPane.showMessageDialog(this, "Tidak ada transaksi yang siap dibayar.",
                "Pembayaran", JOptionPane.WARNING_MESSAGE);
        return;
    }
    try {
        Pembayaran pembayaran = buatPembayaran();
        ctx.getTransaksi().bayar(t, pembayaran, sesi.getPengguna());
        perbaruiRingkasan();
        StrukDialog dialog = new StrukDialog(SwingUtilities.getWindowAncestor(this), ctx, t);
        dialog.setVisible(true);
        sesi.setTransaksi(null);
        onShow();
        frame.perbaruiStatus();
    } catch (ValidasiException e) {
        tampilkanError(e);
    }
}
```

### f. Struktur project ✅ (kode) + 📸 screenshot

📸 **SS:** `bukti/24-struktur-project.png` (buka panel Projects NetBeans, expand `Source Packages`).
Daftar kelas juga boleh diketik dari tree berikut:

📄 **FILE:** struktur folder project (bukan kode program, tapi boleh ditempel)

```text
SAS_EMIR_PBTG/
├─ src/sas_emir_pbtg/
│  ├─ SAS_EMIR_PBTG.java              (entry point)
│  ├─ model/
│  │  ├─ Barang.java
│  │  ├─ BarangMasuk.java
│  │  ├─ DetailBarangMasuk.java
│  │  ├─ DetailTransaksi.java
│  │  ├─ FormatUang.java
│  │  ├─ KasKeluar.java
│  │  ├─ LayananServer.java
│  │  ├─ Pembayaran.java
│  │  ├─ PembayaranNonTunai.java
│  │  ├─ PembayaranTunai.java
│  │  ├─ Pengguna.java
│  │  ├─ Peran.java
│  │  ├─ Retur.java
│  │  ├─ Shift.java
│  │  ├─ Struk.java
│  │  ├─ Transaksi.java
│  │  └─ ValidasiException.java
│  ├─ service/
│  │  ├─ GeneratorNomorTransaksi.java
│  │  ├─ KonteksAplikasi.java
│  │  ├─ LayananAkses.java
│  │  ├─ LayananBarang.java
│  │  ├─ LayananKas.java
│  │  ├─ LayananPengadaan.java
│  │  ├─ LayananRetur.java
│  │  ├─ LayananShift.java
│  │  ├─ LayananSinkronisasi.java
│  │  ├─ LayananStruk.java
│  │  ├─ LayananTransaksi.java
│  │  ├─ SesiKerja.java
│  │  └─ Validasi.java
│  ├─ storage/
│  │  ├─ JsonStore.java
│  │  └─ JsonUtil.java
│  └─ ui/
│     ├─ BarangFrame.java / BarangPanel.java
│     ├─ KartuPanel.java
│     ├─ LaporanFrame.java / LaporanPanel.java
│     ├─ LayarFrame.java
│     ├─ LoginFrame.java / LoginPanel.java
│     ├─ MainFrame.java
│     ├─ MenuPanel.java
│     ├─ PengadaanFrame.java / PengadaanPanel.java
│     ├─ ReturFrame.java / ReturPanel.java
│     ├─ RiwayatFrame.java / RiwayatPanel.java
│     ├─ ShiftFrame.java / ShiftPanel.java
│     ├─ StatusPanel.java
│     ├─ StrukDialog.java
│     ├─ TransaksiFrame.java / TransaksiPanel.java
│     └─ TutupShiftFrame.java / TutupShiftPanel.java
└─ test/sas_emir_pbtg/PosServiceTest.java
```

---

## Tugas 2 — Logika dan Validasi

### a. Perhitungan subtotal, diskon 5%, total, kembalian ✅ (tabel) + 📸 2 screenshot

| Kasus | Barang (qty) | Subtotal | Diskon | Total | Tunai dibayar | Kembalian |
|---|---|---:|---:|---:|---:|---:|
| Bukti 1 | BR-001×1, MY-002×2, TH-003×3 | 119.000 | 5.950 | 113.050 | 120.000 | 6.950 |
| Tepat Rp100.000 | MY-002×5, TH-003×2 | 100.000 | 0 | 100.000 | 100.000 | 0 |
| Rp99.000 | MY-002×3, TH-003×9 | 99.000 | 0 | 99.000 | 100.000 | 1.000 |
| Rp150.000 | BR-001×1, MY-002×4, TH-003×2 | 150.000 | 7.500 | 142.500 | 150.000 | 7.500 |

📸 **SS Bukti 1:** `bukti/01-transaksi-bukti1.png` — tunjukkan keranjang + ringkasan + kembalian.
📸 **SS tepat Rp100.000:** `bukti/02-tepat-100rb.png` — tunjukkan diskon `Rp 0`.

📄 **FILE:** `src/sas_emir_pbtg/model/Transaksi.java` — method hitung (baris 162–190)

```java
public long hitungSubtotal() {
    long total = 0;
    for (DetailTransaksi item : items) {
        total += item.getSubtotal();
    }
    return total;
}

public long hitungDiskon() {
    long subtotal = hitungSubtotal();
    if (subtotal <= 100000) {
        return 0;
    }
    return BigDecimal.valueOf(subtotal)
            .multiply(BigDecimal.valueOf(5))
            .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
            .longValue();
}

public long hitungTotal() {
    return hitungSubtotal() - hitungDiskon() - diskonPemilik;
}

public long hitungKembalian(Pembayaran calonPembayaran) {
    if (calonPembayaran == null) {
        return 0;
    }
    return calonPembayaran.kembalian(hitungTotal());
}
```

> Nilai 7.500 pada kasus Rp150.000 = 5% × 150.000; total 142.500; kembalian 150.000 − 142.500 = 7.500.

### b. Penolakan sesuai aturan bisnis ✅ (kode) + 📸 4 screenshot

**1) Stok tidak cukup (aturan 2)**
📸 **SS:** `bukti/03-stok-kurang.png`
Langkah: tambahkan `TH-003` dengan jumlah `999`, klik **Tambah**.

📄 **FILE:** `src/sas_emir_pbtg/model/Barang.java` — blok validasi stok (baris 140–142)

```java
if (jumlah > stok) {
    throw new ValidasiException("Stok " + nama + " tidak mencukupi. Tersedia: " + stok);
}
```

**2) Nominal tunai kurang (aturan 4)**
📸 **SS:** `bukti/04-tunai-kurang.png`
Langkah: isi keranjang `BR-001×1` (total 68.000), nominal `50000`, klik **Bayar & cetak struk**.

📄 **FILE:** `src/sas_emir_pbtg/model/PembayaranTunai.java` — blok validasi (baris 11–14)

```java
if (getJumlahDibayar() < total) {
    throw new ValidasiException("Pembayaran tunai kurang. Total " + FormatUang.rupiah(total)
            + ", dibayar " + FormatUang.rupiah(getJumlahDibayar()));
}
```

**3) Buka shift kedua oleh kasir yang sama (aturan 9)**
📸 **SS:** `bukti/05-shift-kedua.png`
Langkah: saat shift masih terbuka, klik menu **Buka shift**, isi modal `100000`, klik **Buka Shift**.

📄 **FILE:** `src/sas_emir_pbtg/service/LayananShift.java` — blok validasi shift (baris 31–34)

```java
if (shiftAktif(kasir) != null) {
    throw new ValidasiException("Kasir " + kasir.getNama()
            + " masih memiliki shift terbuka. Tutup shift terlebih dahulu.");
}
```

**4) Ubah/hapus transaksi lunas (aturan 6)**
📸 **SS:** `bukti/06-transaksi-lunas.png`
Langkah: login `PML-01` → menu **Riwayat & sinkronisasi** → pilih transaksi berstatus lunas → klik **Hapus transaksi**.
(Tombol hapus hanya aktif untuk pemilik.)

📄 **FILE:** `src/sas_emir_pbtg/model/Transaksi.java` — `pastikanBelumLunas` (baris 220–224)

```java
private void pastikanBelumLunas() throws ValidasiException {
    if (isLunas()) {
        throw new ValidasiException("Transaksi " + nomor
                + " sudah lunas dan tidak dapat diubah atau dihapus. Gunakan retur.");
    }
}
```

📄 **FILE:** `src/sas_emir_pbtg/service/LayananTransaksi.java` — method `hapus` (baris 146–150)

```java
public void hapus(Transaksi transaksi, Pengguna pengguna) throws ValidasiException {
    LayananAkses.pastikan(pengguna, Peran.PEMILIK);
    if (transaksi.isLunas()) {
        throw new ValidasiException("Transaksi lunas tidak dapat dihapus. Gunakan retur.");
    }
```

### c. Nomor transaksi otomatis berurutan (aturan 5) ✅ (kode) + 📸

📸 **SS:** `bukti/07-nomor-berurutan.png` — dua transaksi berurutan, mis. `TRX-20261203-0001` dan `TRX-20261203-0002` (lihat di Riwayat).

📄 **FILE:** `src/sas_emir_pbtg/service/GeneratorNomorTransaksi.java` — seluruh kelas

```java
package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Transaksi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class GeneratorNomorTransaksi {

    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.BASIC_ISO_DATE;

    private final List<Transaksi> daftarTransaksi;

    public GeneratorNomorTransaksi(List<Transaksi> daftarTransaksi) {
        this.daftarTransaksi = daftarTransaksi;
    }

    public String berikutnya(LocalDate tanggal) {
        String awalan = "TRX-" + tanggal.format(TANGGAL) + "-";
        int urutanTerbesar = 0;
        for (Transaksi t : daftarTransaksi) {
            String nomor = t.getNomor();
            if (nomor != null && nomor.startsWith(awalan)) {
                try {
                    urutanTerbesar = Math.max(urutanTerbesar,
                            Integer.parseInt(nomor.substring(awalan.length())));
                } catch (NumberFormatException diabaikan) {
                }
            }
        }
        return String.format(Locale.US, "%s%04d", awalan, urutanTerbesar + 1);
    }
}
```

---

## Tugas 3 — Antarmuka Grafis (11 screenshot)

| No | Layar | File SS | Langkah singkat |
|---|---|---|---|
| a | Buka shift (modal awal) | `bukti/08-buka-shift.png` | Login `KSR-01` saat belum ada shift, isi modal `200000` |
| b | Transaksi: cari & pilih barang | `bukti/09-transaksi-cari-pilih.png` | Ketik `BR-001` lalu **Cari**, atau klik baris tabel |
| c | Ubah jumlah & batalkan satu barang | `bukti/10-ubah-batal-item.png` | Tambah barang, ubah qty, pilih baris keranjang → **Batalkan satu barang** |
| d | Keranjang + ringkasan subtotal–diskon–total | `bukti/11-keranjang-ringkasan.png` | Isi Bukti 1, lihat panel ringkasan |
| e | Pembayaran (metode, nominal, kembalian) | `bukti/12-pembayaran-kembalian.png` | Pilih Tunai, nominal `120000`, lihat kembalian `6.950` |
| f | Pratinjau struk | `bukti/13-pratinjau-struk.png` | Setelah bayar, dialog struk muncul |
| g | Struk tersimpan (.txt) | `bukti/14-struk-txt.png` | Dialog struk → **Simpan .txt** → buka file di Notepad |
| h | Indikator Online/Offline + tombol simulasi | `bukti/15-online.png`, `bukti/16-offline.png` | Panel status kanan atas; klik **Putuskan/Sambungkan koneksi** |
| i | Riwayat lokal (Menunggu kirim / Terkirim) | `bukti/17-riwayat-menunggu.png`, `bukti/18-riwayat-terkirim.png` | Riwayat setelah transaksi offline, lalu setelah sinkron |
| j | Tutup shift (uang fisik, selisih, terkunci) | `bukti/19-tutup-shift.png` | Menu **Tutup shift**, isi uang fisik, lihat selisih, klik **Tutup & kunci shift** |
| k | Pesan kesalahan yang jelas | `bukti/20-pesan-error.png` | Salah satu error di Tugas 2b |

---

## Tugas 4 — Koneksi Terputus dan Kirim Ulang Aman

### a. Saat offline 📸 2 screenshot

📸 **SS transaksi offline:** `bukti/17-riwayat-menunggu.png`
Langkah: klik **Putuskan koneksi** → bayar transaksi → buka Riwayat, status **Menunggu kirim**.

📸 **SS struk tetap tercetak satu kali:** `bukti/21-struk-offline.png`
Langkah: simpan struk `.txt` sekali, lalu coba **Simpan .txt** lagi → muncul error "sudah dicetak sebelumnya".

📄 **FILE:** `src/sas_emir_pbtg/service/LayananStruk.java` — method `cetak` (baris 18–29)

```java
public void cetak(Transaksi transaksi, Path berkas) throws ValidasiException {
    if (transaksi.isSudahDicetak()) {
        throw new ValidasiException("Struk transaksi " + transaksi.getNomor() + " sudah dicetak sebelumnya");
    }
    String teks = keTeks(transaksi);
    try {
        Files.writeString(berkas, teks, StandardCharsets.UTF_8);
    } catch (IOException e) {
        throw new ValidasiException("Gagal menyimpan struk: " + e.getMessage(), e);
    }
    transaksi.tandaiDicetak();
}
```

### b. Saat online 📸 3 screenshot + 📄 3 kode

📸 **SS antrean terkirim:** `bukti/18-riwayat-terkirim.png`
Langkah: klik **Sambungkan koneksi** → **Sinkronkan antrean** → status berubah **Terkirim**.

📸 **SS kirim ulang tidak ganda:** `bukti/22-sinkron-duplikat.png`
Langkah: bukti terkuat ada di unit test No. 7; di UI bisa tunjukkan dialog sinkronisasi
(`Terkirim: 0`, `Duplikat diabaikan: 1`) bila antrean dikirim ulang.

📸 **SS data server satu transaksi:** `bukti/23-hasil-unit-test.png`
Server aplikasi ini in-memory (tidak punya layar data), sehingga bukti jumlah
`server.jumlahDiterima() == 1` diambil dari unit test No. 7.

📄 **FILE:** `src/sas_emir_pbtg/model/Transaksi.java` — pembuatan `idUnik` (baris 39–44)

```java
public Transaksi(String nomor, Pengguna kasir, LocalDateTime waktu) throws ValidasiException {
    this(nomor, UUID.randomUUID().toString(), kasir.getId(), kasir.getNama(), waktu);
    if (!kasir.memilikiPeran(Peran.KASIR, Peran.PEMILIK)) {
        throw new ValidasiException("Hanya kasir atau pemilik yang dapat membuat transaksi");
    }
}
```

📄 **FILE:** `src/sas_emir_pbtg/model/LayananServer.java` — method `terima` (baris 24–37)

```java
public boolean terima(Transaksi transaksi) throws ValidasiException {
    if (!online) {
        throw new ValidasiException("Server sedang offline");
    }
    if (transaksi == null || !transaksi.isLunas()) {
        throw new ValidasiException("Server hanya menerima transaksi yang sudah lunas");
    }
    if (kunciDiterima.contains(transaksi.getIdUnik())) {
        return false;
    }
    kunciDiterima.add(transaksi.getIdUnik());
    transaksiDiterima.put(transaksi.getIdUnik(), transaksi);
    return true;
}
```

📄 **FILE:** `src/sas_emir_pbtg/service/LayananSinkronisasi.java` — method `kirimSemua` (baris 27–46)

```java
public HasilSinkronisasi kirimSemua() throws ValidasiException {
    if (!server.isOnline()) {
        throw new ValidasiException("Tidak dapat sinkronisasi saat server offline");
    }
    int terkirim = 0;
    int duplikat = 0;
    for (Transaksi t : antrean.getMenunggu()) {
        if (server.terima(t)) {
            antrean.tandaiTerkirim(t.getIdUnik());
            layananTransaksi.tandaiTerkirim(t);
            terkirim++;
        } else {
            antrean.tandaiTerkirim(t.getIdUnik());
            layananTransaksi.tandaiTerkirim(t);
            duplikat++;
        }
    }
    store.simpanAntrean(antrean.semua());
    return new HasilSinkronisasi(terkirim, duplikat);
}
```

> **Bukti kirim ulang saat respons hilang:** jalankan unit test No. 7
> (`sinkronisasiUlangTidakMenciptakanTransaksiGanda`). Test menandai transaksi
> kembali `Menunggu`, mengirim ulang, lalu memastikan `server.jumlahDiterima() == 1`.

---

## Tugas 6 — Pengujian dan Dokumentasi

### a. Tabel hasil uji skenario ✅ (terisi)

| No | Skenario | Hasil yang diharapkan | Status | Bukti |
|---:|---|---|---|---|
| 1 | Transaksi Bukti 1 dengan diskon 5% | Subtotal 119.000; diskon 5.950; total 113.050; tunai 120.000; kembalian 6.950 | Lulus | Gambar 01 |
| 2 | Belanja tepat Rp100.000 | Subtotal 100.000; diskon 0; total 100.000; kembalian 0 | Lulus | Gambar 02 |
| 3 | Stok tidak cukup | Pesan "Stok ... tidak mencukupi. Tersedia: ..." | Lulus | Gambar 03 |
| 4 | Nominal tunai kurang | Pesan "Pembayaran tunai kurang..." | Lulus | Gambar 04 |
| 5 | Buka shift kedua oleh kasir yang sama | Pesan "masih memiliki shift terbuka..." | Lulus | Gambar 05 |
| 6 | Ubah/hapus transaksi lunas | Pesan "sudah lunas..." / "tidak dapat dihapus" | Lulus | Gambar 06 |
| 7 | Nomor transaksi berurutan | `...-0001`, `...-0002` | Lulus | Gambar 07 |
| 8 | Transaksi saat offline disimpan dan antre | Status "Menunggu kirim", antrean bertambah | Lulus | Gambar 17 |
| 9 | Kirim ulang saat online tidak menggandakan | Server tetap 1 transaksi / duplikat diabaikan | Lulus | Gambar 22 |
| 10 | Respons server hilang lalu kirim ulang | Server tetap 1 transaksi | Lulus | Gambar 23 (unit test 7) |
| 11 | Tutup shift dan selisih kas | Selisih = uang fisik − uang seharusnya | Lulus | Gambar 19 |
| 12 | Retur lebih dari 2 hari | Pesan penolakan "2 hari" | Lulus | Gambar 23 (unit test 10) |

### b. Uji otomatis (15 unit test) ✅ (terisi)

| No | Nama unit test | Yang diuji | Hasil |
|---:|---|---|---|
| 1 | `diskonTidakDiberikanPadaTepatSeratusRibu` | Diskon 0 saat subtotal tepat 100.000 | Lulus |
| 2 | `diskonLimaPersenDiberikanDiAtasSeratusRibu` | Diskon 5% di atas 100.000 | Lulus |
| 3 | `transaksiDitolakJikaStokTidakCukup` | Stok kurang ditolak | Lulus |
| 4 | `pembayaranTunaiKurangDitolakDanKelebihanJadiKembalian` | Tunai kurang ditolak; kembalian benar | Lulus |
| 5 | `shiftKeduaOlehKasirSamaDitolak` | Shift kedua ditolak | Lulus |
| 6 | `formatStrukSesuaiContohSoal` | Format struk byte-exact | Lulus |
| 7 | `sinkronisasiUlangTidakMenciptakanTransaksiGanda` | Kirim ulang aman (idempoten) | Lulus |
| 8 | `nomorTransaksiOtomatisBerurutan` | Format & urutan nomor | Lulus |
| 9 | `transaksiLunasTidakBisaDiubahAtauDihapus` | Aturan 6 | Lulus |
| 10 | `returDitolakLebihDariDuaHari` | Batas retur 2 hari | Lulus |
| 11 | `barangMasukTidakMenambahStokSebelumDisetujuiPemilik` | Stok hanya setelah approval | Lulus |
| 12 | `returBarangLayakJualMenambahStokSetelahDisetujui` | Retur layak jual menambah stok | Lulus |
| 13 | `returBarangRusakDicatatSebagaiKerugian` | Retur rusak jadi kerugian | Lulus |
| 14 | `kasKeluarHanyaMengurangiUangDiharapkanSetelahDisetujui` | Kas keluar butuh approval | Lulus |
| 15 | `laporanPeriodeMenghitungPenjualanHariIni` | Ringkasan laporan periode | Lulus |

📸 **SS semua unit test lulus:** `bukti/23-hasil-unit-test.png`
Jalankan `ant test` di NetBeans, buka jendela **Test Results**, atau SS output
`Tests run: 15, Failures: 0, Errors: 0`.

---

## Checklist Screenshot

Centang setelah file disimpan di `docs/bukti/`:

- [ ] `01-transaksi-bukti1.png`
- [ ] `02-tepat-100rb.png`
- [ ] `03-stok-kurang.png`
- [ ] `04-tunai-kurang.png`
- [ ] `05-shift-kedua.png`
- [ ] `06-transaksi-lunas.png`
- [ ] `07-nomor-berurutan.png`
- [ ] `08-buka-shift.png`
- [ ] `09-transaksi-cari-pilih.png`
- [ ] `10-ubah-batal-item.png`
- [ ] `11-keranjang-ringkasan.png`
- [ ] `12-pembayaran-kembalian.png`
- [ ] `13-pratinjau-struk.png`
- [ ] `14-struk-txt.png`
- [ ] `15-online.png`
- [ ] `16-offline.png`
- [ ] `17-riwayat-menunggu.png`
- [ ] `18-riwayat-terkirim.png`
- [ ] `19-tutup-shift.png`
- [ ] `20-pesan-error.png`
- [ ] `21-struk-offline.png`
- [ ] `22-sinkron-duplikat.png`
- [ ] `23-hasil-unit-test.png`
- [ ] `24-struktur-project.png`

**Total 24 file.** Setelah semua ada, buka file ini di editor Markdown
(VS Code/NetBeans preview) — gambar akan tampil otomatis di posisi masing-masing.
