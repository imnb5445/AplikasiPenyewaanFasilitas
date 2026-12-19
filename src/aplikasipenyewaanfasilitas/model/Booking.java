/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.model;

import aplikasipenyewaanfasilitas.exception.BookingValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;


/**
 *
 * @author iwaya
 */

//I Wayan Ari Putra 2501020035
//I Made Aldi Wira Kusuma 2501020011
public class Booking {
    private int id;
    private final Pelanggan pelanggan;
    private final Fasilitas fasilitas;
    private final LocalDate tanggalMain;
    private final LocalTime jamMulai;
    private final LocalTime jamSelesai;
    private final int durasiJam;
    private final String metodeBayar;
    private final BigDecimal totalBiaya;
    private String status;

    public Booking(Pelanggan pelanggan, Fasilitas fasilitas, LocalDate tanggalMain,
                   LocalTime jamMulai, LocalTime jamSelesai, String metodeBayar) 
            throws BookingValidationException {
        
        if (pelanggan == null) {
            throw new BookingValidationException("Pelanggan pemesan wajib dipilih!");
        }
        if (fasilitas == null) {
            throw new BookingValidationException("Fasilitas lapangan wajib dipilih!");
        }
        if (tanggalMain == null) {
            throw new BookingValidationException("Tanggal main tidak boleh kosong!");
        }
        if (tanggalMain.isBefore(LocalDate.now())) {
            throw new BookingValidationException("Tanggal main tidak boleh di masa lalu!");
        }
        if (jamMulai == null || jamSelesai == null) {
            throw new BookingValidationException("Jam mulai dan jam selesai wajib diisi!");
        }
        if (!jamSelesai.isAfter(jamMulai)) {
            throw new BookingValidationException("Jam selesai harus lebih besar dari jam mulai!");
        }

        long menit = jamMulai.until(jamSelesai, ChronoUnit.MINUTES);
        if (menit % 60 != 0) {
            throw new BookingValidationException("Durasi sewa harus kelipatan 1 jam penuh.");
        }

        int hitungJam = (int) (menit / 60);
        if (hitungJam < 1 || hitungJam > 8) {
            throw new BookingValidationException("Durasi sewa harus antara 1 sampai 8 jam.");
        }

        if (metodeBayar == null || metodeBayar.isBlank()) {
            throw new BookingValidationException("Metode pembayaran tidak boleh kosong.");
        }

        this.pelanggan = pelanggan;
        this.fasilitas = fasilitas;
        this.tanggalMain = tanggalMain;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.durasiJam = hitungJam;
        this.metodeBayar = metodeBayar;
        this.totalBiaya = fasilitas.hitungTotalSewa(this.durasiJam);
        this.status = "TERJADWAL";
    }
    
    public Booking(int idBooking, Pelanggan pelanggan, Fasilitas fasilitas, LocalDate tanggalMain,
                   LocalTime jamMulai, LocalTime jamSelesai, int durasiJam, 
                   String metodeBayar, BigDecimal totalBiaya, String status) {
        this.id = idBooking;
        this.pelanggan = pelanggan;
        this.fasilitas = fasilitas;
        this.tanggalMain = tanggalMain;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.durasiJam = durasiJam;
        this.metodeBayar = metodeBayar;
        this.totalBiaya = totalBiaya;
        this.status = status;
    }
    
     public String getStatusAktual() {
        if ("SELESAI".equalsIgnoreCase(status) || "BATAL".equalsIgnoreCase(status)) {
            return status;
        }
        LocalDateTime sekarang = LocalDateTime.now();
        if (!sekarang.isBefore(LocalDateTime.of(tanggalMain, jamMulai)) 
                && !sekarang.isAfter(LocalDateTime.of(tanggalMain, jamSelesai))) {
            return "BERLANGSUNG";
        }
        return "TERJADWAL";
    }


    public int getIdBooking() { return id; }
    public void setIdBooking(int idBooking) { this.id = idBooking; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public Fasilitas getFasilitas() { return fasilitas; }
    public LocalDate getTanggalMain() { return tanggalMain; }
    public LocalTime getJamMulai() { return jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public int getDurasiJam() { return durasiJam; }
    public String getMetodeBayar() { return metodeBayar; }
    public BigDecimal getTotalBiaya() { return totalBiaya; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

