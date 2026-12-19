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
public class FasilitasIndoor extends Fasilitas  {
     private static final BigDecimal BIAYA_AC_PER_JAM = new BigDecimal("15000");

    public FasilitasIndoor(int id, String nama, BigDecimal tarifPerJam)throws BookingValidationException {
        super(id, nama, tarifPerJam);
    }

    @Override
    public BigDecimal hitungTotalSewa(int durasiJam) {
        BigDecimal tarifGabungan = tarifPerJam.add(BIAYA_AC_PER_JAM);
        return tarifGabungan.multiply(BigDecimal.valueOf(durasiJam));
    }
    
    @Override
    public String getTipeDatabase() { return "INDOOR"; }

    @Override
    public String getKeteranganTipe() {
        return "INDOOR +AC Rp15rb/jam";
    }
}
