package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class RiwayatFrame extends LayarFrame {

    public RiwayatFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Riwayat Transaksi - POS Toko Sinar Mart", ctx, navigasi, true);
        RiwayatPanel panel = new RiwayatPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
    }
}
