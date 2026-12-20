# Stage 105 — Astra as an additional visual identity

The owner wants to keep Cinemana's original icon/name, and add Astra as a
theme-colored suffix rather than replace the original app. No launcher
icon, app label, package, login, branding drawable or sharing changes.

Original 5.3.3 resource layout main_toolbar (res/Uu.xml) contains main_app_bar
and main_nav_toolbar. It is included by independent profile, categories,
home and search root layouts; the native destination callbacks update the title
and logo. HomeLayout intentionally collapses its existing home toolbar.
DetailsBars Stage 95 manages foreground tab visibility; neither is modified.

- Guard the exact native Toolbar.setTitle(CharSequence) method: five registers,
  native title TextView.s, title stored in O after TextView.setText, one return.
  Invoke only a post-title decoration, retaining the original native title
  field, title setter, native label, logo, actions and navigation.
- Strictly match main_nav_toolbar, direct main_app_bar parent, and exact
  native name "Cinemana" or "سينمانا". Add the localized suffix (Astra or
  أسترا) in the display TextView only, using the shared accent and contrast
  policy. Leave the existing Cinemana text neutral, and preserve its typeface
  and size. Never brand search queries, work/category titles or subpages
  (settings, downloads etc.). The visible title converges to the original
  text on navigation away. Home remains hidden if previously hidden.
- Wrap that branded toolbar's background in a full-width capsule with 8dp
  horizontal and 3dp vertical gutters. Temporarily clear the branded bar's
  rectangular parent background; restore saved native backgrounds/padding
  when its title changes. Do not change any visibility, height, layout
  parameters, appbar scroll flags, logo or navigation callbacks. No global
  replacement of app_name, no whole-window scanning. No new dependencies
  or server deployment.
- Theme colors update when the native title is bound again; use the existing
  theme restart flow, not a live global override.
- Device test: account, categories root, search, category detail, downloads,
  settings, home and a retained work details page; Arabic/English, purple,
  gold, AMOLED/light, return/navigation and scrolling. Verify native icon and
  launcher remain original. Local APK anchor and string-policy checks, Java
  parser and script application pass; actual build/device visual checks pending.

Deferred: settings completion, portrait/phone layouts, Android TV and remote
navigation. The owner chose Astra identity first. Launcher icon customization
is only a possible future idea, not a requested change now.
