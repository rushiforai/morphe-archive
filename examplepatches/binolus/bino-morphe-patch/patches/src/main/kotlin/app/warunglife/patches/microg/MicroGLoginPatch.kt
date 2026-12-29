/*
 * Portions copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Copyright 2026 amfakh (Warung Life hooks) — SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.patches.microg

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.warunglife.patches.shared.Constants.COMPATIBILITY_WARUNGLIFE
import app.warunglife.patches.shared.GmsCoreStrings
import app.warunglife.patches.shared.pairipLicenseCheckPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

/** SHA-1 of Warung Life's Play App Signing certificate, which MicroG-RE presents to Google in place of the patched app's. */
private const val WARUNGLIFE_SIGNATURE = "86681bee00bf4bfbdc3e9348bbdb6b07220f77fe"

private const val MICROG_V7_PACKAGE = "app.revanced.android.gms"
private const val MICROG_V8_PACKAGE = "app.morphe.android.gms"
private const val MICROG_HELPER_CLASS = "Lapp/morphe/extension/MicroGPkg;"

/** Play services version from which Credential Manager uses the Identity Credentials API, which MicroG-RE doesn't implement. */
private const val GMS_CORE_MAX_APK_VERSION = 252400000

/**
 * "Tautkan akun" > Google runs the Godot plugin `GodotGoogleLogin.signIn`: Credential Manager first, then the legacy
 * `GoogleSignIn` client when that fails or shows nothing for 10 seconds. The ID token goes to the game's Supabase
 * backend, which keeps the cloud save, the "Tanpa Iklan" purchase and supporter perks. Google only issues that token
 * to the signing certificate registered for the game, so a patched game fails in Play services. MicroG-RE presents the
 * original package and certificate instead. The original package is kept when Clone renames the app.
 *
 * On Android 14 and newer the system Credential Manager hands the request to Google Play services itself, never to
 * MicroG-RE: it fails with "Developer console is not set up correctly", and once its account sheet was shown the plugin
 * takes the failure for a cancel and never reaches the legacy client. `mulaiCredential` (the Credential Manager stages)
 * therefore goes straight to `mulaiLama` (the legacy client), which MicroG-RE implements.
 *
 * Both MicroG-RE 7.x (`app.revanced.android.gms`) and 8.x (`app.morphe.android.gms`) are supported: GMS package/action
 * strings are rewritten to the installed package at runtime via [MicroGPkg.rewrite], and the manifest declares the
 * spoofing metadata for both packages.
 */
