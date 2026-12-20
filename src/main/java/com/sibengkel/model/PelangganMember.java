package com.sibengkel.model;

import java.time.LocalDate;

public class PelangganMember extends Pelanggan {
    public static final double DISKON_MEMBER = 0.10;

    private String noMember;
    private LocalDate tglBergabung;

    public PelangganMember() {
        super();
    }

    public PelangganMember(int id, String nama, String noHp, String noMember, LocalDate tglBergabung) {
        super(id, nama, noHp);
        setNoMember(noMember);
        this.tglBergabung = tglBergabung;
    }

    @Override
    public double getDiskon() {
        return DISKON_MEMBER;
    }

    @Override
    public String getJenis() {
        return "MEMBER";
    }

    public String getNoMember() {
        return noMember;
    }

    public void setNoMember(String noMember) {
        if (noMember == null || noMember.trim().isEmpty()) {
            throw new IllegalArgumentException("No member tidak boleh kosong");
        }
        this.noMember = noMember.trim();
    }

    public LocalDate getTglBergabung() {
        return tglBergabung;
    }

    public void setTglBergabung(LocalDate tglBergabung) {
        this.tglBergabung = tglBergabung;
    }
}