package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.FormatUang;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.LayananTransaksi;
import sas_emir_pbtg.service.Validasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class LaporanPanel extends KartuPanel {

    private final JComboBox<String> comboJenis = new JComboBox<>(new String[]{"Harian", "Mingguan", "Bulanan"});
    private final JTextField fieldTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel labelRentang = new JLabel(" ");

    private final JLabel labelPenjualan = new JLabel("Rp 0");
    private final JLabel labelTransaksi = new JLabel("0");
    private final JLabel labelLaba = new JLabel("Rp 0");
    private final JLabel labelTunai = new JLabel("Rp 0");
    private final JLabel labelQris = new JLabel("Rp 0");
    private final JLabel labelTransfer = new JLabel("Rp 0");
    private final JLabel labelJenis = new JLabel("0");
    private final JLabel labelMenipis = new JLabel("0");

    private final DefaultTableModel modelMenipis = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Stok", "Minimum"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final DefaultTableModel modelTerlaris = new DefaultTableModel(
            new String[]{"Nama barang", "Terjual"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    public LaporanPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel kontrol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        kontrol.setBorder(BorderFactory.createTitledBorder("Periode laporan"));
        kontrol.add(new JLabel("Jenis"));
        kontrol.add(comboJenis);
        kontrol.add(new JLabel("Tanggal acuan (yyyy-MM-dd)"));
        kontrol.add(fieldTanggal);
        JButton tombolTampilkan = new JButton("Tampilkan");
        tombolTampilkan.addActionListener(e -> onShow());
        kontrol.add(tombolTampilkan);
        kontrol.add(labelRentang);

        JPanel ringkasan = new JPanel(new GridBagLayout());
        ringkasan.setBorder(BorderFactory.createTitledBorder("Ringkasan periode"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 10, 4, 10);
        c.anchor = GridBagConstraints.WEST;
        int baris = 0;
        baris = tambahRingkasan(ringkasan, c, baris, "Total penjualan", labelPenjualan, true);
        baris = tambahRingkasan(ringkasan, c, baris, "Jumlah transaksi lunas", labelTransaksi, false);
        baris = tambahRingkasan(ringkasan, c, baris, "Laba kotor", labelLaba, false);
        baris = tambahRingkasan(ringkasan, c, baris, "Penjualan tunai", labelTunai, false);
        baris = tambahRingkasan(ringkasan, c, baris, "Penjualan QRIS", labelQris, false);
        baris = tambahRingkasan(ringkasan, c, baris, "Penjualan transfer", labelTransfer, false);
        baris = tambahRingkasan(ringkasan, c, baris, "Jenis barang", labelJenis, false);
        tambahRingkasan(ringkasan, c, baris, "Barang stok menipis", labelMenipis, false);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(kontrol, BorderLayout.NORTH);
        atas.add(ringkasan, BorderLayout.CENTER);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBorder(BorderFactory.createTitledBorder("Stok menipis / perlu dipesan"));
        kiri.add(new JScrollPane(new JTable(modelMenipis)), BorderLayout.CENTER);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBorder(BorderFactory.createTitledBorder("Barang terlaris pada periode"));
        kanan.add(new JScrollPane(new JTable(modelTerlaris)), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, kanan), BorderLayout.CENTER);
    }

    private int tambahRingkasan(JPanel panel, GridBagConstraints c, int baris,
                                String label, JLabel nilai, boolean tebal) {
        c.gridx = 0;
        c.gridy = baris;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        if (tebal) {
            nilai.setFont(nilai.getFont().deriveFont(Font.BOLD, 15f));
        }
        panel.add(nilai, c);
        return baris + 1;
    }

    private LocalDate tanggalAcuan() throws ValidasiException {
        try {
            return LocalDate.parse(Validasi.wajib(fieldTanggal.getText(), "Tanggal acuan"));
        } catch (DateTimeParseException e) {
            throw new ValidasiException("Tanggal acuan harus berformat yyyy-MM-dd");
        }
    }

    private LayananTransaksi.JenisPeriode jenisPeriode() {
        return switch (comboJenis.getSelectedIndex()) {
            case 1 -> LayananTransaksi.JenisPeriode.MINGGUAN;
            case 2 -> LayananTransaksi.JenisPeriode.BULANAN;
            default -> LayananTransaksi.JenisPeriode.HARIAN;
        };
    }

    @Override
    public void onShow() {
        try {
            LocalDate acuan = tanggalAcuan();
            LayananTransaksi.JenisPeriode jenis = jenisPeriode();
            LayananTransaksi.RingkasanPeriode ringkasan = ctx.getTransaksi().ringkasanPeriode(jenis, acuan);

            labelRentang.setText(ringkasan.awal() + " s.d. " + ringkasan.akhir());
            labelPenjualan.setText("Rp " + FormatUang.rupiah(ringkasan.totalPenjualan()));
            labelLaba.setText("Rp " + FormatUang.rupiah(ringkasan.labaKotor()));
            labelTransaksi.setText(String.valueOf(ringkasan.jumlahTransaksi()));
            labelTunai.setText("Rp " + FormatUang.rupiah(ringkasan.tunai()));
            labelQris.setText("Rp " + FormatUang.rupiah(ringkasan.qris()));
            labelTransfer.setText("Rp " + FormatUang.rupiah(ringkasan.transfer()));
            labelJenis.setText(String.valueOf(ctx.getBarang().jumlahJenisBarang()));
            labelMenipis.setText(String.valueOf(ctx.getBarang().jumlahStokMenipis()));

            modelMenipis.setRowCount(0);
            for (Barang b : ctx.getBarang().stokMenipis()) {
                modelMenipis.addRow(new Object[]{b.getKode(), b.getNama(), b.getStok(), b.getStokMinimum()});
            }
            modelTerlaris.setRowCount(0);
            for (LayananTransaksi.BarangTerlaris b : ctx.getTransaksi().barangTerlarisPeriode(jenis, acuan)) {
                modelTerlaris.addRow(new Object[]{b.nama(), b.jumlah()});
            }
        } catch (ValidasiException e) {
            tampilkanError(e);
        }
    }
}
