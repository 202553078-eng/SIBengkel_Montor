package com.sibengkel;

import com.sibengkel.util.Koneksi;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TesKoneksi {
    public static void main(String[] args) {
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM pelanggan")) {
            rs.next();
            System.out.println("Terhubung ke database: " + c.getCatalog());
            System.out.println("Jumlah pelanggan: " + rs.getInt(1));
        } catch (SQLException e) {
            System.out.println("Gagal terhubung: " + e.getMessage());
        }
    }
}