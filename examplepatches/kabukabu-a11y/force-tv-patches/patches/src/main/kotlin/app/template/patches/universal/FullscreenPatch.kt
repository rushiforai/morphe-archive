package app.template.patches.universal

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** Framework Activity classes. App activities all extend one of them, usually through a bundled base. */
private val FRAMEWORK_ACTIVITIES = setOf(
    "Landroid/app/Activity;",
    "Landroid/app/ListActivity;",
    "Landroid/app/ExpandableListActivity;",
    "Landroid/app/ActivityGroup;",
    "Landroid/app/TabActivity;",
    "Landroid/app/AliasActivity;",
    "Landroid/app/LauncherActivity;",
    "Landroid/app/NativeActivity;",
    "Landroid/preference/PreferenceActivity;",
    "Landroid/accounts/AccountAuthenticatorActivity;",
)

private const val HELPER_NAME = "forceTvHideSystemBars"

/**
 * Hides the system bars (status bar with the clock, and the navigation bar).
 * Android 11+ uses WindowInsetsController with swipe-to-show-briefly; older
 * versions use the immersive-sticky system UI flags (0x1706).
 */
private fun helperSmali() = """
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
    move-result-object v0
    if-eqz v0, :done
    sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v2, 0x1e
    if-lt v1, v2, :legacy
    invoke-virtual {v0}, Landroid/view/Window;->getInsetsController()Landroid/view/WindowInsetsController;
    move-result-object v1
    if-eqz v1, :legacy
    const/4 v2, 0x2
    invoke-interface {v1, v2}, Landroid/view/WindowInsetsController;->setSystemBarsBehavior(I)V
    invoke-static {}, Landroid/view/WindowInsets${'$'}Type;->systemBars()I
    move-result v2
    invoke-interface {v1, v2}, Landroid/view/WindowInsetsController;->hide(I)V
    goto :done
    :legacy
    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
    move-result-object v1
    const/16 v2, 0x1706
    invoke-virtual {v1, v2}, Landroid/view/View;->setSystemUiVisibility(I)V
    :done
    return-void
"""

/**
 * Makes the app fullscreen, like on a TV that has no status bar or
 * navigation bar: the clock, notification icons and navigation buttons
 * are hidden. A swipe from the screen edge shows them briefly.
 *
 * Every class that directly extends a framework Activity (the app's own
 * or a bundled base such as androidx ComponentActivity or Flutter's
 * FlutterActivity) gets a small static helper, and its
 * onWindowFocusChanged calls the helper whenever the window gains focus.
 * When the class does not override onWindowFocusChanged, an override is
 * added that calls super first. Activities further down the hierarchy
 * inherit it, so all screens are covered unless one overrides
 * onWindowFocusChanged without calling super.
 */
internal val fullscreenBytecodePatch = bytecodePatch {
    execute {
        val targets = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.superclass in FRAMEWORK_ACTIVITIES &&
                !AccessFlags.INTERFACE.isSet(classDef.accessFlags)
            ) {
                targets += classDef
            }
        }
        if (targets.isEmpty()) throw PatchException("No Activity classes found in this app")

        targets.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            val type = mutableClass.type
            if (mutableClass.methods.any { it.name == HELPER_NAME }) return@forEach

            val helper = ImmutableMethod(
                type,
                HELPER_NAME,
                listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ).toMutable()
            helper.addInstructionsWithLabels(0, helperSmali())
            mutableClass.methods.add(helper)

            val call = "invoke-static/range {p0 .. p0}, $type->$HELPER_NAME(Landroid/app/Activity;)V"
            val existing = mutableClass.methods.firstOrNull { method ->
                method.name == "onWindowFocusChanged" &&
                    method.returnType == "V" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == "Z" &&
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.implementation != null
            }

            if (existing != null) {
                // Hiding again on focus loss is harmless; the bars stay hidden
                // and come back only by the user's swipe.
                existing.addInstruction(0, call)
            } else {
                val override = ImmutableMethod(
                    type,
                    "onWindowFocusChanged",
                    listOf(ImmutableMethodParameter("Z", null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    MutableMethodImplementation(2),
                ).toMutable()
                override.addInstructionsWithLabels(
                    0,
                    """
                        invoke-super {p0, p1}, ${mutableClass.superclass}->onWindowFocusChanged(Z)V
                        if-eqz p1, :end
                        invoke-static {p0}, $type->$HELPER_NAME(Landroid/app/Activity;)V
                        :end
                        return-void
                    """
                )
                mutableClass.methods.add(override)
            }
        }
    }
}

@Suppress("unused")
val fullscreenPatch = bytecodePatch(
    name = "Fullscreen (hide status and navigation bars)",
    description = "Universal: hides the status bar (clock) and navigation bar, like a TV that has neither. Swipe from the screen edge to show them briefly. Use together with a Force TV patch.",
    default = false
) {
    dependsOn(fullscreenBytecodePatch)
}
