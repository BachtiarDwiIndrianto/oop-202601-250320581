# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya melengkapi AsetFactory.buat agar membuat Ruang, Laptop, dan AlatLab dengan validasi jumlah serta nilai atribut. Saya juga melengkapi LayananDenda agar memakai strategi AturanDenda yang diberikan melalui konstruktor. Saya menambahkan tes untuk jalur pembuatan aset dan strategi denda di folder mahasiswa/.

## Keputusan desain
Saya mengikuti keputusan A-09: waktu akhir peminjaman bersifat eksklusif, jadi jadwal yang mulai tepat ketika sebelumnya selesai tidak bentrok. Keputusan tersebut diuji oleh BatasBentrokTest.selesaiSamaDenganMulai. Tes tambahan mencakup jenis aset, input factory yang salah, delegasi strategi denda, dan penolakan strategi null.

## Kendala
Factory perlu menolak atribut yang jumlahnya keliru dan tetap meneruskan validasi model, misalnya kapasitas ruang harus lebih dari nol. Saya memakai konstruktor tiap model agar validasi model tetap menjadi satu sumber aturan.

## Penggunaan AI
- Alat yang dipakai: OpenAI Codex
- Bagian yang dibantu AI: implementasi AsetFactory, LayananDenda, dan penyusunan tes minggu ke-10.
- Prompt utama: “kerjakan @docs/minngu-10.md”
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya mempertahankan aturan validasi dari konstruktor model dan menyertakan tes batas waktu sesuai keputusan yang sudah tercatat di docs/asumsi.md.
- Satu hal yang saya pahami lebih baik sekarang: Factory memusatkan pemilihan subclass aset, sedangkan Strategy memungkinkan aturan denda diganti tanpa mengubah layanan pemanggil.
