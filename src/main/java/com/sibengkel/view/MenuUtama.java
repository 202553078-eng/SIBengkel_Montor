package com.sibengkel.view;

import com.sibengkel.model.Petugas;

import javax.swing.*;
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
        add(sambutan, BorderLayout.CENTER);
        add(new JLabel("  Login sebagai: " + petugas.getUsername()), BorderLayout.SOUTH);
    }

    private JMenuBar buatMenuBar() {
        java.awt.event.ActionListener belumTersedia = e -> JOptionPane.showMessageDialog(this,
                "Fitur ini dikerjakan pada hari berikutnya");

        JMenu master = new JMenu("Master");
        JMenuItem miPelanggan = new JMenuItem("Pelanggan");
        JMenuItem miItem = new JMenuItem("Item Servis");
        miPelanggan.addActionListener(e -> new FormPelanggan().setVisible(true));
        miItem.addActionListener(e -> new FormItemServis().setVisible(true));
        master.add(miPelanggan);
        master.add(miItem);

        JMenu transaksi = new JMenu("Transaksi");
        JMenuItem miServis = new JMenuItem("Servis Baru");
        miServis.addActionListener(e -> new FormServis(petugas).setVisible(true));   // di dalam listener
        transaksi.add(miServis);
        JMenuItem miDaftar = new JMenuItem("Daftar Servis");
        miDaftar.addActionListener(e -> new FormDaftarServis().setVisible(true));
        transaksi.add(miDaftar);

        JMenu laporan = new JMenu("Laporan");
        JMenuItem miNota = new JMenuItem("Nota Servis");
        JMenuItem miRekap = new JMenuItem("Rekap Periode");
        miNota.addActionListener(belumTersedia);
        miRekap.addActionListener(belumTersedia);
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