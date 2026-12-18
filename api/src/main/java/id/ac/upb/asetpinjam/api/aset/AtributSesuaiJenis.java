package id.ac.upb.asetpinjam.api.aset;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Memvalidasi atribut tambahan yang wajib sesuai jenis aset. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AtributSesuaiJenisValidator.class)
public @interface AtributSesuaiJenis {
    String message() default "atribut aset tidak sesuai dengan jenis";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
