package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class PengadaanFrame extends LayarFrame {

    public PengadaanFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Pengadaan & Barang Masuk - POS Toko Sinar Mart", ctx, navigasi, true);
        PengadaanPanel panel = new PengadaanPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
    }
}
