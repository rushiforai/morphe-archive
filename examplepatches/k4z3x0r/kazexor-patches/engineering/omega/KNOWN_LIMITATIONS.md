# KazeXor Omega — Known Limitations & Transparent Boundaries

- **Generated:** `2026-12-15T20:49:30Z`

1. **Server-Enforced Entitlements, Subscriptions & DRM (By Design — Section 22):**
   - KazeXor strictly does not bypass server-side billing, paid subscriptions (Spotify Lossless/server Premium downloads, Netflix/Widevine DRM, Duolingo Super/Max/server Energy, CapCut Pro cloud exports, Tinder Gold/server blurred-likes, Cloudflare WARP+ server keys, Zalo paid zCloud quotas), or TLS certificate pinning.
2. **Clone Package Constraints on Play Integrity / Hardcoded Google Sign-In:**
   - Side-by-side `.x0r` clone builds allow safe non-destructive coexistence alongside stock Play Store apps without root, while features requiring package-bound Android Auto, GmsCore registration, or Meta cross-app IPC work best via standard package builds (paired with our new non-clone Meta Family Coexistence patch where applicable).
3. **Authenticated Deep-Flow Coverage on Physical Device:**
   - Physical device verification on `49d8c506` exercises real stock/continuity upgrades and `.x0r` isolated clones across installation, Android 15 ART `dex2oat -m verify`, process launch, Aurora X0R Settings Hub opening, lifecycle transitions, logcat crash/ANR auditing, and repeatable startup/memory/frame benchmarks without injecting synthetic credentials or modifying private user messages/accounts.
4. **External Publication Deferred Per Section 41:**
   - All changes, tests, `.mpp` bundle builds, and 26 deliverables are verified locally on `dev`; remote `git push`, PR creation, and GitHub Release publication remain strictly deferred to explicit owner authorization.
