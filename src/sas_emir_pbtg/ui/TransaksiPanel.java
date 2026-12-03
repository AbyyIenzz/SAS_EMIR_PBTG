package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.DetailTransaksi;
import sas_emir_pbtg.model.FormatUang;
import sas_emir_pbtg.model.Pembayaran;
import sas_emir_pbtg.model.PembayaranNonTunai;
import sas_emir_pbtg.model.PembayaranTunai;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.Validasi;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class TransaksiPanel extends KartuPanel {

    private final JTextField fieldKodeBarang = new JTextField(10);
    private final JTextField fieldJumlah = new JTextField("1", 6);
    private final JLabel labelInfoBarang = new JLabel("Pilih barang");
    private final DefaultTableModel modelBarang = modelTabel("Kode", "Nama", "Harga", "Stok");
    private final JTable tabelBarang = new JTable(modelBarang);
    private final DefaultTableModel modelKeranjang = modelTabel("Kode", "Nama", "Qty", "Harga", "Subtotal");
    private final JTable tabelKeranjang = new JTable(modelKeranjang);
    private final JLabel labelSubtotal = new JLabel("Rp 0");
    private final JLabel labelDiskon = new JLabel("Rp 0");
    private final JLabel labelTotal = new JLabel("Rp 0");
    private final JLabel labelKembalian = new JLabel("Rp 0");
    private final JComboBox<String> komboMetode = new JComboBox<>(
            new DefaultComboBoxModel<>(new String[]{"Tunai", "QRIS", "Transfer"}));
    private final JTextField fieldNominal = new JTextField(12);
    private Barang barangTerpilih;

    public TransaksiPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BorderLayout(8, 8));
        add(panelBarang(), BorderLayout.WEST);
        add(panelKeranjang(), BorderLayout.CENTER);
        add(panelPembayaran(), BorderLayout.EAST);

        tabelBarang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelBarang.getSelectedRow() >= 0) {
                int baris = tabelBarang.getSelectedRow();
                fieldKodeBarang.setText(String.valueOf(modelBarang.getValueAt(baris, 0)));
                pilihBarang();
            }
        });
        fieldNominal.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }
        });
    }

    private JPanel panelBarang() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Daftar barang"));
        panel.setPreferredSize(new Dimension(330, 0));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Kode"), c);
        c.gridx = 1;
        form.add(fieldKodeBarang, c);
        JButton tombolCari = new JButton("Cari");
        c.gridx = 2;
        form.add(tombolCari, c);
        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Jumlah"), c);
        c.gridx = 1;
        form.add(fieldJumlah, c);
        JButton tombolTambah = new JButton("Tambah");
        c.gridx = 2;
        form.add(tombolTambah, c);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 3;
        form.add(labelInfoBarang, c);
        c.gridy = 3;
        JButton tombolBatal = new JButton("Batalkan satu barang");
        form.add(tombolBatal, c);

        tombolCari.addActionListener(e -> pilihBarang());
        tombolTambah.addActionListener(e -> tambahKeKeranjang());
        tombolBatal.addActionListener(e -> batalSatuItem());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelKeranjang() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Keranjang"));
        panel.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);

        JPanel ringkasan = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.EAST;
        c.gridx = 0;
        c.gridy = 0;
        ringkasan.add(new JLabel("Subtotal"), c);
        c.gridx = 1;
        ringkasan.add(labelSubtotal, c);
        c.gridy = 1;
        c.gridx = 0;
        ringkasan.add(new JLabel("Diskon 5%"), c);
        c.gridx = 1;
        ringkasan.add(labelDiskon, c);
        c.gridy = 2;
        c.gridx = 0;
        JLabel labelTotalJudul = new JLabel("TOTAL");
        labelTotalJudul.setFont(labelTotalJudul.getFont().deriveFont(Font.BOLD, 16f));
        ringkasan.add(labelTotalJudul, c);
        c.gridx = 1;
        labelTotal.setFont(labelTotal.getFont().deriveFont(Font.BOLD, 16f));
        ringkasan.add(labelTotal, c);
        panel.add(ringkasan, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel panelPembayaran() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Pembayaran"));
        panel.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        panel.add(new JLabel("Metode"), c);
        c.gridx = 1;
        panel.add(komboMetode, c);
        c.gridx = 0;
        c.gridy = 1;
        panel.add(new JLabel("Nominal"), c);
        c.gridx = 1;
        panel.add(fieldNominal, c);
        c.gridx = 0;
        c.gridy = 2;
        panel.add(new JLabel("Kembalian"), c);
        c.gridx = 1;
        panel.add(labelKembalian, c);

        JButton tombolBayar = new JButton("Bayar & cetak struk");
        JButton tombolBaru = new JButton("Transaksi baru");
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(tombolBayar, c);
        c.gridy = 4;
        panel.add(tombolBaru, c);

        tombolBayar.addActionListener(e -> bayar());
        tombolBaru.addActionListener(e -> transaksiBaru());
        return panel;
    }

    private static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    private void pilihBarang() {
        try {
            barangTerpilih = ctx.getBarang().cari(fieldKodeBarang.getText());
            labelInfoBarang.setText("<html>" + barangTerpilih.getNama() + "<br>"
                    + FormatUang.rupiah(barangTerpilih.getHargaJual())
                    + " / stok " + barangTerpilih.getStok() + "</html>");
        } catch (ValidasiException e) {
            barangTerpilih = null;
            tampilkanError(e);
        }
    }

    private void tambahKeKeranjang() {
        Transaksi t = sesi.getTransaksi();
        if (t == null) {
            tampilkanError(new ValidasiException("Transaksi belum siap. Buka shift terlebih dahulu."));
            return;
        }
        try {
            if (barangTerpilih == null) {
                pilihBarang();
            }
            int jumlah = Validasi.jumlah(fieldJumlah.getText(), "Jumlah");
            ctx.getTransaksi().tambahItem(t, barangTerpilih, jumlah);
            fieldJumlah.setText("1");
            perbaruiTampilan();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void batalSatuItem() {
        Transaksi t = sesi.getTransaksi();
        int baris = tabelKeranjang.getSelectedRow();
        if (t == null || baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang di keranjang terlebih dahulu.",
                    "Batalkan barang", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String kode = String.valueOf(modelKeranjang.getValueAt(baris, 0));
            ctx.getTransaksi().batalItem(t, kode);
            perbaruiTampilan();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void bayar() {
        Transaksi t = sesi.getTransaksi();
        if (t == null || t.isLunas()) {
            JOptionPane.showMessageDialog(this, "Tidak ada transaksi yang siap dibayar.",
                    "Pembayaran", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Pembayaran pembayaran = buatPembayaran();
            ctx.getTransaksi().bayar(t, pembayaran, sesi.getPengguna());
            perbaruiRingkasan();
            StrukDialog dialog = new StrukDialog(SwingUtilities.getWindowAncestor(this), ctx, t);
            dialog.setVisible(true);
            sesi.setTransaksi(null);
            onShow();
            frame.perbaruiStatus();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void transaksiBaru() {
        Transaksi t = sesi.getTransaksi();
        try {
            if (t != null && !t.isLunas() && !t.getItems().isEmpty()) {
                int jawab = JOptionPane.showConfirmDialog(this,
                        "Batalkan transaksi " + t.getNomor() + " dan kembalikan stok?",
                        "Transaksi baru", JOptionPane.YES_NO_OPTION);
                if (jawab != JOptionPane.YES_OPTION) {
                    return;
                }
                ctx.getTransaksi().batalkan(t, sesi.getPengguna());
            }
            sesi.setTransaksi(null);
            onShow();
            frame.perbaruiStatus();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private Pembayaran buatPembayaran() throws ValidasiException {
        long nominal = Validasi.uang(fieldNominal.getText(), "Nominal pembayaran");
        String metode = String.valueOf(komboMetode.getSelectedItem());
        if ("Tunai".equals(metode)) {
            return new PembayaranTunai(nominal);
        }
        if ("QRIS".equals(metode)) {
            return new PembayaranNonTunai(PembayaranNonTunai.Metode.QRIS, nominal);
        }
        return new PembayaranNonTunai(PembayaranNonTunai.Metode.TRANSFER, nominal);
    }

    private void perbaruiKembalian() {
        Transaksi t = sesi.getTransaksi();
        if (t == null) {
            return;
        }
        try {
            labelKembalian.setText("Rp " + FormatUang.rupiah(t.hitungKembalian(buatPembayaran())));
        } catch (ValidasiException e) {
            labelKembalian.setText("Rp 0");
        }
    }

    private void perbaruiTampilan() {
        muatBarang();
        perbaruiKeranjang();
        perbaruiRingkasan();
        perbaruiKembalian();
    }

    private void muatBarang() {
        modelBarang.setRowCount(0);
        for (Barang b : ctx.getBarang().barangAktif()) {
            modelBarang.addRow(new Object[]{b.getKode(), b.getNama(),
                    FormatUang.rupiah(b.getHargaJual()), b.getStok()});
        }
    }

    private void perbaruiKeranjang() {
        modelKeranjang.setRowCount(0);
        Transaksi t = sesi.getTransaksi();
        if (t == null) {
            return;
        }
        for (DetailTransaksi item : t.getItems()) {
            modelKeranjang.addRow(new Object[]{item.getKodeBarang(), item.getNamaBarang(),
                    item.getJumlah(), FormatUang.rupiah(item.getHargaSatuan()),
                    FormatUang.rupiah(item.getSubtotal())});
        }
    }

    private void perbaruiRingkasan() {
        Transaksi t = sesi.getTransaksi();
        if (t == null) {
            labelSubtotal.setText("Rp 0");
            labelDiskon.setText("Rp 0");
            labelTotal.setText("Rp 0");
            return;
        }
        long diskon = t.hitungDiskon() + t.getDiskonPemilik();
        labelSubtotal.setText("Rp " + FormatUang.rupiah(t.hitungSubtotal()));
        labelDiskon.setText(diskon == 0 ? "Rp 0" : "Rp -" + FormatUang.rupiah(diskon));
        labelTotal.setText("Rp " + FormatUang.rupiah(t.hitungTotal()));
    }

    @Override
    public void onShow() {
        try {
            if (sesi.getTransaksi() == null || sesi.getTransaksi().isLunas()) {
                sesi.setTransaksi(ctx.getTransaksi().buat(sesi.getPengguna()));
            }
            fieldNominal.setText("");
            labelInfoBarang.setText("Pilih barang");
            barangTerpilih = null;
            perbaruiTampilan();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }
}
