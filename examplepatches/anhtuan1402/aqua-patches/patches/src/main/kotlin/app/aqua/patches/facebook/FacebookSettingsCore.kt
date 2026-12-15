package app.aqua.patches.facebook

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal object FbFragmentActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/base/activity/FbFragmentActivity;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

internal object FbFragmentActivityOnDestroyFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/base/activity/FbFragmentActivity;",
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
)

internal object FbFragmentActivityDispatchTouchFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/base/activity/FbFragmentActivity;",
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

internal object FbFragmentActivityStartActivityFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/base/activity/FbFragmentActivity;",
    name = "startActivity",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

internal object FbSettingsActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/katana/settings/activity/SettingsActivity;",
    name = "onActivityCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object FbSettingsActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/katana/settings/activity/SettingsActivity;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

internal object FbTabBarOnLayoutFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/navigation/tabbar/ui/TabBarContainerLayout;",
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I"),
)

internal fun registerFacebookSetting(flagMethodName: String) {
    ensureFacebookCoreHooks()
    val settingsClass = mutableClassDefBy(FB_SETTINGS)
    settingsClass.methods.single { it.name == flagMethodName }.replaceInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
    )
}

/** Wires shared lifecycle, Settings & Privacy Aqua entry, and TabBar CleanUi hooks idempotently. */
internal fun ensureFacebookCoreHooks() {
    // 1. FbFragmentActivity.onResume() -> FacebookSettingsPage.onActivityResume(this)
    val onResume = FbFragmentActivityOnResumeFingerprint.matchOrNull()?.method
        ?: throw PatchException(
            "Failed to find FbFragmentActivity.onResume(). " +
                "This Facebook APK appears to use Superpack-compressed DEX (e.g. Android 9.0+ / Play Store variant). " +
                "Please use the Android 11+ (minSdk 30, arm64-v8a, versionCode 708024899) APKM build with uncompressed DEX files.",
        )
    val resumeCall = "$FB_SETTINGS_PAGE->onActivityResume(Landroid/app/Activity;)V"
    if (onResume.implementation!!.instructions.none {
            (it as? ReferenceInstruction)?.reference?.toString() == resumeCall
        }
    ) {
        val retIndices = onResume.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        retIndices.asReversed().forEach { idx ->
            onResume.addInstructions(idx, "invoke-static {p0}, $resumeCall")
        }
    }

    // 2. FbFragmentActivity.onDestroy() -> FacebookEnv.onActivityDestroy(this)
    val onDestroy = FbFragmentActivityOnDestroyFingerprint.method
    val destroyCall = "$FB_ENV->onActivityDestroy(Landroid/app/Activity;)V"
    if (onDestroy.implementation!!.instructions.none {
            (it as? ReferenceInstruction)?.reference?.toString() == destroyCall
        }
    ) {
        onDestroy.addInstructions(0, "invoke-static {p0}, $destroyCall")
    }

    // 3. SettingsActivity.onActivityCreate & onResume -> attach Aqua Settings preference
    val settingsCall = "$FB_SETTINGS_PAGE->attachToSettingsActivity(Landroid/app/Activity;)V"
    for (fp in listOf(FbSettingsActivityOnCreateFingerprint, FbSettingsActivityOnResumeFingerprint)) {
        val m = fp.method
        if (m.implementation!!.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == settingsCall
            }
        ) {
            val retIndices = m.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            retIndices.asReversed().forEach { idx ->
                m.addInstructions(idx, "invoke-static {p0}, $settingsCall")
            }
        }
    }

    // 4. TabBarContainerLayout.onLayout -> CleanUi tab hiding
    val tabOnLayout = FbTabBarOnLayoutFingerprint.method
    val tabCleanCall = "$FB_CLEAN_UI->onTabBarLayout(Landroid/view/ViewGroup;)V"
    if (tabOnLayout.implementation!!.instructions.none {
            (it as? ReferenceInstruction)?.reference?.toString() == tabCleanCall
        }
    ) {
        val retIndices = tabOnLayout.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        retIndices.asReversed().forEach { idx ->
            tabOnLayout.addInstructions(idx, "invoke-static {p0}, $tabCleanCall")
        }
    }

    // 5. Menu "Settings & privacy" native Aqua Settings row (HushFacebook port)
    applyFacebookMenuSettingsRowHooks()

    // 6. Restore self-trust on re-signed builds (fixes opening profiles/Pages/groups from Search)
    applyFacebookResignedTrustHook()
}

/** Wires FbFragmentActivity.dispatchTouchEvent() once for Anti-Stalk & Copy Everything patches. */
internal fun ensureFacebookTouchHook() {
    val dispatch = FbFragmentActivityDispatchTouchFingerprint.method
    val touchCall = "$FB_INTERACTIONS->onDispatchTouchEvent(Landroid/app/Activity;Landroid/view/MotionEvent;)Z"
    if (dispatch.implementation!!.instructions.any {
            (it as? ReferenceInstruction)?.reference?.toString() == touchCall
        }
    ) return

    dispatch.addInstructions(
        0,
        """
            invoke-static {p0, p1}, $touchCall
            move-result v0
            if-eqz v0, :aqua_continue_touch
            const/4 v0, 0x1
            return v0
            :aqua_continue_touch
            nop
        """.trimIndent(),
    )
}
