/**
 * Diskon khusus pelanggan member: 10% dari subtotal.
 *
 * Relasi: realization, implements Diskon.
 */
public class DiskonMember implements Diskon {

    private static final double PERSEN = 10.0;

    @Override
    public String getNama() {
        return "Member 10%";
    }

    @Override
    public long hitung(long subtotal) {
        return Math.round(subtotal * PERSEN / 100.0);
    }
}
