package sas_emir_pbtg.model;

public class ValidasiException extends Exception {

    public ValidasiException(String pesan) {
        super(pesan);
    }

    public ValidasiException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
