package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Dipetakan ke HTTP 409: aset tidak TERSEDIA atau kondisinya RUSAK_BERAT. */
public class AsetTidakTersediaException extends AsetPinjamException {

    public AsetTidakTersediaException(String kode) {
        super("Aset " + kode + " tidak tersedia untuk dipinjam");
    }
}
