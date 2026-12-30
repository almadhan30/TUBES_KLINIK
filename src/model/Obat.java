package model;

public class Obat {
    private final int idObat;
    private final String nama;
    private final long harga;
    private final int stok;

    public Obat(int idObat, String nama, long harga, int stok) {
        this.idObat = idObat;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public int getIdObat() { return idObat; }
    public String getNama() { return nama; }
    public long getHarga() { return harga; }
    public int getStok() { return stok; }

    @Override
    public String toString() { return nama + " (Rp" + harga + ", stok " + stok + ")"; }
}
