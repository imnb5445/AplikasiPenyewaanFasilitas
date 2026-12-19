/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.service;

import aplikasipenyewaanfasilitas.DAO.BookingDAO;
import aplikasipenyewaanfasilitas.DAO.FasilitasDAO;
import aplikasipenyewaanfasilitas.util.DatabaseKoneksi;
import aplikasipenyewaanfasilitas.exception.BookingValidationException;
import aplikasipenyewaanfasilitas.model.Booking;
import aplikasipenyewaanfasilitas.model.Fasilitas;
import java.sql.*;
import java.util.List;

/**
 *
 * @author iwaya
 */

//I Wayan Ari Putra 2501020035
//I Made Aldi Wira Kusuma 2501020011
public class BookingService {
    private final BookingDAO dao = new BookingDAO();
    private final FasilitasDAO fasilitasDao = new FasilitasDAO();
    
    public void deleteBooking(int id, String statusSaatIni)throws SQLException, BookingValidationException {
        if ("BERLANGSUNG".equalsIgnoreCase(statusSaatIni)) {
            throw new BookingValidationException("Booking yang sedang berlangsung tidak dapat dihapus!");
        }
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            dao.deleteBooking(conn, id);
        }
    }
   

    public List<Fasilitas> ambilDaftarFasilitas() throws SQLException, BookingValidationException {
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            dao.updateStatusOtomatisLewatWaktu(conn);
            return fasilitasDao.getAll(conn);
        }
    }

    public void buatBookingBaru(Booking booking) throws SQLException, BookingValidationException {
        Connection conn = null;
        try {
            conn = DatabaseKoneksi.getKoneksi();
            conn.setAutoCommit(false);

            Booking bentrok = dao.cariBookingBentrok(conn, booking);
            if (bentrok != null) {
                throw new BookingValidationException(
                    "Jadwal bentrok! " + bentrok.getFasilitas().getNama() + 
                    " sudah dipesan pada jam " + bentrok.getJamMulai() + " - " + bentrok.getJamSelesai()
                );
            }

            dao.insertPelanggan(conn, booking.getPelanggan());
            dao.insertBooking(conn, booking);
            dao.insertPembayaran(conn, booking);

            conn.commit();
        } catch (SQLException | BookingValidationException ex) {
            if (conn != null) conn.rollback();
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void tandaiSelesai(int idBooking, String statusSaatIni) throws SQLException, BookingValidationException {
        if ("SELESAI".equalsIgnoreCase(statusSaatIni)) {
            throw new BookingValidationException("Booking ini sudah berstatus SELESAI.");
        }
        if ("BATAL".equalsIgnoreCase(statusSaatIni)) {
            throw new BookingValidationException("Booking yang dibatalkan tidak bisa diselesaikan.");
        }
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            dao.updateStatusBooking(conn, idBooking, "SELESAI");
        }
    }

    public List<Booking> ambilSemuaBooking() throws SQLException, BookingValidationException {
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            return dao.getAllBooking(conn);
        }
    }
}
