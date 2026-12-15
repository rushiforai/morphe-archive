# Boost 1.14.x checks

The isolated identity supports 1.14.2, 1.14.3, 1.14.4 and 1.14.5. Build with
`CATPPUCCIN_BOOST_TEST=1` and apply **Boost isolated test identity** alongside
**Catppuccin theme**. Use original APKs; 1.14.3 was checked with Patcheddit
2.1.0-dev.5. The test app has separate storage and account registration.

`LinkProbe` is included only in test builds. Launch it through ADB:

```sh
adb shell am start -n com.rubenmayayo.reddit.catppuccin.test/app.morphe.extension.boost.LinkProbe
adb shell am force-stop com.rubenmayayo.reddit.catppuccin.test
adb shell am start -n com.rubenmayayo.reddit.catppuccin.test/app.morphe.extension.boost.LinkProbe --ez check-persistence true
adb logcat -d -s CatppuccinLinkProbe:I
```

The probe selects Macchiato in the test app and checks blue unvisited links,
grey visited links, rebinding, spoiler preservation, and persistence across
process restarts. Pass `--ei theme 17` to repeat in Latte. Also open the actual
feed, a comment thread, and the image viewer: successful patching and DEX
compilation alone do not prove every hooked class can load.

For 1.14.3, ThemeUtils moved from `k83` to `n83`, the drawer from `xj0` to
`uj0`, DownloadMediaActivity from `di0` to `ai0`, and Utils from `jk3` to
`kk3`. The text-panel helper moved from `M(Context, View)` to `O(Context,
View)`; verify its full signature before injecting. Account-pattern loading
uses `ha1` instead of `ia1`. Upstream canonical bindings are bundled in the
Patcheddit MPP at `boost/bindings.json`.


Boost 1.14.4 uses ThemeUtils `w83`, preferences `xs2`, drawer `xj0`,
DownloadMediaActivity `di0`, MediaBaseActivity `lq1`, and Utils `al3`.
Its text-panel helper is `Q(Context, View)`, account-pattern loader is `ma1`,
and author badge fields are `X/W/Y/Z/a0` for me/OP/friend/mod/admin.
Check combined patching with Patcheddit 2.5.1 stable and 2.6.0-dev.4.

Boost 1.14.5 uses ThemeUtils `h83`, preferences `ms2`, drawer `ij0`,
DownloadMediaActivity `rh0`, MediaBaseActivity `aq1`, and Utils `gk3`.
LinkClickedListener moved from `customviews/c` to `customviews/d`, the
account-pattern loader is `da1`, the text-panel helper is still `Q(Context,
View)`, and author badge fields are back to `Y/X/Z/a0/b0`.

Patcheddit 2.7.0-dev.1 wraps `CommentViewHolder.w` and moves its body to
`morpheOriginal_w_N`, so badge hooks cover every method with the bind
signature and require exactly five. Its verifier resolves injected helpers
through `methods`, not `directMethods`; register smali helpers in both. After
a combined patch, diff the `BoostTheme;->` call sites against a
Catppuccin-only patch of the same APK: the two lists should match.
