package com.sibengkel.view;

import com.sibengkel.dao.PelangganDao;
import com.sibengkel.model.Pelanggan;
import com.sibengkel.model.PelangganMember;
import com.sibengkel.model.PelangganReguler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class FormPelanggan extends JFrame {
    private final PelangganDao dao = new PelangganDao();
    private List<Pelanggan> daftar = new ArrayList<>();
    private Pelanggan terpilih;

    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtNoHp = new JTextField(18);
    private final JRadioButton rbReguler = new JRadioButton("Reguler", true);
    private final JRadioButton rbMember = new JRadioButton("Member");
    private final JTextField txtAlamat = new JTextField(18);
    private final JTextField txtNoMember = new JTextField(18);
    private final JTextField txtTgl = new JTextField(18);
    private final JTextField txtCari = new JTextField(18);

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"ID", "Nama", "No HP", "Jenis", "Alamat / No Member", "Tgl Bergabung"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    public FormPelanggan() {
        super("Master Pelanggan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        buatTampilan();
        ubahJenis();
        muatSemua();
    }

    private void buatTampilan() {
        ButtonGroup grup = new ButtonGroup();
        grup.add(rbReguler);
        grup.add(rbMember);
        rbReguler.addActionListener(e -> ubahJenis());
        rbMember.addActionListener(e -> ubahJenis());

        JPanel panelJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelJenis.add(rbReguler);
        panelJenis.add(rbMember);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        tambah(form, new JLabel("Nama"), 0, 0);
        tambah(form, txtNama, 1, 0);
        tambah(form, new JLabel("Alamat"), 2, 0);
        tambah(form, txtAlamat, 3, 0);
        tambah(form, new JLabel("No HP"), 0, 1);
        tambah(form, txtNoHp, 1, 1);
        tambah(form, new JLabel("No Member"), 2, 1);
        tambah(form, txtNoMember, 3, 1);
        tambah(form, new JLabel("Jenis"), 0, 2);
        tambah(form, panelJenis, 1, 2);
        tambah(form, new JLabel("Tgl Bergabung (yyyy-MM-dd)"), 2, 2);
        tambah(form, txtTgl, 3, 2);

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
        panelCari.add(new JLabel("Cari nama / no HP:"));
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

    // Reguler memakai alamat; Member memakai no member dan tanggal bergabung
    private void ubahJenis() {
        boolean member = rbMember.isSelected();
        txtAlamat.setEnabled(!member);
        txtNoMember.setEnabled(member);
        txtTgl.setEnabled(member);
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
        for (Pelanggan p : daftar) {
            modelTabel.addRow(new Object[]{p.getId(), p.getNama(), p.getNoHp(),
                    p.getJenis(), detail(p), tanggal(p)});
        }
    }

    private String detail(Pelanggan p) {
        if (p instanceof PelangganMember m) {
            return m.getNoMember();
        }
        if (p instanceof PelangganReguler r) {
            return r.getAlamat();
        }
        return "";
    }

    private String tanggal(Pelanggan p) {
        if (p instanceof PelangganMember m && m.getTglBergabung() != null) {
            return m.getTglBergabung().toString();
        }
        return "";
    }

    private void pilihBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        terpilih = daftar.get(baris);
        txtNama.setText(terpilih.getNama());
        txtNoHp.setText(terpilih.getNoHp());
        if (terpilih instanceof PelangganMember m) {
            rbMember.setSelected(true);
            txtNoMember.setText(m.getNoMember());
            txtTgl.setText(m.getTglBergabung() == null ? "" : m.getTglBergabung().toString());
            txtAlamat.setText("");
        } else if (terpilih instanceof PelangganReguler r) {
            rbReguler.setSelected(true);
            txtAlamat.setText(r.getAlamat() == null ? "" : r.getAlamat());
            txtNoMember.setText("");
            txtTgl.setText("");
        }
        ubahJenis();
    }

    private Pelanggan bacaForm(int id) {
        String noHp = txtNoHp.getText().trim();
        if (rbMember.isSelected()) {
            LocalDate tgl;
            try {
                tgl = LocalDate.parse(txtTgl.getText().trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Tanggal harus berformat yyyy-MM-dd, contoh 2026-12-20");
            }
            return new PelangganMember(id, txtNama.getText(), noHp, txtNoMember.getText(), tgl);
        }
        return new PelangganReguler(id, txtNama.getText(), noHp, txtAlamat.getText().trim());
    }

    private void simpan() {
        try {
            dao.simpan(bacaForm(0));
            JOptionPane.showMessageDialog(this, "Data pelanggan disimpan");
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
            dao.ubah(bacaForm(terpilih.getId()));
            JOptionPane.showMessageDialog(this, "Data pelanggan diubah");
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
                "Hapus pelanggan " + terpilih.getNama() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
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
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
        txtNoMember.setText("");
        txtTgl.setText("");
        rbReguler.setSelected(true);
        ubahJenis();
    }

    private void tampilkanError(SQLException ex) {
        String pesan = ex.getMessage() == null ? "" : ex.getMessage();
        String tampil;
        if (pesan.contains("Duplicate")) {
            tampil = "Data sudah ada (no member tidak boleh kembar)";
        } else if (pesan.contains("foreign key")) {
            tampil = "Pelanggan tidak bisa dihapus karena sudah dipakai di transaksi servis";
        } else {
            tampil = "Kesalahan database:\n" + pesan;
        }
        JOptionPane.showMessageDialog(this, tampil, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormPelanggan().setVisible(true));
    }
}