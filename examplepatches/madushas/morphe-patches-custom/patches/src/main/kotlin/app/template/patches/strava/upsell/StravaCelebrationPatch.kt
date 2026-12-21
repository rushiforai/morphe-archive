package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.template.patches.strava.shared.*

/**
 * The `show()` override is a NEW method, so it has to declare its own
 * register frame.
 *
 * dex counts locals and parameters in one frame, so a 3-register frame for a
 * 3-parameter method (`this` plus two arguments) has no locals at all: the
 * gate's writes to v0/v1/v2 would overwrite the receiver and both arguments,
 * and ART rejects the class with "tried to get class from non-reference
 * register v0 (type=Conflict)". The gate needs three locals of its own on
 * top of the three parameters.
 */
internal const val CELEBRATION_SHOW_PARAMETER_COUNT = 3
internal const val CELEBRATION_SHOW_LOCAL_COUNT = 3
internal const val CELEBRATION_SHOW_REGISTER_COUNT =
    CELEBRATION_SHOW_PARAMETER_COUNT + CELEBRATION_SHOW_LOCAL_COUNT

/**
 * The gate body of the celebration detail sheet.
 *
 * v0 carries the Application and then the SharedPreferences, v1 the
 * preference name and then the key, v2 the preference mode and then the
 * default. The original receiver and arguments are passed through as p0/p1/p2.
 */
internal val CELEBRATION_SHOW_SMALI = """
    invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
    move-result-object v0
    if-eqz v0, :morphe_orig
    const-string v1, "com.strava_preferences"
    const/4 v2, 0x0
    invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    const-string v1, "morphe.hide.celebrations"
    const/4 v2, 0x0
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;I)Z
    move-result v0
    if-eqz v0, :morphe_orig
    return-void
    :morphe_orig
    invoke-super {p0, p1, p2}, Lcom/strava/celebrations/view/Hilt_CelebrationBottomSheetDialogFragment;->show(Landroidx/fragment/app/FragmentManager;Ljava/lang/String;)V
    return-void
""".trimIndent()

/**
 * Builds the celebration sheet's `show()` override with its own frame.
 *
 * Kept separate from the patch context so the register frame can be asserted
 * by a unit test: a frame that is too small is a runtime VerifyError, not a
 * compile error.
 */
internal fun buildCelebrationShowMethod(sheetType: String): MutableMethod =
    ImmutableMethod(
        sheetType,
        "show",
        listOf(
            ImmutableMethodParameter("Landroidx/fragment/app/FragmentManager;", emptySet(), null),
            ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
        ),
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(CELEBRATION_SHOW_REGISTER_COUNT),
    ).toMutable().apply {
        addInstructions(0, CELEBRATION_SHOW_SMALI)
    }

/**
 * Celebration surfaces are user-visible rewards, so they are off by default
 * and only hidden when the user enables the toggle.
 */
internal fun BytecodePatchContext.applyStravaCelebrationGates() {
    for (activityClass in listOf(
        "Lcom/strava/celebrations/view/CelebrationActivity;",
        "Lcom/strava/challenges/challengecelebration/ChallengeCelebrationBottomSheetActivity;",
    )) {
        mutableClassDefBy(activityClass)
            .methods
            .first { it.name == "onCreate" && it.parameters.size == 1 }
            .addActivityFinishPrefGateAfterSuper(
                prefKey = "morphe.hide.celebrations",
                defaultHide = false,
            )
    }

    val sheetType = "Lcom/strava/celebrations/view/CelebrationBottomSheetDialogFragment;"
    val sheet = mutableClassDefBy(sheetType)
    sheet.methods.add(buildCelebrationShowMethod(sheetType))

    patchLog("Morphe settings: celebration gates wired (2 activities + detail sheet)")
}
