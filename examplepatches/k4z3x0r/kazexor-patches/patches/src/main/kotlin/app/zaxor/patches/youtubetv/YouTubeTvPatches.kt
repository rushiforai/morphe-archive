// patches/src/main/kotlin/app/zaxor/patches/youtubetv/YouTubeTvPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 12 Non-Root Patches for YouTube for Android TV X0R
// GPL-3.0 credits: BIRDY141/Birdy-Patches, KyVexo/farotv-patches, ajstrick81/morphe-androidtv-patches, ysamjo/morphe-patches

package app.zaxor.patches.youtubetv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.CATEGORY_SETTINGS
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.COMPATIBILITY_YOUTUBE_TV
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.CORE_CLASS
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.EXTENSION_FILE
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.EXTENSION_PREFIX
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.PACKAGE_NAME
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.youtubetv.shared.YouTubeTvFeatureId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private const val OBSERVER_CLASS = "Ldev/cobalt/shell/StartupGuardNavigationObserver;"
private const val COBALT_ACTIVITY = "Ldev/cobalt/coat/CobaltActivity;"
private const val WEB_CONTENTS = "Lcobalt/org/chromium/content_public/browser/WebContents;"
private const val NAVIGATION_HANDLE = "Lcobalt/org/chromium/content_public/browser/NavigationHandle;"
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

