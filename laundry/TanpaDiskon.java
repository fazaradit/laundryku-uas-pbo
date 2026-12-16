/**
 * Diskon default untuk pelanggan reguler.
 *
 * Relasi: realization, implements Diskon.
 */
public class TanpaDiskon implements Diskon {

    @Override
    public String getNama() {
        return "Tanpa diskon";
    }

    @Override
    public long hitung(long subtotal) {
        return 0;
    }
}
