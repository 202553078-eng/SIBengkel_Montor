package com.sibengkel.view;

import com.sibengkel.dao.ServisDao;
import com.sibengkel.util.Laporan;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Layar laporan: L1 (nota per nomor servis) dan L2 (rekap per periode). Tanpa SQL. */
public class FormLaporan extends JFrame {
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"No Servis", "Tanggal", "Pelanggan", "Plat", "Petugas", "Status", "Total"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final DefaultTableModel modelRekap = new DefaultTableModel(
            new String[]{"Pelanggan", "Jenis", "Jml Servis", "Jml Item", "Total Biaya"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabelRekap = new JTable(modelRekap);
    private final JLabel lblTotalRekap = new JLabel(" ");
    private final JTextField txtAwal = new JTextField(10);
    private final JTextField txtAkhir = new JTextField(10);
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    public FormLaporan() {
        super("Laporan");
        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Nota Servis (L1)", panelNota());
        tab.addTab("Rekap Periode (L2)", panelRekap());
        add(tab);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 420);
        setLocationRelativeTo(null);
        muatNomor();
        tampilkanRekap();
    }

    private JPanel panelNota() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnMuat = new JButton("Muat Ulang");
        JButton btnLihat = new JButton("Pratinjau / Cetak");
        JButton btnPdf = new JButton("Simpan PDF");
        bawah.add(new JLabel("Pilih servis di tabel, lalu:"));
        bawah.add(btnMuat);
        bawah.add(btnLihat);
        bawah.add(btnPdf);

        p.add(new JScrollPane(tabel), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muatNomor());
        btnLihat.addActionListener(e -> notaLihat());
        btnPdf.addActionListener(e -> notaPdf());
        tabel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) notaLihat();   // klik dua kali = pratinjau
            }
        });
        return p;
    }

    private JPanel panelRekap() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtAwal.setText(LocalDate.now().withDayOfMonth(1).toString());
        txtAkhir.setText(LocalDate.now().toString());
        JButton btnTampil = new JButton("Tampilkan");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        atas.add(new JLabel("Dari (yyyy-MM-dd):"));
        atas.add(txtAwal);
        atas.add(new JLabel("Sampai:"));
        atas.add(txtAkhir);
        atas.add(btnTampil);

        JButton btnLihat = new JButton("Pratinjau / Cetak");
        JButton btnPdf = new JButton("Simpan PDF");
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotalRekap, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        tombol.add(btnLihat);
        tombol.add(btnPdf);
        bawah.add(tombol, BorderLayout.EAST);

        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelRekap), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> tampilkanRekap());
        btnLihat.addActionListener(e -> rekapLihat());
        btnPdf.addActionListener(e -> rekapPdf());
        return p;
    }

    private void muatNomor() {
        try {
            modelTabel.setRowCount(0);
            for (Object[] baris : new ServisDao().daftar()) {
                baris[6] = rupiah.format((Double) baris[6]);
                modelTabel.addRow(baris);
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat daftar servis: " + ex.getMessage());
        }
    }

    private String nomorTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : (String) modelTabel.getValueAt(baris, 0);
    }

    // ===== L1 =====
    private void notaLihat() {
        JasperPrint print = buatNota();
        if (print != null) Laporan.pratinjau(print);
    }

    private void notaPdf() {
        JasperPrint print = buatNota();
        if (print != null) simpanPdf(print, "L1_Nota_" + nomorTerpilih() + ".pdf");
    }

    private JasperPrint buatNota() {
        String no = nomorTerpilih();
        if (no == null) {
            pesan("Pilih satu servis di tabel dulu");
            return null;
        }
        try {
            return Laporan.nota(no);
        } catch (SQLException | JRException ex) {
            pesan("Gagal membuat nota: " + ex.getMessage());
            return null;
        }
    }

    // ===== L2 =====
    /** Membaca dan memvalidasi periode dari isian. Mengembalikan null (dan menampilkan pesan) jika salah. */
    private LocalDate[] periode() {
        try {
            LocalDate awal = LocalDate.parse(txtAwal.getText().trim());
            LocalDate akhir = LocalDate.parse(txtAkhir.getText().trim());
            if (awal.isAfter(akhir)) {
                pesan("Tanggal awal tidak boleh setelah tanggal akhir");
                return null;
            }
            return new LocalDate[]{awal, akhir};
        } catch (DateTimeParseException ex) {
            pesan("Format tanggal salah. Gunakan yyyy-MM-dd, contoh 2026-12-01");
            return null;
        }
    }

    private void tampilkanRekap() {
        LocalDate[] p = periode();
        if (p == null) return;
        try {
            modelRekap.setRowCount(0);
            int servis = 0, item = 0;
            double total = 0;
            for (Object[] baris : new ServisDao().rekap(p[0], p[1])) {
                servis += (Integer) baris[2];
                item += (Integer) baris[3];
                total += (Double) baris[4];
                baris[4] = rupiah.format((Double) baris[4]);
                modelRekap.addRow(baris);
            }
            lblTotalRekap.setText("  Total: " + servis + " servis, " + item + " item, " + rupiah.format(total));
            if (modelRekap.getRowCount() == 0) {
                lblTotalRekap.setText("  Tidak ada servis pada periode ini");
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat rekap: " + ex.getMessage());
        }
    }

    private void rekapLihat() {
        JasperPrint print = buatRekap();
        if (print != null) Laporan.pratinjau(print);
    }

    private void rekapPdf() {
        JasperPrint print = buatRekap();
        if (print != null) simpanPdf(print, "L2_Rekap_" + txtAwal.getText().trim() + "_sd_" + txtAkhir.getText().trim() + ".pdf");
    }

    private JasperPrint buatRekap() {
        LocalDate[] p = periode();
        if (p == null) return null;
        try {
            return Laporan.rekap(p[0], p[1]);
        } catch (SQLException | JRException ex) {
            pesan("Gagal membuat rekap: " + ex.getMessage());
            return null;
        }
    }

    // ===== umum =====
    private void simpanPdf(JasperPrint print, String namaAwal) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(namaAwal));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Laporan.eksporPdf(print, fc.getSelectedFile());
            JOptionPane.showMessageDialog(this, "PDF tersimpan: " + fc.getSelectedFile().getAbsolutePath());
        } catch (JRException ex) {
            pesan("Gagal menyimpan PDF: " + ex.getMessage());
        }
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}