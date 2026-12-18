package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * True jika {@code baru} tumpang tindih dengan peminjaman yang sudah ada untuk aset yang sama.
     * Interval dianggap setengah terbuka: peminjaman yang mulai tepat saat peminjaman lain selesai tidak bentrok.
     */
    public boolean bentrok(Peminjaman baru) {
        return daftar.stream().anyMatch(ada -> menempatiJadwal(ada.getStatus()) &&
                ada.getAset().getKode().equals(baru.getAset().getKode())
                        && ada.getMulai().isBefore(baru.getSelesai())
                        && baru.getMulai().isBefore(ada.getSelesai()));
    }

    /** Semua peminjaman dalam salinan terurut menaik menurut waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        return daftar.stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai))
                .collect(Collectors.toList());
    }

    /** Peminjaman dikelompokkan menurut kode aset tanpa mengekspos daftar internal. */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream().collect(Collectors.groupingBy(
                peminjaman -> peminjaman.getAset().getKode(),
                LinkedHashMap::new,
                Collectors.toList()));
    }

    /** Hapus peminjaman berdasarkan id. True jika setidaknya satu entri terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(peminjaman -> Objects.equals(peminjaman.getId(), id));
    }

    /**
     * Memeriksa bentrok dan kuota sebelum menambah pengajuan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            long aktif = daftar.stream()
                    .filter(p -> p.getPeminjam().equals(baru.getPeminjam()))
                    .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                            || p.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (aktif >= kuotaLaptop) {
                throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
            }
        }
        daftar.add(baru);
    }

    private static boolean menempatiJadwal(StatusPeminjaman status) {
        return status == StatusPeminjaman.DIAJUKAN || status == StatusPeminjaman.DISETUJUI
                || status == StatusPeminjaman.DIPINJAM || status == StatusPeminjaman.TERLAMBAT;
    }
}
