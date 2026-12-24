package app.men.patches.microg

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.men.patches.integrity.bypassCertificateChecksPatch
import app.men.patches.shared.Constants.COMPATIBILITY_MEN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val GMS_PACKAGE = "com.google.android.gms"
private const val MICROG_PACKAGE = "app.revanced.android.gms"
private const val ORIGINAL_PACKAGE = "menloseweight.loseweightappformen.weightlossformen"
private const val ORIGINAL_SIGNING_SHA1 = "6BBC62CD58283E45A93CB8384C17431AED11AD3C"

private val AUTH_ACTIONS = setOf(
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.APPAUTH_SIGN_IN",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gms.common.service.START",
)

@Suppress("unused")
val microGLoginPatch = bytecodePatch(
    name = "Google login via MicroG-RE (Experimental)",
    description = "Experimental: routes Google sign-in to MicroG-RE. Requires MicroG-RE installed and signed in.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEN)

    dependsOn(
        bypassCertificateChecksPatch,
        resourcePatch(
            name = "Google login via MicroG-RE (manifest)",
            description = "Adds MicroG-RE package query and spoofing metadata to the manifest.",
            default = false,
        ) {
            compatibleWith(COMPATIBILITY_MEN)

            execute {
                resourceXml("AndroidManifest.xml").use { manifest ->
                    val root = manifest.root
                    val application = manifest.elements("application").first()

                    val queries = root.children("queries").firstOrNull()
                        ?: root.insertChild(application.index, "queries") {}

                    if (queries.children("package").none { it.attribute("android:name") == MICROG_PACKAGE }) {
                        queries.appendChild("package") {
                            setAttribute("android:name", MICROG_PACKAGE)
                        }
                    }

                    fun upsertMetaData(name: String, value: String) {
                        val existing = application.children("meta-data")
                            .firstOrNull { it.attribute("android:name") == name }
                        if (existing != null) {
                            existing.setAttribute("android:value", value)
                        } else {
                            application.appendChild("meta-data") {
                                setAttribute("android:name", name)
                                setAttribute("android:value", value)
                            }
                        }
                    }

                    upsertMetaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME", ORIGINAL_PACKAGE)
                    upsertMetaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", ORIGINAL_SIGNING_SHA1)
                }
            }
        },
    )

    execute {
        // GMS availability: return 0 = SUCCESS.
        var avail = 0
        for (className in listOf(
            "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
            "Lcom/google/android/gms/common/GoogleApiAvailability;",
        )) {
            val cls = mutableClassDefBy(className)
            for (m in cls.methods) {
                if (m.name == "d" && m.parameterTypes.joinToString("") == "Landroid/content/Context;I" && m.returnType == "I") {
                    m.addInstructions(0, "const/4 v0, 0\nreturn v0")
                    avail++
                }
                if (m.name == "c" && m.parameterTypes.joinToString("") == "Landroid/content/Context;" && m.returnType == "I") {
                    m.addInstructions(0, "const/4 v0, 0\nreturn v0")
                    avail++
                }
            }
        }
        check(avail > 0) { "MicroG login: no availability methods found" }

        // Force PlayServices provider (k0.j fallback) by disabling the framework provider on API 34+.
        mutableClassDefBy("Landroidx/credentials/l;").methods
            .filter { it.name == "isAvailableOnDevice" && it.parameterTypes.isEmpty() }
            .forEach {
                it.addInstructions(0, "const/4 v0, 0\nreturn v0")
            }

        // Repoint GMS package and auth action strings to MicroG-RE.
        val rewritable = buildSet {
            add(GMS_PACKAGE)
            addAll(AUTH_ACTIONS)
        }
        var rewritten = 0
        for (classDef in classDefByStrings(GMS_PACKAGE, StringComparisonType.CONTAINS)) {
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                val instructions = method.implementation?.instructions ?: continue
                val indices = instructions.indices.filter { index ->
                    val instruction = instructions[index]
                    (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                        (instruction as ReferenceInstruction)
                            .let { (it.reference as StringReference).string }
                            .let { value -> value in rewritable }
                }
                for (index in indices) {
                    val instruction = method.getInstruction<OneRegisterInstruction>(index)
                    val original = (instruction as ReferenceInstruction).let {
                        (it.reference as StringReference).string
                    }
                    method.replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            instruction.registerA,
                            ImmutableStringReference(MICROG_PACKAGE + original.removePrefix(GMS_PACKAGE)),
                        ),
                    )
                    rewritten++
                }
            }
        }
        check(rewritten > 0) { "MicroG login: no com.google.android.gms strings found" }

        // FirebaseAuth/FIS build the X-Android-Cert header via AndroidUtilsLight, which
        // hashes Signature.toByteArray() of the *actual* (resigned) cert. The server
        // only accepts the original cert SHA-1, so return that digest directly.
        // ORIGINAL_SIGNING_SHA1 is 20 bytes starting 0x6b, so BigInteger radix-16
        // toByteArray() yields exactly those 20 bytes (no sign byte).
        val utilsClass = mutableClassDefBy("Lcom/google/android/gms/common/util/AndroidUtilsLight;")
        var spoofed = 0
        for (m in utilsClass.methods) {
            if (m.name == "a" &&
                m.parameterTypes.joinToString("") == "Landroid/content/Context;Ljava/lang/String;" &&
                m.returnType == "[B"
            ) {
                m.addInstructions(
                    0,
                    """
                    const-string v0, "6bbc62cd58283e45a93cb8384c17431aed11ad3c"
                    const/16 v1, 0x10
                    new-instance v2, Ljava/math/BigInteger;
                    invoke-direct {v2, v0, v1}, Ljava/math/BigInteger;-><init>(Ljava/lang/String;I)V
                    invoke-virtual {v2}, Ljava/math/BigInteger;->toByteArray()[B
                    move-result-object v0
                    return-object v0
                    """.trimIndent(),
                )
                spoofed++
            }
        }
        check(spoofed == 1) { "MicroG login: AndroidUtilsLight spoof hooks = $spoofed" }
    }
}
