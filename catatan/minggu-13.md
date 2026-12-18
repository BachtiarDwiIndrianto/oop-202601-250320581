# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Saya menambahkan validasi Jakarta pada request aset, termasuk validasi atribut bersyarat sesuai jenis aset. `GlobalExceptionHandler` mengubah kegagalan validasi menjadi HTTP 400 dengan pesan per field dan mempertahankan pemetaan error domain ke 400, kode ganda ke 409, serta aset yang tidak ditemukan ke 404. Endpoint laporan menghitung jumlah aset per jenis menggunakan stream dan kolektor.

## Keputusan desain
Saya memilih constraint tingkat record untuk atribut yang bergantung pada jenis. Validator menambahkan pelanggaran pada nama field terkait, sehingga respons tetap berguna seperti `kesalahan.kapasitas` tanpa mewajibkan kapasitas pada laptop atau alat lab. Nilai kapasitas negatif tetap menjadi aturan domain dan diterjemahkan dari `IllegalArgumentException` ke `pesan`. Agregasi laporan memakai metode generik `<T>` dengan fungsi pemilih kunci; ini dapat menghitung jumlah untuk tipe objek laporan apa pun tanpa menggandakan operasi stream.

## Kendala
Validasi atribut bersyarat tidak cocok dipasang sebagai `@NotNull` langsung pada setiap field karena atribut untuk jenis lain memang boleh kosong. Saya menyelesaikannya dengan validator tingkat record dan menempelkan setiap pelanggaran pada field yang harus diperbaiki.

## Penggunaan AI
- Alat yang dipakai: OpenAI Codex.
- Bagian yang dibantu AI: constraint dan validator request, `AsetController`, `GlobalExceptionHandler`, agregasi laporan generik, dan draf catatan ini.
- Prompt utama: “kerjakan oop-202601-250320581\\docs\\minggu-13.md”.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Validasi atribut khusus jenis saya implementasikan sebagai constraint tingkat record agar tiap pesan menunjuk field yang benar dan tidak salah mewajibkan atribut milik jenis lain. Agregator dibuat sebagai metode generik yang dipakai langsung oleh endpoint laporan.
- Satu hal yang saya pahami lebih baik sekarang: constraint tingkat objek dapat menghasilkan pelanggaran pada property node, sementara metode generik dapat menerima fungsi pemilih kunci untuk memisahkan jenis data dari cara agregasinya.
