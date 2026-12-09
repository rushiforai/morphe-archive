package arpit.morphe.patches.apneo.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.apneo.shared.Constants.COMPATIBILITY_APNEO
import arpit.morphe.util.requireRootMount

/** WebView entry page; its module script names the main bundle. */
private const val INDEX_HTML = "assets/public/index.html"

/** Directory holding the Vite-built JS chunks inside the base APK. */
private const val PUBLIC_ASSETS_DIR = "assets/public/assets"

/**
 * One literal rewrite applied to the minified web bundle.
 *
 * [anchor] is the exact text shipped in 1.5.13827 and must occur exactly once — a count of
 * zero or more than one means the bundle is not the build this patch was written for.
 * [anchorMustBeGone] is false only when the replacement intentionally retains the anchor
 * as a substring (the Google sign-in fallback below keeps the original call and appends
 * a `.catch(...)` to it).
 */
private class BundleRewrite(
    val description: String,
    val anchor: String,
    val replacement: String,
    val anchorMustBeGone: Boolean = true,
)

/**
 * The two rewrites, both in the main bundle:
 *
 * 1. `fromRemoteUserProfile()` funnel — the single conversion point from the server
 *    profile JSON to the client profile object every gate reads. The shipped anchor
 *    copies `subscriptionState` (falling back to `NotSubscribed`) and `lockState`
 *    verbatim from the server response; the replacement forces
 *    `SubscriptionState.Subscribed` / `LockState.Unlocked` instead (both enum
 *    identifiers already exist in the same bundle scope). A look-alike in
 *    `UserProfile.toRemote()` uses `this.` instead of the function parameter and is
 *    deliberately not matched (it serialises the client template to the server and
 *    is not read by any gate).
 * 2. `SignInWithGoogle()` — appends an anonymous-auth fallback to the Google call.
 *    Google Sign-In validates the signing SHA-1 against the developer's Firebase
 *    project, so a Morphe-re-signed build (different key) fails with
 *    `DEVELOPER_ERROR` and the app's onboarding cannot proceed past the sign-in
 *    screen. Where Google works (stock or mount-installed builds) nothing changes;
 *    where it rejects, the native Firebase plugin's `signInAnonymously()` (present
 *    in `io.capawesome...FirebaseAuthentication`) is tried first, then
 *    `createUserWithEmailAndPassword()` with a generated guest email/password, and
 *    the existing flow continues unchanged (`firebaseGetIdToken()` →
 *    `GET /auth/persistenttoken` → `apneoToken`, with null name/photo falling back
 *    to `"User of Apneo"` / `""`). This only succeeds if the developer's Firebase
 *    project has the Anonymous or Email provider enabled and their backend accepts
 *    such users — device-test items, not statically decidable. (Device-tested
 *    2026-12-09 on a standalone re-signed build: both Anonymous and Email
 *    providers are disabled in this project — `operation-not-allowed` — so on
 *    re-signed builds sign-in still fails; mount installs use Google normally.)
 */
private val BUNDLE_REWRITES = listOf(
    BundleRewrite(
        description = "fromRemoteUserProfile funnel (subscriptionState/lockState copy)",
        anchor = "subscriptionState:e.subscriptionState||SubscriptionState.NotSubscribed,lockState:e.lockState",
        replacement = "subscriptionState:SubscriptionState.Subscribed,lockState:LockState.Unlocked",
    ),
    BundleRewrite(
        description = "SignInWithGoogle call (guest-auth fallback for re-signed builds)",
        anchor = "FirebaseAuthentication.signInWithGoogle({customParameters:[{key:\"prompt\",value:\"select_account\"}]})",
        replacement = "FirebaseAuthentication.signInWithGoogle({customParameters:[{key:\"prompt\",value:\"select_account\"}]}).catch(()=>FirebaseAuthentication.signInAnonymously()).catch(()=>FirebaseAuthentication.createUserWithEmailAndPassword({email:\"guest\"+Math.random().toString(36).slice(2,12)+\"@apneo.guest\",password:Math.random().toString(36).slice(2,14)+\"Aa1!\"}))",
        anchorMustBeGone = false,
    ),
)

/**
 * Counts non-overlapping occurrences of [needle] in [text].
 *
 * The bundle is a single multi-MB minified line, so line-based checks do not apply.
 */
private fun countOccurrences(text: String, needle: String): Int {
    var count = 0
    var index = text.indexOf(needle)
    while (index >= 0) {
        count++
        index = text.indexOf(needle, index + needle.length)
    }
    return count
}

