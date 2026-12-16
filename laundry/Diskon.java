/**
 * Interface aturan diskon (Strategy).
 *
 * Memisahkan perhitungan diskon dari OrderLaundry supaya aturan baru
 * (mis. diskon ulang tahun) tidak mengubah class order.
 *
 * Relasi: dependency dari OrderLaundry; realisasi oleh TanpaDiskon dan DiskonMember.
 */
public interface Diskon {

    String getNama();

    /** Nominal diskon untuk subtotal tertentu. */
    long hitung(long subtotal);
}
