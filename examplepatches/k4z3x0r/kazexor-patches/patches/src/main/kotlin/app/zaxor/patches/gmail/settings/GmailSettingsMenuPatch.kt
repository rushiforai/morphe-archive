/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/settings/GmailSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 / Core Aurora X0R Control Hub & Lifecycle integration for Gmail X0R

package app.zaxor.patches.gmail.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_SETTINGS
import app.zaxor.patches.gmail.shared.GmailConstants.COMPATIBILITY_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.EXTENSION_MPE
import app.zaxor.patches.gmail.shared.GmailConstants.PACKAGE_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.RUNTIME_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.gmail.shared.addGmailInstructionsAtLabel
import app.zaxor.patches.gmail.shared.gmailMethodsUsing
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private const val GMAIL_APP_TRACE = "HubTikTokApplication"
private const val HUB_PREFERENCE_ACTIVITY =
    "Lcom/google/android/apps/gmail/featurelibraries/settingsv2/impl/activity/HubPreferenceActivity;"
private const val SELECTED_ACCOUNT_DISC =
    "Lcom/google/android/libraries/onegoogle/accountmenu/SelectedAccountDisc;"

@Suppress("unused")
val gmailSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R Control Hub (Global Offline Localization + RTL, 5-Mode Theme Studio, Support Center, Quick Profiles & CrashGuard) into Gmail via Settings overflow menu, account avatar long-press, zaxor-gmail://settings, launcher shortcut, and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_MPE)

    execute {
        var appClassDescriptor: String? = null
        val candidateLauncherDescs = mutableListOf<String>()

        // 1. Register GmailSettingsActivity (exported=false) & non-BROWSABLE zaxor-gmail://settings deep-link
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { PACKAGE_GMAIL }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Gmail: AndroidManifest.xml missing <application> element.")

            val rawAppName = appEl.getAttribute("android:name").trim()
            if (rawAppName.isNotEmpty()) {
                val fqcn = if (rawAppName.startsWith(".")) pkg + rawAppName else rawAppName
                appClassDescriptor = "L${fqcn.replace('.', '/')};"
            }

            attachVerifiedSettingsHubManifest(
                doc = manifest,
                scheme = "zaxor-gmail",
                settingsActivityClass = SETTINGS_ACTIVITY_NAME,
            )

            val acts = appEl.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val act = acts.item(i) as? Element ?: continue
                val nm = act.getAttribute("android:name").trim()
                if (nm.endsWith("ConversationListActivityGmail") || nm.endsWith("MailActivityGmail")) {
                    val fqcn = if (nm.startsWith(".")) pkg + nm else nm
                    candidateLauncherDescs += "L${fqcn.replace('.', '/')};"
                }
            }
        }

        // 2. Hook Application.onCreate() via manifest android:name or HubTikTokApplication trace class
        val traceAppTypes = gmailMethodsUsing(setOf(GMAIL_APP_TRACE))[GMAIL_APP_TRACE]
            .orEmpty()
            .filter { it.method.name == "onCreate" && it.method.parameterTypes.isEmpty() }
            .map { it.type }

        val appTargets = buildList {
            appClassDescriptor?.let { add(it) }
            addAll(traceAppTypes)
            add("Lcom/google/android/gm/GmailApplication;")
        }.distinct()

        var hookedApp = false
        for (desc in appTargets) {
            val onCreate = mutableClassDefByOrNull(desc)?.methods?.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (onCreate != null) {
                onCreate.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
                )
                hookedApp = true
                break
            }
        }
        if (!hookedApp) {
            throw PatchException("Gmail: Could not locate Application.onCreate() among $appTargets.")
        }

        // 3. Hook onNewIntent(Intent) on Gmail launcher activities if overridden
        for (desc in candidateLauncherDescs.distinct()) {
            mutableClassDefByOrNull(desc)?.methods?.firstOrNull {
                it.name == "onNewIntent" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") &&
                    it.implementation != null
            }?.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }

        // 4. Optional native entry: Gmail Settings overflow menu (HubPreferenceActivity)
        classDefByOrNull(HUB_PREFERENCE_ACTIVITY)?.let { cls ->
            val hubSettings = mutableClassDefBy(cls.type)
            hubSettings.methods.firstOrNull {
                it.name == "onPrepareOptionsMenu" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/Menu;")
            }?.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->onPrepareSettingsMenu(Landroid/view/Menu;)V",
            )
            val selectMenu = hubSettings.methods.firstOrNull {
                it.name == "onOptionsItemSelected" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MenuItem;")
            }
            if (selectMenu != null && (selectMenu.implementation?.registerCount ?: 0) >= 3) {
                selectMenu.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onSettingsMenuSelected(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                        move-result v0
                        if-eqz v0, :zaxor_gmail_stock_menu
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_gmail_stock_menu", selectMenu.implementation!!.instructions.first()),
                )
            }
        }

        // 5. Optional native entry: long-press on top-right SelectedAccountDisc avatar (D8 p0-clobber guarded)
        classDefByOrNull(SELECTED_ACCOUNT_DISC)?.let { cls ->
            val discCtor = mutableClassDefBy(cls.type).methods.firstOrNull {
                it.name == "<init>" &&
                    it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I")
            }
            if (discCtor != null && !isParamRegisterClobbered(discCtor, 0)) {
                val returns = discCtor.implementation!!.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                for (idx in returns.reversed()) {
                    discCtor.addGmailInstructionsAtLabel(
                        idx,
                        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->attachAvatarLongPress(Landroid/view/View;)V",
                    )
                }
            }
        }
    }
}
