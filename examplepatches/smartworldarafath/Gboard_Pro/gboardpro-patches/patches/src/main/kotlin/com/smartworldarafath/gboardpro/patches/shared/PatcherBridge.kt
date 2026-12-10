package com.smartworldarafath.gboardpro.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction as gboardproAddInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions as gboardproAddInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels as gboardproAddInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction as gboardproReplaceInstruction
import app.morphe.patcher.patch.AppTarget as GboardProAppTarget
import app.morphe.patcher.patch.BytecodePatch as GboardProBytecodePatch
import app.morphe.patcher.patch.BytecodePatchBuilder as GboardProBytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext as GboardProBytecodePatchContext
import app.morphe.patcher.patch.Compatibility as GboardProCompatibility
import app.morphe.patcher.patch.Option as GboardProOption
import app.morphe.patcher.patch.Patch as GboardProPatch
import app.morphe.patcher.patch.PatchBuilder as GboardProPatchBuilder
import app.morphe.patcher.patch.ResourcePatch as GboardProResourcePatch
import app.morphe.patcher.patch.ResourcePatchBuilder as GboardProResourcePatchBuilder
import app.morphe.patcher.patch.ResourcePatchContext as GboardProResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch as gboardproBytecodePatch
import app.morphe.patcher.patch.loadPatchesFromJar as gboardproLoadPatchesFromJar
import app.morphe.patcher.patch.resourcePatch as gboardproResourcePatch
import app.morphe.patcher.patch.stringOption as gboardproStringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass as GboardProMutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField as GboardProMutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable as gboardproFieldToMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod as GboardProMutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable as gboardproMethodToMutable
import app.morphe.patcher.util.smali.ExternalLabel as GboardProExternalLabel
import com.android.tools.smali.dexlib2.iface.Field as DexlibField
import com.android.tools.smali.dexlib2.iface.Method as DexlibMethod
import java.io.File

typealias Patch<T> = GboardProPatch<T>
typealias BytecodePatch = GboardProBytecodePatch
typealias BytecodePatchBuilder = GboardProBytecodePatchBuilder
typealias BytecodePatchContext = GboardProBytecodePatchContext
typealias ResourcePatch = GboardProResourcePatch
typealias ResourcePatchBuilder = GboardProResourcePatchBuilder
typealias ResourcePatchContext = GboardProResourcePatchContext
typealias Compatibility = GboardProCompatibility
typealias AppTarget = GboardProAppTarget
typealias MutableClass = GboardProMutableClass
typealias MutableField = GboardProMutableField
typealias MutableMethod = GboardProMutableMethod
typealias ExternalLabel = GboardProExternalLabel
typealias Option<T> = GboardProOption<T>
typealias PatchBuilder<T> = GboardProPatchBuilder<T>

inline fun resourcePatch(
    name: String? = null,
    description: String? = null,
    default: Boolean = false,
    noinline block: ResourcePatchBuilder.() -> Unit = {},
): ResourcePatch = gboardproResourcePatch(name, description, default, block)

inline fun bytecodePatch(
    name: String? = null,
    description: String? = null,
    default: Boolean = false,
    noinline block: BytecodePatchBuilder.() -> Unit = {},
): BytecodePatch = gboardproBytecodePatch(name, description, default, block)

inline fun PatchBuilder<*>.stringOption(
    key: String,
    default: String? = null,
    values: Map<String, String>? = null,
    title: String? = null,
    description: String? = null,
    required: Boolean = false,
    noinline validator: Option<String>.(String?) -> Boolean = { true },
): Option<String> = gboardproStringOption(key, default, values, title, description, required, validator)

inline fun MutableMethod.addInstruction(index: Int, instruction: String) =
    gboardproAddInstruction(index, instruction)

inline fun MutableMethod.addInstructions(index: Int, instructions: String) =
    gboardproAddInstructions(index, instructions)

inline fun MutableMethod.addInstructionsWithLabels(index: Int, instructions: String, vararg labels: ExternalLabel) =
    gboardproAddInstructionsWithLabels(index, instructions, *labels)

inline fun MutableMethod.replaceInstruction(index: Int, instruction: String) =
    gboardproReplaceInstruction(index, instruction)

inline fun DexlibField.toMutable(): MutableField =
    gboardproFieldToMutable()

inline fun DexlibMethod.toMutable(): MutableMethod =
    gboardproMethodToMutable()

inline fun loadPatchesFromJar(patchFiles: Set<File>) =
    gboardproLoadPatchesFromJar(patchFiles)
