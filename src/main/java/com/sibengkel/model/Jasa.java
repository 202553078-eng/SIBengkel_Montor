package com.sibengkel.model;

public class Jasa extends ItemServis {

    public Jasa() {
        super();
    }

    public Jasa(String kode, String nama, double tarif) {
        super(kode, nama, tarif, 0);
    }

    @Override
    public double hitungBiaya(int jumlah) {
        return getHarga() * jumlah;
    }

    @Override
    public boolean cukupStok(int jumlah) {
        return true;
    }

    @Override
    public void kurangiStok(int jumlah) {
        // jasa tidak mengurangi stok
    }

    @Override
    public String getJenis() {
        return "JASA";
    }
}