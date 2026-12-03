package sas_emir_pbtg.service;

import sas_emir_pbtg.model.KasKeluar;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.Shift;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.storage.JsonStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class LayananKas {

    private final JsonStore store;
    private final List<KasKeluar> daftar;

    public LayananKas(JsonStore store) throws ValidasiException {
        this.store = store;
        this.daftar = new ArrayList<>(store.muatKasKeluar());
    }

    public List<KasKeluar> semua() {
        return Collections.unmodifiableList(daftar);
    }

    public List<KasKeluar> untukShift(String shiftId) {
        List<KasKeluar> hasil = new ArrayList<>();
        for (KasKeluar kas : daftar) {
            if (kas.getShiftId().equals(shiftId)) {
                hasil.add(kas);
            }
        }
        return hasil;
    }

    public KasKeluar ajukan(Shift shift, long nominal, String keterangan, Pengguna pengguna)
            throws ValidasiException {
        LayananAkses.pastikan(pengguna, Peran.KASIR, Peran.PEMILIK);
        if (shift == null || !shift.isTerbuka()) {
            throw new ValidasiException("Kas keluar hanya dapat dicatat pada shift yang terbuka");
        }
        KasKeluar kas = new KasKeluar(UUID.randomUUID().toString(), shift.getId(),
                keterangan, nominal, LocalDateTime.now(), pengguna);
        daftar.add(kas);
        simpanKeDisk();
        return kas;
    }

    public void setujui(KasKeluar kas, Pengguna pemilik) throws ValidasiException {
        LayananAkses.pastikan(pemilik, Peran.PEMILIK);
        if (kas == null) {
            throw new ValidasiException("Kas keluar tidak boleh kosong");
        }
        kas.setujui(pemilik);
        simpanKeDisk();
    }

    public void tolak(KasKeluar kas, Pengguna pemilik) throws ValidasiException {
        LayananAkses.pastikan(pemilik, Peran.PEMILIK);
        if (kas == null) {
            throw new ValidasiException("Kas keluar tidak boleh kosong");
        }
        kas.tolak(pemilik);
        simpanKeDisk();
    }

    public long totalDisetujui(String shiftId) {
        long total = 0;
        for (KasKeluar kas : daftar) {
            if (kas.getShiftId().equals(shiftId) && kas.getStatus() == KasKeluar.Status.DISETUJUI) {
                total += kas.getNominal();
            }
        }
        return total;
    }

    public long totalDiharapkan(Shift shift) {
        if (shift == null) {
            return 0;
        }
        return shift.getModalAwal() + shift.getTotalPenjualanTunai() - totalDisetujui(shift.getId());
    }

    public long selisih(Shift shift, long uangFisik) {
        return uangFisik - totalDiharapkan(shift);
    }

    private void simpanKeDisk() throws ValidasiException {
        store.simpanKasKeluar(daftar);
    }
}
