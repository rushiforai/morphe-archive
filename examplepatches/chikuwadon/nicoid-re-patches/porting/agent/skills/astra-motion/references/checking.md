# Check renders, frames and sound

## Repeatable renders

Rules from hyperframes that keep renders repeatable:
- No `Math.random()` or `Date.now()`. The same input must give the same frames.
- No infinite repeat (`repeat: -1`) in a rendered video.
- Never animate the same property from two timelines.

## 4. Render, look, compare, fix

- game-studio, game-playtest: "When the game is canvas or WebGL heavy, screenshots are mandatory because DOM assertions alone miss visual regressions."
- Astra guide: "Astra works agentically to inspect different parts of a video file at varying frame rates." That works through the API. Codex CLI 0.178 has no direct video input, so extract timestamped frames (for example with ffmpeg) and name the moments to check.
- Fix one thing, render the same frames again, compare again. Afterlight: "Then ask it to save the view and repeat the same movement after the fix."

Paste this at the end of a motion task:

```text
Render the key frames of each move and a short video. Look at each frame with view_image and compare it with the reference. Then extract timestamped frames around each move with ffmpeg, check them in order and list every jump, overlap or gap with its timestamp. Fix them, render the same frames again and compare.
```

## 5. Frame tests, Afterlight style

- Compare frames "with motion and grain turned off", so the same frame renders the same way every time.
- Headless frame timings "aren't hardware frame-rate benchmarks".
- "Browser playtesting still matters for shader compilation, GPU uploads, motion, and how the transition actually feels."

```text
Turn off motion and grain. Render frame 120 before and after your change and compare the two images. Then turn motion back on and play the scene in the browser to check how the transition feels.
```
