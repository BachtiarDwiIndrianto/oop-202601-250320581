package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.AsetTidakTersediaException;
import id.ac.upb.asetpinjam.api.peminjaman.DurasiTidakSahException;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanSudahAdaException;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan yang diuji:
 * AsetTidakDitemukanException -> 404; AsetSudahAdaException -> 409;
 * MethodArgumentNotValidException (validasi @Valid) -> 400 dengan "kesalahan" berisi pesan per field;
 * IllegalArgumentException (mis. dari AsetFactory) -> 400.
 *
 * <p>Pemetaan minggu 14 menambahkan peminjaman tidak ditemukan (404), konflik domain seperti bentrok,
 * kuota penuh, status tidak sah, dan aset tidak tersedia (409), durasi tidak sah (400), serta
 * kegagalan akses data (503).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException e) {
        Map<String, String> kesalahan = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage() == null ? "nilai tidak valid" : error.getDefaultMessage(),
                        (pesanPertama, pesanBerikutnya) -> pesanPertama,
                        LinkedHashMap::new));
        return ResponseEntity.badRequest().body(new KesalahanApi(
                HttpStatus.BAD_REQUEST.value(), "Validasi permintaan gagal", kesalahan));
    }

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(HttpStatus.NOT_FOUND.value(), e.getMessage(), Map.of()));
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(HttpStatus.CONFLICT.value(), e.getMessage(), Map.of()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> permintaanTidakSah(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(new KesalahanApi(HttpStatus.BAD_REQUEST.value(), e.getMessage(), Map.of()));
    }

    /* ---------- Integrasi peminjaman (minggu 14) ---------- */

    @ExceptionHandler(PeminjamanTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> peminjamanTidakDitemukan(PeminjamanTidakDitemukanException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(HttpStatus.NOT_FOUND.value(), e.getMessage(), Map.of()));
    }

    @ExceptionHandler(PeminjamanBentrokException.class)
    public ResponseEntity<KesalahanApi> bentrok(PeminjamanBentrokException e) {
        return konflik(e);
    }

    @ExceptionHandler(KuotaHabisException.class)
    public ResponseEntity<KesalahanApi> kuotaHabis(KuotaHabisException e) {
        return konflik(e);
    }

    @ExceptionHandler(StatusTidakSahException.class)
    public ResponseEntity<KesalahanApi> statusTidakSah(StatusTidakSahException e) {
        return konflik(e);
    }

    @ExceptionHandler({AsetTidakTersediaException.class, PeminjamanSudahAdaException.class})
    public ResponseEntity<KesalahanApi> konflikPeminjaman(RuntimeException e) {
        return konflik(e);
    }

    @ExceptionHandler(DurasiTidakSahException.class)
    public ResponseEntity<KesalahanApi> durasiTidakSah(DurasiTidakSahException e) {
        return ResponseEntity.badRequest()
                .body(new KesalahanApi(HttpStatus.BAD_REQUEST.value(), e.getMessage(), Map.of()));
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> gagalAksesData(DataAksesException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new KesalahanApi(
                HttpStatus.SERVICE_UNAVAILABLE.value(), e.getMessage(), Map.of()));
    }

    private ResponseEntity<KesalahanApi> konflik(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(HttpStatus.CONFLICT.value(), e.getMessage(), Map.of()));
    }
}
