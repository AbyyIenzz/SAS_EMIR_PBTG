package sas_emir_pbtg.service;

import sas_emir_pbtg.model.ValidasiException;

public final class Validasi {

    private Validasi() {
    }

    public static long uang(String teks, String namaField) throws ValidasiException {
        String bersih = bersihkan(teks, namaField);
        try {
            long nilai = Long.parseLong(bersih);
            if (nilai < 0) {
                throw new ValidasiException(namaField + " tidak boleh negatif");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new ValidasiException(namaField + " harus berupa angka");
        }
    }

    public static int jumlah(String teks, String namaField) throws ValidasiException {
        long nilai = uang(teks, namaField);
        if (nilai > Integer.MAX_VALUE) {
            throw new ValidasiException(namaField + " terlalu besar");
        }
        return (int) nilai;
    }

    public static String wajib(String teks, String namaField) throws ValidasiException {
        if (teks == null || teks.isBlank()) {
            throw new ValidasiException(namaField + " wajib diisi");
        }
        return teks.trim();
    }

    private static String bersihkan(String teks, String namaField) throws ValidasiException {
        if (teks == null || teks.isBlank()) {
            throw new ValidasiException(namaField + " wajib diisi");
        }
        String hasil = teks.trim().replaceAll("[^0-9-]", "");
        if (hasil.isEmpty() || hasil.equals("-") || hasil.indexOf('-') != hasil.lastIndexOf('-')) {
            throw new ValidasiException(namaField + " harus berupa angka");
        }
        return hasil;
    }
}
