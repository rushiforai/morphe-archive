package dev.vortexnode.sbrowserx.patches.core

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.resourcePatch
import dev.vortexnode.sbrowserx.patches.branding.SBrowserPackageRenameTarget
import dev.vortexnode.sbrowserx.shared.Constants.ANDROID_NS
import dev.vortexnode.sbrowserx.shared.Constants.COMPATIBILITY_SBROWSER
import dev.vortexnode.sbrowserx.shared.findMethodOrThrow
import dev.vortexnode.sbrowserx.shared.returnConstantBoolean
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val SBROWSER_APP_CLASS = "Lcom/sec/android/app/sbrowser/SBrowserApplication;"
private const val SBROWSER_MAIN_ACTIVITY_CLASS = "Lcom/sec/android/app/sbrowser/SBrowserMainActivity;"
private const val SBROWSER_CMDLINE_CLASS = "Lcom/sec/android/app/sbrowser/init/SBrowserCommandLine;"
private const val BADGE_MANAGER_CLASS = "Lcom/sec/android/app/sbrowser/toolbar/BadgeManager;"
private const val DEBUG_SETTINGS_CLASS = "Lcom/sec/android/app/sbrowser/common/device/DebugSettings;"
private const val PREF_FRAGMENT_CUSTOM_CLASS = "Lcom/sec/android/app/sbrowser/common/settings/PreferenceFragmentCustom;"

private const val SETTINGS_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity"
private const val TRANSLATE_SETTINGS_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXTranslateSettingsActivity"
private const val EXT_MANAGER_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXExtensionsActivity"
private const val WEBRTC_DIALOG_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXWebRtcDialogActivity"
private const val EXT_BRIDGE_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXExtensionsBridgeActivity"
private const val CUSTOM_SEARCH_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXCustomSearchActivity"
private const val ABOUT_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXAboutActivity"
private const val EXT_DL_DIALOG_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXExternalDownloaderDialogActivity"
private const val TRANSPARENCY_DIALOG_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXTransparencyDialogActivity"
private const val COMPACT_BTN_DIALOG_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXCompactButtonDialogActivity"
private const val BACKUP_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXBackupActivity"
private const val BROWSING_ASSIST_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXBrowsingAssistActivity"
private const val AI_SUMMARY_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXAiSummaryActivity"
private const val START_PAGE_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXStartPageSettingsActivity"
private const val BOOKMARKS_BRIDGE_ACTIVITY_CLASS =
    "dev.vortexnode.sbrowserx.extension.settings.SBrowserXBookmarksBridgeActivity"
private const val APP_MENU_HANDLER_CLASS =
    "Lcom/sec/android/app/sbrowser/main_view/menu/AppMenuHandler;"
private const val PRIVACY_PREF_FRAGMENT_CLASS =
    "Lcom/sec/android/app/sbrowser/settings/security_panel/PrivacyPreferenceFragment;"

private fun createIntentPref(
    xml: Document,
    key: String,
    title: String,
    summary: String,
    targetPkg: String,
    targetClass: String,
): Element {
    val pref = xml.createElement("com.sec.android.app.sbrowser.common.settings.PreferenceCustom")
    pref.setAttributeNS(ANDROID_NS, "android:key", key)
    pref.setAttributeNS(ANDROID_NS, "android:title", title)
    pref.setAttributeNS(ANDROID_NS, "android:summary", summary)
    val intent = xml.createElement("intent")
    intent.setAttributeNS(ANDROID_NS, "android:targetPackage", targetPkg)
    intent.setAttributeNS(ANDROID_NS, "android:targetClass", targetClass)
    pref.appendChild(intent)
    return pref
}

private fun createSwitchPref(
    xml: Document,
    key: String,
    title: String,
    summary: String,
    defaultValue: Boolean,
): Element {
    val pref = xml.createElement("com.sec.android.app.sbrowser.common.settings.SwitchPreferenceCustom")
    pref.setAttributeNS(ANDROID_NS, "android:key", key)
    pref.setAttributeNS(ANDROID_NS, "android:title", title)
    pref.setAttributeNS(ANDROID_NS, "android:summary", summary)
    pref.setAttributeNS(ANDROID_NS, "android:defaultValue", defaultValue.toString())
    pref.setAttributeNS(ANDROID_NS, "android:persistent", "false")
    return pref
}

private fun createSeekBarPref(
    doc: org.w3c.dom.Document,
    key: String,
    title: String,
    summary: String,
    max: Int,
    defaultValue: Int,
): org.w3c.dom.Element {
    val pref = doc.createElement("androidx.preference.SeekBarPreference")
    pref.setAttributeNS(ANDROID_NS, "android:key", key)
    pref.setAttributeNS(ANDROID_NS, "android:title", title)
    pref.setAttributeNS(ANDROID_NS, "android:summary", summary)
    pref.setAttributeNS(ANDROID_NS, "android:max", max.toString())
    pref.setAttributeNS(ANDROID_NS, "android:defaultValue", defaultValue.toString())
    pref.setAttributeNS(ANDROID_NS, "android:persistent", "false")
    return pref
}

private fun createCategory(xml: Document, key: String, title: String = "SBrowserX"): Element {
    val cat = xml.createElement("androidx.preference.PreferenceCategory")
    cat.setAttributeNS(ANDROID_NS, "android:selectable", "false")
    cat.setAttributeNS(ANDROID_NS, "android:key", key)
    if (title.isNotEmpty()) {
        cat.setAttributeNS(ANDROID_NS, "android:title", title)
    }
    return cat
}

