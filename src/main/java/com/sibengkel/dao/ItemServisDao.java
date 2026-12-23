package com.sibengkel.dao;

import com.sibengkel.model.ItemServis;
import com.sibengkel.model.Jasa;
import com.sibengkel.model.Sparepart;
import com.sibengkel.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemServisDao implements Dao<ItemServis> {

    private static final String SQL_INSERT =
            "INSERT INTO item_servis (kode, nama, jenis, harga, stok) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE item_servis SET nama = ?, jenis = ?, harga = ?, stok = ? WHERE kode = ?";
    private static final String SQL_DELETE = "DELETE FROM item_servis WHERE kode = ?";

    @Override
    public void simpan(ItemServis item) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setString(1, item.getKode());
            ps.setString(2, item.getNama());
            ps.setString(3, item.getJenis());
            ps.setDouble(4, item.getHarga());
            ps.setInt(5, item.getStok());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(ItemServis item) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, item.getNama());
            ps.setString(2, item.getJenis());
            ps.setDouble(3, item.getHarga());
            ps.setInt(4, item.getStok());
            ps.setString(5, item.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(ItemServis item) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setString(1, item.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<ItemServis> semua() throws SQLException {
        return ambil("SELECT * FROM item_servis ORDER BY kode");
    }

    // Overloading (F1)
    public List<ItemServis> cari(String kata) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil("SELECT * FROM item_servis WHERE nama LIKE ? OR kode LIKE ? ORDER BY kode", pola, pola);
    }

    public List<ItemServis> cari(String kata, String jenis) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil("SELECT * FROM item_servis WHERE (nama LIKE ? OR kode LIKE ?) AND jenis = ? ORDER BY kode",
                pola, pola, jenis);
    }

    private List<ItemServis> ambil(String sql, String... parameter) throws SQLException {
        List<ItemServis> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setString(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    private ItemServis petakan(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        double harga = rs.getDouble("harga");
        if ("JASA".equals(rs.getString("jenis"))) {
            return new Jasa(kode, nama, harga);
        }
        return new Sparepart(kode, nama, harga, rs.getInt("stok"));
    }

        // Memakai Connection dari luar supaya ikut dalam transaksi yang sama
    public ItemServis ambil(Connection c, String kode) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM item_servis WHERE kode = ?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakan(rs);
                }
            }
        }
        throw new IllegalArgumentException("Item " + kode + " tidak ditemukan");
    }

    public void ubahStok(Connection c, ItemServis item) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE item_servis SET stok = ? WHERE kode = ?")) {
            ps.setInt(1, item.getStok());
            ps.setString(2, item.getKode());
            ps.executeUpdate();
        }
    }
}