package app.notknownn.patches.afv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.notknownn.patches.afv.Constants.AFV_VERSION_HINT
import app.notknownn.patches.afv.Constants.COMPATIBILITY_AFV
import com.android.tools.smali.dexlib2.AccessFlags

private const val VMRUNNER_CLASS = "Lcom/pairip/VMRunner;"
private const val VMRUNNER_INNER_CLASS = "Lcom/pairip/VMRunner\$1;"
private const val STARTUP_LAUNCHER_CLASS = "Lcom/pairip/StartupLauncher;"
private const val STRING_FIELD_TYPE = "Ljava/lang/String;"
private const val METHOD_FIELD_TYPE = "Ljava/lang/reflect/Method;"
private const val EXPECTED_STRING_HOLDERS = 32
private const val EXPECTED_STRING_FIELDS = 1440
private const val EXPECTED_METHOD_HOLDERS = 3
private const val EXPECTED_METHOD_FIELDS = 8
private const val EXPECTED_VM_CALLERS = 20
private const val EXPECTED_VOID_VM_CALLERS = 12
private const val EXPECTED_OBJECT_VM_CALLERS = 8

/**
 * Neutralizes the PairIP protection so a re-signed build starts and runs:
 *
 * 1. Re-adds the 8 recovered `$c20200603xx` lifecycle classes as a bundled extension DEX and seeds
 *    the 32 string-holder classes (1,440 VM-only String fields) and 3 Method-holder classes
 *    (8 java.lang.reflect.Method fields) with per-holder `<clinit>`s. They replace the data and
 *    lift code the PairIP VM used to install at startup.
 * 2. Stubs `SignatureCheck.verifyIntegrity` (the only Java signature check),
 *    `StartupLauncher.launch`, `VMRunner.invoke` and the 20 app methods that called the VM.
 *    `VMRunner.<clinit>` keeps its `System.loadLibrary("pairipcore")` because the arm64 split
 *    still ships libpairipcore.so (the verified 6C/6D build keeps it).
 * 3. Restores the three PairIP-protected arm64 native libraries (`libPDFNetC.so`, `lib7zjni.so`,
 *    `libFreeImagejni.so`): the 51,120-byte encrypted region is written back from the original
 *    capture, the PairIP DT_INIT stub is neutralized (`bti c; ret`), and the hidden PLT imports
 *    are re-added as dynamic symbols + JUMP_SLOT relocations by applying the precomputed
 *    6D ELF delta (the whole transformation is version-locked and verified by SHA-256).
 */
@Suppress("unused")
val afvPairipPatch = patch(
    name = "Bypass PairIP protection",
    description = "Neutralizes the PairIP anti-tamper and VM layer so the re-signed app starts and runs.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AFV)

    // The recovered $c20200603xx lifecycle classes. Morphe merges this DEX into the app before
    // the patch executes, the same classes the manual patch copied into smali_classes2.
    extendWith(PAIRIP_C_CLASSES_EXTENSION)

    execute {
        seedPairipHolders()
        neutralizePairipJava()
        patchPairipNativeLibraries()
    }
}

private fun seedPairipHolders() {
    val seed = loadPairipSeed()
    val stringFieldCount = seed.stringHolders.sumOf { holder -> holder.fields.size }
    if (seed.stringHolders.size != EXPECTED_STRING_HOLDERS || stringFieldCount != EXPECTED_STRING_FIELDS) {
        throw PatchException(
            "Unexpected PairIP string seed data: ${seed.stringHolders.size} classes / " +
                "$stringFieldCount fields, expected $EXPECTED_STRING_HOLDERS / $EXPECTED_STRING_FIELDS."
        )
    }
    val methodFieldCount = seed.methodHolders.sumOf { holder -> holder.entries.size }
    if (seed.methodHolders.size != EXPECTED_METHOD_HOLDERS || methodFieldCount != EXPECTED_METHOD_FIELDS) {
        throw PatchException(
            "Unexpected PairIP method seed data: ${seed.methodHolders.size} classes / " +
                "$methodFieldCount fields, expected $EXPECTED_METHOD_HOLDERS / $EXPECTED_METHOD_FIELDS."
        )
    }

    for (holder in seed.stringHolders) {
        val holderClass = mutableClassDefByOrNull(holder.descriptor)
            ?: throw PatchException(
                "Could not find the PairIP string holder ${holder.descriptor}. $AFV_VERSION_HINT"
            )
        validateSeedHolder(
            holderClass,
            holder.descriptor,
            holder.fields.map { (name, _) -> name },
            STRING_FIELD_TYPE
        )
        holderClass.addSeedClinit(buildStringClinitSmali(holder))
    }

    for (holder in seed.methodHolders) {
        val holderClass = mutableClassDefByOrNull(holder.descriptor)
            ?: throw PatchException(
                "Could not find the PairIP method holder ${holder.descriptor}. $AFV_VERSION_HINT"
            )
        validateSeedHolder(
            holderClass,
            holder.descriptor,
            holder.entries.map { entry -> entry.field },
            METHOD_FIELD_TYPE
        )
        holderClass.addSeedClinit(buildMethodClinitSmali(holder))
    }
}

