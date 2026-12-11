# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Saya menghubungkan endpoint REST aset ke `AsetService` dan repository in-memory. Service membuat aset dari request melalui `AsetFactory`, menyediakan daftar dan pencarian, serta menangani aset yang tidak ditemukan. Controller mengembalikan status HTTP sesuai kontrak untuk pembuatan, pembacaan, dan penghapusan aset.

## Keputusan desain
Request dipetakan hanya ke atribut yang sesuai jenisnya: kapasitas untuk ruang, spesifikasi dan nomor inventaris untuk laptop, serta laboratorium dan tingkat risiko untuk alat lab. Nilai atribut yang tidak dipakai diabaikan; nilai yang diperlukan tetapi kosong diteruskan sebagai `null` ke factory/domain agar ditolak sebagai input tidak sah. Exception dipetakan ke respons kesalahan terstruktur di `GlobalExceptionHandler`.

## Kendala
Exception aset tidak ditemukan perlu diterjemahkan menjadi HTTP 404 agar sesuai kontrak endpoint. Saya menambahkan handler terpusat supaya controller tetap fokus meneruskan request ke service.

## Penggunaan AI
- Alat yang dipakai: OpenAI Codex.
- Bagian yang dibantu AI: implementasi `AsetController`, `AsetService`, `GlobalExceptionHandler`, dan penyusunan catatan.
- Prompt utama: “kerjakan docs/minggu-12.md”.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Belum ada perubahan atau penolakan yang dicatat. Saya perlu meninjau implementasi dan memastikan dapat menjelaskan pemetaan request serta status HTTP sebelum mengumpulkannya.
- Satu hal yang saya pahami lebih baik sekarang: controller dapat tetap tipis dengan menyerahkan pembuatan aset dan pencarian data ke service, sementara handler terpusat mengubah exception menjadi respons HTTP.
