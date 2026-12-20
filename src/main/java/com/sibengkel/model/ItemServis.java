package com.sibengkel.model;

public abstract class ItemServis {
    private String kode;
    private String nama;
    private double harga;
    private int stok;

    public ItemServis() {
    }

    public ItemServis(String kode, String nama, double harga, int stok) {
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    public abstract double hitungBiaya(int jumlah);

    public abstract boolean cukupStok(int jumlah);

    public abstract void kurangiStok(int jumlah);

    public abstract String getJenis();

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode item tidak boleh kosong");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama item tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " (" + getJenis() + ")";
    }
}