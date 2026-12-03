package sas_emir_pbtg;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.BarangMasuk;
import sas_emir_pbtg.model.DetailBarangMasuk;
import sas_emir_pbtg.model.KasKeluar;
import sas_emir_pbtg.model.PembayaranTunai;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Peran;
import sas_emir_pbtg.model.Retur;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;
import sas_emir_pbtg.service.KonteksAplikasi;
import sas_emir_pbtg.service.LayananTransaksi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class PosServiceTest {

    private Path folderData;
    private KonteksAplikasi ctx;
    private Pengguna kasir;
    private Pengguna admin;
    private Pengguna pemilik;

    @Before
    public void siapkan() throws Exception {
        folderData = Files.createTempDirectory("pos-test-");
        ctx = new KonteksAplikasi(folderData);
        kasir = ctx.getAkses().semua().stream()
                .filter(p -> p.getPeran() == Peran.KASIR).findFirst().orElseThrow();
        admin = ctx.getAkses().semua().stream()
                .filter(p -> p.getPeran() == Peran.ADMIN_GUDANG).findFirst().orElseThrow();
        pemilik = ctx.getAkses().semua().stream()
                .filter(p -> p.getPeran() == Peran.PEMILIK).findFirst().orElseThrow();
    }

    @After
    public void bersihkan() throws Exception {
        try (Stream<Path> jalur = Files.walk(folderData)) {
            jalur.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException diabaikan) {
                }
            });
        }
    }

    @Test
    public void diskonTidakDiberikanPadaTepatSeratusRibu() throws Exception {
        Transaksi t = transaksiBaru();
        Barang barang = new Barang("UJI-1", "Barang seratus ribu", 1000, 1000, 100, 1, false);
        ctx.getTransaksi().tambahItem(t, barang, 100);

        assertEquals(100000, t.hitungSubtotal());
        assertEquals(0, t.hitungDiskon());
        assertEquals(100000, t.hitungTotal());
    }

    @Test
    public void diskonLimaPersenDiberikanDiAtasSeratusRibu() throws Exception {
        Transaksi t = transaksiContoh();
        assertEquals(119000, t.hitungSubtotal());
        assertEquals(5950, t.hitungDiskon());
        assertEquals(113050, t.hitungTotal());
    }

    @Test(expected = ValidasiException.class)
    public void transaksiDitolakJikaStokTidakCukup() throws Exception {
        Transaksi t = transaksiBaru();
        Barang barang = new Barang("UJI-2", "Stok terbatas", 1000, 2000, 2, 1, false);
        ctx.getTransaksi().tambahItem(t, barang, 3);
    }

    @Test
    public void pembayaranTunaiKurangDitolakDanKelebihanJadiKembalian() throws Exception {
        Transaksi t = transaksiBaru();
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("BR-001"), 1);

        try {
            ctx.getTransaksi().bayar(t, new PembayaranTunai(67000), kasir);
            fail("Pembayaran kurang seharusnya ditolak");
        } catch (ValidasiException e) {
            assertTrue(e.getMessage().contains("kurang"));
        }
        assertFalse(t.isLunas());

        ctx.getTransaksi().bayar(t, new PembayaranTunai(120000), kasir);
        assertTrue(t.isLunas());
        assertEquals(52000, t.hitungKembalian(t.getPembayaran()));
    }

    @Test
    public void shiftKeduaOlehKasirSamaDitolak() throws Exception {
        ctx.getShift().buka(kasir, 200000);
        try {
            ctx.getShift().buka(kasir, 100000);
            fail("Shift kedua seharusnya ditolak");
        } catch (ValidasiException e) {
            assertTrue(e.getMessage().contains("shift terbuka"));
        }
        long jumlahShiftTerbuka = ctx.getShift().semua().stream()
                .filter(s -> s.isTerbuka() && s.getKasirId().equals(kasir.getId()))
                .count();
        assertEquals(1, jumlahShiftTerbuka);
    }

    @Test
    public void formatStrukSesuaiContohSoal() throws Exception {
        LocalDateTime waktu = LocalDateTime.of(2026, 12, 5, 9, 41);
        pastikanShift();
        for (int i = 0; i < 6; i++) {
            ctx.getTransaksi().buat(kasir, waktu);
        }
        Transaksi t = ctx.getTransaksi().buat(kasir, waktu);
        assertEquals("TRX-20261205-0007", t.getNomor());
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("BR-001"), 1);
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("MY-002"), 2);
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("TH-003"), 3);
        ctx.getTransaksi().bayar(t, new PembayaranTunai(120000), kasir);

        List<String> baris = new ArrayList<>();
        baris.add("        TOKO SINAR MART");
        baris.add("   Jl. Mawar No. 12, Kota Contoh");
        baris.add("----------------------------------");
        baris.add("No   : TRX-20261205-0007");
        baris.add("Tgl  : 05/12/2026 09:41");
        baris.add("Kasir: Rina");
        baris.add("----------------------------------");
        baris.add("Beras 5 kg      1 x 68.000  68.000");
        baris.add("Minyak 1 L      2 x 18.000  36.000");
        baris.add("Teh Botol       3 x  5.000  15.000");
        baris.add("----------------------------------");
        baris.add("Subtotal                   119.000");
        baris.add("Diskon 5%                   -5.950");
        baris.add("TOTAL                      113.050");
        baris.add("Tunai                      120.000");
        baris.add("Kembali                      6.950");
        baris.add("----------------------------------");
        baris.add("  Terima kasih, selamat belanja");
        String diharapkan = String.join("\n", baris) + "\n";

        assertEquals(diharapkan, ctx.getStruk().keTeks(t));
    }

    @Test
    public void sinkronisasiUlangTidakMenciptakanTransaksiGanda() throws Exception {
        Transaksi t = transaksiBaru();
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("BR-001"), 1);
        ctx.getTransaksi().bayar(t, new PembayaranTunai(120000), kasir);

        ctx.getServer().setOnline(false);
        try {
            ctx.getSinkronisasi().kirimSemua();
            fail("Sinkronisasi saat offline seharusnya gagal");
        } catch (ValidasiException e) {
            assertTrue(e.getMessage().contains("offline"));
        }
        assertTrue(ctx.getAntrean().punyaMenunggu());

        ctx.getServer().setOnline(true);
        ctx.getSinkronisasi().kirimSemua();
        assertTrue(ctx.getServer().sudahMenerima(t.getIdUnik()));
        assertEquals(1, ctx.getServer().jumlahDiterima());

        ctx.getAntrean().tandaiMenunggu(t.getIdUnik());
        ctx.getSinkronisasi().kirimSemua();
        assertEquals(1, ctx.getServer().jumlahDiterima());
        assertEquals(0, ctx.getSinkronisasi().jumlahMenunggu());
    }

    @Test
    public void nomorTransaksiOtomatisBerurutan() throws Exception {
        pastikanShift();
        String awalan = "TRX-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        assertEquals(awalan + "0001", transaksiBaru().getNomor());
        assertEquals(awalan + "0002", transaksiBaru().getNomor());
        assertEquals(awalan + "0003", transaksiBaru().getNomor());
    }

    @Test
    public void transaksiLunasTidakBisaDiubahAtauDihapus() throws Exception {
        Transaksi t = transaksiBaru();
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("BR-001"), 1);
        ctx.getTransaksi().bayar(t, new PembayaranTunai(120000), kasir);

        try {
            ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("TH-003"), 1);
            fail("Transaksi lunas tidak boleh diubah");
        } catch (ValidasiException e) {
            assertTrue(e.getMessage().contains("sudah lunas"));
        }
        try {
            ctx.getTransaksi().hapus(t, pemilik);
            fail("Transaksi lunas tidak boleh dihapus");
        } catch (ValidasiException e) {
            assertTrue(e.getMessage().contains("tidak dapat dihapus"));
        }
    }

    @Test
    public void returDitolakLebihDariDuaHari() throws Exception {
        Transaksi t = transaksiPada(LocalDateTime.of(2026, 12, 1, 10, 0));
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("TH-003"), 1);
        ctx.getTransaksi().bayar(t, new PembayaranTunai(120000), kasir);

        try {
            ctx.getRetur().ajukan(t.getNomor(), "TH-003", 1, "Barang bocor",
                    Retur.Kondisi.LAYAK_JUAL, LocalDate.of(2026, 12, 4), kasir);
            fail("Retur 3 hari seharusnya ditolak");
        } catch (ValidasiException e) {
            assertTrue(e.getMessage().contains("2 hari"));
        }

        Retur retur = ctx.getRetur().ajukan(t.getNomor(), "TH-003", 1, "Barang bocor",
                Retur.Kondisi.LAYAK_JUAL, LocalDate.of(2026, 12, 3), kasir);
        assertEquals(t.getNomor(), retur.getNomorTransaksi());
        assertEquals(5000, retur.getNominal());
    }

    @Test
    public void barangMasukTidakMenambahStokSebelumDisetujuiPemilik() throws Exception {
        Barang teh = ctx.getBarang().cari("TH-003");
        int stokAwal = teh.getStok();
        List<DetailBarangMasuk> items = List.of(new DetailBarangMasuk(teh, 24, 22, 2));

        BarangMasuk bm = ctx.getPengadaan().catat("FKT-100", "PT Air Mineral",
                LocalDate.now(), items, BarangMasuk.MetodePembayaran.TUNAI, null, admin);
        assertEquals(BarangMasuk.Status.MENUNGGU_PERSETUJUAN, bm.getStatus());
        assertEquals(stokAwal, ctx.getBarang().cari("TH-003").getStok());

        ctx.getPengadaan().setujui(bm, pemilik);
        assertEquals(BarangMasuk.Status.DISETUJUI, bm.getStatus());
        assertEquals(stokAwal + 22, ctx.getBarang().cari("TH-003").getStok());
    }

    @Test
    public void returBarangLayakJualMenambahStokSetelahDisetujui() throws Exception {
        Transaksi t = transaksiBaru();
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("TH-003"), 2);
        ctx.getTransaksi().bayar(t, new PembayaranTunai(20000), kasir);
        int stokSetelahJual = ctx.getBarang().cari("TH-003").getStok();

        Retur retur = ctx.getRetur().ajukan(t.getNomor(), "TH-003", 1, "Salah beli",
                Retur.Kondisi.LAYAK_JUAL, LocalDate.now(), kasir);
        assertEquals(5000, retur.getNominal());
        assertEquals(stokSetelahJual, ctx.getBarang().cari("TH-003").getStok());

        ctx.getRetur().setujui(retur, pemilik);
        assertEquals(stokSetelahJual + 1, ctx.getBarang().cari("TH-003").getStok());
        assertEquals(0, ctx.getRetur().totalKerugian());
    }

    @Test
    public void returBarangRusakDicatatSebagaiKerugian() throws Exception {
        Transaksi t = transaksiBaru();
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("TH-003"), 1);
        ctx.getTransaksi().bayar(t, new PembayaranTunai(10000), kasir);
        int stokSetelahJual = ctx.getBarang().cari("TH-003").getStok();

        Retur retur = ctx.getRetur().ajukan(t.getNomor(), "TH-003", 1, "Botol bocor",
                Retur.Kondisi.RUSAK, LocalDate.now(), kasir);
        ctx.getRetur().setujui(retur, pemilik);

        assertEquals(stokSetelahJual, ctx.getBarang().cari("TH-003").getStok());
        assertEquals(5000, ctx.getRetur().totalKerugian());
    }

    @Test
    public void kasKeluarHanyaMengurangiUangDiharapkanSetelahDisetujui() throws Exception {
        pastikanShift();
        var shift = ctx.getShift().shiftAktif(kasir);
        long diharapkanAwal = ctx.getKas().totalDiharapkan(shift);

        KasKeluar kas = ctx.getKas().ajukan(shift, 5000, "Ambil Rp5.000", kasir);
        assertEquals(diharapkanAwal, ctx.getKas().totalDiharapkan(shift));

        ctx.getKas().setujui(kas, pemilik);
        assertEquals(diharapkanAwal - 5000, ctx.getKas().totalDiharapkan(shift));
    }

    @Test
    public void laporanPeriodeMenghitungPenjualanHariIni() throws Exception {
        Transaksi t = transaksiContoh();
        ctx.getTransaksi().bayar(t, new PembayaranTunai(120000), kasir);

        LayananTransaksi.RingkasanPeriode ringkasan = ctx.getTransaksi()
                .ringkasanPeriode(LayananTransaksi.JenisPeriode.HARIAN, LocalDate.now());
        assertEquals(1, ringkasan.jumlahTransaksi());
        assertEquals(113050, ringkasan.totalPenjualan());
        assertEquals(113050, ringkasan.tunai());
        assertEquals(0, ringkasan.qris());
    }

    private Transaksi transaksiBaru() throws ValidasiException {
        pastikanShift();
        return ctx.getTransaksi().buat(kasir);
    }

    private Transaksi transaksiPada(LocalDateTime waktu) throws ValidasiException {
        pastikanShift();
        return ctx.getTransaksi().buat(kasir, waktu);
    }

    private void pastikanShift() throws ValidasiException {
        if (ctx.getShift().shiftAktif(kasir) == null) {
            ctx.getShift().buka(kasir, 200000);
        }
    }

    private Transaksi transaksiContoh() throws ValidasiException {
        Transaksi t = transaksiBaru();
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("BR-001"), 1);
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("MY-002"), 2);
        ctx.getTransaksi().tambahItem(t, ctx.getBarang().cari("TH-003"), 3);
        return t;
    }
}
