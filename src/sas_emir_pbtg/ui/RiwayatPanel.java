package sas_emir_pbtg.ui;

import sas_emir_pbtg.model.FormatUang;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.LayananSinkronisasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;

public class RiwayatPanel extends KartuPanel {

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"No transaksi", "Waktu", "Kasir", "Total", "Status kirim"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JButton tombolHapus = new JButton("Hapus transaksi");

    public RiwayatPanel(MainFrame frame, KonteksAplikasi ctx) {
        super(frame, ctx);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton tombolSinkron = new JButton("Sinkronkan sekarang");
        JButton tombolStruk = new JButton("Lihat struk");
        JButton tombolSegar = new JButton("Muat ulang");
        tombol.add(tombolSinkron);
        tombol.add(tombolStruk);
        tombol.add(tombolHapus);
        tombol.add(tombolSegar);
        add(tombol, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        tombolSinkron.addActionListener(e -> {
            try {
                LayananSinkronisasi.HasilSinkronisasi hasil = ctx.getSinkronisasi().kirimSemua();
                JOptionPane.showMessageDialog(this,
                        "Terkirim: " + hasil.terkirim()
                                + "\nDuplikat diabaikan: " + hasil.duplikatDiabaikan(),
                        "Sinkronisasi", JOptionPane.INFORMATION_MESSAGE);
            } catch (ValidasiException ex) {
                tampilkanError(ex);
            }
            onShow();
            frame.perbaruiStatus();
        });

        tombolStruk.addActionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris < 0) {
                JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.",
                        "Lihat struk", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String nomor = String.valueOf(model.getValueAt(baris, 0));
            try {
                Transaksi t = ctx.getTransaksi().cari(nomor);
                new StrukDialog(SwingUtilities.getWindowAncestor(this), ctx, t).setVisible(true);
            } catch (ValidasiException ex) {
                tampilkanError(ex);
            }
        });

        tombolHapus.addActionListener(e -> hapusTransaksi());
        tombolSegar.addActionListener(e -> onShow());
    }

    private void hapusTransaksi() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.",
                    "Hapus transaksi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nomor = String.valueOf(model.getValueAt(baris, 0));
        try {
            Transaksi t = ctx.getTransaksi().cari(nomor);
            ctx.getTransaksi().hapus(t, sesi.getPengguna());
            onShow();
            frame.perbaruiStatus();
        } catch (ValidasiException ex) {
            tampilkanError(ex);
        }
    }

    @Override
    public void onShow() {
        tombolHapus.setEnabled(sesi.getPengguna() != null
                && sesi.getPengguna().getPeran() == Peran.PEMILIK);
        model.setRowCount(0);
        for (Transaksi t : ctx.getTransaksi().riwayat()) {
            String status = t.getStatusKirim() == Transaksi.StatusKirim.TERKIRIM
                    ? "Terkirim" : "Menunggu kirim";
            model.addRow(new Object[]{
                    t.getNomor(),
                    t.getWaktu().format(FORMAT_WAKTU),
                    t.getKasirNama(),
                    FormatUang.rupiah(t.hitungTotal()),
                    status
            });
        }
    }
}
