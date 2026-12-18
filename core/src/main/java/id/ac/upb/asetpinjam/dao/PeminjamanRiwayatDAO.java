package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.model.Peminjaman;
import java.util.List;

/**
 * Perluasan {@link PeminjamanDAO} untuk integrasi API: jadwal perlu membaca seluruh
 * peminjaman agar dapat memeriksa bentrok dan kuota.
 */
public interface PeminjamanRiwayatDAO extends PeminjamanDAO {

    List<Peminjaman> semua();

    /** Menghapus seluruh peminjaman. Dipakai untuk menyiapkan data uji, bukan oleh controller. */
    void hapusSemua();
}
