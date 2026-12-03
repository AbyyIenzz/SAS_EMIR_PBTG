package sas_emir_pbtg.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BarangMasuk {

    public enum MetodePembayaran {
        TUNAI,
        UTANG
    }

    public enum Status {
        MENUNGGU_PERSETUJUAN,
        DISETUJUI,
        DITOLAK
    }

    private final String id;
    private final String nomorFaktur;
    private final String pemasok;
    private final LocalDate tanggal;
    private final List<DetailBarangMasuk> items;
    private final MetodePembayaran metode;
    private final LocalDate jatuhTempo;
    private final String dicatatOleh;
    private Status status = Status.MENUNGGU_PERSETUJUAN;
    private String disetujuiOleh;

    public BarangMasuk(String id, String nomorFaktur, String pemasok, LocalDate tanggal,
                       List<DetailBarangMasuk> items, MetodePembayaran metode,
                       LocalDate jatuhTempo, Pengguna pencatat) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("ID penerimaan wajib diisi");
        }
        if (nomorFaktur == null || nomorFaktur.isBlank()) {
            throw new ValidasiException("Nomor faktur wajib diisi");
        }
        if (pemasok == null || pemasok.isBlank()) {
            throw new ValidasiException("Nama pemasok wajib diisi");
        }
        if (tanggal == null) {
            throw new ValidasiException("Tanggal penerimaan wajib diisi");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidasiException("Faktur harus memiliki minimal satu barang");
        }
        if (metode == null) {
            throw new ValidasiException("Metode pembayaran pemasok wajib dipilih");
        }
        if (metode == MetodePembayaran.UTANG && jatuhTempo == null) {
            throw new ValidasiException("Pembayaran utang wajib memiliki tanggal jatuh tempo");
        }
        if (pencatat == null) {
            throw new ValidasiException("Pencatat penerimaan wajib diisi");
        }
        this.id = id;
        this.nomorFaktur = nomorFaktur.trim();
        this.pemasok = pemasok.trim();
        this.tanggal = tanggal;
        this.items = new ArrayList<>(items);
        this.metode = metode;
        this.jatuhTempo = jatuhTempo;
        this.dicatatOleh = pencatat.getNama();
    }

    private BarangMasuk(String id, String nomorFaktur, String pemasok, LocalDate tanggal,
                        List<DetailBarangMasuk> items, MetodePembayaran metode,
                        LocalDate jatuhTempo, String dicatatOleh, Status status, String disetujuiOleh) {
        this.id = id;
        this.nomorFaktur = nomorFaktur;
        this.pemasok = pemasok;
        this.tanggal = tanggal;
        this.items = new ArrayList<>(items);
        this.metode = metode;
        this.jatuhTempo = jatuhTempo;
        this.dicatatOleh = dicatatOleh;
        this.status = status;
        this.disetujuiOleh = disetujuiOleh;
    }

    public String getId() {
        return id;
    }

    public String getNomorFaktur() {
        return nomorFaktur;
    }

    public String getPemasok() {
        return pemasok;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public List<DetailBarangMasuk> getItems() {
        return Collections.unmodifiableList(items);
    }

    public MetodePembayaran getMetode() {
        return metode;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public String getDicatatOleh() {
        return dicatatOleh;
    }

    public Status getStatus() {
        return status;
    }

    public String getDisetujuiOleh() {
        return disetujuiOleh;
    }

    public long totalNilai() {
        long total = 0;
        for (DetailBarangMasuk item : items) {
            total += item.getNilai();
        }
        return total;
    }

    public void setujui(Pengguna pemilik) throws ValidasiException {
        if (pemilik == null || !pemilik.memilikiPeran(Peran.PEMILIK)) {
            throw new ValidasiException("Penerimaan barang hanya dapat disetujui pemilik");
        }
        if (status != Status.MENUNGGU_PERSETUJUAN) {
            throw new ValidasiException("Penerimaan " + nomorFaktur + " sudah diproses");
        }
        this.status = Status.DISETUJUI;
        this.disetujuiOleh = pemilik.getNama();
    }

    public void tolak(Pengguna pemilik) throws ValidasiException {
        if (pemilik == null || !pemilik.memilikiPeran(Peran.PEMILIK)) {
            throw new ValidasiException("Penerimaan barang hanya dapat ditolak pemilik");
        }
        if (status != Status.MENUNGGU_PERSETUJUAN) {
            throw new ValidasiException("Penerimaan " + nomorFaktur + " sudah diproses");
        }
        this.status = Status.DITOLAK;
        this.disetujuiOleh = pemilik.getNama();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("nomorFaktur", nomorFaktur);
        data.put("pemasok", pemasok);
        data.put("tanggal", tanggal.toString());
        data.put("metode", metode.name());
        data.put("jatuhTempo", jatuhTempo == null ? null : jatuhTempo.toString());
        data.put("dicatatOleh", dicatatOleh);
        data.put("status", status.name());
        data.put("disetujuiOleh", disetujuiOleh);
        List<Map<String, Object>> daftarItem = new ArrayList<>();
        for (DetailBarangMasuk item : items) {
            daftarItem.add(item.toMap());
        }
        data.put("items", daftarItem);
        return data;
    }

    public static BarangMasuk fromMap(Map<String, Object> data) {
        List<DetailBarangMasuk> items = new ArrayList<>();
        Object daftar = data.get("items");
        if (daftar instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof Map<?, ?> m) {
                    items.add(DetailBarangMasuk.fromMap(castMap(m)));
                }
            }
        }
        return new BarangMasuk(
                String.valueOf(data.get("id")),
                String.valueOf(data.get("nomorFaktur")),
                String.valueOf(data.get("pemasok")),
                LocalDate.parse(String.valueOf(data.get("tanggal"))),
                items,
                MetodePembayaran.valueOf(String.valueOf(data.get("metode"))),
                data.get("jatuhTempo") == null ? null : LocalDate.parse(String.valueOf(data.get("jatuhTempo"))),
                String.valueOf(data.get("dicatatOleh")),
                Status.valueOf(String.valueOf(data.get("status"))),
                data.get("disetujuiOleh") == null ? null : String.valueOf(data.get("disetujuiOleh"))
        );
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Map<?, ?> peta) {
        return (Map<String, Object>) peta;
    }

    @Override
    public String toString() {
        return nomorFaktur + " - " + pemasok;
    }
}
