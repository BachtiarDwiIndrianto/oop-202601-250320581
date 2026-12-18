package id.ac.upb.asetpinjam.api;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Integrasi controller -> service -> repository/DAO untuk alur peminjaman lengkap. */
@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14IntegrasiApiTest {

    @Autowired
    private MockMvc mvc;

    private void buatRuang(String kode) throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"" + kode + "\",\"nama\":\"Aula " + kode
                                + "\",\"kapasitas\":40}"))
                .andExpect(status().isCreated());
    }

    private String pengajuan(String id, String kode, LocalDateTime mulai, LocalDateTime selesai) {
        return """
                {"id":"%s","peminjamId":"P-14","peminjamNama":"Peminjam Uji","asetKode":"%s",
                 "mulai":"%s","selesai":"%s"}
                """.formatted(id, kode, mulai, selesai);
    }

    private void ajukan(String json) throws Exception {
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void alurAjukanSetujuiPinjamDanKembalikanMenghasilkanDenda() throws Exception {
        buatRuang("R-14A");
        LocalDateTime selesai = LocalDateTime.now().minusDays(1).plusHours(1);
        ajukan(pengajuan("PM-14-1", "R-14A", selesai.minusHours(2), selesai));

        mvc.perform(post("/api/peminjaman/PM-14-1/setujui"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));

        mvc.perform(post("/api/peminjaman/PM-14-1/pinjam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));
        mvc.perform(get("/api/aset/R-14A"))
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        mvc.perform(post("/api/peminjaman/PM-14-1/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kondisi\":\"BAIK\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.denda").value(greaterThan(0)));
        mvc.perform(get("/api/aset/R-14A"))
                .andExpect(jsonPath("$.status").value("TERSEDIA"));
    }

    @Test
    void pengajuanYangBentrokDitolak409() throws Exception {
        buatRuang("R-14B");
        LocalDateTime mulai = LocalDateTime.now().plusDays(1);
        ajukan(pengajuan("PM-14-2", "R-14B", mulai, mulai.plusHours(2)));

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content(pengajuan("PM-14-3", "R-14B", mulai.plusHours(1), mulai.plusHours(3))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void durasiRuangMelebihiBatasVarianDitolak400() throws Exception {
        buatRuang("R-14C");
        LocalDateTime mulai = LocalDateTime.now().plusDays(2);
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content(pengajuan("PM-14-4", "R-14C", mulai, mulai.plusHours(7))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pesan").exists());
    }

    @Test
    void validasiRequestPeminjamanMemakaiKesalahanPerField() throws Exception {
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"peminjamId":"P-14","peminjamNama":"Uji",
                                 "mulai":"2026-03-02T09:00:00","selesai":"2026-03-02T11:00:00"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kesalahan.asetKode").exists());
    }

    @Test
    void peminjamanTidakDitemukanMengembalikan404() throws Exception {
        mvc.perform(get("/api/peminjaman/TIDAK-ADA"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void laporanStatusDapatDibatasiPeriode() throws Exception {
        buatRuang("R-14D");
        LocalDateTime mulai = LocalDateTime.now().plusDays(3);
        ajukan(pengajuan("PM-14-5", "R-14D", mulai, mulai.plusHours(1)));

        mvc.perform(get("/api/peminjaman/laporan/status")
                        .param("dari", mulai.minusDays(1).toString())
                        .param("sampai", mulai.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.DIAJUKAN").value(1));
    }

    @Test
    void ubahAsetDipakaiUntukKelolaAset() throws Exception {
        buatRuang("R-14E");
        mvc.perform(put("/api/aset/R-14E").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RUSAK\",\"kondisi\":\"RUSAK_RINGAN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RUSAK"))
                .andExpect(jsonPath("$.kondisi").value("RUSAK_RINGAN"));
    }
}
