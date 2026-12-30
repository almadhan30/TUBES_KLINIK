package model;

import java.util.ArrayList;
import java.util.List;

public class Resep {
    private int idPemeriksaan;
    private long biayaPemeriksaan;
    private final List<DetailResep> details = new ArrayList<>();

    public int getIdPemeriksaan() { return idPemeriksaan; }
    public void setIdPemeriksaan(int id) { this.idPemeriksaan = id; }
    public long getBiayaPemeriksaan() { return biayaPemeriksaan; }
    public void setBiayaPemeriksaan(long biaya) { this.biayaPemeriksaan = biaya; }
    public List<DetailResep> getDetails() { return details; }

    public long getBiayaObat() {
        return details.stream().mapToLong(DetailResep::getSubtotal).sum();
    }

    public long getTotal() { return getBiayaObat() + biayaPemeriksaan; }
}