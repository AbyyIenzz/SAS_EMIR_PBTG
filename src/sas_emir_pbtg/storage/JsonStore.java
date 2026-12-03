package sas_emir_pbtg.storage;

import sas_emir_pbtg.model.Barang;
import sas_emir_pbtg.model.BarangMasuk;
import sas_emir_pbtg.model.KasKeluar;
import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Retur;
import sas_emir_pbtg.model.Shift;
import sas_emir_pbtg.model.Transaksi;
import sas_emir_pbtg.model.ValidasiException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JsonStore {

    @FunctionalInterface
    private interface Pembuat<T> {
        T buat(Map<String, Object> data) throws ValidasiException;
    }

    private final Path folder;

    public JsonStore(Path folder) throws ValidasiException {
        this.folder = folder;
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new ValidasiException("Gagal menyiapkan folder data: " + folder, e);
        }
    }

    public List<Pengguna> muatPengguna() throws ValidasiException {
        return baca("pengguna.json", Pengguna::fromMap);
    }

    public void simpanPengguna(List<Pengguna> daftar) throws ValidasiException {
        tulis("pengguna.json", daftar.stream().map(Pengguna::toMap).toList());
    }

    public List<Barang> muatBarang() throws ValidasiException {
        return baca("barang.json", Barang::fromMap);
    }

    public void simpanBarang(List<Barang> daftar) throws ValidasiException {
        tulis("barang.json", daftar.stream().map(Barang::toMap).toList());
    }

    public List<Transaksi> muatTransaksi() throws ValidasiException {
        return baca("transaksi.json", Transaksi::fromMap);
    }

    public void simpanTransaksi(List<Transaksi> daftar) throws ValidasiException {
        tulis("transaksi.json", daftar.stream().map(Transaksi::toMap).toList());
    }

    public List<Transaksi> muatAntrean() throws ValidasiException {
        return baca("antrean.json", Transaksi::fromMap);
    }

    public void simpanAntrean(List<Transaksi> daftar) throws ValidasiException {
        tulis("antrean.json", daftar.stream().map(Transaksi::toMap).toList());
    }

    public List<Shift> muatShift() throws ValidasiException {
        return baca("shift.json", Shift::fromMap);
    }

    public void simpanShift(List<Shift> daftar) throws ValidasiException {
        tulis("shift.json", daftar.stream().map(Shift::toMap).toList());
    }

    public List<BarangMasuk> muatBarangMasuk() throws ValidasiException {
        return baca("barangMasuk.json", BarangMasuk::fromMap);
    }

    public void simpanBarangMasuk(List<BarangMasuk> daftar) throws ValidasiException {
        tulis("barangMasuk.json", daftar.stream().map(BarangMasuk::toMap).toList());
    }

    public List<Retur> muatRetur() throws ValidasiException {
        return baca("retur.json", Retur::fromMap);
    }

    public void simpanRetur(List<Retur> daftar) throws ValidasiException {
        tulis("retur.json", daftar.stream().map(Retur::toMap).toList());
    }

    public List<KasKeluar> muatKasKeluar() throws ValidasiException {
        return baca("kasKeluar.json", KasKeluar::fromMap);
    }

    public void simpanKasKeluar(List<KasKeluar> daftar) throws ValidasiException {
        tulis("kasKeluar.json", daftar.stream().map(KasKeluar::toMap).toList());
    }

    private <T> List<T> baca(String nama, Pembuat<T> pembuat) throws ValidasiException {
        Path berkas = folder.resolve(nama);
        if (!Files.exists(berkas)) {
            return new ArrayList<>();
        }
        try {
            String isi = Files.readString(berkas, StandardCharsets.UTF_8);
            if (isi.isBlank()) {
                return new ArrayList<>();
            }
            Object hasil = JsonUtil.parse(isi);
            List<T> daftar = new ArrayList<>();
            if (hasil instanceof List<?> larik) {
                for (Object item : larik) {
                    if (item instanceof Map<?, ?> peta) {
                        daftar.add(pembuat.buat(castMap(peta)));
                    }
                }
            }
            return daftar;
        } catch (IOException | RuntimeException e) {
            throw new ValidasiException("Gagal membaca " + nama + ": " + e.getMessage(), e);
        }
    }

    private void tulis(String nama, List<Map<String, Object>> daftar) throws ValidasiException {
        Path berkas = folder.resolve(nama);
        Path sementara = folder.resolve(nama + ".tmp");
        try {
            Files.writeString(sementara, JsonUtil.toJson(daftar), StandardCharsets.UTF_8);
            try {
                Files.move(sementara, berkas, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(sementara, berkas, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            throw new ValidasiException("Gagal menyimpan " + nama + ": " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Map<?, ?> peta) {
        return (Map<String, Object>) peta;
    }
}
