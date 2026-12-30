---
patch: Haptic feedback (Experimental)
settings:
  - key: sync_up_haptics
    where: Settings > General
  - screen: Haptic feedback
    where: Settings > General > Advanced haptics
notes:
  sync_up_haptics: >-
    With it off, Sync's own swipe buzz and the navigation pill's plain tap are left as they were.
    *Advanced haptics* beside it opens a switch for each thing that can be felt.
capture:
  haptics-page:
    open: "sync-settings://8500-sync_up_haptics_votes"
    settings: {sync_up_haptics: true}
    wait: 5
screens:
  sync_up_haptics:
    - {shot: haptics-page.webp, caption: "Advanced haptics: a switch for each thing that can be felt"}
---

Light, shaped taps for the things a finger does in Sync, following Google's haptics guidance.
The patch is applied by default, and the haptics are off until turned on under *Settings >
General*.

## What it changes

### How it feels

- **Shaped like what it goes with.** From Android 11, each is built out of Android's haptic
  primitives: turning something on, voting it up, and opening it rise, and their opposites fall
  and land.
- **On nearly every phone.** A phone with the rising and falling primitives plays them. One with
  only clicks and ticks, which is nearly every phone, plays the same shape as a run of taps
  growing or fading. Before Android 11, each is Android's own tap for the action.
- **A smooth glide from Android 16**, on a phone whose motor can play envelopes, for a drag that
  closes a screen.
- **Android's Touch feedback setting is followed** either way, and each thing below can be turned
  off on its own.

### What is felt

- **Buttons and actions.** Voting rises, falls, or taps off. Saving, joining, and leaving a
  subreddit tap on or off. Sending a comment, an edit, a post, or a message lifts and lands, or
  knocks twice if Reddit refused it. Flipping a settings switch, copying, and picking a color are
  felt too, and a message saying something went wrong knocks twice.
- **Gestures.** Pull to refresh snaps as it passes the point of refreshing, falls if pulled back,
  and spins as it starts. Swiping to an action snaps in place of Sync's 10 ms buzz. Folding and
  unfolding a thread is a zip drawn shut or open. Dragging a picture out lifts.
- **Opening and closing.** Opening a post lifts a page into view, opening media is one short pop,
  and a menu or sheet starts low, rises, and catches as it comes to rest. Dragging a post or a
  picture away glides with the finger, firmer the faster and further it goes. The back gesture
  glides, then snaps if it closes or goes slack if it is let back.
- **Moving around.** Scrolling ticks softly for each post or comment passed, more firmly going
  back up. Turning a page in an album and tapping the bottom bar are two taps, light then firm one
  way and firm then light the other. The navigation pill feels each button as what it does, with
  a refusal where there is nowhere further to go.
- **Video.** The play, pause, volume, and speed buttons start, stop, tap, or step. Seeking by the
  position bar or by dragging sideways notches every fortieth of the video or every second, and
  changing the volume by dragging clicks at each step.

<!-- settings -->

## Limits

- **Experimental.** The shapes are still being tuned.
- **Smooth glides need a capable motor.** A phone that cannot play smooth haptics, as Samsung's
  cannot, feels detents instead: a flick is a quick run of clicks, and a slow drag spreads out
  heavier thuds. Without the glide, the back gesture is a stretch of ticks, closer and stronger
  the further it is pulled.
