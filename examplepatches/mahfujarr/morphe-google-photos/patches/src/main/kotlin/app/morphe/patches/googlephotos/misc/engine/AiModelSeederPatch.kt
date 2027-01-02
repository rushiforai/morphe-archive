package app.morphe.patches.googlephotos.misc.engine

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.features.ByteSizeFeatureFactoryFingerprint
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.googlephotos.misc.gms.HomeActivityOnCreateFingerprint
import app.morphe.patches.googlephotos.misc.models.MddSharedFileManagerCallbackFingerprint
import app.morphe.patches.googlephotos.misc.models.ModelDownloadManagerClinitFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findMutableMethodOf
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val aiModelSeederPatch = bytecodePatch(
    name = "Auto-download AI models",
    description = "Auto-seeds Gemini Nano, Magic Eraser, and MDD editing models so on-device AI tools " +
        "work without Play Store MDD waits. Leave off for stock on-demand downloads, or enable with " +
        "bypass mode for native on-demand installs and manual downloads in Morphe Settings.",
    default = false,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(settingsPatch)

    val bypassAutoDownloadOption = booleanOption(
        key = "bypass-auto-download",
        default = false,
        title = "Bypass auto-download (on demand)",
        description = "Register missing model groups for the Photos editor without starting a bulk download, " +
            "keeping AI & ML Model Manager available in Morphe Settings for manual installs.",
    )

    execute {
        val bypassAutoDownload = bypassAutoDownloadOption.value == true
        mutableClassDefBy("Lapp/morphe/extension/shared/patches/PhotosModelSeeder;").apply {
            methods.firstOrNull { it.name == "isBypassAutoDownload" }
                ?.returnEarly(bypassAutoDownload)
        }
        // 1. Model Readiness Gates
        HomeActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
            invoke-static/range { p0 .. p0 }, Lapp/morphe/extension/shared/patches/PhotosModelSeeder;->enableAndEnsureSeeded(Landroid/content/Context;)V
            """.trimIndent(),
        )

        val clinit = if (!bypassAutoDownload) ModelDownloadManagerClinitFingerprint.methodOrNull else null
        if (clinit != null) {
            val classDef = mutableClassDefBy(clinit.definingClass)

            // Find method that returns the State Enum (taking 1 Model Enum param)
            val methodC = classDef.methods.firstOrNull {
                it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].startsWith("L") &&
                    it.returnType.startsWith("L") &&
                    it.returnType != it.parameterTypes[0] &&
                    !it.returnType.startsWith("Ljava/")
            }

            if (methodC != null) {
                val returnTypeObj = methodC.returnType
                classDef.findMutableMethodOf(methodC).addInstructions(
                    0,
                    """
                    sget-object v0, $returnTypeObj->e:$returnTypeObj
                    return-object v0
                    """.trimIndent(),
                )
            }

            // Find method that returns boolean (taking 1 Model Enum param)
            val methodQ = classDef.methods.firstOrNull {
                it.returnType == "Z" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].startsWith("L")
            }

            if (methodQ != null) {
                classDef.findMutableMethodOf(methodQ).returnEarly(true)
            }
        }

        // 2. ByteSizeFeature Resilience Patch (prevents crash on 0-byte / missing size media)
        val byteSizeMethod = ByteSizeFeatureFactoryFingerprint.methodOrNull
        if (byteSizeMethod != null) {
            val classDef = mutableClassDefBy(byteSizeMethod.definingClass)
            val mutableMethod = classDef.findMutableMethodOf(byteSizeMethod)
            val instructions = byteSizeMethod.implementation?.instructions?.toList()

            instructions?.forEachIndexed { index, instruction ->
                if (instruction.opcode.name.startsWith("if-")) {
                    mutableMethod.replaceInstruction(index, "nop")
                }
            }
        }

        // 3. MDD Resilience Hook (prevent fatal crash on missing model/file keys)
        val mddCallbackMethod = MddSharedFileManagerCallbackFingerprint.methodOrNull
        if (mddCallbackMethod != null) {
            val classDef = mutableClassDefBy(mddCallbackMethod.definingClass)
            val mutableMethod = classDef.findMutableMethodOf(mddCallbackMethod)
            val instructions = mddCallbackMethod.implementation?.instructions?.toList()

            val emptyFutureFieldRef = instructions?.mapNotNull { inst ->
                if (inst is Instruction21c && inst.opcode == Opcode.SGET_OBJECT) {
                    val ref = inst.reference as? FieldReference
                    if (ref != null && ref.type == mddCallbackMethod.returnType) {
                        "${ref.definingClass}->${ref.name}:${ref.type}"
                    } else null
                } else null
            }?.firstOrNull()

            if (emptyFutureFieldRef != null) {
                instructions.forEachIndexed { index, instruction ->
                    if (instruction is Instruction35c && instruction.opcode == Opcode.INVOKE_STATIC) {
                        val ref = instruction.reference as? MethodReference
                        if (ref != null && ref.returnType == mddCallbackMethod.returnType &&
                            ref.parameterTypes.size == 1 && ref.parameterTypes[0] == "Ljava/lang/Throwable;"
                        ) {
                            val isNewExceptionCatch = (1..3).any { offset ->
                                instructions.getOrNull(index - offset)?.opcode == Opcode.NEW_INSTANCE
                            }
                            if (isNewExceptionCatch) {
                                val next = instructions.getOrNull(index + 1)
                                if (next is OneRegisterInstruction && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                                    val reg = next.registerA
                                    mutableMethod.replaceInstruction(index, "nop")
                                    mutableMethod.replaceInstruction(index + 1, "sget-object v$reg, $emptyFutureFieldRef")
                                }
                            }
                        }
                    }
                }
            }
        }

        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/PhotosModelSeeder;")
    }
}
