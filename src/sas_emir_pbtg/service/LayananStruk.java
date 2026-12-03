package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Struk;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class LayananStruk {

    public String keTeks(Transaksi transaksi) throws ValidasiException {
        return Struk.dari(transaksi).keTeks();
    }

    public void cetak(Transaksi transaksi, Path berkas) throws ValidasiException {
        if (transaksi.isSudahDicetak()) {
            throw new ValidasiException("Struk transaksi " + transaksi.getNomor() + " sudah dicetak sebelumnya");
        }
        String teks = keTeks(transaksi);
        try {
            Files.writeString(berkas, teks, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ValidasiException("Gagal menyimpan struk: " + e.getMessage(), e);
        }
        transaksi.tandaiDicetak();
    }
}