@Suppress("unused")
val warungLifeMicroGLoginPatch = bytecodePatch(
    name = "Google login via MicroG-RE",
    description = "Makes \"Tautkan akun\" with Google work by signing in through MicroG-RE (supports both the " +
        "app.revanced.android.gms and app.morphe.android.gms packages) instead of Google Play services, so the warung " +
        "saved to your Google account comes back. Requires MicroG-RE installed and signed in to a Google account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WARUNGLIFE)
    category("Mods")
    dependsOn(
        pairipLicenseCheckPatch,
        resourcePatch(
            name = "Google login via MicroG-RE (manifest)",
            description = "Adds MicroG-RE package queries and spoofing metadata to the manifest.",
            default = false,
        ) {
            compatibleWith(COMPATIBILITY_WARUNGLIFE)

            execute {
                // Point C2DM strings in the decoded manifest at MicroG-RE (upstream Morphe pattern).
                val manifestFile = resourceFile("AndroidManifest.xml")
                val manifestPath = manifestFile.absolutePath
                manifestFile.writeText(
                    manifestFile.readText().replace("com.google.android.c2dm", "${MICROG_V7_PACKAGE.substringBeforeLast(".android")}.android.c2dm")
                )

                document(manifestPath).use { manifest ->
                    val root = manifest.documentElement
                    val application = manifest.getElementsByTagName("application").item(0) as Element

                    fun Element.add(tag: String, vararg attributes: Pair<String, String>) {
                        appendChild(ownerDocument.createElement(tag).also { child ->
                            attributes.forEach { (name, value) -> child.setAttribute(name, value) }
                        })
                    }

                    for (pkg in listOf(MICROG_V7_PACKAGE, MICROG_V8_PACKAGE)) {
                        application.add(
                            "meta-data",
                            "android:name" to "$pkg.SPOOFED_PACKAGE_NAME",
                            "android:value" to "com.neopawstudio.warunglife",
                        )
                        application.add(
                            "meta-data",
                            "android:name" to "$pkg.SPOOFED_PACKAGE_SIGNATURE",
                            "android:value" to WARUNGLIFE_SIGNATURE,
                        )
                    }
                    application.add(
                        "meta-data",
                        "android:name" to "app.revanced.MICROG_PACKAGE_NAME",
                        "android:value" to MICROG_V7_PACKAGE,
                    )
                    application.add(
                        "provider",
                        "android:name" to "app.warunglife.extension.GmsCoreInitProvider",
                        "android:authorities" to "com.neopawstudio.warunglife.bino.gmscore.init",
                        "android:exported" to "false",
                    )

                    val queries = manifest.getElementsByTagName("queries").item(0) as? Element
                        ?: manifest.createElement("queries").also { root.insertBefore(it, application) }
                    for (pkg in listOf(MICROG_V7_PACKAGE, MICROG_V8_PACKAGE)) {
                        queries.add("package", "android:name" to pkg)
                    }
                }
            }
        },
    )

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Rewrite GMS package/action strings to the installed MicroG-RE at runtime.
        val rewritable: Set<String> = buildSet {
            add(GmsCoreStrings.GMS_PACKAGE)
            add(GmsCoreStrings.C2DM_PACKAGE)
            add(GmsCoreStrings.GOOGLE_PACKAGE)
            addAll(GmsCoreStrings.PERMISSIONS)
            addAll(GmsCoreStrings.ACTIONS)
            addAll(GmsCoreStrings.AUTHORITIES)
        }
        var rewritten = 0
        // Fast path: the string index finds classes holding the bare package strings.
        val indexedClasses = mutableSetOf<ClassDef>()
        for (needle in listOf(GmsCoreStrings.GMS_PACKAGE, GmsCoreStrings.C2DM_PACKAGE, GmsCoreStrings.GOOGLE_PACKAGE)) {
            indexedClasses.addAll(classDefByStrings(needle, StringComparisonType.CONTAINS))
        }
        // Slow path (one pass over every class) catches exact action/permission/authority strings the
        // index may miss; both paths funnel into the same per-method rewrite below.
        val holders = LinkedHashMap<String, ClassDef>()
        indexedClasses.forEach { holders[it.type] = it }
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/") ||
                classDef.type.startsWith("Lapp/warunglife/extension/") ||
                classDef.type.startsWith("Lapp/badminton/extension/")
            ) return@classDefForEach
            val hasRewritable = classDef.methods.any { method ->
                method.implementation?.instructions?.any { inst ->
                    inst.stringConstant() in rewritable
                } == true
            }
            if (hasRewritable) holders.putIfAbsent(classDef.type, classDef)
        }
        for ((_, classDef) in holders) {
            if (classDef.type.startsWith("Lapp/morphe/extension/") ||
                classDef.type.startsWith("Lapp/warunglife/extension/") ||
                classDef.type.startsWith("Lapp/badminton/extension/")
            ) continue
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                val indices = instructions.indices.filter { index ->
                    instructions[index].stringConstant() in rewritable
                }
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
        check(rewritten > 0) { "Warung Life MicroG login: no GMS strings found" }

        // 2. Availability: MicroG-RE is signed with its own key, so the signature checks of the
        // availability calls in GoogleApiAvailabilityLight / GooglePlayServicesUtilLight fail.
        // Report SUCCESS below 252400000 and "too old" (2) at or above it, which also keeps
        // Credential Manager off the Identity Credentials API that MicroG-RE lacks.
        var availability = 0
        for (className in listOf(
            "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
            "Lcom/google/android/gms/common/GoogleApiAvailability;",
        )) {
            val cls = mutableClassDefByOrNull(className) ?: continue
            for (m in cls.methods) {
                if (m.name == "isGooglePlayServicesAvailable" && m.returnType == "I" && m.implementation != null) {
                    if (m.parameterTypes.size == 2) {
                        m.addInstructions(
                            0,
                            """
                                const v0, $GMS_CORE_MAX_APK_VERSION
                                if-ge p2, v0, :too_old
                                const/4 v0, 0x0
                                return v0
                                :too_old
                                const/4 v0, 0x2
                                return v0
                            """.trimIndent(),
                        )
                    } else {
                        m.addInstructions(0, "const/4 v0, 0\nreturn v0")
                    }
                    availability++
                }
                if (m.name == "ensurePlayServicesAvailable" && m.implementation != null) {
                    m.addInstructions(0, "return-void")
                    availability++
                }
            }
        }
        for (className in listOf(
            "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
            "Lcom/google/android/gms/common/GooglePlayServicesUtil;",
        )) {
            val cls = mutableClassDefByOrNull(className) ?: continue
            for (m in cls.methods) {
                if (m.name == "isGooglePlayServicesAvailable" && m.returnType == "I" && m.implementation != null &&
                    m.parameterTypes.size == 2
                ) {
                    // Static method: the int version is p1 (p0 is the Context). The instance methods in
                    // GoogleApiAvailability(Light) above take this in p0, so their int is p2.
                    m.addInstructions(
                        0,
                        """
                            const v0, $GMS_CORE_MAX_APK_VERSION
                            if-ge p1, v0, :too_old
                            const/4 v0, 0x0
                            return v0
                            :too_old
                            const/4 v0, 0x2
                            return v0
                        """.trimIndent(),
                    )
                    availability++
                }
                if (m.name == "ensurePlayServicesAvailable" && m.implementation != null) {
                    m.addInstructions(0, "return-void")
                    availability++
                }
            }
        }
        check(availability > 0) { "Warung Life MicroG login: no availability methods found" }

        // 3. Firebase cert header spoof (X-Android-Cert), same approach as Men/Yoga/Badminton.
        spoofFirebaseCertificate(WARUNGLIFE_SIGNATURE.uppercase())

        // 4. Warn when MicroG-RE is missing, and skip Credential Manager entirely.
        warnWithoutGmsCore(
            "Lapp/warunglife/extension/GmsCore;->require()V",
            "Lcom/neopawstudio/googlelogin/GodotGoogleLogin;" to "signIn",
        )
        val plugin = mutableClassDefBy("Lcom/neopawstudio/googlelogin/GodotGoogleLogin;")
        if (plugin.methods.none { it.name == "mulaiLama" && it.parameterTypes.isEmpty() }) {
            throw PatchException("Warung Life: GodotGoogleLogin.mulaiLama not found.")
        }
        plugin.methods.singleOrNull { it.name == "mulaiCredential" && it.implementation != null }?.addInstructions(
            0,
            """
                invoke-direct { p0 }, Lcom/neopawstudio/googlelogin/GodotGoogleLogin;->mulaiLama()V
                return-void
            """,
        ) ?: throw PatchException("Warung Life: GodotGoogleLogin.mulaiCredential not found.")
    }
}

