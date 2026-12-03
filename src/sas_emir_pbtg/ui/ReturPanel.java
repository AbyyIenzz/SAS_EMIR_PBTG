package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.FormatUang;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.Retur;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.Validasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ReturPanel extends KartuPanel {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JTextField fieldNomor = new JTextField(16);
    private final JTextField fieldKode = new JTextField(8);
    private final JTextField fieldJumlah = new JTextField("1", 5);
    private final JComboBox<String> comboKondisi = new JComboBox<>(new String[]{"Layak jual", "Rusak"});
    private final JTextField fieldAlasan = new JTextField(20);
    private final JLabel labelInfo = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Tanggal", "No transaksi", "Kode", "Jumlah", "Kondisi", "Nominal", "Status", "Disetujui"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JButton tombolSetujui = new JButton("Setujui (pemilik)");
    private final JButton tombolTolak = new JButton("Tolak (pemilik)");

    public ReturPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Ajukan retur (maksimal 2 hari setelah pembelian)"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        int baris = 0;
        tambah(form, c, baris++, "No transaksi", fieldNomor);
        tambah(form, c, baris++, "Kode barang", fieldKode);
        tambah(form, c, baris++, "Jumlah", fieldJumlah);
        c.gridx = 0;
        c.gridy = baris;
        form.add(new JLabel("Kondisi barang"), c);
        c.gridx = 1;
        form.add(comboKondisi, c);
        tambah(form, c, baris++, "Alasan", fieldAlasan);
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 2;
        JButton tombolAjukan = new JButton("Ajukan retur");
        form.add(tombolAjukan, c);
        c.gridy = baris + 1;
        form.add(labelInfo, c);

        tombolAjukan.addActionListener(e -> ajukan());

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton tombolSegar = new JButton("Muat ulang");
        aksi.add(tombolSetujui);
        aksi.add(tombolTolak);
        aksi.add(tombolSegar);
        tombolSetujui.addActionListener(e -> setujui());
        tombolTolak.addActionListener(e -> tolak());
        tombolSegar.addActionListener(e -> onShow());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(aksi, BorderLayout.NORTH);
        bawah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(form, BorderLayout.NORTH);
        add(bawah, BorderLayout.CENTER);
    }

    private void tambah(JPanel panel, GridBagConstraints c, int baris, String label, JTextField field) {
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 1;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        panel.add(field, c);
    }

    private void ajukan() {
        try {
            Retur.Kondisi kondisi = comboKondisi.getSelectedIndex() == 0
                    ? Retur.Kondisi.LAYAK_JUAL : Retur.Kondisi.RUSAK;
            ctx.getRetur().ajukan(
                    Validasi.wajib(fieldNomor.getText(), "Nomor transaksi"),
                    Validasi.wajib(fieldKode.getText(), "Kode barang"),
                    Validasi.jumlah(fieldJumlah.getText(), "Jumlah"),
                    Validasi.wajib(fieldAlasan.getText(), "Alasan"),
                    kondisi, LocalDate.now(), sesi.getPengguna());
            fieldNomor.setText("");
            fieldKode.setText("");
            fieldJumlah.setText("1");
            fieldAlasan.setText("");
            JOptionPane.showMessageDialog(this,
                    "Retur diajukan dan menunggu persetujuan pemilik.",
                    "Retur", JOptionPane.INFORMATION_MESSAGE);
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void setujui() {
        Retur retur = returTerpilih();
        if (retur == null) {
            return;
        }
        try {
            ctx.getRetur().setujui(retur, sesi.getPengguna());
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void tolak() {
        Retur retur = returTerpilih();
        if (retur == null) {
            return;
        }
        try {
            ctx.getRetur().tolak(retur, sesi.getPengguna());
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private Retur returTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data retur pada tabel.",
                    "Retur", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return ctx.getRetur().semua().get(baris);
    }

    @Override
    public void onShow() {
        model.setRowCount(0);
        for (Retur r : ctx.getRetur().semua()) {
            model.addRow(new Object[]{
                    r.getTanggalRetur().format(FORMAT_TANGGAL), r.getNomorTransaksi(),
                    r.getKodeBarang(), r.getJumlah(),
                    r.getKondisi() == Retur.Kondisi.LAYAK_JUAL ? "Layak jual" : "Rusak",
                    FormatUang.rupiah(r.getNominal()), statusTeks(r.getStatus()),
                    r.getDisetujuiOleh() == null ? "-" : r.getDisetujuiOleh()
            });
        }
        boolean pemilik = sesi.getPengguna() != null && sesi.getPengguna().getPeran() == Peran.PEMILIK;
        tombolSetujui.setEnabled(pemilik);
        tombolTolak.setEnabled(pemilik);
        labelInfo.setText("Total pengembalian disetujui: Rp "
                + FormatUang.rupiah(ctx.getRetur().totalPengembalian())
                + "  |  Total kerugian barang rusak: Rp "
                + FormatUang.rupiah(ctx.getRetur().totalKerugian()));
    }

    private String statusTeks(Retur.Status status) {
        return switch (status) {
            case MENUNGGU_PERSETUJUAN -> "Menunggu persetujuan";
            case DISETUJUI -> "Disetujui";
            case DITOLAK -> "Ditolak";
        };
    }
}
