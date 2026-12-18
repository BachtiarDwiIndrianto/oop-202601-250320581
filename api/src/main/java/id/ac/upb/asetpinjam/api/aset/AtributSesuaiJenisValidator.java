package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Memasang pelanggaran langsung pada nama field yang perlu diperbaiki klien. */
public class AtributSesuaiJenisValidator implements ConstraintValidator<AtributSesuaiJenis, AsetRequest> {

    @Override
    public boolean isValid(AsetRequest request, ConstraintValidatorContext context) {
        if (request == null || request.jenis() == null) {
            return true; // @NotNull menangani jenis yang kosong.
        }

        context.disableDefaultConstraintViolation();
        boolean valid = true;
        switch (request.jenis()) {
            case RUANG -> valid &= wajib(request.kapasitas() != null, "kapasitas", context);
            case LAPTOP -> {
                valid &= wajib(terisi(request.spesifikasi()), "spesifikasi", context);
                valid &= wajib(terisi(request.nomorInventaris()), "nomorInventaris", context);
            }
            case ALAT_LAB -> {
                valid &= wajib(terisi(request.laboratorium()), "laboratorium", context);
                valid &= wajib(terisi(request.tingkatRisiko()), "tingkatRisiko", context);
            }
        }
        return valid;
    }

    private boolean wajib(boolean kondisi, String field, ConstraintValidatorContext context) {
        if (!kondisi) {
            context.buildConstraintViolationWithTemplate(field + " wajib diisi untuk jenis aset ini")
                    .addPropertyNode(field)
                    .addConstraintViolation();
            return false;
        }
        return true;
    }

    private boolean terisi(String nilai) {
        return nilai != null && !nilai.isBlank();
    }
}
