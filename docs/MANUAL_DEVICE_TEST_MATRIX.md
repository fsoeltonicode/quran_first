# Manual Device Test Matrix

Ini rencana test, bukan bukti kompatibilitas. Tambahkan hasil hanya setelah test dilakukan.

## Device coverage
Mulai setidaknya dengan satu Pixel/reference device bila ada, Samsung Galaxy, Xiaomi/Redmi, OPPO/realme, dan Vivo. Catat model exact, Android, OEM skin, security patch bila relevan, dan battery optimization.

## Test matrix

| Area | Test | Evidence |
|---|---|---|
| Setup | Install, first launch, permission education | Screenshot/consent path |
| Accessibility | Enable/disable di Settings | Service state/event log |
| App detection | Buka tiap target dari launcher | Latency/package |
| Non-target | Buka app bukan target | Tidak ada gate |
| Gate | Tap, Back, Home, rotate, split-screen | Overlay state/recovery |
| Activity | Mulai tilawah dari gate | Foreground success |
| Audio | TikTok/Instagram aktif sebelum gate | Focus result, sound fade/stop |
| Audio fallback | Sumber tetap bersuara | Manual-stop path |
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
