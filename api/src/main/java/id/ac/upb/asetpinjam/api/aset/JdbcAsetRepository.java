package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import id.ac.upb.asetpinjam.api.config.DatabaseTersediaCondition;

/**
 * Implementasi JDBC {@link AsetRepository} untuk minggu 14.
 *
 * <p>Seluruh SQL ada di {@link AsetDAO} (modul core); kelas ini hanya menerjemahkan
 * kontrak penyimpanan lapisan API ke kontrak DAO. Menjadi bean utama saat database tersedia.
 */
@Repository
@Primary
@Conditional(DatabaseTersediaCondition.class)
public class JdbcAsetRepository implements AsetRepository {

    private final AsetDAO asetDao;

    public JdbcAsetRepository(AsetDAO asetDao) {
        if (asetDao == null) {
            throw new IllegalArgumentException("AsetDAO tidak boleh null");
        }
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Aset aset) {
        asetDao.simpan(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return asetDao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return asetDao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return asetDao.hapus(kode);
    }

    /** Pembaruan diperlukan FR-1 dan alur serah terima/pengembalian. */
    public void perbarui(Aset aset) {
        asetDao.perbarui(aset);
    }
}
