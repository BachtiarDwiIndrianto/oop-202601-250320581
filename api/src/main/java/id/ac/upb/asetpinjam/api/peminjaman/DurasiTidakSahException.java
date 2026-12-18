package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Dipetakan ke HTTP 400: durasi ruang melebihi batas varian mahasiswa. */
public class DurasiTidakSahException extends AsetPinjamException {

    public DurasiTidakSahException(int batasJam) {
        super("Durasi peminjaman ruang tidak boleh lebih dari " + batasJam + " jam");
    }
}