internal val sbrowserXCoreResourcePatch = resourcePatch(
    description = "Adds the SBrowserX settings hub and integrates extra privacy, appearance, and utility options into browser Settings.",
) {
    finalize {
        var manifestPkg = "com.sec.android.app.sbrowser"

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: error("Missing <manifest>")
            val pkgAttr = root.getAttribute("package")
            if (!pkgAttr.isNullOrBlank()) {
                manifestPkg = pkgAttr.trim()
            }
            val application = root.getElementsByTagName("application").item(0) as? Element
                ?: error("Missing <application>")

            ensureActivity(manifest, application, SETTINGS_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
            ensureActivity(manifest, application, TRANSLATE_SETTINGS_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
            ensureActivity(manifest, application, EXT_MANAGER_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
            ensureActivity(manifest, application, WEBRTC_DIALOG_ACTIVITY_CLASS, "@android:style/Theme.Translucent.NoTitleBar")
            ensureActivity(manifest, application, EXT_BRIDGE_ACTIVITY_CLASS, "@android:style/Theme.Translucent.NoTitleBar")
            ensureActivity(manifest, application, EXT_DL_DIALOG_ACTIVITY_CLASS, "@android:style/Theme.Translucent.NoTitleBar")
            ensureActivity(manifest, application, TRANSPARENCY_DIALOG_ACTIVITY_CLASS, "@android:style/Theme.Translucent.NoTitleBar")
            ensureActivity(manifest, application, COMPACT_BTN_DIALOG_ACTIVITY_CLASS, "@android:style/Theme.Translucent.NoTitleBar")
            ensureActivity(manifest, application, BACKUP_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
            ensureActivity(manifest, application, BROWSING_ASSIST_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
            ensureActivity(manifest, application, AI_SUMMARY_ACTIVITY_CLASS, "@android:style/Theme.Translucent.NoTitleBar")
            ensureActivity(manifest, application, START_PAGE_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
            ensureActivity(manifest, application, BOOKMARKS_BRIDGE_ACTIVITY_CLASS, "@android:style/Theme.Translucent.NoTitleBar")
            ensureActivity(manifest, application, CUSTOM_SEARCH_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
            ensureActivity(manifest, application, ABOUT_ACTIVITY_CLASS, "@android:style/Theme.DeviceDefault.NoActionBar")
        }

        val targetPkg = SBrowserPackageRenameTarget.packageName ?: manifestPkg

        // Copy What's New WebP screenshots into APK assets (keeps them out of DEX bytecode).
        val changelogAssetNames = listOf(
            "oneglass_icon", "webapk_patches", "webapk_youtube",
            "va_bar", "va_speed", "va_menu_light", "va_menu_dark",
            "va_stream_light", "va_stream_dark", "va_sleep_light", "va_sleep_dark",
            "va_dtap_light", "va_dtap_dark", "va_settings_light", "va_settings_dark",
            "v160_pill_gray", "v160_pill_blue", "v160_va_settings",
            "v160_bing_gallery", "v160_debug_logs", "v160_sp_longpress",
            "v161_va_mute", "v161_tabs_longpress", "v161_pip_audio", "v161_shortcuts_anim",
            "v164_tile_row", "v164_tile_dialog",
            "v165_wp_settings", "v165_wp_gallery",
        )
        val resCl = SBrowserPackageRenameTarget::class.java.classLoader
        for (name in changelogAssetNames) {
            val resPath = "sbrowserx/changelog/$name.webp"
            val stream = resCl?.getResourceAsStream(resPath)
                ?: error("Missing bundled changelog asset: $resPath")
            val target = get("assets/sbrowserx_changelog/$name.webp")
            target.parentFile?.mkdirs()
            stream.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }

        // 1. Main Settings: Unified SBrowserX top card (Hub, Extensions, Assist, Backup, Bookmarks)
        //    + clean bottom About card (About Samsung Browser + SBrowserX v1.3.7 + Morphe source)
        document("res/xml/settings_fragment.xml").use { xml ->
            val screen = xml.documentElement ?: error("Missing PreferenceScreen in settings_fragment.xml")

            val hubPref = createIntentPref(
                xml, "sbrowserx_settings_hub", "SBrowserX",
                "Extensions • Privacy • Interface",
                targetPkg, SETTINGS_ACTIVITY_CLASS,
            )
            val extPref = createIntentPref(
                xml, "sbrowserx_settings_extensions", "@string/extensions_title",
                "Chrome Web Store",
                targetPkg, EXT_BRIDGE_ACTIVITY_CLASS,
            )
            val assistPref = createIntentPref(
                xml, "sbrowserx_browsing_assist", "Browsing assist",
                "Gemini • Translator",
                targetPkg, BROWSING_ASSIST_ACTIVITY_CLASS,
            )
            val syncBackupPref = createIntentPref(
                xml, "sbrowserx_sync_backup", "Sync & Backup",
                "Local backup • Google Drive",
                targetPkg, BACKUP_ACTIVITY_CLASS,
            )
            syncBackupPref.setAttributeNS(ANDROID_NS, "android:singleLineTitle", "false")
            val bookmarksPref = createIntentPref(
                xml, "sbrowserx_settings_bookmarks", "Bookmarks",
                "Quick access",
                targetPkg, BOOKMARKS_BRIDGE_ACTIVITY_CLASS,
            )
            val cardDivider = createCategory(xml, "sbrowserx_top_card_divider", "")

            val firstChild = screen.firstChild
            if (firstChild != null) {
                screen.insertBefore(hubPref, firstChild)
                screen.insertBefore(extPref, firstChild)
                screen.insertBefore(assistPref, firstChild)
                screen.insertBefore(syncBackupPref, firstChild)
                screen.insertBefore(bookmarksPref, firstChild)
                screen.insertBefore(cardDivider, firstChild)
            } else {
                screen.appendChild(hubPref)
                screen.appendChild(extPref)
                screen.appendChild(assistPref)
                screen.appendChild(syncBackupPref)
                screen.appendChild(bookmarksPref)
                screen.appendChild(cardDivider)
            }

            // Tag the stock bottom "Privacy" category so SBrowserXHooks can safely hide it via setVisible(false)
            val allNodes = screen.childNodes
            for (i in 0 until allNodes.length) {
                val node = allNodes.item(i) as? Element ?: continue
                if (node.tagName == "androidx.preference.PreferenceCategory" &&
                    node.getAttributeNS(ANDROID_NS, "title") == "@string/pref_category_privacy"
                ) {
                    node.setAttributeNS(ANDROID_NS, "android:key", "sbrowserx_stock_privacy_cat")
                }
            }

            // Keep only "Support the author" in the bottom About card on main Settings.
            // (Version, Morphe source, and Test language moved into the SBrowserX Hub.)
            val aboutSupportPref = xml.createElement("com.sec.android.app.sbrowser.common.settings.PreferenceCustom")
            aboutSupportPref.setAttributeNS(ANDROID_NS, "android:key", "sbrowserx_about_support")
            aboutSupportPref.setAttributeNS(ANDROID_NS, "android:title", "Support the author")
            aboutSupportPref.setAttributeNS(ANDROID_NS, "android:summary", " ")
            screen.appendChild(aboutSupportPref)

            // Separate rounded card below "Support the author" for About SBrowserX, What's New & Version History
            screen.appendChild(createCategory(xml, "sbrowserx_whats_new_cat", ""))

            screen.appendChild(
                createIntentPref(
                    xml, "sbrowserx_about_screen", "About SBrowserX",
                    "Version • Update check • GitHub • Morphe",
                    targetPkg, ABOUT_ACTIVITY_CLASS,
                ),
            )

            val whatsNewPref = xml.createElement("com.sec.android.app.sbrowser.common.settings.PreferenceCustom")
            whatsNewPref.setAttributeNS(ANDROID_NS, "android:key", "sbrowserx_about_whats_new")
            whatsNewPref.setAttributeNS(ANDROID_NS, "android:title", "What's new")
            whatsNewPref.setAttributeNS(ANDROID_NS, "android:summary", " ")
            screen.appendChild(whatsNewPref)

            val historyPref = xml.createElement("com.sec.android.app.sbrowser.common.settings.PreferenceCustom")
            historyPref.setAttributeNS(ANDROID_NS, "android:key", "sbrowserx_about_version_history")
            historyPref.setAttributeNS(ANDROID_NS, "android:title", "Version history")
            historyPref.setAttributeNS(ANDROID_NS, "android:summary", " ")
            screen.appendChild(historyPref)
        }

        // 2. Privacy & Security: WebRTC in-place dialog + native in-place switches
        document("res/xml/privacy_preferences.xml").use { xml ->
            val screen = xml.documentElement ?: error("Missing PreferenceScreen in privacy_preferences.xml")

            val cat = createCategory(xml, "sbrowserx_webrtc_card_category", "SBrowserX")
            val webrtcPref = createIntentPref(
                xml, "sbrowserx_privacy_webrtc", "WebRTC IP handling policy",
                "WebRTC leak protection", targetPkg, WEBRTC_DIALOG_ACTIVITY_CLASS,
            )
            val fpPref = createSwitchPref(
                xml, "sbrowserx_privacy_fingerprint", "Fingerprint protection",
                "Native WebAudio & Screen anti-fingerprinting", true,
            )
            val nodes = screen.childNodes
            var inserted = false
            for (i in 0 until nodes.length) {
                val node = nodes.item(i) as? Element ?: continue
                if (node.getAttributeNS(ANDROID_NS, "key") == "enhanced_clean_category") {
                    screen.insertBefore(cat, node)
                    screen.insertBefore(webrtcPref, node)
                    screen.insertBefore(fpPref, node)
                    inserted = true
                    break
                }
            }
            if (!inserted) {
                screen.appendChild(cat)
                screen.appendChild(webrtcPref)
                screen.appendChild(fpPref)
            }
        }

        // 3. Sites & Downloads: External downloader dialog + native in-place switch for images
        document("res/xml/sites_content_preferences.xml").use { xml ->
            val screen = xml.documentElement ?: error("Missing PreferenceScreen in sites_content_preferences.xml")

            screen.appendChild(
                createIntentPref(
                    xml, "sbrowserx_external_downloader", "External download manager",
                    "ADM, 1DM, ABDM, Seal", targetPkg, EXT_DL_DIALOG_ACTIVITY_CLASS,
                ),
            )
            val minSizePref = xml.createElement("com.sec.android.app.sbrowser.common.settings.PreferenceCustom")
            minSizePref.setAttributeNS(ANDROID_NS, "android:key", "sbrowserx_external_downloader_min_size")
            minSizePref.setAttributeNS(ANDROID_NS, "android:title", "Minimum size for download manager")
            minSizePref.setAttributeNS(ANDROID_NS, "android:summary", "From 1 MB (smaller stay in browser)")
            screen.appendChild(minSizePref)
        }

        // 4. Dark Mode: Native in-place switches (AMOLED, Vivid Images, Force Day Dark)
        document("res/xml/manage_dark_mode_preference.xml").use { xml ->
            val screen = xml.documentElement ?: error("Missing PreferenceScreen in manage_dark_mode_preference.xml")

            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_dark_amoled", "AMOLED Mode",
                    "Pure #000000 for browser UI and darkened websites", false,
                ),
            )
        }

        // 5. Layout & Menu: In-place One UI dialogs for Panel Transparency & Compact AI-slot button
        document("res/xml/layout_preferences.xml").use { xml ->
            val screen = xml.documentElement ?: error("Missing PreferenceScreen in layout_preferences.xml")

            // Standalone Card: Material You accent (between "Customize menu" and "Translucent bottom bar")
            screen.appendChild(createCategory(xml, "sbrowserx_layout_cat_material_you", "SBrowserX"))
            screen.appendChild(createSwitchPref(xml, "sbrowserx_material_you_accent", "Material You accent colors", "Use system wallpaper palette (Android 12+)", false))

            // Card 1: Bottom bar translucency + slider
            screen.appendChild(createCategory(xml, "sbrowserx_layout_category", ""))
            screen.appendChild(createSwitchPref(xml, "sbrowserx_blur_bottom_sw", "Translucent bottom bar", " ", false))
            screen.appendChild(createSeekBarPref(xml, "sbrowserx_blur_bottom_seek", "Bottom bar opacity", "50%", 70, 35))

            // Card 2: Address bar translucency + slider
            screen.appendChild(createCategory(xml, "sbrowserx_layout_cat_url", ""))
            screen.appendChild(createSwitchPref(xml, "sbrowserx_blur_url_sw", "Translucent address bar", " ", false))
            screen.appendChild(createSeekBarPref(xml, "sbrowserx_blur_url_seek", "Address bar opacity", "50%", 70, 35))

            // Card 3: Compact bar translucency + slider + custom button together
            screen.appendChild(createCategory(xml, "sbrowserx_layout_cat_compact", ""))
            screen.appendChild(createSwitchPref(xml, "sbrowserx_blur_compact_sw", "Translucent compact bar", " ", false))
            screen.appendChild(createSeekBarPref(xml, "sbrowserx_blur_compact_seek", "Compact bar opacity", "50%", 70, 35))
            screen.appendChild(
                createIntentPref(
                    xml, "sbrowserx_layout_compact_button", "Compact bar custom button (replaces AI)",
                    "New tab",
                    targetPkg, COMPACT_BTN_DIALOG_ACTIVITY_CLASS,
                ),
            )

            // Card 4: Extensions popup translucency + slider (moved above side menu)
            screen.appendChild(createCategory(xml, "sbrowserx_layout_cat_ext", ""))
            screen.appendChild(createSwitchPref(xml, "sbrowserx_blur_ext_sw", "Translucent extensions popup", " ", false))
            screen.appendChild(createSeekBarPref(xml, "sbrowserx_blur_ext_seek", "Extensions popup opacity", "50%", 80, 35))

            // Card 5: Side menu translucency
            screen.appendChild(createCategory(xml, "sbrowserx_layout_cat_menu", ""))
            screen.appendChild(createSwitchPref(xml, "sbrowserx_blur_menu_sw", "Translucent side menu", " ", false))

            // Card 6: Long-press gestures (separated with breathing room)
            screen.appendChild(createCategory(xml, "sbrowserx_layout_cat_gestures", ""))
            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_home_long_press_close_bg", "Long-press Home closes background tabs",
                    "Hold Home (~500 ms) to close all background tabs and open or reload the Start Page. Can work separately or together with long-press Tabs.",
                    false,
                ),
            )
            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_tabs_long_press_close_bg", "Long-press Tabs closes background tabs",
                    "Hold Tabs (~500 ms) to close all background tabs and open or reload the Start Page. Can work separately or together with long-press Home.",
                    false,
                ),
            )
        }

        // 6. Useful Features: Built-in Translator settings screen
        document("res/xml/useful_feature_preferences.xml").use { xml ->
            val screen = xml.documentElement ?: error("Missing PreferenceScreen in useful_feature_preferences.xml")

            // Insert Video Assistant Pro settings right under "Background play" in the Video section
            var bgPlayNode: org.w3c.dom.Node? = null
            val childNodes = screen.childNodes
            for (i in 0 until childNodes.length) {
                val n = childNodes.item(i)
                if (n is Element && n.getAttributeNS(ANDROID_NS, "key") == "pref_background_play") {
                    bgPlayNode = n
                    break
                }
            }
            val vaHoldPref = createSwitchPref(
                xml, "sbrowserx_va_long_press_speed", "Hold video for 2x speed",
                "Press and hold in fullscreen player to speed up playback; release to restore", true,
            )
            val vaStepPref = xml.createElement("com.sec.android.app.sbrowser.common.settings.PreferenceCustom").apply {
                setAttributeNS(ANDROID_NS, "android:key", "sbrowserx_va_double_tap_step")
                setAttributeNS(ANDROID_NS, "android:title", "Double-tap seek step")
                setAttributeNS(ANDROID_NS, "android:summary", "10 sec")
            }
            val vaPillTimeoutPref = xml.createElement("com.sec.android.app.sbrowser.common.settings.PreferenceCustom").apply {
                setAttributeNS(ANDROID_NS, "android:key", "sbrowserx_va_pill_timeout")
                setAttributeNS(ANDROID_NS, "android:title", "Video Assistant display duration")
                setAttributeNS(ANDROID_NS, "android:summary", "3 sec")
            }
            val vaBrightnessPref = createSwitchPref(
                xml, "sbrowserx_va_remember_brightness", "Remember video brightness",
                "Keep the last brightness level set in fullscreen video player", true,
            )
            val vaExpPipPref = createSwitchPref(
                xml, "sbrowserx_va_experimental_pip", "Experimental PiP mode",
                "Enable PiP video playback for unsupported sites", false,
            )
            val vaPipIgnoreAfPref = createSwitchPref(
                xml, "sbrowserx_va_pip_ignore_audio_focus", "Allow PiP video to keep playing with other apps",
                "Keep PiP video playing even when another app takes audio focus", false,
            )
            if (bgPlayNode != null) {
                val nextSibling = bgPlayNode.nextSibling
                screen.insertBefore(vaHoldPref, nextSibling)
                screen.insertBefore(vaStepPref, nextSibling)
                screen.insertBefore(vaBrightnessPref, nextSibling)
                screen.insertBefore(vaPillTimeoutPref, nextSibling)
                screen.insertBefore(vaExpPipPref, nextSibling)
                screen.insertBefore(vaPipIgnoreAfPref, nextSibling)
            } else {
                screen.appendChild(vaHoldPref)
                screen.appendChild(vaStepPref)
                screen.appendChild(vaBrightnessPref)
                screen.appendChild(vaPillTimeoutPref)
                screen.appendChild(vaExpPipPref)
                screen.appendChild(vaPipIgnoreAfPref)
            }

            screen.appendChild(createCategory(xml, "sbrowserx_useful_category", "SBrowserX"))
            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_unlimited_tabs", "Remove 99-tab limit",
                    "Allows up to 9999 open tabs instead of 99", true,
                ),
            )
            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_text_reflow_zoom", "Reflow text on pinch zoom",
                    "Automatically wrap text to screen width after zooming in", false,
                ),
            )
            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_force_reader_mode", "Force Reader Mode on all pages",
                    "Show the Reader Mode icon on any webpage, even if not detected as an article", false,
                ),
            )
            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_close_last_tab_sp", "Close last tab to Start Page",
                    "Tapping [x] on the only open webpage opens Start Page instead of exiting", false,
                ),
            )
            screen.appendChild(
                createSwitchPref(
                    xml, "sbrowserx_per_site_zoom", "Per-site zoom",
                    "Remember manual page zoom per domain and include it in backups", false,
                ),
            )
        }
    }
}

