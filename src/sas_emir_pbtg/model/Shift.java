package sas_emir_pbtg.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Shift {

    private final String id;
    private final String kasirId;
    private final String kasirNama;
    private final LocalDateTime waktuBuka;
    private final long modalAwal;
    private final List<String> nomorTransaksi = new ArrayList<>();
    private LocalDateTime waktuTutup;
    private long totalPenjualanTunai;
    private long uangFisikLaci;
    private boolean terkunci;

    public Shift(String id, Pengguna kasir, LocalDateTime waktuBuka, long modalAwal) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("ID shift wajib diisi");
        }
        if (kasir == null || !kasir.memilikiPeran(Peran.KASIR, Peran.PEMILIK)) {
            throw new ValidasiException("Shift hanya dapat dibuka oleh kasir");
        }
        if (waktuBuka == null) {
            throw new ValidasiException("Waktu buka shift wajib diisi");
        }
        if (modalAwal < 0) {
            throw new ValidasiException("Modal awal tidak boleh negatif");
        }
        this.id = id;
        this.kasirId = kasir.getId();
        this.kasirNama = kasir.getNama();
        this.waktuBuka = waktuBuka;
        this.modalAwal = modalAwal;
    }

    private Shift(String id, String kasirId, String kasirNama, LocalDateTime waktuBuka,
                  LocalDateTime waktuTutup, long modalAwal, long totalPenjualanTunai,
                  long uangFisikLaci, boolean terkunci) {
        this.id = id;
        this.kasirId = kasirId;
        this.kasirNama = kasirNama;
        this.waktuBuka = waktuBuka;
        this.waktuTutup = waktuTutup;
        this.modalAwal = modalAwal;
        this.totalPenjualanTunai = totalPenjualanTunai;
        this.uangFisikLaci = uangFisikLaci;
        this.terkunci = terkunci;
    }

    public String getId() {
        return id;
    }

    public String getKasirId() {
        return kasirId;
    }

    public String getKasirNama() {
        return kasirNama;
    }

    public LocalDateTime getWaktuBuka() {
        return waktuBuka;
    }

    public LocalDateTime getWaktuTutup() {
        return waktuTutup;
    }

    public long getModalAwal() {
        return modalAwal;
    }

    public long getTotalPenjualanTunai() {
        return totalPenjualanTunai;
    }

    public long getUangFisikLaci() {
        return uangFisikLaci;
    }

    public boolean isTerkunci() {
        return terkunci;
    }

    public boolean isTerbuka() {
        return !terkunci;
    }

    public List<String> getNomorTransaksi() {
        return Collections.unmodifiableList(nomorTransaksi);
    }

    public void catatTransaksi(String nomor) {
        if (nomor != null && !nomorTransaksi.contains(nomor)) {
            nomorTransaksi.add(nomor);
        }
    }

    public void tambahPenjualanTunai(long nominal) throws ValidasiException {
        if (terkunci) {
            throw new ValidasiException("Shift sudah dikunci");
        }
        if (nominal < 0) {
            throw new ValidasiException("Nominal penjualan tidak boleh negatif");
        }
        this.totalPenjualanTunai += nominal;
    }

    public long hitungSelisih(long uangFisik) {
        return uangFisik - (modalAwal + totalPenjualanTunai);
    }

    public long hitungSelisih() {
        return hitungSelisih(uangFisikLaci);
    }

    public void tutup(long uangFisik, LocalDateTime waktu) throws ValidasiException {
        if (terkunci) {
            throw new ValidasiException("Shift sudah ditutup dan dikunci");
        }
        if (uangFisik < 0) {
            throw new ValidasiException("Uang fisik laci tidak boleh negatif");
        }
        if (waktu == null) {
            throw new ValidasiException("Waktu tutup shift wajib diisi");
        }
        this.uangFisikLaci = uangFisik;
        this.waktuTutup = waktu;
        this.terkunci = true;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("kasirId", kasirId);
        data.put("kasirNama", kasirNama);
        data.put("waktuBuka", waktuBuka.toString());
        data.put("waktuTutup", waktuTutup == null ? null : waktuTutup.toString());
        data.put("modalAwal", modalAwal);
        data.put("totalPenjualanTunai", totalPenjualanTunai);
        data.put("uangFisikLaci", uangFisikLaci);
        data.put("terkunci", terkunci);
        data.put("nomorTransaksi", new ArrayList<>(nomorTransaksi));
        return data;
    }

    public static Shift fromMap(Map<String, Object> data) {
        Shift s = new Shift(
                String.valueOf(data.get("id")),
                String.valueOf(data.get("kasirId")),
                String.valueOf(data.get("kasirNama")),
                LocalDateTime.parse(String.valueOf(data.get("waktuBuka"))),
                data.get("waktuTutup") == null ? null : LocalDateTime.parse(String.valueOf(data.get("waktuTutup"))),
                FormatUang.dariMap(data, "modalAwal"),
                FormatUang.dariMap(data, "totalPenjualanTunai"),
                FormatUang.dariMap(data, "uangFisikLaci"),
                FormatUang.dariMapBool(data, "terkunci")
        );
        Object daftar = data.get("nomorTransaksi");
        if (daftar instanceof List<?> list) {
            for (Object o : list) {
                s.nomorTransaksi.add(String.valueOf(o));
            }
        }
        return s;
    }
}
