package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.LayananSinkronisasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.awt.Font;

public class StatusPanel extends JPanel {

    private final KonteksAplikasi ctx;
    private final MainFrame navigasi;
    private final JLabel labelStatus = new JLabel();
    private final JLabel labelAntrean = new JLabel();
    private final JButton tombolKoneksi = new JButton();
    private final JButton tombolSinkron = new JButton("Sinkronkan antrean");

    public StatusPanel(KonteksAplikasi ctx, MainFrame navigasi) {
        this.ctx = ctx;
        this.navigasi = navigasi;
        setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        setBorder(BorderFactory.createEtchedBorder());
        labelStatus.setFont(labelStatus.getFont().deriveFont(Font.BOLD));

        add(new JLabel("Status jaringan:"));
        add(labelStatus);
        add(tombolKoneksi);
        add(tombolSinkron);
        add(labelAntrean);

        tombolKoneksi.addActionListener(e -> {
            ctx.getServer().setOnline(!ctx.getServer().isOnline());
            navigasi.perbaruiStatus();
        });
        tombolSinkron.addActionListener(e -> {
            try {
                LayananSinkronisasi.HasilSinkronisasi hasil = ctx.getSinkronisasi().kirimSemua();
                JOptionPane.showMessageDialog(this,
                        "Terkirim: " + hasil.terkirim()
                                + "\nDuplikat diabaikan: " + hasil.duplikatDiabaikan(),
                        "Sinkronisasi", JOptionPane.INFORMATION_MESSAGE);
            } catch (ValidasiException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Sinkronisasi gagal", JOptionPane.ERROR_MESSAGE);
            }
            navigasi.perbaruiStatus();
        });
        navigasi.daftarkanStatusPanel(this);
        perbarui();
    }

    public void perbarui() {
        boolean online = ctx.getServer().isOnline();
        labelStatus.setText(online ? "Online" : "Offline");
        tombolKoneksi.setText(online ? "Putuskan koneksi" : "Sambungkan koneksi");
        labelAntrean.setText("Menunggu kirim: " + ctx.getSinkronisasi().jumlahMenunggu());
    }
}
