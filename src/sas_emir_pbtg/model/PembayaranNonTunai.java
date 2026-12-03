package sas_emir_pbtg.model;

public class PembayaranNonTunai extends Pembayaran {

    public enum Metode {
        QRIS,
        TRANSFER
    }

    private final Metode metode;

    public PembayaranNonTunai(Metode metode, long jumlahDibayar) throws ValidasiException {
        super(jumlahDibayar);
        if (metode == null) {
            throw new ValidasiException("Metode pembayaran wajib dipilih");
        }
        this.metode = metode;
    }

    public Metode getMetode() {
        return metode;
    }

    @Override
    public void validasi(long total) throws ValidasiException {
        if (getJumlahDibayar() != total) {
            throw new ValidasiException("Nominal " + getNamaMetode() + " harus sama persis dengan total "
                    + FormatUang.rupiah(total));
        }
    }

    @Override
    public long kembalian(long total) {
        return 0;
    }

    @Override
    public String getNamaMetode() {
        return metode == Metode.QRIS ? "QRIS" : "Transfer";
    }

    @Override
    public String getKodeMetode() {
        return metode.name();
    }
}
