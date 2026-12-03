package sas_emir_pbtg.service;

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

public class LayananShift {

    private final JsonStore store;
    private final List<Shift> daftar;

    public LayananShift(JsonStore store) throws ValidasiException {
        this.store = store;
        this.daftar = new ArrayList<>(store.muatShift());
    }

    public List<Shift> semua() {
        return Collections.unmodifiableList(daftar);
    }

    public Shift buka(Pengguna kasir, long modalAwal) throws ValidasiException {
        LayananAkses.pastikan(kasir, Peran.KASIR, Peran.PEMILIK);
        if (shiftAktif(kasir) != null) {
            throw new ValidasiException("Kasir " + kasir.getNama()
                    + " masih memiliki shift terbuka. Tutup shift terlebih dahulu.");
        }
        Shift shift = new Shift(UUID.randomUUID().toString(), kasir, LocalDateTime.now(), modalAwal);
        daftar.add(shift);
        simpanKeDisk();
        return shift;
    }

    public Shift shiftAktif(Pengguna kasir) {
        if (kasir == null) {
            return null;
        }
        for (Shift s : daftar) {
            if (s.isTerbuka() && s.getKasirId().equals(kasir.getId())) {
                return s;
            }
        }
        return null;
    }

    public Shift tutup(Pengguna kasir, long uangFisik) throws ValidasiException {
        LayananAkses.pastikan(kasir, Peran.KASIR, Peran.PEMILIK);
        Shift shift = shiftAktif(kasir);
        if (shift == null) {
            throw new ValidasiException("Tidak ada shift terbuka untuk kasir " + kasir.getNama());
        }
        shift.tutup(uangFisik, LocalDateTime.now());
        simpanKeDisk();
        return shift;
    }

    public long totalDiharapkan(Shift shift) {
        if (shift == null) {
            return 0;
        }
        return shift.getModalAwal() + shift.getTotalPenjualanTunai();
    }

    public void catatPenjualanTunai(Shift shift, long nominal) throws ValidasiException {
        if (shift == null) {
            return;
        }
        for (Shift s : daftar) {
            if (s.getId().equals(shift.getId())) {
                s.tambahPenjualanTunai(nominal);
                simpanKeDisk();
                return;
            }
        }
    }

    private void simpanKeDisk() throws ValidasiException {
        store.simpanShift(daftar);
    }
}
