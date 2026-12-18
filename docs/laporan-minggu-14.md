# Laporan Minggu 14: Integrasi Individu

## 1. Tujuan dan ruang lingkup

Minggu ini seluruh lapisan disambungkan: REST API (Spring Boot) → service → repository/DAO → PostgreSQL. Modul `api` mendapat implementasi JDBC `AsetRepository` yang memakai `AsetDAO` dari modul `core`, endpoint peminjaman lengkap (ajukan, setujui, pinjam, kembalikan), konfigurasi Docker agar sistem berjalan dari nol, UML akhir, serta pengujian integrasi. Tes terbuka minggu 1–13 tetap dijalankan dan hijau.

## 2. Desain

`PeminjamanController` hanya memetakan HTTP ke `PeminjamanService`. Service menggunakan `JadwalPeminjaman` untuk bentrok/kuota, `Varian` untuk batas durasi ruang, `HariTerlambat` untuk pembulatan keterlambatan, dan `LayananDenda` yang menerima `AturanDenda` melalui injeksi. Tidak ada pernyataan SQL di controller maupun service; SQL hanya ada di kelas DAO milik `core`.

`DatabaseConfig` membuat `DataSource` (HikariCP) dan bean DAO hanya ketika `DB_URL` atau `spring.datasource.url` tersedia. `JdbcAsetRepository` menjadi bean utama dalam mode database, sementara repository memori dipakai bila tidak ada konfigurasi database supaya tes REST lama tetap berjalan tanpa PostgreSQL. Karena kontrak `PeminjamanDAO` dan `AsetDAO` adalah milik dosen, pembacaan seluruh riwayat dan upsert peminjam ditambahkan sebagai antarmuka baru (`PeminjamanRiwayatDAO`, `PeminjamDAO`) dan implementasi JDBC-nya, bukan dengan mengubah kontrak yang sudah ada.

Diagram sumber ada di `docs/uml/class-minggu-14.mmd` dan `docs/uml/sequence-minggu-14.mmd`; prinsip SOLID yang terlihat dijelaskan di `docs/uml/solid.md`.

## 3. Hasil

Perintah yang dijalankan (karena `minggu-aktif.txt` masih berisi `1`, grup tes ditentukan eksplisit):

```text
mvn -B -ntp test "-Dgroups=week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9 | week10 | week11 | week12 | week13 | week14"
```

Ringkasan keluaran tanpa `DB_URL` (mode memori):

```text
core : Tests run: 70, Failures: 0, Errors: 0, Skipped: 10   (tes DAO minggu 11 diskip)
api  : Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Ringkasan keluaran dengan `DB_URL` mengarah ke PostgreSQL hasil `docker compose up --build -d` (mode JDBC, sama seperti CI):

```text
core : Tests run: 70, Failures: 0, Errors: 0, Skipped: 0   (10 tes DAO minggu 11 ikut berjalan)
api  : Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Smoke test terhadap kontainer juga berhasil: `POST /api/aset`, `POST /api/peminjaman`, `setujui`, `pinjam`, dan `kembalikan` mengembalikan status akhir `DIKEMBALIKAN` dengan `denda` 7500 (varian NIM 250320581), dan status aset kembali `TERSEDIA`. Tes baru minggu 14 mencakup alur tersebut, penolakan bentrok (409), pelanggaran durasi ruang (400), validasi field request, peminjaman tidak ditemukan (404), laporan status per periode, ubah aset, dan delegasi repository JDBC ke DAO.

Commit pengumpulan: `minggu-14: ringkasan` — https://github.com/BachtiarDwiIndrianto/oop-202601-250320581/commits/main (commit terakhir pada cabang `main`).

## 4. Keputusan dan asumsi

Tujuh aturan ambigu di `docs/aturan-bisnis.md` dijawab di `docs/asumsi.md` (A-09 sampai A-14), masing-masing dengan tes buatan sendiri di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`. A-08 mencatat rumus denda progresif. Keputusan teknis lain: mode database ditentukan oleh keberadaan `DB_URL`, strategi denda dipilih lewat `asetpinjam.aturan-denda=flat|progresif` (bawaan `flat`), dan skema SQL tidak diubah.

## 5. Kendala dan solusi

1. **Tes minggu 12–13 tanpa PostgreSQL lokal.** Tes lama memakai repository memori dan beberapa pengujian bergantung pada keadaan awal kosong. Solusinya: bean bersyarat (`DatabaseTersediaCondition` / kebalikannya) dan komponen `BersihkanDatabaseSebelumTes` yang hanya ada di classpath tes dan mengosongkan peminjaman lalu aset ketika konteks Spring dibuat dengan database.
2. **Kunci asing pada tabel peminjaman.** `peminjaman.peminjam_id` merujuk ke `peminjam.id`, sehingga menyimpan peminjaman baru bisa gagal bila peminjam belum ada. `JdbcPeminjamanRepository` menyimpan (upsert) peminjam lebih dulu lewat `PeminjamDAO`, baru memanggil `PeminjamanRiwayatDAO`.
3. **Objek aset terlepas dari sesi pada mode JDBC.** Setiap `cariById` mengembalikan salinan, jadi mengubah status aset di objek itu tidak otomatis tersimpan. Service memanggil `AsetDAO.perbarui` secara eksplisit melalui `ObjectProvider` setelah serah terima dan pengembalian; pada mode memori objek yang sama memang langsung berubah.
4. **Keterlambatan tidak selalu hari penuh.** `hitungDenda` hanya menerima hari bulat. `HariTerlambat.dari(Duration)` membulatkan ke atas (1 menit → 1 hari, 25 jam → 2 hari) dan diuji terpisah, sehingga aturan pembulatan tidak tersebar di service.
5. **Docker daemon awalnya tidak aktif.** `docker compose config` berhasil tetapi `docker compose up` menolak karena daemon belum berjalan. Setelah Docker Desktop diaktifkan, `docker compose up --build -d` membangun image dan menjalankan db serta api dari nol; healthcheck PostgreSQL memastikan `schema.sql` dan `seed.sql` selesai sebelum API start. Kredensial memiliki nilai bawaan untuk pengembangan dan dapat ditimpa lewat `.env`; CI memakai service PostgreSQL dengan `DB_URL` yang sama sehingga jalur JDBC tetap teruji pada setiap commit.

## 6. Refleksi

Bila mengulang, saya akan menambahkan migrasi skema (misalnya Flyway) sejak awal dan kolom `catatan` pada pengembalian, sehingga catatan petugas tidak hanya diterima API tetapi benar-benar tersimpan. Saya juga akan memisahkan konfigurasi tes database ke profil Spring tersendiri agar pembersihan data tidak bergantung pada komponen test-scope.
