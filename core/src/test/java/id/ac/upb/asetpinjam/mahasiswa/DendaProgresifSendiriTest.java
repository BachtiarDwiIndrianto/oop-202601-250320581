package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.model.Ruang;
import org.junit.jupiter.api.Test;

/** Bukti tes untuk asumsi A-08 (rumus denda progresif). */
class DendaProgresifSendiriTest {

    private final Ruang aset = new Ruang("R-progresif", "Aula", 30);

    @Test
    void nolHariTidakMenghasilkanDenda() {
        assertThat(new DendaProgresif().hitung(aset, 0)).isZero();
    }

    @Test
    void mengikutiRumusFlatTambahCeilFlatKaliHariPerTigaPuluh() {
        DendaFlat flat = new DendaFlat();
        DendaProgresif progresif = new DendaProgresif();
        for (int hari : new int[] {1, 7, 15, 30}) {
            long dasar = flat.hitung(aset, hari);
            long tambahan = (long) Math.ceil(dasar * (double) hari / 30);
            assertThat(progresif.hitung(aset, hari)).isEqualTo(dasar + tambahan);
            assertThat(progresif.hitung(aset, hari)).isGreaterThanOrEqualTo(dasar);
        }
        assertThat(aset.hitungDenda(1)).isEqualTo(Varian.aktif().dendaPerHari);
    }

    @Test
    void dendaTidakPernahTurunSaatHariBertambah() {
        DendaProgresif progresif = new DendaProgresif();
        long sebelumnya = 0;
        for (int hari = 1; hari <= 40; hari++) {
            long sekarang = progresif.hitung(aset, hari);
            assertThat(sekarang).isGreaterThanOrEqualTo(sebelumnya);
            sebelumnya = sekarang;
        }
    }
}
