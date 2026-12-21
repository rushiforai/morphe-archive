# Patches

> Generated from `patches-list.json` — **v1.1.0-dev.26** (`dev`) · **10 patches** across **2 apps** · back to [README](README.md)

---

## Bare Browser (org.barebrowser)

| Patch | Details |
|---|---|
| **Fix Bare menu bottom bar backdrop** | Restores a solid backdrop behind the bottom address bar while the Bare menu is open. |
| **Fix immersive status bar layout glitches** | Prevents display cutout resets in the Tab Switcher and on background resume, and extends the 3-dot menu dim backdrop into the cutout area. |
| **Hide status bar by default** | Enables Bare Browser's built-in immersive status bar mode on launch. |
| **Redesign address bar** | Styles the address bar as a shorter, circular frosted pill with border, hides the website icon, displays the page title instead of the URL, and centers the text. |
| **Remove bottom address bar block** | Removes the solid bottom address bar backdrop and disables Java/C++ bottom viewport clipping so webpages render edge-to-edge. |
| **Swipe to hide bottom address bar** | Hides the bottom address bar on an upward finger swipe and restores it on a downward swipe across all pages, including unscrollable pages and nested scrollers. |

---

## QuickDic (de.reimardoeffinger.quickdic)

| Patch | Details |
|---|---|
| **Enable immersive mode** | Hides the status and navigation bars across all QuickDic screens using sticky immersive mode. |

---

## Universal

| Patch | Details |
|---|---|
| **Change app icon** | Changes the Android launcher icon using a custom PNG image.<br><sub>Options: Custom app icon</sub> |
| **Change app name** | Changes the app name shown by Android launchers. Set the desired name in the patch options.<br><sub>Options: App name</sub> |
| **Remove internet permission** | Removes internet access from apps that can still work offline. |
