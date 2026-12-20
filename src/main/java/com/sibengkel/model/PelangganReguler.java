package com.sibengkel.model;

public class PelangganReguler extends Pelanggan {
    public static final double DISKON_REGULER = 0.0;

    private String alamat;

    public PelangganReguler() {
        super();
    }

    public PelangganReguler(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp);
        this.alamat = alamat;
    }

    @Override
    public double getDiskon() {
        return DISKON_REGULER;
    }

    @Override
    public String getJenis() {
        return "REGULER";
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}