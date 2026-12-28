# Rambler Bangla — Product Surface Design Contract

## Product Positioning

Rambler Bangla is voice-first Bangla typing for Gboard: private by default, on-device, and built for everyday Bangla and Banglish typing. Public product surfaces (README, GitHub Pages, store copy) lead with what the user can do, then offer technical detail on a secondary, collapsible layer for developers and maintainers.

## Material & Colour

- **Material:** matte ink on deep navy — flat, high-contrast surfaces with 1px hairline rules. No glossy plastic cards, no neon glow blobs, no decorative mesh backgrounds.
- **Ramp colours:** Deep Navy `#071222`, Ink `#040B16`, Surface `#0E223D`, Text `#F2F6FC`, Muted `#AFC5DF`.
- **Functional accent:** Marigold Amber `#F6B13E` (≤10% of any viewport). Success/positive state may use `#8BE3A8` sparingly.
- **Typography:** system sans with `Noto Sans Bengali` fallback. No external webfonts. One display treatment on the hero headline; no gradient text fills.

## Layout & Motion

- Product story first: hero claim + product visual + one primary CTA, then install, modes, features, privacy, FAQ.
- Keep calm whitespace and hairline dividers. Use asymmetric or split layouts where they clarify a concept; avoid generic centered three-card templates.
- Motion is CSS-only, subtle, eased, and fully disabled under `prefers-reduced-motion`. No auto-playing video, no externally loaded scripts, no cookies, no trackers.
- Interactive demos must work offline and without JavaScript.

## Copy Rules

- Lead with user outcomes: speak naturally, stay private, type comfortably.
- Keep exact compatibility and trust facts visible: Gboard 18.5.4, arm64-v8a, Android 15 verified, GPL-3.0, SHA-256 verified updates.
- Do not claim unavailable distribution channels. Install paths listed publicly must be live.
- Keep engine acronyms, benchmark numbers, class/method names, and internal architecture in a collapsible “For developers & maintainers” / “Under the hood” layer.
- A single proof metric may appear inside an interactive demo note when it supports the benefit; do not turn the hero or feature grid into a benchmark table.
- Always keep the legal note: independent project, not affiliated with Google LLC, Microsoft SwiftKey, or Morphe.

## References Consulted

- **Awesmos** — product-first hero with an immediately visible product visual, strong primary CTA, and scannable feature/FAQ sections; adapted the hierarchy, not the code.
- **OrbUI** — dark matte surfaces, one functional accent, voice/orb states shown as product proof, and a compact browsable FAQ; adapted the restraint and voice-state clarity, not the components.
- **Rambler Bangla brand assets** — existing icon, marigold underline, deep-navy/cyan/amber visual language, and product mockups. Maintained continuity rather than replacing the identity.

## Verification

- GitHub Pages must pass the repository's homepage contract tests: zero `<script>` tags, zero external assets, WCAG AA token contrast, semantic landmarks, skip link, local assets, and current version consistency.
- Mobile layout must avoid horizontal overflow at normal and 200% text zoom, all images must have alt text, and all `target="_blank"` links must include `rel="noopener noreferrer"`.
- Product banner and site copy must show the current release version everywhere: title, primary CTA, demo title, and footer.