internal fun tvLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveYouTubeTvAppOnCreate(): MutableMethod {
    var candidate: ClassDef? = null
    classDefForEach { cls ->
        if (cls.type.endsWith("TvRoot_Application;") ||
            cls.type == "Lcom/google/android/apps/youtube/tv/application/TvApplication;"
        ) {
            if (cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }) {
                candidate = cls
            }
        }
    }
    if (candidate == null) {
        classDefForEach { cls ->
            if (candidate == null &&
                cls.type.contains("Application") &&
                cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            ) {
                candidate = cls
            }
        }
    }
    val chosen = candidate ?: throw PatchException("YouTube TV: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

internal fun markYouTubeTvFeatureApplied(featureId: String) {
    val onCreate = resolveYouTubeTvAppOnCreate()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal object TvObserverCtorFingerprint : Fingerprint(
    definingClass = OBSERVER_CLASS,
    name = "<init>",
    parameters = listOf(WEB_CONTENTS),
)

internal object TvObserverFinishNavFingerprint : Fingerprint(
    definingClass = OBSERVER_CLASS,
    name = "didFinishNavigationInPrimaryMainFrame",
    returnType = "V",
    parameters = listOf(NAVIGATION_HANDLE),
)

internal object TvObserverRedirectNavFingerprint : Fingerprint(
    definingClass = OBSERVER_CLASS,
    name = "didRedirectNavigation",
    returnType = "V",
    parameters = listOf(NAVIGATION_HANDLE),
)

internal object TvCobaltOnCreateFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object TvDispatchKeyToImeFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "dispatchKeyEventToIme",
    returnType = "Z",
    parameters = listOf("I", "I"),
)

// ---------------------------------------------------------------------------
// 1. YouTube TV X0R Settings Hub & Cobalt JS Bridge
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvSettingsMenuPatch = patch(
    name = "YouTube TV X0R Settings Hub & Cobalt Bridge",
    description = "Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center, D-pad friendly cards) and hooks Cobalt's StartupGuardNavigationObserver for JS injection via zaxor-youtubetv://settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        val onCreate = resolveYouTubeTvAppOnCreate()
        onCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )

        // Hook CobaltActivity.onCreate
        TvCobaltOnCreateFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $CORE_CLASS->setActivity(Landroid/app/Activity;)V",
        )

        // Hook StartupGuardNavigationObserver for Cobalt WebContents JS injection
        TvObserverCtorFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $CORE_CLASS->setWebContents(Ljava/lang/Object;)V",
        )

        listOf(TvObserverFinishNavFingerprint, TvObserverRedirectNavFingerprint).forEach { fp ->
            fp.methodOrNull?.apply {
                val dropIndices = instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                            (ref.name == "observe" && ref.parameterTypes.singleOrNull()?.toString() == WEB_CONTENTS) ||
                                (ref.name == "destroy" && ref.parameterTypes.isEmpty() && ref.returnType == "V")
                        }
                }.map { it.index }
                dropIndices.reversed().forEach { idx -> removeInstruction(idx) }
            }
        }

        TvObserverFinishNavFingerprint.methodOrNull?.let { m ->
            if (tvLocalRegs(m) >= 1) {
                m.addInstructions(
                    0,
                    """
                        const-string v0, "didFinishNavigation"
                        invoke-static { v0 }, $CORE_CLASS->onPageEvent(Ljava/lang/String;)V
                    """.trimIndent(),
                )
            }
            val observerCls = TvObserverFinishNavFingerprint.classDef
            if (observerCls.methods.none { it.name == "primaryMainDocumentElementAvailable" }) {
                observerCls.methods.add(
                    ImmutableMethod(
                        observerCls.type,
                        "primaryMainDocumentElementAvailable",
                        emptyList(),
                        "V",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                const-string v0, "documentElementAvailable"
                                invoke-static { v0 }, $CORE_CLASS->onPageEvent(Ljava/lang/String;)V
                                return-void
                            """.trimIndent(),
                        )
                    },
                )
            }
            if (observerCls.methods.none { it.name == "titleWasSet" }) {
                observerCls.methods.add(
                    ImmutableMethod(
                        observerCls.type,
                        "titleWasSet",
                        listOf(ImmutableMethodParameter("Ljava/lang/String;", null, null)),
                        "V",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(3),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                invoke-static/range { p1 .. p1 }, $CORE_CLASS->onTitle(Ljava/lang/String;)V
                                return-void
                            """.trimIndent(),
                        )
                    },
                )
            }
        }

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
                if (name.endsWith("MainActivity") || name.endsWith("ShellActivity")) {
                    val filter = doc.createElement("intent-filter")
                    filter.appendChild(doc.createElement("action").apply { setAttribute("android:name", "android.intent.action.VIEW") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.BROWSABLE") })
                    filter.appendChild(doc.createElement("data").apply {
                        setAttribute("android:scheme", "zaxor-youtubetv")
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
// 2. Skip Video & Banner Ads (Cobalt JS)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvAdBlockPatch = patch(
    name = "Skip video & banner ads (Cobalt JS)",
    description = "Strips adPlacements, playerAds, and adSlots inside YouTube for Android TV's Cobalt web runtime. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markYouTubeTvFeatureApplied(YouTubeTvFeatureId.AD_BLOCK_SCRIPTS) }
}

// ---------------------------------------------------------------------------
// 3. SponsorBlock Auto-Skip
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvSponsorBlockPatch = patch(
    name = "SponsorBlock auto-skip",
    description = "Enables SponsorBlock segment auto-skipping inside the YouTube for Android TV Cobalt script bridge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markYouTubeTvFeatureApplied(YouTubeTvFeatureId.SPONSORBLOCK_TV) }
}

// ---------------------------------------------------------------------------
// 4. Hide Shorts Shelf
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvHideShortsPatch = patch(
    name = "Hide Shorts shelf",
    description = "Filters Shorts shelves (reelShelfRenderer) out of Android TV browse feeds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markYouTubeTvFeatureApplied(YouTubeTvFeatureId.HIDE_SHORTS_SHELF) }
}

// ---------------------------------------------------------------------------
// 5. Background Audio Playback
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvBackgroundPlayPatch = patch(
    name = "Background audio playback",
    description = "Keeps YouTube TV audio running when switching away from the app. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markYouTubeTvFeatureApplied(YouTubeTvFeatureId.BACKGROUND_PLAY) }
}

// ---------------------------------------------------------------------------
// 6. Picture-in-Picture Mode
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvPipPatch = patch(
    name = "Picture-in-Picture mode",
    description = "Enables Android TV Picture-in-Picture (16:9) on MainActivity when pressing Home during playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.PICTURE_IN_PICTURE)
        val reqConfig = listOf("screenSize", "smallestScreenSize", "screenLayout", "orientation")
        document("AndroidManifest.xml").use { doc ->
            val acts = doc.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val act = acts.item(i) as Element
                val name = act.getAttribute("android:name")
                if (name.contains("MainActivity") || name.contains("StandalonePlayerActivity")) {
                    act.setAttribute("android:supportsPictureInPicture", "true")
                    act.setAttribute("android:resizeableActivity", "true")
                    val existing = act.getAttribute("android:configChanges")
                        .split("|").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
                    existing.addAll(reqConfig)
                    act.setAttribute("android:configChanges", existing.joinToString("|"))
                }
            }
        }

        TvCobaltOnCreateFingerprint.classDefOrNull?.let { cobaltCls ->
            val leave = cobaltCls.methods.firstOrNull {
                it.name == "onUserLeaveHint" && it.parameters.isEmpty() && it.returnType == "V"
            }
            if (leave != null) {
                leave.addInstruction(0, "invoke-static/range { p0 .. p0 }, $CORE_CLASS->onUserLeaveHint(Landroid/app/Activity;)V")
            } else {
                val superType = cobaltCls.superclass ?: "Landroid/app/Activity;"
                cobaltCls.methods.add(
                    ImmutableMethod(
                        cobaltCls.type,
                        "onUserLeaveHint",
                        emptyList(),
                        "V",
                        AccessFlags.PUBLIC.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                invoke-super { p0 }, $superType->onUserLeaveHint()V
                                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onUserLeaveHint(Landroid/app/Activity;)V
                                return-void
                            """.trimIndent(),
                        )
                    },
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Fix Volume Keys (Android fallback instead of Cobalt IME)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvFixVolumeKeysPatch = patch(
    name = "Fix volume keys",
    description = "Routes remote volume up/down/mute keys to Android instead of Cobalt's web IME. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.FIX_VOLUME_KEYS)
        TvDispatchKeyToImeFingerprint.methodOrNull?.let { m ->
            if (tvLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $CORE_CLASS->shouldInterceptVolumeKey(I)Z
                        move-result v0
                        if-eqz v0, :tv_keep_ime_key
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("tv_keep_ime_key", orig),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 8. Disable Start on Boot
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvDisableStartOnBootPatch = patch(
    name = "Disable start on boot",
    description = "Removes BOOT_COMPLETED intent-filter actions so YouTube TV does not start automatically when the TV boots.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.DISABLE_START_ON_BOOT)
        val bootActions = setOf(
            "android.intent.action.BOOT_COMPLETED",
            "android.intent.action.LOCKED_BOOT_COMPLETED",
            "android.intent.action.QUICKBOOT_POWERON",
        )
        document("AndroidManifest.xml").use { doc ->
            val actions = doc.getElementsByTagName("action")
            val drop = mutableListOf<Element>()
            for (i in 0 until actions.length) {
                val el = actions.item(i) as Element
                if (el.getAttribute("android:name") in bootActions) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Performance Diagnostics HUD
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvDiagnosticsPatch = patch(
    name = "Performance diagnostics HUD",
    description = "Optional live diagnostic flag for monitoring Cobalt JS bridge and playback state.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markYouTubeTvFeatureApplied(YouTubeTvFeatureId.DIAGNOSTICS_OVERLAY) }
}

// ---------------------------------------------------------------------------
// 10. GmsCore Support (MicroG-RE Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvGmsCoreSupportPatch = patch(
    name = "GmsCore support (MicroG)",
    description = "Opt-in package and authority rewrite for MicroG-RE / GmsCore sign-in on YouTube for Android TV.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = "app.revanced",
        title = "GmsCore vendor group ID",
        description = "Vendor prefix for MicroG-RE / GmsCore (default: app.revanced).",
    )

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.GMSCORE_SUPPORT)
        val vendor = gmsCoreVendorGroupId?.trim().takeUnless { it.isNullOrEmpty() } ?: "app.revanced"

        fun rewrite(s: String): String? = when {
            s == "com.google.android.gms" -> "$vendor.android.gms"
            s.startsWith("com.google.android.c2dm.") -> "$vendor.android.c2dm." + s.removePrefix("com.google.android.c2dm.")
            s.startsWith("content://com.google.android.gsf.") -> "content://$vendor.android.gsf." + s.removePrefix("content://com.google.android.gsf.")
            s.startsWith("content://com.google.android.gms.") -> "content://$vendor.android.gms." + s.removePrefix("content://com.google.android.gms.")
            else -> null
        }

        val toPatch = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { m ->
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.CONST_STRING &&
                            rewrite(((insn as ReferenceInstruction).reference as? StringReference)?.string ?: "") != null
                    } == true
                }
            ) {
                toPatch += cls.type
            }
        }
        for (clsType in toPatch) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING) continue
                    val raw = ((insn as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                    val repl = rewrite(raw) ?: continue
                    val reg = (insn as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "const-string v$reg, \"$repl\"")
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 11. Custom App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the Android TV launcher label for YouTube for Android TV.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "YouTube TV X0R",
        title = "Custom app name",
        description = "Launcher display name (default: YouTube TV X0R).",
    )

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "YouTube TV X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// ---------------------------------------------------------------------------
// 12. Change Package Name (Side-by-Side Clone)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs YouTube TV X0R alongside official YouTube for Android TV.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.google.android.youtube.tv.x0r",
        title = "Clone package name",
        description = "Target package name for side-by-side install.",
    )

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.CHANGE_PACKAGE_NAME)
        val newPkg = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() }
            ?: "com.google.android.youtube.tv.x0r"
        if (!PKG_REGEX.matches(newPkg) || newPkg == PACKAGE_NAME) {
            throw PatchException("YouTube TV: Invalid clone package name '$newPkg'.")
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
