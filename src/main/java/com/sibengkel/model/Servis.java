package com.sibengkel.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Servis {
    public static final String STATUS_PROSES = "PROSES";
    public static final String STATUS_SELESAI = "SELESAI";

    private String no;
    private LocalDate tanggal;
    private Pelanggan pelanggan;
    private Petugas petugas;
    private String platMotor;
    private String status = STATUS_PROSES;
    private final List<DetailServis> details = new ArrayList<>();

    public Servis() {
    }

    public Servis(String no, LocalDate tanggal, Pelanggan pelanggan, Petugas petugas, String platMotor) {
        setNo(no);
        this.tanggal = tanggal;
        setPelanggan(pelanggan);
        this.petugas = petugas;
        setPlatMotor(platMotor);
    }

    public void tambahDetail(ItemServis item, int jumlah) {
        tambahDetail(new DetailServis(item, jumlah));
    }

    public void tambahDetail(DetailServis detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail tidak boleh kosong");
        }
        details.add(detail);
    }

    public double getTotal() {
        double total = 0;
        for (DetailServis d : details) {
            total += d.getSubtotal();
        }
        return total;
    }

    public double getNilaiDiskon() {
        return getTotal() * pelanggan.getDiskon();
    }

    public double getTotalBayar() {
        return getTotal() - getNilaiDiskon();
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        if (no == null || no.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor servis tidak boleh kosong");
        }
        this.no = no.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan tidak boleh kosong");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public String getPlatMotor() {
        return platMotor;
    }

    public void setPlatMotor(String platMotor) {
        if (platMotor == null || platMotor.trim().isEmpty()) {
            throw new IllegalArgumentException("Plat motor tidak boleh kosong");
        }
        this.platMotor = platMotor.trim().toUpperCase();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!STATUS_PROSES.equals(status) && !STATUS_SELESAI.equals(status)) {
            throw new IllegalArgumentException("Status harus PROSES atau SELESAI");
        }
        this.status = status;
    }

    public List<DetailServis> getDetails() {
        return Collections.unmodifiableList(details);
    }
}