package com.sibengkel;

import com.sibengkel.dao.PelangganDao;
import com.sibengkel.model.Pelanggan;

import java.sql.SQLException;

public class TesPelangganDao {
    public static void main(String[] args) {
        PelangganDao dao = new PelangganDao();
        try {
            System.out.println("=== Semua pelanggan ===");
            for (Pelanggan p : dao.semua()) {
                System.out.printf("%d  %-15s %-8s diskon %.0f%%%n",
                        p.getId(), p.getNama(), p.getJenis(), p.getDiskon() * 100);
            }
            System.out.println("\n=== Cari 'sit' ===");
            for (Pelanggan p : dao.cari("sit")) {
                System.out.println(p);
            }
            System.out.println("\n=== Cari 'a' khusus MEMBER ===");
            for (Pelanggan p : dao.cari("a", "MEMBER")) {
                System.out.println(p);
            }
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }
}