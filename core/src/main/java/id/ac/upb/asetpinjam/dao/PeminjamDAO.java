package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.model.Peminjam;
import java.util.Optional;

/**
 * Akses data peminjam yang dipakai integrasi minggu 14.
 *
 * <p>Dipisah dari {@link PeminjamanDAO} karena baris peminjam harus ada lebih dulu
 * sebelum peminjaman disimpan (kunci asing di skema).
 */
public interface PeminjamDAO {

    /** Menyimpan peminjam baru; jika id sudah ada, nama diperbarui. */
    void simpan(Peminjam peminjam);

    Optional<Peminjam> cariById(String id);
}
