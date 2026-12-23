package com.sibengkel.view;

import com.sibengkel.dao.ItemServisDao;
import com.sibengkel.model.ItemServis;
import com.sibengkel.model.Jasa;
import com.sibengkel.model.Sparepart;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FormItemServis extends JFrame {
    private final ItemServisDao dao = new ItemServisDao();
    private List<ItemServis> daftar = new ArrayList<>();
    private ItemServis terpilih;

    private final JTextField txtKode = new JTextField(18);
    private final JTextField txtNama = new JTextField(18);
    private final JRadioButton rbJasa = new JRadioButton("Jasa", true);
    private final JRadioButton rbSparepart = new JRadioButton("Sparepart");
    private final JTextField txtHarga = new JTextField(18);
    private final JTextField txtStok = new JTextField(18);
    private final JTextField txtCari = new JTextField(18);

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Jenis", "Harga", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    public FormItemServis() {
        super("Master Item Servis");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        buatTampilan();
        ubahJenis();
        muatSemua();
    }

    private void buatTampilan() {
        ButtonGroup grup = new ButtonGroup();
        grup.add(rbJasa);
        grup.add(rbSparepart);
        rbJasa.addActionListener(e -> ubahJenis());
        rbSparepart.addActionListener(e -> ubahJenis());

        JPanel panelJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelJenis.add(rbJasa);
        panelJenis.add(rbSparepart);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        tambah(form, new JLabel("Kode"), 0, 0);
        tambah(form, txtKode, 1, 0);
        tambah(form, new JLabel("Harga"), 2, 0);
        tambah(form, txtHarga, 3, 0);
        tambah(form, new JLabel("Nama"), 0, 1);
        tambah(form, txtNama, 1, 1);
        tambah(form, new JLabel("Stok"), 2, 1);
        tambah(form, txtStok, 3, 1);
        tambah(form, new JLabel("Jenis"), 0, 2);
        tambah(form, panelJenis, 1, 2);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersih);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 4;
        g.anchor = GridBagConstraints.WEST;
        form.add(panelTombol, g);

        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan Semua");
        btnCari.addActionListener(e -> cari());
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            muatSemua();
        });
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari kode / nama:"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(panelCari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(form, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    private void tambah(JPanel panel, Component komponen, int x, int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        boolean isiTeks = komponen instanceof JTextField;
        g.fill = isiTeks ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        g.weightx = isiTeks ? 1.0 : 0;
        panel.add(komponen, g);
    }

    // Jasa tidak punya stok
    private void ubahJenis() {
        boolean sparepart = rbSparepart.isSelected();
        txtStok.setEnabled(sparepart);
        if (!sparepart) {
            txtStok.setText("0");
        }
    }

    private void muatSemua() {
        try {
            daftar = dao.semua();
            isiTabel();
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void cari() {
        String kata = txtCari.getText().trim();
        try {
            daftar = kata.isEmpty() ? dao.semua() : dao.cari(kata);
            isiTabel();
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void isiTabel() {
        modelTabel.setRowCount(0);
        for (ItemServis i : daftar) {
            modelTabel.addRow(new Object[]{i.getKode(), i.getNama(), i.getJenis(),
                    String.format("%,.0f", i.getHarga()), i.getStok()});
        }
    }

    private void pilihBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        terpilih = daftar.get(baris);
        txtKode.setText(terpilih.getKode());
        txtKode.setEditable(false); // kode adalah kunci utama, tidak boleh diubah
        txtNama.setText(terpilih.getNama());
        txtHarga.setText(new BigDecimal(terpilih.getHarga()).stripTrailingZeros().toPlainString());
        txtStok.setText(String.valueOf(terpilih.getStok()));
        if (terpilih instanceof Jasa) {
            rbJasa.setSelected(true);
        } else {
            rbSparepart.setSelected(true);
        }
        ubahJenis();
        if (terpilih instanceof Sparepart) {
            txtStok.setText(String.valueOf(terpilih.getStok()));
        }
    }

    private ItemServis bacaForm(String kode) {
        double harga;
        try {
            harga = Double.parseDouble(txtHarga.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka");
        }
        if (rbJasa.isSelected()) {
            return new Jasa(kode, txtNama.getText(), harga);
        }
        int stok;
        try {
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa bilangan bulat");
        }
        return new Sparepart(kode, txtNama.getText(), harga, stok);
    }

    private void simpan() {
        if (terpilih != null) {
            JOptionPane.showMessageDialog(this, "Klik Bersihkan dulu untuk menambah data baru",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            dao.simpan(bacaForm(txtKode.getText()));
            JOptionPane.showMessageDialog(this, "Item servis disimpan");
            bersihkan();
            muatSemua();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu baris yang akan diubah",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            dao.ubah(bacaForm(terpilih.getKode()));
            JOptionPane.showMessageDialog(this, "Item servis diubah");
            bersihkan();
            muatSemua();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu baris yang akan dihapus",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus item " + terpilih.getNama() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(terpilih);
            bersihkan();
            muatSemua();
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        txtKode.setText("");
        txtKode.setEditable(true);
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        rbJasa.setSelected(true);
        ubahJenis();
    }

    private void tampilkanError(SQLException ex) {
        String pesan = ex.getMessage() == null ? "" : ex.getMessage();
        String tampil;
        if (pesan.contains("Duplicate")) {
            tampil = "Kode item sudah dipakai, gunakan kode lain";
        } else if (pesan.contains("foreign key")) {
            tampil = "Item tidak bisa dihapus karena sudah dipakai di transaksi servis";
        } else {
            tampil = "Kesalahan database:\n" + pesan;
        }
        JOptionPane.showMessageDialog(this, tampil, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormItemServis().setVisible(true));
    }
}