package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /** Membuat aset sesuai jenis dengan atribut tambahan berurutan sesuai model. */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("atribut tidak boleh null");
        }
        return switch (jenis) {
                case RUANG -> {
                    periksaJumlah(atribut, 1, jenis);
                    yield new Ruang(kode, nama, Integer.parseInt(atribut[0]));
                }
                case LAPTOP -> {
                    periksaJumlah(atribut, 2, jenis);
                    yield new Laptop(kode, nama, atribut[0], atribut[1]);
                }
                case ALAT_LAB -> {
                    periksaJumlah(atribut, 2, jenis);
                    yield new AlatLab(kode, nama, atribut[0], TingkatRisiko.valueOf(atribut[1]));
                }
        };
    }

    private static void periksaJumlah(String[] atribut, int jumlah, JenisAset jenis) {
        if (atribut.length != jumlah) {
            throw new IllegalArgumentException("jumlah atribut untuk " + jenis + " harus " + jumlah);
        }
    }
}
