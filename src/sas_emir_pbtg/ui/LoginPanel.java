package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

public class LoginPanel extends KartuPanel {

    private final JComboBox<Pengguna> komboPengguna = new JComboBox<>();
    private final JPasswordField kataSandi = new JPasswordField(18);

    public LoginPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel kotak = new JPanel();
        kotak.setLayout(new BoxLayout(kotak, BoxLayout.Y_AXIS));
        kotak.setBorder(BorderFactory.createEmptyBorder(80, 0, 0, 0));

        JLabel judul = new JLabel("POS Toko Sinar Mart", JLabel.CENTER);
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        judul.setAlignmentX(CENTER_ALIGNMENT);
        kotak.add(judul);
        kotak.add(new JLabel(" "));

        komboPengguna.setModel(new DefaultComboBoxModel<>(ctx.getAkses().semua().toArray(new Pengguna[0])));
        komboPengguna.setMaximumSize(new Dimension(320, 30));
        komboPengguna.setAlignmentX(CENTER_ALIGNMENT);
        kataSandi.setMaximumSize(new Dimension(320, 30));
        kataSandi.setAlignmentX(CENTER_ALIGNMENT);

        JPanel barisPengguna = new JPanel(new FlowLayout(FlowLayout.CENTER));
        barisPengguna.add(new JLabel("Pengguna"));
        barisPengguna.add(komboPengguna);
        JPanel barisSandi = new JPanel(new FlowLayout(FlowLayout.CENTER));
        barisSandi.add(new JLabel("Kata sandi"));
        barisSandi.add(kataSandi);
        kotak.add(barisPengguna);
        kotak.add(barisSandi);

        JLabel petunjuk = new JLabel("Demo: kata sandi untuk semua pengguna adalah 12345", JLabel.CENTER);
        petunjuk.setAlignmentX(CENTER_ALIGNMENT);
        kotak.add(petunjuk);
        kotak.add(new JLabel(" "));

        JButton tombolMasuk = new JButton("Masuk");
        tombolMasuk.setAlignmentX(CENTER_ALIGNMENT);
        tombolMasuk.addActionListener(e -> masuk());
        kotak.add(tombolMasuk);
        add(kotak, BorderLayout.CENTER);
    }

    private void masuk() {
        try {
            Pengguna dipilih = (Pengguna) komboPengguna.getSelectedItem();
            if (dipilih == null) {
                throw new ValidasiException("Pilih pengguna terlebih dahulu");
            }
            Pengguna pengguna = ctx.getAkses().autentikasi(
                    dipilih.getNama(), new String(kataSandi.getPassword()));
            ctx.getSesi().setPengguna(pengguna);
            frame.setelahLogin();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    @Override
    public void onShow() {
        kataSandi.setText("");
        frame.perbaruiStatus();
    }
}
