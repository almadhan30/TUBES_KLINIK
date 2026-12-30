package model;

import java.util.ArrayList;
import java.util.List;

public class Resep {
    private int idPendaftaran;
    private String hasilPemeriksaan;
    private long biayaPemeriksaan;
    private final List<DetailResep> details = new ArrayList<>();

    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int id) { this.idPendaftaran = id; }
    public String getHasilPemeriksaan() { return hasilPemeriksaan; }
    public void setHasilPemeriksaan(String hasil) { this.hasilPemeriksaan = hasil; }
    public long getBiayaPemeriksaan() { return biayaPemeriksaan; }
    public void setBiayaPemeriksaan(long biaya) { this.biayaPemeriksaan = biaya; }
    public List<DetailResep> getDetails() { return details; }

    public long getBiayaObat() {
        return details.stream().mapToLong(DetailResep::getSubtotal).sum();
    }

    public long getTotal() { return getBiayaObat() + biayaPemeriksaan; }
}
