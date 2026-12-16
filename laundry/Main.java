import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Menu console LaundryKu.
 *
 * Class ini menjadi "lapisan tampilan + penyimpanan sederhana": mengelola
 * daftar layanan, pelanggan, dan order, serta memvalidasi seluruh input
 * agar program tidak berhenti karena salah ketik.
 *
 * Relasi: aggregation ke Layanan, Pelanggan, dan OrderLaundry. Main hanya
 * menampung objek di list; objeknya dibuat di luar list itu sendiri.
 */
public class Main {

    // aggregation: Main hanya wadah, objeknya dibuat di muatDataContoh()/buatOrderBaru()
    private static final List<Layanan> KATALOG = new ArrayList<>();
    private static final List<Pelanggan> PELANGGAN = new ArrayList<>();
    private static final List<OrderLaundry> ORDER = new ArrayList<>();
    private static final Scanner SC = new Scanner(System.in);

    private static int nomorNota = 0;

    public static void main(String[] args) {
        muatDataContoh();
        try {
            int pilih;
            do {
                tampilkanMenu();
                pilih = bacaInt("Pilih menu: ", 0, 6);
                System.out.println();
                switch (pilih) {
                    case 1:
                        tampilkanKatalog();
                        break;
                    case 2:
                        buatOrder();
                        break;
                    case 3:
                        prosesStatus();
                        break;
                    case 4:
                        pembayaran();
                        break;
                    case 5:
                        laporan();
                        break;
                    case 6:
                        buktiPolymorphism();
                        break;
                    case 0:
                        System.out.println("Terima kasih. Program selesai.");
                        break;
                    default:
                        System.out.println("Menu tidak dikenal.");
                }
            } while (pilih != 0);
        } catch (InputSelesai e) {
            System.out.println("\n(Input berakhir, program ditutup.)");
        }
    }

    // ------------------------------------------------------------- menu

    private static void tampilkanMenu() {
        System.out.println();
        System.out.println("=== LAUNDRYKU ===");
        System.out.println("1. Katalog layanan & pelanggan");
        System.out.println("2. Buat order (alur 1: terima cucian)");
        System.out.println("3. Proses status (alur 2: produksi)");
        System.out.println("4. Pembayaran & struk (alur 3: bayar)");
        System.out.println("5. Laporan");
        System.out.println("6. Bukti polymorphism");
        System.out.println("0. Keluar");
    }

    private static void tampilkanKatalog() {
        System.out.println("--- Katalog Layanan ---");
        for (Layanan layanan : KATALOG) {
            System.out.print("  ");
            layanan.cetakInfo();
        }
        System.out.println();
        System.out.println("--- Pelanggan ---");
        for (Pelanggan pelanggan : PELANGGAN) {
            System.out.println("  " + pelanggan.getId() + "  " + pelanggan.getNama()
                    + " (" + pelanggan.getJenis() + ")");
        }
    }

    private static void buatOrder() {
        System.out.println("--- Pilih Pelanggan ---");
        for (int i = 0; i < PELANGGAN.size(); i++) {
            Pelanggan pelanggan = PELANGGAN.get(i);
            System.out.println((i + 1) + ". " + pelanggan.getNama() + " (" + pelanggan.getJenis() + ")");
        }
        int idxPelanggan = bacaInt("Nomor pelanggan: ", 1, PELANGGAN.size());
        Pelanggan pelanggan = PELANGGAN.get(idxPelanggan - 1);

        OrderLaundry order = buatOrderBaru(pelanggan);
        System.out.println("Nota baru: " + order.getNoNota());

        boolean tambahLagi;
        do {
            System.out.println();
            System.out.println("--- Pilih Layanan ---");
            for (int i = 0; i < KATALOG.size(); i++) {
                System.out.print((i + 1) + ". ");
                KATALOG.get(i).cetakInfo();
            }
            int idxLayanan = bacaInt("Nomor layanan: ", 1, KATALOG.size());
            Layanan layanan = KATALOG.get(idxLayanan - 1);

            double qty = bacaDouble("Jumlah (" + layanan.getSatuan() + "): ", 0.1, 500);
            try {
                order.tambahItem(layanan, qty);
                ItemOrder terakhir = order.getItems().get(order.getItems().size() - 1);
                System.out.println("  + " + layanan.getNama() + " = " + rupiah(terakhir.getSubtotal()));
            } catch (IllegalArgumentException e) {
                System.out.println("  ! " + e.getMessage());
            }
            tambahLagi = bacaYaTidak("Tambah item lain? (y/n): ");
        } while (tambahLagi);

        if (pelanggan.isMember()) {
            order.setDiskon(new DiskonMember());
            System.out.println("  > Diskon member 10% diterapkan.");
        } else {
            order.setDiskon(new TanpaDiskon());
            System.out.println("  > Pelanggan reguler, tanpa diskon.");
        }

        System.out.println();
        order.cetakInfo();
    }

