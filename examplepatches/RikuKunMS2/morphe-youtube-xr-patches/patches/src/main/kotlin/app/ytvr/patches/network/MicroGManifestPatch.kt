package app.ytvr.patches.network

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.ytvr.patches.shared.Constants.COMPATIBILITY_YOUTUBE_XR
import org.w3c.dom.Element

/**
 * The identity microG RE is told to present to Google on this build's behalf — the phone-ecosystem
 * known-good triple (G11, xr.24). Google's legacy token endpoint registers exactly this
 * package+signature pair (`com.google.android.youtube` signed with the Google Play YouTube key):
 * the pair upstream ships for phone Morphe/ReVanced (`GmsCoreSupportPatch.kt` writes
 * `fromPackageName` + `24bb24c0…`), and the pair MicroG-issue #3278's stack trace shows an XR
 * identity being refused for (`UNREGISTERED_ON_API_CONSOLE`).
 *
 * Why the XR identity cannot work (all measured): the Puck's stock cert `fd66e259…` is a
 * system-image signing key Google never registered on the OAuth console — and note that the
 * request signature never even carried it: MicroG RE's `PackageUtils.firstSignatureDigest`
 * hardcodes any package ending `.youtube` (both our clone id and the name above) to the phone
 * Google key `24bb24c0…`, so under the old metas Google was asked to accept the *unregistered*
 * pair (youtube.xr + `24bb24c0…`) and refused — the `UNREGISTERED_ON_API_CONSOLE` wall of
 * HANDOFF §3.2. Only the name changes here; the signature it pairs with was always the phone key.
 *
 * Deliberately NOT the `KNOWN_GOOGLE_PACKAGES` map spelling `com.google.android.apps.youtube`
 * (PackageUtils.java:40 in MicroG RE 7.3.1): that entry keys microG-internal signature lookups
 * only; the endpoint, and phone ReVanced in the field, use the Play package name above.
 */
private const val PHONE_PACKAGE_NAME = "com.google.android.youtube"
private const val PHONE_SIGNATURE_SHA1 = "24bb24c05e47e0aefa68a58a766179d9b613a600"

/** Daydream YouTube VR package and certificate. Bound natively to ANDROID_VR (client 28). */
private const val VR_PACKAGE_NAME = "com.google.android.apps.youtube.vr"
private const val VR_SIGNATURE_SHA1 = "0cf9830f4b0d65703d4160d4e90e708ee8262a2e"

/** The historical XR metas (xr.19–xr.23). Selecting them via the options re-docks sign-in tokens
 *  (Google refuses the pair — see above) but restores the exact GMS-side identity playback was
 *  verified under since xr.6, which makes it the one-line rollback if G11 regresses GASS/
 *  phenotype/droidguard/potokens binds on a future build. */
private const val XR_PACKAGE_NAME = "com.google.android.apps.youtube.xr"
private const val XR_SIGNATURE_SHA1 = "fd66e25902dc7204d134f6d119520fe1de47cfd2"

private const val MICROG_PACKAGE = "app.revanced.android.gms"

/**
 * Tells microG it may present this clone as Google-signed, and AS WHICH IDENTITY (G11).
 *
 * Manifest half of "Use microG GmsCore", same channel as upstream's `gmsCoreSupportResourcePatch`:
 * application meta-data telling ReVanced microG the *original* package name whose signature to
 * spoof, and its Google certificate hash. Without it, microG sees the clone's real package with a
 * non-Google signature and refuses the flows that gate on caller identity (the same class of
 * refusal this bundle exists to route around).
 *
 * What these metas DO control (verified against MicroG RE 7.3.1 sources): the caller identity in
 * every `PackageSpoofUtils`-based grant path — most importantly the identity `AuthManager` puts on
 * the legacy token request (`AuthManager.java:87` re-applies the spoof at request build on BOTH
 * token routes, so the binder `GetToken` path missing upstream's override options is covered).
 * What they do NOT touch: YouTube's Innertube client type (`ANDROID_VR`), user-agent, spatial UI,
 * and — because our package ends `.youtube` — microG's account/enumeration gates, which hardcode
 * the phone key for that suffix before metas are consulted (so the xr.20–23 provider enumeration
 * is identity-independent and survives either option value).
 *
 * The two options default to the phone pair; blank/null falls back to it (an empty spoof would be
 * worse than either value). Do NOT key these options `packageName` — Manager treats that key as a
 * package renamer.
 *
 * What the XR manifest does **not** need from upstream's manifest pass, each verified against
 * `aapt2 dump xmltree` of the stock base: no C2DM receiver or permissions exist at all (the XR
 * build ships without GCM plumbing, so the `com.google.android.c2dm` rewrite has nothing to act
 * on), and the Phenotype update-broadcast permission stays unrenamed because the installed microG
 * neither declares nor sends it (zero hits in its dumpsys). The clone patch already renames the
 * package attribute, the declared custom permissions
 * (`…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) and provider authorities.
 */
