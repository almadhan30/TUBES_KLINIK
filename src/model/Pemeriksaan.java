package model;

import java.time.LocalDateTime;

public class Pemeriksaan {
    private int id;
    private String kodePendaftaran;
    private String namaPasien;
    private String usernameDokter;
    private String keluhan;
    private String diagnosa;
    private String resepObat;
    private String catatanDokter;
    private LocalDateTime tanggalPeriksa;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodePendaftaran() { return kodePendaftaran; }
    public void setKodePendaftaran(String kodePendaftaran) { this.kodePendaftaran = kodePendaftaran; }

    public String getNamaPasien() { return namaPasien; }
    public void setNamaPasien(String namaPasien) { this.namaPasien = namaPasien; }

    public String getUsernameDokter() { return usernameDokter; }
    public void setUsernameDokter(String usernameDokter) { this.usernameDokter = usernameDokter; }

    public String getKeluhan() { return keluhan; }
    public void setKeluhan(String keluhan) { this.keluhan = keluhan; }

    public String getDiagnosa() { return diagnosa; }
    public void setDiagnosa(String diagnosa) { this.diagnosa = diagnosa; }

    public String getResepObat() { return resepObat; }
    public void setResepObat(String resepObat) { this.resepObat = resepObat; }

    public String getCatatanDokter() { return catatanDokter; }
    public void setCatatanDokter(String catatanDokter) { this.catatanDokter = catatanDokter; }

    public LocalDateTime getTanggalPeriksa() { return tanggalPeriksa; }
    public void setTanggalPeriksa(LocalDateTime tanggalPeriksa) { this.tanggalPeriksa = tanggalPeriksa; }
}
