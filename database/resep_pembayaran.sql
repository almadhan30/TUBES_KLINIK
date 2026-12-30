USE klinik_pratama;

CREATE TABLE IF NOT EXISTS obat (
  id_obat INT AUTO_INCREMENT PRIMARY KEY,
  nama_obat VARCHAR(100) NOT NULL UNIQUE,
  harga BIGINT NOT NULL,
  stok INT NOT NULL
);

CREATE TABLE IF NOT EXISTS resep (
  id_resep INT AUTO_INCREMENT PRIMARY KEY,
  id_pendaftaran INT NOT NULL UNIQUE,
  hasil_pemeriksaan TEXT NOT NULL,
  biaya_pemeriksaan BIGINT NOT NULL,
  tanggal TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_pendaftaran) REFERENCES pendaftaran(id_pendaftaran)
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
