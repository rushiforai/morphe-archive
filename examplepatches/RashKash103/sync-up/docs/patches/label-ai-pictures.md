---
patch: Label AI pictures
capture:
  ai-label:
    # A picture made with an image generator: the stand-in for OpenAI's check answers that
    # every picture carries its watermark, and a real photographer's photo must never be shown
    # labeled as AI.
    settings: {sync_up_ai_check: never, sync_up_ai_online: openai, sync_up_ai_online_when: every}
    files: {sync_up_ai_keys: {sync_up_ai_openai_key: sample-key}}
    open: https://www.reddit.com/r/SampleClips/comments/smp024/_/
    then: ["sleep 2", "input tap 624 600", "sleep 6"]
    crop: [0, 0, 1, 0.75]
    wait: 6
pictures:
  - {shot: ai-label.webp, caption: "The label over a picture in the viewer, here from OpenAI's online check"}
settings:
  - key: sync_up_ai_check
    where: Settings > Media > AI pictures
  - key: sync_up_ai_online
    where: Settings > Media > AI pictures
  - key: sync_up_ai_online_when
    where: Settings > Media > AI pictures
  - key: sync_up_ai_openai_key
    where: Settings > Media > AI pictures
  - key: sync_up_ai_google_account
    where: Settings > Media > AI pictures
notes:
  sync_up_ai_check: >-
    A phone that takes longer than five seconds over a test picture before its first
    check is
    moved to *Only when I ask*.
  sync_up_ai_online_when: >-
    Choosing *Every picture I open* warns first that every picture is uploaded and uses your
    quota. Shown once a service is chosen.
  sync_up_ai_openai_key: Kept out of backups. Shown once OpenAI is chosen.
  sync_up_ai_google_account: >-
    A service account's JSON key, for a project Google has allowed onto Verify AI. Kept out of
    backups. Shown once Google is chosen.
---

Shows *Likely AI Generated* over a picture in the viewer that carries the hidden pattern
Google's or OpenAI's image tools leave. The check runs on the phone; nothing is uploaded unless
you choose an online service.

## What it changes

- **A label over the picture.** A sparkle, *Likely AI Generated*, and an ⓘ. Tapping it says
  which company's tools left the pattern, and that a picture without a label isn't shown to be
  real.
- **A row in the picture's ⋮ panel**, always there, saying where the picture stands and offering
  the next step:
    - *Check if AI generated*, where it hasn't been checked yet.
    - *No AI pattern found · Look harder*, which searches for the pattern at thousands of sizes
      and finds it in screenshots and resized or cropped pictures. It takes a minute or more,
      so it only runs when tapped, with its progress shown.
- **Only the picture on the screen is checked, one at a time.** An album's other pages wait
  until they're swiped to, and a check still running when something else is opened is given up.
- **It waits a second, and does less by itself.** A picture is only checked automatically once
  it has been on the screen for a second, and only as a whole. Tapping *Check if AI generated*
  or *Look harder* also checks pieces of it, for a picture cut out of a larger one. That is more
  than half the work, and never found anything the whole picture hadn't in testing.
- **Slow phones are asked first.** Before the first automatic check, a built-in test picture is
  timed once. A phone that takes longer than five seconds is set to *Only when I ask*.
- **Online services, on your own account.** OpenAI's content provenance check finds OpenAI's
  SynthID watermark and content credentials. Google Cloud's Verify AI (untested) rates how likely
  a picture is to be AI. When one is chosen, the panel gets a second row to ask it.

<!-- settings -->

## Limits

- **Only Google's and OpenAI's tools leave the pattern.** Midjourney, Stable Diffusion, Flux,
  and other tools leave none, so their pictures are never labeled.
- **A screenshot or a crop usually loses it**, unless *Look harder* finds it.
- **Checked against Reddit's own files:** 53 of r/aiArt's 100 top pictures of a month were
  labeled, and 1 of 100 photography posts, a square news picture at exactly the size ChatGPT
  makes them.
- The on-phone check is a Java port of Rinne414's open-source
  [SynthID-detector](https://github.com/Rinne414/SynthID-detector), and gives the same results
  to two decimal places.
