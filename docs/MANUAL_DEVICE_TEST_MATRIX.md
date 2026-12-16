# Manual Device Test Matrix

Ini rencana test, bukan bukti kompatibilitas. Tambahkan hasil hanya setelah test dilakukan.

## Device coverage
Prioritas pertama adalah satu HP fisik yang menjalankan Android API 24/25 untuk membuktikan batas minimum kandidat, lalu API 26+ dan versi lebih baru. Setelah itu, cakup setidaknya Samsung Galaxy, Xiaomi/Redmi, OPPO/realme, dan Vivo bila perangkat tersedia. Catat model exact, Android/API, OEM skin, security patch bila relevan, dan battery optimization.

## Test matrix

| Area | Test | Evidence |
|---|---|---|
| Minimum OS | Install dan jalankan semua fitur inti pada Android API 24/25 | Model HP fisik, API/build, hasil tiap requirement, log aman |
| Engine minimum OS | Download/cache/init Tilawa Full, recite, stop, offline reload pada API 24/25 | Runtime model identity, latency, memory, mic state, offline result |
| App picker | Rekomendasi kategori media sosial/video, game, streaming film/drama tampil; pilih/batalkan app; uji pencarian pada cakupan package visibility yang diizinkan | Screenshot, package identity, batas aplikasi yang terlihat, pilihan tetap setelah restart, tidak ada pengiriman inventory |
| Setup | Install, first launch, permission education | Screenshot/consent path |
| Package visibility | Android 11/API 30+ dengan queries minimal; uji skenario paket tidak terlihat dan tanpa QUERY_ALL_PACKAGES | Daftar yang tampil, fallback/limitasi, policy decision |
| Setup | Install, first launch, permission education | Screenshot/consent path |
| Accessibility | Enable/disable di Settings | Service state/event log |
| App detection | Buka tiap target dari launcher | Latency/package |
| Shared unlock | Satu sesi tilawah berhasil saat gate muncul dari satu app; lalu buka semua app target lain | Semua target terbuka bersama tanpa tilawah tambahan |
| Default jumlah ayat | Pada instalasi awal periksa nilai 3; ubah ke 5/10/custom, tutup dan buka ulang; uji dengan pengguna baru dan rutin membaca | Awal bernilai 3; pilihan terakhir tersimpan; catat penyelesaian sesi pertama, kemudahan mengganti target dan umpan balik |\n| Jumlah ayat | Masukkan jumlah ayat secara manual dan pilih preset cepat 3, 5, dan 10; uji input tidak valid | Target sesi tersimpan dan benar; nilai tidak valid ditolak; cursor tetap berurutan |\n| Durasi unlock | Pilih masing-masing preset 15/30/60/120 menit dan masukkan custom 1, 7, dan 30 menit; coba 0 dan 31 menit sebagai nilai yang harus ditolak | Nilai tersimpan; custom 1–30 menit diterima; 0/31 ditolak; preset 60/120 menit tetap tersedia |\n| Timer start | Catat waktu ketika tilawah selesai, jangan buka app target selama beberapa menit, lalu cek sisa waktu | Timer sudah berjalan sejak tilawah selesai; waktu idle terhitung |
| Shared expiry | Grant bersama berakhir; buka semua app target satu per satu | Semua target kembali memunculkan gate |
| Timer recovery | Reboot/force-stop/ubah jam ketika grant aktif | Hasil dicatat; aturan recovery belum final sampai keputusan pemilik dan POC lifecycle |
| Non-target | Buka app bukan target | Tidak ada gate |
| Gate | Tap, Back, Home, rotate, split-screen | Overlay state/recovery |
| Activity | Mulai tilawah dari gate | Foreground success |
| Audio / focus | TikTok, Instagram, Facebook active media before gate; start visible Recitation Activity | Request result/callback, source playback state, measured audible fade/stop |
| Audio / dedicated pause | Test KEYCODE_MEDIA_PAUSE down/up; ensure no toggle behavior | Current media session/package, pause state, no accidental start |
| Audio / mismatch | Another music player owns media controls while a different selected app triggers gate | Confirm Quran First does not pause unrelated playback without safe package/session match |
| Audio / media session | Test with and without published MediaSession; Notification Listener denied/granted | Availability, session package, pause result, additional permission behavior |
| Audio / min OS | Android API 24/25; focus compatibility path and dedicated pause/manual stop | Focus API path, actual source audio result, mic stays OFF until manual confirmation when needed |
| Audio / old OS | Android 11 or lower if in support range | Source app cooperation; expected possibility of continuing audio |
| Audio / newer OS | Android 12, Android 15 targetSdk 35+, Android 17 behavior-change test where device/build available | Focus request result while Recitation Activity top; repeat after Activity backgrounded |
| Audio / PiP | Target app video enters PiP after gate | Targeted PiP detection/dismiss attempt and remaining sound |
| Audio / manual stop gate | Focus/pause unavailable, request denied, or audio still audible | Mic remains OFF; clear manual-stop instruction; retry/confirmation works |
| Audio / interruption | Incoming call, alarm, assistant, notification, Bluetooth route change | Pause state, focus callback, mic stop/recovery; no auto-start of target audio |
| Audio fallback | Source audio does not pause | User can stop it manually; do not begin microphone until confirmed/retried |
| Microphone | Allow/deny/revoke | State/error; tidak hidden capture |
| Speech | Ruang tenang/berisik/headset | Recognition/error |
| Bluetooth | Connect/disconnect headset | Input route/recovery |
| Interruption | Call, notification, assistant, alarm | Focus loss/mic lifecycle |
| Lifecycle | Background, kill process, force-stop | Recovery rules |
| Reboot | Restart dengan proteksi | Service/session state |
| Power | Battery saver/background restrictions | Event delivery |
| Accessibility | Service lain aktif | Compatibility/conflict |
| Display | Screen size/font/orientation | Coverage/layout |
| Performance | Sesi panjang, cold/warm model | CPU/memory/thermal/latency |

## Format hasil
Manufacturer/model; Android/API; OS skin/build; Quran First version; commit SHA; APK SHA-256; accessibility permission; battery optimization; test IDs; passed/failed/not run; logs/screenshots; notes/reproduction steps.

## Release acceptance
Jangan klaim "bekerja di semua Android" dari sampel kecil. Dokumentasikan kombinasi yang benar-benar diuji serta keterbatasan. Masalah OEM ditriage, bukan disembunyikan.
