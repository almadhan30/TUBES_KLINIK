-- Tabel pasien dan pendaftaran (modul Miftah). Jalankan setelah schema.sql.
USE klinik_pratama;

CREATE TABLE IF NOT EXISTS pasien (
  id_pasien INT AUTO_INCREMENT PRIMARY KEY,
  nik VARCHAR(16) NOT NULL UNIQUE,
  nama_pasien VARCHAR(100) NOT NULL,
  tanggal_lahir DATE,
  jenis_kelamin ENUM('L','P'),
  alamat TEXT,
  no_telepon VARCHAR(20),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pendaftaran (
  id_pendaftaran INT AUTO_INCREMENT PRIMARY KEY,
  id_pasien INT NOT NULL,
  id_user INT NOT NULL,
  tanggal_pendaftaran DATETIME NOT NULL,
  keluhan_awal TEXT,
  status VARCHAR(30) NOT NULL,
  FOREIGN KEY (id_pasien) REFERENCES pasien(id_pasien),
  FOREIGN KEY (id_user) REFERENCES users(id)
);