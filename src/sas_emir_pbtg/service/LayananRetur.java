package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.DetailTransaksi;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.Retur;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.storage.JsonStore;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class LayananRetur {

    private final JsonStore store;
    private final LayananTransaksi layananTransaksi;
    private final LayananBarang layananBarang;
    private final List<Retur> daftar;

    public LayananRetur(JsonStore store, LayananTransaksi layananTransaksi,
                        LayananBarang layananBarang) throws ValidasiException {
        this.store = store;
        this.layananTransaksi = layananTransaksi;
        this.layananBarang = layananBarang;
        this.daftar = new ArrayList<>(store.muatRetur());
    }

    public List<Retur> semua() {
        return Collections.unmodifiableList(daftar);
    }

    public Retur ajukan(String nomorTransaksi, String kodeBarang, int jumlah, String alasan,
                        Retur.Kondisi kondisi, LocalDate hariIni, Pengguna pengguna)
            throws ValidasiException {
        LayananAkses.pastikan(pengguna, Peran.KASIR, Peran.PEMILIK);
        if (hariIni == null) {
            throw new ValidasiException("Tanggal retur wajib diisi");
        }
        Transaksi transaksi = layananTransaksi.cari(nomorTransaksi);
        if (!transaksi.isLunas()) {
            throw new ValidasiException("Retur hanya untuk transaksi yang sudah lunas");
        }
        long selisihHari = ChronoUnit.DAYS.between(transaksi.getWaktu().toLocalDate(), hariIni);
        if (selisihHari < 0 || selisihHari > 2) {
            throw new ValidasiException("Retur hanya dapat dilakukan maksimal 2 hari setelah pembelian");
        }
        DetailTransaksi item = cariItem(transaksi, kodeBarang);
        if (item == null) {
            throw new ValidasiException("Barang " + kodeBarang + " tidak ada pada transaksi " + transaksi.getNomor());
        }
        if (jumlah <= 0) {
            throw new ValidasiException("Jumlah barang diretur harus positif");
        }
        int sudahDiretur = jumlahDiretur(transaksi.getNomor(), item.getKodeBarang());
        if (sudahDiretur + jumlah > item.getJumlah()) {
            throw new ValidasiException("Jumlah retur melebihi jumlah pembelian. Sisa yang dapat diretur: "
                    + (item.getJumlah() - sudahDiretur));
        }
        Retur retur = new Retur(UUID.randomUUID().toString(), transaksi.getNomor(),
                item.getKodeBarang(), jumlah, kondisi, hariIni, alasan,
                item.getHargaSatuan() * jumlah);
        daftar.add(retur);
        simpanKeDisk();
        return retur;
    }

    public void setujui(Retur retur, Pengguna pemilik) throws ValidasiException {
        LayananAkses.pastikan(pemilik, Peran.PEMILIK);
        if (retur == null) {
            throw new ValidasiException("Retur tidak boleh kosong");
        }
        retur.setujui(pemilik);
        if (retur.getKondisi() == Retur.Kondisi.LAYAK_JUAL) {
            Barang barang = layananBarang.cari(retur.getKodeBarang());
            barang.tambahStok(retur.getJumlah());
            layananBarang.simpanPerubahanStok();
        }
        simpanKeDisk();
    }

    public void tolak(Retur retur, Pengguna pemilik) throws ValidasiException {
        LayananAkses.pastikan(pemilik, Peran.PEMILIK);
        if (retur == null) {
            throw new ValidasiException("Retur tidak boleh kosong");
        }
        retur.tolak(pemilik);
        simpanKeDisk();
    }

    public long totalKerugian() {
        long total = 0;
        for (Retur retur : daftar) {
            total += retur.getKerugian();
        }
        return total;
    }

    public long totalPengembalian() {
        long total = 0;
        for (Retur retur : daftar) {
            if (retur.getStatus() == Retur.Status.DISETUJUI) {
                total += retur.getNominal();
            }
        }
        return total;
    }

    private int jumlahDiretur(String nomorTransaksi, String kodeBarang) {
        int total = 0;
        for (Retur retur : daftar) {
            if (retur.getNomorTransaksi().equals(nomorTransaksi)
                    && retur.getKodeBarang().equalsIgnoreCase(kodeBarang)
                    && retur.getStatus() != Retur.Status.DITOLAK) {
                total += retur.getJumlah();
            }
        }
        return total;
    }

    private DetailTransaksi cariItem(Transaksi transaksi, String kodeBarang) {
        if (kodeBarang == null) {
            return null;
        }
        for (DetailTransaksi item : transaksi.getItems()) {
            if (item.getKodeBarang().equalsIgnoreCase(kodeBarang.trim())) {
                return item;
            }
        }
        return null;
    }

    private void simpanKeDisk() throws ValidasiException {
        store.simpanRetur(daftar);
    }
}
