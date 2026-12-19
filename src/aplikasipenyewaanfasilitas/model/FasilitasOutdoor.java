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
public class FasilitasOutdoor extends Fasilitas{
    public FasilitasOutdoor(int id, String nama, BigDecimal tarifPerJam) throws BookingValidationException {
        super(id, nama, tarifPerJam);
    }

    @Override
    public BigDecimal hitungTotalSewa(int durasiJam) {
        return tarifPerJam.multiply(BigDecimal.valueOf(durasiJam));
    }
    
    @Override
public String getTipeDatabase() { return "OUTDOOR"; }

    @Override
    public String getKeteranganTipe() {
        return "OUTDOOR";
    }
}
