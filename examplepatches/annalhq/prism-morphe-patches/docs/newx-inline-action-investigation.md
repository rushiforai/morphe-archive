# NewX inline action investigation

## Fixture and validation

This report describes the stock NewX `12.53.0-prod.01` arm64 split archive (`com.twitter.android`, version code `312530001`). Its manifest declares minimum API 32 and target API 36. APK signature verification passed for the base APK and all three splits. Android SDK tools confirmed the manifest and resource data. JADX and dexlib2 were used to inspect the callback and DEX.

Base APK SHA-256: `87068a1e7c0157a9ce4f3451e989d41db7d2f47e9759c832d9a52f4a2e018d5b`.

The descriptors below identify methods in this build. See the compatibility matrix for patch application results and remaining device checks. [Compatibility](../COMPATIBILITY.md)

## How the inline slot works

The Compose action row gets its ordinary entries from `com.x.inlineactionbar.k1.c(Composer, int)`. The presenter reads the canonical post's action collection, accumulates `InlineActionEntry` objects (`com.x.models.n4` in this build), and converts the result to an immutable list. The `android_grok_replaces_view_count_enabled` branch can remove `ViewCount` before that conversion.

Grok reaches the row separately. `com.x.urt.items.post.u6.s(...)` computes `showsAskGrokInActionBar` using the replacement flag, the result of the post eligibility check, and conditions involving dislike actions and post state. Eligibility in `com.x.urt.items.post.u.J(...)` also checks `grok_android_analyze_timelines_enabled`. `com.x.urt.items.post.u.d(...)` supplies a dedicated content lambda to `com.x.inlineactionbar.y.d(...)` when the state flag is set. Its other branch can render Ask Grok outside the action row. The Prism replacement uses the native inline slot and inherits its eligibility rules.

Within the inline branch, a synthetic `Function4` calls `com.x.urt.items.post.u.b(...)` with the post state and a `com.x.urt.items.notification.d0` icon lambda. `u.b` passes the icon lambda and click handlers to `com.x.urt.items.post.grok.g.b(...)`. That shared composable handles pointer input, click semantics, and the long-press action menu.

## Icon, semantics, and click dispatch

| Concern | Observed in the fixture |
| --- | --- |
| Drawable | The inline arm of `d0.invoke(Object, Object, Object)` reads the icon object initialized from `drawable/ic_vector_grok_icon`. The same object is used elsewhere, including media and translation UI. |
| Geometry and tint | The drawable has 24 dp intrinsic dimensions and a 24 × 24 viewport. Its two paths use solid fills without a `strokeWidth` attribute. `drawable/ic_vector_bookmark_stroke` also uses a 24 dp, 24 × 24 vector with a filled path. The inline lambda gets its actual size and padding from the row, and passes a Compose theme color to the icon renderer. Effective touch size is unmeasured. |
| Accessibility and long press | The inline icon reads `string/post_option_ask_grok` (“Explain this post with Grok”). The shared composable passes `string/ask_grok_menu_action` (“Analyze with Grok”) as the long-click label and takes a list that can show Explain, Summarize, and related actions. A separate visual tooltip remains unverified. |
| Tap | `u.b(...)` constructs the `Function0` `com.x.urt.items.post.d2` with selector `1`. Only that arm emits the singleton event whose `toString()` returns `DidClickAskGrok`. The presenter event consumer logs a Grok analysis click and launches a coroutine that reaches `com.x.urt.items.post.u6.T(...)`, which builds a permalink and navigates to Grok. |
| Post context | The captured `AvailablePost` state has distinct `postId`, `author`, and `eventSink` fields. The Grok navigation path separately shows the contextual post author handle and typed post ID combined as `https://x.com/{handle}/status/{id}`. Quote and repost behavior remains unverified on-device. |

## Patch hooks

- **Replace Grok.** The patch resolves the native drawable and label by resource name and validates their flow into the inline renderer. It substitutes the Prism icon and labels locally and binds tap and long press to the matching post. The shared button retains its native modifier and theme tint. With replacement disabled in Piko Settings, the icon, label, gestures, and callback follow the native path.
- **Dedicated inline action.** The patch adds a separate Compose child on supported main post rows that use the packed layout. Native actions receive space first. Prism is admitted only when the layout can fit its minimum 48 dp target and the required gaps.
- **Share sheet.** The patch adds a row through the native action factory and binds it to the post presenter. Capture uses the canonical post URL before any Piko sharing-domain rewrite.
- **Overflow menu.** The inspected option model exposes a list and event sink. A future implementation would need to coordinate list insertion with Piko’s post menu customization and verify which post owns the action.

The patch fingerprints use method signatures, resource references, and verified register flows. Missing or ambiguous matches fail patching with a targeted error.
