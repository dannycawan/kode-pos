<!--
Tujuan: checklist validasi manual dan build untuk memastikan fitur inti, data lokal, ads, dan artifact rilis tetap sehat.
Caller: developer, QA ringan, dan AI agent yang perlu mencatat status verifikasi cepat.
Dependensi: APK debug, AAB release, database asset, screen utama, dan workflow Android Build.
Main Functions: mendata pemeriksaan database, search, detail, favorit, history, ads, dan release.
Side Effects: tidak ada; file dokumentasi statis.
-->

# Testing Checklist

## Database

- [ ] App bisa launch
- [ ] Database asset berhasil diload
- [ ] Count data berhasil
- [ ] Search 55162 berhasil
- [ ] Search Umbulharjo berhasil
- [ ] Search Sorosutan berhasil
- [ ] Search Kota Yogyakarta berhasil
- [ ] Search Jawa Barat berhasil

## Search

- [ ] Search kosong tidak crash
- [ ] Search huruf kecil berhasil
- [ ] Search huruf besar berhasil
- [ ] Search kombinasi kata berhasil
- [ ] Hasil maksimal 100
- [ ] Empty state muncul jika tidak ada data

## Detail

- [ ] Detail terbuka
- [ ] Copy kode pos berhasil
- [ ] Copy alamat lengkap berhasil
- [ ] Share berhasil
- [ ] Favorite toggle berhasil
- [ ] Related kecamatan tampil

## Favorite

- [ ] Simpan favorit berhasil
- [ ] Hapus favorit berhasil
- [ ] Favorite tetap ada setelah app ditutup

## History

- [ ] Riwayat tersimpan setelah search
- [ ] Klik history menjalankan search ulang
- [ ] Hapus history berhasil
- [ ] Hapus semua berhasil

## Address Format

- [ ] Form terbuka
- [ ] Bisa isi manual
- [ ] Bisa dari detail kode pos
- [ ] Copy format alamat berhasil
- [ ] Share berhasil
- [ ] Reset berhasil

## Ads

- [ ] Banner tampil dengan test ad
- [ ] Native tampil dengan test ad
- [ ] Interstitial tidak muncul terlalu cepat
- [ ] Interstitial tidak muncul saat copy/share
- [ ] App tetap berjalan jika ads gagal load

## Release

- [x] Debug build sukses
- [x] Release build sukses
- [x] AAB berhasil dibuat
- [ ] Minify tidak crash
- [ ] Shrink resources tidak crash

## Artifact Terakhir

- [x] `app/build/outputs/apk/debug/app-debug.apk` tersedia
- [x] `app/build/outputs/bundle/release/app-release.aab` tersedia
- [ ] Workflow GitHub Actions `Android Build` terverifikasi hijau setelah push terbaru
