/**
 * Abstract class induk semua layanan laundry.
 *
 * Encapsulation: semua atribut private final dan divalidasi di konstruktor.
 * Polymorphism: subclass wajib mengisi rumus {@link #hitungBiaya(double)},
 * sehingga pemanggilan lewat tipe Layanan menghasilkan angka berbeda.
 *
 * Relasi:
 * - inheritance: diwarisi LaundryKiloan dan LaundrySatuan (extends Layanan);
 * - realization: implements Printable;
 * - association: dipakai ItemOrder sebagai field layanan;
 * - aggregation: ditampung Main di list KATALOG.
 */
public abstract class Layanan implements Printable {

    private final String kode;
    private final String nama;
    private final long tarif;

    protected Layanan(String kode, String nama, long tarif) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode layanan wajib diisi.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        if (tarif <= 0) {
            throw new IllegalArgumentException("Tarif layanan harus lebih dari 0.");
        }
        this.kode = kode.trim().toUpperCase();
        this.nama = nama.trim();
        this.tarif = tarif;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public long getTarif() {
        return tarif;
    }

    /** Satuan hitung: "kg" atau "pcs". */
    public abstract String getSatuan();

    /** Rumus biaya masing-masing jenis layanan. */
    public abstract long hitungBiaya(double qty);

    protected void validasiQty(double qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
    }

    @Override
    public void cetakInfo() {
        String tarifTeks = String.format("%,d", tarif).replace(',', '.');
        System.out.println("[" + kode + "] " + nama + " - Rp" + tarifTeks + "/" + getSatuan());
    }
}
