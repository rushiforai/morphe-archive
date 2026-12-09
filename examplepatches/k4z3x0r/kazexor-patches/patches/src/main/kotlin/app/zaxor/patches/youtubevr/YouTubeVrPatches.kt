// patches/src/main/kotlin/app/zaxor/patches/youtubevr/YouTubeVrPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 11 Non-Root Zero-R8 Patches for YouTube VR X0R
// GPL-3.0 credits: commit-regrets/morphe-youtube-vr-patches, MorpheApp

package app.zaxor.patches.youtubevr

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.CATEGORY_NETWORK
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.CATEGORY_SETTINGS
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.COMPATIBILITY_YOUTUBE_VR
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.CORE_CLASS
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.EXTENSION_FILE
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.PACKAGE_NAME
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.SUPPORTED_APP_VERSION
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.VERSION_NAME_OVERRIDE_KEY
import app.zaxor.patches.youtubevr.shared.YouTubeVrFeatureId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

internal fun vrLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun ClassDef.hasStringLiteral(needle: String): Boolean =
    methods.any { m ->
        m.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                ((insn as ReferenceInstruction).reference as? StringReference)?.string == needle
        } == true
    }

private fun Method.callsOn(owner: String, methodName: String): Boolean =
    implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == owner && ref.name == methodName
    } == true

private fun Method.findReturnedStaticField(): FieldReference? {
    val insns = implementation?.instructions?.toList() ?: return null
    val fields = insns.mapIndexedNotNull { idx, insn ->
        if (insn.opcode != Opcode.SGET_OBJECT) return@mapIndexedNotNull null
        val field = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapIndexedNotNull null
        val reg = (insn as? OneRegisterInstruction)?.registerA ?: return@mapIndexedNotNull null
        val returned = insns.drop(idx + 1).take(2).any { next ->
            next.opcode == Opcode.RETURN_OBJECT && (next as? OneRegisterInstruction)?.registerA == reg
        }
        field.takeIf { returned }
    }.distinctBy { it.toString() }
    return fields.singleOrNull()
}

private fun resolveVrAppOnCreate(): MutableMethod {
    var candidate: ClassDef? = null
    classDefForEach { cls ->
        if ((cls.type.contains("YouTubeVr") || cls.type.contains("VrApplication") || cls.type.contains("Application")) &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) {
            if (candidate == null || cls.type.contains("youtube")) candidate = cls
        }
    }
    val chosen = candidate ?: throw PatchException("YouTube VR: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

internal fun markVrFeatureApplied(featureId: String) {
    val onCreate = resolveVrAppOnCreate()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// ---------------------------------------------------------------------------
// Zero-R8 Structural Fingerprints
// ---------------------------------------------------------------------------
internal object VrAdBreakRendererFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    filters = listOf(methodCall(smali = "Ljava/util/PriorityQueue;-><init>(ILjava/util/Comparator;)V")),
)

internal object VrAdBreakRequestFingerprint : Fingerprint(
    strings = listOf("Exception when trying to request AdBreakResponseModel: %s"),
    custom = { method, _ -> method.returnType.first().let { it == 'L' || it == '[' } },
)

internal object VrPlayerBytesSlotFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, classDef ->
        method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().startsWith("L") &&
            classDef.hasStringLiteral("AdCpn is null or empty for CISA scheduling") &&
            method.callsOn("Lj$/util/Optional;", "isPresent")
    },
)

internal object VrPlayerBytesAdLayoutFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("Bootstrapped layout construction resulted in non PlayerBytesLayout. PlayerAds count: "),
)

internal object VrCuePointListFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/media/interfaces/CuePointDataProviderWrapper\$NativeCallback;",
    name = "onCuepointList",
    parameters = listOf("[B"),
    returnType = "V",
)

internal object VrCronetEngineBuilderFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("youtubei.googleapis.com"),
    filters = listOf(
        literal(1),
        methodCall(
            smali = "Lorg/chromium/net/ExperimentalCronetEngine\$Builder;->enableQuic(Z)Lorg/chromium/net/ExperimentalCronetEngine\$Builder;",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object VrAppVersionFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(VERSION_NAME_OVERRIDE_KEY),
)

internal object VrAppVersionCodeFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    custom = { _, classDef -> classDef.hasStringLiteral(VERSION_NAME_OVERRIDE_KEY) },
)

internal object VrDefaultUserAgentFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf(" (Linux; U; Android "),
    filters = listOf(methodCall(smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;")),
)

// ---------------------------------------------------------------------------
// 1. Extension (YouTube VR X0R Base Extension & Aurora Hub)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrExtensionPatch = patch(
    name = "Extension",
    description = "Injects the YouTube VR X0R extension runtime and Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center) via zaxor-youtubevr://settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        val onCreate = resolveVrAppOnCreate()
        onCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )

        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length == 0) return@use
            val appEl = apps.item(0) as Element
            var hasSettings = false
            val acts = appEl.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val act = acts.item(i) as Element
                val name = act.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_CLASS) hasSettings = true
                if (name.contains("MainActivity") || name.contains("VrActivity")) {
                    val filter = doc.createElement("intent-filter")
                    filter.appendChild(doc.createElement("action").apply { setAttribute("android:name", "android.intent.action.VIEW") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.BROWSABLE") })
                    filter.appendChild(doc.createElement("data").apply {
                        setAttribute("android:scheme", "zaxor-youtubevr")
                        setAttribute("android:host", "settings")
                    })
                    act.appendChild(filter)
                }
            }
            if (!hasSettings) {
                appEl.appendChild(
                    doc.createElement("activity").apply {
                        setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
                        setAttribute("android:exported", "false")
                        setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                        setAttribute("android:configChanges", "orientation|screenSize|smallestScreenSize|screenLayout|uiMode|locale|layoutDirection")
                    },
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Hide Ads (5 Zero-R8 Structural Hooks + Live Toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrHideAdsPatch = patch(
    name = "Hide ads",
    description = "Hides pre-roll, mid-roll, post-roll, PlayerBytes, and SABR cue-point video ads using zero-R8 structural hooks. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.HIDE_ADS)

        VrAdBreakRendererFingerprint.methodOrNull?.let { m ->
            val emptyField = m.findReturnedStaticField()
            if (emptyField != null && vrLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "adBreakRenderer"
                        invoke-static { v0 }, $CORE_CLASS->isHideAdsActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :vr_allow_breaks
                        sget-object v0, $emptyField
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("vr_allow_breaks", orig),
                )
            }
        }

        VrAdBreakRequestFingerprint.methodOrNull?.let { m ->
            if (vrLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "adBreakRequest"
                        invoke-static { v0 }, $CORE_CLASS->isHideAdsActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :vr_allow_ad_req
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("vr_allow_ad_req", orig),
                )
            }
        }

        VrPlayerBytesSlotFingerprint.methodOrNull?.let { m ->
            if (vrLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "playerBytesSlot"
                        invoke-static { v0 }, $CORE_CLASS->isHideAdsActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :vr_allow_pb_slot
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("vr_allow_pb_slot", orig),
                )
            }
        }

        VrPlayerBytesAdLayoutFingerprint.methodOrNull?.let { m ->
            if (vrLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "playerBytesLayout"
                        invoke-static { v0 }, $CORE_CLASS->isHideAdsActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :vr_allow_pb_layout
                        return-void
                    """.trimIndent(),
                    ExternalLabel("vr_allow_pb_layout", orig),
                )
            }
        }

        VrCuePointListFingerprint.methodOrNull?.let { m ->
            if (vrLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "cuepointList"
                        invoke-static { v0 }, $CORE_CLASS->isHideAdsActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :vr_allow_cuepoints
                        return-void
                    """.trimIndent(),
                    ExternalLabel("vr_allow_cuepoints", orig),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. SponsorBlock
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrSponsorBlockPatch = patch(
    name = "SponsorBlock",
    description = "Enables SponsorBlock segment skipping controls in the YouTube VR X0R headset hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)
    execute { markVrFeatureApplied(YouTubeVrFeatureId.SPONSORBLOCK) }
}

// ---------------------------------------------------------------------------
// 4. Default Video Quality (Up to 8K)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrDefaultQualityPatch = patch(
    name = "Default video quality",
    description = "Starts every VR video at a preferred resolution cap (0=Auto, 1080, 1440, 2160, 4320 for 8K).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    val defaultQualityHeight by intOption(
        key = "defaultQualityHeight",
        default = 0,
        title = "Preferred quality height (0 = Auto, 2160 = 4K, 4320 = 8K)",
        description = "Maximum starting resolution height in pixels.",
    )

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.DEFAULT_VIDEO_QUALITY)
        val h = (defaultQualityHeight ?: 0).coerceIn(0, 4320)
        val onCreate = resolveVrAppOnCreate()
        onCreate.addInstructions(
            0,
            """
                const/16 v0, $h
                invoke-static { v0 }, $CORE_CLASS->setPreferredQualityHeight(I)V
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 5. QUIC (HTTP/3) Switch
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrQuicPatch = patch(
    name = "QUIC (HTTP/3)",
    description = "Adds an in-headset switch for Cronet QUIC (HTTP/3 over UDP). Disable on networks throttling UDP 443 to force TCP/TLS.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_NETWORK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    val enableQuic by booleanOption(
        key = "enableQuic",
        default = true,
        title = "QUIC (HTTP/3)",
        description = "Default state for Cronet QUIC transport.",
    )

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.QUIC_HTTP3)
        val seed = if (enableQuic == false) "0x0" else "0x1"
        resolveVrAppOnCreate().addInstructions(
            0,
            """
                const/4 v0, $seed
                sput-boolean v0, $CORE_CLASS->quicBuildDefault:Z
            """.trimIndent(),
        )

        VrCronetEngineBuilderFingerprint.methodOrNull?.let { m ->
            val matches = VrCronetEngineBuilderFingerprint.instructionMatches
            if (matches.size >= 3) {
                val litIdx = matches[0].index
                val moveResIdx = matches[2].index
                val reg = m.getInstruction<OneRegisterInstruction>(litIdx).registerA
                m.replaceInstruction(litIdx, "invoke-static {}, $CORE_CLASS->isQuicEnabled()Z")
                m.addInstructions(litIdx + 1, "move-result v$reg")
                m.addInstructions(moveResIdx + 2, "const/4 v$reg, 0x1")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Remove Viewer Discretion Dialog
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrViewerDiscretionPatch = patch(
    name = "Remove viewer discretion dialog",
    description = "Auto-accepts the viewer discretion dialog on eligible videos without bypassing age restrictions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)
    execute { markVrFeatureApplied(YouTubeVrFeatureId.VIEWER_DISCRETION) }
}

// ---------------------------------------------------------------------------
// 7. Spoof App Version
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrSpoofAppVersionPatch = patch(
    name = "Spoof app version",
    description = "Overrides the reported app version name and code sent to YouTube VR servers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_NETWORK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    val spoofedVersionName by stringOption(
        key = "spoofedVersionName",
        default = SUPPORTED_APP_VERSION,
        title = "Spoofed version name",
        description = "Version name to advertise (default: $SUPPORTED_APP_VERSION).",
    )

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.SPOOF_APP_VERSION)
        val rawVer = spoofedVersionName?.trim().takeUnless { it.isNullOrEmpty() } ?: SUPPORTED_APP_VERSION
        val escaped = rawVer.replace("\\", "\\\\").replace("\"", "\\\"")

        VrAppVersionFingerprint.methodOrNull?.addInstructions(
            0,
            """
                const-string v0, "$escaped"
                return-object v0
            """.trimIndent(),
        )

        val parts = rawVer.split(".")
        val code = (parts.getOrNull(0)?.toIntOrNull() ?: 1) * 10_000_000 +
            (parts.getOrNull(1)?.toIntOrNull() ?: 92) * 100_000 +
            (parts.getOrNull(2)?.toIntOrNull() ?: 11) * 1_000
        VrAppVersionCodeFingerprint.methodOrNull?.addInstructions(
            0,
            """
                const v0, $code
                return v0
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 8. Spoof Package Name in User-Agent
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrSpoofUserAgentPatch = patch(
    name = "Spoof package name in User-Agent",
    description = "Reports the official YouTube VR package name in Cronet User-Agent headers on side-by-side clones.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_NETWORK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    val spoofedPackageName by stringOption(
        key = "spoofedPackageName",
        default = PACKAGE_NAME,
        title = "Spoofed package name",
        description = "Package name reported in User-Agent headers.",
    )

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.SPOOF_UA_PACKAGE)
        val pkg = (spoofedPackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: PACKAGE_NAME)
            .replace("\\", "\\\\").replace("\"", "\\\"")

        VrDefaultUserAgentFingerprint.methodOrNull?.let { m ->
            val matchIdx = VrDefaultUserAgentFingerprint.instructionMatches.firstOrNull()?.index ?: return@let
            val reg = m.getInstruction<OneRegisterInstruction>(matchIdx + 1).registerA
            m.replaceInstruction(matchIdx, "const-string v$reg, \"$pkg\"")
            m.replaceInstruction(matchIdx + 1, "nop")
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Patch Settings (In-Headset Hub Entry)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrPatchSettingsPatch = patch(
    name = "Patch settings",
    description = "Exposes the in-headset Aurora X0R Patch Settings & SponsorBlock configuration screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_SETTINGS)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)
    execute { markVrFeatureApplied(YouTubeVrFeatureId.PATCH_SETTINGS_HUB) }
}

// ---------------------------------------------------------------------------
// 10. App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrAppNamePatch = patch(
    name = "App name",
    description = "Changes the app name displayed in the Meta Quest library and App Info.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_NETWORK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "YouTube VR X0R",
        title = "App name",
        description = "Library display name.",
    )

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "YouTube VR X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// ---------------------------------------------------------------------------
// 11. Install as Clone (Default ON for Horizon OS Safety)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeVrInstallAsClonePatch = patch(
    name = "Install as clone",
    description = "Installs YouTube VR X0R alongside the Horizon Store YouTube VR app under a separate package name.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_NETWORK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.google.android.apps.youtube.vr.x0r",
        title = "Clone package name",
        description = "Target package name for side-by-side Meta Quest install.",
    )

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.INSTALL_AS_CLONE)
        val newPkg = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() }
            ?: "com.google.android.apps.youtube.vr.x0r"
        if (!PKG_REGEX.matches(newPkg) || newPkg == PACKAGE_NAME) {
            throw PatchException("YouTube VR: Invalid clone package name '$newPkg'.")
        }
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("package", newPkg)
            val all = doc.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val el = all.item(i) as Element
                val tag = el.tagName
                val attrs = el.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j) as Attr
                    val v = attr.value
                    when {
                        attr.name == "android:authorities" && v.contains(PACKAGE_NAME) ->
                            attr.value = v.replace(PACKAGE_NAME, newPkg)
                        (tag == "permission" || tag == "uses-permission") &&
                            attr.name == "android:name" && v.startsWith("$PACKAGE_NAME.") ->
                            attr.value = v.replaceFirst(PACKAGE_NAME, newPkg)
                        attr.name == "android:name" && v.startsWith(".") ->
                            attr.value = PACKAGE_NAME + v
                    }
                }
            }
        }
    }
}
