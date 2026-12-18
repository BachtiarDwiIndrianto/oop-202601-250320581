package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.List;
import java.util.Optional;

/** Kontrak penyimpanan peminjaman untuk lapisan API (tanpa SQL di controller/service). */
public interface PeminjamanRepository {

    void simpan(Peminjaman peminjaman);

    Optional<Peminjaman> cariById(String id);

    List<Peminjaman> semua();

    boolean perbaruiStatus(String id, StatusPeminjaman status);
}
