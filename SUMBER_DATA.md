<!--
Tujuan: menjelaskan sumber dataset kode pos 2026, cakupan, validasi, dan status akurasi untuk seed database aplikasi.
Caller: developer, reviewer data, dan AI agent yang perlu melacak asal database asset.
Dependensi: file CSV mentah, pipeline `clean_postal_codes.py`, dan asset SQLite aplikasi.
Main Functions: merangkum sumber, cakupan, validasi, dan file mentah yang dipakai untuk membentuk dataset final.
Side Effects: tidak ada; file dokumentasi statis.
-->

# Data Kode Pos dan Alamat Indonesia 2026

File utama:

- `kodepos_alamat_indonesia_2026.csv`

## Cakupan

- 83.762 desa/kelurahan
- 7.285 kecamatan
- 514 kabupaten/kota
- 38 provinsi
- 75.266 desa dan 8.496 kelurahan
- Seluruh baris memiliki kode pos 5 digit

## Sumber

1. Hierarki wilayah: `region-id` v1.0.1, dibuat dari Kepmendagri
   No. 300.2.2-2138 Tahun 2025.
   https://github.com/lokabisa-oss/region-id/releases/tag/v1.0.1
2. Kode pos: `postal-code-id` v2026Q1, dirilis 13 Januari 2026.
   https://github.com/lokabisa-oss/postal-code-id/releases/tag/v2026Q1
3. Sinyal kode pos berasal dari layanan pencarian publik Pos Indonesia dan
   dipetakan ke kode desa/kelurahan `region-id`.

## Catatan Akurasi

Rilis kode pos lengkap berstatus `AUGMENTED`, bukan registri resmi yang
diterbitkan langsung oleh PT Pos Indonesia. Semua baris pada rilis ini memiliki
nilai keyakinan `1.0`, tetapi data tetap perlu dikonfirmasi ke Pos Indonesia
untuk penggunaan hukum, pengiriman kritis, atau keputusan operasional penting.

Pada 7 Juni 2026, tidak ditemukan dataset unduhan resmi PT Pos Indonesia yang
lebih baru dan mencakup seluruh desa/kelurahan. Dataset resmi Open Data Jabar
2023 hanya mengisi sekitar 84 persen kode pos, sehingga rilis augmented dipilih
untuk memenuhi kebutuhan cakupan penuh.

## Validasi

- Baris data: 83.762
- Kode desa/kelurahan unik: 83.762
- Duplikasi kode desa/kelurahan: 0
- Kode wilayah yang tidak cocok dengan hierarki: 0
- Kode pos bukan 5 digit: 0
- Alamat lengkap kosong: 0
- Ibu kota provinsi/kabupaten kosong: 0
- SHA-256:
  `3F99CDF6AE80B3ED042B2475738A0AA2AD42EB66E67ADE079B7FB2A22C5241DE`

## File Mentah

- `regions_id.csv`: hierarki wilayah administratif.
- `postal_codes_pos_indonesia_enriched.csv`: kode pos dan hierarki dari rilis
  v2026Q1 sebelum penamaan kolom dan penambahan alamat lengkap.

## Integrasi ke Aplikasi

- Asset yang dipakai aplikasi berada di:
  `app/src/main/assets/database/postal_codes_clean.sqlite`
- Pipeline pembentukan dan optimasi database berada di:
  `clean_postal_codes.py` dan `optimize_db.py`
- Seed utama dibaca Room melalui `createFromAsset(...)`, lalu disalin ke file
  runtime `postal_codes_asset_v2.sqlite`
