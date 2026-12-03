package sas_emir_pbtg.model;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class LayananServer {

    private boolean online = true;
    private final Set<String> kunciDiterima = new HashSet<>();
    private final Map<String, Transaksi> transaksiDiterima = new LinkedHashMap<>();

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public boolean terima(Transaksi transaksi) throws ValidasiException {
        if (!online) {
            throw new ValidasiException("Server sedang offline");
        }
        if (transaksi == null || !transaksi.isLunas()) {
            throw new ValidasiException("Server hanya menerima transaksi yang sudah lunas");
        }
        if (kunciDiterima.contains(transaksi.getIdUnik())) {
            return false;
        }
        kunciDiterima.add(transaksi.getIdUnik());
        transaksiDiterima.put(transaksi.getIdUnik(), transaksi);
        return true;
    }

    public boolean sudahMenerima(String idUnik) {
        return kunciDiterima.contains(idUnik);
    }

    public int jumlahDiterima() {
        return transaksiDiterima.size();
    }

    public Collection<Transaksi> getTransaksiDiterima() {
        return Collections.unmodifiableCollection(transaksiDiterima.values());
    }
}
