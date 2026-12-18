package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Peminjam;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.function.Supplier;

/** Implementasi JDBC {@link PeminjamDAO} dengan PreparedStatement dan try-with-resources. */
public class JdbcPeminjamDAO implements PeminjamDAO {

    private static final String SIMPAN = "INSERT INTO peminjam (id,nama) VALUES (?,?) "
            + "ON CONFLICT (id) DO UPDATE SET nama = EXCLUDED.nama";
    private static final String CARI = "SELECT id,nama FROM peminjam WHERE id=?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcPeminjamDAO(Supplier<Connection> sumberKoneksi) {
        if (sumberKoneksi == null) {
            throw new IllegalArgumentException("sumber koneksi tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Peminjam peminjam) {
        if (peminjam == null) {
            throw new IllegalArgumentException("peminjam tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SIMPAN)) {
            ps.setString(1, peminjam.id());
            ps.setString(2, peminjam.nama());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjam", e);
        }
    }

    @Override
    public Optional<Peminjam> cariById(String id) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(CARI)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new Peminjam(rs.getString("id"), rs.getString("nama")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjam", e);
        }
    }
}
