/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.service;
import aplikasipenyewaanfasilitas.util.DatabaseKoneksi;
import java.io.InputStream;
import java.sql.*;
import java.util.HashMap;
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

    public void cetakLaporanBooking() throws Exception {
        try (Connection conn = DatabaseKoneksi.getKoneksi();
             InputStream reportStream = getClass().getResourceAsStream("/aplikasipenyewaanfasilitas/laporan/laporan_booking.jrxml")) {

            if (reportStream == null) {
                throw new IllegalStateException("File /aplikasipenyewaanfasilitas/laporan/laporan_booking.jrxml");
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, new HashMap<>(), conn);

            JasperViewer.viewReport(jasperPrint, false);
        }
    }
}
