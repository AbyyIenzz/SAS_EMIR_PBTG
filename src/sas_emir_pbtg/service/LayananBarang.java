package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.storage.JsonStore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LayananBarang {

    private final JsonStore store;
    private final List<Barang> daftar;

    public LayananBarang(JsonStore store) throws ValidasiException {
        this.store = store;
        this.daftar = new ArrayList<>(store.muatBarang());
    }

    public List<Barang> semua() {
        return Collections.unmodifiableList(daftar);
    }

    public List<Barang> barangAktif() {
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : daftar) {
            if (b.isAktif()) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public Barang cari(String kode) throws ValidasiException {
        if (kode == null || kode.isBlank()) {
            throw new ValidasiException("Kode barang wajib diisi");
        }
        for (Barang b : daftar) {
            if (b.getKode().equalsIgnoreCase(kode.trim())) {
                if (!b.isAktif()) {
                    throw new ValidasiException("Barang " + b.getNama() + " sudah dinonaktifkan");
                }
                return b;
            }
        }
        throw new ValidasiException("Barang dengan kode " + kode + " tidak ditemukan");
    }

    public void simpan(Barang barang, Pengguna pengguna) throws ValidasiException {
        LayananAkses.pastikan(pengguna, Peran.ADMIN_GUDANG, Peran.PEMILIK);
        if (barang == null) {
            throw new ValidasiException("Data barang tidak boleh kosong");
        }
        boolean disetujuiPemilik = barang.isHargaKhususDisetujui()
                || pengguna.getPeran() == Peran.PEMILIK;
        if (barang.getHargaJual() < barang.getHargaBeli() && !disetujuiPemilik) {
            throw new ValidasiException("Harga jual di bawah harga beli hanya dapat disetujui pemilik");
        }
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getKode().equals(barang.getKode())) {
                daftar.set(i, barang);
                simpanKeDisk();
                return;
            }
        }
        daftar.add(barang);
        simpanKeDisk();
    }

    public void hapus(String kode, Pengguna pengguna) throws ValidasiException {
        LayananAkses.pastikan(pengguna, Peran.ADMIN_GUDANG, Peran.PEMILIK);
        Barang barang = cari(kode);
        daftar.remove(barang);
        simpanKeDisk();
    }

    public void simpanPerubahanStok() throws ValidasiException {
        simpanKeDisk();
    }

    public List<Barang> stokMenipis() {
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : daftar) {
            if (b.stokMenipis()) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public int jumlahStokMenipis() {
        return stokMenipis().size();
    }

    public int jumlahJenisBarang() {
        return daftar.size();
    }

    private void simpanKeDisk() throws ValidasiException {
        store.simpanBarang(daftar);
    }
}
