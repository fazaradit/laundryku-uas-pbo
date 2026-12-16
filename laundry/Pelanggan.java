/**
 * Pelanggan laundry. Status member hanya bisa ditentukan saat objek dibuat
 * dan menentukan apakah pelanggan mendapat diskon 10%.
 *
 * Relasi: association, disimpan sebagai field pelanggan di OrderLaundry;
 * aggregation, ditampung Main di list PELANGGAN.
 */
public class Pelanggan {

    private final String id;
    private final String nama;
    private final boolean member;

    public Pelanggan(String id, String nama, boolean member) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pelanggan wajib diisi.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        this.id = id.trim().toUpperCase();
        this.nama = nama.trim();
        this.member = member;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public boolean isMember() {
        return member;
    }

    public String getJenis() {
        return member ? "Member" : "Reguler";
    }
}
