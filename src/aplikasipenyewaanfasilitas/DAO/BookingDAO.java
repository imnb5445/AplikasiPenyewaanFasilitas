/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.DAO;


import aplikasipenyewaanfasilitas.exception.BookingValidationException;
import aplikasipenyewaanfasilitas.model.Booking;
import aplikasipenyewaanfasilitas.model.Fasilitas;
import aplikasipenyewaanfasilitas.model.FasilitasIndoor;
import aplikasipenyewaanfasilitas.model.FasilitasOutdoor;
import aplikasipenyewaanfasilitas.model.Pelanggan;

import java.util.List;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;

/**
 *
 * @author iwaya
 */
public class BookingDAO {
    private final FasilitasDAO fasilitasDao = new FasilitasDAO();
    public void deleteBooking(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM booking "
            + "WHERE id_booking = ?";
        
        try (PreparedStatement deleteBooking = conn.prepareStatement(sql)) {
            deleteBooking.setInt(1, id);
            deleteBooking.executeUpdate();
        }
    }
     public int updateStatusOtomatisLewatWaktu(Connection conn) throws SQLException {
        String sql = """
            UPDATE booking 
            SET status = 'SELESAI' 
            WHERE status = 'TERJADWAL' 
              AND TIMESTAMP(tanggal_main, jam_selesai) < NOW()
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }
    

    public Booking cariBookingBentrok(Connection conn, Booking calonBooking) throws SQLException, BookingValidationException {
        String sql = """
            SELECT b.*, p.nama_pelanggan, p.no_hp, f.nama_fasilitas, f.tipe, f.tarif_per_jam, pb.metode
            FROM booking b
            JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan
            JOIN fasilitas f ON b.id_fasilitas = f.id_fasilitas
            JOIN pembayaran pb ON b.id_booking = pb.id_booking
            WHERE b.id_fasilitas = ? AND b.tanggal_main = ?
              AND b.status != 'BATAL'
              AND b.jam_mulai < ? AND b.jam_selesai > ?
            LIMIT 1
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, calonBooking.getFasilitas().getId());
            ps.setDate(2, Date.valueOf(calonBooking.getTanggalMain()));
            ps.setTime(3, Time.valueOf(calonBooking.getJamSelesai()));
            ps.setTime(4, Time.valueOf(calonBooking.getJamMulai()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBooking(rs);
                }
            }
        }
        return null;
    }

    public int insertPelanggan(Connection conn, Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_hp) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Gagal mendapatkan ID Pelanggan.");
                int id = keys.getInt(1);
                p.setId(id);
                return id;
            }
        }
    }

    public int insertBooking(Connection conn, Booking b) throws SQLException {
        String sql = """
            INSERT INTO booking (id_pelanggan, id_fasilitas, tanggal_main, jam_mulai, jam_selesai, durasi_jam, total_biaya, status) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getPelanggan().getId());
            ps.setInt(2, b.getFasilitas().getId());
            ps.setDate(3, Date.valueOf(b.getTanggalMain()));
            ps.setTime(4, Time.valueOf(b.getJamMulai()));
            ps.setTime(5, Time.valueOf(b.getJamSelesai()));
            ps.setInt(6, b.getDurasiJam());
            ps.setBigDecimal(7, b.getTotalBiaya());
            ps.setString(8, b.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Gagal mendapatkan ID Booking.");
                int id = keys.getInt(1);
                b.setIdBooking(id);
                return id;
            }
        }
    }

    public void insertPembayaran(Connection conn, Booking b) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_booking, metode, jumlah_bayar) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getIdBooking());
            ps.setString(2, b.getMetodeBayar());
            ps.setBigDecimal(3, b.getTotalBiaya());
            ps.executeUpdate();
        }
    }

    public void updateStatusBooking(Connection conn, int idBooking, String statusBaru) throws SQLException {
        String sql = "UPDATE booking SET status = ? WHERE id_booking = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idBooking);
            ps.executeUpdate();
        }
    }

    public List<Booking> getAllBooking(Connection conn) throws SQLException, BookingValidationException {
        List<Booking> list = new ArrayList<>();
        String sql = """
            SELECT b.*, p.nama_pelanggan, p.no_hp, f.nama_fasilitas, f.tipe, f.tarif_per_jam, pb.metode
            FROM booking b
            JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan
            JOIN fasilitas f ON b.id_fasilitas = f.id_fasilitas
            JOIN pembayaran pb ON b.id_booking = pb.id_booking
            ORDER BY b.tanggal_main DESC, b.jam_mulai DESC
        """;
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapBooking(rs));
            }
        }
        return list;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException, BookingValidationException {
        Pelanggan pelanggan = new Pelanggan(
            rs.getInt("id_pelanggan"),
            rs.getString("nama_pelanggan"),
            rs.getString("no_hp")
        );
        Fasilitas fasilitas = fasilitasDao.mapFasilitas(rs);

        return new Booking(
            rs.getInt("id_booking"),
            pelanggan,
            fasilitas,
            rs.getDate("tanggal_main").toLocalDate(),
            rs.getTime("jam_mulai").toLocalTime(),
            rs.getTime("jam_selesai").toLocalTime(),
            rs.getInt("durasi_jam"),
            rs.getString("metode"),
            rs.getBigDecimal("total_biaya"),
            rs.getString("status")
        );
    }
}
