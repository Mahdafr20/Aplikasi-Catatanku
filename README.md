# Catatanku App Java Stabil

Project Android Java untuk aplikasi Catatanku sesuai prototype: splash, onboarding, daftar/login, home, tambah tugas, detail tugas, aktivitas, kalender, profil, dan Catatanku AI offline.

## Perbaikan versi stabil

- Navigasi bawah diperbaiki tanpa `REORDER_TO_FRONT` agar tidak memanggil ulang Activity lama yang berpotensi error.
- Semua halaman utama diberi pengaman error agar aplikasi tidak langsung keluar sendiri ketika ada data/halaman bermasalah.
- Kalender bisa pindah bulan, pilih tanggal, dan menampilkan tugas pada tanggal tersebut.
- Profil bisa edit profil, buka AI, toggle notifikasi, mode gelap, bantuan, reset data tugas, dan logout.
- AI offline ditingkatkan: ringkasan tugas, rekomendasi prioritas, cek deadline, jadwal belajar, dan tips penyelesaian.
- Ditambahkan menu Reset Data Tugas untuk membersihkan data lama yang mungkin membuat crash setelah install ulang.

## Cara menjalankan

1. Extract ZIP.
2. Buka Android Studio.
3. Pilih **Open** lalu pilih folder `CatatankuApp_Java_Stabil`.
4. Tunggu **Gradle Sync** selesai.
5. Sebelum Run, uninstall aplikasi Catatanku lama dari emulator/HP agar data lama tidak bentrok.
6. Klik **Run**.

Akun default:
- Email: `mahdacatatanku@gmail.com`
- Password: `123456`

Jika masih keluar sendiri, buka **Logcat** di Android Studio, filter `FATAL EXCEPTION`, lalu kirim screenshot error merahnya.
