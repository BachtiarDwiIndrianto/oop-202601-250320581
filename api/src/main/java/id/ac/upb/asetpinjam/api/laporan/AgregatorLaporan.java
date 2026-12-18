package id.ac.upb.asetpinjam.api.laporan;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Operasi agregasi generik yang dapat dipakai pada berbagai tipe baris laporan. */
public final class AgregatorLaporan {

    private AgregatorLaporan() {
    }

    public static <T> Map<String, Long> hitungPerKunci(Stream<T> data, Function<? super T, String> kunci) {
        return data.collect(Collectors.groupingBy(kunci, Collectors.counting()));
    }
}
