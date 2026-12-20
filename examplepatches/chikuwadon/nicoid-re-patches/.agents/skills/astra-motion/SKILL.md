---
name: astra-motion
description: Make animation and video with GPT-6.3 Astra and check it frame by frame. Describe the movement, build a static frame first, render, look at the frames and the audio, compare with the reference, fix and repeat. Use for web animation, canvas or WebGL scenes and short videos.
---

# Make motion you have actually checked

## 1. Describe the movement

Say what moves, how far, how fast and in what order.

## 2. Pick the tool

- Motion on a web page: CSS or a small animation library.
- A video built from HTML: the hyperframes plugin.
- A video built in React: the remotion plugin.
- A game, canvas or WebGL scene: the game-studio plugin.

Install them with `/plugins` in Codex.

## 3. Static frame first

hyperframes: place every element where it should be at its most visible moment, and "Write this as static HTML+CSS first. No GSAP yet." Check that frame, then add the motion.

## 4. Render, look, compare, fix

1. Render the key frames (start, middle and end of each move) and a short video.
2. Look at every key frame with `view_image` and compare it with the reference or concept.
3. Codex CLI 0.178 has no direct video input, so extract timestamped frames (for example with ffmpeg) and name the moments to check.
4. Sound. In the API, OpenAI's video understanding docs say Astra can watch a video together with its audio track. Audio over 64 MiB is rejected with an audio_too_large error, so check long audio in parts.
5. Fix one thing, render the same frames again, compare again.

## Don't

- Don't warp or morph an ImageGen image in flat 2D and call it animation.
- Don't use `Math.random()` or `Date.now()` in a rendered video.
- Don't loop forever in a video render.
- Don't animate one property from two timelines.
- Don't trust DOM checks for canvas or WebGL. Look at screenshots.
- Don't treat headless frame timings as real frame rates.
- Don't skip `prefers-reduced-motion` on the web.
- Don't send audio over 64 MiB in one piece.
- Don't call a render done before you looked at its frames and listened to its sound.

## References

- references/design.md: read it when you write the motion prompt or decide how much motion to add.
- references/checking.md: read it when you render and check frames, video or sound, or run a frame test.
- references/sources.md: read it when you need a source link or a plugin license.
