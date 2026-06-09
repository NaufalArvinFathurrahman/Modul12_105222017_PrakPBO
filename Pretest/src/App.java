import java.util.List;

class Buku {
    private String judul;
    public Buku(String judul) { this.judul = judul; }
    public String getJudul() { return judul; }
}

class Anggota {
    private String nama;
    public Anggota(String nama) { this.nama = nama; }
}

class PencariBuku {
    public Buku cariBerdasarkanJudul(String judul, List<Buku> katalog) {
        return null; 
    }
}

class ProsesPeminjaman {
    public void pinjamBuku(Anggota anggota, Buku buku) {
    }
}

interface PenghitungDenda {
    double hitungDenda(int hariTerlambat);
}

class PenghitungDendaStandar implements PenghitungDenda {
    public double hitungDenda(int hariTerlambat) {
        return hariTerlambat * 5000.0;
    }
}

interface FormatStruk {
    String formatStruk(double jumlahDenda);
}

class FormatStrukTeks implements FormatStruk {
    public String formatStruk(double jumlahDenda) {
        return "Total Denda: " + jumlahDenda;
    }
}

class FormatStrukTabel implements FormatStruk {
    public String formatStruk(double jumlahDenda) {
        return "| Total Denda | " + jumlahDenda + " |";
    }
}

class ManajerPerpustakaan {
    private PencariBuku pencari;
    private ProsesPeminjaman peminjam;
    private PenghitungDenda penghitungDenda;
    private FormatStruk formatStruk;

    public ManajerPerpustakaan(PencariBuku pencari, ProsesPeminjaman peminjam, 
                               PenghitungDenda penghitungDenda, FormatStruk formatStruk) {
        this.pencari = pencari;
        this.peminjam = peminjam;
        this.penghitungDenda = penghitungDenda;
        this.formatStruk = formatStruk;
    }

    public void prosesPengembalian(int hariTerlambat) {
        double denda = penghitungDenda.hitungDenda(hariTerlambat);
        String struk = formatStruk.formatStruk(denda);
        System.out.println(struk);
    }
}

public class App {
    public static void main(String[] args) {
        PencariBuku pencari = new PencariBuku();
        ProsesPeminjaman peminjam = new ProsesPeminjaman();
        PenghitungDenda penghitungDenda = new PenghitungDendaStandar();
        FormatStruk format = new FormatStrukTabel();

        ManajerPerpustakaan manajer = new ManajerPerpustakaan(pencari, peminjam, penghitungDenda, format);
        manajer.prosesPengembalian(3);
    }
}
