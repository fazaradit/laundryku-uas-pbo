/**
 * Pembayaran tunai: berhasil bila uang yang diterima cukup.
 * Kembalian dihitung lewat method terpisah agar class ini tidak
 * mencampur logika bisnis dengan tampilan.
 *
 * Relasi: realization, implements MetodePembayaran.
 */
public class BayarTunai implements MetodePembayaran {

    private final long uangDiterima;

    public BayarTunai(long uangDiterima) {
        if (uangDiterima <= 0) {
            throw new IllegalArgumentException("Uang tunai harus lebih dari 0.");
        }
        this.uangDiterima = uangDiterima;
    }

    public long getKembalian(long total) {
        return uangDiterima - total;
    }

    @Override
    public boolean bayar(long total) {
        return uangDiterima >= total;
    }

    @Override
    public String getNama() {
        return "Tunai";
    }
}
