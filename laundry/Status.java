/**
 * Status pesanan laundry.
 *
 * Alur hanya bisa maju satu tahap dan tidak bisa mundur, karena status
 * berikutnya ditentukan oleh enum itu sendiri (bukan input bebas berupa String).
 *
 * Relasi: association, disimpan sebagai field status di OrderLaundry.
 */
public enum Status {

    DITERIMA("Diterima"),
    DICUCI("Sedang Dicuci"),
    SIAP_DIAMBIL("Siap Diambil"),
    SELESAI("Selesai");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Status berikutnya, atau null bila sudah final (SELESAI). */
    public Status berikutnya() {
        Status[] semua = values();
        int posisi = ordinal() + 1;
        return posisi < semua.length ? semua[posisi] : null;
    }

    /** Pembayaran hanya boleh saat cucian siap diambil. */
    public boolean bolehBayar() {
        return this == SIAP_DIAMBIL;
    }
}
