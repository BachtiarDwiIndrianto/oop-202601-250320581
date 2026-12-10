# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: (isi)
- Alasan: (isi)
- Dampak ke kode: (isi)
- Tes yang membuktikan: (isi)

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-08: rumus denda progresif
- Pertanyaan: Bagaimana denda progresif bertambah berdasarkan lama keterlambatan?
- Keputusan: Denda progresif adalah denda flat ditambah `ceil(denda flat × hari terlambat / 30)`.
- Alasan: Tambahan selalu tidak negatif dan tidak menurun ketika hari bertambah; pada hari ke-30 tambahan sama dengan denda flat.
- Dampak ke kode: `DendaProgresif.hitung` menghitung tambahan dengan aritmetika bilangan bulat, lalu membatasi hasil pada `Long.MAX_VALUE` jika terjadi overflow.
- Tes yang membuktikan: `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`.

## A-09: batas waktu bentrok
- Pertanyaan: Apakah peminjaman 09:00–11:00 dan 11:00–13:00 pada aset yang sama bentrok?
- Keputusan: Tidak. Interval peminjaman memakai batas akhir eksklusif, sehingga peminjaman boleh dimulai tepat ketika peminjaman sebelumnya selesai.
- Alasan: Aset bisa langsung digunakan oleh peminjam berikutnya tanpa waktu kosong tambahan.
- Dampak ke kode: `JadwalPeminjaman.bentrok` memeriksa irisan interval dengan perbandingan ketat.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai`.

## A-10: status yang menempati jadwal dan kuota
- Pertanyaan: Apakah DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: DIAJUKAN, DISETUJUI, DIPINJAM, dan TERLAMBAT menempati jadwal. DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak. DIAJUKAN tidak dihitung dalam kuota; kuota hanya menghitung laptop berstatus DISETUJUI atau DIPINJAM sesuai aturan pasti.
- Alasan: Pengajuan yang menunggu keputusan perlu mencegah pemesanan ganda, sedangkan pengajuan ditolak, dibatalkan, atau selesai sudah tidak memegang waktu aset. Aturan kuota secara eksplisit membatasi hitungan pada status aktif.
- Dampak ke kode: `JadwalPeminjaman.bentrok` mengabaikan status terminal; pemeriksaan kuota hanya menghitung status DISETUJUI dan DIPINJAM.
- Tes yang membuktikan: `StatusJadwalTest.statusTerminalTidakMenempatiJadwal` dan `StatusJadwalTest.diajukanTidakDihitungDalamKuota`.
