package sas_emir_pbtg.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AntreanKirim {

    private final List<Transaksi> daftar = new ArrayList<>();

    public AntreanKirim() {
    }

    public AntreanKirim(List<Transaksi> awal) {
        if (awal != null) {
            daftar.addAll(awal);
        }
    }

    public void masukkan(Transaksi transaksi) throws ValidasiException {
        if (transaksi == null || !transaksi.isLunas()) {
            throw new ValidasiException("Hanya transaksi lunas yang dapat masuk antrean kirim");
        }
        for (Transaksi t : daftar) {
            if (t.getIdUnik().equals(transaksi.getIdUnik())) {
                return;
            }
        }
        daftar.add(transaksi);
    }

    public List<Transaksi> semua() {
        return Collections.unmodifiableList(daftar);
    }

    public List<Transaksi> getMenunggu() {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftar) {
            if (t.getStatusKirim() == Transaksi.StatusKirim.MENUNGGU_KIRIM) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public boolean punyaMenunggu() {
        return !getMenunggu().isEmpty();
    }

    public void tandaiTerkirim(String idUnik) {
        for (Transaksi t : daftar) {
            if (t.getIdUnik().equals(idUnik)) {
                t.tandaiTerkirim();
            }
        }
    }

    public void tandaiMenunggu(String idUnik) {
        for (Transaksi t : daftar) {
            if (t.getIdUnik().equals(idUnik)) {
                t.tandaiMenungguKirim();
            }
        }
    }

    public void gantiDaftar(List<Transaksi> baru) {
        daftar.clear();
        if (baru != null) {
            daftar.addAll(baru);
        }
    }
}
