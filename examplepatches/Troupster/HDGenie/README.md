# HDGenie

Quality-of-life patches for The Home Depot Android app, for use with [Morphe](https://morphe.software).
Not affiliated with or endorsed by The Home Depot or the Morphe project.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Troupster/HDGenie

<a href="https://morphe.software/add-source?github=Troupster/HDGenie">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## What the patches do

| Patch | What it does |
|---|---|
| SKU at top of item page | Shows the Store SKU #, Internet # and Model # at the top of each item page, instead of far down it, with a barcode of the SKU. On the web item page it also shows the item's picture inside that card, puts the bay location under it and removes the Best Seller badge and the "Shop <brand>" link. |
| Blank start page with animation | Replaces the home page with a blank page that has the HD Geni.us startup animation; the real home page is never loaded, and the app's own search bar is used. |
| Block promo popups | Stops the full-screen promotion popups (Cyber Deals and similar) from appearing. |
| Fast item page | Shows item pages as a light page built from the item's data (numbers, barcode, price, stock, bay, details, specifications) instead of the full site page. The full page stays one tap away. |
| Fast search page | Shows search results as a light list built from the results' data (picture, SKU, model, price, stock, bay) instead of the full site page. No ads; the full results stay one tap away. |
| Hide bottom bar | Removes the bottom bar (Home and Cart) completely. The fast item and search pages have a Home button at the top instead. |
| Developer mode: live scripts | Reads the page scripts from this repository each time they are used, so script changes are live without re-patching. Leave off for normal use. |
| Remove Shop, Pro Xtra and Store Mode tabs | Removes the Shop, Pro Xtra (account) and Store Mode buttons from the bottom bar. Home and Cart stay. |

The app has two item pages, and The Home Depot decides per account which one is shown. The patch
covers both:

- **Web item page:** a card is drawn at the top of the page with the Store SKU # in large type,
  the Internet #, Model # and UPC under it, and a scannable barcode of the store SKU (or of the
  special order SKU when there is no store SKU). The SKU is shown and encoded as digits only,
  without dashes or leading zeros. The numbers are read from the lines the page prints them in,
  found by their labels and not by the site's class names, and for pages that do not print the
  store SKU, from the item data the page was built from. The page's own line beside the
  breadcrumb is hidden, since the card repeats it. Numbers once found are kept for the item, so
  the barcode stays when the page redraws its sections. The item's picture is shown small on the
  left of the card (tap it to open the big pictures), the bay ("Aisle 24 · Bay 003") is copied
  to a line under the card once the store's stock has loaded, and the price is moved into the card above
  the barcode, the whole badge slot, the "Shop <brand>" link, the Cyber Deals promo and the page's
  own number line and price are hidden, and the card is sticky at the top while the page scrolls.
- **Native item page:** the Product Details card is moved to the front of the list of components
  the app draws (`SDUIComponent.Page`).

The patch touches none of the app's obfuscated code, so it should keep working across app updates.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.32.0](https://github.com/Troupster/HDGenie/releases/tag/v1.32.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**The Home Depot**](PATCHES.md#the-home-depot-comthehomedepot) | 8 | `8.2.8` | [`com.thehomedepot`](https://play.google.com/store/apps/details?id=com.thehomedepot) |
<!-- PATCHES_END -->

## Building

JDK 21 and a GitHub token with `read:packages` in `GITHUB_ACTOR` / `GITHUB_TOKEN`:

```sh
./gradlew :patches:buildAndroid
```

The patch file is written to `patches/build/libs/patches-<version>.mpp`. Pushing a `feat:` or
`fix:` commit to `main` builds and publishes a release.

## License

GPLv3, see [LICENSE](LICENSE) and [NOTICE](NOTICE).
