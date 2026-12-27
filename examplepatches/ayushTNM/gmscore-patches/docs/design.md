# Design

What the patches change in microG, and why. The complete lists are in the inventory, for
[0.3.19](../inventory/0.3.19/changes.txt) and [0.3.18](../inventory/0.3.18/changes.txt). They differ only where
microG itself changed, see [ADR 0012](adr/0012-several-versions.md).

## Structure

`Entry.kt` has four visible patches on top of small internal ones:

- **microG companion** is on by default. It renames microG's identities, adds the service actions the Morphe apps ask for,
  handles their push registration and raises the target SDK from 29 to 34.
- **Accounts in YouTube and YouTube Music** changes one method, `AuthManager.accountClient`. Without this patch it always
  answers "no such client", so YouTube and YouTube Music are treated like any unknown app.
- **Huawei sign-in** is off by default. It adds two default settings to the manifest, the same ones as microG's own `-hw`
  build. [ADR 0011](adr/0011-huawei-sign-in.md) explains why that is all it takes from that build.
- **Sign-in page theme** is on by default and has one option, see [Sign-in](#sign-in).

The last two also work without the companion, for people who use microG itself. The accounts patch then leaves the app
alone and says so in the log. All three edit in the patcher's `finalize`
step. That runs after every other patch, so the companion's exact checks always see the official code and manifest.

The input is checked before anything is written: package, version, claimed signer, components, and the exact
instructions of every method that gets edited. A mismatch stops the run without output.

## Names

Android doesn't allow two apps with the same package or provider authority, so everything microG owns moves from
`com.google` and `org.microg` to `app.revanced`: package `app.revanced.android.gms`, account type `app.revanced`,
authorities, permissions and processes. The Morphe apps already expect that name. Names of apps microG merely talks to
stay the same. [`inventory/routing.md`](../inventory/routing.md) decides this per use.

Service actions keep their original name and eleven get an extra `app.revanced` one, because Morphe rewrites the actions
in the client apps.

## Which apps are trusted

`AuthManager.trustedClient(context, package)` returns the original package name for a Morphe client, or null. An app
passes when both are true:

1. It is signed with the same key as microG (`PackageManager.checkSignatures`).
2. Its manifest names `com.google.android.youtube` or `com.google.android.apps.youtube.music` in
   `app.revanced.android.gms.SPOOFED_PACKAGE_NAME`, as Morphe's own patch does.

The original signing certificates that Google expects are constants in microG, never taken from the client.
[ADR 0009](adr/0009-same-key-clients.md) explains why the manifest entry alone isn't enough.

## Accounts

- The account provider (`get_accounts`) answers microG itself and trusted clients. Everyone else gets an empty list.
- The account service (`getAccounts`) also answers trusted clients. For the rest it keeps upstream's rule: genuine Google
  apps with account permission, and apps with the `EXTENDED_ACCESS` permission that the user grants. Others get an
  exception.
- Token requests from a trusted client go to Google under the original app's name and certificate.
- microG no longer makes accounts visible to other packages by itself, and no longer tells the Play Store that an
  account was added.
- YouTube closes itself when an account check throws an exception, so `requestGoogleAccountsAccess` and `getAccounts`
  accept trusted clients without the Google permission.

Android's account storage has rules of its own. Apps with the same key may see the accounts there, whatever microG
answers.

### Sign-in

`LoginActivity` isn't exported. It opens from microG's own settings, or through the alias `ClientLoginActivity` with a
one-time ticket: a `PendingIntent` that only microG can create, which it cancels on first use. microG hands out a ticket
when a trusted client or Android's own account screen asks to add an account. The login screen drops all other extras
from the caller, so an app can't inject an account or a token. Every other start closes it at once, including the "add
account" buttons in microG's sign-in screens for other apps. All open requests share one ticket, so when two apps ask at
the same time only the first login screen opens.

The patch **Sign-in page theme** gives the screen the looks of microG's settings. Upstream still gives it an old theme with fixed blue and gray, light only.
It now has the application's own theme, `Theme.App`, which follows dark mode and, since Android 12, the wallpaper. The
layout lost its fixed colors and takes its buttons from that theme, so the patches choose no color themselves. The form
is Google's page. In dark mode the web view asks for a dark one: a page with its own dark theme uses that, Android 10
and later darken the others.

Google's page starts with a decorative blue strip of 24 dp, in light and dark. Google's own app shows the page behind the
status bar, which covers that strip. microG starts the page below the status bar, so the patch moves the web view up by
the same 24 dp and draws the strip in the status bar, stretched to the height of that bar. Its bottom stays in place and the page isn't changed. microG's own buttons on the step before sit at the
height of the buttons on Google's page and have the same side margin.

While Google's page shows, the status bar shows that strip, or the color at the top of a page without one, and the navigation bar that of its bottom edge.
The patch reads one pixel for each, four times a second, because Google's page changes without loading again. When the
page closes, the bars get the look of the theme back. This needs Android 8.1.

The option **Ask Google for its dark page** is for phones on which that darkening doesn't work well. In dark mode it adds
`OcIdWebView` with `isDarkTheme` to the browser name, as Google's own sign-in does. Google then sends its own dark page,
which is black. Without it the web view darkens the light page to a dark gray.

No patch puts code or styles in Google's page, because people type their password there.

## Push notifications

A client registers with Google under its patched name, which Google doesn't know. For trusted clients
`RegisterRequest` sends the original package name and certificate instead, while microG's own database keeps the
patched name. An incoming message for `com.google.android.youtube` is matched back to the installed app and delivered
with the `app.revanced` action. Push needs no account, so it works without the accounts patch.

A client caches its token. After a switch from another microG it can hold a token that this one never issued, and then
it doesn't register until it renews the token. In the YouTube version we read that happens after 7 days or after an app
update. We leave that alone: microG can't see a client that doesn't call it.

## Android 14 support

Target SDK 34 brings rules that the official code, built for 29, doesn't follow. The patch adds:

- an explicit `exported` value on 65 components ([list](../inventory/0.3.19/missing-exports.txt), 66 in 0.3.18), with the value Android
  assumed before;
- a foreground service type for push and check-in, and the permission that the ringing service needs for its own;
- export flags on receivers that are registered at run time;
- a fallback to inexact alarms when exact ones aren't allowed;
- checks around Bluetooth and background starts in Exposure Notifications;
- a limit on the check-in retry, so an offline phone doesn't keep triggering itself.

The four Exposure Notifications services have no foreground service type, so Android 14 and later can refuse to run
them in the foreground. The scheduled check-in alarm targets the wrong kind of component in the official app too, and
we left that as it is.

## Blocked on purpose

- The Location History and location sharing screens finish at once, since they could open an account page on behalf of
  another app.
- In the Google account web page, `intent:` links and links that match microG's own invite, reCAPTCHA or FIDO screens
  are ignored.
- A Cast API request gets `API_DISABLED`, so the client doesn't wait for a service that can't answer.
- A warning about a failed payment token no longer logs the account name.
- One lookup for a Google notification stops when its account request is cancelled. That notification is lost.

## Trust and its limits

A patch can't read the raw APK, so it checks only what the file claims. Compare the SHA-256 yourself
([ADR 0002](adr/0002-trust-split.md)). After patching, trust rests on the Manager key: any app signed with it can get
microG's signature permissions, and can pass as YouTube by naming it in its manifest.
