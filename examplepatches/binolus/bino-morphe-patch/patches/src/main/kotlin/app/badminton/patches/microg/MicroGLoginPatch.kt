package app.badminton.patches.microg

import app.badminton.patches.shared.Constants.COMPATIBILITY_BADMINTON
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GMS_PACKAGE = "com.google.android.gms"
private const val MICROG_V7_PACKAGE = "app.revanced.android.gms"
private const val MICROG_V8_PACKAGE = "app.morphe.android.gms"
private const val MICROG_HELPER_CLASS = "Lapp/morphe/extension/MicroGPkg;"
private const val ORIGINAL_PACKAGE = "com.projecthibiya.badminton"
private const val ORIGINAL_SIGNING_SHA1 = "1AC4AA014CE78A59ED18A546E9907A8786E339D2"
private const val IDENTITY_CLASS = "Lstudio/aeris/billing/BadmintonIdentity;"
private const val EXTENSION_CLASS = "Lapp/badminton/extension/MicroGLogin;"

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
    description = "Routes Google sign-in to MicroG-RE (supports both the app.revanced.android.gms " +
        "and app.morphe.android.gms packages), spoofs the original package and signing certificate, " +
        "and forces the legacy Google Sign-In flow. Requires MicroG-RE installed and signed in.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BADMINTON)

    dependsOn(
        resourcePatch(
            name = "Google login via MicroG-RE (manifest)",
            description = "Adds MicroG-RE package query and spoofing metadata to the manifest.",
            default = false,
        ) {
            compatibleWith(COMPATIBILITY_BADMINTON)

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
        // Client-side Play Services gate rejects non-Google-signed MicroG-RE.
        for (className in listOf(
            "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
            "Lcom/google/android/gms/common/GoogleApiAvailability;",
        )) {
            mutableClassDefBy(className).methods
                .filter { it.name == "isGooglePlayServicesAvailable" }
                .forEach {
                    it.addInstructions(
                        0,
                        """
                            const/4 v0, 0
                            return v0
                        """,
                    )
                }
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
                    instruction.opcode == Opcode.CONST_STRING &&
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

        // Replace Credential Manager Google flow with legacy Google Sign-In flow.
        val googleMethod = mutableClassDefBy(IDENTITY_CLASS).methods.first { method ->
            method.name == "google" &&
                method.parameterTypes.joinToString("") == "Landroid/app/Activity;Ljava/lang/String;"
        }
        googleMethod.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $EXTENSION_CLASS->signIn(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/String;)V
                return-void
            """,
        )
    }
}