private fun validateSeedHolder(
    holderClass: MutableClass,
    descriptor: String,
    expectedFields: List<String>,
    fieldType: String,
) {
    if (holderClass.type != descriptor) {
        throw PatchException("Resolved ${holderClass.type} instead of the PairIP holder $descriptor. $AFV_VERSION_HINT")
    }
    if (holderClass.methods.isNotEmpty()) {
        val methods = holderClass.methods.joinToString { method -> "${method.name}${method.parameterTypes}" }
        throw PatchException(
            "Expected the PairIP holder $descriptor to have no methods before seeding, found $methods. " +
                AFV_VERSION_HINT
        )
    }
    val expectedSet = expectedFields.toSet()
    if (expectedSet.size != expectedFields.size) {
        throw PatchException("Duplicate field names in the PairIP seed data for $descriptor.")
    }
    val declaredFields = holderClass.fields
    if (declaredFields.size != expectedFields.size) {
        throw PatchException(
            "Unexpected fields on the PairIP holder $descriptor: expected ${expectedFields.size} $fieldType " +
                "fields, found ${declaredFields.size}. $AFV_VERSION_HINT"
        )
    }
    val declaredNames = declaredFields.map { field -> field.name }.toSet()
    if (declaredNames != expectedSet) {
        throw PatchException(
            "The fields of the PairIP holder $descriptor do not match the seed data " +
                "(missing ${expectedSet - declaredNames}, unexpected ${declaredNames - expectedSet}). " +
                AFV_VERSION_HINT
        )
    }
    for (field in declaredFields) {
        if (field.type != fieldType) {
            throw PatchException(
                "The PairIP holder field $descriptor->${field.name} has type ${field.type}, expected $fieldType. " +
                    AFV_VERSION_HINT
            )
        }
        if (!AccessFlags.STATIC.isSet(field.accessFlags)) {
            throw PatchException(
                "The PairIP holder field $descriptor->${field.name} is not static. $AFV_VERSION_HINT"
            )
        }
        if (AccessFlags.FINAL.isSet(field.accessFlags)) {
            throw PatchException(
                "The PairIP holder field $descriptor->${field.name} is final, so it cannot be seeded. " +
                    AFV_VERSION_HINT
            )
        }
    }
}

private fun MutableClass.addSeedClinit(smali: String) {
    try {
        addMethod(
            name = "<clinit>",
            accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
            returnType = "V",
            parameters = emptyList(),
            smali = smali,
        )
    } catch (exception: PatchException) {
        throw PatchException(
            "Could not add the PairIP seed <clinit> to $type: ${exception.message}",
            exception
        )
    }
}

private fun neutralizePairipJava() {
    // The only Java signature check. Its only caller is Application.attachBaseContext.
    val verifyIntegrity = SignatureCheckVerifyIntegrityFingerprint.methodOrNull
        ?: throw PatchException(
            "Could not find PairIP SignatureCheck.verifyIntegrity(Context). $AFV_VERSION_HINT"
        )
    verifyIntegrity.addInstructions(0, "return-void")

    // The VM entry point: any caller left returns null instead of executing VM bytecode.
    val vmInvoke = VmRunnerInvokeFingerprint.methodOrNull
        ?: throw PatchException(
            "Could not find PairIP VMRunner.invoke(String, Object[]). $AFV_VERSION_HINT"
        )
    vmInvoke.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return-object v0
        """
    )

    // The one-shot startup VM launcher becomes a no-op.
    val startupLauncher = StartupLauncherFingerprint.methodOrNull
        ?: throw PatchException("Could not find PairIP StartupLauncher.launch(). $AFV_VERSION_HINT")
    startupLauncher.addInstructions(0, "return-void")

    stubVmCallers()
}

private fun stubVmCallers() {
    // Found through the method-call index: every method that invokes VMRunner.invoke. The PairIP
    // classes and StartupLauncher are handled above, leaving the 20 app-side VM stubs.
    val matches = VmInvokeCallerFingerprint.matchAllOrNull()
        ?.filter { match ->
            val type = match.originalClassDef.type
            type != VMRUNNER_CLASS &&
                type != VMRUNNER_INNER_CLASS &&
                type != STARTUP_LAUNCHER_CLASS
        }
        .orEmpty()

    var voidCallers = 0
    var objectCallers = 0
    for (match in matches) {
        val method = match.method
        if (method.returnType == "V") {
            method.addInstructions(0, "return-void")
            voidCallers++
        } else if (method.returnType.startsWith("L") || method.returnType.startsWith("[")) {
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """
            )
            objectCallers++
        } else {
            throw PatchException(
                "Unexpected return type ${method.returnType} on ${method.definingClass}->${method.name}, " +
                    "which calls the PairIP VM. $AFV_VERSION_HINT"
            )
        }
    }

    if (
        matches.size != EXPECTED_VM_CALLERS ||
        voidCallers != EXPECTED_VOID_VM_CALLERS ||
        objectCallers != EXPECTED_OBJECT_VM_CALLERS
    ) {
        throw PatchException(
            "Expected $EXPECTED_VM_CALLERS PairIP VM call sites ($EXPECTED_VOID_VM_CALLERS void, " +
                "$EXPECTED_OBJECT_VM_CALLERS Object-returning), found ${matches.size} " +
                "($voidCallers void, $objectCallers Object-returning). $AFV_VERSION_HINT"
        )
    }
}
