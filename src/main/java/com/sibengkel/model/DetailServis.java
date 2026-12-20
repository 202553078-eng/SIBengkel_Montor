package com.sibengkel.model;

public class DetailServis {
    private ItemServis item;
    private int jumlah;
    private double hargaSatuan;

    public DetailServis() {
    }

    public DetailServis(ItemServis item, int jumlah) {
        setItem(item);
        setJumlah(jumlah);
        this.hargaSatuan = item.getHarga();
    }

    public double getSubtotal() {
        return item.hitungBiaya(jumlah);
    }

    public ItemServis getItem() {
        return item;
    }

    public void setItem(ItemServis item) {
        if (item == null) {
            throw new IllegalArgumentException("Item servis tidak boleh kosong");
        }
        this.item = item;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }
}