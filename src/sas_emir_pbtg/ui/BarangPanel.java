package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.FormatUang;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.Validasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class BarangPanel extends KartuPanel {

    private final JTextField fieldKode = new JTextField(12);
    private final JTextField fieldNama = new JTextField(14);
    private final JTextField fieldKategori = new JTextField("Umum", 12);
    private final JTextField fieldSatuan = new JTextField("pcs", 8);
    private final JTextField fieldBeli = new JTextField("0", 10);
    private final JTextField fieldJual = new JTextField("0", 10);
    private final JTextField fieldStok = new JTextField("0", 8);
    private final JTextField fieldMinimum = new JTextField("0", 8);
    private final JCheckBox cekDisetujui = new JCheckBox("Harga di bawah harga beli disetujui pemilik");
    private final JCheckBox cekAktif = new JCheckBox("Aktif", true);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Kategori", "Satuan", "Beli", "Jual", "Stok", "Min", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public BarangPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data barang"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        int baris = 0;
        tambahBaris(form, c, baris++, "Kode", fieldKode);
        tambahBaris(form, c, baris++, "Nama", fieldNama);
        tambahBaris(form, c, baris++, "Kategori", fieldKategori);
        tambahBaris(form, c, baris++, "Satuan", fieldSatuan);
        tambahBaris(form, c, baris++, "Harga beli", fieldBeli);
        tambahBaris(form, c, baris++, "Harga jual", fieldJual);
        tambahBaris(form, c, baris++, "Stok", fieldStok);
        tambahBaris(form, c, baris++, "Stok minimum", fieldMinimum);
        c.gridx = 0;
        c.gridy = baris++;
        c.gridwidth = 2;
        form.add(cekDisetujui, c);
        c.gridy = baris++;
        form.add(cekAktif, c);
        JButton tombolSimpan = new JButton("Simpan barang");
        c.gridy = baris++;
        form.add(tombolSimpan, c);

        tombolSimpan.addActionListener(e -> simpan());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                isiFormDariTabel(tabel.getSelectedRow());
            }
        });

        add(form, BorderLayout.WEST);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBorder(BorderFactory.createTitledBorder("Daftar barang"));
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(kanan, BorderLayout.CENTER);
    }

    private void tambahBaris(JPanel panel, GridBagConstraints c, int baris, String label, JTextField field) {
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 1;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        panel.add(field, c);
    }

    private void simpan() {
        try {
            Barang barang = new Barang(
                    Validasi.wajib(fieldKode.getText(), "Kode barang"),
                    Validasi.wajib(fieldNama.getText(), "Nama barang"),
                    Validasi.uang(fieldBeli.getText(), "Harga beli"),
                    Validasi.uang(fieldJual.getText(), "Harga jual"),
                    Validasi.jumlah(fieldStok.getText(), "Stok"),
                    Validasi.jumlah(fieldMinimum.getText(), "Stok minimum"),
                    cekDisetujui.isSelected(),
                    Validasi.wajib(fieldKategori.getText(), "Kategori"),
                    Validasi.wajib(fieldSatuan.getText(), "Satuan"),
                    cekAktif.isSelected()
            );
            ctx.getBarang().simpan(barang, sesi.getPengguna());
            JOptionPane.showMessageDialog(this, "Barang " + barang.getNama() + " tersimpan.",
                    "Data barang", JOptionPane.INFORMATION_MESSAGE);
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void isiFormDariTabel(int baris) {
        fieldKode.setText(String.valueOf(model.getValueAt(baris, 0)));
        fieldNama.setText(String.valueOf(model.getValueAt(baris, 1)));
        fieldKategori.setText(String.valueOf(model.getValueAt(baris, 2)));
        fieldSatuan.setText(String.valueOf(model.getValueAt(baris, 3)));
        fieldBeli.setText(String.valueOf(model.getValueAt(baris, 4)).replace(".", ""));
        fieldJual.setText(String.valueOf(model.getValueAt(baris, 5)).replace(".", ""));
        fieldStok.setText(String.valueOf(model.getValueAt(baris, 6)));
        fieldMinimum.setText(String.valueOf(model.getValueAt(baris, 7)));
        cekAktif.setSelected("Aktif".equals(String.valueOf(model.getValueAt(baris, 8))));
    }

    @Override
    public void onShow() {
        model.setRowCount(0);
        for (Barang b : ctx.getBarang().semua()) {
            model.addRow(new Object[]{
                    b.getKode(), b.getNama(), b.getKategori(), b.getSatuan(),
                    FormatUang.rupiah(b.getHargaBeli()), FormatUang.rupiah(b.getHargaJual()),
                    b.getStok(), b.getStokMinimum(), b.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
        boolean pemilik = sesi.getPengguna() != null && sesi.getPengguna().getPeran() == Peran.PEMILIK;
        cekDisetujui.setEnabled(pemilik);
        if (!pemilik) {
            cekDisetujui.setSelected(false);
        }
    }
}
