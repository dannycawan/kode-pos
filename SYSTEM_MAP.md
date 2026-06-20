<!--
Tujuan: peta navigasi utama arsitektur proyek agar agent berikutnya bisa mulai dari entrypoint dan flow inti tanpa blind scan.
Caller: AI agent, developer, dan reviewer teknis yang melanjutkan pekerjaan di repo ini.
Dependensi: README.md, build.gradle.kts, AndroidManifest.xml, AppContainer, ViewModel, Repository, DAO, workflow CI.
Main Functions: merangkum entrypoint, core flow, clean tree, module map, data/config, integrasi eksternal, dan blind spot.
Side Effects: tidak ada; file dokumentasi statis.
-->

# Project Summary
- Tujuan aplikasi: aplikasi Android offline-first untuk mencari kode pos Indonesia dan melihat detail wilayah, dengan fitur favorit, riwayat pencarian, format alamat kirim, dan monetisasi AdMob.
- Tech stack utama:
  - Runtime/UI: Kotlin, Android SDK 36, Jetpack Compose Material 3, Navigation Compose
  - Arsitektur: MVVM ringan + repository + Room
  - Database: Room + SQLite prepackaged asset untuk data `postal_codes`, Room lokal terpisah untuk `favorites` dan `search_history`
  - Integrasi penting: Google Mobile Ads SDK, GitHub Actions untuk build APK/AAB
- Pola arsitektur singkat:
  - `MainActivity` mem-boot Compose app.
  - `AppNavGraph` menghubungkan screen ke ViewModel via `AppContainer`.
  - ViewModel memegang state UI dan memanggil repository.
  - Repository menormalisasi input, memanggil DAO Room, lalu memetakan entity ke domain model.
  - Data utama dibaca dari asset SQLite; data user disimpan lokal di database terpisah.

# Core Logic Flow (Function-Level Flowchart)
- App launch -> `MainActivity.onCreate` -> `KodePosApp` -> `AppNavGraph` -> `SplashScreen` -> `HomeScreen`
- Home summary -> `HomeViewModel.init` -> `PostalCodeRepository.countTotal` -> `PostalCodeDao.countTotal` -> SQLite `postal_codes`
- Home recent favorites -> `HomeViewModel.favorites` -> `FavoriteRepository.observeRecent` -> `FavoriteDao.observeRecent` -> SQLite `favorites`
- Home recent history -> `HomeViewModel.histories` -> `SearchHistoryRepository.observeRecent` -> `SearchHistoryDao.observeRecent` -> SQLite `search_history`
- Search result -> `HomeScreen.onSearch` / `HistoryScreen.onSearch` -> `AppNavGraph` route `result/{query}` -> `ResultViewModel` collector -> `SearchNormalizer.normalize` -> `PostalCodeRepository.search` -> strategy: (1) jika 5 digit: `PostalCodeDao.searchByPostalCode` via `idx_postal_code`; (2) `PostalCodeDao.searchFts` via FTS5 `postal_codes_fts` (O log n); (3) fallback `PostalCodeDao.searchLike` LIKE scan jika FTS5 kosong -> SQLite `postal_codes`
- Search side effect -> `ResultViewModel` sukses pencarian -> `SearchHistoryRepository.save` -> `SearchHistoryDao.insert` -> SQLite `search_history`
- Search monetization -> `ResultViewModel` sukses pencarian -> `InterstitialAdManager.trackSuccessfulSearch` + `loadInterstitial` -> Google Mobile Ads
- Detail load -> `ResultScreen.onOpenDetail` / `FavoriteScreen.onOpenDetail` -> route `detail/{id}` -> `DetailViewModel` -> `PostalCodeRepository.observeById` + `observeRelated` -> `PostalCodeDao.observeById` + `observeRelated` -> SQLite `postal_codes`
- Favorite toggle -> `DetailViewModel.toggleFavorite` -> `FavoriteRepository.toggle` -> `FavoriteDao.insert` atau `deleteByPostalCodeId` -> SQLite `favorites`
- Favorite list -> `FavoriteViewModel.favorites` -> `FavoriteRepository.observeAll` -> `FavoriteDao.observeAll` -> SQLite `favorites`
- History management -> `HistoryViewModel.delete` / `clear` -> `SearchHistoryRepository.delete` / `clear` -> `SearchHistoryDao.deleteById` / `clear` -> SQLite `search_history`
- Address helper preload -> route `address?id={id}` -> `AddressFormatViewModel.init` -> `PostalCodeRepository.getById` -> `PostalCodeDao.getById` -> SQLite `postal_codes`
- App bootstrap -> `KodePosApplication.onCreate` -> `AppContainer` -> `AppDatabase.getInstance` + `LocalAppDatabase.getInstance` + `MobileAds.initialize`

