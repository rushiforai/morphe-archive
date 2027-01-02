# PC Express patches for Morphe

Patches intended for the PC Express grocery app for use with Morphe. The bundle contains 14 patches that are enabled by default, with one debug patch that is disabled by default.

## Compatible app

| App | Package | Version | Version code |
| --- | --- | --- | --- |
| PC Express | pc.express.grocery.pickup | 26.9.11 | 580 |

The current version is the only one compatible with this patch. The patches are located and applied to the code based on their shape, so any other version would most likely lead to the patch failing completely or being applied incorrectly.

## Patches

On by default:

- Catalogue cache: only product pages, searches, category pages and the home page seen in the last 5 minutes are kept open from memory and refreshed in the background. Cart, checkout, account and order requests are never cached.
- Compile after install: on a rooted phone (the app needs root access in your root manager), the app asks Android once after each install or update to compile it ahead of time, so a sideloaded APK does not stay slow. Does nothing without root.
- Dark mode: a dark theme that follows the system dark setting, for the older view screens and the Compose screens (search results, cart, Home sections, product pages), with a visible search field.
- Dark product photos: in dark mode, product photos lose their white background and sit on the dark tile; other photos are dimmed on a rounded card. Also a deeper brand red for white-on-red buttons.
- Disable trackers: stops AppsFlyer, Medallia, the Facebook SDK, Firebase Analytics, Firebase Performance and Google Mobile Ads from starting.
- Hide home promos: Home keeps the Pickup/Delivery header, My Shop and your account blocks (order status, points, time slot, alerts, lists); ad slots are removed.
- Hide sponsored listings: removes sponsored products, sponsored brand banners and sponsored carousels, so the grids close up without empty slots.
- Keep scroll position: after Back, the page and product grids return to where you were.
- Mod settings: Adds a Mod settings screen to the side menu, showing a toggle for each feature, and additional hides (Related Items, Bestsellers and Recently Viewed on product pages, disclaimers, the Browse and Deals tabs).
- Outside reviews: adds star ratings to tiles that have none, a rating row on product pages, and a sheet with the histogram, star filter and review texts.
- Remove barcode scanning from search: removes the barcode icon in the search bar and the "Scan Product Barcode" row under the empty search field.
- Substitutions follow order switch: items you add follow your last "Allow substitutions for this order" choice, so the switch no longer turns itself back on.
- Safe delivery tip: the tip screen keeps your chosen amount when the cart refreshes, remembers the last saved tip as the next preselection and warns if the server saved a different amount.
- Zero sugar tag: adds " · Zero Sugar" or " · Diet" to the titles of products that are zero sugar or diet but do not mention it in their title.

Off by default:

- Log SDUI components: a debug patch that logs every parsed server-driven component to logcat with the tag PCXSDUI.

## Screenshots

<table>
<tr>
<td width="33%" valign="top"><img src="docs/screenshots/product-page-rating-dark.jpg" alt="Product page with a rating row, dark mode"></td>
<td width="33%" valign="top"><img src="docs/screenshots/review-sheet-dark.jpg" alt="Review sheet, dark mode"></td>
<td width="33%" valign="top"><img src="docs/screenshots/mod-settings-dark.jpg" alt="Mod settings, dark mode"></td>
</tr>
<tr>
<td valign="top">Product page with the outside rating row, dark mode.</td>
<td valign="top">Review sheet with the histogram, star filter and review texts.</td>
<td valign="top">Mod settings, a switch for each feature.</td>
</tr>
</table>

<table>
<tr>
<td width="50%" valign="top"><img src="docs/screenshots/product-page-dark-light.jpg" alt="Product page in dark and light mode"></td>
<td width="50%" valign="top"><img src="docs/screenshots/search-no-sponsored.jpg" alt="Search results, stock app and patched app"></td>
</tr>
<tr>
<td valign="top">Product page in dark mode (left) and light mode (right).</td>
<td valign="top">Search results of the stock app with sponsored items (left) and with the patches (right).</td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/screenshots/eggs-dark-light.jpg" alt="Egg search in dark and light mode"></td>
<td width="50%" valign="top"><img src="docs/screenshots/search-field-dark-light.jpg" alt="Search field in dark and light mode"></td>
</tr>
<tr>
<td valign="top">Egg search in dark mode (top row) and light mode (bottom row), product photos without a white box.</td>
<td valign="top">The search field on the search page (top) and the results page (bottom), dark mode (left) and light mode (right).</td>
</tr>
</table>

