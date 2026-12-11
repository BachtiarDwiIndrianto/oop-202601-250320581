package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** JDBC access to assets, using one table with nullable subtype columns. */
public class JdbcAsetDAO implements AsetDAO {
    private static final String INSERT = "INSERT INTO aset (kode,nama,jenis,status,kondisi,kapasitas,spesifikasi,nomor_inventaris,laboratorium,tingkat_risiko) VALUES (?,?,?,?,?,?,?,?,?,?)";
    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        if (sumberKoneksi == null) throw new IllegalArgumentException("sumber koneksi tidak boleh null");
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override public void simpan(Aset aset) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(INSERT)) {
            isiAset(ps, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset", e);
        }
    }

    @Override public Optional<Aset> cariByKode(String kode) {
        String sql = "SELECT * FROM aset WHERE kode = ?";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(buat(rs)) : Optional.empty(); }
        } catch (SQLException e) { throw new DataAksesException("Gagal mencari aset", e); }
    }

    @Override public List<Aset> semua() {
        List<Aset> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement("SELECT * FROM aset ORDER BY kode"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(buat(rs));
            return hasil;
        } catch (SQLException e) { throw new DataAksesException("Gagal membaca aset", e); }
    }

    @Override public void perbarui(Aset aset) {
        String sql = "UPDATE aset SET nama=?, status=?, kondisi=? WHERE kode=?";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, aset.getNama()); ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name()); ps.setString(4, aset.getKode());
            if (ps.executeUpdate() == 0) throw new DataAksesException("Aset tidak ditemukan: " + aset.getKode(), null);
        } catch (SQLException e) { throw new DataAksesException("Gagal memperbarui aset", e); }
    }

    @Override public boolean hapus(String kode) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM aset WHERE kode=?")) {
            ps.setString(1, kode); return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new DataAksesException("Gagal menghapus aset", e); }
    }

    private static void isiAset(PreparedStatement ps, Aset a) throws SQLException {
        ps.setString(1, a.getKode()); ps.setString(2, a.getNama()); ps.setString(3, a.getJenis().name());
        ps.setString(4, a.getStatus().name()); ps.setString(5, a.getKondisi().name());
        if (a instanceof Ruang r) { ps.setInt(6, r.getKapasitas()); ps.setNull(7, java.sql.Types.VARCHAR); ps.setNull(8, java.sql.Types.VARCHAR); ps.setNull(9, java.sql.Types.VARCHAR); ps.setNull(10, java.sql.Types.VARCHAR); }
        else if (a instanceof Laptop l) { ps.setNull(6, java.sql.Types.INTEGER); ps.setString(7, l.getSpesifikasi()); ps.setString(8, l.getNomorInventaris()); ps.setNull(9, java.sql.Types.VARCHAR); ps.setNull(10, java.sql.Types.VARCHAR); }
        else if (a instanceof AlatLab lab) { ps.setNull(6, java.sql.Types.INTEGER); ps.setNull(7, java.sql.Types.VARCHAR); ps.setNull(8, java.sql.Types.VARCHAR); ps.setString(9, lab.getLaboratorium()); ps.setString(10, lab.getTingkatRisiko().name()); }
        else throw new IllegalArgumentException("jenis aset tidak didukung");
    }

    private static Aset buat(ResultSet rs) throws SQLException {
        Aset aset = switch (JenisAset.valueOf(rs.getString("jenis"))) {
            case RUANG -> AsetFactory.buat(JenisAset.RUANG, rs.getString("kode"), rs.getString("nama"), Integer.toString(rs.getInt("kapasitas")));
            case LAPTOP -> AsetFactory.buat(JenisAset.LAPTOP, rs.getString("kode"), rs.getString("nama"), rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(JenisAset.ALAT_LAB, rs.getString("kode"), rs.getString("nama"), rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }
}
