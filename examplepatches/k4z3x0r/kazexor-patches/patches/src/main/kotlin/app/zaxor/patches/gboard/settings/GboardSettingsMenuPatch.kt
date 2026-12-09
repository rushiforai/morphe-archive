// patches/src/main/kotlin/app/zaxor/patches/gboard/settings/GboardSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Gboard X0R Control Hub + AAPT2 Stylus Workaround + Deep Link

package app.zaxor.patches.gboard.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_SETTINGS
import app.zaxor.patches.gboard.shared.GboardConstants.COMPATIBILITY_GBOARD
import app.zaxor.patches.gboard.shared.GboardConstants.EXTENSION_FILE
import app.zaxor.patches.gboard.shared.GboardConstants.LAUNCHER_ACTIVITY_NAME
import app.zaxor.patches.gboard.shared.GboardConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.gboard.shared.applyGboardDefault
import app.zaxor.patches.gboard.shared.ensureGboardFlagEngineHooked
import app.zaxor.patches.gboard.shared.ensureGboardLifecycleHooked
import app.zaxor.patches.gboard.shared.gbEl
import org.w3c.dom.Element

private val gboardDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Gboard X0R Aurora control hub (53 global languages switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "en") }

@Suppress("unused")
val gboardSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the Aurora X0R v3.5 'Gboard X0R' control hub (53 languages + RTL + Support Center + Toolbar/Clipboard/Snippet Studios + Safe Mode + JSON Backup) accessible via Floating X0R Pill on Gboard Settings, launcher shortcut, and zaxor-gboard://settings deep link. Also strips unsupported Android 16+ connectionless stylus XML attributes for clean AAPT2 packaging and installs the Zero-R8 Dynamic Flag Engine.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    gboardDefaultLanguageOption()

    execute {
        ensureGboardLifecycleHooked()
        ensureGboardFlagEngineHooked()
        applyGboardDefault("gboard_language", gboardDefaultLanguageOption.value ?: "auto")

        // 0. Silence Gboard's own cold-start self-check IllegalStateException("APK is signed by unrecognized certificates: ")
        // without weakening WebDebugBridgeContentProvider's caller signature verification (GPL-3.0 credit: JZ6/Flexboard).
        val selfCheckTargets = mutableListOf<String>()
        classDefForEach { cls ->
            val hasErr = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string ==
                        "APK is signed by unrecognized certificates: "
                } == true
            }
            if (hasErr) selfCheckTargets += cls.type
        }
        for (targetType in selfCheckTargets) {
            val mutCls = mutableClassDefBy(targetType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val errIdx = insns.indexOfFirst { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string ==
                        "APK is signed by unrecognized certificates: "
                }
                if (errIdx < 0) continue
                for (i in (errIdx - 1) downTo 2) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_STATIC) continue
                    val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: continue
                    if (ref.returnType != "Z" ||
                        ref.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;", "Ljava/lang/String;")
                    ) {
                        continue
                    }
                    val prevCall = (insns[i - 2] as? ReferenceInstruction)?.reference as? MethodReference
                    if (prevCall?.definingClass != "Landroid/content/Context;" || prevCall.name != "getPackageName") continue
                    val moveRes = insns.getOrNull(i + 1)
                    val branch = insns.getOrNull(i + 2)
                    val reg = (moveRes as? OneRegisterInstruction)?.registerA ?: continue
                    if (moveRes.opcode == Opcode.MOVE_RESULT && reg <= 15 &&
                        branch?.opcode == Opcode.IF_NEZ &&
                        (branch as? OneRegisterInstruction)?.registerA == reg
                    ) {
                        m.addInstruction(i + 2, "const/4 v$reg, 0x1")
                        break
                    }
                }
            }
        }

        // 1. Register non-exported GboardSettingsActivity & zaxor-gboard://settings deep link on LauncherActivity.
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Gboard: AndroidManifest.xml missing <application> element.")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var launcherEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == LAUNCHER_ACTIVITY_NAME) launcherEl = el
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.gbEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Gboard X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            if (launcherEl != null) {
                val hasFilter = (0 until launcherEl.childNodes.length).any { idx ->
                    val n = launcherEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-gboard"
                    }
                }
                if (!hasFilter) {
                    launcherEl.appendChild(
                        manifest.gbEl(
                            "intent-filter",
                            children = listOf(
                                manifest.gbEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.gbEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.gbEl(
                                    "data",
                                    "android:scheme" to "zaxor-gboard",
                                    "android:host" to "settings",
                                ),
                            ),
                        ),
                    )
                }
            }
        }

        // 2. AAPT2 Stylus Handwriting Workaround (GPL-3.0 credit: assc0d3r/GLYPHCHEMY & kveld9/kveld-morphe-patches)
        // Strips android:supportsConnectionlessStylusHandwriting from res/xml*/method.xml so older AAPT2 compiles cleanly.
        try {
            val decodedXmls = decode("res/xml/*.xml", "res/xml-*/*.xml")
            val attrName = "android:supportsConnectionlessStylusHandwriting"
            for (relPath in decodedXmls) {
                val file = resourceFile(relPath)
                if (!file.isFile || !file.readText().contains(attrName)) continue
                document(relPath).use { doc ->
                    val root = doc.documentElement ?: return@use
                    if (root.hasAttribute(attrName)) root.removeAttribute(attrName)
                    val nodes = root.getElementsByTagName("input-method")
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        if (el.hasAttribute(attrName)) el.removeAttribute(attrName)
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }
}
