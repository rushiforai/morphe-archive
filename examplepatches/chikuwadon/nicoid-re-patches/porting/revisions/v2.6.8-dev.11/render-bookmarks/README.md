# Bookmark playback regression

`run-host.sh` compiles the current production storage, playback and marker classes, not alternate implementations. Android API 34 Robolectric native graphics provide the real Canvas/Bitmap/SeekBar. Platform playback and tab owners are controlled doubles; these tests do not simulate Media3 timing, physical-device frame rate or full screen rotation.

Coverage: ready/current owner + playback mode, pause/play preservation, boundary positions, queue/cast/owner/engine rejection, existing asynchronous tab and rapid replacement, unrelated fresh target with native `playposition`, restored paused tab without a second ready event, non-seekable IDs and unknown duration, original track/thumb and noninteractive marker raster, mirrored and clustered marker positions, and no marker over the thumb. Storage load/restore and final applied DEX are verified separately.
