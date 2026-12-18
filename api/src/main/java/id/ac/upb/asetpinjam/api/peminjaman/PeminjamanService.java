package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.laporan.AgregatorLaporan;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.denda.HariTerlambat;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Alur peminjaman: controller memanggil service, service memakai repository/DAO,
 * {@link JadwalPeminjaman} untuk validasi, dan {@link LayananDenda} untuk denda.
 * Tidak ada SQL dan tidak ada logika HTTP di kelas ini.
 */
@Service
public class PeminjamanService {

    private final PeminjamanRepository repository;
    private final AsetRepository asetRepository;
    private final ObjectProvider<AsetDAO> asetDaoProvider;
    private final LayananDenda layananDenda;

    @Autowired
    public PeminjamanService(PeminjamanRepository repository, AsetRepository asetRepository,
                            ObjectProvider<AsetDAO> asetDaoProvider, LayananDenda layananDenda) {
        if (repository == null || asetRepository == null || layananDenda == null) {
            throw new IllegalArgumentException("dependensi PeminjamanService tidak boleh null");
        }
        this.repository = repository;
        this.asetRepository = asetRepository;
        this.asetDaoProvider = asetDaoProvider;
        this.layananDenda = layananDenda;
    }

    /** Konstruktor untuk pengujian unit tanpa kontainer Spring. */
    public PeminjamanService(PeminjamanRepository repository, AsetRepository asetRepository,
                             LayananDenda layananDenda) {
        this(repository, asetRepository, null, layananDenda);
    }

    public PeminjamanResponse ajukan(PeminjamanRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("permintaan peminjaman tidak boleh null");
        }
        String id = permintaan.id() == null || permintaan.id().isBlank()
                ? "PJM-" + UUID.randomUUID() : permintaan.id();
        if (repository.cariById(id).isPresent()) {
            throw new PeminjamanSudahAdaException(id);
        }

        Aset aset = asetRepository.cariByKode(permintaan.asetKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(permintaan.asetKode()));
        if (!aset.bisaDipinjam()) {
            throw new AsetTidakTersediaException(aset.getKode());
        }
        if (aset.getJenis() == JenisAset.RUANG) {
            Duration durasi = Duration.between(permintaan.mulai(), permintaan.selesai());
            if (durasi.compareTo(Duration.ofHours(Varian.aktif().batasDurasiJam)) > 0) {
                throw new DurasiTidakSahException(Varian.aktif().batasDurasiJam);
            }
        }

        Peminjaman baru = new Peminjaman(id,
                new Peminjam(permintaan.peminjamId(), permintaan.peminjamNama()),
                aset, permintaan.mulai(), permintaan.selesai());

        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        repository.semua().forEach(jadwal::tambah);
        jadwal.ajukan(baru);

        repository.simpan(baru);
        return PeminjamanResponse.dari(baru, 0L);
    }

    public PeminjamanResponse setujui(String id) {
        Peminjaman p = cariDomain(id);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        repository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p, 0L);
    }

    public PeminjamanResponse tolak(String id) {
        Peminjaman p = cariDomain(id);
        p.ubahStatus(StatusPeminjaman.DITOLAK);
        repository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p, 0L);
    }

    public PeminjamanResponse batal(String id) {
        Peminjaman p = cariDomain(id);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        repository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p, 0L);
    }

    public PeminjamanResponse pinjam(String id) {
        Peminjaman p = cariDomain(id);
        Aset aset = p.getAset();
        if (!aset.bisaDipinjam()) {
            throw new AsetTidakTersediaException(aset.getKode());
        }
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        repository.perbaruiStatus(id, p.getStatus());
        aset.setStatus(StatusAset.DIPINJAM);
        simpanPerubahanAset(aset);
        return PeminjamanResponse.dari(p, 0L);
    }

    public PeminjamanResponse kembalikan(String id, PengembalianRequest permintaan) {
        Peminjaman p = cariDomain(id);
        long denda = 0L;
        LocalDateTime sekarang = LocalDateTime.now();
        if (sekarang.isAfter(p.getSelesai())) {
            p.ubahStatus(StatusPeminjaman.TERLAMBAT);
            int hariTerlambat = HariTerlambat.dari(Duration.between(p.getSelesai(), sekarang));
            denda = layananDenda.hitung(p.getAset(), hariTerlambat);
        }
        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        repository.perbaruiStatus(id, p.getStatus());

        Aset aset = p.getAset();
        if (permintaan != null && permintaan.kondisi() != null) {
            aset.setKondisi(permintaan.kondisi());
        }
        aset.setStatus(StatusAset.TERSEDIA);
        simpanPerubahanAset(aset);
        return PeminjamanResponse.dari(p, denda);
    }

    public List<PeminjamanResponse> semua() {
        return repository.semua().stream().map(p -> PeminjamanResponse.dari(p, 0L)).toList();
    }

    public PeminjamanResponse cari(String id) {
        return PeminjamanResponse.dari(cariDomain(id), 0L);
    }

    /** FR-7: jumlah peminjaman per status dalam rentang waktu tertentu. */
    public Map<String, Long> laporanPerPeriode(LocalDateTime dari, LocalDateTime sampai) {
        return AgregatorLaporan.hitungPerKunci(
                repository.semua().stream().filter(p -> dalamPeriode(p, dari, sampai)),
                p -> p.getStatus().name());
    }

    /** FR-7: jumlah peminjaman per jenis aset dalam rentang waktu tertentu. */
    public Map<String, Long> laporanPerJenis(LocalDateTime dari, LocalDateTime sampai) {
        return AgregatorLaporan.hitungPerKunci(
                repository.semua().stream().filter(p -> dalamPeriode(p, dari, sampai)),
                p -> p.getAset().getJenis().name());
    }

    private static boolean dalamPeriode(Peminjaman p, LocalDateTime dari, LocalDateTime sampai) {
        return (dari == null || !p.getMulai().isBefore(dari))
                && (sampai == null || !p.getMulai().isAfter(sampai));
    }

    private Peminjaman cariDomain(String id) {
        return repository.cariById(id).orElseThrow(() -> new PeminjamanTidakDitemukanException(id));
    }

    /**
     * Objek dari repository memori adalah objek yang sama sehingga perubahannya langsung terlihat.
     * Repository JDBC mengembalikan salinan; perubahan harus ditulis balik lewat DAO.
     */
    private void simpanPerubahanAset(Aset aset) {
        if (asetDaoProvider != null) {
            AsetDAO dao = asetDaoProvider.getIfAvailable();
            if (dao != null) {
                dao.perbarui(aset);
            }
        }
    }
}
