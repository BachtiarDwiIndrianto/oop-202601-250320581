package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.jam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Test;

/**
 * Bukti tes untuk asumsi A-13: kondisi lebih buruk tanpa saksi hanya dicatat (biaya
 * ditetapkan petugas di luar sistem), dan aset RUSAK_BERAT menghalangi serah terima
 * walaupun pengajuan sudah disetujui.
 */
class KondisiDanAsetRusakTest {

    private final Ruang aset = new Ruang("R-kondisi", "Aula", 40);
    private final Peminjam peminjam = new Peminjam("P-kondisi", "Peminjam");

    @Test
    void kondisiLebihBurukDicatatTanpaDendaOtomatis() {
        aset.setKondisi(Kondisi.RUSAK_RINGAN);
        assertThat(aset.getKondisi()).isEqualTo(Kondisi.RUSAK_RINGAN);
        assertThat(aset.bisaDipinjam()).isTrue();
        assertThat(new DendaFlat().hitung(aset, 0)).isZero();
    }

    @Test
    void persetujuanTetapAdaTapiSerahTerimaDitundaSampaiAsetDiperbaiki() {
        Peminjaman p = new Peminjaman("setelah-rusak", peminjam, aset, jam(9), jam(11));
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        aset.setKondisi(Kondisi.RUSAK_BERAT);

        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DISETUJUI);
        assertThat(aset.bisaDipinjam()).isFalse();

        aset.setKondisi(Kondisi.BAIK);
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIPINJAM);
    }
}
