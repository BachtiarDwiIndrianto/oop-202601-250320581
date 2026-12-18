# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan

Saya menyambungkan API, service, repository, DAO, dan PostgreSQL. Implementasi JDBC `AsetRepository` memakai `AsetDAO` dari modul core, dan saya menambahkan repository peminjaman beserta endpoint ajukan, setujui, tolak, batal, pinjam, dan kembalikan. Validasi bentrok/kuota memakai `JadwalPeminjaman`, denda memakai `LayananDenda` dengan `AturanDenda`, dan keterlambatan dibulatkan oleh `HariTerlambat`. Saya juga menulis `Dockerfile`, memperbarui `docker-compose.yml`, UML baru, laporan, dan tes integrasi serta tes asumsi.

## Keputusan desain

Mode JDBC dinyalakan hanya saat `DB_URL` atau `spring.datasource.url` diisi; tanpa itu repository memori tetap dipakai agar tes minggu 12–13 tidak membutuhkan PostgreSQL. Saya tidak mengubah kontrak dosen (`AsetDAO`, `PeminjamanDAO`), melainkan menambahkan `PeminjamDAO` dan `PeminjamanRiwayatDAO` untuk kebutuhan kunci asing dan pembacaan jadwal. SQL tetap berada di DAO; service hanya mengoordinasikan aturan bisnis. Tujuh aturan ambigu dan keputusannya ada di `docs/asumsi.md`, dengan tes pembuktinya di folder `mahasiswa/`.

## Kendala

Kendala utama adalah menjaga tes lama tetap hijau tanpa database lokal sekaligus menyiapkan jalur JDBC untuk CI. Saya mengatakannya dengan bean bersyarat dan komponen pembersih data yang hanya ada di classpath tes. Kendala lain adalah objek aset yang terlepas dari sesi saat dibaca dari JDBC; saya menuliskan perubahannya kembali lewat `AsetDAO.perbarui`. Docker daemon awalnya tidak aktif, jadi saya mengaktifkan Docker Desktop lalu menjalankan `docker compose up --build -d` dan smoke test alur peminjaman; tes dengan `DB_URL` juga hijau dengan 10 tes DAO minggu 11 ikut berjalan.

## Penggunaan AI

- Alat yang dipakai: OpenCode (model Big Pickle).
- Bagian yang dibantu AI: draf `Dockerfile` dan `docker-compose.yml`, kelas konfigurasi database bersyarat, `JdbcAsetRepository`, repository/service/controller peminjaman, ekstensi DAO, `HariTerlambat`, tes integrasi dan tes asumsi, serta draf dokumentasi.
- Prompt utama:
  1. `kerjakan @oop-202601-250320581/docs/minggu-14.md`
  2. Permintaan untuk memastikan tes minggu 1–13 tetap hijau tanpa PostgreSQL lokal sementara CI memakai `DB_URL`.
  3. Permintaan untuk menambah tujuh aturan ambigu dengan tes buatan sendiri dan menyusun laporan dari `docs/templates/laporan.md`.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya menolak mengubah kontrak DAO milik dosen dan memilih antarmuka turunan baru. Saya juga menolak menambah H2 karena akan membuat `DataSource` muncul dan mengaktifkan JDBC secara tidak sengaja pada tes lokal. Saran menyimpan kolom `catatan` saya tunda karena skema bawaan tidak memilikinya; saya catat sebagai celah di laporan. Assertion denda yang memakai `greaterThan(0L)` saya ganti ke `greaterThan(0)` setelah JSON mengembalikan `Integer`.
- Satu hal yang saya pahami lebih baik sekarang: injeksi `ObjectProvider<T>` membuat ketergantungan opsional dapat digunakan secara aman, sehingga satu service yang sama bisa berjalan dengan DAO JDBC maupun tanpa DAO sama sekali.