# Clean Tree
```text
.
|- .github/workflows/android-build.yml
|- app/build.gradle.kts
|- app/src/main/AndroidManifest.xml
|- app/src/main/assets/database/postal_codes_clean.sqlite
|- app/src/main/java/com/kodepos/kecamatan/
|  |- AppContainer.kt
|  |- KodePosApplication.kt
|  |- MainActivity.kt
|  |- ads/
|  |- data/local/
|  |- data/repository/
|  |- domain/model/
|  |- mapper/
|  |- ui/
|  |  |- KodePosApp.kt
|  |  |- navigation/
|  |  |- screen/
|  |  |- component/
|  |  |- theme/
|  |- util/
|- app/src/main/res/values/
|- README.md
|- DEVELOPER_NOTES.md
|- PLAY_STORE_LISTING.md
|- TESTING_CHECKLIST.md
|- SUMBER_DATA.md
|- clean_postal_codes.py
|- optimize_db.py
|- output/test_search.py
|- build.gradle.kts
|- settings.gradle.kts
|- gradle.properties
|- local.properties
```

# Module Map (The Chapters)
- `build.gradle.kts`
  - root plugins Gradle Android/Kotlin/KSP.
  - Peran: mendefinisikan plugin level root untuk seluruh proyek.
- `settings.gradle.kts`
  - `include(":app")`.
  - Peran: entry konfigurasi module dan repository Gradle.
- `app/build.gradle.kts`
  - konfigurasi Android app, Compose, Room, Ads dependency.
  - Peran: build contract utama aplikasi Android.
- `app/src/main/AndroidManifest.xml`
  - deklarasi `KodePosApplication`, `MainActivity`, permission internet/network/AD_ID, App ID AdMob.
  - Peran: wiring runtime Android dan metadata monetisasi.
- `app/src/main/java/com/kodepos/kecamatan/KodePosApplication.kt`
  - `onCreate`.
  - Peran: bootstrap container dependency dan inisialisasi Mobile Ads.
- `app/src/main/java/com/kodepos/kecamatan/AppContainer.kt`
  - constructor `AppContainer`.
  - Peran: service locator sederhana untuk repository, database, dan interstitial manager.
- `app/src/main/java/com/kodepos/kecamatan/MainActivity.kt`
  - `onCreate`.
  - Peran: entrypoint Activity yang memasang Compose root app.
- `app/src/main/java/com/kodepos/kecamatan/ui/KodePosApp.kt`
  - `KodePosApp`.
  - Peran: root composable yang membuat `NavController` dan menyerahkan flow ke nav graph.
- `app/src/main/java/com/kodepos/kecamatan/ui/navigation/AppNavGraph.kt`
  - `AppNavGraph`.
  - Peran: mendefinisikan seluruh route screen dan callback antar layar.
