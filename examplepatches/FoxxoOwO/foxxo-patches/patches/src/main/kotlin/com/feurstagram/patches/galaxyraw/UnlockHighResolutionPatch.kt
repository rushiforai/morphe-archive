package com.feurstagram.patches.galaxyraw

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.feurstagram.patches.shared.Constants.COMPATIBILITY_GALAXYRAW

/*
 * Expert RAW does not decide the available picture sizes itself: every feature is a name/value
 * pair handed out by Samsung's feature extension package. `Ly4/e;` is the loader and the only way
 * the app reads that package:
 *
 *   e(Ljava/lang/String;Z)Z                                    - boolean feature + default
 *   c(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;   - string feature + default
 *
 * The feature cache built from those two (`Ly4/c;`, filled in its constructor) is what the UI and
 * the camera pipeline read, so forcing the answers here makes the 200 MP and high resolution
 * options appear and be selected. Nothing needs sanitising, because no component ever sees a
 * "not supported" answer.
 *
 * Device checks mirror the reference module: 200 MP needs a 200 MP sensor (S23/S24/S25 Ultra) and
 * the 24 MP mode only exists on the S24/S25 Ultra, where the S23 Ultra would break its picture
 * size state. Only `Build.MODEL` is inspected, so a CSC that renames the model is not covered.
 */

/** `Ly4/e;` - the feature loader. */
private const val FEATURE_LOADER = "Ly4/e;"

/** The application class that aborts on startup when the signature permissions are gone. */
private const val CAMERA_APPLICATION = "Lcom/samsung/android/app/galaxyraw/CameraApplication;"

private const val BOOLEAN_ACCESSOR = "e"
private const val STRING_ACCESSOR = "c"

private const val SUPPORT_ULTRA = "SUPPORT_BACK_PRO_ULTRA_HIGH_RESOLUTION"
private const val SUPPORT_HIGH = "SUPPORT_BACK_PRO_HIGH_RESOLUTION"
private const val SUPPORT_ADAPTIVE_PIXEL = "SUPPORT_ADAPTIVE_PIXEL"
private const val SUPPORT_24MP = "BACK_CAMERA_PRO_24MP_HIGH_RESOLUTION"

private const val RESOLUTION_ULTRA = "BACK_CAMERA_PRO_RESOLUTION_ULTRA_HIGH_RESOLUTION"
private const val RESOLUTION_HIGH = "BACK_CAMERA_PRO_RESOLUTION_HIGH_RESOLUTION"

private const val VALUE_ULTRA = "16320x12240"
private const val VALUE_HIGH = "8160x6120"
private const val VALUE_24MP = "5712x4284"

/** 200 MP sensors (`Build.MODEL` prefixes). */
private val ULTRA_MODELS = listOf("SM-S918", "SM-S928", "SM-S938")

/** Devices that actually support the 24 MP mode. */
private val MODELS_24MP = listOf("SM-S928", "SM-S938")

/**
 * Reports the 200 MP and high resolution features as supported and hands out the matching
 * resolutions, so the picture size menu offers them.
 *
 * The re-signed build also loses the signature permissions the store build is installed with, and
 * `CameraApplication.onCreate` refuses to start without one of them, so that lookup is neutralised
 * as well.
 */
val unlockHighResolutionPatch = bytecodePatch(
    name = "Unlock 200 MP and high resolution",
    description = "Unlocks the 200 MP and high resolution picture sizes. The feature lookups " +
        "always answer \"supported\" and the resolutions are forced, so the picture size menu " +
        "offers them; the 24 MP mode stays limited to the devices that support it. The build also " +
        "starts as a normal installed app, without the signature permissions of the store build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GALAXYRAW)

    execute {
        unlockHighResolution()
        allowUnprivilegedInstall()
    }
}

private fun BytecodePatchContext.unlockHighResolution() {
    forceBooleanFeatures()
    forceResolutions()
}

/**
 * `CameraApplication.onCreate` asks the window manager for the camera cutout policy, which requires
 * `android.permission.MANAGE_ACTIVITY_TASKS`. Only a signature-permission install has it, so a
 * re-signed build throws `SecurityException` and never starts. The value is replaced by `0`
 * (`nop` stands in for the `move-result` that must follow an invoke).
 */
