<!--
Tujuan: catatan teknis cepat untuk area kode penting, perilaku data, search, ads, dan batasan implementasi saat ini.
Caller: developer dan AI agent yang perlu konteks teknis sebelum mengubah module inti.
Dependensi: data/local, data/repository, ui/screen, ads, util, dan workflow build.
Main Functions: merangkum struktur package, konfigurasi Room, perilaku search, aturan ads, dan known limitation.
Side Effects: tidak ada; file dokumentasi statis.
-->

# Developer Notes

## Struktur Project

Package utama:

`com.kodepos.kecamatan`

Area penting:

- `data/local`: Room entity, DAO, dan database.
- `data/repository`: akses data untuk UI.
- `domain/model`: model domain aplikasi.
- `mapper`: mapper entity ke model domain.
- `ui/navigation`: route Navigation Compose.
- `ui/screen`: screen dan ViewModel.
- `ui/component`: komponen Compose reusable.
- `ads`: konfigurasi dan manager AdMob.
- `util`: helper clipboard, share, formatter, normalizer, constants.

## Room Prepackaged Database

Database kode pos utama diload dari asset:

`database/postal_codes_clean.sqlite`

Room builder:

```kotlin
Room.databaseBuilder(context, AppDatabase::class.java, "postal_codes_asset_v2.sqlite")
    .createFromAsset("database/postal_codes_clean.sqlite")
    .fallbackToDestructiveMigration()
    .build()
```

Database utama hanya berisi tabel `postal_codes`. Data lokal aplikasi seperti favorit dan riwayat memakai database Room terpisah bernama `kodepos_user_data_v2.sqlite`, sehingga tabel utama tidak perlu dimodifikasi.

Catatan terbaru:

- Kedua repository lokal sekarang membungkus operasi baca/tulis dengan fallback aman berbasis `runCatching` atau `catch`
- Tujuannya agar UI lebih tahan terhadap kegagalan buka database atau kegagalan query sementara

## Search

Search dinormalisasi dengan:

- trim
- lowercase
- spasi ganda menjadi satu spasi
- minimal 2 karakter
- input 5 digit diprioritaskan sebagai exact postal code
- limit default 100 hasil
- debounce 300 ms di `ResultViewModel`

Query utama memakai kolom `search_text` dengan ranking postal code, village, district, city, dan province.

Perilaku UI terbaru:

- `HomeViewModel` punya `isLoading` dan `errorMessage`
- `ResultViewModel` punya `isLoading` dan `errorMessage`, lalu tidak menjalankan search jika query < 2 karakter
- `DetailViewModel` punya `isLoading` dan `errorMessage` saat data detail tidak ditemukan

## AdMob

Test App ID berada di manifest. Test ad unit berada di `AdUnitIds.kt`.

Placement:

- Banner: home, result, detail, address, favorite, history.
- Native placeholder: result list, detail, favorite, history.
- Interstitial: search flow dan address tool dengan frequency cap.

## Frequency Cap Interstitial

Aturan manager:

- Tidak tampil 30 detik pertama sejak app dibuka.
- Minimal jeda antar interstitial 120 detik.
- Minimal 4 pencarian sukses atau 3 detail dibuka.
- Tidak menghambat navigasi jika iklan belum loaded.
- Tidak dipanggil pada aksi copy atau share.

## Ganti Database Min ke Full

Replace:

`app/src/main/assets/database/postal_codes_clean.sqlite`

Pastikan schema tetap sama dan jalankan workflow build.

## Known Limitation

- Native ad saat ini dibuat sebagai placeholder ringan di UI. Integrasi `NativeAdView` penuh bisa ditambahkan saat finalisasi monetisasi.
- Release AAB dari CI belum signed untuk Play Store upload final. Tambahkan signing config dan secret ke GitHub Actions sebelum publish.
- Query `LIKE '%' || :query || '%'` pada `search_text` tetap fleksibel, tetapi tidak ideal untuk index utilization jika dataset tumbuh jauh lebih besar.
