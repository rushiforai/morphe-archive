/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.feedtoolbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch

/**
 * The one place PineDrama reads its server's pine_drama_global_search_entrance_enabled, new
 * between 48.0.4 and 48.2.3. Home's top-right icons and Discover's search bar both ask it, so a 0
 * takes search off both (#16). The class names are PineDrama's own; the method's changes per build.
 */
internal object SearchEntranceSwitchFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/hometab/base/DramaSearchAppDiffProtocol;",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET,
            definingClass =
                "Lcom/ss/android/ugc/aweme/hometab/base/ab/PineDramaGlobalSearchEntranceModel;",
            name = "isEnable",
            type = "I",
        ),
    ),
)

private const val SEARCH_TAB_FRAGMENT = "Lcom/ss/android/ugc/aweme/search/result/AbsSearchBaseFragment;"
private const val SEARCH_TAB_SERVICE =
    "Lcom/ss/android/ugc/aweme/search/df/api/vertical/ISearchVerticalTabAabService;"
private const val SEARCH_TAB_PLACEHOLDER =
    "Lcom/ss/android/ugc/aweme/search/pages/result/verticalsearch/placeholder/SearchVerticalTabPlaceholderFragment;"

/**
 * The builder of a search results tab (X/0GzK.LIZ on 48.3.4, new since 48.0.4). A tab the server
 * lists in search_vertical_tab_aab_list gets SearchVerticalTabPlaceholderFragment, "Something went
 * wrong", unless Google Play installed the df_search_biz module, which Play never delivers to a
 * patched copy. So search fails only where the server lists the tab (#16). Any other tab goes
 * straight to ISearchVerticalTabAabService, which builds the real page with no install check.
 */
internal fun isSearchTabBuilder(method: Method): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != SEARCH_TAB_FRAGMENT) return false
    val calls = method.implementation?.instructions?.mapNotNull { it.getReference<MethodReference>() } ?: return false
    return calls.any { it.returnType == SEARCH_TAB_PLACEHOLDER } && calls.any { it.returnType == SEARCH_TAB_SERVICE }
}

internal object SearchTabBuilderFingerprint : Fingerprint(
    returnType = SEARCH_TAB_FRAGMENT,
    custom = { method, _ -> isSearchTabBuilder(method) },
)

/** While the switch is on, the builder skips the listed-tab check and asks the tab service. */
internal fun MutableMethod.skipSearchTabGate() {
    val service = implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()?.returnType == SEARCH_TAB_SERVICE
    }
    if (service < 0) throw PatchException("Keep the search button: $definingClass->$name never asks the tab service.")
    requireLocals("Keep the search button", 1)
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, Lapp/morphe/extension/pinedrama/featurecontrols/FeatureControls;->keepSearchTabs()Z
            move-result v0
            if-nez v0, :service
        """,
        ExternalLabel("service", getInstruction(service)),
    )
}

@Suppress("unused")
val keepSearchButtonPatch = bytecodePatch(
    name = "Keep the search button",
    description = "Puts the search button back on the feed and Discover when PineDrama has taken " +
        "it away from your account, and keeps its result tabs from failing on a patched copy. " +
        "Starts off. Turn it on in HushPine settings > Feed screen.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableKeepSearchButton()V",
        )
        SearchEntranceSwitchFingerprint.method.overrideToolbarButtonEnabled("keepSearchButton")
        SearchTabBuilderFingerprint.method.skipSearchTabGate()
    }
}
