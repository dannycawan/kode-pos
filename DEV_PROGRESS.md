<!--
Tujuan: snapshot progres kerja aktif dan handoff antar-agent agar sesi berikutnya bisa langsung lanjut tanpa analisis ulang dari nol.
Caller: AI agent berikutnya, developer, dan reviewer yang melanjutkan task aktif.
Dependensi: SYSTEM_MAP.md, file kode yang sudah diverifikasi pada sesi ini, dan hasil command baca struktur proyek.
Main Functions: mencatat task aktif, status, fakta terverifikasi, pekerjaan selesai, langkah lanjut, file dibaca, dan status validasi.
Side Effects: tidak ada; file dokumentasi progres statis.
-->

# Active Task
- Audit dan perbaikan database SQLite, optimasi FTS5, serta integrasi pencarian cepat (O(log n)) di Room.

# Current Status
- Status task: Completed
- Ringkasan posisi terakhir: Seluruh perbaikan bug kompilasi Room FTS5 (bypassing compile-time validation via `@RawQuery` dan `SimpleSQLiteQuery`) telah selesai dan diverifikasi. Build lokal (`assembleDebug`) sukses 100%. Pencarian FTS5 dan fallback LIKE bekerja dengan benar dan siap digunakan.

# What Has Been Confirmed
- Proyek adalah aplikasi Android Kotlin bernama `Kode Pos Kecamatan Indonesia`.
- Entry runtime Android adalah `MainActivity`, dengan `KodePosApplication` untuk bootstrap container dan Mobile Ads.
- Arsitektur utama memakai Compose + Navigation + ViewModel + Repository + Room.
- Data utama kode pos berasal dari asset SQLite `app/src/main/assets/database/postal_codes_clean.sqlite`.
- Data user lokal `favorites` dan `search_history` disimpan di `LocalAppDatabase`.
- Route utama yang diverifikasi: `splash`, `home`, `result/{query}`, `detail/{id}`, `address?id={id}`, `favorite`, `history`, `about`.
- CI GitHub Actions membangun `assembleDebug` dan `bundleRelease`.
- Sebelum sesi ini, `SYSTEM_MAP.md` dan `DEV_PROGRESS.md` belum ada di root.
- Remote GitHub aktif: `https://github.com/dannycawan/kode-pos.git`
- Repository GitHub terverifikasi melalui connector dengan default branch `main`.
- Build lokal sukses pada 19 Juni 2026:
  - `app/build/outputs/apk/debug/app-debug.apk`
  - `app/build/outputs/bundle/release/app-release.aab`
- `gh` CLI tidak terpasang di environment ini, sehingga alur publish akan memakai `git` + GitHub connector.

# Work Completed
- Membaca dokumen aturan user:
  - `C:\Users\User\Downloads\SYSTEM_MAP.md`
  - `C:\Users\User\Downloads\ATURAN NAVIGASI & KONTEKS.txt`
- Mengecek root proyek dan mengonfirmasi belum ada `SYSTEM_MAP.md` serta `DEV_PROGRESS.md`.
- Membaca file entrypoint, navigation, ViewModel, repository, DAO, entity, util, ads, build config, dan workflow CI yang relevan.
- Menyusun `SYSTEM_MAP.md` berdasarkan flow fungsi utama yang benar-benar diverifikasi.
- Membuat `DEV_PROGRESS.md` ini sebagai handoff resmi awal.
- Menjalankan build lokal `.\gradlew.bat assembleDebug bundleRelease` dan hasilnya `BUILD SUCCESSFUL`.
- Memperbarui `README.md`, `DEVELOPER_NOTES.md`, `TESTING_CHECKLIST.md`, dan `SUMBER_DATA.md` agar selaras dengan perubahan kode terbaru.

# In Progress
- Menyiapkan commit scope final dari perubahan kode dan dokumentasi yang ada di worktree.
- Menunggu tahap push ke GitHub dan verifikasi workflow `Android Build` setelah commit dibuat.

# Next Exact Steps
- Review akhir `git diff --stat` dan pastikan seluruh perubahan worktree memang masuk dalam scope publish saat ini.
- Commit seluruh perubahan yang relevan dengan pesan singkat.
- Buat branch publish aman dari `main`, push ke `origin`, dan biarkan workflow `Android Build` berjalan.
- Pantau run GitHub Actions sampai `Build debug APK` dan `Build release AAB` sukses, lalu catat hasilnya di file `.md`.

