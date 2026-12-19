/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.model;

import aplikasipenyewaanfasilitas.exception.BookingValidationException;
import java.math.BigDecimal;

/**
 *
 * @author iwaya
 */
//I Wayan Ari Putra 2501020035
//I Made Aldi Wira Kusuma 2501020011

public abstract class  Fasilitas {
    protected int id;
    protected String nama;
    protected BigDecimal tarifPerJam;

    public Fasilitas(int id, String nama, BigDecimal tarifPerJam) throws BookingValidationException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new BookingValidationException("Nama fasilitas tidak boleh kosong!");
        }
        if (tarifPerJam == null || tarifPerJam.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BookingValidationException("Tarif per jam harus lebih dari Rp0!");
        }
        this.id = id;
        this.nama = nama.trim();
        this.tarifPerJam = tarifPerJam;
    }

    public abstract BigDecimal hitungTotalSewa(int durasiJam);
    public abstract String getKeteranganTipe();
    public abstract String getTipeDatabase(); // Returns "INDOOR" or "OUTDOOR"

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public BigDecimal getTarifPerJam() { return tarifPerJam; }

    @Override
    public String toString() {
        return nama + " [" + getKeteranganTipe() + " - Rp" + tarifPerJam + "/jam]";
    }
}
