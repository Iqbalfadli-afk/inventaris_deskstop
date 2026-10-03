package models;

public class Barang {
    private String idBarang;
    private String namaBarang;
    private int idKategori;
    private int stok;

    public Barang(String idBarang, String namaBarang, int idKategori, int stok) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.idKategori = idKategori;
        this.stok = stok;
    }

    // Getter dan Setter (Encapsulation)
    public String getIdBarang() { return idBarang; }
    public void setIdBarang(String idBarang) { this.idBarang = idBarang; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }
}