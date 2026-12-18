package id.ac.upb.asetpinjam.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import id.ac.upb.asetpinjam.api.aset.JdbcAsetRepository;
import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.model.Ruang;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Membuktikan repository JDBC meneruskan operasi ke DAO tanpa berisi SQL. */
@Tag("week14")
class JdbcAsetRepositoryTest {

    @Test
    void semuaOperasiDiteruskanKeDao() {
        AsetDAO dao = mock(AsetDAO.class);
        JdbcAsetRepository repository = new JdbcAsetRepository(dao);
        Ruang ruang = new Ruang("R-JDBC", "Aula", 30);

        repository.simpan(ruang);
        verify(dao).simpan(ruang);

        when(dao.cariByKode("R-JDBC")).thenReturn(Optional.of(ruang));
        when(dao.semua()).thenReturn(List.of(ruang));
        when(dao.hapus("R-JDBC")).thenReturn(true);

        assertThat(repository.cariByKode("R-JDBC")).contains(ruang);
        assertThat(repository.semua()).containsExactly(ruang);
        assertThat(repository.hapus("R-JDBC")).isTrue();
        verify(dao).cariByKode("R-JDBC");
        verify(dao).semua();
        verify(dao).hapus("R-JDBC");
    }
}
