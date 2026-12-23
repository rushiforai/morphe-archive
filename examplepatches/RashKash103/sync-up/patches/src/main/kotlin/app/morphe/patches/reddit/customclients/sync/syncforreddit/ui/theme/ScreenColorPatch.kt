package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode

private const val SCREEN_COLOR = "Lapp/morphe/extension/syncforreddit/ui/theme/ScreenColor;"

/**
 * Sync's dialog for choosing a color, by what it holds: a hex field and three sliders, one for
 * each of red, green, and blue. Its view is built in its onViewCreated, which ends in one return
 * nothing branches to.
 */
private val colorDialogFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    custom = { _, classDef ->
        classDef.fields.count { it.type == "Landroid/widget/SeekBar;" } == 3 &&
            classDef.fields.count { it.type == "Landroid/widget/EditText;" } == 1
    },
)

private val activityResultFingerprint = Fingerprint(
    definingClass = "Landroidx/activity/ComponentActivity;",
    name = "onActivityResult",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
    returnType = "V",
)

/**
 * Material's "colorize" and "image", drawn by the patch since Sync's own copies were shrunk away.
 */
private val eyedropperIconPatch = resourcePatch(
    description = "Adds the eyedropper and picture icons.",
) {
    execute {
        get("res/drawable/sync_up_eyedropper.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:width=\"24dp\"\n" +
                "    android:height=\"24dp\"\n" +
                "    android:viewportWidth=\"24\"\n" +
                "    android:viewportHeight=\"24\">\n" +
                "    <path\n" +
                "        android:fillColor=\"#FFFFFFFF\"\n" +
                "        android:pathData=\"M20.71,5.63l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 " +
                "-1.41,0l-3.12,3.12 -1.93,-1.91 -1.41,1.41 1.42,1.42L3,16.25V21h4.75l8.92," +
                "-8.92 1.42,1.42 1.41,-1.41 -1.92,-1.92 3.12,-3.12c0.4,-0.4 0.4,-1.03 0.01," +
                "-1.42zM6.92,19L5,17.08l8.06,-8.06 1.92,1.92L6.92,19z\" />\n" +
                "</vector>\n",
        )
        get("res/drawable/sync_up_pick_picture.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:width=\"24dp\"\n" +
                "    android:height=\"24dp\"\n" +
                "    android:viewportWidth=\"24\"\n" +
                "    android:viewportHeight=\"24\">\n" +
                "    <path\n" +
                "        android:fillColor=\"#FFFFFFFF\"\n" +
                "        android:pathData=\"M19,5v14H5V5h14m0,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 " +
                "0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zM14.14,11.86l-3,3.87L9," +
                "13.14 6,17h12l-3.86,-5.14z\" />\n" +
                "</vector>\n",
        )
    }
}

@Suppress("unused")
val screenColorPatch = bytecodePatch(
    name = "Pick colors from the screen or a picture",
    description = "Adds a button to Sync's color picker for taking a theme color from a " +
        "picture, such as a screenshot, on Android 17 and later an eyedropper for anything on " +
        "the screen, and a row of preset colors.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, eyedropperIconPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$SCREEN_COLOR->offer(Ljava/lang/Object;)V",
            "$SCREEN_COLOR->whatCameBack(IILandroid/content/Intent;)V",
        )
        Fingerprint(definingClass = SCREEN_COLOR, name = "isPatchIncluded").method.returnEarly(true)

        colorDialogFingerprint.method.apply {
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (end < 0 || instructions.count { it.opcode == Opcode.RETURN_VOID } != 1) {
                throw PatchException("The color dialog does not end in one return")
            }
            addInstruction(end, "invoke-static { p0 }, $SCREEN_COLOR->offer(Ljava/lang/Object;)V")
        }

        activityResultFingerprint.method.addInstruction(
            0,
            "invoke-static { p1, p2, p3 }, $SCREEN_COLOR->whatCameBack(IILandroid/content/Intent;)V",
        )
    }
}
