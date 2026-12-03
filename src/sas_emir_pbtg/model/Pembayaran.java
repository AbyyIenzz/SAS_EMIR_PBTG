package sas_emir_pbtg.model;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class Pembayaran {

    private final long jumlahDibayar;

    protected Pembayaran(long jumlahDibayar) {
        this.jumlahDibayar = jumlahDibayar;
    }

    public long getJumlahDibayar() {
        return jumlahDibayar;
    }

    public abstract void validasi(long total) throws ValidasiException;

    public abstract long kembalian(long total);

    public abstract String getNamaMetode();

    public abstract String getKodeMetode();

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("metode", getKodeMetode());
        data.put("jumlahDibayar", jumlahDibayar);
        return data;
    }

    public static Pembayaran dariMap(Map<String, Object> data) throws ValidasiException {
        String metode = String.valueOf(data.get("metode"));
        long jumlah = FormatUang.dariMap(data, "jumlahDibayar");
        if ("TUNAI".equals(metode)) {
            return new PembayaranTunai(jumlah);
        }
        if ("QRIS".equals(metode)) {
            return new PembayaranNonTunai(PembayaranNonTunai.Metode.QRIS, jumlah);
        }
        if ("TRANSFER".equals(metode)) {
            return new PembayaranNonTunai(PembayaranNonTunai.Metode.TRANSFER, jumlah);
        }
        throw new ValidasiException("Metode pembayaran tidak dikenal: " + metode);
    }
}
