package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class ReturFrame extends LayarFrame {

    public ReturFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Retur Barang - POS Toko Sinar Mart", ctx, navigasi, true);
        ReturPanel panel = new ReturPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
    }
}
