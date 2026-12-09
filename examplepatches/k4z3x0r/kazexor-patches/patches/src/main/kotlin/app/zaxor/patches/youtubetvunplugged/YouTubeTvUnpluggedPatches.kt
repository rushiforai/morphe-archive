// patches/src/main/kotlin/app/zaxor/patches/youtubetvunplugged/YouTubeTvUnpluggedPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 8 Non-Root Patches for YouTube TV (Android TV) X0R
// GPL-3.0 credits: semicoloncolonel/tv-morphe-patches, BIRDY141/Birdy-Patches, MorpheApp

package app.zaxor.patches.youtubetvunplugged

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
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.CATEGORY_ADS
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.CATEGORY_SETTINGS
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.COMPATIBILITY_YOUTUBE_TV_UNPLUGGED
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.CORE_CLASS
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.EXTENSION_FILE
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.EXTENSION_PREFIX
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.PACKAGE_NAME
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedFeatureId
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
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

internal fun tvuLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveTvuAppOnCreate(): MutableMethod {
    var candidate: ClassDef? = null
    classDefForEach { cls ->
        if (cls.type.endsWith("UnpluggedTvRoot_Application;") ||
            (cls.type.contains("Unplugged") && cls.type.contains("Application"))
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
    val chosen = candidate ?: throw PatchException("YouTube TV Android TV: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

internal fun markTvuFeatureApplied(featureId: String) {
    val onCreate = resolveTvuAppOnCreate()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal object TvuObserverFinishNavFingerprint : Fingerprint(
    definingClass = OBSERVER_CLASS,
    name = "didFinishNavigationInPrimaryMainFrame",
    returnType = "V",
)

internal object TvuObserverRedirectNavFingerprint : Fingerprint(
    definingClass = OBSERVER_CLASS,
    name = "didRedirectNavigation",
    returnType = "V",
)

internal object TvuDispatchKeyToImeFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "dispatchKeyEventToIme",
    returnType = "Z",
    parameters = listOf("I", "I"),
)

// ---------------------------------------------------------------------------
// 1. YouTube TV (Android TV) X0R Settings Hub & Cobalt Observer Bridge
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedSettingsMenuPatch = patch(
    name = "YouTube TV (Android TV) X0R Settings Hub",
    description = "Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center) and wires Chromium-Cobalt StartupGuardNavigationObserver hooks on 4.01.03+ builds (gracefully falling back on 3.83.01 classic Cobalt).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        val onCreate = resolveTvuAppOnCreate()
        onCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )

        // Hook StartupGuardNavigationObserver when present (4.01.03+ Chromium-Cobalt)
        listOf(TvuObserverFinishNavFingerprint, TvuObserverRedirectNavFingerprint).forEach { fp ->
            fp.methodOrNull?.apply {
                val dropIndices = instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                            (ref.name == "destroy" && ref.parameterTypes.isEmpty() && ref.returnType == "V") ||
                                (ref.name == "observe" && ref.parameterTypes.size == 1)
                        }
                }.map { it.index }
                dropIndices.reversed().forEach { idx -> removeInstruction(idx) }
            }
        }

        TvuObserverFinishNavFingerprint.methodOrNull?.let { m ->
            m.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $CORE_CLASS->onObserverNavigation(Ljava/lang/Object;)V",
            )
            val obsCls = TvuObserverFinishNavFingerprint.classDef
            if (obsCls.methods.none { it.name == "primaryMainDocumentElementAvailable" }) {
                obsCls.methods.add(
                    ImmutableMethod(
                        obsCls.type,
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
                                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onObserverDocument(Ljava/lang/Object;)V
                                return-void
                            """.trimIndent(),
                        )
                    },
                )
            }
            if (obsCls.methods.none { it.name == "titleWasSet" }) {
                obsCls.methods.add(
                    ImmutableMethod(
                        obsCls.type,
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
                if (name.endsWith("MainActivity")) {
                    val filter = doc.createElement("intent-filter")
                    filter.appendChild(doc.createElement("action").apply { setAttribute("android:name", "android.intent.action.VIEW") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.BROWSABLE") })
                    filter.appendChild(doc.createElement("data").apply {
                        setAttribute("android:scheme", "zaxor-youtubetvunplugged")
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
// 2. Skip Ads (VOD & DVR Cobalt JS Injection)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedSkipAdsPatch = patch(
    name = "Skip ads",
    description = "Removes YouTube-inserted on-demand and DVR recording ads on Chromium-Cobalt 4.01.03+ builds (commercials inside live broadcasts still play). Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_ADS)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.SKIP_ADS) }
}

// ---------------------------------------------------------------------------
// 3. Block Analytics & Ad Pings
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedBlockAnalyticsPatch = patch(
    name = "Block analytics & ad pings",
    description = "Drops pagead, doubleclick, and QoE beacon pings inside the Cobalt runtime.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_ADS)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.BLOCK_ANALYTICS) }
}

// ---------------------------------------------------------------------------
// 4. Fix Volume Keys
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedFixVolumeKeysPatch = patch(
    name = "Fix volume keys",
    description = "Routes Android TV remote volume up/down/mute keys to Android instead of Cobalt IME.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.FIX_VOLUME_KEYS)
        TvuDispatchKeyToImeFingerprint.methodOrNull?.let { m ->
            if (tvuLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $CORE_CLASS->shouldInterceptVolumeKey(I)Z
                        move-result v0
                        if-eqz v0, :tvu_keep_ime_key
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("tvu_keep_ime_key", orig),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Disable Start on Boot
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedDisableStartOnBootPatch = patch(
    name = "Disable start on boot",
    description = "Removes BOOT_COMPLETED filters so YouTube TV does not start automatically when the TV turns on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.DISABLE_START_ON_BOOT)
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
// 6. GmsCore Support (MicroG-RE Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedGmsCoreSupportPatch = patch(
    name = "GmsCore support (MicroG)",
    description = "Opt-in package and authority rewrite for MicroG-RE / GmsCore sign-in.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = "app.revanced",
        title = "GmsCore vendor group ID",
        description = "Vendor prefix for installed MicroG-RE / GmsCore.",
    )

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.GMSCORE_SUPPORT)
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
// 7. Custom App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of YouTube TV (Android TV).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "YouTube TV X0R",
        title = "Custom app name",
        description = "Launcher display name.",
    )

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "YouTube TV X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// ---------------------------------------------------------------------------
// 8. Change Package Name (Side-by-Side Clone)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeTvUnpluggedChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs YouTube TV (Android TV) X0R alongside official YouTube TV.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.google.android.youtube.tvunplugged.x0r",
        title = "Clone package name",
        description = "Target package name for side-by-side install.",
    )

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.CHANGE_PACKAGE_NAME)
        val newPkg = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() }
            ?: "com.google.android.youtube.tvunplugged.x0r"
        if (!PKG_REGEX.matches(newPkg) || newPkg == PACKAGE_NAME) {
            throw PatchException("YouTube TV Android TV: Invalid clone package name '$newPkg'.")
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