private fun Instruction.stringConstant(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as ReferenceInstruction).reference as? StringReference)?.string
    } else null

/**
 * Push needs a Firebase installation first, and Google only issues one when the request names the certificate the
 * app's API key is bound to. The patched app is signed with another key, so the request is refused with 403, the
 * FCM token is never fetched and no notification arrives. The "X-Android-Cert" header gets the app's own certificate
 * [sha1] instead. Firebase names the header with a string constant and passes it straight to URLConnection, so the
 * value register is found from that call, whatever the obfuscated class around it is called.
 */
private fun spoofFirebaseCertificate(sha1: String) {
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.stringConstant() == "X-Android-Cert" } == true
            }) holders += classDef
    }
    var spoofed = 0
    holders.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.reversed().forEach { index ->
                if (code[index].stringConstant() != "X-Android-Cert") return@forEach
                val name = (code[index] as OneRegisterInstruction).registerA
                val call = (index + 1 until minOf(index + 6, code.size)).firstOrNull { at ->
                    val instruction = code[at]
                    val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    instruction is FiveRegisterInstruction && instruction.registerCount == 3 &&
                        instruction.registerD == name &&
                        target?.definingClass in setOf("Ljava/net/URLConnection;", "Ljava/net/HttpURLConnection;") &&
                        target?.name?.endsWith("RequestProperty") == true
                } ?: return@forEach
                val value = (code[call] as FiveRegisterInstruction).registerE
                method.addInstructions(call, "const-string v$value, \"$sha1\"")
                spoofed++
            }
        }
    }
    // An app without Firebase has no header to spoof; one that has it must get every call site.
    if (holders.isNotEmpty() && spoofed == 0) throw PatchException("Warung Life: Firebase certificate header not found")
}

/**
 * Calls [hook], a static no-argument method of the app's extension that tells the user MicroG-RE is missing, first
 * thing in each method of [entries] (class type to method name), where the app starts its Google sign-in.
 */
private fun warnWithoutGmsCore(hook: String, vararg entries: Pair<String, String>) {
    var hooked = 0
    classDefForEach { classDef ->
        val names = entries.filter { it.first == classDef.type }.map { it.second }
        if (names.isEmpty()) return@classDefForEach
        mutableClassDefBy(classDef).methods.filter { it.name in names && it.implementation != null }.forEach {
            it.addInstructions(0, "invoke-static { }, $hook")
            hooked++
        }
    }
    if (hooked == 0) throw PatchException("Warung Life: no Google sign-in entry point found")
}
