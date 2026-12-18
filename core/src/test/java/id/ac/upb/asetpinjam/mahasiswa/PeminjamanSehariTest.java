package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.jam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import org.junit.jupiter.api.Test;

/** Bukti tes untuk asumsi A-12: aset yang sama boleh dipinjam dua kali sehari bila tidak bertumpang tindih. */
class PeminjamanSehariTest {

    private final Ruang aset = new Ruang("R-sehari", "Aula", 40);

    @Test
    void duaPeminjamanBerurutanPadaHariYangSamaDiperbolehkan() {
        var jadwal = new JadwalPeminjaman(2);
        var peminjam = new id.ac.upb.asetpinjam.model.Peminjam("P-sehari", "Peminjam");
        Peminjaman pagi = new Peminjaman("pagi", peminjam, aset, jam(9), jam(11));
        Peminjaman siang = new Peminjaman("siang", peminjam, aset, jam(11), jam(13));

        assertThatCode(() -> {
            jadwal.ajukan(pagi);
            jadwal.ajukan(siang);
        }).doesNotThrowAnyException();
        assertThat(jadwal.perAset().get("R-sehari")).hasSize(2);
    }

    @Test
    void duaPeminjamanYangTumpangTindihPadaHariYangSamaDitolak() {
        var jadwal = new JadwalPeminjaman(2);
        var peminjam = new id.ac.upb.asetpinjam.model.Peminjam("P-sehari", "Peminjam");
        jadwal.tambah(new Peminjaman("pagi", peminjam, aset, jam(9), jam(11)));

        assertThatThrownBy(() -> jadwal.ajukan(new Peminjaman("tumpang", peminjam, aset, jam(10), jam(12))))
                .isInstanceOf(PeminjamanBentrokException.class);
    }
}