private fun BytecodePatchContext.allowUnprivilegedInstall() {
    val method = mutableClassDefBy(CAMERA_APPLICATION).methods
        .singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("Could not find $CAMERA_APPLICATION->onCreate()")

    val index = method.instructions.indexOfFirst {
        val reference = (it as? ReferenceInstruction)?.reference
        reference is MethodReference && reference.name == "getCameraCutoutSetting"
    }
    if (index < 0) {
        throw PatchException("Could not find the camera cutout lookup in $CAMERA_APPLICATION->onCreate()")
    }

    method.replaceInstruction(index, "const/4 v0, 0x0")
    method.replaceInstruction(index + 1, "nop")
}

/**
 * `Ly4/e.e(String, boolean)`: the feature names are ordinary strings, so the patch compares those
 * instead of the obfuscated enum the callers pass in.
 */
private fun BytecodePatchContext.forceBooleanFeatures() {
    val method = mutableClassDefBy(FEATURE_LOADER).methods
        .singleOrNull { it.name == BOOLEAN_ACCESSOR && it.parameterTypes.size == 2 }
        ?: throw PatchException("Could not find the boolean feature accessor ($FEATURE_LOADER->$BOOLEAN_ACCESSOR)")

    val forced = listOf(
        SUPPORT_HIGH to "const/4 v0, 0x1\nreturn v0",
        SUPPORT_ADAPTIVE_PIXEL to "const/4 v0, 0x1\nreturn v0",
        SUPPORT_ULTRA to onModel("boolUltra", ULTRA_MODELS, "const/4 v0, 0x1\nreturn v0"),
        SUPPORT_24MP to onModel("bool24mp", MODELS_24MP, "const/4 v0, 0x1\nreturn v0"),
    )

    method.addInstructionsWithLabels(
        0,
        comparisons("boolKey", forced),
        ExternalLabel("boolOriginal", method.instructions[0]),
    )
}

/** `Ly4/e.c(String, String)`: same idea for the resolution strings. */
private fun BytecodePatchContext.forceResolutions() {
    val method = mutableClassDefBy(FEATURE_LOADER).methods
        .singleOrNull { it.name == STRING_ACCESSOR && it.parameterTypes.size == 2 }
        ?: throw PatchException("Could not find the string feature accessor ($FEATURE_LOADER->$STRING_ACCESSOR)")

    val forced = listOf(
        RESOLUTION_ULTRA to onModel("resUltra", ULTRA_MODELS, "const-string v0, \"$VALUE_ULTRA\"\nreturn-object v0"),
        RESOLUTION_HIGH to "const-string v0, \"$VALUE_HIGH\"\nreturn-object v0",
        SUPPORT_24MP to onModel("res24mp", MODELS_24MP, "const-string v0, \"$VALUE_24MP\"\nreturn-object v0"),
    )

    method.addInstructionsWithLabels(
        0,
        comparisons("resKey", forced),
        ExternalLabel("resOriginal", method.instructions[0]),
    )
}

/**
 * Emits one `if key == "<name>" { <forced> }` block per entry. Falls through to the next block,
 * and finally into the original body, when a name does not match.
 */
private fun comparisons(prefix: String, forced: List<Pair<String, String>>): String {
    val code = StringBuilder()
    forced.forEachIndexed { index, (key, forcedCode) ->
        val label = "$prefix$index"
        code.append("const-string v0, \"$key\"\n")
        code.append("invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n")
        code.append("move-result v0\n")
        code.append("if-eqz v0, :$label\n")
        code.append(forcedCode).append("\n")
        code.append(":$label\n")
    }
    return code.toString().trimEnd()
}

/**
 * Wraps [forcedCode] in a `Build.MODEL` prefix test that runs it only on a matching device and
 * otherwise falls through to the next feature name. Uses the two scratch registers the accessors
 * leave free at entry (`v0`, `v1`), so their register count stays untouched.
 */
private fun onModel(prefix: String, models: List<String>, forcedCode: String): String {
    val code = StringBuilder()
    models.forEachIndexed { index, model ->
        val skip = "$prefix$index"
        code.append("sget-object v0, Landroid/os/Build;->MODEL:Ljava/lang/String;\n")
        code.append("const-string v1, \"$model\"\n")
        code.append("invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z\n")
        code.append("move-result v0\n")
        code.append("if-eqz v0, :$skip\n")
        code.append(forcedCode).append("\n")
        code.append(":$skip\n")
    }
    return code.toString().trimEnd()
}
