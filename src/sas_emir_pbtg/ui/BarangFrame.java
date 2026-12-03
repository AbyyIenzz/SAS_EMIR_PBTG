package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class BarangFrame extends LayarFrame {

    public BarangFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Barang & Stok - POS Toko Sinar Mart", ctx, navigasi, true);
        BarangPanel panel = new BarangPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
    }
}
