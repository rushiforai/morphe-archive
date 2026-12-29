package app.aapam.patches.cred.contacts

import app.aapam.patches.cred.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringsOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val HELPER_CLASS = "Lapp/aapam/extension/cred/EmptyContactsHelper;"
private const val CONTENT_RESOLVER = "Landroid/content/ContentResolver;"
private const val CONTENT_PROVIDER_CLIENT = "Landroid/content/ContentProviderClient;"

private val TARGET_PROVIDERS = setOf(
    CONTENT_RESOLVER,
    CONTENT_PROVIDER_CLIENT,
)

private val DEFAULT_FAKE_CONTACTS = listOf(
    "Alex:9000000001",
    "Kanimozhi:9000000002",
    "Sam:9000000003",
    "Tharagai:9000000004",
    "Thenmozhi:9000000005",
    "Thendral:9000000006",
    "Tamil:9000000007",
    "Stalin:9000000008",
    "Raja:9000000009",
    "Arivu:9000000010",
)

@Suppress("unused")
val blockContactsReadPatch = patch(
    name = "Spoof Contacts",
    description = "Returns spoofed contacts to CRED even when Contacts permission is granted, so flows requiring contacts keep working without exposing your real address book.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_CRED)

    extendWith("extensions/extension.mpe")

    val fakeContactsOption = stringsOption(
        key = "fakeContacts",
        default = DEFAULT_FAKE_CONTACTS,
        title = "Spoofed contacts",
        description = "Contacts returned to CRED in 'Name:Phone' format (one per entry). Leave empty to return 0 contacts.",
        required = false,
    )

    execute {
        val configuredContacts = (fakeContactsOption.value ?: DEFAULT_FAKE_CONTACTS)
            .joinToString("\n")

        mutableClassDefByOrNull(HELPER_CLASS)?.methods
            ?.firstOrNull { it.name == "getConfiguredContacts" && it.returnType == "Ljava/lang/String;" }
            ?.addInstructions(
                0,
                listOf(
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        0,
                        ImmutableStringReference(configuredContacts),
                    ),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
            )

        val targetClasses = mutableListOf<String>()

        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/aapam/extension/")) return@classDefForEach
            val hasQueryCall = classDef.methods.any { method ->
                method.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass in TARGET_PROVIDERS && ref.name == "query"
                        } == true
                } == true
            }
            if (hasQueryCall) {
                targetClasses.add(classDef.type)
            }
        }

        targetClasses.forEach { classType ->
            val mutableClass = mutableClassDefBy(classType)
            mutableClass.methods.forEach { method ->
                val instructions = method.instructionsOrNull ?: return@forEach
                val matches = instructions.withIndex().mapNotNull { (index, ins) ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                        return@mapNotNull null
                    }
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@mapNotNull null
                    if (ref.definingClass !in TARGET_PROVIDERS || ref.name != "query") {
                        return@mapNotNull null
                    }
                    Triple(index, ins, ref)
                }

                matches.asReversed().forEach { (index, ins, ref) ->
                    val staticParams = buildList {
                        add(ref.definingClass)
                        addAll(ref.parameterTypes.map { it.toString() })
                    }
                    val staticRef = ImmutableMethodReference(
                        HELPER_CLASS,
                        "query",
                        staticParams,
                        ref.returnType,
                    )
                    when (ins) {
                        is Instruction35c -> method.replaceInstruction(
                            index,
                            BuilderInstruction35c(
                                Opcode.INVOKE_STATIC,
                                ins.registerCount,
                                ins.registerC,
                                ins.registerD,
                                ins.registerE,
                                ins.registerF,
                                ins.registerG,
                                staticRef,
                            ),
                        )
                        is Instruction3rc -> method.replaceInstruction(
                            index,
                            BuilderInstruction3rc(
                                Opcode.INVOKE_STATIC_RANGE,
                                ins.startRegister,
                                ins.registerCount,
                                staticRef,
                            ),
                        )
                    }
                }
            }
        }
    }
}
