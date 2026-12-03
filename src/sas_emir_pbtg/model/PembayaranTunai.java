package sas_emir_pbtg.model;

public class PembayaranTunai extends Pembayaran {

    public PembayaranTunai(long jumlahDibayar) {
        super(jumlahDibayar);
    }

    @Override
    public void validasi(long total) throws ValidasiException {
        if (getJumlahDibayar() < total) {
            throw new ValidasiException("Pembayaran tunai kurang. Total " + FormatUang.rupiah(total)
                    + ", dibayar " + FormatUang.rupiah(getJumlahDibayar()));
        }
    }

    @Override
    public long kembalian(long total) {
        return getJumlahDibayar() - total;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String getKodeMetode() {
        return "TUNAI";
    }
}
