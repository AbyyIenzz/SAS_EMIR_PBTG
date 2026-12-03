package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

public class LoginFrame extends LayarFrame {

    public LoginFrame(KonteksAplikasi ctx, MainFrame navigasi) {
        super("Login - POS Toko Sinar Mart", ctx, navigasi, false);
        LoginPanel panel = new LoginPanel(navigasi, ctx);
        pasang(panel);
        panel.onShow();
        setSize(560, 440);
    }
}
