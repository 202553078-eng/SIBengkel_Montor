package com.sibengkel.model;

public class Sparepart extends ItemServis {

    public Sparepart() {
        super();
    }

    public Sparepart(String kode, String nama, double harga, int stok) {
        super(kode, nama, harga, stok);
    }

    @Override
    public double hitungBiaya(int jumlah) {
        return getHarga() * jumlah;
    }

    @Override
    public boolean cukupStok(int jumlah) {
        return jumlah > 0 && getStok() >= jumlah;
    }

    @Override
    public void kurangiStok(int jumlah) {
        if (!cukupStok(jumlah)) {
            throw new IllegalArgumentException(
                    "Stok " + getNama() + " tidak cukup (tersedia " + getStok() + ", diminta " + jumlah + ")");
        }
        setStok(getStok() - jumlah);
    }

    @Override
    public String getJenis() {
        return "SPAREPART";
    }
}