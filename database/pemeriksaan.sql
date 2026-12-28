USE klinik_pratama;

CREATE TABLE IF NOT EXISTS pemeriksaan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode_pendaftaran VARCHAR(30) NOT NULL,
    nama_pasien VARCHAR(100) NOT NULL,
    username_dokter VARCHAR(50) NOT NULL,
    keluhan TEXT NOT NULL,
    diagnosa TEXT NOT NULL,
    resep_obat TEXT,
    catatan_dokter TEXT,
    tanggal_periksa DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_dokter_tanggal (username_dokter, tanggal_periksa)
);
