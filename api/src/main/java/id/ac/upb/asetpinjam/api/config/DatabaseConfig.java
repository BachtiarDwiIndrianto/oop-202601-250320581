package id.ac.upb.asetpinjam.api.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanRiwayatDAO;
import id.ac.upb.asetpinjam.dao.PeminjamDAO;
import id.ac.upb.asetpinjam.dao.PeminjamanRiwayatDAO;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Menyambungkan lapisan API ke DAO milik modul core.
 *
 * <p>Kumpulan bean ini hanya aktif bila ada konfigurasi database. Bila tidak ada,
 * repository memori dipakai sehingga tes REST minggu 12-13 tidak bergantung pada PostgreSQL.
 */
@Configuration
public class DatabaseConfig {

    @Bean
    @Conditional(DatabaseTersediaCondition.class)
    public DataSource dataSource(Environment environment) {
        HikariConfig konfigurasi = new HikariConfig();
        konfigurasi.setJdbcUrl(nilai(environment, "DB_URL", "spring.datasource.url"));
        konfigurasi.setUsername(nilai(environment, "DB_USER", "spring.datasource.username"));
        konfigurasi.setPassword(nilai(environment, "DB_PASSWORD", "spring.datasource.password"));
        konfigurasi.setPoolName("asetpinjam");
        konfigurasi.setMaximumPoolSize(8);
        return new HikariDataSource(konfigurasi);
    }

    @Bean
    @Conditional(DatabaseTersediaCondition.class)
    public AsetDAO asetDao(DataSource dataSource) {
        return new JdbcAsetDAO(sumberKoneksi(dataSource));
    }

    @Bean
    @Conditional(DatabaseTersediaCondition.class)
    public PeminjamDAO peminjamDao(DataSource dataSource) {
        return new JdbcPeminjamDAO(sumberKoneksi(dataSource));
    }

    @Bean
    @Conditional(DatabaseTersediaCondition.class)
    public PeminjamanRiwayatDAO peminjamanRiwayatDao(DataSource dataSource, AsetDAO asetDao) {
        return new JdbcPeminjamanRiwayatDAO(sumberKoneksi(dataSource), asetDao);
    }

    /** Strategi denda bisa diganti lewat properti tanpa mengubah service. */
    @Bean
    public AturanDenda aturanDenda(Environment environment) {
        String pilihan = environment.getProperty("asetpinjam.aturan-denda", "flat");
        return "progresif".equalsIgnoreCase(pilihan) ? new DendaProgresif() : new DendaFlat();
    }

    @Bean
    public LayananDenda layananDenda(AturanDenda aturanDenda) {
        return new LayananDenda(aturanDenda);
    }

    private static Supplier<Connection> sumberKoneksi(DataSource dataSource) {
        return () -> {
            try {
                return dataSource.getConnection();
            } catch (SQLException e) {
                throw new DataAksesException("Gagal membuka koneksi database", e);
            }
        };
    }

    private static String nilai(Environment environment, String utama, String cadangan) {
        String nilai = environment.getProperty(utama);
        return nilai != null && !nilai.isBlank() ? nilai : environment.getProperty(cadangan, "");
    }
}
