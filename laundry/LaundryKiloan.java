/**
 * Layanan per kilogram.
 *
 * Aturan bisnis khas laundry kiloan: berat dibulatkan ke atas per 0,5 kg
 * (3,2 kg dihitung 3,5 kg). Inilah yang membuat hasil hitungnya berbeda
 * dari layanan satuan meskipun dipanggil lewat method yang sama.
 *
 * Relasi: inheritance, turunan Layanan (extends Layanan).
 */
public class LaundryKiloan extends Layanan {

    public LaundryKiloan(String kode, String nama, long tarif) {
        super(kode, nama, tarif);
    }

    @Override
    public String getSatuan() {
        return "kg";
    }

    @Override
    public long hitungBiaya(double qty) {
        validasiQty(qty);
        double beratDibulatkan = Math.ceil(qty * 2) / 2.0; // ke atas per 0,5 kg
        return Math.round(getTarif() * beratDibulatkan);
    }
}
