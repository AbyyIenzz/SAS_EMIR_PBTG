package sas_emir_pbtg.model;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class Retur {

    public enum Kondisi {
        LAYAK_JUAL,
        RUSAK
    }

    public enum Status {
        MENUNGGU_PERSETUJUAN,
        DISETUJUI,
        DITOLAK
    }

    private final String id;
    private final String nomorTransaksi;
    private final String kodeBarang;
    private final int jumlah;
    private final Kondisi kondisi;
    private final LocalDate tanggalRetur;
    private final String alasan;
    private final long nominal;
    private Status status = Status.MENUNGGU_PERSETUJUAN;
    private String disetujuiOleh;

    public Retur(String id, String nomorTransaksi, String kodeBarang, int jumlah,
                 Kondisi kondisi, LocalDate tanggalRetur, String alasan, long nominal)
            throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("ID retur wajib diisi");
        }
        if (nomorTransaksi == null || nomorTransaksi.isBlank()) {
            throw new ValidasiException("Retur wajib menyertakan nomor transaksi");
        }
        if (kodeBarang == null || kodeBarang.isBlank()) {
            throw new ValidasiException("Retur wajib menyebutkan kode barang");
        }
        if (jumlah <= 0) {
            throw new ValidasiException("Jumlah barang diretur harus positif");
        }
        if (kondisi == null) {
            throw new ValidasiException("Kondisi barang retur wajib dipilih");
        }
        if (tanggalRetur == null) {
            throw new ValidasiException("Tanggal retur wajib diisi");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new ValidasiException("Alasan retur wajib diisi");
        }
        if (nominal <= 0) {
            throw new ValidasiException("Nominal retur harus positif");
        }
        this.id = id;
        this.nomorTransaksi = nomorTransaksi;
        this.kodeBarang = kodeBarang;
        this.jumlah = jumlah;
        this.kondisi = kondisi;
        this.tanggalRetur = tanggalRetur;
        this.alasan = alasan;
        this.nominal = nominal;
    }

    private Retur(String id, String nomorTransaksi, String kodeBarang, int jumlah,
                  Kondisi kondisi, LocalDate tanggalRetur, String alasan, long nominal,
                  Status status, String disetujuiOleh) {
        this.id = id;
        this.nomorTransaksi = nomorTransaksi;
        this.kodeBarang = kodeBarang;
        this.jumlah = jumlah;
        this.kondisi = kondisi;
        this.tanggalRetur = tanggalRetur;
        this.alasan = alasan;
        this.nominal = nominal;
        this.status = status;
        this.disetujuiOleh = disetujuiOleh;
    }

    public String getId() {
        return id;
    }

    public String getNomorTransaksi() {
        return nomorTransaksi;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public Kondisi getKondisi() {
        return kondisi;
    }

    public LocalDate getTanggalRetur() {
        return tanggalRetur;
    }

    public String getAlasan() {
        return alasan;
    }

    public long getNominal() {
        return nominal;
    }

    public Status getStatus() {
        return status;
    }

    public String getDisetujuiOleh() {
        return disetujuiOleh;
    }

    public long getKerugian() {
        return kondisi == Kondisi.RUSAK && status == Status.DISETUJUI ? nominal : 0;
    }

    public void setujui(Pengguna pemilik) throws ValidasiException {
        if (pemilik == null || !pemilik.memilikiPeran(Peran.PEMILIK)) {
            throw new ValidasiException("Retur hanya dapat disetujui pemilik");
        }
        if (status != Status.MENUNGGU_PERSETUJUAN) {
            throw new ValidasiException("Retur untuk " + nomorTransaksi + " sudah diproses");
        }
        this.status = Status.DISETUJUI;
        this.disetujuiOleh = pemilik.getNama();
    }

    public void tolak(Pengguna pemilik) throws ValidasiException {
        if (pemilik == null || !pemilik.memilikiPeran(Peran.PEMILIK)) {
            throw new ValidasiException("Retur hanya dapat ditolak pemilik");
        }
        if (status != Status.MENUNGGU_PERSETUJUAN) {
            throw new ValidasiException("Retur untuk " + nomorTransaksi + " sudah diproses");
        }
        this.status = Status.DITOLAK;
        this.disetujuiOleh = pemilik.getNama();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("nomorTransaksi", nomorTransaksi);
        data.put("kodeBarang", kodeBarang);
        data.put("jumlah", jumlah);
        data.put("kondisi", kondisi.name());
        data.put("tanggalRetur", tanggalRetur.toString());
        data.put("alasan", alasan);
        data.put("nominal", nominal);
        data.put("status", status.name());
        data.put("disetujuiOleh", disetujuiOleh);
        return data;
    }

    public static Retur fromMap(Map<String, Object> data) {
        return new Retur(
                String.valueOf(data.get("id")),
                String.valueOf(data.get("nomorTransaksi")),
                String.valueOf(data.get("kodeBarang")),
                FormatUang.dariMapInt(data, "jumlah"),
                Kondisi.valueOf(String.valueOf(data.get("kondisi"))),
                LocalDate.parse(String.valueOf(data.get("tanggalRetur"))),
                String.valueOf(data.get("alasan")),
                FormatUang.dariMap(data, "nominal"),
                Status.valueOf(String.valueOf(data.get("status"))),
                data.get("disetujuiOleh") == null ? null : String.valueOf(data.get("disetujuiOleh"))
        );
    }
}
