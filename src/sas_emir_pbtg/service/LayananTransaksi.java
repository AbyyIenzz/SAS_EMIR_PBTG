package sas_emir_pbtg.service;

import sas_emir_pbtg.model.AntreanKirim;
import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.DetailTransaksi;
import sas_emir_pbtg.model.Pembayaran;
import sas_emir_pbtg.model.PembayaranNonTunai;
import sas_emir_pbtg.model.PembayaranTunai;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.Shift;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.storage.JsonStore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class LayananTransaksi {

    public record RingkasanShift(long tunai, long qris, long transfer, int jumlahTransaksi) {
    }

    public record BarangTerlaris(String nama, int jumlah) {
    }

    public enum JenisPeriode {
        HARIAN,
        MINGGUAN,
        BULANAN
    }

    public record RingkasanPeriode(LocalDate awal, LocalDate akhir, long totalPenjualan,
                                   long labaKotor, int jumlahTransaksi,
                                   long tunai, long qris, long transfer) {
    }

    private final JsonStore store;
    private final List<Transaksi> daftar;
    private final LayananBarang layananBarang;
    private final LayananShift layananShift;
    private final AntreanKirim antrean;

    public LayananTransaksi(JsonStore store, LayananBarang layananBarang,
                            LayananShift layananShift, AntreanKirim antrean) throws ValidasiException {
        this.store = store;
        this.daftar = new ArrayList<>(store.muatTransaksi());
        this.layananBarang = layananBarang;
        this.layananShift = layananShift;
        this.antrean = antrean;
    }

    public List<Transaksi> riwayat() {
        return Collections.unmodifiableList(daftar);
    }

    public Transaksi cari(String nomor) throws ValidasiException {
        if (nomor == null || nomor.isBlank()) {
            throw new ValidasiException("Nomor transaksi wajib diisi");
        }
        for (Transaksi t : daftar) {
            if (t.getNomor().equalsIgnoreCase(nomor.trim())) {
                return t;
            }
        }
        throw new ValidasiException("Transaksi " + nomor + " tidak ditemukan");
    }

    public Transaksi buat(Pengguna kasir) throws ValidasiException {
        return buat(kasir, LocalDateTime.now());
    }

    public Transaksi buat(Pengguna kasir, LocalDateTime waktu) throws ValidasiException {
        LayananAkses.pastikan(kasir, Peran.KASIR, Peran.PEMILIK);
        Shift shift = layananShift.shiftAktif(kasir);
        if (shift == null) {
            throw new ValidasiException("Buka shift terlebih dahulu sebelum membuat transaksi");
        }
        GeneratorNomorTransaksi generator = new GeneratorNomorTransaksi(daftar);
        String nomor = generator.berikutnya(waktu.toLocalDate());
        Transaksi transaksi = new Transaksi(nomor, kasir, waktu);
        transaksi.setShiftId(shift.getId());
        daftar.add(transaksi);
        simpanKeDisk();
        return transaksi;
    }

    public void tambahItem(Transaksi transaksi, Barang barang, int jumlah) throws ValidasiException {
        pastikanTransaksiAktif(transaksi);
        transaksi.tambahItem(barang, jumlah);
        layananBarang.simpanPerubahanStok();
    }

    public void batalItem(Transaksi transaksi, String kodeBarang) throws ValidasiException {
        pastikanTransaksiAktif(transaksi);
        Barang barang = layananBarang.cari(kodeBarang);
        transaksi.batalItem(kodeBarang, barang);
        layananBarang.simpanPerubahanStok();
        simpanKeDisk();
    }

    public void beriDiskonPemilik(Transaksi transaksi, Pengguna pemilik, long nominal) throws ValidasiException {
        pastikanTransaksiAktif(transaksi);
        transaksi.beriDiskonPemilik(pemilik, nominal);
        simpanKeDisk();
    }

    public Transaksi bayar(Transaksi transaksi, Pembayaran pembayaran, Pengguna kasir) throws ValidasiException {
        LayananAkses.pastikan(kasir, Peran.KASIR, Peran.PEMILIK);
        pastikanTransaksiAktif(transaksi);
        transaksi.selesaikan(pembayaran);
        Shift shift = layananShift.shiftAktif(kasir);
        if (shift != null && transaksi.getShiftId() != null
                && shift.getId().equals(transaksi.getShiftId())) {
            shift.catatTransaksi(transaksi.getNomor());
            if (pembayaran instanceof PembayaranTunai) {
                layananShift.catatPenjualanTunai(shift, transaksi.hitungTotal());
            }
        }
        antrean.masukkan(transaksi);
        simpanKeDisk();
        store.simpanAntrean(antrean.semua());
        return transaksi;
    }

    public void batalkan(Transaksi transaksi, Pengguna pengguna) throws ValidasiException {
        LayananAkses.pastikan(pengguna, Peran.KASIR, Peran.PEMILIK);
        if (transaksi == null || transaksi.isLunas()) {
            throw new ValidasiException("Transaksi tidak dapat dibatalkan");
        }
        for (DetailTransaksi item : transaksi.getItems()) {
            Barang barang = layananBarang.cari(item.getKodeBarang());
            barang.tambahStok(item.getJumlah());
        }
        layananBarang.simpanPerubahanStok();
        daftar.remove(transaksi);
        simpanKeDisk();
    }

    public void hapus(Transaksi transaksi, Pengguna pengguna) throws ValidasiException {
        LayananAkses.pastikan(pengguna, Peran.PEMILIK);
        if (transaksi.isLunas()) {
            throw new ValidasiException("Transaksi lunas tidak dapat dihapus. Gunakan retur.");
        }
        for (DetailTransaksi item : transaksi.getItems()) {
            Barang barang = layananBarang.cari(item.getKodeBarang());
            barang.tambahStok(item.getJumlah());
        }
        layananBarang.simpanPerubahanStok();
        daftar.remove(transaksi);
        simpanKeDisk();
    }

    public void tandaiTerkirim(Transaksi transaksi) throws ValidasiException {
        transaksi.tandaiTerkirim();
        simpanKeDisk();
    }

    public long totalPenjualan() {
        long total = 0;
        for (Transaksi t : daftar) {
            if (t.isLunas()) {
                total += t.hitungTotal();
            }
        }
        return total;
    }

    public int jumlahTransaksiLunas() {
        int jumlah = 0;
        for (Transaksi t : daftar) {
            if (t.isLunas()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public long labaKotor() {
        long laba = 0;
        for (Transaksi t : daftar) {
            if (!t.isLunas()) {
                continue;
            }
            for (DetailTransaksi item : t.getItems()) {
                laba += item.getLaba();
            }
        }
        return laba;
    }

    public List<BarangTerlaris> barangTerlaris() {
        Map<String, Integer> akumulasi = new LinkedHashMap<>();
        for (Transaksi t : daftar) {
            if (!t.isLunas()) {
                continue;
            }
            for (DetailTransaksi item : t.getItems()) {
                akumulasi.merge(item.getNamaBarang(), item.getJumlah(), Integer::sum);
            }
        }
        List<BarangTerlaris> hasil = new ArrayList<>();
        for (Map.Entry<String, Integer> entri : akumulasi.entrySet()) {
            hasil.add(new BarangTerlaris(entri.getKey(), entri.getValue()));
        }
        hasil.sort((a, b) -> Integer.compare(b.jumlah(), a.jumlah()));
        return hasil;
    }

    public RingkasanShift ringkasanShift(String shiftId) {
        long tunai = 0;
        long qris = 0;
        long transfer = 0;
        int jumlah = 0;
        for (Transaksi t : daftar) {
            if (!t.isLunas() || !Objects.equals(shiftId, t.getShiftId())) {
                continue;
            }
            jumlah++;
            Pembayaran p = t.getPembayaran();
            if (p instanceof PembayaranTunai) {
                tunai += t.hitungTotal();
            } else if (p instanceof PembayaranNonTunai nonTunai) {
                if (nonTunai.getMetode() == PembayaranNonTunai.Metode.QRIS) {
                    qris += t.hitungTotal();
                } else {
                    transfer += t.hitungTotal();
                }
            }
        }
        return new RingkasanShift(tunai, qris, transfer, jumlah);
    }

    public long totalPenjualanTunaiHariIni(LocalDate tanggal) {
        long total = 0;
        for (Transaksi t : daftar) {
            if (t.isLunas() && t.getWaktu().toLocalDate().equals(tanggal)
                    && t.getPembayaran() instanceof PembayaranTunai) {
                total += t.hitungTotal();
            }
        }
        return total;
    }

    public RingkasanPeriode ringkasanPeriode(JenisPeriode jenis, LocalDate acuan) {
        LocalDate awal = awalPeriode(jenis, acuan);
        LocalDate akhir = akhirPeriode(jenis, acuan);
        long total = 0;
        long laba = 0;
        int jumlah = 0;
        long tunai = 0;
        long qris = 0;
        long transfer = 0;
        for (Transaksi t : daftar) {
            if (!t.isLunas()) {
                continue;
            }
            LocalDate tanggal = t.getWaktu().toLocalDate();
            if (tanggal.isBefore(awal) || tanggal.isAfter(akhir)) {
                continue;
            }
            jumlah++;
            total += t.hitungTotal();
            for (DetailTransaksi item : t.getItems()) {
                laba += item.getLaba();
            }
            Pembayaran p = t.getPembayaran();
            if (p instanceof PembayaranTunai) {
                tunai += t.hitungTotal();
            } else if (p instanceof PembayaranNonTunai nonTunai) {
                if (nonTunai.getMetode() == PembayaranNonTunai.Metode.QRIS) {
                    qris += t.hitungTotal();
                } else {
                    transfer += t.hitungTotal();
                }
            }
        }
        return new RingkasanPeriode(awal, akhir, total, laba, jumlah, tunai, qris, transfer);
    }

    public List<BarangTerlaris> barangTerlarisPeriode(JenisPeriode jenis, LocalDate acuan) {
        LocalDate awal = awalPeriode(jenis, acuan);
        LocalDate akhir = akhirPeriode(jenis, acuan);
        Map<String, Integer> akumulasi = new LinkedHashMap<>();
        for (Transaksi t : daftar) {
            if (!t.isLunas()) {
                continue;
            }
            LocalDate tanggal = t.getWaktu().toLocalDate();
            if (tanggal.isBefore(awal) || tanggal.isAfter(akhir)) {
                continue;
            }
            for (DetailTransaksi item : t.getItems()) {
                akumulasi.merge(item.getNamaBarang(), item.getJumlah(), Integer::sum);
            }
        }
        List<BarangTerlaris> hasil = new ArrayList<>();
        for (Map.Entry<String, Integer> entri : akumulasi.entrySet()) {
            hasil.add(new BarangTerlaris(entri.getKey(), entri.getValue()));
        }
        hasil.sort((a, b) -> Integer.compare(b.jumlah(), a.jumlah()));
        return hasil;
    }

    private LocalDate awalPeriode(JenisPeriode jenis, LocalDate acuan) {
        if (jenis == null || acuan == null) {
            throw new IllegalArgumentException("Jenis periode dan tanggal acuan wajib diisi");
        }
        return switch (jenis) {
            case HARIAN -> acuan;
            case MINGGUAN -> acuan.minusDays(6);
            case BULANAN -> acuan.withDayOfMonth(1);
        };
    }

    private LocalDate akhirPeriode(JenisPeriode jenis, LocalDate acuan) {
        return switch (jenis) {
            case HARIAN -> acuan;
            case MINGGUAN -> acuan;
            case BULANAN -> acuan.withDayOfMonth(acuan.lengthOfMonth());
        };
    }

    private void pastikanTransaksiAktif(Transaksi transaksi) throws ValidasiException {
        if (transaksi == null) {
            throw new ValidasiException("Transaksi tidak boleh kosong");
        }
        if (transaksi.isLunas()) {
            throw new ValidasiException("Transaksi " + transaksi.getNomor()
                    + " sudah lunas dan tidak dapat diubah atau dihapus. Gunakan retur.");
        }
    }

    private void simpanKeDisk() throws ValidasiException {
        store.simpanTransaksi(daftar);
    }
}
