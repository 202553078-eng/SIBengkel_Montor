package com.sibengkel.dao;

import com.sibengkel.model.DetailServis;
import com.sibengkel.model.Servis;
import com.sibengkel.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ServisDao {

    public String nomorBaru(Connection c, LocalDate tanggal) throws SQLException {
        String prefix = "SRV-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        try (PreparedStatement ps = c.prepareStatement("SELECT MAX(no) FROM servis WHERE no LIKE ?")) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String maks = rs.getString(1);
                int urut = maks == null ? 1 : Integer.parseInt(maks.substring(prefix.length())) + 1;
                return prefix + String.format("%03d", urut);
            }
        }
    }

    public void simpanHeader(Connection c, Servis s) throws SQLException {
        String sql = "INSERT INTO servis (no, tanggal, id_pelanggan, id_petugas, plat_motor, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNo());
            ps.setDate(2, Date.valueOf(s.getTanggal()));
            ps.setInt(3, s.getPelanggan().getId());
            ps.setInt(4, s.getPetugas().getId());
            ps.setString(5, s.getPlatMotor());
            ps.setString(6, s.getStatus());
            ps.executeUpdate();
        }
    }

    public void simpanDetail(Connection c, String noServis, DetailServis d) throws SQLException {
        String sql = "INSERT INTO detail_servis (no_servis, kode_item, jumlah, harga_satuan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noServis);
            ps.setString(2, d.getItem().getKode());
            ps.setInt(3, d.getJumlah());
            ps.setDouble(4, d.getHargaSatuan());
            ps.executeUpdate();
        }
    }

    public String statusDari(Connection c, String no) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT status FROM servis WHERE no = ?")) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    // Stok sparepart dikembalikan sebesar jumlah pada detail servis
    public void kembalikanStok(Connection c, String no) throws SQLException {
        String sql = "UPDATE item_servis i JOIN detail_servis d ON d.kode_item = i.kode "
                + "SET i.stok = i.stok + d.jumlah WHERE d.no_servis = ? AND i.jenis = 'SPAREPART'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.executeUpdate();
        }
    }

    public void hapus(Connection c, String no) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM servis WHERE no = ?")) {
            ps.setString(1, no);
            ps.executeUpdate();
        }
    }

    public void ubahStatus(String no, String status) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE servis SET status = ? WHERE no = ?")) {
            ps.setString(1, status);
            ps.setString(2, no);
            ps.executeUpdate();
        }
    }

    public int hitung() throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM servis");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

        /** Daftar ringkas semua servis untuk ditampilkan di tabel. */
    public List<Object[]> daftar() throws SQLException {
        String sql = "SELECT s.no, s.tanggal, p.nama, s.plat_motor, u.nama AS petugas, s.status, "
                   + "COALESCE(SUM(d.jumlah * d.harga_satuan), 0) AS total "
                   + "FROM servis s "
                   + "JOIN pelanggan p ON p.id = s.id_pelanggan "
                   + "JOIN petugas u ON u.id = s.id_petugas "
                   + "LEFT JOIN detail_servis d ON d.no_servis = s.no "
                   + "GROUP BY s.no, s.tanggal, p.nama, s.plat_motor, u.nama, s.status "
                   + "ORDER BY s.tanggal DESC, s.no DESC";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Object[]{rs.getString("no"), rs.getDate("tanggal"), rs.getString("nama"),
                        rs.getString("plat_motor"), rs.getString("petugas"), rs.getString("status"),
                        rs.getDouble("total")});
            }
        }
        return hasil;
    }

        /** Rekap per pelanggan pada periode: nama, jenis, jml servis, jml item, total. */
    public List<Object[]> rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT p.nama, p.jenis, COUNT(DISTINCT s.no) AS jml_servis, "
                   + "SUM(d.jumlah) AS jml_item, SUM(d.jumlah * d.harga_satuan) AS total "
                   + "FROM servis s "
                   + "JOIN pelanggan p ON p.id = s.id_pelanggan "
                   + "JOIN detail_servis d ON d.no_servis = s.no "
                   + "WHERE s.tanggal BETWEEN ? AND ? "
                   + "GROUP BY p.id, p.nama, p.jenis "
                   + "ORDER BY total DESC";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[]{rs.getString(1), rs.getString(2),
                            rs.getInt(3), rs.getInt(4), rs.getDouble(5)});
                }
            }
        }
        return hasil;
    }
}