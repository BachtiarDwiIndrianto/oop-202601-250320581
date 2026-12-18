package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Badan permintaan pengajuan peminjaman.
 *
 * <p>{@code id} boleh kosong; service akan membangkitkan id bila klien tidak mengirimnya.
 * Validasi rentang waktu dan aturan bisnis lain dilakukan di service/domain, bukan di controller.
 */
public record PeminjamanRequest(
        String id,
        @NotBlank(message = "peminjamId wajib diisi") String peminjamId,
        @NotBlank(message = "peminjamNama wajib diisi") String peminjamNama,
        @NotBlank(message = "asetKode wajib diisi") String asetKode,
        @NotNull(message = "mulai wajib diisi") LocalDateTime mulai,
        @NotNull(message = "selesai wajib diisi") LocalDateTime selesai) {
}
