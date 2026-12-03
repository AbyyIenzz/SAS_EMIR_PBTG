package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Transaksi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class GeneratorNomorTransaksi {

    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.BASIC_ISO_DATE;

    private final List<Transaksi> daftarTransaksi;

    public GeneratorNomorTransaksi(List<Transaksi> daftarTransaksi) {
        this.daftarTransaksi = daftarTransaksi;
    }

    public String berikutnya(LocalDate tanggal) {
        String awalan = "TRX-" + tanggal.format(TANGGAL) + "-";
        int urutanTerbesar = 0;
        for (Transaksi t : daftarTransaksi) {
            String nomor = t.getNomor();
            if (nomor != null && nomor.startsWith(awalan)) {
                try {
                    urutanTerbesar = Math.max(urutanTerbesar,
                            Integer.parseInt(nomor.substring(awalan.length())));
                } catch (NumberFormatException diabaikan) {
                }
            }
        }
        return String.format(Locale.US, "%s%04d", awalan, urutanTerbesar + 1);
    }
}
