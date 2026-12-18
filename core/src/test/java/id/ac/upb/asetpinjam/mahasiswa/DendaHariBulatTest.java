package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.HariTerlambat;
import id.ac.upb.asetpinjam.model.Ruang;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Bukti tes untuk asumsi A-11: keterlambatan dibulatkan ke atas ke hari penuh. */
class DendaHariBulatTest {

    private final Ruang aset = new Ruang("R-terlambat", "Aula", 30);

    @Test
    void satuMenitDihitungSatuHari() {
        int hari = HariTerlambat.dari(Duration.ofMinutes(1));
        assertThat(hari).isEqualTo(1);
        assertThat(new DendaFlat().hitung(aset, hari)).isEqualTo(aset.hitungDenda(1));
    }

    @Test
    void duaPuluhLimaJamDihitungDuaHari() {
        assertThat(HariTerlambat.dari(Duration.ofHours(25))).isEqualTo(2);
        assertThat(HariTerlambat.dari(Duration.ofHours(24))).isEqualTo(1);
    }

    @Test
    void tepatSehariTidakDitambahDanNanosecondMembulatkan() {
        assertThat(HariTerlambat.dari(Duration.ofDays(1))).isEqualTo(1);
        assertThat(HariTerlambat.dari(Duration.ofDays(1).plusNanos(1))).isEqualTo(2);
        assertThat(HariTerlambat.dari(Duration.ZERO)).isZero();
    }
}
