package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.ValidasiException;

import java.util.Collections;
import java.util.List;

public class LayananAkses {

    private final List<Pengguna> daftarPengguna;

    public LayananAkses(List<Pengguna> daftarPengguna) {
        this.daftarPengguna = List.copyOf(daftarPengguna);
    }

    public List<Pengguna> semua() {
        return Collections.unmodifiableList(daftarPengguna);
    }

    public Pengguna autentikasi(String nama, String kataSandi) throws ValidasiException {
        if (nama == null || nama.isBlank()) {
            throw new ValidasiException("Pilih pengguna terlebih dahulu");
        }
        for (Pengguna p : daftarPengguna) {
            if (p.getNama().equals(nama)) {
                if (!p.cocokKataSandi(kataSandi == null ? "" : kataSandi)) {
                    throw new ValidasiException("Kata sandi salah");
                }
                return p;
            }
        }
        throw new ValidasiException("Pengguna tidak ditemukan");
    }

    public static void pastikan(Pengguna pengguna, Peran... peranDiizinkan) throws ValidasiException {
        if (pengguna == null) {
            throw new ValidasiException("Belum ada pengguna yang masuk");
        }
        if (!pengguna.memilikiPeran(peranDiizinkan)) {
            throw new ValidasiException("Akses ditolak untuk peran " + pengguna.getPeran());
        }
    }
}
