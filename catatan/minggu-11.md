# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
Saya mengimplementasikan `JdbcAsetDAO` untuk menyimpan, mencari, menampilkan, memperbarui, dan menghapus aset. Saya juga mengimplementasikan `JdbcPeminjamanDAO` untuk menyimpan peminjaman, mencarinya beserta data peminjam dan aset, serta memperbarui status. Query menggunakan `PreparedStatement`, resource JDBC ditutup dengan try-with-resources, dan kegagalan SQL dibungkus sebagai `DataAksesException`.

## Keputusan desain
Hierarki aset disimpan dalam satu tabel `aset` sesuai skema yang tersedia. Kolom khusus subjenis yang tidak berlaku diisi `NULL`; saat membaca, `AsetFactory` membentuk objek dari kolom jenis dan atributnya. Peminjam dimuat dengan `JOIN`, sedangkan aset dimuat melalui `AsetDAO` yang diinjeksi.

## Kendala
Pemetaan kelas turunan ke kolom nullable perlu menjaga atribut khusus tiap jenis tetap benar. Saya mengisi kolom yang tidak terpakai sebagai `NULL`, lalu mengembalikan status dan kondisi aset setelah objek dibuat oleh factory. Tes DAO belum dijalankan karena memerlukan database PostgreSQL dan konfigurasi `DB_URL`, `DB_USER`, serta `DB_PASSWORD`.

## Penggunaan AI
- Alat yang dipakai: OpenAI Codex.
- Bagian yang dibantu AI: implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, serta penyusunan catatan ini.
- Prompt utama: “Bantu saya kerjakan docs/minggu-11.md dan penjelasanya”.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Belum ada perubahan atau penolakan terhadap implementasi. Saya perlu meninjau kode dan memastikan saya dapat menjelaskan tiap query, pemetaan kolom, dan penanganan resource sebelum mengumpulkannya.
- Satu hal yang saya pahami lebih baik sekarang: `PreparedStatement` memisahkan nilai input dari teks SQL dan membantu mencegah input diperlakukan sebagai perintah SQL.
