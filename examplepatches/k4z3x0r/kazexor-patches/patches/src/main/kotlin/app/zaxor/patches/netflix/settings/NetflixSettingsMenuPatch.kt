/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/settings/NetflixSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Zaxor Netflix bilingual Settings hub & shortcuts

package app.zaxor.patches.netflix.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.setup.bypassTamperProtectionPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETTINGS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.netflix.shared.NetflixConstants.SUBTITLE_PICKER_ACTIVITY
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.indexAfterSuperCall
import app.zaxor.patches.netflix.shared.stringConstants
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private val settingsLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Netflix Aurora in-app settings hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

@Suppress("unused")
val netflixSettingsMenuPatch = patch(
    name = "Netflix Aurora Settings Hub",
    description = "Injects the Aurora v5.1 Spatial Glass Settings Hub (222+ languages, 1-Tap Scenarios, Safe Mode, Hook Health & .kxprof Backup).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX)
    category(CATEGORY_SETTINGS)
    dependsOn(bypassTamperProtectionPatch)
    extendWith(EXTENSION_FILE)
    settingsLanguageOption()

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix: AndroidManifest.xml missing <application> element.")
            val activities = application.getElementsByTagName("activity")
            val exists = (0 until activities.length).any {
                (activities.item(it) as? Element)?.getAttribute("android:name") == SETTINGS_ACTIVITY_NAME
            }
            if (!exists) {
                application.appendChild(
                    manifest.el(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "true",
                        "android:label" to "Netflix Aurora",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        children = listOf(
                            manifest.el(
                                "intent-filter",
                                children = listOf(
                                    manifest.el("action", "android:name" to "android.intent.action.VIEW"),
                                    manifest.el("category", "android:name" to "android.intent.category.DEFAULT"),
                                    manifest.el("category", "android:name" to "android.intent.category.BROWSABLE"),
                                    manifest.el("data", "android:scheme" to "zaxor-netflix", "android:host" to "settings"),
                                ),
                            ),
                        ),
                    ),
                )
            }
            val pickerExists = (0 until activities.length).any {
                (activities.item(it) as? Element)?.getAttribute("android:name") == SUBTITLE_PICKER_ACTIVITY
            }
            if (!pickerExists) {
                application.appendChild(
                    manifest.el(
                        "activity",
                        "android:name" to SUBTITLE_PICKER_ACTIVITY,
                        "android:exported" to "false",
                        "android:label" to "Netflix Aurora Subtitles",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                    ),
                )
            }
        }

        ensureApplicationOnCreateHooked()
        applyNetflixDefault("nf_language", settingsLanguageOption.value ?: "auto")

        // 1) Hook Netflix's App Settings Activity (o.piy / o.piu on 9.95.0, covering BOTH Jetpack Compose
        // and legacy PreferenceFragment App Settings) via unique action string + onResume().
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val strings = cls.methods.flatMap { it.stringConstants() }.toSet()
            if ("com.netflix.mediaclient.intent.action.NOTIFY_CELLULAR_DATA_USAGE_CHANGED" !in strings ||
                "nf.bw_save" !in strings
            ) {
                return@classDefForEach
            }
            val mutableCls = mutableClassDefBy(cls)
            val onResume = mutableCls.methods.firstOrNull { m ->
                m.name == "onResume" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null
            } ?: return@classDefForEach
            onResume.addInstruction(
                onResume.indexAfterSuperCall("onResume"),
                "invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->attachSettingsActivityOverlay(Landroid/app/Activity;)V",
            )
        }

        // 2) Hook legacy SettingsFragment (o.piA) as fallback on older versions where Compose Settings is off.
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val strings = cls.methods.flatMap { it.stringConstants() }.toSet()
            if ("pref.screen" !in strings || "nf_play_no_wifi_warning" !in strings) return@classDefForEach

            val mutableCls = mutableClassDefBy(cls)
            val onViewCreated = mutableCls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "Landroid/view/View;" &&
                    m.parameterTypes[1].toString() == "Landroid/os/Bundle;" &&
                    m.implementation != null
            } ?: return@classDefForEach

            if (!isParamRegisterClobbered(onViewCreated, 1)) {
                insertSafeReturnVoidHook(
                    onViewCreated,
                    "invoke-static/range {p1 .. p1}, $RUNTIME_CLASS->attachSettingsBanner(Landroid/view/View;)V",
                    "NetflixSettingsMenuPatch",
                    1,
                )
            } else {
                onViewCreated.addInstruction(
                    0,
                    "invoke-static/range {p1 .. p1}, $RUNTIME_CLASS->attachSettingsBanner(Landroid/view/View;)V",
                )
            }
        }

        // 3) Hook the My Netflix Activity (resolved structurally from BottomTab$Name$MyNetflix) to show a
        // compact 1-tap "⚙ X0R" pill right on the My Netflix tab.
        var myNetflixActivityType: String? = null
        classDefForEach { cls ->
            if (!cls.interfaces.contains("Lcom/netflix/android/widgetry/widget/tabs/BottomTab;")) return@classDefForEach
            val isMyNetflix = cls.fields.any { it.type.endsWith("/BottomTab\$Name\$MyNetflix;") }
            if (!isMyNetflix) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/Class;") {
                    val typeRef = m.implementation?.instructions?.firstNotNullOfOrNull { ins ->
                        if (ins.opcode == Opcode.CONST_CLASS) {
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type
                        } else {
                            null
                        }
                    }
                    if (typeRef != null) {
                        myNetflixActivityType = typeRef
                    }
                }
            }
        }
        val targetMyNetflix = myNetflixActivityType
        if (targetMyNetflix != null && classDefByOrNull(targetMyNetflix) != null) {
            val mutableMyNetflix = mutableClassDefBy(targetMyNetflix)
            val onResume = mutableMyNetflix.methods.firstOrNull { m ->
                m.name == "onResume" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null
            }
            if (onResume != null) {
                onResume.addInstruction(
                    onResume.indexAfterSuperCall("onResume"),
                    "invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->attachMyNetflixPill(Landroid/app/Activity;)V",
                )
            }
        }
    }
}

private fun Document.el(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    children.forEach(::appendChild)
}