- `app/src/main/java/com/kodepos/kecamatan/ui/navigation/Screen.kt`
  - `createRoute` untuk `Result`, `Detail`, `Address`.
  - Peran: source of truth route string aplikasi.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/ViewModelFactories.kt`
  - `SimpleViewModelFactory.create`.
  - Peran: factory generik untuk inject dependency ke ViewModel tanpa DI framework.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/home/HomeViewModel.kt`
  - `HomeViewModel`, `HomeUiState`.
  - Peran: memuat jumlah data, favorit terbaru, dan riwayat terbaru untuk beranda.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/result/ResultViewModel.kt`
  - `onQueryChange`, `submitSearch`, collector di `init`.
  - Peran: mesin pencarian utama dengan debounce, save history, dan trigger interstitial preload.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/detail/DetailViewModel.kt`
  - `toggleFavorite`, `uiState`.
  - Peran: memuat detail kode pos, data terkait satu kecamatan, dan status favorit.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/favorite/FavoriteViewModel.kt`
  - `delete`.
  - Peran: expose daftar favorit dan aksi hapus.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/history/HistoryViewModel.kt`
  - `delete`, `clear`.
  - Peran: expose riwayat pencarian dan aksi pembersihan.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/address/AddressFormatViewModel.kt`
  - `update`, `reset`, preload di `init`.
  - Peran: mengisi form format alamat kirim dan opsional preload data wilayah dari id kode pos.
- `app/src/main/java/com/kodepos/kecamatan/data/repository/PostalCodeRepository.kt`
  - `search`, `observeById`, `getById`, `observeRelated`, `observeInitialData`, `countTotal`.
  - Peran: abstraksi akses data kode pos dan normalisasi query pencarian.
- `app/src/main/java/com/kodepos/kecamatan/data/repository/FavoriteRepository.kt`
  - `observeAll`, `observeRecent`, `observeIsFavorite`, `toggle`, `delete`.
  - Peran: orkestrasi penyimpanan favorit lokal.
- `app/src/main/java/com/kodepos/kecamatan/data/repository/SearchHistoryRepository.kt`
  - `observeRecent`, `save`, `delete`, `clear`.
  - Peran: orkestrasi riwayat pencarian lokal.
- `app/src/main/java/com/kodepos/kecamatan/data/local/AppDatabase.kt`
  - `getInstance`, `postalCodeDao`.
  - Peran: Room database readonly-ish untuk asset `postal_codes_clean.sqlite`.
- `app/src/main/java/com/kodepos/kecamatan/data/local/LocalAppDatabase.kt`
  - `getInstance`, `favoriteDao`, `searchHistoryDao`.
  - Peran: Room database lokal untuk state user.
- `app/src/main/java/com/kodepos/kecamatan/data/local/PostalCodeDao.kt`
  - `search`, `searchByPostalCode`, `observeById`, `getById`, `observeRelated`, `observeInitialData`, `countTotal`.
  - Peran: query inti pencarian dan detail kode pos.
- `app/src/main/java/com/kodepos/kecamatan/data/local/FavoriteDao.kt`
  - `observeAll`, `observeByPostalCodeId`, `observeRecent`, `insert`, `deleteByPostalCodeId`.
  - Peran: CRUD tabel favorit.
- `app/src/main/java/com/kodepos/kecamatan/data/local/SearchHistoryDao.kt`
  - `observeRecent`, `insert`, `deleteById`, `clear`.
  - Peran: CRUD tabel riwayat pencarian.
- `app/src/main/java/com/kodepos/kecamatan/data/local/PostalCodeEntity.kt`
  - data class `PostalCodeEntity`.
  - Peran: schema Room untuk tabel utama `postal_codes`.
- `app/src/main/java/com/kodepos/kecamatan/data/local/FavoriteEntity.kt`
  - data class `FavoriteEntity`.
  - Peran: schema tabel lokal `favorites` dengan unique index `postalCodeId`.
- `app/src/main/java/com/kodepos/kecamatan/data/local/SearchHistoryEntity.kt`
  - data class `SearchHistoryEntity`.
  - Peran: schema tabel lokal `search_history`.
- `app/src/main/java/com/kodepos/kecamatan/mapper/PostalCodeMapper.kt`
  - `toDomain`, `toFavoriteEntity`.
  - Peran: pemetaan entity Room ke model domain UI.
- `app/src/main/java/com/kodepos/kecamatan/util/SearchNormalizer.kt`
  - `normalize`, `isPostalCode`.
  - Peran: normalisasi input pencarian dan deteksi exact kode pos 5 digit.
- `app/src/main/java/com/kodepos/kecamatan/util/Constants.kt`
  - `PRIVACY_POLICY_URL`, `DATA_UPDATED_AT`, `DEFAULT_SEARCH_LIMIT`.
  - Peran: konstanta aplikasi yang dipakai lintas layar.
- `app/src/main/java/com/kodepos/kecamatan/ads/AdUnitIds.kt`
  - konstanta banner/native/interstitial test unit.
  - Peran: pusat ID unit iklan.
- `app/src/main/java/com/kodepos/kecamatan/ads/InterstitialAdManager.kt`
  - `trackSuccessfulSearch`, `trackDetailOpen`, `loadInterstitial`, `shouldShowInterstitial`, `showIfEligible`.
  - Peran: frequency cap dan lifecycle iklan interstitial.
- `clean_postal_codes.py`
  - `main`, `analyze_csv_file`, `clean_dataset`, `remove_duplicates`, `validate_with_regions`.
  - Peran: pipeline pembersihan dataset CSV besar menjadi SQLite siap asset Android.
- `optimize_db.py`
  - `create_optimized_db`.
  - Peran: membuat varian SQLite teroptimasi dari CSV hasil cleaning.
- `output/test_search.py`
  - script top-level query test SQLite.
  - Peran: smoke test ranking query pencarian terhadap database hasil build.
- `.github/workflows/android-build.yml`
  - job `build`.
  - Peran: CI untuk assemble debug APK dan bundle release AAB.

# Data & Config
- Lokasi `.env*` / config utama:
  - `.env*`: Not found
  - `gradle.properties`
  - `local.properties`
  - `app/build.gradle.kts`
  - `app/src/main/AndroidManifest.xml`
  - `app/src/main/java/com/kodepos/kecamatan/util/Constants.kt`
  - `app/src/main/java/com/kodepos/kecamatan/ads/AdUnitIds.kt`
- Skema data singkat:
  - `postal_codes` (83.746 baris)
    - kolom inti: `id`, `kemendagri_code`, `postal_code`, `village`, `district`, `city`, `province`, `search_text`
    - relasi logis: `favorites.postalCodeId -> postal_codes.id` pada level aplikasi, bukan foreign key Room
    - index: `idx_postal_code` (postal_code), `idx_village` (village), `idx_related` (district, city, province)
  - `postal_codes_fts` (FTS5 virtual table, content table dari `postal_codes`)
    - kolom: `search_text` (diindex oleh FTS5 tokenizer unicode61)
    - digunakan oleh `PostalCodeDao.searchFts` untuk pencarian O(log n)
    - sync via trigger `postal_codes_ai` (INSERT) dan `postal_codes_ad` (DELETE)
  - `favorites`
    - kolom inti: `id`, `postalCodeId`, snapshot lokasi, `createdAt`
    - unique index: `postalCodeId`
  - `search_history`
    - kolom inti: `id`, `query`, `createdAt`
- Lokasi migration/seed:
  - Room migrations eksplisit: Not found
  - Prepackaged seed utama: `app/src/main/assets/database/postal_codes_clean.sqlite`
  - Script pembentukan seed: `clean_postal_codes.py`, `optimize_db.py`, `optimize_db_v2.py`
  - AppDatabase version: 2 (bumped setelah optimasi FTS5, 20 Juni 2026)
  - DATABASE_NAME runtime: `postal_codes_asset_v3.sqlite` (force re-copy asset ke device)
- Folder output/runtime artifacts:
  - `output/` untuk CSV/SQLite/report hasil pipeline data
  - `app/build/` dan `build/` untuk artifact Gradle

# External Integrations
- Google Mobile Ads SDK
  - modul pemanggil: `KodePosApplication.kt`, `ads/InterstitialAdManager.kt`, `ads/AdUnitIds.kt`, UI ad composables/components
- GitHub Actions
  - modul pemanggil: `.github/workflows/android-build.yml`
- Android SDK / Room runtime
  - modul pemanggil: `AppDatabase.kt`, `LocalAppDatabase.kt`, `MainActivity.kt`

# Risks / Blind Spots
- FTS5 `MATCH` query tidak support partial match di tengah kata (misal `'eng'` tidak match `'menteng'`). Sudah di-handle dengan fallback ke LIKE scan di `PostalCodeRepository.search()`.
- `fallbackToDestructiveMigration()` dipakai di kedua database; aman untuk reset lokal, tetapi bukan strategi migrasi data user jangka panjang.
- File UI screen/composable detail tidak dipetakan satu per satu karena fokus peta ini pada flow fungsi utama, bukan seluruh presentational component.
- Tidak ada migration Room eksplisit dan tidak ada backend/API eksternal selain AdMob.
- `local.properties` ada tetapi isinya tidak dipakai untuk peta karena biasanya environment-local.
- FTS5 virtual table (`postal_codes_fts`) tidak di-track oleh Room entity — ini by design, query dilakukan via raw `@Query` SQL.
- Database version 2 + DATABASE_NAME `v3`: device yang sudah punya versi lama (`v2`) akan re-copy asset otomatis karena nama DB berbeda. Device baru akan langsung dapat versi optimasi.
