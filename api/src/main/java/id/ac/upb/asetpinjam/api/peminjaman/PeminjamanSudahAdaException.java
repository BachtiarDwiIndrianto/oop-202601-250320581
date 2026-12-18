package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Dipetakan ke HTTP 409 bila id peminjaman sudah dipakai. */
public class PeminjamanSudahAdaException extends AsetPinjamException {

    public PeminjamanSudahAdaException(String id) {
        super("Peminjaman dengan id " + id + " sudah ada");
    }
}
