/**
 * Pembayaran QRIS dengan nomor referensi transaksi.
 *
 * Relasi: realization, implements MetodePembayaran.
 */
public class BayarQris implements MetodePembayaran {

    private final String referensi;

    public BayarQris(String referensi) {
        if (referensi == null || referensi.trim().isEmpty()) {
            throw new IllegalArgumentException("Referensi QRIS wajib diisi.");
        }
        this.referensi = referensi.trim();
    }

    @Override
    public boolean bayar(long total) {
        return total > 0;
    }

    @Override
    public String getNama() {
        return "QRIS [" + referensi + "]";
    }
}
