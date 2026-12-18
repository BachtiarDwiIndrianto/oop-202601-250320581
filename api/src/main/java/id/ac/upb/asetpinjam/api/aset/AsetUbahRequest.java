package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;

/** Perubahan data aset yang diizinkan (FR-1). Null berarti tidak diubah. */
public record AsetUbahRequest(String nama, StatusAset status, Kondisi kondisi) {
}
