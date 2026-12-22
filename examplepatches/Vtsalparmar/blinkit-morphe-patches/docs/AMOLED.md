# AMOLED dark mode — dual-app candidate

Scope: regular Blinkit (APKM) and Blinkit Lit (APK), version 18.45.1, ARM64 build
280180451. This candidate is based on the tracking/cart test branch, not the stable
release; it does not change tracking, cart arithmetic, analytics or order history functionality.

## Appearance
Enable the separately selectable patch (selected by default), then turn on
**Profile → Patches Settings → Appearance → AMOLED dark mode**. The runtime switch
defaults off and is latched for the process at startup. Fully close/force-stop and
reopen the app after changing it. The app's existing Dark or System Default theme
still decides the effective appearance. Light mode must remain unmodified.
Turning off AMOLED and reopening restores the normal stock dark appearance.

| Semantic role | AMOLED |
| --- | --- |
| Primary/secondary/tertiary/quaternary/quinary page backgrounds | #000000 |
| Standard surfaces and inset cards | #101010 |
| Secondary/elevated surfaces | #181818 |
| Tertiary surfaces | #202020 |

Native theme attributes have matching names and IDs in both original builds; the
night resource tables resolve the main background roles to slate 900 and standard
surfaces to slate 800/700/600. The native semantic resolver is hooked after the
stock color result, only for opaque dark neutral colors and allowlisted IDs.
Compose uses a separate verified semantic-token resolver, with full paths and
compact aliases. The hook passes through non-token colors, unknown roles,
explicit-opacity specs and non-dark contexts. Both namespaces gate on the
actual corresponding theme enum, never global RGB replacement. The preference
loads before the app starts building theme palettes. Custom Patches Settings and
Insights use the same black/neutral surfaces; their original accent colors remain.

Product photos, offers, text, inverse colors, disabled states, buttons, cart glow,
map artwork and navigation gestures are outside the remapping scope. Direct
hard-coded or XML-only backgrounds and custom server layouts that bypass these
resolvers may still use stock shades; deliberately do not globally invert or
retint them. The first device pass should locate any such remaining surfaces
before expanding scope. The refinement targets only native header background vertical gradients and the floating bottom navigation base paint. Dark gold home gradients end in black; other headers retain their artwork and colored stops, with only a dark neutral final stop changed to black. The separate selected-tab paint is preserved. App vibrations are gated at the verified direct View/Vibrator callsites as well as the stock haptic helper; OS notification and keyboard vibration are intentionally unaffected. The authenticated embedded Order History root additionally maps exact stock slate backgrounds to the existing neutral surfaces, including native search and rating panels and order cards. The pass observes only the marked root on layout/scroll, skips images, stateful fills, gradient stops and masks, and leaves other screens and business data alone. The address picker additionally uses the same scoped pass, installed only for SearchAddressBottomSheet, with its named corner_round_bg canvas mapped to pure black. Other sheet backgrounds, address data and location logic are unchanged. The system status area is not recolored globally. Pure Compose or custom-drawn surfaces may need a separate device-confirmed follow-up. The APK contract checks are structural, not a claim that
all screens have been visually tested.

## Verification
- Exact hook signatures, original instructions/register counts, appearance enum
  fields, Compose spec/opacity fields, boxed color constructor, and startup
  insertion point against both original DEX sets.
- Java tests exercise enabled/disabled, dark/light, transparent and chromatic
  stock colors, excluded roles, full/compact aliases and Compose packed color.
- Candidate CI runs existing cart/map/history tests and applies all 17 Lit patches
  using default selection to the pinned input APK. Regular APKM on-device patch
  application and visual verification are separate tests.

### Device matrix (both apps)
1. Default switch OFF; compare stock Dark, Light and System Default.
2. Enable AMOLED and force-stop/reopen. Dark home, categories, search results,
   product details, cart, checkout, order history, profile, settings, Insights,
   bottom sheets and dialogs. Confirm black page backgrounds, dark cards, legible
   text, unchanged offers, images, checkout and cart totals.
3. Open address picker/map and live tracking. Confirm native gestures, tiles,
   ETA, tracking and delivery controls still work.
4. With AMOLED saved ON, choose Light and then System Default in both light and
   dark environments. Confirm the correct theme and that the patch switch remains
   saved. Reopen if stock theme change requires a restart.
5. Turn AMOLED off and reopen. Confirm normal stock dark gray colors return.
6. Fresh install, upgrade from previous candidate and restart with previously
   saved settings; check no startup, verifier or binder errors.
