# Pengingat Tugas Mahasiswa (EduTask)

Nama aplikasi: **Pengingat Tugas Mahasiswa**  
Nama project/folder: **EduTask**

Pengingat Tugas Mahasiswa adalah aplikasi Android untuk mencatat tugas kuliah, deadline, dan mata kuliah. Aplikasi membantu mahasiswa melihat tugas yang paling dekat tenggat waktunya, menandai tugas selesai, dan menerima pengingat sebelum deadline. Semua data disimpan secara lokal di perangkat menggunakan Room.

## Identitas Pembuat

- Nama: Muhammad Fikri Dzaki
- NPM: 240201043
- Program Studi: S1 Teknik Informatika, Universitas Aisyah Pringsewu

## Fitur

- Manajemen mata kuliah: tambah, edit, dan hapus mata kuliah beserta nama, dosen, dan warna label.
- Manajemen tugas: tambah, edit, dan hapus tugas dengan judul, deskripsi, mata kuliah, deadline tanggal dan jam, prioritas (Rendah/Sedang/Tinggi), serta status selesai.
- Daftar tugas diurutkan berdasarkan deadline terdekat, dengan tugas yang belum selesai ditampilkan lebih dulu.
- Filter tugas berdasarkan status (Semua/Belum selesai/Selesai), mata kuliah, atau tugas tanpa mata kuliah.
- Pencarian tugas berdasarkan judul.
- Menandai tugas selesai langsung dari daftar melalui checkbox.
- Penanda visual untuk tugas terlambat dan tugas yang deadline-nya kurang dari 24 jam.
- Warna label dan badge prioritas untuk membedakan tugas.
- Sisa waktu ditampilkan secara relatif, misalnya "2 hari lagi" atau "Terlambat 3 jam".
- Pengingat lokal H-1 dan 1 jam sebelum deadline menggunakan AlarmManager.
- Pengingat dijadwalkan ulang setelah perangkat restart atau aplikasi diperbarui.
- Halaman ringkasan berisi jumlah tugas hari ini, tugas 7 hari ke depan, tugas terlambat, dan daftar tugas hari ini.
- Mode gelap mengikuti tema sistem.
- Validasi form dan empty state pada daftar tugas serta mata kuliah.

## Teknologi

- Kotlin
- Jetpack Compose dengan Material 3
- Navigation Compose
- Room (entity, DAO, database) dengan KSP
- Kotlin Coroutines, Flow, dan StateFlow
- Lifecycle ViewModel Compose
- AlarmManager, BroadcastReceiver, dan NotificationChannel
- Gradle Kotlin DSL dan version catalog
- Java 11 target dengan core library desugaring

## Cara Menjalankan

Prasyarat:

- Android Studio versi terbaru.
- JDK 17 atau lebih baru. Paling mudah menggunakan JDK bawaan Android Studio.
- Emulator atau perangkat Android dengan minimal Android 7.0 (API 24), sesuai `minSdk` pada project.
- Git dan koneksi internet untuk mengunduh dependency Gradle.

Langkah menjalankan:

1. Clone repository:

   ```bash
   git clone https://github.com/Uyears/Aplikasi-Pengingat-Tugas-Mahasiswa.git
   cd Aplikasi-Pengingat-Tugas-Mahasiswa
   ```

2. Buka project di Android Studio melalui **File > Open**, lalu pilih folder hasil clone.
3. Tunggu proses **Gradle sync** selesai. Jika diminta memilih JDK, gunakan JDK bawaan Android Studio.
4. Jalankan aplikasi menggunakan tombol **Run** pada emulator atau perangkat fisik yang sudah terhubung.
5. Saat aplikasi pertama kali dibuka di Android 13 atau lebih baru, izinkan akses notifikasi agar pengingat dapat ditampilkan.
6. Di Android 12 atau lebih baru, jika muncul banner pengingat tepat waktu, buka pengaturannya dan aktifkan **Alarm & pengingat**. Jika izin ini tidak diberikan, aplikasi tetap menjadwalkan pengingat dengan mode inexact, sehingga waktu notifikasi bisa sedikit bergeser.

## AI yang Digunakan

- DeepSeek, digunakan untuk membantu pembuatan kode aplikasi.
