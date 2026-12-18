package id.ac.upb.asetpinjam.api;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.config.DatabaseTersediaCondition;
import id.ac.upb.asetpinjam.dao.PeminjamanRiwayatDAO;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

/**
 * Hanya ada di classpath tes. Setiap konteks Spring yang memakai database dimulai
 * dengan tabel aset dan peminjaman kosong, sehingga tes tidak saling mengotori data.
 *
 * <p>Hapus peminjaman terlebih dahulu karena ada kunci asing ke aset. Peminjam sengaja
 * dibiarkan karena data awal seed.sql dipakai bersama.
 */
@Component
@Conditional(DatabaseTersediaCondition.class)
public class BersihkanDatabaseSebelumTes {

    private final PeminjamanRiwayatDAO peminjamanDao;
    private final AsetRepository asetRepository;

    public BersihkanDatabaseSebelumTes(PeminjamanRiwayatDAO peminjamanDao, AsetRepository asetRepository) {
        this.peminjamanDao = peminjamanDao;
        this.asetRepository = asetRepository;
    }

    @PostConstruct
    public void bersihkan() {
        peminjamanDao.hapusSemua();
        asetRepository.semua().forEach(aset -> asetRepository.hapus(aset.getKode()));
    }
}
