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

Database tersebut berasal dari:

`output/postal_codes_clean_min.sqlite`

Tabel utama:

`postal_codes`

Kolom:

`id`, `kemendagri_code`, `postal_code`, `village`, `district`, `city`, `province`, `search_text`

## Build Debug

Di GitHub Actions, build debug dijalankan dengan:

```bash
./gradlew assembleDebug
```

Artifact APK tersedia dari workflow `Android Build`.

## Build Release

Di GitHub Actions, release AAB dijalankan dengan:

```bash
./gradlew bundleRelease
```

Artifact AAB tersedia dari workflow `Android Build`.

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
