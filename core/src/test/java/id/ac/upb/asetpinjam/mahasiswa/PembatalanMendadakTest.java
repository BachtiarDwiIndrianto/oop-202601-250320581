package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.jam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Test;

/** Bukti tes untuk asumsi A-14: tidak ada sanksi otomatis dan DIAJUKAN tidak boleh langsung dibatalkan. */
class PembatalanMendadakTest {

    @Test
    void diajukanHarusDisetujuiDuluSebelumDibatalkan() {
        Peminjaman p = new Peminjaman("batal", new Peminjam("P-batal", "Peminjam"),
                new Ruang("R-batal", "Aula", 40), jam(9), jam(10));

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);

        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        assertThatCode(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN)).doesNotThrowAnyException();
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }

    @Test
    void statusTerminalTidakDapatBerpindahLagi() {
        Peminjaman p = new Peminjaman("batal-2", new Peminjam("P-batal", "Peminjam"),
                new Ruang("R-batal", "Aula", 40), jam(9), jam(10));
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIPINJAM))
                .isInstanceOf(StatusTidakSahException.class);
    }
}
