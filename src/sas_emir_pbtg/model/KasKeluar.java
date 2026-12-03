package sas_emir_pbtg.model;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class KasKeluar {

    public enum Status {
        MENUNGGU_PERSETUJUAN,
        DISETUJUI,
        DITOLAK
    }

    private final String id;
    private final String shiftId;
    private final String keterangan;
    private final long nominal;
    private final LocalDateTime waktu;
    private final String diajukanOleh;
    private Status status = Status.MENUNGGU_PERSETUJUAN;
    private String disetujuiOleh;

    public KasKeluar(String id, String shiftId, String keterangan, long nominal,
                     LocalDateTime waktu, Pengguna pengaju) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("ID kas keluar wajib diisi");
        }
        if (shiftId == null || shiftId.isBlank()) {
            throw new ValidasiException("Kas keluar wajib terkait shift yang terbuka");
        }
        if (keterangan == null || keterangan.isBlank()) {
            throw new ValidasiException("Keterangan kas keluar wajib diisi");
        }
        if (nominal <= 0) {
            throw new ValidasiException("Nominal kas keluar harus positif");
        }
        if (waktu == null) {
            throw new ValidasiException("Waktu kas keluar wajib diisi");
        }
        if (pengaju == null) {
            throw new ValidasiException("Pengaju kas keluar wajib diisi");
        }
        this.id = id;
        this.shiftId = shiftId;
        this.keterangan = keterangan.trim();
        this.nominal = nominal;
        this.waktu = waktu;
        this.diajukanOleh = pengaju.getNama();
    }

    private KasKeluar(String id, String shiftId, String keterangan, long nominal,
                      LocalDateTime waktu, String diajukanOleh, Status status, String disetujuiOleh) {
        this.id = id;
        this.shiftId = shiftId;
        this.keterangan = keterangan;
        this.nominal = nominal;
        this.waktu = waktu;
        this.diajukanOleh = diajukanOleh;
        this.status = status;
        this.disetujuiOleh = disetujuiOleh;
    }

    public String getId() {
        return id;
    }

    public String getShiftId() {
        return shiftId;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public long getNominal() {
        return nominal;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public String getDiajukanOleh() {
        return diajukanOleh;
    }

    public Status getStatus() {
        return status;
    }

    public String getDisetujuiOleh() {
        return disetujuiOleh;
    }

    public void setujui(Pengguna pemilik) throws ValidasiException {
        if (pemilik == null || !pemilik.memilikiPeran(Peran.PEMILIK)) {
            throw new ValidasiException("Kas keluar hanya dapat disetujui pemilik");
        }
        if (status != Status.MENUNGGU_PERSETUJUAN) {
            throw new ValidasiException("Pengajuan kas keluar sudah diproses");
        }
        this.status = Status.DISETUJUI;
        this.disetujuiOleh = pemilik.getNama();
    }

    public void tolak(Pengguna pemilik) throws ValidasiException {
        if (pemilik == null || !pemilik.memilikiPeran(Peran.PEMILIK)) {
            throw new ValidasiException("Kas keluar hanya dapat ditolak pemilik");
        }
        if (status != Status.MENUNGGU_PERSETUJUAN) {
            throw new ValidasiException("Pengajuan kas keluar sudah diproses");
        }
        this.status = Status.DITOLAK;
        this.disetujuiOleh = pemilik.getNama();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("shiftId", shiftId);
        data.put("keterangan", keterangan);
        data.put("nominal", nominal);
        data.put("waktu", waktu.toString());
        data.put("diajukanOleh", diajukanOleh);
        data.put("status", status.name());
        data.put("disetujuiOleh", disetujuiOleh);
        return data;
    }

    public static KasKeluar fromMap(Map<String, Object> data) {
        return new KasKeluar(
                String.valueOf(data.get("id")),
                String.valueOf(data.get("shiftId")),
                String.valueOf(data.get("keterangan")),
                FormatUang.dariMap(data, "nominal"),
                LocalDateTime.parse(String.valueOf(data.get("waktu"))),
                String.valueOf(data.get("diajukanOleh")),
                Status.valueOf(String.valueOf(data.get("status"))),
                data.get("disetujuiOleh") == null ? null : String.valueOf(data.get("disetujuiOleh"))
        );
    }
}
