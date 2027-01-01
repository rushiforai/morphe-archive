package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SOLID_UI_MANAGER = "Lapp/mcpengu/extension/sbrsolidui/SolidUiManager;"
private const val SOLID_UI_SETTINGS_ROW = "Lapp/mcpengu/extension/sbrsolidui/SolidUiSettingsRow;"

// --- Address bar / toolbar blur fingerprints ---

private val isToolbarBlurSupportedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/DeviceFeatureUtils;",
    name = "isToolbarBlurSupported",
    returnType = "Z",
    parameters = listOf(),
)

private val mainViewToolbarBlurEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/main_view/toolbar/MainViewToolbar;",
    name = "isBlurEffectEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private val quickAccessToolbarBlurEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/quickaccess/ui/page/QuickAccessMainLayoutHelper\$createControlBarBlurDelegate\$1;",
    name = "isBlurEffectEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private val toolbarCompactBlurEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/toolbar/ToolbarCompact;",
    name = "shouldApplyBlurEffect",
    returnType = "Z",
    parameters = listOf(),
)

private val urlEditBlurEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/main_view/MainViewUrlEditMode;",
    name = "applyBackgroundBlurEffect",
    returnType = "Z",
    parameters = listOf(),
)

private val tabEnableBlurOnToolbarFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTabBase;",
    name = "enableBlurEffectOnToolbar",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/terrace/content/browser/TerraceBitmapLayer\$BitmapLayer;",
        "I",
        "I",
        "I",
        "I",
        "I",
        "F",
        "I",
    ),
)

private val toggleHideToolbarModeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/hide_toolbar/HideToolbarManager;",
    name = "toggleHideToolbarMode",
    returnType = "V",
    parameters = listOf(),
)

// --- Tabs (MultiTab) blur fingerprints ---

private val updateBlurredBackgroundInternalFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/multi_tab/MultiTabViewControl;",
    name = "updateBlurredBackgroundInternal",
    returnType = "V",
    parameters = listOf(),
)

private val updateBlurredBackgroundIfChangedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/multi_tab/MultiTabViewControl;",
    name = "updateBlurredBackgroundIfChanged",
    returnType = "V",
    parameters = listOf(),
)

private val applyFloatingBackgroundBlurOrColorFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/multi_tab/MultiTabUtil;",
    name = "applyFloatingBackgroundBlurOrColor",
    returnType = "V",
)

// --- Settings -> Layout and menus fingerprints ---

private val layoutPrefOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/LayoutPreferenceFragment;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val layoutPrefOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/LayoutPreferenceFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val samsungRemoveBlurPatch = bytecodePatch(
    name = "Remove address bar and tabs blur",
    description =
        "Adds options in Settings -> Layout and menus to remove the address bar/toolbar " +
            "blurred gradient and Tabs screen blur, replacing them with solid backgrounds.",
    default = true,
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(sharedExtensionPatch)

    execute {
        val solidAddressBarReturnFalse = """
            invoke-static {}, $SOLID_UI_MANAGER->isSolidAddressBarEnabled()Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, 0x0
            return v0
            :cond_stock
            nop
        """.trimIndent()

        // 1-5. Disable toolbar/address bar/bottom bar/compact/URL-edit blur & gradient when enabled.
        listOf(
            isToolbarBlurSupportedFingerprint,
            mainViewToolbarBlurEnabledFingerprint,
            quickAccessToolbarBlurEnabledFingerprint,
            toolbarCompactBlurEnabledFingerprint,
            urlEditBlurEnabledFingerprint,
        ).forEach { fp ->
            fp.match().method.addInstructionsWithLabels(0, solidAddressBarReturnFalse)
        }

        // 5. Ensure compositor toolbar blur is disabled when solid address bar is enabled.
        tabEnableBlurOnToolbarFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SOLID_UI_MANAGER->isSolidAddressBarEnabled()Z
                move-result v0
                if-eqz v0, :cond_stock
                invoke-virtual/range {p0 .. p1}, Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTabBase;->disableBlurEffectOnToolbar(Lcom/sec/terrace/content/browser/TerraceBitmapLayer${'$'}BitmapLayer;)V
                return-void
                :cond_stock
                nop
            """.trimIndent(),
        )

        // 6. Drop any existing compositor blur on the active tab when HideToolbarManager switches mode.
        toggleHideToolbarModeFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SOLID_UI_MANAGER->onToggleHideToolbarMode(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 7. Replace Tabs screen blurred background with a solid background when enabled.
        updateBlurredBackgroundInternalFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SOLID_UI_MANAGER->applySolidTabsBackgroundIfEnabled(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :cond_stock
                return-void
                :cond_stock
                nop
            """.trimIndent(),
        )

        // 8. Invalidate cached Tabs blur inputs & refresh floating bars when toggled live.
        updateBlurredBackgroundIfChangedFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SOLID_UI_MANAGER->onUpdateBlurredBackgroundIfChanged(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 9. Replace Tabs floating toolbar/bottom pill/add button blur with solid tint when enabled.
        applyFloatingBackgroundBlurOrColorFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p3}, $SOLID_UI_MANAGER->applySolidFloatingBackgroundIfEnabled(Ljava/lang/Object;Landroid/content/Context;ZZ)Z
                move-result v0
                if-eqz v0, :cond_stock
                return-void
                :cond_stock
                nop
            """.trimIndent(),
        )

        // 10. Inject the two switches into Settings -> Layout and menus right before scrollToIfNeeded.
        val onCreateMethod = layoutPrefOnCreateFingerprint.match().method
        val onCreateInsns = onCreateMethod.implementation!!.instructions.toList()
        val scrollIdx = onCreateInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Lcom/sec/android/app/sbrowser/settings/FragmentCommonHelper;" &&
                        it.name == "scrollToIfNeeded"
                } == true
        }
        check(scrollIdx >= 0) { "LayoutPreferenceFragment scrollToIfNeeded call not found" }
        onCreateMethod.addInstructions(
            scrollIdx,
            """
                invoke-static/range {p0 .. p0}, $SOLID_UI_SETTINGS_ROW->onPreferencesReady(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 11. Sync switch checked state in LayoutPreferenceFragment.onResume().
        val onResumeMethod = layoutPrefOnResumeFingerprint.match().method
        val onResumeInsns = onResumeMethod.implementation!!.instructions.toList()
        val superOnResumeIdx = onResumeInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.name == "onResume"
        }
        check(superOnResumeIdx >= 0) { "LayoutPreferenceFragment super.onResume call not found" }
        onResumeMethod.addInstructions(
            superOnResumeIdx + 1,
            """
                invoke-static/range {p0 .. p0}, $SOLID_UI_SETTINGS_ROW->onResume(Ljava/lang/Object;)V
            """.trimIndent(),
        )
    }
}
