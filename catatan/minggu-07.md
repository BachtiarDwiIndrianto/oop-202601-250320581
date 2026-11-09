# Catatan Minggu 07: Koleksi dan jadwal

## Yang saya kerjakan
Saya melengkapi pemeriksaan bentrok, pengurutan jadwal berdasarkan waktu mulai, pengelompokan peminjaman berdasarkan kode aset, dan penghapusan berdasarkan ID di `JadwalPeminjaman`. Bentrok diperiksa hanya untuk aset yang sama dan menggunakan aturan interval batas akhir eksklusif.

## Keputusan desain
Peminjaman yang selesai tepat saat peminjaman berikutnya dimulai tidak dianggap bentrok. Saya mempertahankan `List` sebagai penyimpanan utama karena operasi yang diminta cukup dilakukan dengan iterasi, lalu menghasilkan salinan terurut atau peta kelompok saat diperlukan. Keputusan batas waktu dicatat sebagai A-09 di `docs/asumsi.md`.

## Kendala
Tes dosen tidak menentukan perilaku ketika waktu selesai sama dengan waktu mulai. Saya memilih batas akhir eksklusif dan menambahkan tes `BatasBentrokTest.selesaiSamaDenganMulai` untuk memastikan perilakunya.

## Penggunaan AI
- Alat yang dipakai: OpenAI Codex
- Bagian yang dibantu AI: implementasi `JadwalPeminjaman.bentrok`, `semuaUrutMulai`, `perAset`, `hapus`, tes batas waktu, serta dokumentasi keputusan.
- Prompt utama: “bantu saya kerjakan minggu-07 kasih penjelasan yang lengkap biar ga binggung”
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (Tinjau implementasi dan lengkapi dengan keputusan serta perubahan Anda sendiri.)
- Satu hal yang saya pahami lebih baik sekarang: Interval dengan batas akhir eksklusif memungkinkan peminjaman berurutan pada aset yang sama tanpa dianggap tumpang tindih.