private fun ensureActivity(
    manifest: org.w3c.dom.Document,
    application: Element,
    className: String,
    theme: String,
) {
    val activities = application.getElementsByTagName("activity")
    for (i in 0 until activities.length) {
        val el = activities.item(i) as? Element ?: continue
        if (el.getAttributeNS(ANDROID_NS, "name") == className) return
    }
    val el = manifest.createElement("activity")
    el.setAttributeNS(ANDROID_NS, "android:name", className)
    el.setAttributeNS(ANDROID_NS, "android:exported", "false")
    el.setAttributeNS(ANDROID_NS, "android:theme", theme)
    application.appendChild(el)
}

@Suppress("unused")
val sbrowserXCorePatch = bytecodePatch(
    name = "SBrowserX Settings, Extensions & Privacy Core",
    description = "Adds SBrowserX settings hub and mirrors all toggles natively in-place across Samsung Internet's settings sections.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBROWSER)
    extendWith("extensions/sbrowserx.rve")
    dependsOn(sbrowserXCoreResourcePatch)

    execute {
        if (isTestBuildFromMeta()) {
            findMethodOrThrow(
                classType = "Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;",
                methodName = "isTestBuild",
                parameterTypes = emptyList(),
                returnType = "Z",
            ).replaceInstruction(0, "const/4 v0, 0x1")
        }

        findMethodOrThrow(
            classType = SBROWSER_APP_CLASS,
            methodName = "onCreate",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onApplicationCreate(Landroid/app/Application;)V",
        )

        findMethodOrThrow(
            classType = SBROWSER_MAIN_ACTIVITY_CLASS,
            methodName = "onResume",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onMainActivityResume(Landroid/app/Activity;)V",
        )

        val sbInitCmd = findMethodOrThrow(
            classType = SBROWSER_APP_CLASS,
            methodName = "initCommandLine",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        val sbicInsns = sbInitCmd.implementation?.instructions
            ?: error("Missing implementation in SBrowserApplication.initCommandLine")
        sbInitCmd.addInstruction(
            sbicInsns.size - 1,
            "invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onCommandLineCustomFeatures()V",
        )

        val cmdMethod = findMethodOrThrow(
            classType = SBROWSER_CMDLINE_CLASS,
            methodName = "setCustomFeatures",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        val cmdInsns = cmdMethod.implementation?.instructions
            ?: error("Missing implementation in SBrowserCommandLine.setCustomFeatures")
        cmdMethod.addInstruction(
            cmdInsns.size - 1,
            "invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onCommandLineCustomFeatures()V",
        )

        findMethodOrThrow(
            classType = BADGE_MANAGER_CLASS,
            methodName = "getNewExtensionCount",
            parameterTypes = emptyList(),
            returnType = "I",
        ).returnConstantBoolean(false)

        val setScreenMethod = findMethodOrThrow(
            classType = PREF_FRAGMENT_CUSTOM_CLASS,
            methodName = "setPreferenceScreen",
            parameterTypes = listOf("Landroidx/preference/PreferenceScreen;"),
            returnType = "V",
        )
        val setScreenInsns = setScreenMethod.implementation?.instructions
            ?: error("Missing instructions in PreferenceFragmentCustom.setPreferenceScreen")
        setScreenMethod.addInstruction(
            setScreenInsns.size - 1,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->localizeCustomPreferences(Ljava/lang/Object;)V",
        )

        findMethodOrThrow(
            classType = PREF_FRAGMENT_CUSTOM_CLASS,
            methodName = "onViewCreated",
            parameterTypes = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->localizeCustomPreferences(Ljava/lang/Object;)V",
        )

        findMethodOrThrow(
            classType = PREF_FRAGMENT_CUSTOM_CLASS,
            methodName = "onResume",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->localizeCustomPreferences(Ljava/lang/Object;)V",
        )

        // Prevent ClassCastException when SwitchPreferenceCustom (or sibling preference classes)
        // casts a SpannableString title (teal dot) to String inside onAccessibilityNodeInfo.
        val prefA11yTargets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/sec/android/app/sbrowser/common/settings/") &&
                classDef.type.contains("Preference") &&
                classDef.methods.any { it.name == "onAccessibilityNodeInfo" }
            ) {
                prefA11yTargets.add(classDef.type)
            }
        }
        var patchedA11yCasts = 0
        prefA11yTargets.forEach { clsType ->
            mutableClassDefBy(clsType).methods
                .filter { it.name == "onAccessibilityNodeInfo" }
                .forEach { method ->
                    val insns = method.implementation?.instructions?.toList() ?: return@forEach
                    for (idx in insns.indices.reversed()) {
                        val insn = insns[idx]
                        if (insn.opcode != Opcode.CHECK_CAST) continue
                        val typeRef = (insn as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference
                            ?: continue
                        if (typeRef.type != "Ljava/lang/String;") continue
                        val reg = (insn as OneRegisterInstruction).registerA
                        val invokeStr = if (reg < 16) {
                            "invoke-static {v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->coerceToString(Ljava/lang/Object;)Ljava/lang/String;"
                        } else {
                            "invoke-static/range {v$reg .. v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->coerceToString(Ljava/lang/Object;)Ljava/lang/String;"
                        }
                        method.replaceInstruction(idx, invokeStr)
                        method.addInstruction(idx + 1, "move-result-object v$reg")
                        patchedA11yCasts++
                    }
                }
        }
        check(patchedA11yCasts > 0) {
            "Failed to patch any String check-cast in *Preference*.onAccessibilityNodeInfo"
        }

        // Permanently disable Samsung's built-in Ad Blockers menu & partner recommendations
        findMethodOrThrow(
            classType = DEBUG_SETTINGS_CLASS,
            methodName = "isContentBlockerSupported",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).returnConstantBoolean(false)

        // Hook PrivacyPreferenceFragment.showPreferenceOnReady()V so Russian localization applies
        // immediately when privacy_preferences.xml is inflated asynchronously (zero English flash!)
        val showReadyMethod = findMethodOrThrow(
            classType = PRIVACY_PREF_FRAGMENT_CLASS,
            methodName = "showPreferenceOnReady",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        showReadyMethod.addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->recordPrivacyFragment(Ljava/lang/Object;)V",
        )
        val showReadyInsns = showReadyMethod.implementation?.instructions
            ?: error("Missing instructions in PrivacyPreferenceFragment.showPreferenceOnReady")
        showReadyMethod.addInstruction(
            showReadyInsns.size - 1,
            "invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->localizePrivacyFragmentFromTL()V",
        )

        // Attach persistent top-right circular Restart button to Samsung Internet's SettingsActivity toolbar
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/SettingsActivity;",
            methodName = "onResume",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXRestartManager;->onSettingsActivityResume(Landroid/app/Activity;)V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/SettingsActivity;",
            methodName = "onConfigurationChanged",
            parameterTypes = listOf("Landroid/content/res/Configuration;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXRestartManager;->onSettingsActivityConfigChanged(Landroid/app/Activity;)V",
        )

        // #73: Index all SBrowserX settings into native Samsung Internet settings search (all locales + EN keywords)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/search/SettingSearchData;",
            methodName = "setSearchData",
            parameterTypes = listOf("Ljava/util/ArrayList;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXSettingsSearch;->augmentSearchData(Ljava/util/ArrayList;)V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/SettingsActivity;",
            methodName = "setOnClickForSearchItem",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/settings/search/SettingSearchItem;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXSettingsSearch;->handleSearchItemClick(Landroid/app/Activity;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :cond_sbx_search_passthrough
                return-void
                :cond_sbx_search_passthrough
                nop
            """.trimIndent(),
        )

        // Unlock Browsing Assist / AI Summary button on non-Samsung phones (OnePlus, Pixel, Xiaomi, etc.)
        listOf("isBrowsingAssistSupported", "isBrowsingAssistEnabledMode").forEach { aiMethod ->
            findMethodOrThrow(
                classType = "Lcom/sec/android/app/sbrowser/common/artificial_intelligence/AIUtil;",
                methodName = aiMethod,
                parameterTypes = emptyList(),
                returnType = "Z",
            ).addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        }

        // Use standard Android BiometricPrompt for Secret Mode fingerprint login on all devices (works on re-signed Samsung & non-Samsung APKs)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
            methodName = "supportBiometricsWithNonSamsungDevice",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // Disable Knox SDP (Sensitive Data Protection) on re-signed APKs so Secret Mode uses DefaultDataProtector
        // instead of SecureDataProtector -> SdpTrustedOperations.unlockViaTrusted() (which NPEs without Samsung platform signature)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
            methodName = "isSdpSupported",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // Prevent Back gesture on SBrowserX Start Page from popping back to stock internet-native://newtab/
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/input/MainViewKeyEvent;",
            methodName = "onBackPressedCanGoBack",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTab;"),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->shouldSkipBackOnStartPage(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbrowserx_allow_back
                const/4 v0, 0x0
                return v0
                :sbrowserx_allow_back
                nop
            """.trimIndent(),
        )

        // Ensure soft keyboard hides reliably on non-Samsung devices (e.g. OnePlus + Gboard) after pressing Enter
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/utils/ImeUtil;",
            methodName = "hideKeyboard",
            parameterTypes = listOf("Landroid/app/Activity;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->forceHideKeyboardCompat(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        // Guarantee HomePageSettings.getHomePage() NEVER returns null/"null"/empty (fixes "Address null unavailable")
        val getHomePageMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/homepage/HomePageSettings;",
            methodName = "getHomePage",
            parameterTypes = emptyList(),
            returnType = "Ljava/lang/String;",
        )
        getHomePageMethod.implementation!!.instructions
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_OBJECT) idx else null }
            .reversed()
            .forEach { retIdx ->
                val reg = (getHomePageMethod.implementation!!.instructions.elementAt(retIdx) as OneRegisterInstruction).registerA
                getHomePageMethod.addInstructions(
                    retIdx,
                    """
                        invoke-static {v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->ensureValidHomepageUrl(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }

        // Embed native SBrowserX Start Page directly inside Samsung's QuickAccessPageView (internet-native://newtab/)
        // Note: check p0 liveness carefully - reload() & initializeIfNeeded()'s 2nd return overwrite p0!
        val qaInitMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/QuickAccessPageView;",
            methodName = "initializeIfNeeded",
            parameterTypes = listOf("Z", "Z"),
            returnType = "V",
        )
        val qaInitInsns = qaInitMethod.implementation!!.instructions.toList()
        val firstRetIdx = qaInitInsns.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
        if (firstRetIdx >= 0) {
            // At the first return-void (right after addView + addOnGlobalLayoutListenerToCaptureBitmap), p0 is QuickAccessPageView
            qaInitMethod.addInstruction(
                firstRetIdx,
                "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXNativeStartPageView;->syncOnQuickAccessView(Landroid/view/ViewGroup;)V",
            )
        }
        // In onAttachedToWindow(), defer via post() so we never mutate ViewGroup children mid-attach
        val qaAttachMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/QuickAccessPageView;",
            methodName = "onAttachedToWindow",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        val qaAttachInsns = qaAttachMethod.implementation!!.instructions.toList()
        qaAttachMethod.addInstruction(
            qaAttachInsns.size - 1,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXNativeStartPageView;->syncOnQuickAccessViewDeferred(Landroid/view/ViewGroup;)V",
        )
        // Cleanly remove our overlay when QuickAccessPageView.destroy() runs
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/QuickAccessPageView;",
            methodName = "destroy",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXNativeStartPageView;->cleanupOnDestroy(Landroid/view/ViewGroup;)V",
        )
        // In reload(), p0 is overwritten at line 1 -> hook safely at index 0!
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/QuickAccessPageView;",
            methodName = "reload",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXNativeStartPageView;->syncOnQuickAccessView(Landroid/view/ViewGroup;)V",
        )

        // Sanitize every navigation URL in SBrowserTabBaseImpl.loadUrl & TerraceLoadUrlParams.<init>
        // so null/"null"/"http://null/" or stale 127.0.0.1 ports can NEVER reach Chromium
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTabBaseImpl;",
            methodName = "loadUrl",
            parameterTypes = listOf("Landroid/content/Intent;", "Ljava/lang/String;", "I", "Ljava/lang/String;", "Z", "I"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->sanitizeNavigationUrl(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        )

        // Auto-recover if a Start Page or null main-frame load ever fails (e.g. Doze socket reset or restored tab)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTabBaseImpl;",
            methodName = "onLoadFailed",
            parameterTypes = listOf("Z", "Z", "I", "Ljava/lang/String;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0, p1, p2, p3, p4}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onTabLoadFailed(Ljava/lang/Object;ZZILjava/lang/String;)V",
        )

        // Filter local SBrowserX Start Page (http://127.0.0.1:...) entries out of History list
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sites/history/controller/HistoryController;",
            methodName = "onHistoryReceived",
            parameterTypes = listOf("Ljava/util/List;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->filterStartPageFromHistory(Ljava/util/List;)V
            """.trimIndent(),
        )

        // Prevent regional google.com New Tab override from ignoring SBrowserX Start Page or Quick Access
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/homepage/HomePageSettings;",
            methodName = "supportGoogleNewTab",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // Intercept More Menu -> "Browsing assist" click to launch Gemini 2.5 Flash AI Page Summary
        findMethodOrThrow(
            classType = APP_MENU_HANDLER_CLASS,
            methodName = "onBrowsingAssistClicked",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->handleBrowsingAssistClick(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbrowserx_stock_assist
                return-void
                :sbrowserx_stock_assist
                nop
            """.trimIndent(),
        )

        // Video Assistant Pro - Phase 1 v2
        // 1a. MediaHandler.setVAVisibility()V -> replace mClient.isMuted() with isClientEffectivelyMuted()
        val setVaVisMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/MediaHandler;",
            methodName = "setVAVisibility",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        val setVaInsns = setVaVisMethod.implementation!!.instructions.toList()
        val mutedIdx = setVaInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference?.toString()?.contains("->isMuted()Z") == true
        }
        if (mutedIdx >= 0) {
            val reg = (setVaInsns[mutedIdx] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC
            setVaVisMethod.replaceInstruction(
                mutedIdx,
                "invoke-static {v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isClientEffectivelyMuted(Ljava/lang/Object;)Z",
            )
        }

        // 1b. MAManager.showInternal()V (.locals 1) -> allow Video Assistant on muted videos (>=180px)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/MAManager;",
            methodName = "showInternal",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->handleShowInternalWithMuted(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_show
                return-void
                :sbx_va_stock_show
                nop
            """.trimIndent(),
        )

        // 2. MPFullscreenGestureListener.dispatchTouchEvent(MotionEvent)Z (.locals 3) -> long-press 2x speed
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenGestureListener;",
            methodName = "dispatchTouchEvent",
            parameterTypes = listOf("Landroid/view/MotionEvent;"),
            returnType = "Z",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onFullscreenTouchEvent(Ljava/lang/Object;Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_touch
                const/4 v0, 0x1
                return v0
                :sbx_va_stock_touch
                nop
            """.trimIndent(),
        )

        // 3. MPFullScreenPlaybackRateView.setInitialSpeed()V & showPlaybackSpeedView()V -> 2.5x / 3.0x / 4.0x
        val speedInitMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullScreenPlaybackRateView;",
            methodName = "setInitialSpeed",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        speedInitMethod.addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->beforeSetInitialSpeed(Ljava/lang/Object;)V",
        )
        speedInitMethod.addInstructions(
            speedInitMethod.implementation!!.instructions.count() - 1,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->enhancePlaybackRateView(Ljava/lang/Object;)V",
        )
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullScreenPlaybackRateView;",
            methodName = "showPlaybackSpeedView",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->enhancePlaybackRateView(Ljava/lang/Object;)V",
        )

        // 3b. MPFullScreenPlaybackRateView$1.onCheckedChanged(RadioGroup, I)V -> handle 2.5/3.0/4.0 without OOB on sPlaybackRates[8]
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullScreenPlaybackRateView\$1;",
            methodName = "onCheckedChanged",
            parameterTypes = listOf("Landroid/widget/RadioGroup;", "I"),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onSpeedRadioChecked(Ljava/lang/Object;Landroid/widget/RadioGroup;I)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_speed_chk
                return-void
                :sbx_va_stock_speed_chk
                nop
            """.trimIndent(),
        )

        // 4. MPFullscreenGestureListener$1.onDoubleTap(MotionEvent)Z -> configurable seek step (5/10/15/30s)
        val dtapMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenGestureListener\$1;",
            methodName = "onDoubleTap",
            parameterTypes = listOf("Landroid/view/MotionEvent;"),
            returnType = "Z",
        )
        val dtapInsns = dtapMethod.implementation!!.instructions.toList()
        val mulIdx = dtapInsns.indexOfFirst {
            it.opcode == Opcode.MUL_INT_LIT16 &&
                (it as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)?.narrowLiteral == 10000
        }
        if (mulIdx >= 0) {
            dtapMethod.removeInstruction(mulIdx)
            dtapMethod.addInstructions(
                mulIdx,
                """
                    invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->getDoubleTapSeekMs()I
                    move-result v3
                    mul-int/2addr v3, p1
                """.trimIndent(),
            )
        }

        // 4b. MPFullscreenMediaControlsView.stepSeek(I)V -> apply same seek step (5/10/15/30s) to << / >> buttons too
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenMediaControlsView;",
            methodName = "stepSeek",
            parameterTypes = listOf("I"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->adjustSeekStepMs(I)I
                move-result p1
            """.trimIndent(),
        )

        // 5. MPFullscreenDTapSeekAnimView.showDoubleTapAnimation(I)V -> update seek step label dynamically
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenDTapSeekAnimView;",
            methodName = "showDoubleTapAnimation",
            parameterTypes = listOf("I"),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->updateDoubleTapSeekLabel(Ljava/lang/Object;)V",
        )

        // 6. MPFullscreenMoreMenu.show() & lambda$new$0(MenuItem) -> Double-tap seek step right inside player 3-dots menu
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenMoreMenu;",
            methodName = "show",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->injectFullscreenMoreMenuItems(Ljava/lang/Object;)V",
        )
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenMoreMenu;",
            methodName = "lambda\$new\$0",
            parameterTypes = listOf("Landroid/view/MenuItem;"),
            returnType = "Z",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->handleFullscreenMoreMenuClick(Ljava/lang/Object;Landroid/view/MenuItem;)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_menu
                const/4 v0, 0x1
                return v0
                :sbx_va_stock_menu
                nop
            """.trimIndent(),
        )

        // Video Assistant Pro - Phase 2 v2 (all hooks strictly at index 0 -> zero R8 register clobbering)
        // 7a. MPFullscreenFeatureTopView.show(Animation)V (index 0) -> apply contrast top scrim gradient
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenFeatureTopView;",
            methodName = "show",
            parameterTypes = listOf("Landroid/view/animation/Animation;"),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->applyTopScrimGradient(Ljava/lang/Object;)V",
        )

        // 7b. MPFullscreenFeatureTopView.updateFeatureTopViewBg(Z)V (index 0) -> keep contrast scrim when visible
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenFeatureTopView;",
            methodName = "updateFeatureTopViewBg",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onUpdateTopViewBg(Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_topbg
                return-void
                :sbx_va_stock_topbg
                nop
            """.trimIndent(),
        )

        // 7c. MPFullscreenFeatureView.updateChildView()V (index 0) -> sync landscape-only quick action bar (Capture, Loop, Sleep, Download)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenFeatureView;",
            methodName = "updateChildView",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->syncBottomFeatureBar(Ljava/lang/Object;)V",
        )

        // 7d. MPFullscreenFeatureView.updateBottomLayoutMargins(I)V (index 0) -> re-sync visibility & position on orientation/width change
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenFeatureView;",
            methodName = "updateBottomLayoutMargins",
            parameterTypes = listOf("I"),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->syncBottomFeatureBar(Ljava/lang/Object;)V",
        )

        // 8. MPFullscreenMainController.notifyVideoPlaybackCompleted()V -> Loop video support
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenMainController;",
            methodName = "notifyVideoPlaybackCompleted",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->handleVideoCompletedForLoop(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_complete
                return-void
                :sbx_va_stock_complete
                nop
            """.trimIndent(),
        )

        // 8b. MPFullscreenMainController.notifyVideoPlaybackStateChanged(Z)V (index 0) -> Loop video for Chromium/Terrace web videos
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenMainController;",
            methodName = "notifyVideoPlaybackStateChanged",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onVideoPlaybackStateChangedForLoop(Ljava/lang/Object;Z)V",
        )

        // 9b. Video Assistant Pro: One UI 8.5 Glass Pill (MAButtonView) & Unlock YouTube PiP
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/item/PopupVideo;",
            methodName = "<init>",
            parameterTypes = listOf("Landroid/app/Activity;"),
            returnType = "V",
        ).let { m ->
            val insns = m.implementation!!.instructions
            m.addInstruction(
                insns.size - 1,
                "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->registerPopupVideoItem(Ljava/lang/Object;)V",
            )
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/MAManager;",
            methodName = "startPopup",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->tryStartPopupUnblocked(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_start_popup
                return-void
                :sbx_va_stock_start_popup
                nop
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/MAController;",
            methodName = "shouldDimmed",
            parameterTypes = listOf("I"),
            returnType = "Z",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->shouldForceEnableMediaAssistantItem(Ljava/lang/Object;I)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_dimmed
                const/4 v0, 0x0
                return v0
                :sbx_va_stock_dimmed
                nop
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/FeaturePopupVideo;",
            methodName = "isReady",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->shouldForceEnablePopupVideo(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_va_stock_popup_ready
                const/4 v0, 0x1
                return v0
                :sbx_va_stock_popup_ready
                nop
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
            methodName = "updateButtonView",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->styleMediaAssistantPill(Ljava/lang/Object;)V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
            methodName = "getVAViewWidth",
            parameterTypes = emptyList(),
            returnType = "I",
        ).let { m ->
            val insns = m.implementation!!.instructions
            for (idx in insns.indices.reversed()) {
                val op = insns[idx].opcode.name
                if (op == "RETURN") {
                    val reg = (insns[idx] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                    m.addInstructions(
                        idx,
                        """
                            invoke-static {p0, v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->resolveVAViewWidth(Ljava/lang/Object;I)I
                            move-result v$reg
                        """.trimIndent(),
                    )
                    break
                }
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/background_play_custom/BackgroundPlayCustomData;",
            methodName = "isBlocked",
            parameterTypes = listOf("Ljava/lang/String;"),
            returnType = "Z",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 3) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_stock_bg_blocked
                        const/4 v0, 0x0
                        return v0
                        :sbx_stock_bg_blocked
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/pip/PictureInPictureController;",
            methodName = "shouldAttempt",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_stock_should_attempt_pip
                        const/4 v0, 0x1
                        return v0
                        :sbx_stock_should_attempt_pip
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/pip/PictureInPictureController;",
            methodName = "shouldSkipToEnterPip",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_stock_skip_pip
                        const/4 v0, 0x0
                        return v0
                        :sbx_stock_skip_pip
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
            methodName = "show",
            parameterTypes = listOf("Landroid/graphics/Rect;", "Landroid/graphics/Rect;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->styleMediaAssistantPillWithRect(Ljava/lang/Object;Landroid/graphics/Rect;)V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
            methodName = "updateChildItemsVisibility",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->styleMediaAssistantPill(Ljava/lang/Object;)V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/tab/TabActivity;",
            methodName = "onPictureInPictureModeChanged",
            parameterTypes = listOf("Z", "Landroid/content/res/Configuration;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onActivityPipModeChanged(Ljava/lang/Object;Z)V",
        )

        // 9a-pip. Block automatic pause during PiP transition (only inject v0 when registerCount >= 2 so p0 is never clobbered)
        listOf(
            "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenMainController;" to "pauseVideo",
            "Lcom/sec/android/app/sbrowser/media/player/manager/MPManager;" to "pauseVideo",
            "Lcom/sec/android/app/sbrowser/media/MediaHandler;" to "pause",
            "Lcom/sec/android/app/sbrowser/media/MediaHandler;" to "onTabHidden",
        ).forEach { (clsType, mName) ->
            val m = findMethodOrThrow(
                classType = clsType,
                methodName = mName,
                parameterTypes = emptyList(),
                returnType = "V",
            )
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->shouldBlockAutoPauseForPip()Z
                        move-result v0
                        if-eqz v0, :sbx_allow_pip_pause
                        return-void
                        :sbx_allow_pip_pause
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 9a-pill-dismiss. Suppress stock 3s auto-hide timer (custom PopupWindow manages its own timeout)
        // and dismiss immediately when MAButtonView actually hides/detaches from screen.
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
            methodName = "mHideRunnable\$lambda\$0",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;"),
            returnType = "V",
        ).addInstruction(
            0,
            "return-void",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
            methodName = "hide",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->scheduleDismissPillPopup()V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
            methodName = "removeViewFromParent",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->dismissPillPopup()V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/terrace/content/browser/media/TinBrowserMediaPlayerManagerClientJni;",
            methodName = "pause",
            parameterTypes = listOf("J"),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->shouldBlockAutoPauseForPip()Z
                move-result v0
                if-eqz v0, :sbx_allow_jni_pause
                return-void
                :sbx_allow_jni_pause
                nop
            """.trimIndent(),
        )



        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/tab/TabActivity;",
            methodName = "onStop",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->dismissPillPopup()V",
        )

        // 9a-pip-bgplay. Keep BackgroundPlay enabled throughout active PiP session (zero register overhead)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/common/BackgroundPlayHandler;",
            methodName = "setBackgroundPlayEnabled",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->adjustBackgroundPlayForPip(Z)Z
                move-result p1
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/terrace/Terrace;",
            methodName = "setBackgroundPlayAllowed",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->adjustBackgroundPlayForPip(Z)Z
                move-result p1
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/terrace/browser/prefs/TinPrefServiceBridge;",
            methodName = "setBackgroundPlayEnabled",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).let { m ->
            val argReg = if (com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(m.accessFlags)) "p0" else "p1"
            m.addInstructions(
                0,
                """
                    invoke-static {$argReg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->adjustBackgroundPlayForPip(Z)Z
                    move-result $argReg
                """.trimIndent(),
            )
        }

        listOf(
            "Lcom/sec/android/app/sbrowser/media/mediasession/MediaSessionHelper;" to "pauseMediaSession",
            "Lcom/sec/terrace/content/browser/media/TinMediaSession;" to "suspend",
            "Lcom/sec/terrace/content/browser/media/TinMediaSession;" to "stop",
            "Lcom/sec/terrace/Terrace;" to "suspendMediaSession",
        ).forEach { (clsType, mName) ->
            val m = findMethodOrThrow(
                classType = clsType,
                methodName = mName,
                parameterTypes = emptyList(),
                returnType = "V",
            )
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->shouldBlockAutoPauseForPip()Z
                        move-result v0
                        if-eqz v0, :sbx_allow_ms_pause
                        return-void
                        :sbx_allow_ms_pause
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/terrace/content/browser/media/TinMediaSession;",
            methodName = "didReceiveAction",
            parameterTypes = listOf("I"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onMediaSessionAction(I)V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/mediasession/MediaSessionHelper$3;",
            methodName = "mediaSessionStateChanged",
            parameterTypes = listOf("Z", "Z"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onMediaSessionStateChanged(ZZ)V",
        )

        // 9a-pip-webcontents. Keep WebContents visible during PiP so Chromium does not release hardware video decoder
        findMethodOrThrow(
            classType = "Lcom/sec/terrace/content/browser/TinWebContentsImpl;",
            methodName = "updateWebContentsVisibility",
            parameterTypes = listOf("I"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->adjustWebContentsVisibilityForPip(I)I
                move-result p1
            """.trimIndent(),
        )

        listOf(
            "Lcom/sec/terrace/Terrace;" to "wasHidden",
            "Lcom/sec/terrace/Terrace;" to "hide",
            "Lcom/sec/terrace/content/browser/TinContentViewCore;" to "wasHidden",
            "Lcom/sec/terrace/content/browser/TinContentViewCore;" to "onHide",
        ).forEach { (clsType, mName) ->
            val m = findMethodOrThrow(
                classType = clsType,
                methodName = mName,
                parameterTypes = emptyList(),
                returnType = "V",
            )
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_allow_was_hidden
                        return-void
                        :sbx_allow_was_hidden
                        nop
                    """.trimIndent(),
                )
            }
        }

        listOf(
            "Lcom/sec/android/app/sbrowser/tab/TabActivity;" to "isWebContentsVisible",
            "Lcom/sec/terrace/content/browser/TinWebContentsImpl;" to "isVisible",
            "Lcom/sec/terrace/Terrace;" to "isPictureInPictureAllowedForFullscreenVideo",
            "Lcom/sec/terrace/Terrace;" to "isPictureInPictureEnabled",
        ).forEach { (clsType, mName) ->
            val m = findMethodOrThrow(
                classType = clsType,
                methodName = mName,
                parameterTypes = emptyList(),
                returnType = "Z",
            )
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_stock_wc_visible
                        const/4 v0, 0x1
                        return v0
                        :sbx_stock_wc_visible
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 9a-pip-stock-guard. Prevent stock PictureInPictureController & ambient gradient from overwriting our PiP params/layout
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/pip/PictureInPictureController;",
            methodName = "onPictureInPictureModeChanged",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_allow_stock_pip_changed
                        return-void
                        :sbx_allow_stock_pip_changed
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/pip/PictureInPictureController;",
            methodName = "updatePictureInPictureParams",
            parameterTypes = emptyList(),
            returnType = "V",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_allow_stock_pip_params
                        return-void
                        :sbx_allow_stock_pip_params
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenAmbientController;",
            methodName = "showGradient",
            parameterTypes = emptyList(),
            returnType = "V",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_allow_ambient_grad
                        return-void
                        :sbx_allow_ambient_grad
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/tab/TabActivity;",
            methodName = "onUserLeaveHint",
            parameterTypes = emptyList(),
            returnType = "V",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onActivityUserLeaveHint(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :sbx_allow_user_leave_hint
                        return-void
                        :sbx_allow_user_leave_hint
                        nop
                    """.trimIndent(),
                )
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/view/MPFullscreenMainView;",
            methodName = "onConfigurationChanged",
            parameterTypes = listOf("Landroid/content/res/Configuration;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onMainViewConfigurationChanged()V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenMainController;",
            methodName = "destroy",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onMainControllerDestroyed(Ljava/lang/Object;)V",
        )

        // 9a-splitscreen-va. Issue #63: allow Video Assistant in split-screen / multi-window mode
        val stripMultiWindowChecks: (app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) -> Unit = { m ->
            val impl = m.implementation
            if (impl != null) {
                val insns = impl.instructions
                for (i in insns.size - 2 downTo 0) {
                    val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val isMwCall = (ref.definingClass == "Lcom/sec/android/app/sbrowser/media/common/MediaUtils;" && ref.name == "isMultiWindow") ||
                        (ref.definingClass == "Landroid/app/Activity;" && ref.name == "isInMultiWindowMode")
                    if (isMwCall) {
                        val next = insns[i + 1]
                        if (next.opcode == Opcode.MOVE_RESULT) {
                            val reg = (next as OneRegisterInstruction).registerA
                            m.replaceInstruction(i, if (reg < 16) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0")
                            m.removeInstruction(i + 1)
                        }
                    }
                }
            }
        }
        listOf(
            "Lcom/sec/android/app/sbrowser/media/assistant/MAController;",
            "Lcom/sec/android/app/sbrowser/media/assistant/MAManager;",
            "Lcom/sec/android/app/sbrowser/media/assistant/view/MAButtonView;",
        ).forEach { cls ->
            runCatching {
                mutableClassDefBy(cls).methods.forEach(stripMultiWindowChecks)
            }
        }
        runCatching {
            val m = findMethodOrThrow(
                classType = "Lcom/sec/android/app/sbrowser/media/common/MediaUtils;",
                methodName = "isValidStateForVideoAssistant",
                parameterTypes = listOf("Landroid/app/Activity;"),
                returnType = "Z",
            )
            stripMultiWindowChecks(m)
        }

        // 9a-ime-delay. Clamp artificial soft keyboard show delay for snappier responsiveness
        runCatching {
            findMethodOrThrow(
                classType = "Lcom/sec/android/app/sbrowser/common/utils/ImeUtil;",
                methodName = "showKeyboardWithDelayIfFocused",
                parameterTypes = listOf("Landroid/view/View;", "J"),
                returnType = "V",
            ).addInstructions(
                0,
                """
                    invoke-static {p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->clampKeyboardDelay(J)J
                    move-result-wide p1
                """.trimIndent(),
            )
        }

        // 9a-pip-audiofocus. Allow PiP video to keep playing when other apps take audio focus (opt-in)
        listOf(
            "Lorg/chromium/media/AudioFocusDelegateAndroid;",
            "Lcom/sec/android/app/sbrowser/media/player/video/MPStandaloneVideoView;",
        ).forEach { afClsName ->
            runCatching { mutableClassDefBy(afClsName) }.getOrNull()?.let { afCls ->
                afCls.methods.firstOrNull {
                    it.name == "onAudioFocusChange" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf("I") &&
                        it.returnType == "V"
                }?.let { m ->
                    if ((m.implementation?.registerCount ?: 0) >= 3) {
                        m.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->shouldIgnoreAudioFocusLossInPip(I)Z
                                move-result v0
                                if-eqz v0, :sbx_allow_af_change
                                return-void
                                :sbx_allow_af_change
                                nop
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        // 9a-pip-hidden-fix. Prevent C++ WebMediaPlayerImpl from thinking tab/activity is hidden (stops 260ms pause/relayout loop)
        findMethodOrThrow(
            classType = "Lcom/sec/terrace/Terrace;",
            methodName = "setHasPersistentVideo",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->adjustBackgroundPlayForPip(Z)Z
                move-result p1
            """.trimIndent(),
        )

        listOf(
            "Lcom/sec/terrace/Terrace;" to "isHidden",
            "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenMainController;" to "isActivityHidden",
        ).forEach { (clsType, mName) ->
            val m = findMethodOrThrow(
                classType = clsType,
                methodName = mName,
                parameterTypes = emptyList(),
                returnType = "Z",
            )
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                        move-result v0
                        if-eqz v0, :sbx_allow_hidden_check
                        const/4 v0, 0x0
                        return v0
                        :sbx_allow_hidden_check
                        nop
                    """.trimIndent(),
                )
            }
        }

        runCatching { mutableClassDefBy("Lorg/chromium/content/browser/webcontents/WebContentsImpl;") }.getOrNull()?.let { wcCls ->
            listOf("onHide", "wasHidden").forEach { mName ->
                wcCls.methods.firstOrNull {
                    it.name == mName && it.parameterTypes.isEmpty() && it.returnType == "V"
                }?.let { m ->
                    if ((m.implementation?.registerCount ?: 0) >= 2) {
                        m.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->isAutoEnterPipRequested()Z
                                move-result v0
                                if-eqz v0, :sbx_allow_wc_hide
                                return-void
                                :sbx_allow_wc_hide
                                nop
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        runCatching { mutableClassDefBy("Lorg/chromium/ui/base/WindowAndroid;") }.getOrNull()?.let { waCls ->
            waCls.methods.firstOrNull {
                it.name == "onVisibilityChanged" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
                    it.returnType == "V"
            }?.addInstructions(
                0,
                """
                    invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->adjustBackgroundPlayForPip(Z)Z
                    move-result p1
                """.trimIndent(),
            )
        }

        // 9. MPFullscreenMainController + MPFullscreenBrightnessController -> remember last video player brightness (#49)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenMainController;",
            methodName = "setBrightness",
            parameterTypes = listOf("I"),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onBrightnessOverridden(Ljava/lang/Object;I)V",
        )
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenBrightnessController;",
            methodName = "setOverridedBrightness",
            parameterTypes = listOf("I"),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onBrightnessOverridden(Ljava/lang/Object;I)V",
        )
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/media/player/fullscreen/controller/MPFullscreenMainController;",
            methodName = "notifyMainViewInitialized",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXVideoHelper;->onMainControllerViewInitialized(Ljava/lang/Object;)V",
        )

        // Eliminate per-frame Binder IPC + SecurityException/FallbackException.printStackTrace() spam on UI thread
        // from DeviceSettings.isHideCutoutCameraTurnedOn(Context)Z on cloned/re-signed packages (always returned false anyway).
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
            methodName = "isHideCutoutCameraTurnedOn",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // Prevent stock HideToolbarManager.onDestroy() crash ("The Sbixby instance is NULL")
        // on renamed packages and non-Samsung devices (matches Samsung Beta APK behavior).
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/hide_toolbar/HideToolbarManager;",
            methodName = "initBixbyInterativeGuide",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(0, "return-void")

        // Throttle redundant HideToolbarCaptureHelper.forceCapture() bursts during IME open/close
        // (stock Samsung Internet fires 18-19 synchronous software bitmap captures per keyboard animation).
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/hide_toolbar/HideToolbarCaptureHelper;",
            methodName = "forceCapture",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->shouldSkipForceCapture(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :cond_sbx_cap_go
                return-void
                :cond_sbx_cap_go
            """.trimIndent(),
        )

        // Coalesce identical back-to-back setBrowserControlsState calls for the same tab during IME resize.
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/hide_toolbar/HideToolbarManager;",
            methodName = "setBrowserControlsState",
            parameterTypes = listOf(
                "Lcom/sec/android/app/sbrowser/common/model/sbrowser_tab/SBrowserTabDelegate;",
                "I",
                "Z",
            ),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1, p2, p3}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->shouldSkipControlsState(Ljava/lang/Object;IZ)Z
                move-result v0
                if-eqz v0, :cond_sbx_ctl_go
                return-void
                :cond_sbx_ctl_go
            """.trimIndent(),
        )

        // Inject "SBrowserX Start Page" option inside native Settings -> Homepage screen
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/homepage/HomePagePreferenceFragment;",
            methodName = "onResume",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->injectStartPageIntoHomepageSettings(Ljava/lang/Object;)V",
        )

        // Hide internal 127.0.0.1 loopback address and prevent "about:blank" in Standard/Bottom and Compact omniboxes
        listOf(
            "Lcom/sec/android/app/sbrowser/omnibox/LocationBar;",
            "Lcom/sec/android/app/sbrowser/omnibox/UrlBar;",
        ).forEach { omniboxCls ->
            findMethodOrThrow(
                classType = omniboxCls,
                methodName = "setUrlToEditText",
                parameterTypes = listOf("Ljava/lang/String;", "Z"),
                returnType = "V",
            ).addInstructions(
                0,
                """
                    invoke-static {p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->shouldForceBlankOmnibox(Ljava/lang/String;Z)Z
                    move-result p2
                    invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->sanitizeOmniboxUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """.trimIndent(),
            )
        }

        // Show clean "SBrowserX Start Page" label instead of http://127.0.0.1:47391/ in Settings -> Homepage
        val hpSummaryMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/homepage/HomePagePreferenceFragment;",
            methodName = "getHomepageSummary",
            parameterTypes = listOf("I"),
            returnType = "Ljava/lang/String;",
        )
        val retIndices = hpSummaryMethod.implementation!!.instructions
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_OBJECT) idx else null }
            .reversed()
        for (retIdx in retIndices) {
            val reg = (hpSummaryMethod.implementation!!.instructions.elementAt(retIdx) as OneRegisterInstruction).registerA
            hpSummaryMethod.addInstructions(
                retIdx,
                """
                    invoke-static {v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->formatStartPageDisplayUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        // Show clean "SBrowserX Start Page" label in Main Settings -> Homepage summary (or Custom URL if selected)
        val mainSettingsHpMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/SettingsFragment;",
            methodName = "updateHomepageSummary",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        val mainHpInsns = mainSettingsHpMethod.implementation!!.instructions.toList()
        val spanIdx = mainHpInsns.indexOfFirst { insn ->
            val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            insn.opcode == Opcode.NEW_INSTANCE &&
                ref is com.android.tools.smali.dexlib2.iface.reference.TypeReference &&
                ref.type == "Landroid/text/SpannableString;"
        }
        if (spanIdx >= 0) {
            // Insert at spanIdx + 1 (after new-instance SpannableString, which is the :cond_1 branch target!)
            mainSettingsHpMethod.addInstructions(
                spanIdx + 1,
                """
                    invoke-static {v0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->formatMainSettingsHomepageSummary(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                """.trimIndent(),
            )
        }

        // Hide stock "Default" (carrier Google URL) & "Current page" options in Settings -> Homepage,
        // leaving ONLY two clean choices: "SBrowserX Start Page" (with live blue gear -> our settings) & "Custom page"
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/homepage/HomePageSettings;",
            methodName = "getDefaultHomePage",
            parameterTypes = emptyList(),
            returnType = "Ljava/lang/String;",
        ).addInstructions(
            0,
            """
                const-string p0, "internet-native://newtab/"
                return-object p0
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/homepage/HomePagePreferenceFragment;",
            methodName = "shouldHideCurrentPageOption",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // Tapping the blue gear icon next to "SBrowserX Start Page" opens SBrowserXStartPageSettingsActivity
        // directly instead of Samsung's dead stock QuickAccessPreferenceFragment!
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/homepage/HomePagePreferenceFragment;",
            methodName = "showHomePageSettings",
            parameterTypes = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryOpenStartPageSettingsFromDialog(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_stock_hp_settings
                return-void
                :sbx_stock_hp_settings
                nop
            """.trimIndent(),
        )

        // Intercept CheckBoxPreferenceRadio.setPreferenceSummary(String)V so stock "Web shortcuts" never overwrites our summary
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/CheckBoxPreferenceRadio;",
            methodName = "setPreferenceSummary",
            parameterTypes = listOf("Ljava/lang/String;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->filterHomepageRadioSummary(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """.trimIndent(),
        )

        // Keep HomePagePreferenceFragment radio titles/summaries synced ("SBrowserX Start Page" + clean Custom Page)
        val hpUpdateGuiMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/homepage/HomePagePreferenceFragment;",
            methodName = "updateSummaryAndGui",
            parameterTypes = listOf("I"),
            returnType = "V",
        )
        val hpGuiRetIndices = hpUpdateGuiMethod.implementation!!.instructions
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
            .reversed()
        for (retIdx in hpGuiRetIndices) {
            hpUpdateGuiMethod.addInstruction(
                retIdx,
                "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onHomepageFragmentUpdated(Ljava/lang/Object;)V",
            )
        }

        // Keep "Add page to -> Quick access" available when SBrowserX Start Page is enabled.
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/menu/AddToMenu;",
            methodName = "canAddToQuickAccess",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->overrideCanAddToQuickAccess(Ljava/lang/Object;)I
                        move-result v0
                        if-ltz v0, :sbrowserx_stock_can_add_qa
                        return v0
                        :sbrowserx_stock_can_add_qa
                        nop
                    """.trimIndent(),
                )
            }
        }

        // Override SBrowserViewModel.canAddQuickAccess(url) result inside AddToMenu.getAddToAvailable()
        // so the "Quick access" item appears for any http/https page when SBrowserX Start Page is enabled.
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/menu/AddToMenu;",
            methodName = "getAddToAvailable",
            parameterTypes = emptyList(),
            returnType = "Ljava/util/ArrayList;",
        ).let { m ->
            val impl = m.implementation ?: error("AddToMenu.getAddToAvailable has no implementation")
            val insns = impl.instructions.toList()
            var patched = false
            for (i in 0 until insns.size - 1) {
                val insn = insns[i]
                val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                if (ref is com.android.tools.smali.dexlib2.iface.reference.MethodReference &&
                    ref.name == "canAddQuickAccess" &&
                    ref.definingClass == "Lcom/sec/android/app/sbrowser/viewmodel/SBrowserViewModel;"
                ) {
                    val moveInsn = insns[i + 1]
                    if (moveInsn is com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction &&
                        insn is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
                    ) {
                        val urlReg = insn.registerD
                        val resReg = moveInsn.registerA
                        m.addInstructions(
                            i + 2,
                            """
                                invoke-static {v$urlReg, v$resReg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->overrideCanAddQuickAccessForUrl(Ljava/lang/String;Z)Z
                                move-result v$resReg
                            """.trimIndent(),
                        )
                        patched = true
                        break
                    }
                }
            }
            check(patched) { "Failed to patch canAddQuickAccess call in AddToMenu.getAddToAvailable" }
        }

        // Route "Add page to -> Quick access" to SBrowserX Start Page when it is the active start page,
        // or fall through to Samsung's stock QuickAccess when stock QuickAccess is selected.
        // AddToMenu.addQuickAccess()V (.locals 4 -> v0 free)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/menu/AddToMenu;",
            methodName = "addQuickAccess",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryAddCurrentPageToStartPage(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbrowserx_stock_add_qa
                return-void
                :sbrowserx_stock_add_qa
                nop
            """.trimIndent(),
        )

        // Optional long-press on Home button: close all background tabs & open/reload Start Page.
        // ToolbarEventHandler.performToolbarButtonLongClick(I)Z (.locals 7 -> v0 free)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/toolbar/ToolbarEventHandler;",
            methodName = "performToolbarButtonLongClick",
            parameterTypes = listOf("I"),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onToolbarButtonLongClick(Ljava/lang/Object;I)Z
                move-result v0
                if-eqz v0, :sbrowserx_orig_toolbar_long_click
                const/4 v0, 0x1
                return v0
                :sbrowserx_orig_toolbar_long_click
                nop
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/toolbar/ToolbarEventHandler;",
            methodName = "onTabsLongClicked",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).let { m ->
            if ((m.implementation?.registerCount ?: 0) >= 2) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onToolbarTabsLongClick(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :sbrowserx_orig_tabs_long_click
                        const/4 v0, 0x1
                        return v0
                        :sbrowserx_orig_tabs_long_click
                        nop
                    """.trimIndent(),
                )
            }
        }

        // Inject Permissions, Privacy Notice History & Debug Settings buttons cleanly into AboutFragment
        // AboutFragment.onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V (.locals 9)
        val aboutOnViewCreated = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/settings/about/AboutFragment;",
            methodName = "onViewCreated",
            parameterTypes = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        )
        val aboutRetIndices = aboutOnViewCreated.implementation!!.instructions
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
            .reversed()
        for (retIdx in aboutRetIndices) {
            aboutOnViewCreated.addInstruction(
                retIdx,
                "invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onAboutFragmentViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
            )
        }

        // Native cold-start hook for "Always open clean start page":
        // 1) MainViewTabManager.onReadyToCreateTab records whether this cold launch is from app icon (no URL, not recreating).
        // 2) MainViewImpl.onTabStateLoaded fires when async TabSaver.restoreTabs() actually finishes.
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/tab/MainViewTabManager;",
            methodName = "onReadyToCreateTab",
            parameterTypes = listOf("Ljava/lang/String;", "Z", "Landroid/content/Intent;"),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0, p1, p3}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onReadyToCreateTabStart(Ljava/lang/Object;Ljava/lang/String;Landroid/content/Intent;)V",
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/tab_manager/TabManager;",
            methodName = "restoreTabs",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->shouldSetActiveTabOnRestore(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // v1.6.0: Reuse existing ungrouped, unlocked empty Start Page tab instead of creating duplicates
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/MainViewImpl;",
            methodName = "launchNewTab",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryReuseEmptyStartPageTab(Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :sbx_stock_new_tab_1
                return-void
                :sbx_stock_new_tab_1
                nop
            """.trimIndent(),
        )
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/MainViewImpl;",
            methodName = "launchNewTab",
            parameterTypes = listOf("Z", "I"),
            returnType = "V",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryReuseEmptyStartPageTab(Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :sbx_stock_new_tab_2
                return-void
                :sbx_stock_new_tab_2
                nop
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/MainViewImpl;",
            methodName = "onTabStateLoaded",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstruction(
            0,
            "invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onMainViewTabStateLoaded(Ljava/lang/Object;)V",
        )

        // Hide stock Samsung promo QuickAccess grid in SearchWindow when SBrowserX Start Page is active.
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/search_window/viewmodel/QuickAccessVisibility;",
            methodName = "getVisibility",
            parameterTypes = listOf("Ljava/util/List;", "Ljava/lang/String;"),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->shouldHideStockQuickAccessInSearchWindow()Z
                move-result v0
                if-eqz v0, :sbrowserx_orig_qa_vis
                const/4 v0, 0x0
                return v0
                :sbrowserx_orig_qa_vis
                nop
            """.trimIndent(),
        )

        // Issue #16: Show SBrowserX Start Page shortcuts popup in SearchWindow when address bar is tapped (opt-in)
        // Compact mode status bar blur during URL edit mode (works even when Search History is OFF)
        val urlEditModeClass = "Lcom/sec/android/app/sbrowser/main_view/MainViewUrlEditMode;"
        findMethodOrThrow(
            classType = urlEditModeClass,
            methodName = "onUrlEditModeStarted",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static {v0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onSearchWindowVisibilityChanged(Z)V
            """.trimIndent(),
        )
        findMethodOrThrow(
            classType = urlEditModeClass,
            methodName = "onUrlEditModeFinished",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static {v0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onSearchWindowVisibilityChanged(Z)V
            """.trimIndent(),
        )
        findMethodOrThrow(
            classType = urlEditModeClass,
            methodName = "updateSearchWindowVisibility",
            parameterTypes = listOf("Z"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->adjustSearchWindowVisibility(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // Issue #25: Force Reader Mode on all web pages (opt-in, off by default)
        val readerBtnMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/omnibox/ReaderButton;",
            methodName = "updateReaderButtonStatus",
            parameterTypes = emptyList(),
            returnType = "V",
        )
        val rbInsns = readerBtnMethod.implementation?.instructions
            ?: error("Missing instructions in ReaderButton.updateReaderButtonStatus")
        var isArticleIdx = -1
        for (i in 0 until rbInsns.size - 1) {
            val insn = rbInsns[i]
            if (insn is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction) {
                val ref = insn.reference.toString()
                if (ref.contains("TabDelegate;->isArticle()Z") &&
                    rbInsns[i + 1].opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT
                ) {
                    isArticleIdx = i + 2
                    break
                }
            }
        }
        if (isArticleIdx <= 0) error("Could not locate TabDelegate->isArticle()Z in ReaderButton.updateReaderButtonStatus")
        readerBtnMethod.addInstructions(
            isArticleIdx,
            """
                invoke-static {v0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->shouldTreatAsArticleForReaderButton(Z)Z
                move-result v0
            """.trimIndent(),
        )

        // Issue #35: Closing the only webpage tab opens Start Page instead of exiting app (opt-in)
        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/tab_manager/TabManager;",
            methodName = "closeTabInternal",
            parameterTypes = listOf("Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTab;", "Z"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryHandleCloseLastTabToStartPage(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_stock_close_tab
                return-void
                :sbx_stock_close_tab
                nop
            """.trimIndent(),
        )

        // Issue #64: Pure AMOLED #000000 background & crisp text rendering in Reader Mode Dark theme
        runCatching {
            val readerScriptCls = mutableClassDefBy("Lcom/sec/android/app/sbrowser/reader/ReaderScript;")
            for (mName in listOf("getReaderThemeMethod", "getReaderThemeScript")) {
                readerScriptCls.methods.firstOrNull {
                    it.name == mName && it.returnType == "Ljava/lang/String;"
                }?.let { rm ->
                    val insns = rm.implementation?.instructions ?: return@let
                    for (idx in insns.indices.reversed()) {
                        val insn = insns[idx]
                        if (insn.opcode == Opcode.RETURN_OBJECT) {
                            val reg = (insn as OneRegisterInstruction).registerA
                            val invokeStr = if (reg < 16) {
                                "invoke-static {v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->applyAmoledToReaderThemeJs(Ljava/lang/String;)Ljava/lang/String;"
                            } else {
                                "invoke-static/range {v$reg .. v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->applyAmoledToReaderThemeJs(Ljava/lang/String;)Ljava/lang/String;"
                            }
                            rm.addInstructions(
                                idx,
                                """
                                    $invokeStr
                                    move-result-object v$reg
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/main_view/toolbar/LocationBarListenerHandler${'$'}1;",
            methodName = "onReaderIconClicked",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryHandleForcedReaderClick()Z
                move-result v0
                if-eqz v0, :sbx_stock_reader_click
                return-void
                :sbx_stock_reader_click
                nop
            """.trimIndent(),
        )

        val swViewClass = "Lcom/sec/android/app/sbrowser/search_window/ui/SearchWindowViewImpl;"
        findMethodOrThrow(
            classType = swViewClass,
            methodName = "onMainAdapterTypeChanged",
            parameterTypes = listOf("Ljava/lang/Integer;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onSearchWindowAdapterChanged(Ljava/lang/Object;Ljava/lang/Integer;)V
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = swViewClass,
            methodName = "hasItems",
            parameterTypes = emptyList(),
            returnType = "Z",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->hasSearchWindowItems(Ljava/lang/Object;)Z
                move-result p0
                return p0
            """.trimIndent(),
        )

        // Per-site zoom hooks (ZoomFactor + SBrowserTabBaseImpl)
        val zoomFactorClass = "Lcom/sec/android/app/sbrowser/sbrowser_tab/ZoomFactor;"
        findMethodOrThrow(
            classType = zoomFactorClass,
            methodName = "setConfirmedZoomValue",
            parameterTypes = listOf("D"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onConfirmedZoomValueChanged(Ljava/lang/Object;D)V
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = zoomFactorClass,
            methodName = "updateZoomValueWithoutSync",
            parameterTypes = emptyList(),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryApplyPerSiteZoomFromZoomFactor(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_zoom_stock
                return-void
                :sbx_zoom_stock
                nop
            """.trimIndent(),
        )

        val tabBaseImplClass = "Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTabBaseImpl;"
        findMethodOrThrow(
            classType = tabBaseImplClass,
            methodName = "onUpdateUrl",
            parameterTypes = listOf("Ljava/lang/String;"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onTabUrlOrLoadUpdated(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        findMethodOrThrow(
            classType = tabBaseImplClass,
            methodName = "onLoadFinished",
            parameterTypes = listOf("J", "Ljava/lang/String;", "Z"),
            returnType = "V",
        ).addInstructions(
            0,
            """
                if-eqz p4, :sbx_skip_zoom_load
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onTabUrlOrLoadUpdated(Ljava/lang/Object;)V
                :sbx_skip_zoom_load
                nop
            """.trimIndent(),
        )

        // --- Stage 1 Bookmarks Enhancements (HTML cleanup, domain subtitle, folder count, overflow menu) ---
        val showBmAdapterMethod = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sites/bookmark/view/show_bookmarks/ShowBookmarksViewAdapter;",
            methodName = "onBindViewHolder",
            parameterTypes = listOf(
                "Lcom/sec/android/app/sbrowser/sites/bookmark/view/show_bookmarks/ShowBookmarkViewHolder;",
                "I",
            ),
            returnType = "V",
        )
        val bmBindInsns = showBmAdapterMethod.implementation!!.instructions.toList()
        var bmBindPatched = false
        for (i in bmBindInsns.indices) {
            val mRef = (bmBindInsns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (mRef.name == "bind" && mRef.definingClass == "Lcom/sec/android/app/sbrowser/sites/bookmark/view/show_bookmarks/ShowBookmarkViewHolder;") {
                showBmAdapterMethod.addInstructions(
                    i + 1,
                    """
                        invoke-static {p0, p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXBookmarkEnhancer;->onBindBookmarkViewHolder(Ljava/lang/Object;Ljava/lang/Object;I)V
                    """.trimIndent(),
                )
                bmBindPatched = true
                break
            }
        }
        check(bmBindPatched) { "Failed to locate ShowBookmarkViewHolder.bind in ShowBookmarksViewAdapter.onBindViewHolder" }

        val bmPagePrepareMenu = findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sites/bookmark/view/show_bookmarks/BookmarkPage;",
            methodName = "onPrepareOptionsMenu",
            parameterTypes = listOf("Landroid/view/Menu;"),
            returnType = "V",
        )
        val bmPrepInsns = bmPagePrepareMenu.implementation!!.instructions.toList()
        var bmPrepPatched = false
        for (i in bmPrepInsns.indices) {
            val mRef = (bmPrepInsns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (mRef.name == "onPrepareOptionsMenu" && mRef.definingClass.contains("ShowBookmarksController")) {
                bmPagePrepareMenu.addInstructions(
                    i + 1,
                    """
                        invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXBookmarkEnhancer;->onPrepareBookmarkOptionsMenu(Ljava/lang/Object;Landroid/view/Menu;)V
                    """.trimIndent(),
                )
                bmPrepPatched = true
                break
            }
        }
        check(bmPrepPatched) { "Failed to locate ShowBookmarksController.onPrepareOptionsMenu in BookmarkPage.onPrepareOptionsMenu" }

        findMethodOrThrow(
            classType = "Lcom/sec/android/app/sbrowser/sites/bookmark/view/show_bookmarks/BookmarkPage;",
            methodName = "onOptionsItemSelected",
            parameterTypes = listOf("Landroid/view/MenuItem;"),
            returnType = "Z",
        ).addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXBookmarkEnhancer;->onBookmarkOptionsItemSelected(Ljava/lang/Object;Landroid/view/MenuItem;)Z
                move-result v0
                if-eqz v0, :sbx_bm_menu_continue
                const/4 v0, 0x1
                return v0
                :sbx_bm_menu_continue
                nop
            """.trimIndent(),
        )

    }
}

private fun isTestBuildFromMeta(): Boolean {
    return try {
        val stream = SBrowserPackageRenameTarget::class.java.classLoader
            ?.getResourceAsStream("sbrowserx_build_meta.properties") ?: return false
        val props = java.util.Properties()
        stream.use { props.load(it) }
        val ver = props.getProperty("version", "")
        ver.contains("-test", ignoreCase = true)
    } catch (_: Throwable) {
        false
    }
}
