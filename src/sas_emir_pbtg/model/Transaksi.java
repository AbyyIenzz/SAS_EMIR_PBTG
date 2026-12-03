package sas_emir_pbtg.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class Transaksi {

    public enum StatusTransaksi {
        DIBUAT,
        LUNAS
    }

    public enum StatusKirim {
        MENUNGGU_KIRIM,
        TERKIRIM
    }

    private final String nomor;
    private final String idUnik;
    private final String kasirId;
    private final String kasirNama;
    private final LocalDateTime waktu;
    private final List<DetailTransaksi> items = new ArrayList<>();
    private long diskonPemilik;
    private StatusTransaksi status = StatusTransaksi.DIBUAT;
    private StatusKirim statusKirim = StatusKirim.MENUNGGU_KIRIM;
    private Pembayaran pembayaran;
    private boolean sudahDicetak;
    private String shiftId;

    public Transaksi(String nomor, Pengguna kasir, LocalDateTime waktu) throws ValidasiException {
        this(nomor, UUID.randomUUID().toString(), kasir.getId(), kasir.getNama(), waktu);
        if (!kasir.memilikiPeran(Peran.KASIR, Peran.PEMILIK)) {
            throw new ValidasiException("Hanya kasir atau pemilik yang dapat membuat transaksi");
        }
    }

    public Transaksi(String nomor, String idUnik, String kasirId, String kasirNama, LocalDateTime waktu)
            throws ValidasiException {
        if (nomor == null || nomor.isBlank()) {
            throw new ValidasiException("Nomor transaksi wajib diisi");
        }
        if (idUnik == null || idUnik.isBlank()) {
            throw new ValidasiException("ID unik transaksi wajib diisi");
        }
        if (kasirId == null || kasirNama == null || waktu == null) {
            throw new ValidasiException("Data kasir dan waktu transaksi wajib diisi");
        }
        this.nomor = nomor;
        this.idUnik = idUnik;
        this.kasirId = kasirId;
        this.kasirNama = kasirNama;
        this.waktu = waktu;
    }

    public String getNomor() {
        return nomor;
    }

    public String getIdUnik() {
        return idUnik;
    }

    public String getKasirId() {
        return kasirId;
    }

    public String getKasirNama() {
        return kasirNama;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public List<DetailTransaksi> getItems() {
        return Collections.unmodifiableList(items);
    }

    public long getDiskonPemilik() {
        return diskonPemilik;
    }

    public StatusTransaksi getStatus() {
        return status;
    }

    public StatusKirim getStatusKirim() {
        return statusKirim;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public boolean isSudahDicetak() {
        return sudahDicetak;
    }

    public String getShiftId() {
        return shiftId;
    }

    public void setShiftId(String shiftId) {
        this.shiftId = shiftId;
    }

    public boolean isLunas() {
        return status == StatusTransaksi.LUNAS;
    }

    public void tambahItem(Barang barang, int jumlah) throws ValidasiException {
        pastikanBelumLunas();
        if (barang == null) {
            throw new ValidasiException("Barang tidak boleh kosong");
        }
        if (jumlah <= 0) {
            throw new ValidasiException("Jumlah barang harus positif");
        }
        barang.kurangiStok(jumlah);
        DetailTransaksi ada = cariItem(barang.getKode());
        if (ada == null) {
            items.add(new DetailTransaksi(barang, jumlah));
        } else {
            items.remove(ada);
            items.add(new DetailTransaksi(barang, ada.getJumlah() + jumlah));
        }
    }

    public void batalItem(String kodeBarang, Barang barang) throws ValidasiException {
        pastikanBelumLunas();
        DetailTransaksi item = cariItem(kodeBarang);
        if (item == null) {
            throw new ValidasiException("Barang tidak ditemukan di keranjang");
        }
        if (barang == null) {
            throw new ValidasiException("Data barang tidak ditemukan");
        }
        barang.tambahStok(item.getJumlah());
        items.remove(item);
    }

    public void beriDiskonPemilik(Pengguna pemilik, long nominal) throws ValidasiException {
        pastikanBelumLunas();
        if (!pemilik.memilikiPeran(Peran.PEMILIK)) {
            throw new ValidasiException("Diskon tambahan hanya dapat diberikan pemilik");
        }
        if (nominal < 0 || nominal > hitungSubtotal() - hitungDiskon()) {
            throw new ValidasiException("Nominal diskon pemilik tidak valid");
        }
        this.diskonPemilik = nominal;
    }

    public long hitungSubtotal() {
        long total = 0;
        for (DetailTransaksi item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public long hitungDiskon() {
        long subtotal = hitungSubtotal();
        if (subtotal <= 100000) {
            return 0;
        }
        return BigDecimal.valueOf(subtotal)
                .multiply(BigDecimal.valueOf(5))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .longValue();
    }

    public long hitungTotal() {
        return hitungSubtotal() - hitungDiskon() - diskonPemilik;
    }

    public long hitungKembalian(Pembayaran calonPembayaran) {
        if (calonPembayaran == null) {
            return 0;
        }
        return calonPembayaran.kembalian(hitungTotal());
    }

    public void selesaikan(Pembayaran pembayaran) throws ValidasiException {
        pastikanBelumLunas();
        if (items.isEmpty()) {
            throw new ValidasiException("Keranjang transaksi masih kosong");
        }
        if (pembayaran == null) {
            throw new ValidasiException("Metode pembayaran wajib dipilih");
        }
        pembayaran.validasi(hitungTotal());
        this.pembayaran = pembayaran;
        this.status = StatusTransaksi.LUNAS;
    }

    public void tandaiTerkirim() {
        this.statusKirim = StatusKirim.TERKIRIM;
    }

    public void tandaiMenungguKirim() {
        this.statusKirim = StatusKirim.MENUNGGU_KIRIM;
    }

    public void tandaiDicetak() throws ValidasiException {
        if (sudahDicetak) {
            throw new ValidasiException("Struk transaksi " + nomor + " sudah dicetak sebelumnya");
        }
        this.sudahDicetak = true;
    }

    private void pastikanBelumLunas() throws ValidasiException {
        if (isLunas()) {
            throw new ValidasiException("Transaksi " + nomor + " sudah lunas dan tidak dapat diubah atau dihapus. Gunakan retur.");
        }
    }

    private DetailTransaksi cariItem(String kodeBarang) {
        for (DetailTransaksi item : items) {
            if (item.getKodeBarang().equals(kodeBarang)) {
                return item;
            }
        }
        return null;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("nomor", nomor);
        data.put("idUnik", idUnik);
        data.put("kasirId", kasirId);
        data.put("kasirNama", kasirNama);
        data.put("waktu", waktu.toString());
        data.put("shiftId", shiftId);
        data.put("status", status.name());
        data.put("statusKirim", statusKirim.name());
        data.put("sudahDicetak", sudahDicetak);
        data.put("diskonPemilik", diskonPemilik);
        List<Map<String, Object>> daftarItem = new ArrayList<>();
        for (DetailTransaksi item : items) {
            daftarItem.add(item.toMap());
        }
        data.put("items", daftarItem);
        data.put("pembayaran", pembayaran == null ? null : pembayaran.toMap());
        return data;
    }

    public static Transaksi fromMap(Map<String, Object> data) throws ValidasiException {
        Transaksi t = new Transaksi(
                String.valueOf(data.get("nomor")),
                String.valueOf(data.get("idUnik")),
                String.valueOf(data.get("kasirId")),
                String.valueOf(data.get("kasirNama")),
                LocalDateTime.parse(String.valueOf(data.get("waktu")))
        );
        t.shiftId = data.get("shiftId") == null ? null : String.valueOf(data.get("shiftId"));
        t.status = StatusTransaksi.valueOf(String.valueOf(data.get("status")));
        t.statusKirim = StatusKirim.valueOf(String.valueOf(data.get("statusKirim")));
        t.sudahDicetak = FormatUang.dariMapBool(data, "sudahDicetak");
        t.diskonPemilik = FormatUang.dariMap(data, "diskonPemilik");
        Object daftar = data.get("items");
        if (daftar instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof Map<?, ?> m) {
                    t.items.add(DetailTransaksi.fromMap(castMap(m)));
                }
            }
        }
        Object bayar = data.get("pembayaran");
        if (bayar instanceof Map<?, ?> m) {
            t.pembayaran = Pembayaran.dariMap(castMap(m));
        }
        return t;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Map<?, ?> peta) {
        return (Map<String, Object>) peta;
    }

    @Override
    public String toString() {
        return nomor + " - " + String.format(Locale.US, "%s", FormatUang.rupiah(hitungTotal()));
    }
}
