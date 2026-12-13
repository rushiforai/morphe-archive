/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/settings/MessengerSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 / Zaxor Messenger X0R bilingual settings hub, Activity & shortcuts

package app.zaxor.patches.messenger.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.setup.restoreTrustPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETTINGS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.applyMessengerDefault
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import org.w3c.dom.Document
import org.w3c.dom.Element

private val defaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Messenger Aurora in-app settings hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

private val messengerSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Messenger: AndroidManifest.xml missing <application> element.")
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
                        "android:label" to "Messenger Aurora",
                        "android:excludeFromRecents" to "true",
                        "android:theme" to "@android:style/Theme.Material.NoActionBar",
                        children = listOf(
                            manifest.el(
                                "intent-filter",
                                children = listOf(
                                    manifest.el("action", "android:name" to "android.intent.action.VIEW"),
                                    manifest.el("category", "android:name" to "android.intent.category.DEFAULT"),
                                    manifest.el("category", "android:name" to "android.intent.category.BROWSABLE"),
                                    manifest.el("data", "android:scheme" to "zaxor-messenger", "android:host" to "settings"),
                                ),
                            ),
                        ),
                    ),
                )
            }
        }
    }
}

@Suppress("unused")
val messengerSettingsMenuPatch = bytecodePatch(
    name = "Messenger Aurora Settings Hub",
    description = "Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETTINGS)
    dependsOn(restoreTrustPatch, messengerSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    defaultLanguageOption()

    execute {
        ensureMessengerLifecycleHooked()
        markMessengerFeatureApplied(MessengerFeatureId.LIQUID_GLASS_TAB_BAR)
        applyMessengerDefault("msg_language", defaultLanguageOption.value ?: "auto")
        // Note: MessengerMePreferenceActivity banner, MainActivity quick pill, and Liquid Glass
        // lifecycle are wired strictly by exact class name inside MessengerRuntime.registerLifecycleCallbacks
        // (avoiding declaredInHierarchy hooks on shared base class FbFragmentActivity).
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
