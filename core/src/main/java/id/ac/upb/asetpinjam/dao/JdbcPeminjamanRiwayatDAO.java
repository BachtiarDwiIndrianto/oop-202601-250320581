package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * {@link JdbcPeminjamanDAO} dengan operasi pembacaan seluruh riwayat.
 *
 * <p>Memakai kembali logika {@code simpan}, {@code cariById}, dan {@code perbaruiStatus}
 * dari kelas induk; hanya query tambahan yang ditulis di sini.
 */
public class JdbcPeminjamanRiwayatDAO extends JdbcPeminjamanDAO implements PeminjamanRiwayatDAO {

    private static final String SEMUA = "SELECT p.id,p.peminjam_id,m.nama AS peminjam_nama,p.aset_kode,"
            + "p.mulai,p.selesai,p.status FROM peminjaman p JOIN peminjam m ON m.id=p.peminjam_id ORDER BY p.mulai";
    private static final String HAPUS_SEMUA = "DELETE FROM peminjaman";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanRiwayatDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        super(sumberKoneksi, asetDao);
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public List<Peminjaman> semua() {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(SEMUA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                var aset = asetDao.cariByKode(rs.getString("aset_kode"));
                if (aset.isEmpty()) {
                    throw new DataAksesException("Aset peminjaman tidak ditemukan: " + rs.getString("aset_kode"), null);
                }
                Peminjaman p = new Peminjaman(rs.getString("id"),
                        new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama")), aset.get(),
                        rs.getTimestamp("mulai").toLocalDateTime(), rs.getTimestamp("selesai").toLocalDateTime());
                p.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
                hasil.add(p);
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca riwayat peminjaman", e);
        }
    }

    @Override
    public void hapusSemua() {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(HAPUS_SEMUA)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengosongkan peminjaman", e);
        }
    }
}
