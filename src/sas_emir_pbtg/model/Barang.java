package sas_emir_pbtg.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Barang {

    private final String kode;
    private String nama;
    private long hargaBeli;
    private long hargaJual;
    private int stok;
    private int stokMinimum;
    private boolean hargaKhususDisetujui;
    private String kategori;
    private String satuan;
    private boolean aktif;

    public Barang(String kode, String nama, long hargaBeli, long hargaJual,
                  int stok, int stokMinimum, boolean disetujuiPemilik) throws ValidasiException {
        this(kode, nama, hargaBeli, hargaJual, stok, stokMinimum, disetujuiPemilik,
                "Umum", "pcs", true);
    }

    public Barang(String kode, String nama, long hargaBeli, long hargaJual,
                  int stok, int stokMinimum, boolean disetujuiPemilik,
                  String kategori, String satuan, boolean aktif) throws ValidasiException {
        if (kode == null || kode.isBlank()) {
            throw new ValidasiException("Kode barang wajib diisi");
        }
        if (nama == null || nama.isBlank()) {
            throw new ValidasiException("Nama barang wajib diisi");
        }
        if (hargaBeli < 0 || hargaJual < 0) {
            throw new ValidasiException("Harga tidak boleh negatif");
        }
        if (hargaJual < hargaBeli && !disetujuiPemilik) {
            throw new ValidasiException("Harga jual tidak boleh lebih rendah dari harga beli tanpa persetujuan pemilik");
        }
        if (stok < 0 || stokMinimum < 0) {
            throw new ValidasiException("Stok dan stok minimum tidak boleh negatif");
        }
        this.kode = kode.trim();
        this.nama = nama.trim();
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.hargaKhususDisetujui = disetujuiPemilik;
        this.kategori = kategori == null || kategori.isBlank() ? "Umum" : kategori.trim();
        this.satuan = satuan == null || satuan.isBlank() ? "pcs" : satuan.trim();
        this.aktif = aktif;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public long getHargaBeli() {
        return hargaBeli;
    }

    public long getHargaJual() {
        return hargaJual;
    }

    public int getStok() {
        return stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public boolean isHargaKhususDisetujui() {
        return hargaKhususDisetujui;
    }

    public String getKategori() {
        return kategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void ubahAtribut(String kategoriBaru, String satuanBaru, boolean aktifBaru)
            throws ValidasiException {
        if (kategoriBaru == null || kategoriBaru.isBlank()) {
            throw new ValidasiException("Kategori wajib diisi");
        }
        if (satuanBaru == null || satuanBaru.isBlank()) {
            throw new ValidasiException("Satuan wajib diisi");
        }
        this.kategori = kategoriBaru.trim();
        this.satuan = satuanBaru.trim();
        this.aktif = aktifBaru;
    }

    public void ubahData(String namaBaru, long beliBaru, long jualBaru,
                         int minimumBaru, boolean persetujuanPemilik) throws ValidasiException {
        if (namaBaru == null || namaBaru.isBlank()) {
            throw new ValidasiException("Nama barang wajib diisi");
        }
        if (beliBaru < 0 || jualBaru < 0) {
            throw new ValidasiException("Harga tidak boleh negatif");
        }
        if (jualBaru < beliBaru && !persetujuanPemilik) {
            throw new ValidasiException("Harga jual tidak boleh lebih rendah dari harga beli tanpa persetujuan pemilik");
        }
        if (minimumBaru < 0) {
            throw new ValidasiException("Stok minimum tidak boleh negatif");
        }
        this.nama = namaBaru.trim();
        this.hargaBeli = beliBaru;
        this.hargaJual = jualBaru;
        this.stokMinimum = minimumBaru;
        this.hargaKhususDisetujui = persetujuanPemilik;
    }

    public void tambahStok(int jumlah) throws ValidasiException {
        if (jumlah <= 0) {
            throw new ValidasiException("Jumlah penambahan stok harus positif");
        }
        this.stok += jumlah;
    }

    public void kurangiStok(int jumlah) throws ValidasiException {
        if (jumlah <= 0) {
            throw new ValidasiException("Jumlah pengurangan stok harus positif");
        }
        if (jumlah > stok) {
            throw new ValidasiException("Stok " + nama + " tidak mencukupi. Tersedia: " + stok);
        }
        this.stok -= jumlah;
    }

    public boolean stokMenipis() {
        return stok < stokMinimum;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kode", kode);
        data.put("nama", nama);
        data.put("hargaBeli", hargaBeli);
        data.put("hargaJual", hargaJual);
        data.put("stok", stok);
        data.put("stokMinimum", stokMinimum);
        data.put("hargaKhususDisetujui", hargaKhususDisetujui);
        data.put("kategori", kategori);
        data.put("satuan", satuan);
        data.put("aktif", aktif);
        return data;
    }

    public static Barang fromMap(Map<String, Object> data) throws ValidasiException {
        return new Barang(
                String.valueOf(data.get("kode")),
                String.valueOf(data.get("nama")),
                FormatUang.dariMap(data, "hargaBeli"),
                FormatUang.dariMap(data, "hargaJual"),
                FormatUang.dariMapInt(data, "stok"),
                FormatUang.dariMapInt(data, "stokMinimum"),
                FormatUang.dariMapBool(data, "hargaKhususDisetujui"),
                data.get("kategori") == null ? "Umum" : String.valueOf(data.get("kategori")),
                data.get("satuan") == null ? "pcs" : String.valueOf(data.get("satuan")),
                !data.containsKey("aktif") || FormatUang.dariMapBool(data, "aktif")
        );
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
