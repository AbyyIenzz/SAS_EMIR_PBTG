package sas_emir_pbtg.model;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Struk {

    public static final String GARIS = "-".repeat(34);
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Transaksi transaksi;

    private Struk(Transaksi transaksi) {
        this.transaksi = transaksi;
    }

    public static Struk dari(Transaksi transaksi) throws ValidasiException {
        if (transaksi == null || !transaksi.isLunas()) {
            throw new ValidasiException("Struk hanya dapat dibuat dari transaksi yang sudah lunas");
        }
        return new Struk(transaksi);
    }

    public String keTeks() {
        StringBuilder s = new StringBuilder();
        s.append("        TOKO SINAR MART\n");
        s.append("   Jl. Mawar No. 12, Kota Contoh\n");
        s.append(GARIS).append('\n');
        s.append(String.format(Locale.US, "No   : %s\n", transaksi.getNomor()));
        s.append(String.format(Locale.US, "Tgl  : %s\n", transaksi.getWaktu().format(FORMAT_TANGGAL)));
        s.append(String.format(Locale.US, "Kasir: %s\n", transaksi.getKasirNama()));
        s.append(GARIS).append('\n');
        for (DetailTransaksi item : transaksi.getItems()) {
            s.append(String.format(Locale.US, "%-16s%d x %6s  %6s\n",
                    item.getNamaBarang(),
                    item.getJumlah(),
                    FormatUang.rupiah(item.getHargaSatuan()),
                    FormatUang.rupiah(item.getSubtotal())));
        }
        s.append(GARIS).append('\n');
        s.append(baris("Subtotal", transaksi.hitungSubtotal())).append('\n');
        s.append(baris("Diskon 5%", -(transaksi.hitungDiskon() + transaksi.getDiskonPemilik()))).append('\n');
        s.append(baris("TOTAL", transaksi.hitungTotal())).append('\n');
        s.append(baris(transaksi.getPembayaran().getNamaMetode(), transaksi.getPembayaran().getJumlahDibayar())).append('\n');
        s.append(baris("Kembali", transaksi.getPembayaran().kembalian(transaksi.hitungTotal()))).append('\n');
        s.append(GARIS).append('\n');
        s.append("  Terima kasih, selamat belanja\n");
        return s.toString();
    }

    private static String baris(String label, long nilai) {
        return String.format(Locale.US, "%-27s%7s", label, FormatUang.rupiah(nilai));
    }
}
