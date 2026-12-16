/**
 * Interface metode pembayaran (Strategy).
 *
 * OrderLaundry hanya bergantung pada interface ini, sehingga metode bayar
 * baru cukup dibuat sebagai class baru tanpa mengubah OrderLaundry.
 *
 * Relasi: dependency dari OrderLaundry; realisasi oleh BayarTunai dan BayarQris.
 */
public interface MetodePembayaran {

    /** @return true bila pembayaran berhasil divalidasi. */
    boolean bayar(long total);

    String getNama();
}
