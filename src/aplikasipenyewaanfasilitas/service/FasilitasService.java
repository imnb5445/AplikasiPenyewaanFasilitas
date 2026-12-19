/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.service;

import aplikasipenyewaanfasilitas.DAO.FasilitasDAO;
import aplikasipenyewaanfasilitas.exception.BookingValidationException;
import aplikasipenyewaanfasilitas.model.Fasilitas;
import aplikasipenyewaanfasilitas.model.FasilitasIndoor;
import aplikasipenyewaanfasilitas.model.FasilitasOutdoor;
import aplikasipenyewaanfasilitas.util.DatabaseKoneksi;
import java.math.BigDecimal;
import java.util.List;
import java.sql.*;

/**
 *
 * @author iwaya
 */

//I Wayan Ari Putra 2501020035
//I Made Aldi Wira Kusuma 2501020011
public class FasilitasService {
    private final FasilitasDAO dao = new FasilitasDAO();

    public List<Fasilitas> ambilSemuaFasilitas() throws SQLException, BookingValidationException {
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            return dao.getAll(conn);
        }
    }

    public void tambahFasilitas(String nama, String tipe, BigDecimal tarif) 
            throws SQLException, BookingValidationException {
        Fasilitas f = buatObjekFasilitas(0, nama, tipe, tarif);
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            dao.insert(conn, f);
        }
    }

    public void ubahFasilitas(int id, String nama, String tipe, BigDecimal tarif) 
            throws SQLException, BookingValidationException {
        if (id <= 0) {
            throw new BookingValidationException("Pilih data fasilitas dari tabel terlebih dahulu!");
        }
        Fasilitas f = buatObjekFasilitas(id, nama, tipe, tarif);
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            dao.update(conn, f);
        }
    }

    public void hapusFasilitas(int id) throws SQLException, BookingValidationException {
        try (Connection conn = DatabaseKoneksi.getKoneksi()) {
            if (dao.isDipakaiDiBooking(conn, id)) {
                throw new BookingValidationException(
                    "Fasilitas tidak dapat dihapus karena sudah memiliki riwayat transaksi booking!"
                );
            }
            dao.delete(conn, id);
        }
    }

    private Fasilitas buatObjekFasilitas(int id, String nama, String tipe, BigDecimal tarif) 
            throws BookingValidationException {
        return "INDOOR".equalsIgnoreCase(tipe)
                ? new FasilitasIndoor(id, nama, tarif)
                : new FasilitasOutdoor(id, nama, tarif);
    }
}
