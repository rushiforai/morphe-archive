package app.template.patches.daylio

import app.morphe.patcher.Fingerprint

/**
 * Exact descriptor anchors for the supplied Daylio 1.74.0 base.apk
 * (versionCode 297, SHA-256 2c6192699c1506090a3c03b059991e4b544452974e72f406239e68ae8743e478).
 *
 * The body-editing patch deliberately uses descriptor-only fingerprints: after
 * the first application, its own edits remove the original field/string
 * references that would otherwise be required by semantic filters. These
 * descriptors are pinned to the compatible Daylio version and were checked
 * against the 1.74.0 DEX. This makes a second application resolve the same
 * methods and replace them with the same bodies instead of failing on missing
 * original-body anchors.
 *
 * The relevant 1.74.0 semantic map was confirmed in smali:
 * - Lx88;->E:Lw88; is IS_PRO_VERSION_PURCHASED; Lx88;->k1:Lw88; is
 *   IS_PREMIUM_EXPIRED. Lx88;->g reads a key and Lx88;->j writes one.
 * - Lny6;->y()Z is the main premium getter and D(Lu64;)V is the
 *   on-premium-lost callback.
 * - Lbz6;->n()Z is a static copy of the premium getter.
 * - Lu47;->B()Z reads the expired-state flag.
 * - Ly02;->b()V handles the premium-expired event.
 *
 * No PairIP classes or libpairipcore.so were found in the supplied APKM.
 */

/** Main premium-state getter: reads IS_PRO_VERSION_PURCHASED. */
internal object PremiumStatusFingerprint : Fingerprint(
    definingClass = "Lny6;",
    name = "y",
    returnType = "Z",
    parameters = emptyList(),
)

/** Static copy of the premium-state getter. */
internal object PremiumStatusStaticFingerprint : Fingerprint(
    definingClass = "Lbz6;",
    name = "n",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
)

/** Billing callback for premium loss. */
internal object PreventPremiumRevokeFingerprint : Fingerprint(
    definingClass = "Lny6;",
    name = "D",
    returnType = "V",
    parameters = listOf("Lu64;"),
)

/** Getter for IS_PREMIUM_EXPIRED. */
internal object PremiumExpiredGetterFingerprint : Fingerprint(
    definingClass = "Lu47;",
    name = "B",
    returnType = "Z",
    parameters = emptyList(),
)

/** Premium-expired callback. */
internal object PremiumExpiredSetterFingerprint : Fingerprint(
    definingClass = "Ly02;",
    name = "b",
    returnType = "V",
    parameters = emptyList(),
)