## Add the source in Morphe Manager

1. Open Morphe Manager and tap **Sources** in the bottom bar.
2. Tap **+** and choose the **Remote** tab.
3. Paste `github.com/tikkamasalla/pcx-morphe-patches` and tap **Add**.
4. The source appears as "PC Express patches" with 15 patches (the 14 above and the debug one under Expert) and PC Express 26.9.11 (580) on the Apps screen.

On a phone with Morphe Manager installed, open https://morphe.software/add-source?github=tikkamasalla/pcx-morphe-patches to add the source with one tap.

Manager reads `patches-bundle.json` from this repository and downloads the bundle from the release it points to. The direct link `https://raw.githubusercontent.com/tikkamasalla/pcx-morphe-patches/main/patches-bundle.json` also works as a source URL.

Patching on the phone works since 1.0.1: the Dark mode patch no longer uses `javax.imageio` (the recoloured basket icons ship as PNG files inside the bundle), so the Java runtime inside Morphe Manager can run it. Patching with the Morphe desktop CLI (`morphe-desktop` jar, 2.3.0) also works.

## Reviews data

The Outside reviews patch shows ratings and review texts from the public mirror at [tikkamasalla/ca-grocery-reviews](https://github.com/tikkamasalla/ca-grocery-reviews). A star index built from that mirror is bundled in the patch, so most tile ratings need no request. The review texts are fetched from the mirror when the sheet is opened and cached on the phone for 2 days; a file that holds fewer reviews than its count is fetched again after 1 hour. Ratings from other stores are looked up from their public pages by product text; their review texts load page by page as you scroll the sheet.

### How a product is matched to the index

Both titles are normalized (all letters are in lower case, all accents and punctuation are removed, "Dr." is replaced by Dr, all split compounds are joined so "Take Alongs" is TakeAlongs, sizes and counts are dropped, parenthesized parts are dropped, generic words like frozen, original and pizza are dropped). The brand must either match, or the entry must have no brand, but its first word must be one of the brand words of the index, and is present in the product title (OREO listed under another brand). Every distinctive word in the index entry must be found within the product title; words that only the product title has ("Thin Crust", "Whole Grain Breakfast Cereal") are ignored, unless they are naming a variety, in which case they must match (Honey, Double, Pepperoni). The more words matched the better, then the more reviews. Entries for the same product are merged into one weighted rating and one review list. The rule itself has corresponding unit tests in `extension/tools/MatchTest.java`, which are ran against the bundled index.

## Building

The patches are plain Kotlin classes compiled against the patcher classes inside the Morphe CLI jar, then packed as an `.mpp`. Pass the path to the CLI jar with `-PmorpheCli=/path/morphe-desktop-2.3.0.jar` and run `./gradlew jar`; the bundle is written to `patches/build/libs/`. The extension dex files in `patches/src/main/resources/extensions` are built from `extension/src` with `extension/build-ext.ps1` (Windows, set `JDK_BIN` and `ANDROID_SDK`) or, with the Kotlin compiler jars and no Gradle plugin, with `tools/build-linux.sh`. The release `.mpp` is the jar plus a `classes.dex` made from its classes with `d8` (Morphe Manager refuses a bundle without a dex entry); `tools/build-linux.sh` does that too.

## Changes

- 1.2.0: Reviews are now collected from a single file for each product, identified by their product code, from multiple sources such as Loblaw, Shoppers Drug Mart, London Drugs, CVS, Target, and ChickAdvisor. French language reviews are shown in English. Swiping down on the reviews page closes it quickly, and ChickAdvisor reviews are no longer counted twice.
- 1.1.0: Home and search are quicker (tile reviews don't slow down the page anymore), the product pages and searches are cached for a few minutes, the product page doesn't wait on sponsored carousels anymore, the substitutions toggle remembers your choice, all Costco and Walmart reviews load as you scroll through the review page and all rooted phones compile the app after install.
- 1.0.2: the search field is a visible rounded field with a border in dark mode, on the search page and on the results page; the review sheet header shows the same rating and count as the product page row, and the note about ratings without a star breakdown is gone.
- 1.0.1: The star index matcher now assigns ratings to more products by taking index entries whose terms all exist within the product title (since PC titles are longer than the community site titles); however, the entries of the same product are merged; the Dark mode patch no longer requires any `javax.imageio`, so patching works inside Morphe Manager; review files that are still being extended are fetched again after an hour.
- 1.0.0: first release.

## License

GPL v3, see `LICENSE`.
