package com.sibengkel;

import com.sibengkel.dao.ItemServisDao;
import com.sibengkel.dao.PelangganDao;
import com.sibengkel.dao.ServisDao;
import com.sibengkel.model.ItemServis;
import com.sibengkel.model.Petugas;
import com.sibengkel.model.Pelanggan;
import com.sibengkel.model.Servis;
import com.sibengkel.service.ServisService;

import java.sql.SQLException;
import java.time.LocalDate;

public class TesServisService {
    public static void main(String[] args) {
        ItemServisDao itemDao = new ItemServisDao();
        ServisDao servisDao = new ServisDao();
        ServisService service = new ServisService();
        try {
            Pelanggan siti = new PelangganDao().cari("Siti").get(0);
            Petugas petugas = new Petugas(1, "admin", null, "Petugas Bengkel");
            ItemServis jasa = itemDao.cari("JS-001").get(0);
            ItemServis oli = itemDao.cari("SP-001").get(0);
            ItemServis ban = itemDao.cari("SP-004").get(0);

            System.out.println("Stok SP-001 awal      : " + itemDao.cari("SP-001").get(0).getStok());
            System.out.println("Jumlah servis awal    : " + servisDao.hitung());

            System.out.println("\n=== 1. Simpan servis normal (COMMIT) ===");
            Servis s1 = new Servis("BARU", LocalDate.now(), siti, petugas, "K 1111 TS");
            s1.tambahDetail(jasa, 1);
            s1.tambahDetail(oli, 2);
            service.simpanServis(s1);
            System.out.println("Tersimpan dengan no   : " + s1.getNo());
            System.out.println("Stok SP-001 sekarang  : " + itemDao.cari("SP-001").get(0).getStok());
            System.out.println("Jumlah servis         : " + servisDao.hitung());

            System.out.println("\n=== 2. Simpan servis stok kurang (ROLLBACK) ===");
            Servis s2 = new Servis("BARU", LocalDate.now(), siti, petugas, "K 2222 TS");
            s2.tambahDetail(oli, 1);
            s2.tambahDetail(ban, 999);
            try {
                service.simpanServis(s2);
            } catch (IllegalArgumentException e) {
                System.out.println("Ditolak               : " + e.getMessage());
            }
            System.out.println("Stok SP-001 (harus sama): " + itemDao.cari("SP-001").get(0).getStok());
            System.out.println("Jumlah servis (harus sama): " + servisDao.hitung());

            System.out.println("\n=== 3. Batalkan servis pertama (stok kembali) ===");
            service.batalkanServis(s1.getNo());
            System.out.println("Stok SP-001 sekarang  : " + itemDao.cari("SP-001").get(0).getStok());
            System.out.println("Jumlah servis         : " + servisDao.hitung());

            System.out.println("\n=== 4. Batalkan servis yang sudah SELESAI ===");
            try {
                service.batalkanServis("SRV-20261201-001");
            } catch (IllegalArgumentException e) {
                System.out.println("Ditolak               : " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }
}