package app.arham.patches.twoplayer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val UNITY_ACTIVITY = "Lcom/unity3d/player/UnityPlayerActivity;"
private const val KEEP_SCREEN_ON = "ultronKeepScreenOn"

@Suppress("unused")
val keepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Prevents the screen from timing out while the game activity is visible.",
    default = false
) {
    compatibleWith(Compatibility(
        packageName = "com.JindoBlu.TwoPlayerGamesChallenge",
        name = "2 Player Games",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(AppTarget(version = null, isExperimental = true,
            description = "Builds with the UnityPlayerActivity lifecycle method"))
    ))
    execute {
        val activity = mutableClassDefBy(UNITY_ACTIVITY)
        val onResume = activity.methods.singleOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        } ?: throw PatchException("Could not find UnityPlayerActivity.onResume()")
        check(activity.methods.none { it.name == KEEP_SCREEN_ON }) { "Keep screen awake is already patched" }

        val keepScreenOn = ImmutableMethod(
            activity.type, KEEP_SCREEN_ON, emptyList(), "V", AccessFlags.PRIVATE.value,
            null, null, ImmutableMethodImplementation(3, emptyList(), null, null)
        ).toMutable()
        // The decor view keeps the screen on even if the Unity player changes its own window flag.
        keepScreenOn.addInstructions(0, """
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v0
            const/4 v1, 0x1
            invoke-virtual {v0, v1}, Landroid/view/View;->setKeepScreenOn(Z)V
            return-void
        """.trimIndent())
        onResume.addInstructions(0, "invoke-direct/range {p0 .. p0}, ${activity.type}->$KEEP_SCREEN_ON()V")
        activity.methods.add(keepScreenOn)
    }
}
