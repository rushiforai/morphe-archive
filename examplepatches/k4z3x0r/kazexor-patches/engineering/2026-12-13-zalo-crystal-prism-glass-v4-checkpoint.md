# 2026-12-13 Zalo Crystal Prism Glass v4 Optical Polish Checkpoint

## Summary of Next-Gen Optical Upgrades
1. **Per-Pixel Adaptive Luminance Tint (`PrismOpticsRenderer.java`):**
   - Enhanced `KAZEXOR_PRISM_AGSL` (Vulkan/Adreno 830 ascending-`smoothstep` safe) to adapt glass tint alpha per pixel from live backdrop luminance (`luma`):
     - Dark glass stays crystal-clear over AMOLED/dark backgrounds (`+0.00`) and smoothly veils glaring bright photos (`+0.24` obsidian smoke, capped at `0.72`) so white icons/text stay legible.
     - Light glass stays crystal-clear over bright feeds (`+0.00`) and softly frosts over deep dark photos (`+0.22`, capped at `0.76`) so dark icons/text remain crisp.
   - Added pure JVM mirror `PrismOpticsRenderer.computeAdaptiveTintAlpha(...)`.
2. **Scroll-Linked Specular Rim Sheen (`LiquidGlassView.java` + `LiquidGlassNav.java`):**
   - Added `LiquidGlassView.computeKeyLightVector(float sheenShift)` and `nudgeSpecularSheen(float normalizedDelta)` to smoothly sweep the crystal bevel key-light around the resting 30-degree diagonal during scroll, then glide back to rest (`cachedFingerprint` hit = zero GPU RenderEffect rebuilds when stationary).
   - Wired an additive, rate-limited (`>= 24ms`) `ViewTreeObserver.OnScrollChangedListener` in `LiquidGlassNav.Screen.attachScrollSpecularSheen(...)` so Zalo's own scroll listeners are never overwritten.
3. **Full-Bleed Timeline Sub-Tab Glass Capsule (`LiquidGlassNav.java`):**
   - Added `LiquidGlassNav.Screen.ensureTimelineTabGlassCapsule(...)` to wrap Timeline's `Nhật ký / Zalo Video` header strip (`TimelineTabsHeaderContainerLayout` / `tab_header_container`) in a translucent, non-blocking `LiquidGlassView` capsule (`TAG_TIMELINE_GLASS`) synced with `registerHeader(...)` in Full-Bleed mode.

## Verification
- `:extensions:zalo:testDebugUnitTest` (including new `ZaloPrismGlassTest` luminance & key-light vector tests): **PASS**
- `:patches:test`: **PASS**
- `:patches:checkAndroidApi` (AnimalSniffer API 26): **PASS**
- `scripts/provenance_attribution_gate.py --strict`: **PASS** (`sources=1141 modified_by=0 patches=404 errors=0 warnings=0`)
- `scripts/bytecode_safety_gate.py --strict`: **PASS** (`files=520 HIGH=0 MEDIUM=0 LOW=0 GUARDED=15`)
- `scripts/portfolio_quality_gate.py --root . --strict-warnings`: **PASS** (`blockers=0 warnings=0`)
- Visual real-device inspection on Zalo `26.12.01`: **REAL_DEVICE_TEST_REQUIRED** (via next `dev` pre-release).
