# 🎨 Moto Icon Pack Patches

Use icon packs from the Play Store with **Motorola's stock launcher** (Moto App Launcher, `com.motorola.launcher3`).

Moto Launcher has its own icon pack picker, but it only accepts packs built in a Motorola-specific way, so
almost every pack on the Play Store is either missing from the picker or does nothing when you apply it.
This repository has one [Morphe](https://morphe.software) patch, **Moto Launcher support**, that converts
an icon pack you already have so Moto Launcher can use it. No root is needed, and the launcher is not modified.

<a href="https://morphe.software/add-source?github=3d33p/moto-iconpack-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!NOTE]
> The patch only changes how an icon pack you already have presents its icons to Moto Launcher. Everything
> else about the pack stays as it is; see the [disclaimer](#%EF%B8%8F-disclaimer).

## 📸 Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/lena-white-applied.webp" alt="Lena White applied in Moto Launcher" width="250"></td>
    <td align="center"><img src="docs/screenshots/pix-applied.webp" alt="Pix Material Expressive applied in Moto Launcher" width="250"></td>
    <td align="center"><img src="docs/screenshots/moto-icon-pack-picker.webp" alt="Moto Launcher's icon pack picker" width="250"></td>
  </tr>
  <tr>
    <td align="center"><b>Lena White</b><br><sub>PNG icons, converted by the patch</sub></td>
    <td align="center"><b>Pix Material Expressive</b><br><sub>Adaptive icons, plus custom mappings</sub></td>
    <td align="center"><b>Moto Launcher's icon pack picker</b><br><sub>Patched packs with icon previews</sub></td>
  </tr>
</table>

---

## 🚀 Step-by-step guide

> [!IMPORTANT]
> **This patch is not an icon pack and contains no icons.** It converts an icon pack you install from the
> Play Store so that Moto Launcher can use it. Installing Morphe Manager or adding this patch alone changes
> nothing on your home screen: you need an icon pack too (step 2).

### Before you start

You need:

- ✅ A **Motorola phone** using the stock home screen (Moto App Launcher).
- ✅ **Morphe Manager**, the app that applies the patch (step 1).
- ✅ An **icon pack** from the Play Store (step 2).

No root or computer needed. The whole process takes about 5 minutes.

---

### Step 1: Install Morphe Manager

1. On your phone, go to [morphe.software](https://morphe.software) and download **Morphe Manager**.
2. Install it. If Android asks, allow your browser to install apps.
3. Open Morphe Manager once and allow anything it asks for (notifications, installing apps).

### Step 2: Install an icon pack

1. Open the **Play Store** and install the icon pack you want to use (free or paid).
   Not sure which? [Browse icon packs on the Play Store](https://play.google.com/store/search?q=icon%20pack&c=apps)
   and pick one you like.
2. You don't need to open the pack or press its **Apply** button: Moto Launcher can't use it yet.
   That's what the next steps fix.

> [!NOTE]
> Almost every icon pack on the Play Store works, including packs made for other launchers such as Nova
> or Lawnchair.

### Step 3: Turn on Expert mode in Morphe Manager

This patch works with *any* icon pack, so Morphe calls it a *universal* patch. Universal patches and
patch options are only shown in **Expert mode**.

1. In Morphe Manager, open **Settings → Advanced**.
2. Turn on **Expert mode** and confirm.

### Step 4: Add this patch to Morphe Manager

1. On your phone, tap **[this link](https://morphe.software/add-source?github=3d33p/moto-iconpack-patches)**
   (or the **Add to Morphe** button at the top of this page), **or**
2. in Morphe Manager, open the **Sources** tab, tap **+**, and enter:

   ```
   https://github.com/3d33p/moto-iconpack-patches
   ```

**Moto Icon Pack Patches** now shows in your sources.

> [!TIP]
> Also check that the official **Morphe Patches** source is there (it usually is by default). It provides
> the **Clone app** patch used in step 6.

### Step 5: Choose your icon pack in Morphe Manager

1. On Morphe Manager's home screen, tap the **file button** at the top (highlighted in red below).
   It opens *Select other apps*, for apps that aren't in Morphe's list.

   <p align="center">
     <img src="docs/screenshots/morphe-select-app.webp" alt="The file button at the top of Morphe Manager's home screen" width="420">
   </p>

2. Tap **Use installed app**.
3. Pick the icon pack you installed in step 2.

### Step 6: Select the patch and its options

1. Under **Universal patches**, tick **Moto Launcher support**.
2. *Recommended:* also tick **Clone app** (in the Morphe Patches tab). It installs the patched pack
   **next to** the original instead of replacing it, so you keep Play Store updates and the pack's own app.
   Leave all other universal patches off.
3. Tap the ⚙️ next to **Moto Launcher support** to see its options. The defaults are fine for a first try:
   - **Background plate color** and **Icon inset**: the background colour and size of converted icons.
     See [Options](#%EF%B8%8F-options).
   - **Icon pack name**: a different name for the patched pack, so you can tell it apart from the original.
     Something like `Pix (Moto)` works well with Clone app.
   - **Hide the pack's app icon**: hides the patched copy from your app drawer.
   - **Custom icon mappings**: choose icons for specific apps yourself.
     See [Custom icon mappings](#%EF%B8%8F-custom-icon-mappings).

<p align="center">
  <img src="docs/screenshots/morphe-patch-selection.webp" alt="Moto Launcher support selected under Universal patches" width="220">
  <img src="docs/screenshots/morphe-patch-options.webp" alt="Moto Launcher support options" width="220">
</p>

### Step 7: Patch and install

1. Tap **Patch**. Most packs take a few seconds; very large ones take longer.
2. When it's done, tap **Install**.
   - With **Clone app**, the patched pack installs next to the original.
   - Without Clone app, Android won't install it over the Play Store version. Uninstall the original pack
     first (*Settings → Apps*), then install. It isn't applied yet, so this is safe.
3. If patching fails, the log explains why. See [Troubleshooting](#-troubleshooting).

### Step 8: Apply the icon pack

Icon packs are applied in **Moto Launcher's settings**, not in the icon pack's app.

1. Long-press an empty spot on your home screen and tap **Personalize**
   (or go to *Settings → Personalize*).
2. Tap **Icon packs**.
3. Select your patched pack. The preview shows a few of its icons.
4. Tap **Save**. Your icons change after a moment.

<p align="center">
  <img src="docs/screenshots/moto-icon-pack-picker.webp" alt="Moto Launcher icon pack picker" width="220">
</p>

> [!NOTE]
> The pack's own **Apply** button isn't needed, even if it has a Motorola option. And if you turned on
> **Hide the pack's app icon**, this screen is the only place to apply it.

#### No "Icon packs" option in Personalize?

**This isn't caused by the patch.** Motorola hides the *Icon packs* option from the Personalize menu on many
phones and regions, even though the screen is there and works. You can open it directly:

1. Install [Activity Launcher](https://play.google.com/store/apps/details?id=de.szalkowski.activitylauncher)
   from the Play Store.
2. Open it and search for **Personalize** (`com.motorola.personalize`). Tap it to expand it.
3. Tap **IconPacksActivity**. The *Icon packs* screen opens; continue with 3 and 4 above.
4. *Tip:* long-press **IconPacksActivity** and choose **Create shortcut**. You get a home screen shortcut that
   opens *Icon packs* in one tap, which you'll want later to switch or remove packs.

<details>
<summary>With a computer (adb)</summary>

This shows the screen's exact name on your phone, which you can then open with `adb shell am start -n <name>`:

```bash
adb shell dumpsys package com.motorola.personalize | grep -i iconpack
```

</details>

### Step 9: Fine-tune (optional)

- **Icon shape:** *Personalize → Styles → Icon shape*. Every icon takes this shape. A squircle or rounded
  square usually fits converted artwork best.
- **Icons too big, too small or on the wrong colour:** patch again with a different
  [plate colour or inset](#%EF%B8%8F-options).
- **Apps without a themed icon:** the pack has no icon for them. Give them one with
  [custom icon mappings](#%EF%B8%8F-custom-icon-mappings), then patch and install again.

---

## ↩️ Going back to stock icons or removing a pack

> [!CAUTION]
> **Never uninstall the icon pack you're using directly**, whether from the Play Store, *Settings → Apps* or
> the app drawer. Moto Launcher has a bug: if the applied pack disappears, its *Icon packs* screen goes
> blank, with no packs, no way back to stock icons and no way to choose another pack.
> [Here's how to fix it](#-stuck-icon-packs-screen-is-empty) if it already happened.

Always remove or switch packs **from the Icon packs screen**:

- **Back to stock icons:** open *Icon packs* (step 8), select **Moto** and tap **Save**.
- **Remove a pack:** open *Icon packs* and tap the 🗑️ **trash icon** next to the pack. It uninstalls the
  pack safely and switches back to stock icons if that pack was in use. This also works for packs whose app
  icon is hidden.
- **Switch packs:** open *Icon packs*, select another pack and tap **Save**.

Once you've switched away from a pack (to **Moto** or another pack), it's safe to uninstall it any way you like.

### 🆘 Stuck: Icon packs screen is empty

If you uninstalled the icon pack you were using, the *Icon packs* screen shows nothing and you can't change
your icons. **This is a bug in Motorola's launcher, not in this patch:** Moto Launcher keeps pointing at the
uninstalled pack and can't recover on its own. It can happen with any icon pack. Clearing the data of
Personalize or Moto Launcher **doesn't help**; clearing Moto Launcher's data also wipes your home screen
layout, so please don't.

Here are two ways out:

#### Fix 1: Reinstall the same icon pack (easiest)

1. Reinstall the icon pack you uninstalled. If it was a patched pack, patch and install it again the same
   way.
2. Open **Icon packs**. Everything is back.
3. Now remove it properly: select **Moto** and tap **Save**, or tap the 🗑️ next to the pack.

*Don't remember which pack it was?* Fix 2 shows how to find out.

#### Fix 2: Reset with a command

This resets Moto Launcher to stock icons directly. You can run it from a computer or on the phone itself.

**With a computer (adb):**

```bash
# Optional: shows which pack it's stuck on
adb shell settings get secure pref_icon_pack

# Reset to stock icons and restart the launcher
adb shell settings put secure pref_icon_pack system
adb shell am force-stop com.motorola.launcher3
```

**Without a computer:** install [Shizuku](https://shizuku.rikka.app/) (it runs through wireless debugging)
and a terminal app that works with it, such as **aShell**. Then run, one line at a time:

```bash
settings put secure pref_icon_pack system
am force-stop com.motorola.launcher3
```

Press Home: Moto Launcher reloads with stock icons and the *Icon packs* screen works again. If the icons
don't change right away, restart the phone.

---

## ✨ What it does

Moto Launcher only lists and applies an icon pack when the pack meets three conditions. The patch adds
whichever ones the pack is missing:

| Moto Launcher needs | What the patch does |
|---|---|
| The pack declares Motorola's icon pack action (`com.motorola.launcher.ACTION_ICON_PACK`) | Adds it, so the pack appears in **Personalize → Icon packs** |
| A Motorola icon list, `res/xml/icon_config.xml` | Keeps the pack's own list if it has one; otherwise builds it from the pack's standard `appfilter.xml` |
| Every icon is an **adaptive icon** | Converts PNG and vector icons into adaptive icons, including dynamic calendar and clock icons |

Packs fall into three groups, and the patch handles each:

| Your pack | Before patching | After patching |
|---|---|---|
| **No Moto support** (most packs, e.g. Foxbit) | Missing from Moto's picker | Appears and applies |
| **Lists Moto support but ships PNG icons** (e.g. Lena White) | Appears, but shows no icons and *Save* does nothing | Icons show and apply |
| **Full Moto support** (e.g. Pix Material Expressive) | Works | Unchanged, plus any [custom mappings](#%EF%B8%8F-custom-icon-mappings) you add |

The pack's original icons and `appfilter.xml` are left untouched, so the patched pack keeps working with
Nova, Lawnchair, Action Launcher and other launchers.

---

## 📱 Requirements

- A Motorola phone using **Moto App Launcher** as its home screen.
- A recent version of [**Morphe Manager**](https://morphe.software) on the phone (tested with 2.11.0),
  with **Expert mode** turned on.
- An icon pack installed from the Play Store (or its APK). Any pack that ships an `appfilter.xml` works,
  which is almost all of them.

---

## ✅ Tested with

| Icon pack | Version | Kind of pack | Result |
|---|---|---|---|
| [Pix Material Expressive](https://play.google.com/store/apps/details?id=com.pashapuma.pix.material.you.iconpack) | 12.2.0 | Full Moto support, adaptive icons | ✅ Unchanged, custom mappings work |
| [Lena White](https://play.google.com/store/apps/details?id=one4studio.iconpack.lenawhite) | 2.4.0 | Lists Moto support, PNG icons | ✅ Icons show and apply |
| [Foxbit](https://play.google.com/store/apps/details?id=com.edzondm.foxbit) | 1.2.2 | No Moto support, PNG icons | ✅ Appears and applies |

On a **motorola edge 70 max** (Android 17) with **Moto App Launcher 17** and **Morphe Manager 2.11.0**.

Tried another pack or phone? Let others know by
[opening an issue](https://github.com/3d33p/moto-iconpack-patches/issues) with the pack, its version, your
phone and the result.

---

## ⚙️ Options

### Why a background plate and an icon inset?

Moto Launcher only draws **adaptive icons**. That's the Android format where every icon is made of two
square layers, a background and a foreground, which the launcher crops to one shared shape (a circle,
for example). The launcher throws away any icon in another format, and plain PNG images, which most packs
use, are one of those formats. This is why converted icons can't keep shapes of their own: every icon
takes the launcher's shape.

To convert a PNG, the patch puts it on top of a solid background layer. That needs two choices:

#### Background plate color

*Default: `#1C1C1E` (dark glass). Presets: dark glass, black, white, material dark grey, or any colour.*

The colour of the bottom layer. It can't be transparent: Moto Launcher paints transparent areas black, so
without a plate, line and translucent icons would sit on black. The plate lets you choose that colour.

| Pack style | Good plate |
|---|---|
| Line or translucent icons (Foxbit, Arcticons, Whicons) | Dark grey or black |
| Icons with dark artwork | White |
| Solid square icons | The icons' own background colour |

#### Icon inset

*Default: 24 %. Range: 5–45 %.*

An adaptive icon's layers are larger than what you see, and the launcher crops their edges away. Placed at
full size, the artwork would be cut off at the edges. The inset shrinks the artwork so it sits inside the
shape. Higher values give smaller icons: raise it if artwork touches or crosses the edge, lower it if
icons look too small.

> [!NOTE]
> Packs whose icons are adaptive already, such as Pix Material Expressive, are left as they are, and these
> two options do nothing for them.

### Icon pack name

*Default: empty (keep the pack's own name).*

Renames the pack in Moto Launcher's *Icon packs* picker and in the app drawer, e.g. `Pix (custom)`. Use it
to tell copies apart when the same pack is installed twice with
[Clone app](#-keeping-the-original-pack-installed): the original and the clone otherwise have the same name.

### Hide the pack's app icon

*Default: off.*

Removes the icon pack's own app from the app drawer and home screen, without leaving a placeholder
"App info" icon behind. The icons keep working in Moto Launcher, but you can no longer open the pack's app
(its icon list, wallpapers, icon requests). Patch again with this option off to get the app back.

This works best together with **Clone app**: keep the Play Store version for browsing, and let the hidden
clone supply the icons.

---

## 🗺️ Custom icon mappings

Give any app an icon of your choice from the pack: theme an app the pack doesn't cover, or swap the icon the
pack picked. In the patch's options, type each mapping into **Custom icon mappings** and tap **+**. No file
is needed. Each mapping is:

```
app package = icon name
```

For example:

```
com.whatsapp = whatsapp_alt
com.google.android.gm = gmail_2
com.mobiin.gp = mobile_legends_bang_bang
```

You can add one mapping per entry, or put several in one entry separated by `;` or `,`.

<p align="center">
  <img src="docs/screenshots/custom-mappings.webp" alt="Custom icon mappings entered in Morphe Manager" width="220">
</p>

### Finding the app package

- **From the Play Store:** open the app's page and share it. The link ends in `?id=` followed by the
  package, e.g. `…?id=com.whatsapp`.
- **On the phone:** *Settings → Apps → the app → App info*. Some phones show the package at the bottom.
  An app like [App Manager](https://github.com/MuntashirAkon/AppManager) always shows it.

### Finding the icon name

Most icon pack apps list their icons, often with search. The name the app shows is the icon name
in lowercase, with spaces replaced by underscores:

| Shown in the pack app | Icon name to use |
|---|---|
| Gmail 2 | `gmail_2` |
| Gmail Dym | `gmail_dym` |
| Mobile Legends Bang Bang | `mobile_legends_bang_bang` |

If a name is wrong, the patch skips that mapping, applies the rest, and writes a warning to the patch log
listing similar icon names from the pack.

> [!NOTE]
> Mappings can only use icons that the pack contains. If the pack has no icon for an app, pick a generic one,
> such as a wallet icon for a wallet app.

> [!TIP]
> Keep your list of mappings in a note. When the pack updates, you patch it again and can paste the list
> straight back in.

<details>
<summary>Advanced targets</summary>

Moto Launcher matches icons by package, so a package name is all you need. For compatibility, the patch also
accepts `com.example.app/.MainActivity`, `com.example.app/com.example.app.MainActivity` and
`ComponentInfo{com.example.app/com.example.app.MainActivity}` (as icon request tools copy it).

</details>

---

## 👯 Keeping the original pack installed

Combine **Moto Launcher support** with **Clone app**, a universal patch from the official
[Morphe Patches](https://github.com/MorpheApp/morphe-patches) source. Clone app gives the patched pack a new
package name (by default the original with `.morphe` added), so it installs next to the Play Store version:

- The Play Store version keeps its updates and its full app, for browsing icons, wallpapers and icon requests.
- The clone supplies the icons to Moto Launcher. Turn on **Hide the pack's app icon** so you don't get two
  identical icons in your app drawer.

If the original pack already supports Moto Launcher (like Pix), both copies appear in the icon pack picker
under the same name, unless you give the clone its own with the
[Icon pack name](#icon-pack-name) option.

---

## 🔧 Troubleshooting

<details>
<summary><b>The Icon packs screen is empty after uninstalling a pack</b></summary>

That's a Moto Launcher bug that happens when the applied pack is uninstalled directly. See
[Stuck: Icon packs screen is empty](#-stuck-icon-packs-screen-is-empty) for two ways out, and
[Going back to stock icons](#%EF%B8%8F-going-back-to-stock-icons-or-removing-a-pack) for how to avoid it.

</details>

<details>
<summary><b>I installed Morphe but there are no new icons</b></summary>

Morphe Manager and this patch don't contain icons. Install an icon pack from the Play Store, patch it, then
apply it in *Personalize → Icon packs*. See the [step-by-step guide](#-step-by-step-guide).

</details>

<details>
<summary><b>I can't find where to apply the icon pack</b></summary>

Apply it in *Personalize → Icon packs*, not in the icon pack's app. If your phone has no *Icon packs*
option, Motorola has hidden it; open it with Activity Launcher as shown in
[step 8](#no-icon-packs-option-in-personalize).

</details>

<details>
<summary><b>The pack doesn't appear in Personalize → Icon packs</b></summary>

- Make sure the **patched** pack is the one installed. Check that its app info shows the expected
  package, especially if you used Clone app.
- Restart Moto Launcher: *Settings → Apps → Moto App Launcher → Force stop*, then press Home.

</details>

<details>
<summary><b>The pack appears, but some apps keep their normal icons</b></summary>

The pack has no icon for those apps. Check in the pack's own app, and use a
[custom mapping](#%EF%B8%8F-custom-icon-mappings) to give them any icon the pack does have.

</details>

<details>
<summary><b>Icons sit on a black background, or look too big or too small</b></summary>

Change the [background plate colour and icon inset](#%EF%B8%8F-options) and patch again.

</details>

<details>
<summary><b>A custom mapping didn't apply</b></summary>

Open the patch log in Morphe Manager. Each mapping that applied shows a line like
`Custom mapping: com.whatsapp -> whatsapp_alt`. Each one that was skipped shows a warning with the reason,
such as a wrong icon name, along with similar names to choose from.

</details>

<details>
<summary><b>The pack's own app shows a licence or "activate" message</b></summary>

Patching changes the app's signature, which some paid packs check. This only affects the pack's own app;
the icons still work in Moto Launcher. Use [Clone app](#-keeping-the-original-pack-installed) to keep the
original app for browsing.

</details>

<details>
<summary><b>The source shows a red "!" in Morphe Manager</b></summary>

The bundle failed to load. Update Morphe Manager, refresh the source, and if it persists,
[open an issue](https://github.com/3d33p/moto-iconpack-patches/issues) with Manager's debug log.

</details>

---

## ⚠️ Limitations

- **No automatic updates:** the patched pack doesn't update from the Play Store. Patch the new version when
  the pack updates.
- **Fixed shape:** icons always take Moto Launcher's shape. That's how adaptive icons work.
- **Still clock icons:** converted clock icons stay still. Only packs that ship real animated clock icons
  (like Pix) tick.
- **No new icons:** the patch reuses the pack's icons and can't create icons the pack doesn't have.
- **Large packs patch slower:** packs with tens of thousands of icons take longer to patch.

---

## 🔬 How it works

<details>
<summary>Technical details, for the curious and for icon pack developers</summary>

Everything below comes from Moto App Launcher 17 (`com.android.launcher3.icons.IconPack` and
`ClockDrawableWrapper`).

**Discovery.** The launcher lists packages that have an activity handling
`com.motorola.launcher.ACTION_ICON_PACK`. The patch adds an intent filter with that action, plus
`com.motorola.launcher3.ICON_PACK_CHANGED`, to the pack's launcher activity.

**Icon list.** The launcher reads `icon_config`, then `theme_resources`, then `icons`, from `res/xml` or
`assets`. `icon_config.xml` uses the same `<item component="…" drawable="…"/>` format as `appfilter.xml`.

**Matching.** For an app, the launcher tries:

1. the exact component, compared against lowercased keys (so activity names with capital letters rarely match),
2. `package/`, which it registers for the **first** item of each package,
3. `<item package="…">` entries.

In practice it matches by package, and the first entry for a package wins. Custom mappings therefore remove
the pack's entries for their package and go first, written in both forms 2 and 3. `<calendar>` entries are
checked before all of these.

**Adaptive icons only.** Anything that isn't an `AdaptiveIconDrawable` is discarded, and the launcher fills
the layer canvas with black before drawing. Converted icons are
`<adaptive-icon>` drawables with a solid-colour background and the original artwork, inset, as the foreground.
Calendar day icons are converted too, and their `prefix` is moved to the converted names.

**Clock icons.** The launcher animates the clock app's icon. It treats the foreground as a layer list, reads
the hand layers' positions from the clock app's own metadata, and removes the second hand's layer. So that the
artwork can't be removed, converted clock icons carry it in the background, next to the plate, under a
foreground of empty layers.

**Hiding the app.** Since Android 10, apps without a launcher icon get a placeholder "App info" icon,
unless their manifest declares no launcher entry at all. The option therefore removes the `LAUNCHER` category
from the manifest instead of disabling the activity.

</details>

---

## 🛠 Building from source

This project uses the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
Releases are built by GitHub Actions with semantic-release:

- Commits to `dev` whose messages start with `feat:` or `fix:` publish a **pre-release**.
- Merging `dev` into `main` with a merge commit (not squash) publishes a **stable release**.

To build locally (JDK 21):

```bash
./gradlew :patches:buildAndroid
```

To test with [Morphe CLI](https://github.com/MorpheApp/morphe-cli):

```bash
java -jar morphe-cli-*-all.jar patch -p patches/build/libs/patches-*.mpp --exclusive -e "Moto Launcher support" pack.apk
```

The patch is in
[`patches/src/main/kotlin/app/motoicons/patches/moto/MotoIconPackPatch.kt`](patches/src/main/kotlin/app/motoicons/patches/moto/MotoIconPackPatch.kt).
Issues and pull requests are welcome, especially reports of packs that don't convert well.

---

## ⚖️ Disclaimer

This project makes icon packs you already own work with Motorola's stock launcher. It changes only what
Moto Launcher needs:

- **Resources and manifest only.** The patch edits the pack's icon list (`icon_config.xml`), adds adaptive
  versions of its icons and the intent filter Moto Launcher looks for. It doesn't modify the pack's code.
- **Everything else stays the same.** Licence checks, Google Play purchases and premium features are left
  as they are. Some pack apps show a licence message after patching because the app's signature changed;
  [Clone app](#-keeping-the-original-pack-installed) lets you keep the original app for those features.
- **Bring your own pack.** This repository doesn't include any icon packs, icons or APKs. Please don't share
  patched APKs.

Icon packs take a lot of work, so please support their creators by buying the packs you use. If you make an
icon pack and have questions about this project, feel free to
[open an issue](https://github.com/3d33p/moto-iconpack-patches/issues).

This project isn't affiliated with or endorsed by Motorola, Lenovo, Morphe or any icon pack developer, and is
provided as is, without warranty.

---

## 📜 License and credits

Licensed under **GPLv3**, see [LICENSE](LICENSE).

- Built on [Morphe](https://morphe.software) and its patches template.
- Moto Launcher's icon pack requirements were first documented by
  [moto-iconstudio](https://github.com/chaotic771/moto-iconstudio); this patch is an independent
  reimplementation as a Morphe patch.
