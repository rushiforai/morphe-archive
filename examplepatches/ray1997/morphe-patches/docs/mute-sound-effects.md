# Remove sound effects — Lose Weight App for Men

Target: `menloseweight.loseweightappformen.weightlossformen` 2.4.37 (XAPK).

The app plays two short cues with a `SoundPool`: `res/raw/cheer.mp3` and
`res/raw/td_countdown.mp3`. They are loaded in the obfuscated class `LTd/v`:

- `cV(Context)` creates the pool and loads `cheer` (`0x7f120010`) and `td_countdown`
  (`0x7f120039`).
- `dV(I)V` reads the stream volume and calls `SoundPool.play(IFFIIF)I`.

The patch fingerprints the `play` call, so it does not depend on the obfuscated name, and replaces
the whole `dV(I)V` body with `return-void`. Both cues are muted.

`res/raw/water.ogg` is not referenced by app code. The music player (`app/media/music`), the
MediaPlayer wrapper (`i5/g`), and the TTS voice are left alone.
