/**
 * Satu baris item di dalam order.
 *
 * Association ke Layanan: item memakai layanan yang sudah ada di katalog.
 * Baris {@link #getSubtotal()} adalah titik dynamic dispatch, karena
 * layanan.hitungBiaya(qty) bisa berjalan sebagai LaundryKiloan atau LaundrySatuan.
 *
 * Relasi: association ke Layanan; bagian (composition) dari OrderLaundry.
 */
public class ItemOrder {

    private final Layanan layanan; // association: memakai layanan dari katalog
    private final double qty;

    public ItemOrder(Layanan layanan, double qty) {
        if (layanan == null) {
            throw new IllegalArgumentException("Layanan tidak boleh null.");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
        }
        this.layanan = layanan;
        this.qty = qty;
    }

    public Layanan getLayanan() {
        return layanan;
    }

    public double getQty() {
        return qty;
    }

    public long getSubtotal() {
        return layanan.hitungBiaya(qty); // polymorphism
    }
}
