package sas_emir_pbtg.model;

import java.util.Locale;
import java.util.Map;

public class Pengguna {

    private final String id;
    private final String nama;
    private final Peran peran;
    private final String kataSandi;

    public Pengguna(String id, String nama, Peran peran, String kataSandi) {
        this.id = id;
        this.nama = nama;
        this.peran = peran;
        this.kataSandi = kataSandi;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public Peran getPeran() {
        return peran;
    }

    public boolean cocokKataSandi(String sandi) {
        return kataSandi.equals(sandi);
    }

    public boolean memilikiPeran(Peran... daftar) {
        for (Peran p : daftar) {
            if (p == peran) {
                return true;
            }
        }
        return false;
    }

    public Map<String, Object> toMap() {
        return Map.of(
                "id", id,
                "nama", nama,
                "peran", peran.name(),
                "kataSandi", kataSandi
        );
    }

    public static Pengguna fromMap(Map<String, Object> data) {
        return new Pengguna(
                String.valueOf(data.get("id")),
                String.valueOf(data.get("nama")),
                Peran.valueOf(String.valueOf(data.get("peran"))),
                String.valueOf(data.get("kataSandi"))
        );
    }

    @Override
    public String toString() {
        return nama + " (" + peran.name().replace('_', ' ') + ")";
    }
}
