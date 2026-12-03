package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class ShiftFrame extends LayarFrame {

    public ShiftFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Buka Shift - POS Toko Sinar Mart", ctx, navigasi, false);
        ShiftPanel panel = new ShiftPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
        setSize(560, 440);
    }
}
