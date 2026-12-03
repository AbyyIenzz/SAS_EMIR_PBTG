package sas_emir_pbtg.service;

import sas_emir_pbtg.model.AntreanKirim;
import sas_emir_pbtg.model.LayananServer;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.storage.JsonStore;

public class LayananSinkronisasi {

    public record HasilSinkronisasi(int terkirim, int duplikatDiabaikan) {
    }

    private final LayananServer server;
    private final AntreanKirim antrean;
    private final LayananTransaksi layananTransaksi;
    private final JsonStore store;

    public LayananSinkronisasi(LayananServer server, AntreanKirim antrean,
                               LayananTransaksi layananTransaksi, JsonStore store) {
        this.server = server;
        this.antrean = antrean;
        this.layananTransaksi = layananTransaksi;
        this.store = store;
    }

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

    public int jumlahMenunggu() {
        return antrean.getMenunggu().size();
    }
}
