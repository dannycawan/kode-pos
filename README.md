<!--
Tujuan: ringkasan cepat proyek, stack, database, dan langkah build/publish untuk developer dan agent berikutnya.
Caller: developer, reviewer, CI maintainer, dan AI agent yang butuh orientasi repo cepat.
Dependensi: app/build.gradle.kts, AndroidManifest.xml, AppDatabase, LocalAppDatabase, workflow Android Build.
Main Functions: menjelaskan stack, sumber database, perintah build, lokasi artifact, dan catatan publish.
Side Effects: tidak ada; file dokumentasi statis.
-->

# Kode Pos Kecamatan Indonesia

Aplikasi Android Kotlin offline-first untuk mencari kode pos Indonesia berdasarkan kode pos, kelurahan/desa, kecamatan, kabupaten/kota, provinsi, atau kombinasi kata pencarian.

## Tech Stack

- Kotlin
- Jetpack Compose Material 3
- MVVM
- Room prepackaged SQLite database
- Navigation Compose
- Google Mobile Ads SDK
- Gradle Kotlin DSL
- minSdk 23, compileSdk 36, targetSdk 36

## Database

Database utama berada di:

`app/src/main/assets/database/postal_codes_clean.sqlite`

Nama file database Room saat runtime:

- `postal_codes_asset_v2.sqlite` untuk data asset kode pos
- `kodepos_user_data_v2.sqlite` untuk favorit dan riwayat user

Database tersebut berasal dari:

`output/postal_codes_clean_min.sqlite`

Tabel utama:

`postal_codes`

Kolom:

`id`, `kemendagri_code`, `postal_code`, `village`, `district`, `city`, `province`, `search_text`

Catatan implementasi:

- Database asset diload dengan `createFromAsset("database/postal_codes_clean.sqlite")`
- Kedua database Room saat ini memakai `fallbackToDestructiveMigration()`
- Data user lokal dipisahkan dari tabel `postal_codes` agar seed utama tidak ikut ditulis ulang

## UX State

Perubahan UI terbaru yang sudah aktif:

- Home menampilkan loading state dan pesan error jika count database gagal dibaca
- Result menampilkan loading state, error state, dan pesan validasi untuk query di bawah 2 karakter
- Detail menampilkan loading state dan empty state yang lebih eksplisit saat data tidak ditemukan
- Banner ad memakai `remember` + `DisposableEffect` agar lifecycle `AdView` lebih aman

## Build Debug

Build debug lokal dan GitHub Actions dijalankan dengan:

```bash
./gradlew assembleDebug
```

Artifact lokal:

`app/build/outputs/apk/debug/app-debug.apk`

Artifact GitHub Actions tersedia dari workflow `Android Build`.

## Build Release

Build release lokal dan GitHub Actions dijalankan dengan:

```bash
./gradlew bundleRelease
```

Artifact lokal:

`app/build/outputs/bundle/release/app-release.aab`

Artifact GitHub Actions tersedia dari workflow `Android Build`.

Status verifikasi terakhir:

- `assembleDebug`: Passed pada 19 Juni 2026
- `bundleRelease`: Passed pada 19 Juni 2026

## Mengganti AdMob ID

Ganti App ID di:

`app/src/main/AndroidManifest.xml`

Ganti Ad Unit ID di:

`app/src/main/java/com/kodepos/kecamatan/ads/AdUnitIds.kt`

Saat development, project memakai test ID resmi Google.

## Mengganti Privacy Policy URL

Ganti nilai `PRIVACY_POLICY_URL` di:

`app/src/main/java/com/kodepos/kecamatan/util/Constants.kt`

## Update Database

1. Siapkan SQLite baru dengan schema tabel `postal_codes` yang sama.
2. Replace file `app/src/main/assets/database/postal_codes_clean.sqlite`.
3. Jangan gunakan CSV atau JSON besar di aplikasi.
4. Jalankan workflow GitHub Actions untuk memastikan APK/AAB berhasil dibuat.

## Play Store Notes

- Kategori: Tools
- Tidak ada login
- Tidak ada backend
- Riwayat dan favorit disimpan lokal di perangkat
- App menampilkan iklan dan menggunakan Advertising ID
- Sebelum publish, ganti test AdMob ID, privacy policy URL, icon final, screenshot, dan signing keystore.

## Permission

Permission yang digunakan:

- `INTERNET`
- `ACCESS_NETWORK_STATE`
- `com.google.android.gms.permission.AD_ID`

Tidak ada permission lokasi, kontak, kamera, mikrofon, storage, SMS, atau phone state.
