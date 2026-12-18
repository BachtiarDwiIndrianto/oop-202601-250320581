package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.config.DatabaseTersediaCondition;
import id.ac.upb.asetpinjam.dao.PeminjamDAO;
import id.ac.upb.asetpinjam.dao.PeminjamanRiwayatDAO;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Repository;

/**
 * Repository peminjaman yang meneruskan semua operasi ke DAO core.
 *
 * <p>Peminjam disimpan lebih dulu karena skema memiliki kunci asing
 * {@code peminjaman.peminjam_id -> peminjam.id}.
 */
@Repository
@Conditional(DatabaseTersediaCondition.class)
public class JdbcPeminjamanRepository implements PeminjamanRepository {

    private final PeminjamanRiwayatDAO peminjamanDao;
    private final PeminjamDAO peminjamDao;

    public JdbcPeminjamanRepository(PeminjamanRiwayatDAO peminjamanDao, PeminjamDAO peminjamDao) {
        if (peminjamanDao == null || peminjamDao == null) {
            throw new IllegalArgumentException("DAO peminjaman tidak boleh null");
        }
        this.peminjamanDao = peminjamanDao;
        this.peminjamDao = peminjamDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        peminjamDao.simpan(peminjaman.getPeminjam());
        peminjamanDao.simpan(peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return peminjamanDao.cariById(id);
    }

    @Override
    public List<Peminjaman> semua() {
        return peminjamanDao.semua();
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        return peminjamanDao.perbaruiStatus(id, status);
    }
}
