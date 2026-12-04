# XXX AI Backend

Backend Node.js untuk menghubungkan aplikasi Android XXX AI ke OpenAI Responses API.

## Status

- Endpoint `GET /health`: pemeriksaan server.
- Endpoint `POST /api/chat`: menerima `{"message":"..." }` dan mengembalikan `{"answer":"..." }`.
- API key dibaca dari environment variable `OPENAI_API_KEY`; jangan pernah menaruh key di APK atau repository.
- Batas awal: body 1 MB, teks 12.000 karakter, dan 20 permintaan per alamat IP per 5 menit.
- `store: false` digunakan pada permintaan Responses API.

## Menjalankan untuk pengujian lokal

Gunakan Node.js 20 atau lebih baru. Atur `OPENAI_API_KEY` sebagai environment variable pada mesin/server yang dikelola orang dewasa, lalu jalankan:

```sh
npm start
```

Server berjalan pada port 8080 secara default.

Contoh permintaan lokal:

```sh
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Halo, perkenalkan dirimu."}'
```

## Penting sebelum deployment publik

Backend ini adalah fondasi awal, belum siap dibuka ke internet untuk pengguna umum. Tambahkan autentikasi pengguna (misalnya Firebase Authentication), pembatasan kuota per akun, pemantauan biaya, dan HTTPS sebelum dipakai publik. Pembatasan IP sederhana di server bukan pengganti autentikasi. Jangan menyimpan API key di aplikasi Android, file konfigurasi yang dikomit, atau chat. Pengaturan akun API dan pembayaran harus dibantu orang tua/wali untuk pengguna di bawah 18 tahun.

## Lampiran

Endpoint ini saat ini hanya memproses teks. Pengiriman dan analisis gambar/dokumen akan ditambahkan setelah autentikasi dan aturan ukuran file disiapkan.
