import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Order laundry milik satu pelanggan.
 *
 * Relasi:
 * - composition ke ItemOrder (item dibuat di dalam, tidak dipakai order lain),
 * - association ke Pelanggan dan Status,
 * - dependency ke Diskon dan MetodePembayaran (hanya lewat interface),
 * - realization: implements Printable.
 */
public class OrderLaundry implements Printable {

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final String noNota;
    private final Pelanggan pelanggan;
    private final LocalDateTime waktuMasuk;
    private final List<ItemOrder> items; // composition: item dibuat di dalam order ini

    private Status status;                    // association: enum status order
    private Diskon diskon;                    // dependency: hanya tahu kontrak Diskon
    private MetodePembayaran metodeBayar;     // dependency: hanya tahu kontrak MetodePembayaran

    public OrderLaundry(String noNota, Pelanggan pelanggan) {
        if (noNota == null || noNota.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor nota wajib diisi.");
        }
        if (pelanggan == null) {
            throw new IllegalArgumentException("Order harus memiliki pelanggan.");
        }
        this.noNota = noNota.trim().toUpperCase();
        this.pelanggan = pelanggan;
        this.waktuMasuk = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.status = Status.DITERIMA;
        this.diskon = new TanpaDiskon();
    }

    public String getNoNota() {
        return noNota;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public List<ItemOrder> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isLunas() {
        return metodeBayar != null;
    }

    public MetodePembayaran getMetodeBayar() {
        return metodeBayar;
    }

    /** Item dibuat di dalam order (composition) dan ditolak bila order sudah diproses. */
    public void tambahItem(Layanan layanan, double qty) {
        if (isLunas()) {
            throw new IllegalStateException("Order " + noNota + " sudah lunas, item tidak bisa ditambah.");
        }
        if (status != Status.DITERIMA) {
            throw new IllegalStateException("Item hanya bisa ditambah saat status Diterima. Sekarang: "
                    + status.getLabel() + ".");
        }
        items.add(new ItemOrder(layanan, qty));
    }

    public void setDiskon(Diskon diskon) {
        if (diskon == null) {
            throw new IllegalArgumentException("Diskon tidak boleh null.");
        }
        if (isLunas()) {
            throw new IllegalStateException("Order sudah lunas, diskon tidak bisa diubah.");
        }
        this.diskon = diskon;
    }

    public long subtotal() {
        long total = 0;
        for (ItemOrder item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public long total() {
        return subtotal() - diskon.hitung(subtotal());
    }

    /** Maju satu tahap status. @return label status baru */
    public String majukanStatus() {
        if (isLunas()) {
            throw new IllegalStateException("Order " + noNota + " sudah selesai.");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Order belum memiliki item.");
        }
        Status berikutnya = status.berikutnya();
        if (berikutnya == null) {
            throw new IllegalStateException("Status " + status.getLabel() + " sudah final.");
        }
        status = berikutnya;
        return status.getLabel();
    }

    /** Bayar order. Hanya boleh saat SIAP DIAMBIL. @return total yang dibayar */
    public long bayar(MetodePembayaran metode) {
        if (metode == null) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih.");
        }
        if (isLunas()) {
            throw new IllegalStateException("Order " + noNota + " sudah lunas.");
        }
        if (!status.bolehBayar()) {
            throw new IllegalStateException("Pembayaran hanya bisa saat status SIAP DIAMBIL. Sekarang: "
                    + status.getLabel() + ".");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Order belum memiliki item.");
        }

        long total = total();
        if (!metode.bayar(total)) {
            throw new IllegalStateException("Pembayaran gagal: uang kurang dari " + rupiah(total) + ".");
        }
        this.metodeBayar = metode;
        this.status = Status.SELESAI;
        return total;
    }

    @Override
    public void cetakInfo() {
        System.out.println("==========================================");
        System.out.println("NOTA      : " + noNota);
        System.out.println("Pelanggan : " + pelanggan.getNama() + " (" + pelanggan.getJenis() + ")");
        System.out.println("Masuk     : " + waktuMasuk.format(FORMAT_WAKTU));
        System.out.println("Status    : " + status.getLabel());
        System.out.println("------------------------------------------");

        int nomor = 1;
        for (ItemOrder item : items) {
            String qtyTeks = String.format("%.1f", item.getQty()).replace('.', ',');
            System.out.printf("%d. %-26s %10s %-4s %12s%n",
                    nomor++,
                    item.getLayanan().getNama(),
                    qtyTeks,
                    item.getLayanan().getSatuan(),
                    rupiah(item.getSubtotal()));
        }
        if (items.isEmpty()) {
            System.out.println("(belum ada item)");
        }

        System.out.println("------------------------------------------");
        long subtotal = subtotal();
        long diskonNilai = diskon.hitung(subtotal);
        String diskonTeks = diskonNilai > 0 ? "-" + rupiah(diskonNilai) : rupiah(0);
        System.out.printf("%-40s %14s%n", "Subtotal", rupiah(subtotal));
        System.out.printf("%-40s %14s%n", "Diskon (" + diskon.getNama() + ")", diskonTeks);
        System.out.printf("%-40s %14s%n", "TOTAL", rupiah(total()));
        System.out.println("Pembayaran: " + (isLunas() ? metodeBayar.getNama() + " - LUNAS" : "BELUM LUNAS"));
        System.out.println("==========================================");
    }

    private static String rupiah(long nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }
}
