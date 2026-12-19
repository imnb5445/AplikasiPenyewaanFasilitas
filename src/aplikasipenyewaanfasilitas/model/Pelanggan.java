/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasipenyewaanfasilitas.model;

import aplikasipenyewaanfasilitas.exception.BookingValidationException;

/**
 *
 * @author iwaya
 */

//I Wayan Ari Putra 2501020035
//I Made Aldi Wira Kusuma 2501020011
public class Pelanggan {
    private int id;
    private final String nama;
    private final String no_hp;
    
    public Pelanggan(String nama, String no_hp) throws BookingValidationException{
        if (nama == null || nama.trim().isEmpty()) {
            throw new BookingValidationException("Nama pelanggan tidak boleh kosong!");
        }
        if (no_hp == null || !no_hp.trim().matches("\\d{10,15}")) {
            throw new BookingValidationException("Nomor HP harus berupa 10-15 digit angka!");
        }
        this.nama = nama;
        this.no_hp = no_hp;
    }

    public Pelanggan(int id, String nama, String no_hp) {
        this.id = id;
        this.nama = nama;
        this.no_hp = no_hp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public String getNoHp() { return no_hp; }
}
