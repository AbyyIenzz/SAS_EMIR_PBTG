package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.BarangMasuk;
import sas_emir_pbtg.model.DetailBarangMasuk;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.storage.JsonStore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class LayananPengadaan {

    private final JsonStore store;
    private final LayananBarang layananBarang;
    private final List<BarangMasuk> daftar;

    public LayananPengadaan(JsonStore store, LayananBarang layananBarang) throws ValidasiException {
        this.store = store;
        this.layananBarang = layananBarang;
        this.daftar = new ArrayList<>(store.muatBarangMasuk());
    }

    public List<BarangMasuk> semua() {
        return Collections.unmodifiableList(daftar);
    }

    public List<Barang> perluDipesan() {
        return layananBarang.stokMenipis();
    }

    public BarangMasuk cari(String nomorFaktur) throws ValidasiException {
        if (nomorFaktur == null || nomorFaktur.isBlank()) {
            throw new ValidasiException("Nomor faktur wajib diisi");
        }
        for (BarangMasuk bm : daftar) {
            if (bm.getNomorFaktur().equalsIgnoreCase(nomorFaktur.trim())) {
                return bm;
            }
        }
        throw new ValidasiException("Penerimaan faktur " + nomorFaktur + " tidak ditemukan");
    }

    public BarangMasuk catat(String nomorFaktur, String pemasok, LocalDate tanggal,
                             List<DetailBarangMasuk> items, BarangMasuk.MetodePembayaran metode,
                             LocalDate jatuhTempo, Pengguna pengguna) throws ValidasiException {
        LayananAkses.pastikan(pengguna, Peran.ADMIN_GUDANG, Peran.PEMILIK);
        if (items == null || items.isEmpty()) {
            throw new ValidasiException("Tambahkan minimal satu baris barang terlebih dahulu");
        }
        for (BarangMasuk bm : daftar) {
            if (bm.getNomorFaktur().equalsIgnoreCase(nomorFaktur == null ? "" : nomorFaktur.trim())) {
                throw new ValidasiException("Faktur " + nomorFaktur + " sudah pernah dicatat");
            }
        }
        BarangMasuk bm = new BarangMasuk(UUID.randomUUID().toString(), nomorFaktur, pemasok,
                tanggal, items, metode, jatuhTempo, pengguna);
        daftar.add(bm);
        simpanKeDisk();
        return bm;
    }

    public void setujui(BarangMasuk bm, Pengguna pemilik) throws ValidasiException {
        LayananAkses.pastikan(pemilik, Peran.PEMILIK);
        if (bm == null) {
            throw new ValidasiException("Penerimaan barang tidak boleh kosong");
        }
        bm.setujui(pemilik);
        for (DetailBarangMasuk item : bm.getItems()) {
            if (item.getJumlahBaik() > 0) {
                layananBarang.cari(item.getKodeBarang()).tambahStok(item.getJumlahBaik());
            }
        }
        layananBarang.simpanPerubahanStok();
        simpanKeDisk();
    }

    public void tolak(BarangMasuk bm, Pengguna pemilik) throws ValidasiException {
        LayananAkses.pastikan(pemilik, Peran.PEMILIK);
        if (bm == null) {
            throw new ValidasiException("Penerimaan barang tidak boleh kosong");
        }
        bm.tolak(pemilik);
        simpanKeDisk();
    }

    public long totalPenerimaan() {
        long total = 0;
        for (BarangMasuk bm : daftar) {
            if (bm.getStatus() == BarangMasuk.Status.DISETUJUI) {
                total += bm.totalNilai();
            }
        }
        return total;
    }

    private void simpanKeDisk() throws ValidasiException {
        store.simpanBarangMasuk(daftar);
    }
}
