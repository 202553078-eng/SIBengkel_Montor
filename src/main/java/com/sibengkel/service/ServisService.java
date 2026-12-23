package com.sibengkel.service;

import com.sibengkel.dao.ItemServisDao;
import com.sibengkel.dao.ServisDao;
import com.sibengkel.model.DetailServis;
import com.sibengkel.model.ItemServis;
import com.sibengkel.model.Servis;
import com.sibengkel.util.Koneksi;

import java.sql.Connection;
import java.sql.SQLException;

public class ServisService {
    private final ServisDao servisDao = new ServisDao();
    private final ItemServisDao itemDao = new ItemServisDao();

    public void simpanServis(Servis servis) throws SQLException {
        if (servis.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Servis harus memiliki minimal satu item");
        }
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                servis.setNo(servisDao.nomorBaru(c, servis.getTanggal()));
                servisDao.simpanHeader(c, servis);
                for (DetailServis d : servis.getDetails()) {
                    // Ambil data stok terbaru dari database, di dalam transaksi yang sama
                    ItemServis item = itemDao.ambil(c, d.getItem().getKode());
                    if (!item.cukupStok(d.getJumlah())) {
                        throw new IllegalArgumentException("Stok " + item.getNama()
                                + " tidak cukup (tersedia " + item.getStok() + ", diminta " + d.getJumlah() + ")");
                    }
                    item.kurangiStok(d.getJumlah());
                    itemDao.ubahStok(c, item);
                    servisDao.simpanDetail(c, servis.getNo(), d);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public void batalkanServis(String no) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                String status = servisDao.statusDari(c, no);
                if (status == null) {
                    throw new IllegalArgumentException("Servis " + no + " tidak ditemukan");
                }
                if (Servis.STATUS_SELESAI.equals(status)) {
                    throw new IllegalArgumentException("Servis yang sudah selesai tidak bisa dibatalkan");
                }
                servisDao.kembalikanStok(c, no);
                servisDao.hapus(c, no);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public void tandaiSelesai(String no) throws SQLException {
        servisDao.ubahStatus(no, Servis.STATUS_SELESAI);
    }
}