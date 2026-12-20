/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.service;
import aplikasipenyewaanfasilitas.exception.BookingValidationException;
import aplikasipenyewaanfasilitas.util.DatabaseKoneksi;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
/**
 *
 * @author iwaya
 */

//I Wayan Ari Putra 2501020035
//I Made Aldi Wira Kusuma 2501020011
public class ReportService {

     public void cetakLaporanPeriode(LocalDate tglMulai, LocalDate tglAkhir) throws Exception {
        if (tglMulai == null || tglAkhir == null) {
            throw new BookingValidationException("Tanggal mulai dan tanggal akhir wajib diisi!");
        }
        if (tglAkhir.isBefore(tglMulai)) {
            throw new BookingValidationException("Tanggal akhir tidak boleh lebih awal dari tanggal mulai!");
        }

        try (Connection conn = DatabaseKoneksi.getKoneksi();
             InputStream reportStream = getClass().getResourceAsStream("/aplikasipenyewaanfasilitas/laporan/laporan_booking.jrxml")) {

            if (reportStream == null) {
                throw new IllegalStateException("File laporan_booking.jrxml tidak ditemukan!");
            }

            // Masukkan parameter sesuai nama <parameter> di .jrxml
            Map<String, Object> params = new HashMap<>();
            params.put("TGL_MULAI", Date.valueOf(tglMulai));
            params.put("TGL_AKHIR", Date.valueOf(tglAkhir));

            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, conn);

            JasperViewer.viewReport(jasperPrint, false);
        }
    }
}
