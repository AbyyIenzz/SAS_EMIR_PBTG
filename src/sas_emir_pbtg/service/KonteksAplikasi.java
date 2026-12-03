package sas_emir_pbtg.service;

import sas_emir_pbtg.model.AntreanKirim;
import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.LayananServer;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.storage.JsonStore;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class KonteksAplikasi {

    private final JsonStore store;
    private final LayananAkses akses;
    private final LayananBarang barang;
    private final LayananServer server;
    private final AntreanKirim antrean;
    private final LayananShift shift;
    private final LayananTransaksi transaksi;
    private final LayananRetur retur;
    private final LayananPengadaan pengadaan;
    private final LayananKas kas;
    private final LayananStruk struk;
    private final LayananSinkronisasi sinkronisasi;
    private final SesiKerja sesi = new SesiKerja();

    public KonteksAplikasi() throws ValidasiException {
        this(Path.of("data"));
    }

    public KonteksAplikasi(Path folderData) throws ValidasiException {
        this.store = new JsonStore(folderData);

        List<Pengguna> pengguna = store.muatPengguna();
        if (pengguna.isEmpty()) {
            pengguna = new ArrayList<>();
            pengguna.add(new Pengguna("KSR-01", "Rina", Peran.KASIR, "12345"));
            pengguna.add(new Pengguna("ADM-01", "Admin Gudang", Peran.ADMIN_GUDANG, "12345"));
            pengguna.add(new Pengguna("PML-01", "Pak Budi", Peran.PEMILIK, "12345"));
            store.simpanPengguna(pengguna);
        }
        this.akses = new LayananAkses(pengguna);

        List<Barang> daftarBarang = store.muatBarang();
        if (daftarBarang.isEmpty()) {
            daftarBarang = new ArrayList<>();
            daftarBarang.add(new Barang("BR-001", "Beras 5 kg", 60000, 68000, 25, 5, false));
            daftarBarang.add(new Barang("MY-002", "Minyak 1 L", 15000, 18000, 30, 10, false));
            daftarBarang.add(new Barang("TH-003", "Teh Botol", 4000, 5000, 40, 10, false));
            store.simpanBarang(daftarBarang);
        }
        this.barang = new LayananBarang(store);

        this.server = new LayananServer();
        this.antrean = new AntreanKirim(store.muatAntrean());
        this.shift = new LayananShift(store);
        this.transaksi = new LayananTransaksi(store, barang, shift, antrean);
        this.retur = new LayananRetur(store, transaksi, barang);
        this.pengadaan = new LayananPengadaan(store, barang);
        this.kas = new LayananKas(store);
        this.struk = new LayananStruk();
        this.sinkronisasi = new LayananSinkronisasi(server, antrean, transaksi, store);
    }

    public JsonStore getStore() {
        return store;
    }

    public LayananAkses getAkses() {
        return akses;
    }

    public LayananBarang getBarang() {
        return barang;
    }

    public LayananServer getServer() {
        return server;
    }

    public AntreanKirim getAntrean() {
        return antrean;
    }

    public LayananShift getShift() {
        return shift;
    }

    public LayananTransaksi getTransaksi() {
        return transaksi;
    }

    public LayananRetur getRetur() {
        return retur;
    }

    public LayananPengadaan getPengadaan() {
        return pengadaan;
    }

    public LayananKas getKas() {
        return kas;
    }

    public LayananStruk getStruk() {
        return struk;
    }

    public LayananSinkronisasi getSinkronisasi() {
        return sinkronisasi;
    }

    public SesiKerja getSesi() {
        return sesi;
    }
}
