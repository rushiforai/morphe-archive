# Gmail X0R (`com.google.android.gm`)

Gmail X0R is the 49th first-class application in the KazeXor Patches portfolio (GitHub Issue #33), engineered 100% Non-Root with live-toggleable Aurora X0R controls, 200+ offline Patch Settings languages, RTL layout mirroring, and redacted Support & Diagnostics Center integration.

## Security & Policy Boundary
- **100% Non-Root**: zero `su`, Magisk, KernelSU, LSPosed, Xposed, or privileged helpers.
- **Strictly Preserves Platform Integrity & Phishing Defenses**:
  - Play Protect / device certification bypasses (e.g., upstream `Skip Play Protect screen`) are **explicitly excluded**.
  - Suspicious-link phishing warnings (`safeRedirectReason=`) are always preserved by `Strip link trackers` and `External link safety guard`.
  - Critical storage-full alerts remain intact; only dismissible storage/AI Pro upsell banners are hidden.
  - Biometric & PIN app lock settings are excluded from JSON export and cannot be disabled by forged imports.

## Included Patches (19 Patches / 20 Live Features)
1. **Gmail X0R Settings Menu & Aurora Hub** — Native `HubPreferenceActivity` settings entry, top-right account avatar long-press hook, dynamic launcher shortcut, and `zaxor-gmail://settings` deep link.
2. **Hide ads** — Live-toggleable removal of sponsored promotional mail across Primary, Promotions, and Social tabs.
3. **Remove telemetry** — Deregisters Clearcut/Primes/Surveys Phenotype metadata, disables Cronet telemetry, strips AD_ID permissions, routes survey/promo hosts to `.invalid`, and live-toggles link-click logging & GrowthKit.
4. **Block remote images** — Live-toggleably defaults external images to *Ask before displaying* to block silent tracking pixels.
5. **Strip link trackers** — Live-toggleably unwraps `google.com/url` redirects and removes `utm_*`/`fbclid`/`gclid` trackers while preserving `safeRedirectReason=` phishing warnings.
6. **Turn off Smart Compose** — Live-toggleably disables cloud Smart Compose and Smart Reply draft transmission.
7. **External link safety guard** *(Original X0R)* — Opt-in destination preview dialog showing the cleaned host before opening external `http(s)` links.
8. **Hide AI** — Live-toggleably hides Gemini sidekick, Help me write, Polish, AI summaries, AI inbox, and Meet Gemini buttons while keeping scheduling/calendar detection.
9. **Hide upsells** — Live-toggleably hides dismissible storage nags, Google One storage cards, Gemini AI Pro promos, and Workspace offers.
10. **Hide bottom Meet & Chat tabs** *(Original X0R)* — Live-toggleably hides the bottom Chat/Spaces/Meet bar for a distraction-free Mail-only inbox.
11. **Black theme** — Pure `#000000` AMOLED Material 3 dark backgrounds and WebView `conv.css`/`compose.css` dark stylesheets.
12. **Extra compact list** — Tightens inbox row spacing with optional live-toggleable square sender avatars.
13. **Mark as read in notifications** — Live-toggleable native *Mark as read* notification action for Exchange, IMAP, and POP3 accounts.
14. **Account switcher visibility** — Locally hides selected accounts from Gmail's switcher menu using SHA-256 hashes without removing accounts or stopping mail sync.
15. **Add microG-RE support** — Side-by-side MicroG-RE packaging, push routing, and periodic background sync without Play Protect bypasses.
16. **Change app name** — Custom launcher label without touching localized in-app strings.
17. **Privacy recents shield** *(Original X0R)* — Live-toggleable `FLAG_SECURE` recents/screenshot privacy guard.
18. **Biometric & PIN app lock** *(Original X0R)* — Local device credential/biometric lock with configurable grace period.
19. **Display comfort & Floating X0R pill** *(Original X0R)* — Warm OLED eye-comfort dimmer, Keep Screen Awake, max refresh rate preference, draggable non-blocking floating pill, and redacted CrashGuard Safe Mode.

## Open-Source Attribution (GPL-3.0)
- `bearinmindcat/morphe-patches` (GPL-3.0)
- `Mlkem/Morphe` (GPL-3.0)
