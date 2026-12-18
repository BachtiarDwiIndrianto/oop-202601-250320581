package id.ac.upb.asetpinjam.denda;

import java.time.Duration;

/**
 * Mengubah keterlambatan yang dibaca dari jam/menit menjadi hari bulat.
 *
 * <p>Keputusan A-11: pembulatan ke atas. Satu menit terlambat dihitung satu hari,
 * sedangkan 25 jam dihitung dua hari. Hari negatif ditolak.
 */
public final class HariTerlambat {

    private static final long DETIK_PER_HARI = 86_400L;

    private HariTerlambat() {
    }

    public static int dari(Duration keterlambatan) {
        if (keterlambatan == null || keterlambatan.isNegative()) {
            return 0;
        }
        long detik = keterlambatan.getSeconds();
        long hari = detik / DETIK_PER_HARI;
        if (detik % DETIK_PER_HARI > 0 || keterlambatan.getNano() > 0) {
            hari++;
        }
        return hari > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) hari;
    }
}
