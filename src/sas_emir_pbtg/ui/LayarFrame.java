package sas_emir_pbtg.ui;

import sas_emir_pbtg.service.KonteksAplikasi;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;

public abstract class LayarFrame extends JFrame {

    protected final KonteksAplikasi ctx;
    protected final MainFrame navigasi;

    protected LayarFrame(String judul, KonteksAplikasi ctx, MainFrame navigasi, boolean denganMenu) {
        super(judul);
        this.ctx = ctx;
        this.navigasi = navigasi;
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(navigasi.panelStatus(), BorderLayout.NORTH);
        if (denganMenu) {
            atas.add(new MenuPanel(navigasi, ctx), BorderLayout.SOUTH);
        }
        add(atas, BorderLayout.NORTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setLocationRelativeTo(null);
    }

    protected void pasang(JPanel panel) {
        add(panel, BorderLayout.CENTER);
    }
}
