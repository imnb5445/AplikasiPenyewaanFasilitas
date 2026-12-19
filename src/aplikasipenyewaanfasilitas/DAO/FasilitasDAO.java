/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.DAO;

import aplikasipenyewaanfasilitas.exception.BookingValidationException;
import aplikasipenyewaanfasilitas.model.Fasilitas;
import aplikasipenyewaanfasilitas.model.FasilitasIndoor;
import aplikasipenyewaanfasilitas.model.FasilitasOutdoor;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author iwaya
 */

//I Wayan Ari Putra 2501020035
//I Made Aldi Wira Kusuma 2501020011
public class FasilitasDAO {
       public List<Fasilitas> getAll(Connection conn) throws SQLException, BookingValidationException {
        List<Fasilitas> list = new ArrayList<>();
        String sql = "SELECT * FROM fasilitas ORDER BY id_fasilitas ASC";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapFasilitas(rs));
            }
        }
        return list;
    }

    public void insert(Connection conn, Fasilitas f) throws SQLException {
        String sql = "INSERT INTO fasilitas (nama_fasilitas, tipe, tarif_per_jam) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNama());
            ps.setString(2, f.getTipeDatabase());
            ps.setBigDecimal(3, f.getTarifPerJam());
            ps.executeUpdate();
        }
    }

    public void update(Connection conn, Fasilitas f) throws SQLException {
        String sql = "UPDATE fasilitas SET nama_fasilitas = ?, tipe = ?, tarif_per_jam = ? WHERE id_fasilitas = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNama());
            ps.setString(2, f.getTipeDatabase());
            ps.setBigDecimal(3, f.getTarifPerJam());
            ps.setInt(4, f.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int idFasilitas) throws SQLException {
        String sql = "DELETE FROM fasilitas WHERE id_fasilitas = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFasilitas);
            ps.executeUpdate();
        }
    }

    public boolean isDipakaiDiBooking(Connection conn, int idFasilitas) throws SQLException {
        String sql = "SELECT 1 FROM booking WHERE id_fasilitas = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFasilitas);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Public helper reused by both FasilitasDAO and BookingDAO
    public Fasilitas mapFasilitas(ResultSet rs) throws SQLException, BookingValidationException {
        int id = rs.getInt("id_fasilitas");
        String nama = rs.getString("nama_fasilitas");
        String tipe = rs.getString("tipe");
        BigDecimal tarif = rs.getBigDecimal("tarif_per_jam");

        return "INDOOR".equalsIgnoreCase(tipe)
                ? new FasilitasIndoor(id, nama, tarif)
                : new FasilitasOutdoor(id, nama, tarif);
    }
}
