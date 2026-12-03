package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class LaporanFrame extends LayarFrame {

    public LaporanFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Laporan - POS Toko Sinar Mart", ctx, navigasi, true);
        LaporanPanel panel = new LaporanPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
    }
}
