package model;

public class DetailResep {
    private final Obat obat;
    private final int jumlah;
    private final String aturanPakai;

    public DetailResep(Obat obat, int jumlah, String aturanPakai) {
        this.obat = obat;
        this.jumlah = jumlah;
        this.aturanPakai = aturanPakai;
    }

    public Obat getObat() { return obat; }
    public int getJumlah() { return jumlah; }
    public String getAturanPakai() { return aturanPakai; }
    public long getSubtotal() { return obat.getHarga() * jumlah; }
}