    private static void prosesStatus() {
        List<OrderLaundry> aktif = orderBelumLunas();
        if (aktif.isEmpty()) {
            System.out.println("Tidak ada order aktif (semua sudah lunas).");
            return;
        }

        System.out.println("--- Order Aktif ---");
        for (int i = 0; i < aktif.size(); i++) {
            OrderLaundry order = aktif.get(i);
            System.out.println((i + 1) + ". " + order.getNoNota()
                    + " | " + order.getPelanggan().getNama()
                    + " | " + order.getStatus().getLabel()
                    + " | " + rupiah(order.total()));
        }

        int idx = bacaInt("Pilih order: ", 1, aktif.size());
        OrderLaundry order = aktif.get(idx - 1);

        Status sekarang = order.getStatus();
        Status berikutnya = sekarang.berikutnya();
        System.out.println("Status sekarang  : " + sekarang.getLabel());
        if (berikutnya == null) {
            System.out.println("Status sudah final.");
            return;
        }
        System.out.println("Status berikutnya: " + berikutnya.getLabel());

        if (!bacaYaTidak("Majukan status? (y/n): ")) {
            System.out.println("Dibatalkan.");
            return;
        }
        try {
            System.out.println("Status " + order.getNoNota() + " sekarang: " + order.majukanStatus());
        } catch (IllegalStateException e) {
            System.out.println("  ! " + e.getMessage());
        }
    }

    private static void pembayaran() {
        List<OrderLaundry> belumLunas = orderBelumLunas();
        if (belumLunas.isEmpty()) {
            System.out.println("Tidak ada order yang belum dibayar.");
            return;
        }

        System.out.println("--- Order Belum Lunas ---");
        for (int i = 0; i < belumLunas.size(); i++) {
            OrderLaundry order = belumLunas.get(i);
            System.out.println((i + 1) + ". " + order.getNoNota()
                    + " | " + order.getStatus().getLabel()
                    + " | " + rupiah(order.total()));
        }

        int idx = bacaInt("Pilih order: ", 1, belumLunas.size());
        OrderLaundry order = belumLunas.get(idx - 1);

        if (!order.getStatus().bolehBayar()) {
            System.out.println("  ! Status masih " + order.getStatus().getLabel()
                    + ". Majukan dulu ke SIAP DIAMBIL lewat menu 3.");
            return;
        }

        long total = order.total();
        System.out.println("Total tagihan: " + rupiah(total));
        System.out.println("1. Tunai");
        System.out.println("2. QRIS");
        int pilih = bacaInt("Metode bayar: ", 1, 2);

        MetodePembayaran metode;
        if (pilih == 1) {
            long uang = bacaUang("Uang diterima (Rp): ");
            metode = new BayarTunai(uang);
        } else {
            metode = new BayarQris("QR-" + System.currentTimeMillis());
        }

        try {
            long dibayar = order.bayar(metode);
            System.out.println("Pembayaran berhasil via " + metode.getNama()
                    + " sebesar " + rupiah(dibayar) + ".");
            if (metode instanceof BayarTunai) {
                System.out.println("Kembalian: " + rupiah(((BayarTunai) metode).getKembalian(dibayar)));
            }
            System.out.println();
            order.cetakInfo();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  ! " + e.getMessage());
        }
    }

    private static void laporan() {
        int lunas = 0;
        long pendapatan = 0;
        Map<String, Long> omzetLayanan = new LinkedHashMap<>();
        Map<String, Integer> jumlahMetode = new LinkedHashMap<>();
        Map<String, Long> nilaiMetode = new LinkedHashMap<>();

        for (OrderLaundry order : ORDER) {
            if (order.isLunas()) {
                lunas++;
                pendapatan += order.total();
            }
            for (ItemOrder item : order.getItems()) {
                String nama = item.getLayanan().getNama();
                long sebelumnya = omzetLayanan.containsKey(nama) ? omzetLayanan.get(nama) : 0;
                omzetLayanan.put(nama, sebelumnya + item.getSubtotal());
            }
            if (order.isLunas()) {
                String metode = order.getMetodeBayar().getNama();
                int jumlah = jumlahMetode.containsKey(metode) ? jumlahMetode.get(metode) : 0;
                long nilai = nilaiMetode.containsKey(metode) ? nilaiMetode.get(metode) : 0;
                jumlahMetode.put(metode, jumlah + 1);
                nilaiMetode.put(metode, nilai + order.total());
            }
        }

        System.out.println("=== LAPORAN ===");
        System.out.println("Jumlah order   : " + ORDER.size());
        System.out.println("Sudah lunas    : " + lunas);
        System.out.println("Pendapatan     : " + rupiah(pendapatan));

        System.out.println();
        System.out.println("--- Omzet per layanan ---");
        for (String nama : omzetLayanan.keySet()) {
            System.out.printf("%-24s %14s%n", nama, rupiah(omzetLayanan.get(nama)));
        }

        System.out.println();
        System.out.println("--- Metode pembayaran ---");
        if (jumlahMetode.isEmpty()) {
            System.out.println("(belum ada pembayaran)");
        } else {
            for (String metode : jumlahMetode.keySet()) {
                System.out.printf("%-24s %2d order %14s%n", metode,
                        jumlahMetode.get(metode), rupiah(nilaiMetode.get(metode)));
            }
        }
    }

