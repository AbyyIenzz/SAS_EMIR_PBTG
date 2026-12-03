package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    public static final String LOGIN = "login";
    public static final String SHIFT = "shift";
    public static final String TRANSAKSI = "transaksi";
    public static final String RIWAYAT = "riwayat";
    public static final String TUTUP_SHIFT = "tutupShift";
    public static final String BARANG = "barang";
    public static final String PENGADAAN = "pengadaan";
    public static final String RETUR = "retur";
    public static final String LAPORAN = "laporan";

    private final KonteksAplikasi ctx;
    private final List<StatusPanel> daftarStatus = new ArrayList<>();
    private JFrame frameAktif;

    public MainFrame(KonteksAplikasi ctx) {
        this.ctx = ctx;
        setTitle("POS Toko Sinar Mart");
        setSize(1, 1);
        setLocation(-200, -200);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    }

    public KonteksAplikasi getKonteks() {
        return ctx;
    }

    public void daftarkanStatusPanel(StatusPanel panel) {
        if (!daftarStatus.contains(panel)) {
            daftarStatus.add(panel);
        }
    }

    public StatusPanel panelStatus() {
        return new StatusPanel(ctx, this);
    }

    public void tampilkan(String namaKartu) {
        if (frameAktif != null) {
            frameAktif.dispose();
        }
        daftarStatus.clear();
        frameAktif = switch (namaKartu) {
            case SHIFT -> new ShiftFrame(ctx, this);
            case TRANSAKSI -> new TransaksiFrame(ctx, this);
            case RIWAYAT -> new RiwayatFrame(ctx, this);
            case TUTUP_SHIFT -> new TutupShiftFrame(ctx, this);
            case BARANG -> new BarangFrame(ctx, this);
            case PENGADAAN -> new PengadaanFrame(ctx, this);
            case RETUR -> new ReturFrame(ctx, this);
            case LAPORAN -> new LaporanFrame(ctx, this);
            default -> new LoginFrame(ctx, this);
        };
        frameAktif.setVisible(true);
        perbaruiStatus();
    }

    public void setelahLogin() {
        Pengguna pengguna = ctx.getSesi().getPengguna();
        if (pengguna.getPeran() == Peran.ADMIN_GUDANG) {
            tampilkan(BARANG);
        } else if (pengguna.getPeran() == Peran.PEMILIK
                && ctx.getShift().shiftAktif(pengguna) == null) {
            tampilkan(LAPORAN);
        } else if (ctx.getShift().shiftAktif(pengguna) == null) {
            tampilkan(SHIFT);
        } else {
            tampilkan(TRANSAKSI);
        }
    }

    public void keluar() {
        ctx.getSesi().keluar();
        tampilkan(LOGIN);
    }

    public void perbaruiStatus() {
        for (StatusPanel panel : daftarStatus) {
            panel.perbarui();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame navigasi = new MainFrame(new KonteksAplikasi());
                navigasi.tampilkan(LOGIN);
            } catch (ValidasiException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Gagal memulai aplikasi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
