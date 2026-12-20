# Stage 97 — refined episode and Continue watching cards

Target: Stage 96, Cinemana 5.3.3. The changes are limited to the existing
landscape UI and a local preference; preserve the native API sections.

- Keep like/dislike counts on one line with a wider shared capsule and fitted text.
- Horizontal episode cards have a theme-aware fine outline, rounded inset image,
  a compact separate metadata row and original DownloadButton with a round surround.
  Keep the native selection and show-all interactions. Style the existing show-all
  button with a visible themed background; do not add another click handler.
- Landscape home banner: image height 72% (previously 64%), later fade, narrower
  side shade; existing 74% banner height, portrait layout and controls stay.
- Continue watching keeps the Stage 83 account-scoped source and native watch
  navigation. Responsive compact 16:9 cards, separate panel, inner picture,
  progress line, title, precise episode/remaining time and anchored options.
  Card size is configurable in Appearance / Interface sizes and layout
  (80, 90, 100, 110, 125%; default 100%). Existing restart feedback applies.
- Read only previously matched local metadata for the exact still or backdrop,
  respect the existing artwork toggles and image cache. If metadata is absent,
  display the original native poster uncropped. No new TMDb search, API or
  external D1 requests, worker deployment, matching rule or image-quality changes.
  The existing CDN may supply an image if its bytes are not cached; the shelf
  limits work to visible cards on one bounded background queue.
- Menu: details, download, remove. Remove only the local shelf entry, not
  native Room history or any file. Undo offered for 7 seconds; later genuine
  playback (position difference >=3 s or a different episode) restores entry.
  A new account without partial playback has no empty shelf.
- Download opens native details. Only invoke the original exact visible idle
  DownloadButton if the owner, tab, details item, ID and queue state agree.
  Otherwise the user uses the original download button in details. No transfer
  implementation or quality choice is added.

Local checks: 70 Java syntax parses; JVM policy checks for 1055 card sizes,
removal/replay threshold, card shape with Android stubs, original Stage 83
partial/completion/group/next-episode policy. These do not verify Android
compilation or rendering. Existing CI must build; test on tablet: AMOLED and
light colors; gold/purple; like count 1755; view all; scroll seasons and
download episode; native skip/seek/resume; home five size choices and
three-dot menu, undo, account switch, empty history; still/backdrop/native
poster fallback; download menu with idle, queued, completed and offscreen
episodes; retained tabs; no black diagnostic overlay. Existing server and
build configuration are untouched.
