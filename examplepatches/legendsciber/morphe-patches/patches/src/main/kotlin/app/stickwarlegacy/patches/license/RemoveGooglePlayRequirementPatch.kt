package app.stickwarlegacy.patches.license

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableEncodedValue.Companion.toMutable
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import app.stickwarlegacy.patches.shared.Constants.COMPATIBILITY_STICK_WAR
import app.stickwarlegacy.patches.shared.Constants.STICK_WAR_VERSION_CODE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue

private const val PAIRIP_APPLICATION = "Lcom/pairip/application/Application;"
private const val PAIRIP_SIGNATURE_CHECK = "Lcom/pairip/SignatureCheck;->verifyIntegrity"
private const val PAIRIP_LICENSE_CHECK = "Lcom/pairip/licensecheck/LicenseClient;->checkLicense"

private val removePlayLicenseManifestEntriesPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_STICK_WAR)

    execute {
        val metadata = packageMetadata
        if (metadata.versionCode != STICK_WAR_VERSION_CODE.toString()) {
            throw PatchException(
                "Expected Stick War: Legacy version code $STICK_WAR_VERSION_CODE, found ${metadata.versionCode}",
            )
        }

        document("AndroidManifest.xml").use { ManifestTransformer.transform(it) }
        NativeLibraryPatcher.applyTo(this)
    }
}

@Suppress("unused")
val stickWarRemoveGooglePlayRequirementPatch = bytecodePatch(
    name = "Stick War: Legacy Remove Google Play Requirement",
    description = "Removes the mandatory PairIP startup, signature and Google Play license gates so Stick War: Legacy launches without Google Play services, while restoring its encrypted strings and reflected activity callbacks, and keeping the Unity player, asset packs and optional integrations intact.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STICK_WAR)
    dependsOn(removePlayLicenseManifestEntriesPatch)
    extendWith("extensions/stickwarlegacy.mpe")

    execute {
        restorePairIpFields(this)

        // PairIP injects calls to this launcher into static initializers for both its
        // Application wrapper and AndroidX's CoreComponentFactory. Those initializers
        // run before attachBaseContext(), so neutralize the mandatory pre-context
        // startup program. VMRunner itself stays for the later instrumented callbacks.
        PairIpStartupLauncherFingerprint.method.addInstruction(0, "return-void")

        // libpairipcore.so performs native integrity checks that crash a repacked app.
        // Skip loading it and make the PairIP-instrumented callback entry point a no-op.
        PairIpVmRunnerClinitFingerprint.method.addInstruction(0, "return-void")
        PairIpVmRunnerInvokeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )

        PairIpApplicationAttachFingerprint.method.apply {
            val signatureCheckIndex = uniqueMethodCallIndex(PAIRIP_SIGNATURE_CHECK)
            val licenseCheckIndex = uniqueMethodCallIndex(PAIRIP_LICENSE_CHECK)
            val setContextIndex = uniqueMethodCallIndex("Lcom/pairip/VMRunner;->setContext")

            if (!(setContextIndex < signatureCheckIndex && signatureCheckIndex < licenseCheckIndex)) {
                throw PatchException("Unexpected PairIP application startup order")
            }

            // Keep VMRunner.setContext() and the wrapper itself: this release has PairIP-instrumented
            // Java code which still depends on libpairipcore.so. The mandatory startup, signature,
            // and Play licensing launch gates are neutralized.
            replaceInstruction(signatureCheckIndex, "nop")
            replaceInstruction(licenseCheckIndex, "nop")
        }
    }
}

private fun restorePairIpFields(context: BytecodePatchContext) {
    // The pre-context PairIP program normally decrypts these static String fields.
    // With that program neutralized, encode the values directly into each holder class.
    PAIRIP_STRING_FIELDS.forEach { (classType, fields) ->
        val mutableClass = context.mutableClassDefBy(classType)
        fields.forEach { (fieldName, value) ->
            val field = mutableClass.staticFields.firstOrNull { it.name == fieldName }
                ?: throw PatchException("Missing PairIP string field $classType->$fieldName")
            field.setInitialValue(ImmutableStringEncodedValue(value).toMutable())
        }
    }

    // PairIP also replaces activity/service lifecycle methods with reflective calls
    // through static Method fields. Restore those fields before the Application class
    // finishes initializing; the embedded lifecycle classes are supplied by the
    // extension DEX extracted from the same APK.
    val applicationClass = context.mutableClassDefBy(PAIRIP_APPLICATION)
    val smali = buildString {
        PAIRIP_METHOD_FIELDS.forEach { field ->
            appendLine("const-class v0, ${field.targetClass}")
            appendLine("const-string v1, \"${field.targetMethod}\"")
            appendLine("const/4 v3, 0x${field.parameterDescriptors.size.toString(16)}")
            appendLine("new-array v2, v3, [Ljava/lang/Class;")
            field.parameterDescriptors.forEachIndexed { index, descriptor ->
                appendLine("const/4 v3, 0x${index.toString(16)}")
                appendLine("const-class v4, $descriptor")
                appendLine("aput-object v4, v2, v3")
            }
            appendLine(
                "invoke-virtual {v0, v1, v2}, " +
                    "Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;",
            )
            appendLine("move-result-object v0")
            appendLine(
                "sput-object v0, ${field.holderClass}->${field.fieldName}:Ljava/lang/reflect/Method;",
            )
        }
        appendLine("return-void")
    }
    val instructions = InlineSmaliCompiler.compile(
        instructions = smali,
        parameters = "",
        registers = 5,
        forStaticMethod = true,
    )
    val restoreMethod = ImmutableMethod(
        PAIRIP_APPLICATION,
        "restorePairIpFields",
        emptyList(),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        ImmutableMethodImplementation(5, instructions, null, null),
    ).toMutable()
    applicationClass.methods.add(restoreMethod)
    applicationClass.directMethods.add(restoreMethod)

    val applicationClinit = applicationClass.directMethods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("PairIP Application class has no static initializer")
    applicationClinit.addInstruction(
        0,
        "invoke-static {}, $PAIRIP_APPLICATION->restorePairIpFields()V",
    )
}

private fun MutableMethod.uniqueMethodCallIndex(descriptorPrefix: String): Int {
    val matches = instructions.mapIndexedNotNull { index, instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        index.takeIf { reference?.toString()?.startsWith(descriptorPrefix) == true }
    }
    if (matches.size != 1) {
        throw PatchException("Expected one call to $descriptorPrefix, found ${matches.size}")
    }
    return matches.single()
}
