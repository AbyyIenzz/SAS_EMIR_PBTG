package sas_emir_pbtg.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class DetailBarangMasuk {

    private final String kodeBarang;
    private final String namaBarang;
    private final long hargaBeli;
    private final int jumlahFaktur;
    private final int jumlahBaik;
    private final int jumlahRusak;

    public DetailBarangMasuk(Barang barang, int jumlahFaktur, int jumlahBaik, int jumlahRusak)
            throws ValidasiException {
        if (barang == null) {
            throw new ValidasiException("Barang tidak boleh kosong");
        }
        if (jumlahFaktur <= 0) {
            throw new ValidasiException("Jumlah faktur harus positif");
        }
        if (jumlahBaik < 0 || jumlahRusak < 0) {
            throw new ValidasiException("Jumlah baik dan rusak tidak boleh negatif");
        }
        if (jumlahBaik + jumlahRusak != jumlahFaktur) {
            throw new ValidasiException("Jumlah baik + rusak harus sama dengan jumlah faktur");
        }
        this.kodeBarang = barang.getKode();
        this.namaBarang = barang.getNama();
        this.hargaBeli = barang.getHargaBeli();
        this.jumlahFaktur = jumlahFaktur;
        this.jumlahBaik = jumlahBaik;
        this.jumlahRusak = jumlahRusak;
    }

    private DetailBarangMasuk(String kodeBarang, String namaBarang, long hargaBeli,
                              int jumlahFaktur, int jumlahBaik, int jumlahRusak) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.hargaBeli = hargaBeli;
        this.jumlahFaktur = jumlahFaktur;
        this.jumlahBaik = jumlahBaik;
        this.jumlahRusak = jumlahRusak;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public long getHargaBeli() {
        return hargaBeli;
    }

    public int getJumlahFaktur() {
        return jumlahFaktur;
    }

    public int getJumlahBaik() {
        return jumlahBaik;
    }

    public int getJumlahRusak() {
        return jumlahRusak;
    }

    public long getNilai() {
        return hargaBeli * jumlahBaik;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kodeBarang", kodeBarang);
        data.put("namaBarang", namaBarang);
        data.put("hargaBeli", hargaBeli);
        data.put("jumlahFaktur", jumlahFaktur);
        data.put("jumlahBaik", jumlahBaik);
        data.put("jumlahRusak", jumlahRusak);
        return data;
    }

    public static DetailBarangMasuk fromMap(Map<String, Object> data) {
        return new DetailBarangMasuk(
                String.valueOf(data.get("kodeBarang")),
                String.valueOf(data.get("namaBarang")),
                FormatUang.dariMap(data, "hargaBeli"),
                FormatUang.dariMapInt(data, "jumlahFaktur"),
                FormatUang.dariMapInt(data, "jumlahBaik"),
                FormatUang.dariMapInt(data, "jumlahRusak")
        );
    }
}
