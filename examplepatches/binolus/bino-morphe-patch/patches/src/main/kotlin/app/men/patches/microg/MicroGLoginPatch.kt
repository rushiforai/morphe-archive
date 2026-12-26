package app.men.patches.microg

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.men.patches.integrity.bypassCertificateChecksPatch
import app.men.patches.shared.Constants.COMPATIBILITY_MEN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GMS_PACKAGE = "com.google.android.gms"
private const val MICROG_V7_PACKAGE = "app.revanced.android.gms"
private const val MICROG_V8_PACKAGE = "app.morphe.android.gms"
private const val MICROG_HELPER_CLASS = "Lapp/morphe/extension/MicroGPkg;"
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
    name = "Google login via MicroG-RE",
    description = "Routes Google sign-in to MicroG-RE (supports both the " +
        "app.revanced.android.gms and app.morphe.android.gms packages). " +
        "Requires MicroG-RE installed and signed in.",
    default = true,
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

                    for (pkg in listOf(MICROG_V7_PACKAGE, MICROG_V8_PACKAGE)) {
                        if (queries.children("package").none { it.attribute("android:name") == pkg }) {
                            queries.appendChild("package") {
                                setAttribute("android:name", pkg)
                            }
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

                    for (pkg in listOf(MICROG_V7_PACKAGE, MICROG_V8_PACKAGE)) {
                        upsertMetaData("$pkg.SPOOFED_PACKAGE_NAME", ORIGINAL_PACKAGE)
                        upsertMetaData("$pkg.SPOOFED_PACKAGE_SIGNATURE", ORIGINAL_SIGNING_SHA1)
                    }
                }
            }
        },
    )

    extendWith("extensions/extension.mpe")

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

        // Repoint GMS package and auth action strings to the installed MicroG-RE at runtime.
        // MicroG 7.x uses app.revanced.android.gms, 8.x app.morphe.android.gms, so the
        // prefix swap happens in MicroGPkg.rewrite() instead of a fixed build-time string.
        val rewritable = buildSet {
            add(GMS_PACKAGE)
            addAll(AUTH_ACTIONS)
        }
        var rewritten = 0
        for (classDef in classDefByStrings(GMS_PACKAGE, StringComparisonType.CONTAINS)) {
            // Never rewrite the extension helper itself: its own GMS_PACKAGE literal
            // would become rewrite(GMS_PACKAGE) and recurse forever.
            if (classDef.type.startsWith("Lapp/morphe/extension/") ||
                classDef.type.startsWith("Lapp/badminton/extension/")
            ) continue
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
                // Insert from the end so earlier indices stay valid.
                for (index in indices.sortedDescending()) {
                    val instruction = method.getInstruction<OneRegisterInstruction>(index)
                    method.addInstructions(
                        index + 1,
                        """
                            invoke-static {v${instruction.registerA}}, $MICROG_HELPER_CLASS->rewrite(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v${instruction.registerA}
                        """.trimIndent(),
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
