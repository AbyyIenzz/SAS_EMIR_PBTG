package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Dialog;
import java.awt.Window;
import java.io.File;

public class StrukDialog extends JDialog {

    private final KonteksAplikasi ctx;
    private final Transaksi transaksi;
    private final JTextArea area = new JTextArea(24, 38);

    public StrukDialog(Window induk, KonteksAplikasi ctx, Transaksi transaksi) {
        super(induk, "Pratinjau struk " + transaksi.getNomor(), Dialog.ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.transaksi = transaksi;

        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        try {
            area.setText(ctx.getStruk().keTeks(transaksi));
        } catch (ValidasiException e) {
            area.setText(e.getMessage());
        }
        area.setCaretPosition(0);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton tombolSimpan = new JButton("Simpan .txt");
        JButton tombolTutup = new JButton("Tutup");
        tombol.add(tombolSimpan);
        tombol.add(tombolTutup);
        tombolSimpan.addActionListener(e -> simpan());
        tombolTutup.addActionListener(e -> dispose());

        add(new JScrollPane(area), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(induk);
    }

    private void simpan() {
        JFileChooser pilih = new JFileChooser();
        pilih.setDialogTitle("Simpan struk");
        pilih.setSelectedFile(new File("struk-" + transaksi.getNomor() + ".txt"));
        if (pilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File berkas = pilih.getSelectedFile();
        if (!berkas.getName().toLowerCase().endsWith(".txt")) {
            berkas = new File(berkas.getAbsolutePath() + ".txt");
        }
        try {
            ctx.getStruk().cetak(transaksi, berkas.toPath());
            JOptionPane.showMessageDialog(this, "Struk tersimpan di:\n" + berkas.getAbsolutePath(),
                    "Struk tersimpan", JOptionPane.INFORMATION_MESSAGE);
        } catch (ValidasiException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal menyimpan struk",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
