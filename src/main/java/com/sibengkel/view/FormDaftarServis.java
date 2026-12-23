package com.sibengkel.view;

import com.sibengkel.dao.ServisDao;
import com.sibengkel.service.ServisService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class FormDaftarServis extends JFrame {
    private final ServisDao servisDao = new ServisDao();
    private final ServisService service = new ServisService();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"No Servis", "Tanggal", "Pelanggan", "Plat", "Petugas", "Status", "Total"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(modelTabel);

    public FormDaftarServis() {
        super("Daftar Servis");
        JButton btnRefresh = new JButton("Muat Ulang");
        JButton btnSelesai = new JButton("Tandai Selesai");
        JButton btnBatal = new JButton("Batalkan Servis");

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bawah.add(btnRefresh);
        bawah.add(btnSelesai);
        bawah.add(btnBatal);

        setLayout(new BorderLayout());
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> muat());
        btnSelesai.addActionListener(e -> tandaiSelesai());
        btnBatal.addActionListener(e -> batalkan());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 420);
        setLocationRelativeTo(null);
        muat();
    }

    private void muat() {
        try {
            modelTabel.setRowCount(0);
            for (Object[] baris : servisDao.daftar()) {
                baris[6] = rupiah.format((Double) baris[6]);
                modelTabel.addRow(baris);
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat data: " + ex.getMessage());
        }
    }

    private String nomorTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih servis di tabel dulu");
            return null;
        }
        return (String) modelTabel.getValueAt(baris, 0);
    }

    private void tandaiSelesai() {
        String no = nomorTerpilih();
        if (no == null) return;
        try {
            service.tandaiSelesai(no);
            muat();
        } catch (IllegalStateException ex) {
            pesan(ex.getMessage());
        } catch (SQLException ex) {
            pesan("Gagal mengubah status: " + ex.getMessage());
        }
    }

    private void batalkan() {
        String no = nomorTerpilih();
        if (no == null) return;
        int ya = JOptionPane.showConfirmDialog(this, "Batalkan servis " + no + "? Stok akan dikembalikan.",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ya != JOptionPane.YES_OPTION) return;
        try {
            service.batalkanServis(no);
            muat();
        } catch (IllegalStateException ex) {
            pesan(ex.getMessage());      // contoh: servis SELESAI tidak bisa dibatalkan
        } catch (SQLException ex) {
            pesan("Gagal membatalkan: " + ex.getMessage());
        }
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}