package fr.josselinonduty.snapchat.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val CAMERAS = "Lfr/josselinonduty/snapchat/Cameras;"
private const val EXTENSION = "Lfr/josselinonduty/"
private const val MANAGER = "Landroid/hardware/camera2/CameraManager;"

private val REPLACEMENTS = mapOf(
    "$MANAGER->getCameraIdList()" to "$CAMERAS->ids($MANAGER)[Ljava/lang/String;",
)

// Anchor: the enum of camera facings, by its constant names.
object CameraFacingFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("FRONT_FACING", "BACK_FACING", "SPECTACLES_LEFT"),
)

// Anchor: the store that remembers the camera, by its logging tag.
object CameraStoreFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("PreferencesCameraStore"),
)

val cameraSelectionPatch = snapBytecodePatch(
    name = "Camera selection",
    description = "Hides cameras from Snapchat and chooses the one it starts with, from the patch settings screen.",
) {
    dependsOn(
        featureFlagPatch("default_camera"),
        featureFlagPatch("camera_front"),
        featureFlagPatch("camera_back"),
    )

    execute {
        replaceCameraQueries()

        val facing = CameraFacingFingerprint.classDef.type
        val store = CameraStoreFingerprint.classDef

        CameraStoreFingerprint.classDef.methods
            .single { it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == facing }
            .filterResult("preferred", facing)

        Fingerprint(
            returnType = facing,
            parameters = listOf(facing),
            custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
        ).method.filterResult("allowed", facing)

        // Anchor: the update that saves a camera into the store.
        Fingerprint(
            name = "<init>",
            parameters = listOf("Z", store.type, "L", facing),
        ).method.addInstructions(0, "invoke-static {}, $CAMERAS->saved()V")
    }
}

/** Passes every returned facing through the extension's [hook]. */
private fun MutableMethod.filterResult(hook: String, type: String) {
    val returns = implementation!!.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
    check(returns.isNotEmpty()) { "No result to filter in $this" }

    // From the end so that the earlier indices stay valid. Replacing keeps the jumps to the return.
    for ((index, register) in returns.asReversed()) {
        replaceInstruction(
            index,
            "invoke-static/range { v$register .. v$register }, $CAMERAS->$hook(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        addInstructions(
            index + 1,
            """
                move-result-object v$register
                check-cast v$register, $type
                return-object v$register
            """,
        )
    }
}

private fun MethodReference.signature() =
    "$definingClass->$name(${parameterTypes.joinToString("")})"

private fun BytecodePatchContext.replaceCameraQueries() {
    fun replacement(instruction: Any) =
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
            ?.let { REPLACEMENTS[it.signature()] }

    val callers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION)) return@classDefForEach
        val calls = classDef.methods.any { method ->
            method.implementation?.instructions?.any { replacement(it) != null } == true
        }
        if (calls) callers += classDef.type
    }
    check(callers.isNotEmpty()) { "No camera queries found" }

    for (type in callers) {
        for (method in mutableClassDefBy(type).methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            instructions.forEachIndexed { index, instruction ->
                val target = replacement(instruction) ?: return@forEachIndexed
                // The receiver becomes the first argument, so the registers stay as they are.
                val call = if (instruction is RegisterRangeInstruction) {
                    val first = instruction.startRegister
                    "invoke-static/range { v$first .. v${first + instruction.registerCount - 1} }"
                } else {
                    instruction as FiveRegisterInstruction
                    val registers = listOf(instruction.registerC, instruction.registerD)
                        .take(instruction.registerCount)
                    "invoke-static { ${registers.joinToString { "v$it" }} }"
                }
                method.replaceInstruction(index, "$call, $target")
            }
        }
    }
}
