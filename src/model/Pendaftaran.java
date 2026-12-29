package model;

import java.util.Date;

/** Model data pendaftaran. Menghubungkan pasien dan petugas yang melayani. */
public class Pendaftaran {
    private int idPendaftaran;
    private int idPasien;
    private int idUser;
    private Date tanggalPendaftaran;
    private String keluhanAwal;
    private String status;

    public Pendaftaran() {
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public void setIdPendaftaran(int idPendaftaran) {
        this.idPendaftaran = idPendaftaran;
    }

    public int getIdPasien() {
        return idPasien;
    }

    public void setIdPasien(int idPasien) {
        this.idPasien = idPasien;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public Date getTanggalPendaftaran() {
        return tanggalPendaftaran;
    }

    public void setTanggalPendaftaran(Date tanggalPendaftaran) {
        this.tanggalPendaftaran = tanggalPendaftaran;
    }

    public String getKeluhanAwal() {
        return keluhanAwal;
    }

    public void setKeluhanAwal(String keluhanAwal) {
        this.keluhanAwal = keluhanAwal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void ubahStatus(String status) {
        setStatus(status);
    }
}