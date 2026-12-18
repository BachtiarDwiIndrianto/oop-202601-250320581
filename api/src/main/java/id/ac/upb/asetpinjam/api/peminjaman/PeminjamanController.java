package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kontrak HTTP peminjaman minggu 14.
 *
 * <pre>
 * POST   /api/peminjaman                -> 201, mengajukan peminjaman
 * GET    /api/peminjaman                -> 200, daftar peminjaman
 * GET    /api/peminjaman/{id}           -> 200 atau 404
 * POST   /api/peminjaman/{id}/setujui   -> 200
 * POST   /api/peminjaman/{id}/pinjam    -> 200 (serah terima)
 * POST   /api/peminjaman/{id}/kembalikan-> 200, menyertakan denda
 * </pre>
 *
 * <p>Controller hanya meneruskan permintaan ke service; tidak ada SQL dan tidak ada
 * aturan bisnis di sini.
 */
@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping({"", "/ajukan"})
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody PeminjamanRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(permintaan));
    }

    @GetMapping
    public List<PeminjamanResponse> semua() {
        return service.semua();
    }

    @GetMapping("/{id}")
    public PeminjamanResponse cari(@PathVariable String id) {
        return service.cari(id);
    }

    @PostMapping("/{id}/setujui")
    public PeminjamanResponse setujui(@PathVariable String id) {
        return service.setujui(id);
    }

    @PostMapping("/{id}/tolak")
    public PeminjamanResponse tolak(@PathVariable String id) {
        return service.tolak(id);
    }

    @PostMapping("/{id}/batal")
    public PeminjamanResponse batal(@PathVariable String id) {
        return service.batal(id);
    }

    @PostMapping("/{id}/pinjam")
    public PeminjamanResponse pinjam(@PathVariable String id) {
        return service.pinjam(id);
    }

    @PostMapping("/{id}/kembalikan")
    public PeminjamanResponse kembalikan(@PathVariable String id,
                                         @RequestBody(required = false) PengembalianRequest permintaan) {
        return service.kembalikan(id, permintaan);
    }

    @GetMapping("/laporan/status")
    public Map<String, Long> laporanStatus(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime dari,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime sampai) {
        return service.laporanPerPeriode(dari, sampai);
    }

    @GetMapping("/laporan/jenis")
    public Map<String, Long> laporanJenis(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime dari,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime sampai) {
        return service.laporanPerJenis(dari, sampai);
    }
}
