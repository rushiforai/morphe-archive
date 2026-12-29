package app.aapam.patches.indwealth.privacy

import app.aapam.patches.indwealth.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

@Suppress("unused")
val disableAppTrackingPatch = patch(
    name = "Disable App Inventory Tracking",
    description = "Prevents INDmoney from querying installed applications, competitor apps, and UPI handlers.",
) {
    compatibleWith(Constants.COMPATIBILITY_INDWEALTH)

    execute {
        // 1. Stub low-level package checkers in q8
        mutableClassDefByOrNull("Lcom/indwealth/common/utils/q8;")?.let { q8Class ->
            q8Class.methods.forEach { method ->
                // y(PackageManager, String) -> boolean
                if (method.name == "y" && method.returnType == "Z") {
                    method.returnEarly(false)
                }
                // z(PackageManager, String, String) -> boolean
                if (method.name == "z" && method.returnType == "Z") {
                    method.returnEarly(false)
                }
            }
        }

        // 2. Stub CommonRepository.R to return empty AppPackageRequest
        mutableClassDefByOrNull("Lcom/indwealth/common/data/r;")?.let { rClass ->
            rClass.methods.forEach { method ->
                if (method.name == "R" && method.returnType == "Lcom/indwealth/common/model/AppPackageRequest;") {
                    method.addInstructions(
                        0,
                        listOf(
                            BuilderInstruction21c(
                                Opcode.NEW_INSTANCE,
                                0,
                                ImmutableTypeReference("Lcom/indwealth/common/model/AppPackageRequest;"),
                            ),
                            BuilderInstruction35c(
                                Opcode.INVOKE_DIRECT,
                                1,
                                0,
                                0,
                                0,
                                0,
                                0,
                                ImmutableMethodReference(
                                    "Lcom/indwealth/common/model/AppPackageRequest;",
                                    "<init>",
                                    emptyList(),
                                    "V",
                                ),
                            ),
                            BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                    )
                }
            }
        }
    }
}
