package id.ac.upb.asetpinjam.api.config;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/** Kebalikan dari {@link DatabaseTersediaCondition} untuk repository memori cadangan. */
public class DatabaseTidakTersediaCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return !DatabaseTersediaCondition.tersedia(context);
    }
}
