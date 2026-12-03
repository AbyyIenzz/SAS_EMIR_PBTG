package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.service.KonteksAplikasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.awt.Font;

public class MenuPanel extends JPanel {

    private final MainFrame navigasi;
    private final KonteksAplikasi ctx;
    private final JLabel labelPengguna = new JLabel();
    private final JButton tombolBukaShift = new JButton("Buka shift");
    private final JButton tombolTransaksi = new JButton("Transaksi");
    private final JButton tombolRiwayat = new JButton("Riwayat & sinkronisasi");
    private final JButton tombolTutup = new JButton("Tutup shift");
    private final JButton tombolBarang = new JButton("Barang & stok");
    private final JButton tombolPengadaan = new JButton("Pengadaan");
    private final JButton tombolRetur = new JButton("Retur");
    private final JButton tombolLaporan = new JButton("Laporan");
    private final JButton tombolKeluar = new JButton("Keluar");

    public MenuPanel(MainFrame navigasi, KonteksAplikasi ctx) {
        this.navigasi = navigasi;
        this.ctx = ctx;
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 5));
        setBorder(BorderFactory.createEtchedBorder());

        labelPengguna.setFont(labelPengguna.getFont().deriveFont(Font.BOLD));
        add(labelPengguna);
        add(tombolBukaShift);
        add(tombolTransaksi);
        add(tombolRiwayat);
        add(tombolTutup);
        add(tombolBarang);
        add(tombolPengadaan);
        add(tombolRetur);
        add(tombolLaporan);
        add(tombolKeluar);

        tombolBukaShift.addActionListener(e -> navigasi.tampilkan(MainFrame.SHIFT));
        tombolTransaksi.addActionListener(e -> navigasi.tampilkan(MainFrame.TRANSAKSI));
        tombolRiwayat.addActionListener(e -> navigasi.tampilkan(MainFrame.RIWAYAT));
        tombolTutup.addActionListener(e -> navigasi.tampilkan(MainFrame.TUTUP_SHIFT));
        tombolBarang.addActionListener(e -> navigasi.tampilkan(MainFrame.BARANG));
        tombolPengadaan.addActionListener(e -> navigasi.tampilkan(MainFrame.PENGADAAN));
        tombolRetur.addActionListener(e -> navigasi.tampilkan(MainFrame.RETUR));
        tombolLaporan.addActionListener(e -> navigasi.tampilkan(MainFrame.LAPORAN));
        tombolKeluar.addActionListener(e -> navigasi.keluar());
        perbarui();
    }

    public void perbarui() {
        Pengguna p = ctx.getSesi().getPengguna();
        labelPengguna.setText(p == null ? "Belum login" : p.toString());
        boolean kasir = p != null && p.memilikiPeran(Peran.KASIR, Peran.PEMILIK);
        boolean adaShift = p != null && ctx.getShift().shiftAktif(p) != null;
        tombolBukaShift.setEnabled(kasir);
        tombolTransaksi.setEnabled(kasir && adaShift);
        tombolRiwayat.setEnabled(kasir);
        tombolTutup.setEnabled(kasir && adaShift);
        tombolBarang.setEnabled(p != null && p.memilikiPeran(Peran.ADMIN_GUDANG, Peran.PEMILIK));
        tombolPengadaan.setEnabled(p != null && p.memilikiPeran(Peran.ADMIN_GUDANG, Peran.PEMILIK));
        tombolRetur.setEnabled(p != null && p.memilikiPeran(Peran.KASIR, Peran.PEMILIK));
        tombolLaporan.setEnabled(p != null && p.getPeran() == Peran.PEMILIK);
    }
}
