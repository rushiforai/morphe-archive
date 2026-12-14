package io.github.jordanwoodson.patches.twitch.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import io.github.jordanwoodson.patches.shared.addInstruction as sharedAddInstruction
import io.github.jordanwoodson.patches.shared.addInstructions as sharedAddInstructions
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels as sharedAddInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.compileChecked as sharedCompileChecked
import io.github.jordanwoodson.patches.shared.replaceInstruction as sharedReplaceInstruction
import io.github.jordanwoodson.patches.shared.settings.addInstructionsIfEnabled as sharedAddInstructionsIfEnabled

/*
 * The checked smali insertions under the names the Twitch patches import. They live in
 * patches/shared/Smali.kt (and addInstructionsIfEnabled in shared/settings/Settings.kt), which every
 * app uses; these only forward.
 */

internal fun MutableMethod.compileChecked(smali: String): List<BuilderInstruction> = sharedCompileChecked(smali)

internal fun MutableMethod.addInstructions(index: Int, smali: String) = sharedAddInstructions(index, smali)

internal fun MutableMethod.addInstructions(index: Int, instructions: List<BuilderInstruction>) =
    sharedAddInstructions(index, instructions)

internal fun MutableMethod.addInstruction(index: Int, smali: String) = sharedAddInstruction(index, smali)

internal fun MutableMethod.replaceInstruction(index: Int, smali: String) = sharedReplaceInstruction(index, smali)

internal fun MutableMethod.replaceInstruction(index: Int, instruction: BuilderInstruction) =
    sharedReplaceInstruction(index, instruction)

internal fun MutableMethod.addInstructionsWithLabels(index: Int, smali: String, vararg labels: ExternalLabel) =
    sharedAddInstructionsWithLabels(index, smali, *labels)

internal fun MutableMethod.addInstructionsIfEnabled(key: String, smali: String, locals: Int = 1) =
    sharedAddInstructionsIfEnabled(key, smali, locals)
