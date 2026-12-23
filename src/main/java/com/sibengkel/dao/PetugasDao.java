package com.sibengkel.dao;

import com.sibengkel.model.Petugas;
import com.sibengkel.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDao {

    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama FROM petugas "
                + "WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"),
                            null, rs.getString("nama"));
                }
            }
        }
        return null;
    }
}