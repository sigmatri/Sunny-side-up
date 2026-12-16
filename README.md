# 🍳 Sunny Side Up

**Bahasa:** [🇮🇩 Bahasa Indonesia](#-bahasa-indonesia) · [🇬🇧 English](#-english)

---

## 🇮🇩 Bahasa Indonesia

Aplikasi Android ultra-ringan bertema **telor ceplok pixel (8-bit)** yang menambahkan tombol kontrol cepat (**Quick Settings Tile**) di Control Panel untuk memutar layar **180 derajat** secara instan — cocok untuk penggunaan harian di Samsung One UI (seperti Galaxy S24 Ultra) maupun perangkat Android lainnya.

### ✨ Fitur Utama

- **Shortcut Control Panel (Quick Settings):** Tambahkan tombol **Sunny Side Up** langsung ke Control Panel (kategori **Display**) untuk memutar layar 180° atau mengembalikannya ke normal dalam satu ketukan.
- **Animasi Teflon Pixel Interaktif:** Tampilan minimalis bergaya 8-bit dengan palet kuning, putih, dan coklat. Ketuk teflon di tengah layar untuk menggoyangkan wajan, membalik telur di udara, dan memutar layar 180° setelah animasi selesai.
- **Ringan & Tanpa Internet:** Tidak menggunakan pustaka berat yang tidak perlu dan tidak meminta izin internet.

### 🔐 Izin yang Digunakan

Aplikasi ini hanya menggunakan izin secukupnya:

- **Tampil di atas aplikasi lain (`SYSTEM_ALERT_WINDOW`):** Satu-satunya izin yang perlu diaktifkan pengguna agar layar dapat diputar 180° secara konsisten di semua aplikasi.
- **Foreground Service (`FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_SPECIAL_USE`):** Izin otomatis saat instalasi untuk menjaga orientasi 180° tetap aktif setelah Control Panel ditutup.

### 📱 Cara Menggunakan

1. Pasang APK lalu buka **Sunny Side Up**.
2. Ketuk animasi teflon untuk membuka halaman izin **Tampil di atas aplikasi lain**, lalu aktifkan untuk **Sunny Side Up**.
3. Tambahkan shortcut ke Control Panel (Samsung One UI):
   - Geser layar dari atas ke bawah **2×** untuk membuka Control Panel penuh.
   - Ketuk ikon **Pensil (Edit)** → pilih **Edit**.
   - Cari **Sunny Side Up** di bagian **Display** / tombol tersedia, lalu seret ke panel aktif dan simpan.
4. Ketuk tombol **Sunny Side Up** di Control Panel kapan saja untuk memutar layar 180° atau kembali normal.

### 📦 Cara Unduh APK dari GitHub Actions

Setiap pembaruan otomatis membangun file APK melalui workflow GitHub Actions:

1. Buka tab **Actions** di repositori ini.
2. Pilih run workflow terbaru yang berstatus **centang hijau** (pastikan berada di halaman **Summary**, bukan log job).
3. Gulir ke bagian paling bawah (**Artifacts**) lalu ketuk **SunnySideUp-APK** untuk mengunduh file `.zip`.
4. Ekstrak file `.zip` di HP Anda dan instal `app-debug.apk`.

---

## 🇬🇧 English

An ultra-lightweight **8-bit pixel fried-egg** Android utility that adds a custom **Quick Settings Tile** to your Control Panel to instantly flip your screen **180 degrees** — tailored for everyday use on Samsung One UI (such as Galaxy S24 Ultra) and other Android devices.

### ✨ Key Features

- **Control Panel Shortcut (Quick Settings Tile):** Add the **Sunny Side Up** tile directly to your Control Panel (**Display** category) to toggle 180° reverse-portrait orientation on or off with a single tap.
- **Interactive Pixel Skillet Animation:** Minimalist 8-bit aesthetic in a yellow, white, and brown palette. Tap the frying pan at the center to toss and flip the egg mid-air, followed by a brief pause before rotating the screen 180°.
- **Lightweight & Offline:** Trimmed of unused dependencies with zero internet permission required.

### 🔐 Permissions Used

Only the minimum permissions needed for the feature:

- **Display over other apps (`SYSTEM_ALERT_WINDOW`):** The only user-granted permission required so 180° screen orientation works reliably across all apps.
- **Foreground Service (`FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_SPECIAL_USE`):** Install-time permissions used to keep the 180° orientation active after the Control Panel closes.

### 📱 How to Use

1. Install the APK and open **Sunny Side Up**.
2. Tap the frying pan animation to open **Appear on top** settings and enable permission for **Sunny Side Up**.
3. Add the shortcut to your Control Panel (Samsung One UI):
   - Swipe down from the top **twice** to open the full Quick Panel.
   - Tap the **Pencil (Edit)** icon → choose **Edit**.
   - Find **Sunny Side Up** under **Display** / available buttons, drag it to your active panel, and save.
4. Tap the **Sunny Side Up** tile in your Control Panel anytime to flip the screen 180° or return to normal.

### 📦 Downloading the APK from GitHub Actions

Every push automatically builds a debug APK via GitHub Actions:

1. Open the **Actions** tab in this repository.
2. Tap the latest workflow run with a **green checkmark** (make sure you are on the **Summary** page, not inside the job logs).
3. Scroll all the way down to **Artifacts** and tap **SunnySideUp-APK** to download the `.zip` archive.
4. Extract the `.zip` file on your phone and install `app-debug.apk`.

---

*designed with love by sigmatri*
