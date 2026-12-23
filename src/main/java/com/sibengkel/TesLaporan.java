package com.sibengkel;

import com.sibengkel.util.Laporan;
import net.sf.jasperreports.engine.JasperPrint;


public class TesLaporan {
        public static void main(String[] args) throws Exception {
        JasperPrint nota = Laporan.nota("SRV-20261201-001");
        Laporan.eksporPdf(nota, new java.io.File("L1_Nota_SRV-20261201-001.pdf"));

        JasperPrint rekap = Laporan.rekap(java.time.LocalDate.of(2026, 12, 1),
                                          java.time.LocalDate.of(2026, 12, 31));
        Laporan.eksporPdf(rekap, new java.io.File("L2_Rekap_Desember_2026.pdf"));
        System.out.println("L1 dan L2 berhasil dibuat");
        Laporan.pratinjau(rekap);
    }
}