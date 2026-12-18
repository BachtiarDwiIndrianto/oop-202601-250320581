package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;

/** Bentuk JSON peminjaman: identitas, rentang waktu, status, dan denda yang dihitung saat pengembalian. */
public record PeminjamanResponse(
        String id,
        String peminjamId,
        String peminjamNama,
        String asetKode,
        LocalDateTime mulai,
        LocalDateTime selesai,
        StatusPeminjaman status,
        long denda) {

    public static PeminjamanResponse dari(Peminjaman peminjaman, long denda) {
        return new PeminjamanResponse(
                peminjaman.getId(),
                peminjaman.getPeminjam().id(),
                peminjaman.getPeminjam().nama(),
                peminjaman.getAset().getKode(),
                peminjaman.getMulai(),
                peminjaman.getSelesai(),
                peminjaman.getStatus(),
                denda);
    }
}
