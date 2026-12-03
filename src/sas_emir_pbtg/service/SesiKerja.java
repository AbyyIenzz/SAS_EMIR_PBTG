package sas_emir_pbtg.service;

import sas_emir_pbtg.model.Pengguna;
import sas_emir_pbtg.model.Shift;
import sas_emir_pbtg.model.Transaksi;

public class SesiKerja {

    private Pengguna pengguna;
    private Shift shift;
    private Transaksi transaksi;

    public Pengguna getPengguna() {
        return pengguna;
    }

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
    }

    public Shift getShift() {
        return shift;
    }

    public void setShift(Shift shift) {
        this.shift = shift;
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }

    public void setTransaksi(Transaksi transaksi) {
        this.transaksi = transaksi;
    }

    public void keluar() {
        this.pengguna = null;
        this.shift = null;
        this.transaksi = null;
    }
}
