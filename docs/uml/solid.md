# Prinsip SOLID yang tampak pada kode

## Single Responsibility Principle (SRP)

`Peminjaman` menyimpan data satu pengajuan, memvalidasi rentang waktunya saat dibuat, dan mengelola transisi status. `JadwalPeminjaman` hanya mengelola kumpulan pengajuan, bentrok waktu, dan kuota. `PeminjamanService` mengoordinasikan alur HTTP ke domain tanpa berisi SQL, sedangkan `JdbcPeminjamanRiwayatDAO` dan `JdbcAsetDAO` satu-satunya tempat pernyataan SQL berada. Pemisahan ini membuat perubahan penyimpanan tidak mengubah controller atau aturan bisnis.

## Open/Closed Principle (OCP)

`Aset` adalah kelas abstrak dengan `hitungDenda(int)` yang diimplementasikan oleh `Laptop`, `Ruang`, dan `AlatLab`. Jenis aset baru bisa ditambahkan sebagai subclass tanpa mengubah pemanggil yang bekerja terhadap tipe `Aset`. Strategi denda juga terbuka untuk perluasan: `DendaFlat` dan `DendaProgresif` mengimplementasikan `AturanDenda`, dan `DatabaseConfig` memilih implementasi lewat properti `asetpinjam.aturan-denda`.

## Dependency Inversion Principle (DIP)

`LayananDenda` bergantung pada abstraksi `AturanDenda`, bukan kelas konkret, sehingga aturan dapat diganti lewat injeksi konstruktor. Lapisan API bergantung pada kontrak `AsetRepository`, `PeminjamanRepository`, `AsetDAO`, `PeminjamDAO`, dan `PeminjamanRiwayatDAO`; `DatabaseConfig` yang memilih implementasi JDBC atau memori. Controller tidak pernah membuat DAO atau koneksi sendiri.

## Interface Segregation Principle (ISP)

Kontrak DAO dipisah sesuai kebutuhan pemanggil: `PeminjamanDAO` hanya berisi operasi peminjaman dasar, `PeminjamanRiwayatDAO` menambahkan pembacaan seluruh riwayat untuk jadwal, dan `PeminjamDAO` menangani baris peminjam yang diperlukan karena kunci asing. Service tidak dipaksa bergantung pada metode yang tidak dipakainya.

## Batas implementasi saat ini

`catatan` pada `PengembalianRequest` diterima API tetapi belum disimpan karena `sql/schema.sql` belum memiliki kolom untuk catatan. Persetujuan juga belum memiliki aturan khusus per jenis aset selain validasi status dan kondisi; FR-4 dipenuhi sebagai endpoint persetujuan umum dan celah ini dicatat di laporan minggu 14.
