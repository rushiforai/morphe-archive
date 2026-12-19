package app.ytvr.patches.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import app.ytvr.patches.shared.Constants.COMPATIBILITY_YOUTUBE_XR
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val GMS_PACKAGE = "com.google.android.gms"
private const val MICROG_PACKAGE = "app.revanced.android.gms"

/**
 * Every Play-services literal XR actually contains whose **renamed `app.revanced.…` variant is
 * registered by the ReVanced microG installed on the target device** — computed by intersecting
 * the full const-string inventory of the stock 1.91.10 dex with the `dumpsys package` registration
 * set of `app.revanced.android.gms` (2026-11-20), not copied blind. Each entry is therefore known
 * to exist (the rewrite *requires* its match: a version bump that drops one fails loudly instead
 * of silently half-redirecting) and known to be answered on the other side.
 *
 * Deliberate exclusions, each measured the same way:
 *  - `com.google.android.gms.ads.identifier.service.START` and `…gms.ui.UNPACKING_REDIRECT` —
 *    microG registers these under their **original** names; renaming would unmatch them.
 *  - bare `"com.google"` and the Google *app* packages (docs/maps/talkback/vrcore…) — upstream's
 *    vendor-id rewrite exists for GNP, whose anchor strings do not exist in this dex; here the
 *    same rule would corrupt installer-identity checks instead.
 *  - `com.google.android.gms.version` and Firebase/dynamite/protobuf namespaces — metadata keys
 *    and Java class names, not bind targets.
 *
 * This set supersedes the first attempt's hand-built site list: it covers the same seven direct
 * sites (they all consume the exact `"com.google.android.gms"` package literal) plus the service
 * actions the supervisor actually binds (`gass.START` and friends, read out of each client's
 * `d()` override), which the earlier package-only scan missed.
 */
private val REWRITE_LITERALS = setOf(
    GMS_PACKAGE, // -> app.revanced.android.gms (the bind package itself)
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.droidguard.service.START",
    "com.google.android.gms.feedback.internal.IFeedbackService",
    "com.google.android.gms.fileprovider",
    "com.google.android.gms.fonts",
    "com.google.android.gms.gass.START",
    "com.google.android.gms.phenotype",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.potokens.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gms.usagereporting.service.START",
    "com.google.android.gsf.gservices",
    "com.google.android.location.internal.GoogleLocationManagerService.START",
    "com.google.android.mobstore.service.START",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
    "com.google.iid.TOKEN_REQUEST",
)

/**
 * The provider-authority members of [REWRITE_LITERALS]: a `content://<authority>/…` literal is
 * built by `Uri.parse` in places like the supervisor's dynamic-lookup `Uri` helper, so the same
 * rename has to reach URI strings too (upstream's rule, ported).
 */
private val AUTHORITY_PREFIXES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fileprovider",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
)

/**
 * Upstream's `GooglePlayUtilityFingerprint` shape (Morphe `shared/misc/gms/Fingerprints.kt`),
 * measured to match on XR: the stock decode's method is the class's
 * `static public int isGooglePlayServicesAvailable(Context, int)` holding exactly those three
 * literals (XR `smali_classes2/haj`). Forced to SUCCESS(0) first, *before* the literal rewrites —
 * upstream's order, which the fingerprint's own match string depends on.
 */
private val availabilityFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
    strings = listOf("MetadataValueReader", "This should never happen.", GMS_PACKAGE),
)

/** Upstream's `ServiceCheckFingerprint` (`returnEarly()`): same file, `static public void (Context, int)`. */
private val serviceCheckFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "V",
    strings = listOf("Google Play Services not available"),
)

/**
 * Binds Play-services to the ReVanced microG beside the Play services the Puck keeps.
 *
 * Why this exists: the real Play services verifies the *requesting* APK's signing hash
 * (GASS `PackageVerificationRslt`) and refuses a locally-signed clone, and stock clients make
 * that refusal fatal at the first video. The device already runs ReVanced microG
 * (`app.revanced.android.gms`, version code 255070313 — new enough for every client check),
 * which performs no such verification. This is a port of the official Morphe/ReVanced
 * "GmsCore support" recipe, adapted where the XR build genuinely differs, with every rewrite
 * member device-verified (see [REWRITE_LITERALS] for the method and the exclusions).
 *
 * What the port takes from upstream: the exact-const-string replacement engine, the
 * `content://` authority rule, and the two availability-method early-returns.
 * What it leaves out, each with measured cause: GNP registration retarget (anchor strings absent
 * in XR), the prime-method id rewrite (its `fromPackageName` constant does not exist in XR), the
 * dynamic-lookup gate (untouched by upstream and not needed here — the chimera lookup authority is
 * itself rewritten, so the lookup resolves to microG's own provider, or fails into the
 * action+package fallback, which carries the rewritten package either way), upstream's extension
 * (`checkGmsCore` battery-optimization prompt), and its settings-hub row. Manifest-side spoofing
 * metadata lives in [microGManifestPatch].
 *
 * Quest parity note: a Play-services-less bind path is not exotic for this app — on Quest it is
 * the only path, and this bundle's VR parent plays there; refused or missing services (GASS,
 * dynamite modules) end up graceful, and the companion "Bypass package verification" patch stays
 * as the safety net for anything these literals do not cover.
 */
@Suppress("unused")
val microGGmsCorePatch = bytecodePatch(
    name = "Use microG GmsCore",
    description = "Routes Play-services binds to ReVanced MicroG " +
        "(app.revanced.android.gms), which does not refuse this build's signature. Requires that " +
        "microG installed. The device's real Play services stays untouched for everything else.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_XR)

    execute {
        // Upstream order: make the availability checks succeed first (their fingerprints read the
        // original literals this pass is about to rename), then rewrite.
        availabilityFingerprint.method.returnEarly(0)
        serviceCheckFingerprint.method.returnEarly()

        fun replaceExact(from: String, to: String) {
            string(from).matchAllMethodIndicesForEach(requireMatches = true) { index ->
                val instruction = implementation!!.instructions[index] as OneRegisterInstruction
                replaceInstruction(
                    index,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        instruction.registerA,
                        ImmutableStringReference(to),
                    ),
                )
            }
        }

        // Each member is measured present in 1.91.10 (the inventory intersection), so a vanished
        // literal fails this patch loudly on a future version rather than half-redirecting.
        for (literal in REWRITE_LITERALS) {
            replaceExact(literal, "app.revanced" + literal.removePrefix("com.google"))
        }

        // content://<authority>/… URIs (dynamic-lookup helper and friends).
        string("content://", StringComparisonType.STARTS_WITH)
            .matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val instruction = implementation!!.instructions[index] as ReferenceInstruction
                val text = (instruction.reference as StringReference).string
                val authority = AUTHORITY_PREFIXES.firstOrNull { text.startsWith("content://$it") }
                    ?: return@matchAllMethodIndicesForEach
                replaceInstruction(
                    index,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        (instruction as OneRegisterInstruction).registerA,
                        ImmutableStringReference(
                            text.replaceFirst(
                                "content://$authority",
                                "content://app.revanced${authority.removePrefix("com.google")}",
                            ),
                        ),
                    ),
                )
            }
    }
}
