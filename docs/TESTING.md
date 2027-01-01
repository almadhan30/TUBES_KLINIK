# Catatan Pengujian

- Kompilasi src/*.java ke out dengan lib/*: berhasil.
- Alur GUI: DashboardView role DOKTER membuka PemeriksaanDokterView sesuai username aktif.
- CRUD, pencarian riwayat, dan export resep TXT ke exports/ sudah diverifikasi.
- Autentikasi: login dokter01 masih menunggu hash final di tabel users sesuai kesepakatan tim.
## Update Pasca-Sinkronisasi (6cb2960)
- Modul tim sudah masuk: \ResepView\, \ObatView\, \PembayaranView\, dan \MenuView\.
- Verifikasi \DashboardView\ masih mengarahkan role \DOKTER\ ke \PemeriksaanDokterView\.
- Uji ulang \LoginView\ -> \DashboardView\ -> \PemeriksaanDokterView\ (lookup, CRUD, export TXT) -> \Buka Form Resep\.
