package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Test;

class Minggu10FactoryStrategyTest {
    @Test
    void factoryMengisiKapasitasRuang() {
        Ruang ruang = (Ruang) AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "80");
        assertThat(ruang.getKapasitas()).isEqualTo(80);
    }

    @Test
    void factoryMengisiSpesifikasiDanInventarisLaptop() {
        Laptop laptop = (Laptop) AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i7/32GB", "INV-7");
        assertThat(laptop.getSpesifikasi()).isEqualTo("i7/32GB");
        assertThat(laptop.getNomorInventaris()).isEqualTo("INV-7");
    }

    @Test
    void factoryMengisiLaboratoriumDanRisikoAlat() {
        AlatLab alat = (AlatLab) AsetFactory.buat(JenisAset.ALAT_LAB, "A-1", "Mikroskop", "Lab Biologi", "TINGGI");
        assertThat(alat.getLaboratorium()).isEqualTo("Lab Biologi");
        assertThat(alat.getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
    }

    @Test
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X", "Aset")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakJumlahAtributKeliru() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-1", "Alat", "Lab", "RENDAH", "ekstra"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakAngkaDanEnumTidakValid() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "banyak")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-1", "Alat", "Lab", "KRITIS"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMemakaiStrategiYangDiberikan() {
        var aset = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda((target, hari) -> 123L).hitung(aset, 2)).isEqualTo(123L);
    }

    @Test
    void layananDendaMendelegasikanKeStrategiFlat() {
        var aset = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda(new DendaFlat()).hitung(aset, 3)).isEqualTo(aset.hitungDenda(3));
    }

    @Test
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
