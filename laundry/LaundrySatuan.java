/**
 * Layanan per potong/pasang.
 *
 * Berbeda dari kiloan: jumlah item tidak bisa setengah, sehingga dibulatkan
 * ke atas ke bilangan bulat (1,2 pcs dihitung 2 pcs).
 *
 * Relasi: inheritance, turunan Layanan (extends Layanan).
 */
public class LaundrySatuan extends Layanan {

    public LaundrySatuan(String kode, String nama, long tarif) {
        super(kode, nama, tarif);
    }

    @Override
    public String getSatuan() {
        return "pcs";
    }

    @Override
    public long hitungBiaya(double qty) {
        validasiQty(qty);
        return Math.round(getTarif() * Math.ceil(qty));
    }
}
