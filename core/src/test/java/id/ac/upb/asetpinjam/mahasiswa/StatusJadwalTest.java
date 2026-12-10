package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Test;

class StatusJadwalTest {
    @Test
    void statusTerminalTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman ditolak = pinjam("tolak", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 8, 9);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);
        assertThatCode(() -> jadwal.ajukan(pinjam("baru", TestSupport.peminjam("P2"),
                TestSupport.ruang("R-1"), 8, 9))).doesNotThrowAnyException();
    }

    @Test
    void diajukanTidakDihitungDalamKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = TestSupport.peminjam("P-kuota");
        for (int i = 0; i < kuota; i++) {
            jadwal.tambah(pinjam("menunggu" + i, peminjam, TestSupport.laptop("L-menunggu" + i), 8, 9));
        }
        assertThatCode(() -> jadwal.ajukan(pinjam("satu-lagi", peminjam,
                TestSupport.laptop("L-baru"), 10, 11))).doesNotThrowAnyException();
    }

    @Test
    void kuotaDanBentrokTidakMengubahJadwalSaatGagal() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = TestSupport.peminjam("P-kuota");
        for (int i = 0; i < kuota; i++) {
            Peminjaman aktif = pinjam("aktif" + i, peminjam, TestSupport.laptop("L-aktif" + i), 8, 9);
            aktif.ubahStatus(StatusPeminjaman.DISETUJUI);
            jadwal.tambah(aktif);
        }
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("lebih", peminjam,
                TestSupport.laptop("L-lebih"), 10, 11))).isInstanceOf(KuotaHabisException.class);
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("bentrok", TestSupport.peminjam("P2"),
                TestSupport.laptop("L-aktif0"), 8, 9))).isInstanceOf(PeminjamanBentrokException.class);
    }
}
