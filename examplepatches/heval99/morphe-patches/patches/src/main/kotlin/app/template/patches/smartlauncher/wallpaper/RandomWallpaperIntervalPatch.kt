package app.template.patches.smartlauncher.wallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SMARTLAUNCHER
import app.template.patches.smartlauncher.misc.constantArgument
import app.template.patches.smartlauncher.misc.replaceConstantArgument
import app.template.patches.smartlauncher.misc.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SECTION = "randomWallpaperSection"

/** Stock interval range in seconds: one hour to 30 days. */
internal const val STOCK_MIN_INTERVAL = 3600
internal const val STOCK_MAX_INTERVAL = 2592000

/** WorkManager's shortest period for a repeating job, which is what runs the random wallpaper. */
internal const val SHORTEST_INTERVAL = 900

/** The wallpaper settings list (one case of a shared lambda), found by its section keys. */
internal object WallpaperSettingsFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    strings = listOf("wallpaperCaptureNotifications", SECTION),
)

/**
 * The wallpaper settings build the random wallpaper's interval row as `new DurationSetting(setting, title, 3600,
 * 2592000)`, so the shortest interval anyone can pick is one hour. The job behind it is a repeating WorkManager job
 * (RandomWallpaperWorker), which can run every 15 minutes; the row's minimum becomes 900 seconds.
 */
@Suppress("unused")
val randomWallpaperIntervalPatch = bytecodePatch(
    name = "Shorter random wallpaper interval",
    description = "Lets the random wallpaper change as often as every 15 minutes.",
) {
    compatibleWith(COMPATIBILITY_SMARTLAUNCHER)

    // The app exits at start when its signature is not the original one.
    dependsOn(spoofSignaturePatch)

    execute {
        val what = "Shorter random wallpaper interval"
        val method = WallpaperSettingsFingerprint.method
        val code = method.instructions.toList()
        val sections = code.indices.filter {
            ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == SECTION
        }
        if (sections.size != 1) throw PatchException("$what: expected one \"$SECTION\" in ${method.definingClass}, found ${sections.size}")

        // The interval row: the first (setting, title, min, max) constructor after the section header.
        val row = (sections.single() + 1 until minOf(sections.single() + 40, code.size)).firstOrNull { index ->
            val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
            code[index].opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>" &&
                ref.parameterTypes.map(CharSequence::toString).drop(1) == listOf("I", "I", "I")
        } ?: throw PatchException("$what: no (setting, title, min, max) row after \"$SECTION\" in ${method.definingClass}")

        val (_, max) = method.constantArgument(row, argument = 4, what = what)
        if (max != STOCK_MAX_INTERVAL) throw PatchException("$what: the row's maximum is $max, expected $STOCK_MAX_INTERVAL")
        method.replaceConstantArgument(row, argument = 3, expected = STOCK_MIN_INTERVAL, replacement = SHORTEST_INTERVAL, what = what)
    }
}
