<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- scenarios: SaveRedgifsVideosTests -->

# Save RedGIFs videos

RedGIFs videos save to the device with "Save", as GIFs and Reddit videos do.

- BaconReader only knew Gfycat's videos, so a RedGIFs post's "Save" saved it to the Reddit profile, without asking, and
  the video's menu had no "Save".
- Now "Save" asks "Where do you want to save?": "SAVE TO DEVICE" saves the video, "SAVE TO PROFILE" saves the post to
  the profile as before. The video's menu has "Save" too.
- The video is saved in HD, with its sound, under RedGIFs' own name of it, such as "pinkresponsiblegodwit.mp4".
- When RedGIFs doesn't give the video, nothing is saved and BaconReader says why, such as "This RedGIFs video was
  deleted".

No settings.

**Limits**:
- Needs "Fix Redgifs API", which it turns on: RedGIFs gives the video's address only to apps it lets in.