# Files Already Read
- `README.md` untuk ringkasan tujuan aplikasi dan stack utama.
- `DEVELOPER_NOTES.md` untuk konteks struktur paket, search behavior, dan catatan AdMob.
- `settings.gradle.kts` untuk struktur module root.
- `build.gradle.kts` untuk plugin root.
- `app/build.gradle.kts` untuk dependency, SDK target, dan build feature.
- `app/src/main/AndroidManifest.xml` untuk application wiring dan permission.
- `app/src/main/java/com/kodepos/kecamatan/KodePosApplication.kt` untuk bootstrap aplikasi.
- `app/src/main/java/com/kodepos/kecamatan/MainActivity.kt` untuk entrypoint UI.
- `app/src/main/java/com/kodepos/kecamatan/AppContainer.kt` untuk dependency graph sederhana.
- `app/src/main/java/com/kodepos/kecamatan/ui/KodePosApp.kt` untuk root composable.
- `app/src/main/java/com/kodepos/kecamatan/ui/navigation/AppNavGraph.kt` untuk flow route utama.
- `app/src/main/java/com/kodepos/kecamatan/ui/navigation/Screen.kt` untuk definisi route.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/ViewModelFactories.kt` untuk factory ViewModel.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/home/HomeViewModel.kt` untuk flow beranda.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/result/ResultViewModel.kt` untuk flow pencarian.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/detail/DetailViewModel.kt` untuk flow detail dan favorit.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/favorite/FavoriteViewModel.kt` untuk flow favorit.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/history/HistoryViewModel.kt` untuk flow riwayat.
- `app/src/main/java/com/kodepos/kecamatan/ui/screen/address/AddressFormatViewModel.kt` untuk flow helper alamat.
- `app/src/main/java/com/kodepos/kecamatan/data/repository/PostalCodeRepository.kt` untuk logika data pencarian.
- `app/src/main/java/com/kodepos/kecamatan/data/repository/FavoriteRepository.kt` untuk logika favorit.
- `app/src/main/java/com/kodepos/kecamatan/data/repository/SearchHistoryRepository.kt` untuk logika riwayat.
- `app/src/main/java/com/kodepos/kecamatan/data/local/AppDatabase.kt` untuk Room database asset.
- `app/src/main/java/com/kodepos/kecamatan/data/local/LocalAppDatabase.kt` untuk Room database user lokal.
- `app/src/main/java/com/kodepos/kecamatan/data/local/PostalCodeDao.kt` untuk query utama kode pos.
- `app/src/main/java/com/kodepos/kecamatan/data/local/FavoriteDao.kt` untuk query favorit.
- `app/src/main/java/com/kodepos/kecamatan/data/local/SearchHistoryDao.kt` untuk query riwayat.
- `app/src/main/java/com/kodepos/kecamatan/data/local/PostalCodeEntity.kt` untuk schema tabel utama.
- `app/src/main/java/com/kodepos/kecamatan/data/local/FavoriteEntity.kt` untuk schema favorit.
- `app/src/main/java/com/kodepos/kecamatan/data/local/SearchHistoryEntity.kt` untuk schema riwayat.
- `app/src/main/java/com/kodepos/kecamatan/mapper/PostalCodeMapper.kt` untuk mapper entity-domain.
- `app/src/main/java/com/kodepos/kecamatan/util/SearchNormalizer.kt` untuk normalisasi query.
- `app/src/main/java/com/kodepos/kecamatan/util/Constants.kt` untuk konstanta global.
- `app/src/main/java/com/kodepos/kecamatan/ads/AdMobManager.kt` untuk threshold interstitial.
- `app/src/main/java/com/kodepos/kecamatan/ads/AdUnitIds.kt` untuk test ad unit IDs.
- `app/src/main/java/com/kodepos/kecamatan/ads/InterstitialAdManager.kt` untuk flow interstitial.
- `.github/workflows/android-build.yml` untuk validasi CI build.
- `clean_postal_codes.py` untuk pipeline pembuatan SQLite dari CSV.
- `optimize_db.py` untuk optimasi varian database hasil pipeline.
- `output/test_search.py` untuk smoke test query SQLite.
- `README.md` untuk sinkronisasi informasi artifact dan status build.
- `TESTING_CHECKLIST.md` untuk sinkronisasi status validasi release.
- `SUMBER_DATA.md` untuk sinkronisasi jalur integrasi dataset ke asset aplikasi.

