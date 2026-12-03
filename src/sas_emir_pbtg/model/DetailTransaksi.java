package sas_emir_pbtg.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class DetailTransaksi {

    private final String kodeBarang;
    private final String namaBarang;
    private final int jumlah;
    private final long hargaSatuan;
    private final long hargaBeliSatuan;

    public DetailTransaksi(Barang barang, int jumlah) throws ValidasiException {
        if (barang == null) {
            throw new ValidasiException("Barang tidak boleh kosong");
        }
        if (jumlah <= 0) {
            throw new ValidasiException("Jumlah barang harus positif");
        }
        this.kodeBarang = barang.getKode();
        this.namaBarang = barang.getNama();
        this.jumlah = jumlah;
        this.hargaSatuan = barang.getHargaJual();
        this.hargaBeliSatuan = barang.getHargaBeli();
    }

    private DetailTransaksi(String kodeBarang, String namaBarang, int jumlah,
                            long hargaSatuan, long hargaBeliSatuan) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.hargaBeliSatuan = hargaBeliSatuan;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }

    public long getHargaBeliSatuan() {
        return hargaBeliSatuan;
    }

    public long getSubtotal() {
        return hargaSatuan * jumlah;
    }

    public long getLaba() {
        return (hargaSatuan - hargaBeliSatuan) * jumlah;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kodeBarang", kodeBarang);
        data.put("namaBarang", namaBarang);
        data.put("jumlah", jumlah);
        data.put("hargaSatuan", hargaSatuan);
        data.put("hargaBeliSatuan", hargaBeliSatuan);
        return data;
    }

    public static DetailTransaksi fromMap(Map<String, Object> data) {
        return new DetailTransaksi(
                String.valueOf(data.get("kodeBarang")),
                String.valueOf(data.get("namaBarang")),
                FormatUang.dariMapInt(data, "jumlah"),
                FormatUang.dariMap(data, "hargaSatuan"),
                FormatUang.dariMap(data, "hargaBeliSatuan")
        );
    }
}
