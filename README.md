# DroidKit

Aplikasi perkakas Android berbahasa Indonesia yang membaca informasi perangkat secara lokal.

## Build

Persyaratan: Android SDK platform 35 dan JDK 17.

Jalankan `./gradlew :app:assembleDebug`. APK debug akan berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Struktur

- `data`: akses API Android dan model data
- `domain`: ViewModel dan state aplikasi
- `feature`: layar perangkat, jaringan, penyimpanan, sensor, baterai, aplikasi, papan klip, dan alat cepat
- `ui`: tema Material 3 dan komponen bersama

DroidKit tidak mengirim data ke server. Daftar aplikasi dibatasi pada aplikasi yang terlihat melalui kueri peluncur Android. Nama Wi-Fi, ukuran aplikasi, dan rincian kategori penyimpanan menampilkan keterbatasan API jika data tidak tersedia.