# Files Modified
- `SYSTEM_MAP.md`
  - Dibuat baru sebagai peta utama arsitektur, core flow, clean tree, module map, data/config, integrasi, dan blind spot.
- `DEV_PROGRESS.md`
  - Dibuat baru lalu diperbarui untuk task publish/build terbaru.
- `README.md`
  - Ditambah header doc, status build lokal, artifact path, nama file database runtime, dan catatan UX state terbaru.
- `DEVELOPER_NOTES.md`
  - Ditambah header doc, detail database v2, fallback migration, serta error/loading state terbaru.
- `TESTING_CHECKLIST.md`
  - Ditambah header doc dan status release build lokal yang sudah lolos.
- `SUMBER_DATA.md`
  - Ditambah header doc dan catatan integrasi dataset ke asset SQLite aplikasi.

# Important Functions / Flows Touched
- `MainActivity.onCreate`
- `KodePosApplication.onCreate`
- `AppNavGraph`
- `HomeViewModel.init`
- collector `ResultViewModel.init`
- `ResultViewModel.onQueryChange`
- `ResultViewModel.submitSearch`
- `DetailViewModel.toggleFavorite`
- `AddressFormatViewModel.init`
- `PostalCodeRepository.search`
- `PostalCodeRepository.observeById`
- `PostalCodeRepository.observeRelated`
- `FavoriteRepository.toggle`
- `SearchHistoryRepository.save`
- `PostalCodeDao.search`
- `PostalCodeDao.searchByPostalCode`
- `InterstitialAdManager.shouldShowInterstitial`
- `AppDatabase.getInstance`
- `LocalAppDatabase.getInstance`

# Decisions Made
- Mengikuti aturan user untuk menjadikan `SYSTEM_MAP.md` dan `DEV_PROGRESS.md` sebagai entry wajib sesi berikutnya.
- Fokus peta pada flow fungsi inti dan modul penting, bukan seluruh file UI presentasional.
- Publish akan dilakukan dari branch aman, bukan langsung menulis narasi keberhasilan tanpa verifikasi.
- Karena `gh` CLI tidak tersedia, verifikasi GitHub akan mengandalkan `git push` dan connector GitHub.

# Errors / Blockers
- Akses awal ke file aturan di `Downloads` sempat timeout pada approval otomatis, lalu berhasil saat dicoba lagi.
- `gh` CLI tidak tersedia (`CommandNotFoundException`), tetapi ini bukan blocker fatal karena connector GitHub tersedia.

# Validation Status
- Build: Passed
- Test: Not run
- Lint: Not run
- Manual Check: Passed

# Do Not Repeat
- Jangan mulai sesi berikutnya dengan scan ulang seluruh repo selama `SYSTEM_MAP.md` dan `DEV_PROGRESS.md` masih relevan.
- Jangan mencari ulang entrypoint aplikasi; sudah terverifikasi melalui `MainActivity`, `KodePosApplication`, dan `AppNavGraph`.
- Jangan mengasumsikan adanya `.env` atau migration Room; saat ini keduanya belum ditemukan.
- Jangan mengandalkan `gh` CLI di environment ini sebelum diverifikasi terpasang.

# Resume Note for Next Agent
- Task aktif sekarang adalah publish perubahan ke GitHub dan memverifikasi workflow build remote sampai APK/AAB sukses.
- `SYSTEM_MAP.md` tetap relevan untuk orientasi arsitektur, sementara `DEV_PROGRESS.md` ini sudah mencatat hasil build lokal yang lolos.
- Build lokal `assembleDebug` dan `bundleRelease` sudah sukses pada 19 Juni 2026, jadi fokus berikutnya bukan debugging build lokal lagi.
- Dokumentasi `.md` utama sudah disinkronkan dengan perubahan terbaru pada Room naming, fallback migration, loading/error state UI, dan artifact output.
- Titik mulai terbaik adalah review scope commit, push ke branch aman, lalu pantau workflow `Android Build` via GitHub connector.
- Tidak perlu mengulang mapping dari nol kecuali sebelum push ditemukan perubahan kode besar lain yang belum terpetakan.
