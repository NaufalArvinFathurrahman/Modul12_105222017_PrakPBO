import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

class DataPenumpangTidakValidException extends RuntimeException {
    public DataPenumpangTidakValidException(String message) {
        super(message);
    }
}

class RuteTidakDitemukanException extends Exception {
    public RuteTidakDitemukanException(String message) {
        super(message);
    }
}

class TiketHabisException extends Exception {
    private String namaKereta;
    private int sisaKursi;

    public TiketHabisException(String message, String namaKereta, int sisaKursi) {
        super(message);
        this.namaKereta = namaKereta;
        this.sisaKursi = sisaKursi;
    }

    public String getNamaKereta() { return namaKereta; }
    public int getSisaKursi() { return sisaKursi; }
}

// Single Responsibility Principle (SRP)
class KeretaApi {
    private String kodeKereta;
    private String namaKereta;
    private String rutePerjalanan;
    private int sisaKursi;

    public KeretaApi(String kodeKereta, String namaKereta, String rutePerjalanan, int kapasitas) {
        this.kodeKereta = kodeKereta;
        this.namaKereta = namaKereta;
        this.rutePerjalanan = rutePerjalanan;
        this.sisaKursi = kapasitas;
    }

    public String getKodeKereta() { return kodeKereta; }
    public String getNamaKereta() { return namaKereta; }
    public String getRutePerjalanan() { return rutePerjalanan; }
    public int getSisaKursi() { return sisaKursi; }

    public void kurangiKursi(int jumlah) {
        this.sisaKursi -= jumlah;
    }
    
    public void tampilkanInfo() {
        System.out.printf("| %-4s | %-12s | %-9s | %-10d |\n", kodeKereta, namaKereta, rutePerjalanan, sisaKursi);
    }
}

// Interface Segregation Principle (ISP)
interface PenyimpananKereta {
    void tambahKereta(KeretaApi kereta);
    KeretaApi cariKereta(String kodeKereta);
    void tampilkanJadwal();
}

// Open/Closed Principle (OCP)
class MemoriPenyimpananKereta implements PenyimpananKereta {
    private List<KeretaApi> daftarKereta = new ArrayList<>();
    
    public void tambahKereta(KeretaApi kereta) {
        daftarKereta.add(kereta);
    }
    
    public KeretaApi cariKereta(String kodeKereta) {
        for (KeretaApi kereta : daftarKereta) {
            if (kereta.getKodeKereta().equalsIgnoreCase(kodeKereta)) {
                return kereta;
            }
        }
        return null;
    }
    
    public void tampilkanJadwal() {
        System.out.println("\n=================================================");
        System.out.println("| KODE | NAMA KERETA  | RUTE      | SISA KURSI |");
        System.out.println("=================================================");
        for (KeretaApi kereta : daftarKereta) {
            kereta.tampilkanInfo();
        }
        System.out.println("=================================================");
    }
}

// Interface Segregation Principle (ISP)
interface FormatStruk {
    void cetakStruk(String nama, String nik, KeretaApi kereta, int jumlah);
}

// Open/Closed Principle (OCP)
class FormatStrukStandar implements FormatStruk {
    public void cetakStruk(String nama, String nik, KeretaApi kereta, int jumlah) {
        System.out.println("\n-------------------------------------------------");
        System.out.println("             STRUK RESERVASI TIKET               ");
        System.out.println("-------------------------------------------------");
        System.out.println("Status       : BERHASIL \u2705"); 
        System.out.println("Nama         : " + nama);
        System.out.println("NIK          : " + nik);
        System.out.println("Kereta       : " + kereta.getNamaKereta() + " (" + kereta.getRutePerjalanan() + ")");
        System.out.println("Jumlah Tiket : " + jumlah);
        System.out.println("-------------------------------------------------");
    }
}

// Single Responsibility Principle (SRP)
class LayananReservasi {
    
    // Dependency Inversion Principle (DIP)
    private PenyimpananKereta penyimpanan;
    private FormatStruk formatStruk;

    public LayananReservasi(PenyimpananKereta penyimpanan, FormatStruk formatStruk) {
        this.penyimpanan = penyimpanan;
        this.formatStruk = formatStruk;
    }

