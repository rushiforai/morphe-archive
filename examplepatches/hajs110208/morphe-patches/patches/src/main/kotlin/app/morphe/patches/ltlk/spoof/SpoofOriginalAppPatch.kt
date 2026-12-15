package app.morphe.patches.ltlk.spoof

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.ltlk.inputApk
import app.morphe.patches.ltlk.ltlkCompatibility
import app.morphe.patches.ltlk.originalCertificate
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element
import java.io.File
import java.util.Base64

private const val EXTENSION_CLASS = "Lapp/morphe/extension/all/spoof/SpoofOriginalApp;"
private const val APPLICATION_CLASS = "app.morphe.extension.all.spoof.SpoofApplication"
private const val AUTO = "Auto"

/** Libraries that load code or resources from the installed APK must keep doing so. */
private val EXCLUDED_PREFIXES = listOf("Lapp/morphe/", "Landroid/", "Landroidx/", "Lkotlin/")

private object OriginalCertificateFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "originalCertificate",
)

// Set by the public patch, so the options are shown to the user.
private lateinit var spoofChecksumOption: Option<Boolean>
private lateinit var originalApkOption: Option<String>

// Set by the resource patch.
private lateinit var certificate: String
private var applicationType: String? = null

private val spoofResourcePatch = resourcePatch {
    execute {
        val apk = originalApkOption.value!!.let { if (it == AUTO) inputApk() else File(it) }
            ?.takeIf { it.isFile }

        val encoded = originalCertificate(apk)

        certificate = Base64.getEncoder().encodeToString(encoded)

        if (spoofChecksumOption.value!!) {
            if (apk == null) {
                throw PatchException("Could not find the original APK. Set the \"Original APK\" option.")
            }
            apk.copyTo(get("assets/morphe/original.apk", false), overwrite = true)
        }

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("<application> not found in AndroidManifest.xml")
            val name = application.getAttribute("android:name")

            if (name.isEmpty()) {
                application.setAttribute("android:name", APPLICATION_CLASS)
                applicationType = null
            } else {
                val fullName = when {
                    name.startsWith(".") -> packageMetadata.packageName + name
                    '.' !in name -> "${packageMetadata.packageName}.$name"
                    else -> name
                }
                applicationType = "L${fullName.replace('.', '/')};"
            }
        }
    }
}

private fun Instruction.readsApkPath(): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference

    return if (reference is FieldReference) {
        opcode == Opcode.IGET_OBJECT &&
                reference.definingClass == "Landroid/content/pm/ApplicationInfo;" &&
                (reference.name == "sourceDir" || reference.name == "publicSourceDir")
    } else {
        reference is MethodReference &&
                (reference.name == "getPackageCodePath" || reference.name == "getPackageResourcePath") &&
                reference.parameterTypes.isEmpty() &&
                reference.returnType == "Ljava/lang/String;"
    }
}

private fun Method.readsApkPath() = implementation?.instructions?.any { it.readsApkPath() } == true

@Suppress("unused")
val spoofOriginalAppPatch = bytecodePatch(
    name = "Spoof original signature and checksum",
    description = "Makes the app see the signature and APK file it had before patching. " +
            "Does not defeat native or server side integrity checks.",
    default = false,
) {
    spoofChecksumOption = booleanOption(
        key = "spoofChecksum",
        default = true,
        title = "Spoof checksum",
        description = "Include the original APK and redirect the app to it. " +
                "Roughly doubles the size of the app.",
        required = true,
    )

    originalApkOption = stringOption(
        key = "originalApk",
        default = AUTO,
        values = mapOf(AUTO to AUTO),
        title = "Original APK",
        description = "Path to the original APK. By default the APK being patched is used.",
        required = true,
    )

    compatibleWith(ltlkCompatibility)
    dependsOn(spoofResourcePatch)
    extendWith("extensions/all/spoof.mpe")

    execute {
        OriginalCertificateFingerprint.method.returnEarly(certificate)

        applicationType?.let { type ->
            val applicationClass = mutableClassDefBy(type)
            val call = "invoke-static { }, $EXTENSION_CLASS->init()V"
            val staticInitializer = applicationClass.methods.firstOrNull { it.name == "<clinit>" }

            if (staticInitializer != null) {
                staticInitializer.addInstructions(0, call)
            } else {
                applicationClass.methods.add(
                    ImmutableMethod(
                        type,
                        "<clinit>",
                        emptyList(),
                        "V",
                        AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
                        null,
                        null,
                        MutableMethodImplementation(1),
                    ).toMutable().apply {
                        addInstructions(0, "$call\nreturn-void")
                    }
                )
            }
        }

        if (!spoofChecksumOption.value!!) return@execute

        // Collect first, because classes cannot be made mutable while iterating over them.
        val classTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (EXCLUDED_PREFIXES.none { classDef.type.startsWith(it) } &&
                classDef.methods.any { it.readsApkPath() }
            ) {
                classTypes.add(classDef.type)
            }
        }

        classTypes.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach

                // Backwards, so inserting does not shift the indices still to be visited.
                for (index in instructions.indices.reversed()) {
                    if (!instructions[index].readsApkPath()) continue

                    // For method calls, the path is in the register of the following move-result-object.
                    val isField = instructions[index].opcode == Opcode.IGET_OBJECT
                    val resultIndex = if (isField) index else index + 1
                    val result = instructions.getOrNull(resultIndex) ?: continue
                    if (!isField && result.opcode != Opcode.MOVE_RESULT_OBJECT) continue

                    // The low nibble form of iget-object also reports its destination as registerA.
                    val register = (result as OneRegisterInstruction).registerA

                    method.addInstructions(
                        resultIndex + 1,
                        """
                            invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->redirect(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                        """,
                    )
                }
            }
        }
    }
}