@Suppress("unused")
val microGManifestPatch = resourcePatch(
    name = "Use microG GmsCore (manifest)",
    description = "Adds the ReVanced microG spoofing metadata (spoofed Google package name + " +
        "certificate hash, default: the Daydream YouTube VR pair bound to ANDROID_VR client 28 " +
        "that Google's token endpoint accepts) so microG issues this build real tokens. " +
        "Pair with 'Use microG GmsCore'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_XR)

    val spoofedPackageName by stringOption(
        key = "spoofedPackageName",
        default = VR_PACKAGE_NAME,
        title = "Spoofed Google package name",
    )

    val spoofedSignature by stringOption(
        key = "spoofedSignature",
        default = VR_SIGNATURE_SHA1,
        title = "Spoofed Google signature (SHA-1)",
    )

    execute {
        // A blank identity is the one option value that must never reach the manifest: fall back
        // to the phone pair rather than emit metas microG would read as no spoof at all.
        val packageName = spoofedPackageName?.takeIf { it.isNotBlank() } ?: VR_PACKAGE_NAME
        val signature = spoofedSignature?.takeIf { it.isNotBlank() } ?: VR_SIGNATURE_SHA1
        // Google registers the (package, cert) PAIR, so refuse known-bad combinations loudly
        // instead of shipping a build whose tokens silently die with UNREGISTERED_ON_API_CONSOLE.
        require(
            (packageName == VR_PACKAGE_NAME && signature == VR_SIGNATURE_SHA1) ||
                (packageName == PHONE_PACKAGE_NAME && signature == PHONE_SIGNATURE_SHA1) ||
                (packageName == XR_PACKAGE_NAME && signature == XR_SIGNATURE_SHA1),
        ) {
            "spoofed identity ('$packageName', '$signature') is not a pair Google knows: " +
                "'$VR_PACKAGE_NAME' pairs with '$VR_SIGNATURE_SHA1' (Daydream YouTube VR), " +
                "'$PHONE_PACKAGE_NAME' pairs with '$PHONE_SIGNATURE_SHA1' (phone YouTube), " +
                "and '$XR_PACKAGE_NAME' only with '$XR_SIGNATURE_SHA1' (stock XR) — " +
                "any other combination is a guaranteed UNREGISTERED_ON_API_CONSOLE, refusing"
        }

        // Patcher 2.x hosts may decode on request (the lesson that moved the settings XML work);
        // asking is a no-op where everything is decoded already.
        decode("AndroidManifest.xml")
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: error("AndroidManifest.xml has no <application> element")

            // Package visibility (Android 11+): a targetSdk-37 app only *sees* packages named by
            // its <queries>. The stock manifest queries real Play services (which is why binds to
            // com.google.android.gms resolve in stock), so a redirected clone resolving
            // app.revanced.android.gms gets "not found" for every service and provider unless the
            // microG package is declared too — measured on device 2026-11-20: every bind carried
            // the right pkg=…gms action and AMS still answered "U=0: not found", and the chimera
            // provider lookup failed although PMS lists the authority. ReVanced's own GmsCore
            // resource patch carries the same rule.
            val root = manifest.documentElement
            val queries = (manifest.getElementsByTagName("queries").item(0) as? Element)
                ?: manifest.createElement("queries").also { root.appendChild(it) }
            val visible = (0 until queries.childNodes.length)
                .mapNotNull { queries.childNodes.item(it) as? Element }
                .filter { it.tagName == "package" }
                .map { it.getAttribute("android:name") }
                .toSet()
            if (MICROG_PACKAGE !in visible) {
                val pkg = manifest.createElement("package")
                pkg.setAttribute("android:name", MICROG_PACKAGE)
                queries.appendChild(pkg)
            }

            val existingUsesPermissions = (0 until root.childNodes.length)
                .mapNotNull { root.childNodes.item(it) as? Element }
                .filter { it.tagName == "uses-permission" }
                .map { it.getAttribute("android:name") }
                .toSet()

            fun addUsesPermission(name: String) {
                if (name in existingUsesPermissions) return
                val perm = manifest.createElement("uses-permission")
                perm.setAttribute("android:name", name)
                root.appendChild(perm)
            }

            addUsesPermission("app.revanced.gms.EXTENDED_ACCESS")
            addUsesPermission("android.permission.GET_ACCOUNTS")
            addUsesPermission("android.permission.MANAGE_ACCOUNTS")

            val existingMetaByName = (0 until application.childNodes.length)
                .mapNotNull { application.childNodes.item(it) as? Element }
                .filter { it.tagName == "meta-data" }
                .associateBy { it.getAttribute("android:name") }

            fun putMetaData(name: String, value: String) {
                val elem = existingMetaByName[name]
                if (elem != null) {
                    elem.setAttribute("android:value", value)
                } else {
                    val metaData = manifest.createElement("meta-data")
                    metaData.setAttribute("android:name", name)
                    metaData.setAttribute("android:value", value)
                    application.appendChild(metaData)
                }
            }

            putMetaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME", packageName)
            putMetaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", signature)
            putMetaData("app.revanced.MICROG_PACKAGE_NAME", MICROG_PACKAGE)
        }
    }
}