    public void pesanTiket(String kodeKereta, String nik, String namaPenumpang, int jumlahTiket) 
            throws RuteTidakDitemukanException, TiketHabisException {
        
        if (nik == null || nik.length() != 16 || !nik.matches("[0-9]+")) {
            throw new DataPenumpangTidakValidException("NIK tidak valid! Pastikan NIK terdiri dari tepat 16 digit angka tanpa huruf/simbol.");
        }

        KeretaApi keretaPilihan = penyimpanan.cariKereta(kodeKereta);

        if (keretaPilihan == null) {
            throw new RuteTidakDitemukanException("Kereta dengan kode '" + kodeKereta + "' tidak ditemukan dalam sistem kami.");
        }

        if (jumlahTiket > keretaPilihan.getSisaKursi()) {
            throw new TiketHabisException(
                "Maaf, kursi tidak mencukupi untuk jumlah tiket pesanan Anda.",
                keretaPilihan.getNamaKereta(),
                keretaPilihan.getSisaKursi()
            );
        }

        keretaPilihan.kurangiKursi(jumlahTiket); 
        formatStruk.cetakStruk(namaPenumpang, nik, keretaPilihan, jumlahTiket);
    }
}

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        PenyimpananKereta penyimpanan = new MemoriPenyimpananKereta();
        penyimpanan.tambahKereta(new KeretaApi("K01", "Argo Bromo", "JKT - SBY", 50));
        penyimpanan.tambahKereta(new KeretaApi("K02", "Parahyangan", "JKT - BDG", 15));
        
        FormatStruk formatStruk = new FormatStrukStandar();
        LayananReservasi reservasi = new LayananReservasi(penyimpanan, formatStruk);
        
        boolean isRunning = true;

        System.out.println("*************************************************");
        System.out.println("    SELAMAT DATANG DI SISTEM JAVA EXPRESS        ");
        System.out.println("*************************************************");

        try {
            while (isRunning) {
                System.out.println("\n[MENU UTAMA]");
                System.out.println("1. Lihat Jadwal Kereta");
                System.out.println("2. Pesan Tiket");
                System.out.println("3. Keluar");
                System.out.print("Pilih menu (1/2/3): ");

                int pilihan = 0;
                
                try {
                    pilihan = scanner.nextInt();
                    scanner.nextLine(); 
                } catch (InputMismatchException e) {
                    System.out.println(">>> [ERROR] Input menu tidak valid! Harap masukkan angka bulat (1-3).");
                    scanner.nextLine(); 
                    continue; 
                }

                switch (pilihan) {
                    case 1:
                        penyimpanan.tampilkanJadwal();
                        break;

                    case 2:
                        try {
                            System.out.println("\n--- FORM PEMESANAN TIKET ---");
                            System.out.print("Masukkan Kode Kereta: ");
                            String kode = scanner.nextLine();
                            
                            System.out.print("Masukkan NIK Penumpang (16 digit): ");
                            String nik = scanner.nextLine();
                            
                            System.out.print("Masukkan Nama Penumpang: ");
                            String nama = scanner.nextLine();
                            
                            System.out.print("Masukkan Jumlah Tiket: ");
                            int jumlah = scanner.nextInt();
                            scanner.nextLine(); 
                            
                            reservasi.pesanTiket(kode, nik, nama, jumlah);

                        } catch (InputMismatchException e) {
                            System.out.println(">>> [ERROR] Format jumlah tiket salah! Harus berupa angka numerik.");
                            scanner.nextLine(); 
                        } catch (DataPenumpangTidakValidException e) {
                            System.out.println(">>> [GAGAL - NIK SALAH] " + e.getMessage());
                        } catch (RuteTidakDitemukanException e) {
                            System.out.println(">>> [GAGAL - KODE SALAH] " + e.getMessage());
                        } catch (TiketHabisException e) {
                            System.out.println(">>> [GAGAL - KURSI KURANG] " + e.getMessage());
                            System.out.println("    Info tambahan: Kereta " + e.getNamaKereta() + 
                                               " saat ini hanya menyisakan " + e.getSisaKursi() + " kursi.");
                        } catch (Exception e) {
                            System.out.println(">>> [FATAL ERROR] Terjadi kesalahan tak terduga: " + e.getMessage());
                        }
                        break;

                    case 3:
                        System.out.println("\nMempersiapkan proses keluar dari sistem...");
                        isRunning = false;
                        break;

                    default:
                        System.out.println(">>> [PERINGATAN] Menu tidak tersedia. Silakan ketik angka 1, 2, atau 3.");
                        break;
                }
            }
        } finally {
            if (scanner != null) {
                scanner.close(); 
            }
            System.out.println("\n=================================================");
            System.out.println("Terima kasih telah menggunakan layanan JAVA EXPRESS!");
            System.out.println("Koneksi ke database server terminal telah diputus aman.");
            System.out.println("=================================================");
        }
    }
}
