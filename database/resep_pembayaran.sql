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

-- Membuat ulang tabel resep lama (data resep dan pembayaran uji ikut terhapus)
DROP TABLE IF EXISTS pembayaran, detail_resep, resep;

CREATE TABLE IF NOT EXISTS obat (
  id_obat INT AUTO_INCREMENT PRIMARY KEY,
  nama_obat VARCHAR(100) NOT NULL UNIQUE,
  harga BIGINT NOT NULL,
  stok INT NOT NULL
);

CREATE TABLE IF NOT EXISTS resep (
  id_resep INT AUTO_INCREMENT PRIMARY KEY,
  id_pemeriksaan INT NOT NULL UNIQUE,
  biaya_pemeriksaan BIGINT NOT NULL,
  tanggal TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_pemeriksaan) REFERENCES pemeriksaan(id)
);

CREATE TABLE IF NOT EXISTS detail_resep (
  id_detail INT AUTO_INCREMENT PRIMARY KEY,
  id_resep INT NOT NULL,
  id_obat INT NOT NULL,
  jumlah INT NOT NULL,
  harga_satuan BIGINT NOT NULL,
  aturan_pakai VARCHAR(100),
  FOREIGN KEY (id_resep) REFERENCES resep(id_resep) ON DELETE CASCADE,
  FOREIGN KEY (id_obat) REFERENCES obat(id_obat)
);

CREATE TABLE IF NOT EXISTS pembayaran (
  id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
  id_resep INT NOT NULL UNIQUE,
  biaya_obat BIGINT NOT NULL,
  biaya_pemeriksaan BIGINT NOT NULL,
  total BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'BELUM LUNAS',
  metode VARCHAR(20),
  tanggal_bayar DATETIME,
  FOREIGN KEY (id_resep) REFERENCES resep(id_resep) ON DELETE CASCADE
);