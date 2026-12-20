package com.sibengkel.dao;

import com.sibengkel.model.Pelanggan;
import com.sibengkel.model.PelangganMember;
import com.sibengkel.model.PelangganReguler;
import com.sibengkel.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PelangganDao implements Dao<Pelanggan> {

    private static final String SQL_INSERT =
            "INSERT INTO pelanggan (nama, no_hp, jenis, alamat, no_member, tgl_bergabung) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE pelanggan SET nama = ?, no_hp = ?, jenis = ?, alamat = ?, "
            + "no_member = ?, tgl_bergabung = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM pelanggan WHERE id = ?";

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, p);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            isiParameter(ps, p);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> semua() throws SQLException {
        return ambil("SELECT * FROM pelanggan ORDER BY id");
    }

    // Overloading (F1): cari berdasarkan kata kunci saja
    public List<Pelanggan> cari(String kata) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil("SELECT * FROM pelanggan WHERE nama LIKE ? OR no_hp LIKE ? ORDER BY id", pola, pola);
    }

    // Overloading (F1): cari berdasarkan kata kunci dan jenis
    public List<Pelanggan> cari(String kata, String jenis) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil("SELECT * FROM pelanggan WHERE (nama LIKE ? OR no_hp LIKE ?) AND jenis = ? ORDER BY id",
                pola, pola, jenis);
    }

    private List<Pelanggan> ambil(String sql, String... parameter) throws SQLException {
        List<Pelanggan> hasil = new ArrayList<>();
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

    private void isiParameter(PreparedStatement ps, Pelanggan p) throws SQLException {
        String alamat = null;
        String noMember = null;
        LocalDate tglBergabung = null;
        if (p instanceof PelangganReguler r) {
            alamat = r.getAlamat();
        } else if (p instanceof PelangganMember m) {
            noMember = m.getNoMember();
            tglBergabung = m.getTglBergabung();
        }
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoHp());
        ps.setString(3, p.getJenis());
        ps.setString(4, alamat);
        ps.setString(5, noMember);
        ps.setDate(6, tglBergabung == null ? null : Date.valueOf(tglBergabung));
    }

    private Pelanggan petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        if ("MEMBER".equals(rs.getString("jenis"))) {
            Date tgl = rs.getDate("tgl_bergabung");
            return new PelangganMember(id, nama, noHp, rs.getString("no_member"),
                    tgl == null ? null : tgl.toLocalDate());
        }
        return new PelangganReguler(id, nama, noHp, rs.getString("alamat"));
    }
}