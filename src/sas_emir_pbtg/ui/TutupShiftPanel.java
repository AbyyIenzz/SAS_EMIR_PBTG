package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.FormatUang;
import sas_emir_pbtg.model.KasKeluar;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.Shift;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.LayananTransaksi;
import sas_emir_pbtg.service.Validasi;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;

public class TutupShiftPanel extends KartuPanel {

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final JLabel labelModal = new JLabel("Rp 0");
    private final JLabel labelTunai = new JLabel("Rp 0");
    private final JLabel labelQris = new JLabel("Rp 0");
    private final JLabel labelTransfer = new JLabel("Rp 0");
    private final JLabel labelJumlahTransaksi = new JLabel("0");
    private final JLabel labelKasKeluar = new JLabel("Rp 0");
    private final JLabel labelDiharapkan = new JLabel("Rp 0");
    private final JLabel labelSelisih = new JLabel("Rp 0");
    private final JTextField fieldFisik = new JTextField("0", 14);

    private final JTextField fieldKasNominal = new JTextField("0", 8);
    private final JTextField fieldKasKeterangan = new JTextField(18);
    private final DefaultTableModel modelKas = new DefaultTableModel(
            new String[]{"Waktu", "Keterangan", "Nominal", "Status", "Disetujui"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabelKas = new JTable(modelKas);
    private final JButton tombolSetujuiKas = new JButton("Setujui kas keluar");
    private final JButton tombolTolakKas = new JButton("Tolak kas keluar");

    public TutupShiftPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel kotak = new JPanel(new GridBagLayout());
        kotak.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        int baris = 0;

        JLabel judul = new JLabel("Tutup Kasir / Shift", JLabel.CENTER);
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        c.gridx = 0;
        c.gridy = baris++;
        c.gridwidth = 2;
        kotak.add(judul, c);
        c.gridwidth = 1;

        baris = tambahBaris(kotak, c, baris, "Modal awal", labelModal);
        baris = tambahBaris(kotak, c, baris, "Penjualan tunai", labelTunai);
        baris = tambahBaris(kotak, c, baris, "Penjualan QRIS", labelQris);
        baris = tambahBaris(kotak, c, baris, "Penjualan transfer", labelTransfer);
        baris = tambahBaris(kotak, c, baris, "Jumlah transaksi", labelJumlahTransaksi);
        baris = tambahBaris(kotak, c, baris, "Kas keluar disetujui", labelKasKeluar);
        baris = tambahBaris(kotak, c, baris, "Uang seharusnya (modal + tunai - kas keluar)", labelDiharapkan);

        c.gridx = 0;
        c.gridy = baris++;
        kotak.add(new JLabel("Uang fisik di laci (Rp)"), c);
        c.gridx = 1;
        fieldFisik.setMaximumSize(new Dimension(220, 30));
        kotak.add(fieldFisik, c);

        baris = tambahBaris(kotak, c, baris, "Selisih", labelSelisih);
        labelSelisih.setFont(labelSelisih.getFont().deriveFont(Font.BOLD, 14f));

        JButton tombolTutup = new JButton("Tutup & kunci shift");
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 2;
        kotak.add(tombolTutup, c);

        fieldFisik.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiSelisih();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiSelisih();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiSelisih();
            }
        });
        tombolTutup.addActionListener(e -> tutupShift());
        add(kotak);

        JPanel kas = new JPanel(new GridBagLayout());
        kas.setBorder(BorderFactory.createTitledBorder("Pengambilan uang laci / kas keluar (wajib persetujuan pemilik)"));
        GridBagConstraints k = new GridBagConstraints();
        k.insets = new Insets(3, 6, 3, 6);
        k.anchor = GridBagConstraints.WEST;
        k.gridx = 0;
        k.gridy = 0;
        kas.add(new JLabel("Nominal"), k);
        k.gridx = 1;
        kas.add(fieldKasNominal, k);
        k.gridx = 2;
        kas.add(new JLabel("Keterangan"), k);
        k.gridx = 3;
        kas.add(fieldKasKeterangan, k);
        k.gridx = 4;
        JButton tombolAjukanKas = new JButton("Ajukan");
        tombolAjukanKas.addActionListener(e -> ajukanKas());
        kas.add(tombolAjukanKas, k);

        k.gridx = 0;
        k.gridy = 1;
        k.gridwidth = 2;
        kas.add(tombolSetujuiKas, k);
        k.gridx = 2;
        kas.add(tombolTolakKas, k);
        tombolSetujuiKas.addActionListener(e -> setujuiKas());
        tombolTolakKas.addActionListener(e -> tolakKas());

        k.gridx = 0;
        k.gridy = 2;
        k.gridwidth = 5;
        k.fill = GridBagConstraints.BOTH;
        k.weightx = 1;
        kas.add(new JScrollPane(tabelKas), k);
        tabelKas.setPreferredScrollableViewportSize(new Dimension(800, 110));
        add(kas);
    }

    private int tambahBaris(JPanel panel, GridBagConstraints c, int baris, String label, JLabel nilai) {
        c.gridx = 0;
        c.gridy = baris;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        panel.add(nilai, c);
        return baris + 1;
    }

    private void perbaruiSelisih() {
        Shift shift = sesi.getShift();
        if (shift == null) {
            return;
        }
        try {
            long fisik = Validasi.uang(fieldFisik.getText(), "Uang fisik laci");
            labelSelisih.setText("Rp " + FormatUang.rupiah(ctx.getKas().selisih(shift, fisik)));
        } catch (ValidasiException e) {
            labelSelisih.setText("Rp 0");
        }
    }

    private void ajukanKas() {
        Shift shift = sesi.getShift();
        if (shift == null) {
            return;
        }
        try {
            long nominal = Validasi.uang(fieldKasNominal.getText(), "Nominal kas keluar");
            String keterangan = Validasi.wajib(fieldKasKeterangan.getText(), "Keterangan");
            ctx.getKas().ajukan(shift, nominal, keterangan, sesi.getPengguna());
            fieldKasNominal.setText("0");
            fieldKasKeterangan.setText("");
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void setujuiKas() {
        KasKeluar kas = kasTerpilih();
        if (kas == null) {
            return;
        }
        try {
            ctx.getKas().setujui(kas, sesi.getPengguna());
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void tolakKas() {
        KasKeluar kas = kasTerpilih();
        if (kas == null) {
            return;
        }
        try {
            ctx.getKas().tolak(kas, sesi.getPengguna());
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private KasKeluar kasTerpilih() {
        Shift shift = sesi.getShift();
        if (shift == null) {
            return null;
        }
        int baris = tabelKas.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data kas keluar pada tabel.",
                    "Kas keluar", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return ctx.getKas().untukShift(shift.getId()).get(baris);
    }

    private void tutupShift() {
        try {
            long fisik = Validasi.uang(fieldFisik.getText(), "Uang fisik laci");
            Shift shift = ctx.getShift().tutup(sesi.getPengguna(), fisik);
            JOptionPane.showMessageDialog(this,
                    "Shift berhasil dikunci.\nSelisih kas: Rp "
                            + FormatUang.rupiah(ctx.getKas().selisih(shift, fisik)),
                    "Tutup shift", JOptionPane.INFORMATION_MESSAGE);
            sesi.setShift(null);
            frame.keluar();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    @Override
    public void onShow() {
        Shift shift = sesi.getShift();
        if (shift == null) {
            shift = ctx.getShift().shiftAktif(sesi.getPengguna());
            sesi.setShift(shift);
        }
        if (shift == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada shift terbuka.",
                    "Tutup shift", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LayananTransaksi.RingkasanShift ringkasan = ctx.getTransaksi().ringkasanShift(shift.getId());
        labelModal.setText("Rp " + FormatUang.rupiah(shift.getModalAwal()));
        labelTunai.setText("Rp " + FormatUang.rupiah(ringkasan.tunai()));
        labelQris.setText("Rp " + FormatUang.rupiah(ringkasan.qris()));
        labelTransfer.setText("Rp " + FormatUang.rupiah(ringkasan.transfer()));
        labelJumlahTransaksi.setText(String.valueOf(ringkasan.jumlahTransaksi()));
        labelKasKeluar.setText("Rp " + FormatUang.rupiah(ctx.getKas().totalDisetujui(shift.getId())));
        labelDiharapkan.setText("Rp " + FormatUang.rupiah(ctx.getKas().totalDiharapkan(shift)));
        fieldFisik.setText("0");

        modelKas.setRowCount(0);
        for (KasKeluar kas : ctx.getKas().untukShift(shift.getId())) {
            modelKas.addRow(new Object[]{
                    kas.getWaktu().format(FORMAT_WAKTU), kas.getKeterangan(),
                    FormatUang.rupiah(kas.getNominal()), statusTeks(kas.getStatus()),
                    kas.getDisetujuiOleh() == null ? "-" : kas.getDisetujuiOleh()
            });
        }
        boolean pemilik = sesi.getPengguna() != null && sesi.getPengguna().getPeran() == Peran.PEMILIK;
        tombolSetujuiKas.setEnabled(pemilik && shift.isTerbuka());
        tombolTolakKas.setEnabled(pemilik && shift.isTerbuka());
        perbaruiSelisih();
    }

    private String statusTeks(KasKeluar.Status status) {
        return switch (status) {
            case MENUNGGU_PERSETUJUAN -> "Menunggu persetujuan";
            case DISETUJUI -> "Disetujui";
            case DITOLAK -> "Ditolak";
        };
    }
}
