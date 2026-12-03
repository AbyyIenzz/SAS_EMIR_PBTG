package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Shift;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.Validasi;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

public class ShiftPanel extends KartuPanel {

    private final JLabel labelKasir = new JLabel();
    private final JTextField fieldModal = new JTextField("0", 14);

    public ShiftPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel kotak = new JPanel();
        kotak.setLayout(new BoxLayout(kotak, BoxLayout.Y_AXIS));
        kotak.setBorder(BorderFactory.createEmptyBorder(60, 0, 0, 0));

        JLabel judul = new JLabel("Buka Shift Kasir", JLabel.CENTER);
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        judul.setAlignmentX(CENTER_ALIGNMENT);
        kotak.add(judul);
        kotak.add(new JLabel(" "));

        labelKasir.setAlignmentX(CENTER_ALIGNMENT);
        kotak.add(labelKasir);
        kotak.add(new JLabel(" "));

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.CENTER));
        baris.add(new JLabel("Modal awal laci (Rp)"));
        fieldModal.setMaximumSize(new Dimension(220, 30));
        baris.add(fieldModal);
        kotak.add(baris);

        JButton tombolBuka = new JButton("Buka Shift");
        tombolBuka.setAlignmentX(CENTER_ALIGNMENT);
        tombolBuka.addActionListener(e -> bukaShift());
        kotak.add(tombolBuka);
        add(kotak);
    }

    private void bukaShift() {
        try {
            long modal = Validasi.uang(fieldModal.getText(), "Modal awal");
            Shift shift = ctx.getShift().buka(sesi.getPengguna(), modal);
            sesi.setShift(shift);
            JOptionPane.showMessageDialog(this, "Shift " + shift.getId() + " berhasil dibuka.",
                    "Shift dibuka", JOptionPane.INFORMATION_MESSAGE);
            frame.tampilkan(MainFrame.TRANSAKSI);
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    @Override
    public void onShow() {
        labelKasir.setText(sesi.getPengguna() == null ? "Belum login" : "Kasir: " + sesi.getPengguna().getNama());
    }
}
