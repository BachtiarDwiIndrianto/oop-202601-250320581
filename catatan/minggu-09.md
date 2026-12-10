# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Saya melengkapi perpindahan status peminjaman agar mengikuti aturan bisnis dan menolak transisi yang tidak sah tanpa mengubah status. Saya juga melengkapi `JadwalPeminjaman.ajukan` untuk memeriksa bentrok dan kuota laptop sebelum menambahkan pengajuan, serta membuat pesan exception yang menjelaskan konteks kegagalannya.

## Keputusan desain
Status DIAJUKAN, DISETUJUI, DIPINJAM, dan TERLAMBAT masih menempati jadwal. DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak lagi menempati jadwal. DIAJUKAN tidak dihitung dalam kuota laptop karena kuota hanya menghitung status DISETUJUI dan DIPINJAM. Keputusan ini dicatat sebagai A-10 di `docs/asumsi.md` dan diuji di `StatusJadwalTest`.

## Kendala
Pemeriksaan bentrok yang hanya melihat daftar akan tetap menganggap peminjaman yang sudah ditolak atau dibatalkan sebagai pemakaian aset. Saya membuat pemeriksaan status sebelum membandingkan interval, sementara pengecekan kuota menggunakan status aktif yang ditentukan aturan bisnis.

## Penggunaan AI
- Alat yang dipakai: OpenAI Codex
- Bagian yang dibantu AI: implementasi exception, `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan`, tes aturan status jadwal, dan dokumentasi.
- Prompt utama: “tolong kerjakan miggu-09 dan jelaskan”
- Yang saya ubah atau tolak dari saran AI, dan alasannya: (Tinjau implementasi dan sesuaikan dengan keputusan serta pemahaman Anda sendiri.)
- Satu hal yang saya pahami lebih baik sekarang: Validasi harus dilakukan sebelum mutasi koleksi atau status supaya kondisi objek tetap konsisten saat exception terjadi.
