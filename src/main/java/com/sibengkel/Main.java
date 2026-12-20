package com.sibengkel;

import com.sibengkel.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Petugas petugas = new Petugas(1, "admin", "admin123", "Petugas Bengkel");

        List<Pelanggan> daftarPelanggan = new ArrayList<>();
        daftarPelanggan.add(new PelangganReguler(1, "Budi Santoso", "081234567890", "Kudus"));
        daftarPelanggan.add(new PelangganMember(2, "Siti Aminah", "085678901234", "MBR-001", LocalDate.of(2026, 1, 10)));

        List<ItemServis> daftarItem = new ArrayList<>();
        daftarItem.add(new Jasa("JS-001", "Ganti Oli", 25000));
        daftarItem.add(new Jasa("JS-002", "Tune Up", 75000));
        daftarItem.add(new Sparepart("SP-001", "Oli Mesin 0.8L", 45000, 20));
        daftarItem.add(new Sparepart("SP-002", "Kampas Rem Depan", 60000, 10));

        System.out.println("=== Dynamic binding: diskon per pelanggan ===");
        for (Pelanggan p : daftarPelanggan) {
            System.out.printf("%-25s diskon %.0f%%%n", p, p.getDiskon() * 100);
        }

        System.out.println("\n=== Dynamic binding: biaya 2 unit tiap item ===");
        for (ItemServis i : daftarItem) {
            System.out.printf("%-35s Rp%,.0f%n", i, i.hitungBiaya(2));
        }

        System.out.println("\n=== Transaksi servis ===");
        for (Pelanggan p : daftarPelanggan) {
            Servis s = new Servis("SRV-" + p.getId(), LocalDate.now(), p, petugas, "K 1234 AB");
            s.tambahDetail(daftarItem.get(0), 1);
            s.tambahDetail(new DetailServis(daftarItem.get(2), 1));
            s.tambahDetail(daftarItem.get(3), 2);

            System.out.println(s.getNo() + " | " + p.getNama() + " (" + p.getJenis() + ")");
            for (DetailServis d : s.getDetails()) {
                System.out.printf("  %-30s x%d  Rp%,.0f%n", d.getItem().getNama(), d.getJumlah(), d.getSubtotal());
            }
            System.out.printf("  Total       : Rp%,.0f%n", s.getTotal());
            System.out.printf("  Diskon      : Rp%,.0f%n", s.getNilaiDiskon());
            System.out.printf("  Total bayar : Rp%,.0f%n%n", s.getTotalBayar());
        }

        System.out.println("=== Validasi encapsulation ===");
        try {
            new Sparepart("SP-999", "Busi", 15000, -1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
        try {
            new PelangganReguler(3, "  ", "081234567890", "-");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }
}