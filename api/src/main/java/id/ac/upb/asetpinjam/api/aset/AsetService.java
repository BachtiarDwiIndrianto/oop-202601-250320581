package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;
    private final ObjectProvider<AsetDAO> asetDaoProvider;

    public AsetService(AsetRepository repository) {
        this(repository, null);
    }

    @Autowired
    public AsetService(AsetRepository repository, ObjectProvider<AsetDAO> asetDaoProvider) {
        this.repository = repository;
        this.asetDaoProvider = asetDaoProvider;
    }

    /**
     * TODO minggu 12: buat aset dari permintaan lalu simpan.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("permintaan aset tidak boleh null");
        }
        JenisAset jenis = permintaan.jenis();
        if (jenis == null) {
            throw new IllegalArgumentException("jenis aset tidak boleh null");
        }
        String[] atribut = switch (jenis) {
            case RUANG -> new String[] { permintaan.kapasitas() == null ? null : permintaan.kapasitas().toString() };
            case LAPTOP -> new String[] { permintaan.spesifikasi(), permintaan.nomorInventaris() };
            case ALAT_LAB -> new String[] { permintaan.laboratorium(), permintaan.tingkatRisiko() };
        };
        Aset aset = AsetFactory.buat(jenis, permintaan.kode(), permintaan.nama(), atribut);
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode).map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    /** TODO minggu 12. */
    public List<AsetResponse> semua() {
        return repository.semua().stream().map(AsetResponse::dari).toList();
    }

    /** FR-1: mengubah nama, status, dan kondisi aset. */
    public AsetResponse ubah(String kode, AsetUbahRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("permintaan ubah aset tidak boleh null");
        }
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        if (permintaan.nama() != null) {
            aset.setNama(permintaan.nama());
        }
        if (permintaan.status() != null) {
            aset.setStatus(permintaan.status());
        }
        if (permintaan.kondisi() != null) {
            aset.setKondisi(permintaan.kondisi());
        }
        if (asetDaoProvider != null) {
            AsetDAO dao = asetDaoProvider.getIfAvailable();
            if (dao != null) {
                dao.perbarui(aset);
            }
        }
        return AsetResponse.dari(aset);
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }
}
