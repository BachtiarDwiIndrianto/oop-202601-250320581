package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;

/**
 * Badan permintaan pengembalian. Boleh kosong: kondisi tidak dikirim berarti kondisi
 * tidak diubah dari nilai yang tersimpan.
 */
public record PengembalianRequest(Kondisi kondisi, String catatan) {
}
