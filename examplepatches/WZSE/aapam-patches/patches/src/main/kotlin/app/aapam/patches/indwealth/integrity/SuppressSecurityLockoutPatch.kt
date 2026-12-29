package app.aapam.patches.indwealth.integrity

import app.aapam.patches.indwealth.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

@Suppress("unused")
val suppressSecurityLockoutPatch = patch(
    name = "Suppress App Blocked Screen",
    description = "Neutralizes Talsec RASP callbacks, threat dispatchers, memory map checks, and AppExitTracker to prevent access blocked screens and premature process termination.",
) {
    compatibleWith(Constants.COMPATIBILITY_INDWEALTH)

    execute {
        // 1. Disable Talsec freeRASP initialization and lifecycle monitoring in h3 (AppThreatSafetyHandler)
        mutableClassDefByOrNull("Lcom/indwealth/android/h3;")?.let { h3Class ->
            h3Class.methods.forEach { method ->
                // p(App) -> void: initializes Talsec engine and registers lifecycle callbacks
                if (method.name == "p" && method.returnType == "V" && method.parameterTypes.size == 1 && method.parameterTypes[0] == "Lcom/indwealth/android/App;") {
                    method.returnEarly()
                }
                // Neutralize threat event consumer methods
                if ((method.name == "K" || method.name == "a") && method.returnType == "V") {
                    method.returnEarly()
                }
            }
        }

        // 2. Stub BaseAppThreatSafetyHandler (y3) threat dispatchers
        mutableClassDefByOrNull("Lcom/indwealth/android/y3;")?.let { y3Class ->
            y3Class.methods.forEach { method ->
                // z: dispatches threat coroutine (z3)
                if (method.name == "z" && method.returnType == "V") {
                    method.returnEarly()
                }
            }
        }

        // 3. Stub PlayIntegrityUtility proxy tool checks (e7.j & e7.k)
        mutableClassDefByOrNull("Lcom/indwealth/common/utils/e7;")?.let { e7Class ->
            e7Class.methods.forEach { method ->
                // j() -> ArrayList (proxy tool scan)
                if (method.name == "j" && method.returnType == "Ljava/util/ArrayList;") {
                    method.addInstructions(
                        0,
                        listOf(
                            BuilderInstruction21c(
                                Opcode.NEW_INSTANCE,
                                0,
                                ImmutableTypeReference("Ljava/util/ArrayList;"),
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
                                    "Ljava/util/ArrayList;",
                                    "<init>",
                                    emptyList(),
                                    "V",
                                ),
                            ),
                            BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                    )
                }
                // k(String, String, Continuation) -> Object (lockout launcher)
                if (method.name == "k" && method.returnType == "Ljava/lang/Object;") {
                    method.addInstructions(
                        0,
                        listOf(
                            BuilderInstruction21c(
                                Opcode.SGET_OBJECT,
                                0,
                                ImmutableFieldReference(
                                    "Lkotlin/Unit;",
                                    "INSTANCE",
                                    "Lkotlin/Unit;",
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
