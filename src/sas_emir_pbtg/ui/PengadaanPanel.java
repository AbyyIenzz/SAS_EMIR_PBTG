package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.BarangMasuk;
import sas_emir_pbtg.model.DetailBarangMasuk;
import sas_emir_pbtg.model.FormatUang;
import sas_emir_pbtg.model.Peran;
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
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class PengadaanPanel extends KartuPanel {

    private final JTextField fieldFaktur = new JTextField(12);
    private final JTextField fieldPemasok = new JTextField(14);
    private final JTextField fieldTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> comboMetode = new JComboBox<>(new String[]{"Tunai", "Utang"});
    private final JTextField fieldJatuhTempo = new JTextField(10);

    private final JTextField fieldKode = new JTextField(8);
    private final JTextField fieldFakturQty = new JTextField("0", 5);
    private final JTextField fieldBaik = new JTextField("0", 5);
    private final JTextField fieldRusak = new JTextField("0", 5);

    private final List<DetailBarangMasuk> daftarItem = new ArrayList<>();
    private final DefaultTableModel modelItem = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Faktur", "Baik", "Rusak"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
            new String[]{"Faktur", "Pemasok", "Tanggal", "Metode", "Status", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final JTextArea areaPerluPesan = new JTextArea(6, 24);
    private final JLabel labelInfo = new JLabel(" ");
    private final JButton tombolSetujui = new JButton("Setujui (pemilik)");
    private final JButton tombolTolak = new JButton("Tolak (pemilik)");

    public PengadaanPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel header = new JPanel(new GridBagLayout());
        header.setBorder(BorderFactory.createTitledBorder("Faktur pembelian / barang masuk"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        int baris = 0;
        tambahField(header, c, baris++, "Nomor faktur", fieldFaktur);
        tambahField(header, c, baris++, "Pemasok", fieldPemasok);
        tambahField(header, c, baris++, "Tanggal (yyyy-MM-dd)", fieldTanggal);
        c.gridx = 0;
        c.gridy = baris;
        header.add(new JLabel("Metode bayar pemasok"), c);
        c.gridx = 1;
        header.add(comboMetode, c);
        tambahField(header, c, baris++, "Jatuh tempo (utang)", fieldJatuhTempo);
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 2;
        header.add(labelInfo, c);

        JPanel item = new JPanel(new BorderLayout(6, 6));
        item.setBorder(BorderFactory.createTitledBorder("Baris faktur"));
        JPanel formItem = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        formItem.add(new JLabel("Kode"));
        formItem.add(fieldKode);
        formItem.add(new JLabel("Faktur"));
        formItem.add(fieldFakturQty);
        formItem.add(new JLabel("Baik"));
        formItem.add(fieldBaik);
        formItem.add(new JLabel("Rusak"));
        formItem.add(fieldRusak);
        JButton tombolTambahBaris = new JButton("Tambah baris");
        tombolTambahBaris.addActionListener(e -> tambahBaris());
        formItem.add(tombolTambahBaris);
        item.add(formItem, BorderLayout.NORTH);
        item.add(new JScrollPane(new JTable(modelItem)), BorderLayout.CENTER);

        JPanel perlu = new JPanel(new BorderLayout());
        perlu.setBorder(BorderFactory.createTitledBorder("Stok di bawah minimum / perlu dipesan"));
        areaPerluPesan.setEditable(false);
        perlu.add(new JScrollPane(areaPerluPesan), BorderLayout.CENTER);

        JPanel kiri = new JPanel(new BorderLayout(6, 6));
        kiri.add(item, BorderLayout.CENTER);
        kiri.add(perlu, BorderLayout.SOUTH);

        JPanel riwayat = new JPanel(new BorderLayout(6, 6));
        riwayat.setBorder(BorderFactory.createTitledBorder("Riwayat penerimaan"));
        riwayat.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton tombolCatat = new JButton("Catat penerimaan");
        JButton tombolSegar = new JButton("Muat ulang");
        aksi.add(tombolCatat);
        aksi.add(tombolSetujui);
        aksi.add(tombolTolak);
        aksi.add(tombolSegar);
        riwayat.add(aksi, BorderLayout.SOUTH);

        tombolCatat.addActionListener(e -> catatPenerimaan());
        tombolSetujui.addActionListener(e -> setujuiPenerimaan());
        tombolTolak.addActionListener(e -> tolakPenerimaan());
        tombolSegar.addActionListener(e -> onShow());

        add(header, BorderLayout.NORTH);
        add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, riwayat), BorderLayout.CENTER);
    }

    private void tambahField(JPanel panel, GridBagConstraints c, int baris, String label, JTextField field) {
        c.gridx = 0;
        c.gridy = baris;
        c.gridwidth = 1;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        panel.add(field, c);
    }

    private void tambahBaris() {
        try {
            Barang barang = ctx.getBarang().cari(Validasi.wajib(fieldKode.getText(), "Kode barang"));
            int faktur = Validasi.jumlah(fieldFakturQty.getText(), "Jumlah faktur");
            int baik = Validasi.jumlah(fieldBaik.getText(), "Jumlah baik");
            int rusak = Validasi.jumlah(fieldRusak.getText(), "Jumlah rusak");
            for (DetailBarangMasuk ada : daftarItem) {
                if (ada.getKodeBarang().equalsIgnoreCase(barang.getKode())) {
                    throw new ValidasiException("Barang " + barang.getNama()
                            + " sudah ada pada faktur ini");
                }
            }
            DetailBarangMasuk detail = new DetailBarangMasuk(barang, faktur, baik, rusak);
            daftarItem.add(detail);
            modelItem.addRow(new Object[]{detail.getKodeBarang(), detail.getNamaBarang(),
                    detail.getJumlahFaktur(), detail.getJumlahBaik(), detail.getJumlahRusak()});
            fieldKode.setText("");
            fieldFakturQty.setText("0");
            fieldBaik.setText("0");
            fieldRusak.setText("0");
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void catatPenerimaan() {
        try {
            if (daftarItem.isEmpty()) {
                throw new ValidasiException("Tambahkan minimal satu baris barang terlebih dahulu");
            }
            BarangMasuk.MetodePembayaran metode = comboMetode.getSelectedIndex() == 0
                    ? BarangMasuk.MetodePembayaran.TUNAI : BarangMasuk.MetodePembayaran.UTANG;
            LocalDate tanggal = tanggal(fieldTanggal.getText(), "Tanggal penerimaan");
            LocalDate jatuhTempo = metode == BarangMasuk.MetodePembayaran.UTANG
                    ? tanggal(fieldJatuhTempo.getText(), "Jatuh tempo") : null;
            BarangMasuk bm = ctx.getPengadaan().catat(
                    Validasi.wajib(fieldFaktur.getText(), "Nomor faktur"),
                    Validasi.wajib(fieldPemasok.getText(), "Pemasok"),
                    tanggal, new ArrayList<>(daftarItem), metode, jatuhTempo, sesi.getPengguna());
            daftarItem.clear();
            modelItem.setRowCount(0);
            fieldFaktur.setText("");
            fieldPemasok.setText("");
            fieldJatuhTempo.setText("");
            JOptionPane.showMessageDialog(this,
                    "Penerimaan " + bm.getNomorFaktur() + " dicatat.\n"
                            + "Stok belum bertambah sampai disetujui pemilik.",
                    "Penerimaan barang", JOptionPane.INFORMATION_MESSAGE);
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void setujuiPenerimaan() {
        BarangMasuk bm = penerimaanTerpilih();
        if (bm == null) {
            return;
        }
        try {
            ctx.getPengadaan().setujui(bm, sesi.getPengguna());
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private void tolakPenerimaan() {
        BarangMasuk bm = penerimaanTerpilih();
        if (bm == null) {
            return;
        }
        try {
            ctx.getPengadaan().tolak(bm, sesi.getPengguna());
            onShow();
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }

    private BarangMasuk penerimaanTerpilih() {
        int baris = tabelRiwayat.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih penerimaan pada tabel riwayat.",
                    "Penerimaan barang", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            return ctx.getPengadaan().cari(String.valueOf(modelRiwayat.getValueAt(baris, 0)));
        } catch (ValidasiException e) {
            tampilkanError(e);
            return null;
        }
    }

    private LocalDate tanggal(String teks, String nama) throws ValidasiException {
        try {
            return LocalDate.parse(Validasi.wajib(teks, nama));
        } catch (DateTimeParseException e) {
            throw new ValidasiException(nama + " harus berformat yyyy-MM-dd");
        }
    }

    @Override
    public void onShow() {
        modelRiwayat.setRowCount(0);
        for (BarangMasuk bm : ctx.getPengadaan().semua()) {
            modelRiwayat.addRow(new Object[]{
                    bm.getNomorFaktur(), bm.getPemasok(), bm.getTanggal(),
                    bm.getMetode() == BarangMasuk.MetodePembayaran.TUNAI ? "Tunai" : "Utang",
                    statusTeks(bm.getStatus()), FormatUang.rupiah(bm.totalNilai())
            });
        }
        StringBuilder perlu = new StringBuilder();
        for (Barang b : ctx.getPengadaan().perluDipesan()) {
            perlu.append(b.getKode()).append(" - ").append(b.getNama())
                    .append(" (stok ").append(b.getStok())
                    .append(" / min ").append(b.getStokMinimum()).append(")\n");
        }
        areaPerluPesan.setText(perlu.isEmpty() ? "Semua stok aman." : perlu.toString());

        boolean pemilik = sesi.getPengguna() != null && sesi.getPengguna().getPeran() == Peran.PEMILIK;
        tombolSetujui.setEnabled(pemilik);
        tombolTolak.setEnabled(pemilik);
        labelInfo.setText("Total penerimaan disetujui: Rp "
                + FormatUang.rupiah(ctx.getPengadaan().totalPenerimaan()));
    }

    private String statusTeks(BarangMasuk.Status status) {
        return switch (status) {
            case MENUNGGU_PERSETUJUAN -> "Menunggu persetujuan";
            case DISETUJUI -> "Disetujui";
            case DITOLAK -> "Ditolak";
        };
    }
}
