package model;

public class Pembayaran {
    private final int idPembayaran;
    private final int idResep;
    private final String namaPasien;
    private final long biayaObat;
    private final long biayaPemeriksaan;
    private final long total;
    private final String status;
    private final String metode;

    public Pembayaran(int idPembayaran, int idResep, String namaPasien, long biayaObat,
            long biayaPemeriksaan, long total, String status, String metode) {
        this.idPembayaran = idPembayaran;
        this.idResep = idResep;
        this.namaPasien = namaPasien;
        this.biayaObat = biayaObat;
        this.biayaPemeriksaan = biayaPemeriksaan;
        this.total = total;
        this.status = status;
        this.metode = metode;
    }

    public int getIdPembayaran() { return idPembayaran; }
    public int getIdResep() { return idResep; }
    public String getNamaPasien() { return namaPasien; }
    public long getBiayaObat() { return biayaObat; }
    public long getBiayaPemeriksaan() { return biayaPemeriksaan; }
    public long getTotal() { return total; }
    public String getStatus() { return status; }
    public String getMetode() { return metode; }
}
