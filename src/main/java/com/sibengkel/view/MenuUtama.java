package com.sibengkel.view;

import com.sibengkel.model.Petugas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MenuUtama extends JFrame {
    private final Petugas petugas;

    public MenuUtama(Petugas petugas) {
        super("SIBengkel - Menu Utama");
        this.petugas = petugas;                 // harus SEBELUM setJMenuBar
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(640, 400);
        setLocationRelativeTo(null);
        setJMenuBar(buatMenuBar());

        JLabel sambutan = new JLabel("Selamat datang, " + petugas.getNama(), SwingConstants.CENTER);
        sambutan.setFont(sambutan.getFont().deriveFont(Font.BOLD, 18f));
        sambutan.setBorder(new EmptyBorder(16, 0, 8, 0));

        JPanel tombol = new JPanel(new GridLayout(2, 3, 12, 12));
        tombol.setBorder(new EmptyBorder(8, 24, 16, 24));
        tombol.add(tombolBesar("Servis Baru", e -> new FormServis(petugas).setVisible(true)));
        tombol.add(tombolBesar("Daftar Servis", e -> new FormDaftarServis().setVisible(true)));
        tombol.add(tombolBesar("Pelanggan", e -> new FormPelanggan().setVisible(true)));
        tombol.add(tombolBesar("Item Servis", e -> new FormItemServis().setVisible(true)));
        tombol.add(tombolBesar("Nota Servis", e -> new FormLaporan().setVisible(true)));
        tombol.add(tombolBesar("Rekap Periode", e -> new FormLaporan().setVisible(true)));

        add(sambutan, BorderLayout.NORTH);
        add(tombol, BorderLayout.CENTER);
        add(new JLabel("  Login sebagai: " + petugas.getUsername()), BorderLayout.SOUTH);
    }

    private JButton tombolBesar(String teks, java.awt.event.ActionListener aksi) {
        JButton b = new JButton(teks);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 16f));
        b.addActionListener(aksi);
        return b;
    }

    private JMenuBar buatMenuBar() {
        JMenu master = new JMenu("Master");
        JMenuItem miPelanggan = new JMenuItem("Pelanggan");
        JMenuItem miItem = new JMenuItem("Item Servis");
        miPelanggan.addActionListener(e -> new FormPelanggan().setVisible(true));
        miItem.addActionListener(e -> new FormItemServis().setVisible(true));
        master.add(miPelanggan);
        master.add(miItem);

        JMenu transaksi = new JMenu("Transaksi");
        JMenuItem miServis = new JMenuItem("Servis Baru");
        miServis.addActionListener(e -> new FormServis(petugas).setVisible(true));
        transaksi.add(miServis);
        JMenuItem miDaftar = new JMenuItem("Daftar Servis");
        miDaftar.addActionListener(e -> new FormDaftarServis().setVisible(true));
        transaksi.add(miDaftar);

        JMenu laporan = new JMenu("Laporan");
        JMenuItem miNota = new JMenuItem("Nota Servis");
        JMenuItem miRekap = new JMenuItem("Rekap Periode");
        miNota.addActionListener(e -> new FormLaporan().setVisible(true));
        miRekap.addActionListener(e -> new FormLaporan().setVisible(true));
        laporan.add(miNota);
        laporan.add(miRekap);

        JMenu sistem = new JMenu("Sistem");
        JMenuItem miKeluar = new JMenuItem("Keluar");
        miKeluar.addActionListener(e -> System.exit(0));
        sistem.add(miKeluar);

        JMenuBar bar = new JMenuBar();
        bar.add(master);
        bar.add(transaksi);
        bar.add(laporan);
        bar.add(sistem);
        return bar;
    }
}