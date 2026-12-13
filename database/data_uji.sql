USE klinik_pratama;

INSERT IGNORE INTO users (username, password_hash, nama_lengkap, role, aktif) VALUES
('admin01', 'REPLACE_WITH_HASH_ADMIN', 'Admin Klinik', 'ADMIN', TRUE),
('resepsionis01', 'REPLACE_WITH_HASH_RESEPSIONIS', 'Petugas Pendaftaran', 'RESEPSIONIS', TRUE),
('dokter01', 'REPLACE_WITH_HASH_DOKTER', 'dr. Pratama', 'DOKTER', TRUE);
