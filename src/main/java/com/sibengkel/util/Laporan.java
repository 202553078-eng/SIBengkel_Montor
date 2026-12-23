package com.sibengkel.util;

import com.sibengkel.model.PelangganMember;
import com.sibengkel.model.PelangganReguler;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;

/** Pembuat laporan JasperReports (L1 nota, L2 rekap). */
public class Laporan {

    private static JasperReport muat(String namaFile) throws JRException {
        try (InputStream in = Laporan.class.getResourceAsStream("/reports/" + namaFile)) {
            if (in == null) {
                throw new JRException("File laporan tidak ditemukan: " + namaFile);
            }
            return JasperCompileManager.compileReport(in);
        } catch (IOException e) {
            throw new JRException(e);
        }
    }

    /** L1: nota satu servis berdasarkan nomor. */
    public static JasperPrint nota(String noServis) throws SQLException, JRException {
        Map<String, Object> param = new HashMap<>();
        param.put("NO_SERVIS", noServis);
        param.put("DISKON_MEMBER", new PelangganMember().getDiskon());
        param.put("DISKON_REGULER", new PelangganReguler().getDiskon());
        try (Connection con = Koneksi.getConnection()) {
            return JasperFillManager.fillReport(muat("nota_servis.jrxml"), param, con);
        }
    }

        /** L2: rekap servis per pelanggan pada periode tertentu. */
    public static JasperPrint rekap(LocalDate awal, LocalDate akhir) throws SQLException, JRException {
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi");
        }
        if (awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir");
        }
        Map<String, Object> param = new HashMap<>();
        param.put("TGL_AWAL", java.sql.Date.valueOf(awal));
        param.put("TGL_AKHIR", java.sql.Date.valueOf(akhir));
        try (Connection con = Koneksi.getConnection()) {
            return JasperFillManager.fillReport(muat("rekap_periode.jrxml"), param, con);
        }
    }

    public static void eksporPdf(JasperPrint print, File berkas) throws JRException {
        JasperExportManager.exportReportToPdfFile(print, berkas.getAbsolutePath());
    }

    /** Menampilkan jendela pratinjau (ada tombol cetak dan simpan). */
    public static void pratinjau(JasperPrint print) {
        JasperViewer.viewReport(print, false);
    }
}