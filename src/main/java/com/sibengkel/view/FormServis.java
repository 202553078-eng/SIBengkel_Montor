package com.sibengkel.view;

import com.sibengkel.dao.ItemServisDao;
import com.sibengkel.dao.PelangganDao;
import com.sibengkel.model.DetailServis;
import com.sibengkel.model.ItemServis;
import com.sibengkel.model.Pelanggan;
import com.sibengkel.model.Petugas;
import com.sibengkel.model.Servis;
import com.sibengkel.service.ServisService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class FormServis extends JFrame {
    private final Petugas petugas;
    private final ServisService service = new ServisService();
    private Servis servis;   // objek transaksi yang sedang dibuat

    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JTextField txtPlat = new JTextField(10);
    private final JComboBox<ItemServis> cbItem = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Jenis", "Harga", "Jumlah", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblDiskon = new JLabel("Rp0");
    private final JLabel lblBayar = new JLabel("Rp0");
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    public FormServis(Petugas petugas) {
        super("Transaksi Servis - Petugas: " + petugas.getNama());
        this.petugas = petugas;
        susunTampilan();
        muatPilihan();
        servisBaru();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        atas.setBorder(BorderFactory.createTitledBorder("Data Servis"));
        atas.add(new JLabel("Pelanggan:"));
        atas.add(cbPelanggan);
        atas.add(new JLabel("Plat motor:"));
        atas.add(txtPlat);
        atas.add(new JLabel("Tanggal: " + LocalDate.now()));

        JPanel tengah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        tengah.setBorder(BorderFactory.createTitledBorder("Tambah Item"));
        JButton btnTambah = new JButton("Tambah");
        JButton btnHapus = new JButton("Hapus Baris");
        tengah.add(new JLabel("Item:"));
        tengah.add(cbItem);
        tengah.add(new JLabel("Jumlah:"));
        tengah.add(spJumlah);
        tengah.add(btnTambah);
        tengah.add(btnHapus);

        JPanel header = new JPanel(new BorderLayout());
        header.add(atas, BorderLayout.NORTH);
        header.add(tengah, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        bawah.add(new JLabel("Total:"));        bawah.add(lblTotal);
        bawah.add(new JLabel("Diskon:"));       bawah.add(lblDiskon);
        bawah.add(new JLabel("Total Bayar:"));  bawah.add(lblBayar);
        JButton btnSimpan = new JButton("Simpan Servis");
        JButton btnBaru = new JButton("Kosongkan");
        bawah.add(btnBaru);
        bawah.add(btnSimpan);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahItem());
        btnHapus.addActionListener(e -> hapusBaris());
        btnSimpan.addActionListener(e -> simpan());
        btnBaru.addActionListener(e -> servisBaru());
    }

    private void muatPilihan() {
        try {
            for (Pelanggan p : new PelangganDao().semua()) cbPelanggan.addItem(p);
            for (ItemServis i : new ItemServisDao().semua()) cbItem.addItem(i);
        } catch (SQLException ex) {
            pesanError("Gagal memuat data: " + ex.getMessage());
        }
    }

    private void servisBaru() {
        servis = null;
        modelTabel.setRowCount(0);
        txtPlat.setText("");
        hitungUlang();
    }

    private void tambahItem() {
        ItemServis item = (ItemServis) cbItem.getSelectedItem();
        if (item == null) return;
        int jumlah = (Integer) spJumlah.getValue();
        try {
            if (!item.cukupStok(jumlah)) {
                pesanError("Stok " + item.getNama() + " tidak cukup (sisa " + item.getStok() + ")");
                return;
            }
            if (servis == null) {
                // nomor sementara; nomor asli dibuat ServisService.simpanServis
                servis = new Servis("TEMP", LocalDate.now(), (Pelanggan) cbPelanggan.getSelectedItem(),
                        petugas, txtPlat.getText().isBlank() ? "-" : txtPlat.getText());
            }
            servis.tambahDetail(item, jumlah);
            DetailServis d = servis.getDetails().get(servis.getDetails().size() - 1);
            modelTabel.addRow(new Object[]{item.getKode(), item.getNama(), item.getJenis(),
                    rupiah.format(d.getHargaSatuan()), d.getJumlah(), rupiah.format(d.getSubtotal())});
            hitungUlang();
        } catch (IllegalArgumentException ex) {
            pesanError(ex.getMessage());
        }
    }

    private void hapusBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) { pesanError("Pilih baris yang akan dihapus"); return; }
        servis.getDetails().remove(baris);
        modelTabel.removeRow(baris);
        hitungUlang();
    }

    private void hitungUlang() {
        if (servis == null) {
            lblTotal.setText(rupiah.format(0));
            lblDiskon.setText(rupiah.format(0));
            lblBayar.setText(rupiah.format(0));
            return;
        }
        servis.setPelanggan((Pelanggan) cbPelanggan.getSelectedItem());
        lblTotal.setText(rupiah.format(servis.getTotal()));
        lblDiskon.setText(rupiah.format(servis.getNilaiDiskon()));
        lblBayar.setText(rupiah.format(servis.getTotalBayar()));
    }

    private void simpan() {
        try {
            if (servis == null || servis.getDetails().isEmpty()) {
                pesanError("Tambahkan minimal 1 item");
                return;
            }
            servis.setPelanggan((Pelanggan) cbPelanggan.getSelectedItem());
            servis.setPlatMotor(txtPlat.getText());      // validasi: tidak boleh kosong
            service.simpanServis(servis);
            String no = servis.getNo();
            JOptionPane.showMessageDialog(this, "Servis tersimpan dengan nomor " + no);
            servisBaru();
            cbItem.removeAllItems();                      // muat ulang agar stok terbaru tampil
            for (ItemServis i : new ItemServisDao().semua()) cbItem.addItem(i);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            pesanError(ex.getMessage());
        } catch (SQLException ex) {
            pesanError("Gagal menyimpan ke database: " + ex.getMessage());
        }
    }

    private void pesanError(String teks) {
        JOptionPane.showMessageDialog(this, teks, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}