/**
 * Unlocks Apneo Pro.
 *
 * Root + mount deployment only: Google Sign-In validates the signing SHA-1 against
 * the developer's Firebase project, and this project's Anonymous/Email providers are
 * disabled, so a re-signed sideload cannot authenticate and never reaches the app
 * proper. Mounted over the genuine Play-signed install (the original certificate
 * stays in place) sign-in uses Google exactly as stock. There is no non-root variant.
 *
 * Apneo is a Capacitor hybrid app: the whole subscription UI is rendered by a
 * Vite-built web app in `assets/public/`, and `classes.dex` holds no premium
 * gate (`MainActivity` is an empty `BridgeActivity`; the only billing native
 * code is the generic Cordova `PurchasePlugin` transport).
 *
 * The entitlement decision lives on the back end: `GET /user` and
 * `GET /user/profile` return `subscriptionState` / `lockState`, and the client
 * copies them verbatim in `fromRemoteUserProfile()`. Every server round-trip
 * rewrites the profile through that one function (`JSONToProfile()`), and
 * every gate — splash paywall redirect, PRO TOOLS, tools locks, favourite
 * limits, save-training popup, Custom Timer Pro — reads the resulting
 * profile fields. Forcing the two fields at that funnel therefore unlocks
 * every client gate with a single exact-once literal rewrite of the main
 * bundle, resolved via `index.html` (its file name carries a Vite content
 * hash and there are many lazy `index-*.js` chunks, so it must not be
 * hard-coded or globbed).
 *
 * Sign-in on re-signed builds: Google Sign-In checks the signing SHA-1 against the
 * developer's Firebase project, so a Morphe-re-signed standalone install cannot sign
 * in with Google (DEVELOPER_ERROR) and onboarding stops at the sign-in screen (the
 * app offers only Google/Apple login — no email or guest option). The second rewrite
 * therefore appends anonymous-then-email guest-account fallbacks to the
 * `signInWithGoogle()` call: stock/mount installs keep using Google exactly as
 * before, while re-signed installs fall back to a Firebase guest user and then
 * follow the app's existing token-exchange flow. Whether that succeeds depends
 * on the developer's Firebase project (Anonymous/Email provider enabled, API key
 * not SHA-1-restricted to the original cert, backend accepting guest users) —
 * all device-test items (anonymous tested 2026-12-09: provider disabled).
 * Apple sign-in is not touched.
 *
 * What is deliberately left alone:
 * - Receipt validation still goes to the server (`POST /validate-receipt`);
 *   no purchase is faked at the native bridge, because the server re-decides
 *   entitlement from the real Google Play token either way.
 * - The subscription offers shown on the paywall screen are still the
 *   server-supplied list; the patch stops the app forcing the user there,
 *   it does not hide the screen.
 * - The expiry-timeout relock in `JSONToProfile()` is not rewritten: it only
 *   arms when the server sends an `expiresInMs` within 24 hours, which a free
 *   account's `expiresInMs: 0` never does.
 *
 * Residual risks (device-test items, not statically decidable): the server
 * may still enforce entitlement on mutations (favourite saves, training
 * feedback) even with the client profile forced; Google sign-in is bound to
 * the original signing certificate, so re-signing may break that provider;
 * and a previously persisted free profile may flash the paywall on the first
 * patched launch before the first fetch rewrites it through the funnel.
 * There is no PairIP in this build, so no integrity bypass is part of this
 * patch.
 */
@Suppress("unused")
val unlockApneoProPatch = rawResourcePatch(
    name = "Unlock Apneo Pro (Root)",
    description = "Unlocks all Pro features by forcing the web app's profile funnel " +
        "(`fromRemoteUserProfile`) to report `subscriptionState=Subscribed` and " +
        "`lockState=Unlocked`, regardless of the server-computed entitlement. " +
        "Also falls back to Firebase guest sign-in (anonymous, then a generated " +
        "email/password account) when Google Sign-In fails (e.g. on re-signed builds " +
        "whose SHA-1 is not registered in the developer's Firebase project). " +
        "Server-side receipt validation is left untouched. Requires root: use a " +
        "mount install so Google Sign-In still sees the original signing " +
        "certificate (standalone re-signed builds fail its SHA-1 check, and this " +
        "project's Anonymous/Email providers are disabled).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APNEO)

    // Only offered for root + MOUNT installs: Google Sign-In is bound to the
    // original signing certificate, so a re-signed sideload cannot authenticate.
    availability(requireRootMount)

    execute {
        // Resolve the main bundle from index.html: the file name carries a Vite
        // content hash that changes on every release, and the assets directory
        // holds many lazy index-*.js chunks, so neither hard-coding nor globbing
        // a single index-*.js is safe here.
        val indexHtml = get(INDEX_HTML)
        if (!indexHtml.isFile) throw PatchException("$INDEX_HTML not found.")

        val html = indexHtml.readText(Charsets.UTF_8)
        val bundleNames = Regex("""src="\./assets/(index-[^"]+\.js)"""")
            .findAll(html)
            .map { it.groupValues[1] }
            .distinct()
            .toList()
        if (bundleNames.size != 1) {
            throw PatchException(
                "Expected exactly one main bundle script in $INDEX_HTML but found " +
                    "${bundleNames.size}: $bundleNames."
            )
        }

        val bundle = get("$PUBLIC_ASSETS_DIR/${bundleNames.single()}")
        if (!bundle.isFile) {
            throw PatchException("Main bundle ${bundle.name} not found in $PUBLIC_ASSETS_DIR.")
        }

        val original = bundle.readText(Charsets.UTF_8)
        val patched = BUNDLE_REWRITES.fold(original) { text, rewrite ->
            val occurrences = countOccurrences(text, rewrite.anchor)
            check(occurrences == 1) {
                "Expected exactly 1 occurrence of `${rewrite.anchor}` " +
                    "(${rewrite.description}) in ${bundle.name} but found $occurrences. " +
                    "The patch does not match this build."
            }
            text.replace(rewrite.anchor, rewrite.replacement)
        }

        // Post-checks: anchors that must be gone are gone, and every replacement
        // was applied exactly once. (The sign-in fallback intentionally retains
        // its anchor as a substring of the replacement.)
        BUNDLE_REWRITES.forEach { rewrite ->
            if (rewrite.anchorMustBeGone) {
                check(countOccurrences(patched, rewrite.anchor) == 0) {
                    "Anchor `${rewrite.anchor}` (${rewrite.description}) is still present " +
                        "in ${bundle.name} after patching. " +
                        "Aborting instead of shipping a partial patch."
                }
            }
            check(countOccurrences(patched, rewrite.replacement) == 1) {
                "Replacement `${rewrite.replacement}` (${rewrite.description}) was not " +
                    "applied exactly once in ${bundle.name}."
            }
        }

        bundle.writeText(patched, Charsets.UTF_8)
    }
}
