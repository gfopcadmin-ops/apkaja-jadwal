# Jadwal Pelajaran — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/jadwal-pelajaran/). Jadwal tidak diekspor otomatis; pengguna bisa menyalin teks dari layar bila perlu. Tanpa iklan, tanpa pelacakan.

## Fitur

- Menyusun **jadwal pelajaran sekolah atau kuliah** per hari (Senin–Sabtu): nama pelajaran/matkul, jam mulai, jam selesai, dan ruang/guru (opsional).
- Daftar dikelompokkan per hari dan **diurutkan otomatis** dari jam paling pagi.
- **Ketuk lama** satu baris untuk menghapus; tidak ada akun dan tidak ada iklan.
- Semua jadwal tersimpan lokal dan langsung tampil lagi saat aplikasi dibuka; **tanpa izin, tanpa internet**.
- Validasi jam (format 07:30) dan jam selesai harus setelah jam mulai.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Hari | Senin, Selasa, Rabu, Kamis, Jumat, Sabtu |
| Format jam | 24 jam, HH:MM — contoh 07:30 dan 09:00 |
| Urutan | per hari, diurutkan berdasarkan jam mulai |
| Penyimpanan | JSON lokal di SharedPreferences perangkat |



## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-jadwal-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/jadwal-pelajaran/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-jadwal-1.0.0.apk
```

Bandingkan dengan isi `apkaja-jadwal-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.jadwal` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | lihat aset rilis |

## Privasi

Semua jadwal disimpan lokal di perangkat (SharedPreferences). Aplikasi tidak punya izin apa pun (termasuk internet) dan tidak mengirim data ke mana pun.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/jadwal/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/jadwal-1.0.0.apk + dist/jadwal-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**School & College Timetable** — offline Android app to build a weekly schedule (Monday–Saturday): subject, start/end time, room, auto-sorted per day, long-press to delete. No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
