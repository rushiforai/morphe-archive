# offline_test

Prova nativa del servizio offline Snapdragon (vedi `docs/snapdragon-offline.md`): apre una sessione, la
configura RAW16 -> YUV, manda un RAW al chip d'immagine e salva l'uscita.

In Termux:

```
pkg install clang
clang --target=aarch64-linux-android34 -O2 -o offline_test offline_test.c -lbinder_ndk -lnativewindow -lcamera2ndk -ldl -llog
cp offline_test /data/adb/ (come root) e: su -c "/data/adb/offline_test mode=1 camera=2 meta=1"
```
