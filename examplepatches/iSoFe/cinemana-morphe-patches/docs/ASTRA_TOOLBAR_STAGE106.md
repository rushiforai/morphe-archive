# Stage 106 — match the Astra toolbar to the account cards

The owner's v1.59.0 device screenshot confirms the localized Astra suffix and
accent, but shows a rectangular edge-to-edge background. Stage 105's transparent
inset may blend with another native surface; the screenshot does not establish
which layer caused it.

- Keep the existing guarded native setTitle hook, exact main_toolbar scope,
  raw title, title span, logo, native height, scroll flags, visibility and navigation.
- Draw an explicit page-colored gutter under a rounded panel. Match the Stage 69
  profile card: 16dp horizontal inset, 18dp base radius scaled by the existing
  Radius preference, 3dp vertical inset. Use the same panel/theme policy and
  page background; preserve AMOLED black and native original background fallback.
- Keep native logo/text within the card via symmetric 16dp additional horizontal
  padding; preserve vertical padding and original height. Clear native background
  tints on only the two branded views while styled; restore native backgrounds,
  padding and tint when the title changes. No timer, new hook, resource edit,
  global recolor, visibility override or theme-engine change.
- Source scope: AstraIdentity105.java and documentation only; no changes to
  Stage 104 downloads, player, artwork, settings, server or release workflow.

Device verification pending: compare account toolbar edges to the profile card
in AMOLED/purple and light; test another accent, Arabic/English, nondefault radius,
search and categories, native child titles, hidden Home toolbar, scroll and retained
details tabs (Stage 95). Check name/logo and launcher unchanged. Local validation
does not establish Android visual behavior.

Local checks: compiled the actual updated extension against minimal Android
view/drawing stubs; 24 combinations of language, radius, original/custom
identity and light/dark page passed geometry, suffix/span, repeated binding,
padding/tint/background restoration, hidden state and wrong-ID guards.
This is not a full Android build or screenshot from the physical device.
