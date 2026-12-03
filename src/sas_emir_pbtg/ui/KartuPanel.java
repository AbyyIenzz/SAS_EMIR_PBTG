package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.SesiKerja;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

public abstract class KartuPanel extends JPanel {

    protected final MainFrame frame;
    protected final KonteksAplikasi ctx;
    protected final SesiKerja sesi;

    protected KartuPanel(MainFrame frame, KonteksAplikasi ctx) {
        this.frame = frame;
        this.ctx = ctx;
        this.sesi = ctx.getSesi();
    }

    public abstract void onShow();

    protected void tampilkanError(ValidasiException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi gagal", JOptionPane.ERROR_MESSAGE);
    }
}
