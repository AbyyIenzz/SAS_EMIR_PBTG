package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class TransaksiFrame extends LayarFrame {

    public TransaksiFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Transaksi - POS Toko Sinar Mart", ctx, navigasi, true);
        TransaksiPanel panel = new TransaksiPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
    }
}
