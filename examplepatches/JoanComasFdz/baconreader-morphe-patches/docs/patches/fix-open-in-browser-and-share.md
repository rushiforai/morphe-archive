<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- scenarios: FixOpenInBrowserAndShareTests -->

# Fix Open in Browser and Share

"Open in Browser" and "Share" in BaconReader's browser use the page it shows, not the one it opened first.

- After you follow a link inside BaconReader's browser, "Open in Browser" opens the page you're on: a YouTube video
  opens in the YouTube app, any other page where Android sends it.
- A Reddit page opened that way goes to your browser. BaconReader would open it in its own browser again when Reddit
  links are set to open in it.
- "Share" shares the address of the page you're on, with the page's title as the subject instead of the post's title.
- On the page the browser opened first, such as a post's link, both work as before: they open or share the post's
  link.

No settings.
