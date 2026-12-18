package id.ac.upb.asetpinjam.api.config;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * Menyala bila konfigurasi database tersedia (DB_URL dari lingkungan Compose/CI,
 * atau spring.datasource.url yang diberikan secara eksplisit).
 *
 * <p>Tanpa konfigurasi ini tes minggu 12-13 tetap dapat berjalan memakai repository memori
 * walaupun tidak ada PostgreSQL di mesin lokal.
 */
public class DatabaseTersediaCondition implements Condition {

    static boolean tersedia(ConditionContext context) {
        return adaIsi(context, "DB_URL") || adaIsi(context, "spring.datasource.url");
    }

    private static boolean adaIsi(ConditionContext context, String nama) {
        String nilai = context.getEnvironment().getProperty(nama);
        return nilai != null && !nilai.isBlank();
    }

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return tersedia(context);
    }
}
