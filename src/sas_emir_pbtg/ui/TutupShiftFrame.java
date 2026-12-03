package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class TutupShiftFrame extends LayarFrame {

    public TutupShiftFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Tutup Shift - POS Toko Sinar Mart", ctx, navigasi, false);
        TutupShiftPanel panel = new TutupShiftPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
        setSize(620, 560);
    }
}
