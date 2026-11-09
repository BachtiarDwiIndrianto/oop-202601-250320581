package id.ac.upb.asetpinjam.mahasiswa;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import java.time.LocalDateTime;

/**
 * FOLDER INI MILIK ANDA. Tulis tes Anda sendiri di sini (minggu 7 dan seterusnya).
 *
 * <p>Tes dosen sengaja tidak menentukan: apakah peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama
 * bentrok? Putuskan, catat alasannya di docs/asumsi.md, lalu tuliskan tesnya di sini.
 * Hapus @Disabled setelah Anda mengisinya.
 *
 * <p>Syarat minggu 10: folder ini memuat minimal 8 tes (tidak termasuk contoh bawaan ini).
 */
@Tag("week7")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulai() {
        var jadwal = new JadwalPeminjaman(1);
        var aset = new Ruang("R-1", "Ruang 1", 20);
        var peminjam = new Peminjam("P1", "Peminjam 1");
        jadwal.tambah(new Peminjaman("1", peminjam, aset,
                LocalDateTime.of(2026, 3, 2, 9, 0),
                LocalDateTime.of(2026, 3, 2, 11, 0)));
        var berikutnya = new Peminjaman("2", peminjam, aset,
                LocalDateTime.of(2026, 3, 2, 11, 0),
                LocalDateTime.of(2026, 3, 2, 13, 0));

        assertThat(jadwal.bentrok(berikutnya)).isFalse();
    }
}