    private static void buktiPolymorphism() {
        double qty = 3.2;
        System.out.println("Satu variabel bertipe Layanan, satu loop, method hitungBiaya yang sama,");
        System.out.println("tetapi hasilnya berbeda karena aturan tiap subclass:\n");
        System.out.printf("%-16s %-16s %10s %14s%n", "Class", "Layanan", "Qty", "Biaya");
        System.out.println("-------------------------------------------------------------");
        for (Layanan layanan : KATALOG) {
            String qtyTeks = String.format("%.1f", qty).replace('.', ',');
            System.out.printf("%-16s %-16s %10s %14s%n",
                    layanan.getClass().getSimpleName(),
                    layanan.getNama(),
                    qtyTeks + " " + layanan.getSatuan(),
                    rupiah(layanan.hitungBiaya(qty)));
        }
        System.out.println("-------------------------------------------------------------");
        System.out.println("Kiloan: berat dibulatkan ke atas per 0,5 kg.");
        System.out.println("Satuan: jumlah dibulatkan ke atas ke bilangan bulat.");
    }

    // ------------------------------------------------------------- bantuan

    private static OrderLaundry buatOrderBaru(Pelanggan pelanggan) {
        nomorNota++;
        String tanggal = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String noNota = "ORD-" + tanggal + "-" + String.format("%03d", nomorNota);
        OrderLaundry order = new OrderLaundry(noNota, pelanggan);
        ORDER.add(order);
        return order;
    }

    private static List<OrderLaundry> orderBelumLunas() {
        List<OrderLaundry> hasil = new ArrayList<>();
        for (OrderLaundry order : ORDER) {
            if (!order.isLunas()) {
                hasil.add(order);
            }
        }
        return hasil;
    }

    private static void muatDataContoh() {
        KATALOG.add(new LaundryKiloan("L01", "Cuci Kering", 7_000));
        KATALOG.add(new LaundryKiloan("L02", "Cuci Setrika", 10_000));
        KATALOG.add(new LaundrySatuan("L03", "Bed Cover", 25_000));
        KATALOG.add(new LaundrySatuan("L04", "Sepatu", 30_000));

        PELANGGAN.add(new Pelanggan("P01", "Budi Santoso", true));
        PELANGGAN.add(new Pelanggan("P02", "Siti Aminah", false));

        OrderLaundry contoh = buatOrderBaru(PELANGGAN.get(0));
        contoh.tambahItem(KATALOG.get(1), 3.5);
        contoh.setDiskon(new DiskonMember());
        contoh.majukanStatus();
    }

    private static String rupiah(long nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }

    private static String bacaTeks(String label) {
        while (true) {
            System.out.print(label);
            if (!SC.hasNextLine()) {
                throw new InputSelesai();
            }
            String teks = SC.nextLine().trim();
            if (!teks.isEmpty()) {
                return teks;
            }
            System.out.println("  ! Input tidak boleh kosong.");
        }
    }

    private static int bacaInt(String label, int min, int max) {
        while (true) {
            try {
                int nilai = Integer.parseInt(bacaTeks(label));
                if (nilai >= min && nilai <= max) {
                    return nilai;
                }
                System.out.println("  ! Pilihan harus antara " + min + " - " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  ! Masukkan angka bulat.");
            }
        }
    }

    private static double bacaDouble(String label, double min, double max) {
        while (true) {
            try {
                double nilai = Double.parseDouble(bacaTeks(label).replace(',', '.'));
                if (nilai >= min && nilai <= max) {
                    return nilai;
                }
                System.out.println("  ! Nilai harus antara " + min + " - " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  ! Masukkan angka, contoh: 3,5");
            }
        }
    }

    private static long bacaUang(String label) {
        while (true) {
            try {
                long nilai = Long.parseLong(bacaTeks(label).replace(".", "").replace(",", ""));
                if (nilai > 0) {
                    return nilai;
                }
                System.out.println("  ! Nominal harus lebih dari 0.");
            } catch (NumberFormatException e) {
                System.out.println("  ! Masukkan angka, contoh: 50000");
            }
        }
    }

    private static boolean bacaYaTidak(String label) {
        while (true) {
            String teks = bacaTeks(label);
            if (teks.equalsIgnoreCase("y")) {
                return true;
            }
            if (teks.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("  ! Jawab y atau n.");
        }
    }

    private static class InputSelesai extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
