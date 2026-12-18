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

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Tujuh aturan ambigu dijawab oleh A-09 sampai A-14;
A-08 adalah keputusan tambahan mengenai rumus denda progresif.

## A-08: rumus denda progresif

- Pertanyaan: Bagaimana denda progresif bertambah berdasarkan lama keterlambatan?
- Keputusan: Denda progresif adalah denda flat ditambah `ceil(denda flat × hari terlambat / 30)`.
- Alasan: Tambahan selalu tidak negatif dan tidak menurun ketika hari bertambah; pada hari ke-30 tambahan sama dengan denda flat.
- Dampak ke kode: `DendaProgresif.hitung` menghitung tambahan dengan aritmetika bilangan bulat, lalu membatasi hasil pada `Long.MAX_VALUE` jika terjadi overflow.
- Tes yang membuktikan: `DendaProgresifSendiriTest` (dan tes bawaan `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`).

## A-09: batas waktu bentrok (aturan ambigu 1)

- Pertanyaan: Apakah peminjaman 09:00–11:00 dan 11:00–13:00 pada aset yang sama bentrok?
- Keputusan: Tidak. Interval peminjaman memakai batas akhir eksklusif, sehingga peminjaman boleh dimulai tepat ketika peminjaman sebelumnya selesai.
- Alasan: Aset bisa langsung digunakan oleh peminjam berikutnya tanpa waktu kosong tambahan.
- Dampak ke kode: `JadwalPeminjaman.bentrok` memeriksa irisan interval dengan perbandingan ketat; dipanggil dari `PeminjamanService.ajukan`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai`.

## A-10: status yang menempati jadwal dan kuota (aturan ambigu 7)

- Pertanyaan: Apakah DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: DIAJUKAN, DISETUJUI, DIPINJAM, dan TERLAMBAT menempati jadwal. DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak. DIAJUKAN tidak dihitung dalam kuota; kuota hanya menghitung laptop berstatus DISETUJUI atau DIPINJAM sesuai aturan pasti.
- Alasan: Pengajuan yang menunggu keputusan perlu mencegah pemesanan ganda, sedangkan pengajuan ditolak, dibatalkan, atau selesai sudah tidak memegang waktu aset. Aturan kuota secara eksplisit membatasi hitungan pada status aktif.
- Dampak ke kode: `JadwalPeminjaman.bentrok` mengabaikan status terminal; pemeriksaan kuota hanya menghitung status DISETUJUI dan DIPINJAM.
- Tes yang membuktikan: `StatusJadwalTest.statusTerminalTidakMenempatiJadwal` dan `StatusJadwalTest.diajukanTidakDihitungDalamKuota`.

## A-11: pembulatan keterlambatan ke hari penuh (aturan ambigu 2)

- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam, sedangkan `hitungDenda` hanya menerima hari bulat?
- Keputusan: Keterlambatan dibulatkan ke atas ke hari penuh. 1 menit menjadi 1 hari, tepat 24 jam menjadi 1 hari, 25 jam menjadi 2 hari, dan tanpa keterlambatan menjadi 0 hari.
- Alasan: Tarif yang tersedia adalah tarif harian, sehingga pemakaian sedikit melebihi batas sudah memakai satu hari tarif. Pembulatan ke atas juga membuat denda monoton terhadap lama keterlambatan.
- Dampak ke kode: `HariTerlambat.dari(Duration)` dipanggil oleh `PeminjamanService.kembalikan` sebelum hasilnya dilewatkan ke `LayananDenda.hitung`.
- Tes yang membuktikan: `DendaHariBulatTest.satuMenitDihitungSatuHari`, `DendaHariBulatTest.duaPuluhLimaJamDihitungDuaHari`, `DendaHariBulatTest.tepatSehariTidakDitambahDanNanosecondMembulatkan`.

## A-12: dua peminjaman aset yang sama dalam satu hari (aturan ambigu 3)

- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, selama kedua rentang waktu tidak tumpang tindih. Peminjam yang sama tidak menambah pembatasan khusus; kuota laptop tetap berlaku terpisah.
- Alasan: Aturan pasti hanya melarang irisan waktu pada aset yang sama. Tanggal kalender bukan pembatas, jadi jadwal pagi dan siang adalah dua pemakaian yang sah.
- Dampak ke kode: `PeminjamanService.ajukan` membangun `JadwalPeminjaman` dari seluruh peminjaman tersimpan, lalu memanggil `ajukan` yang menolak hanya jika `bentrok` atau kuota terlampaui.
- Tes yang membuktikan: `PeminjamanSehariTest.duaPeminjamanBerurutanPadaHariYangSamaDiperbolehkan` dan `PeminjamanSehariTest.duaPeminjamanYangTumpangTindihPadaHariYangSamaDitolak`.

## A-13: kondisi lebih buruk tanpa saksi dan aset rusak setelah persetujuan (aturan ambigu 4 dan 5)

- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi? Apa yang terjadi pada pengajuan yang sudah disetujui bila aset dinyatakan rusak sebelum serah terima?
- Keputusan: Sistem tidak mengenakan denda otomatis untuk kerusakan tanpa saksi. Petugas mencatat kondisi akhir lewat `PengembalianRequest.kondisi`; field `catatan` diterima API tetapi belum disimpan karena skema belum memiliki kolomnya. Aset dengan kondisi `RUSAK_BERAT` menolak serah terima meskipun status peminjaman sudah `DISETUJUI`; status persetujuan tetap dipertahankan sampai petugas memerbaiki kondisi atau membatalkan peminjaman.
- Alasan: Besaran biaya perbaikan tidak ada di aturan pasti dan tidak boleh direkayasa menjadi denda keterlambatan. Status persetujuan adalah keputusan, sedangkan kelayakan fisik aset diperiksa ulang saat serah terima.
- Dampak ke kode: `Aset.bisaDipinjam`, `PeminjamanService.pinjam`, `PeminjamanService.kembalikan`, `AsetService.ubah`, dan `GlobalExceptionHandler` (AsetTidakTersediaException menjadi 409).
- Tes yang membuktikan: `KondisiDanAsetRusakTest.kondisiLebihBurukDicatatTanpaDendaOtomatis` dan `KondisiDanAsetRusakTest.persetujuanTetapAdaTapiSerahTerimaDitundaSampaiAsetDiperbaiki`.

## A-14: pembatalan mendadak (aturan ambigu 6)

- Pertanyaan: Apakah pembatalan mendadak (kurang dari 1 jam sebelum mulai) dikenai sanksi? Bolehkah `DIAJUKAN` langsung `DIBATALKAN`?
- Keputusan: Tidak ada sanksi otomatis. `DIAJUKAN` tidak boleh langsung menjadi `DIBATALKAN`; peminjaman harus disetujui terlebih dahulu, lalu dibatalkan. Status terminal tidak dapat berpindah lagi.
- Alasan: Tidak ada tarif sanksi yang ditentukan, dan daftar transisi di aturan pasti tidak memuat `DIAJUKAN -> DIBATALKAN`. Menolak transisi lebih aman daripada diam-diam mengubah status.
- Dampak ke kode: `Peminjaman.ubahStatus` melempar `StatusTidakSahException`; endpoint `POST /api/peminjaman/{id}/batal` memanggil layanan yang memetakan exception tersebut ke HTTP 409.
- Tes yang membuktikan: `PembatalanMendadakTest.diajukanHarusDisetujuiDuluSebelumDibatalkan` dan `PembatalanMendadakTest.statusTerminalTidakDapatBerpindahLagi`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

- Konfigurasi `DB_URL` (atau `spring.datasource.url`) menentukan repository JDBC; tanpa itu tes REST memakai repository memori. Skema tidak diubah supaya `sql/schema.sql` bawaan dosen tetap dipakai.
- Strategi denda dipilih lewat `asetpinjam.aturan-denda=flat|progresif` (bawaan `flat`) dan disuntikkan ke service melalui `LayananDenda`.
- Tidak ada SQL di controller maupun service; seluruh pernyataan SQL berada di kelas DAO pada modul `core`.
