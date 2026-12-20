package com.sibengkel.model;

public abstract class Pelanggan {
    private int id;
    private String nama;
    private String noHp;

    public Pelanggan() {
    }

    public Pelanggan(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public abstract double getDiskon();

    public abstract String getJenis();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.matches("\\d{9,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 9-15 digit");
        }
        this.noHp = noHp;
    }

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}