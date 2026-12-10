/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/setup/BypassTamperProtectionPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Non-root native tamper protection bypass
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETUP
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.setNetflixApplicationClass
import org.w3c.dom.Element

private const val ABI = "arm64-v8a"
private const val LIB = "libnfkill.so"

internal var manifestApplicationClass: String = ""

private val bundleTamperBypassPatch = resourcePatch {
    execute {
        val appLibPresent = try {
            resourceFile("lib/$ABI/libsqlcipher.so").exists()
        } catch (_: Exception) {
            false
        }
        if (!appLibPresent) {
            throw PatchException(
                "Netflix's native libraries are missing from this input. Patch the full APKM/APKS bundle " +
                    "(base plus arm64_v8a split) rather than base.apk alone.",
            )
        }

        val bytes = object {}.javaClass.getResourceAsStream("/netflix/native/$ABI/$LIB")
            ?.use { it.readBytes() }
            ?: throw IllegalStateException("Bundled native library /netflix/native/$ABI/$LIB missing")

        val target = resourceFile("lib/$ABI/$LIB")
        target.parentFile?.mkdirs()
        target.outputStream().use { it.write(bytes) }

        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix: AndroidManifest.xml missing <application> element.")
            application.setAttribute("android:extractNativeLibs", "true")

            val name = application.getAttribute("android:name")
            if (name.isEmpty()) throw PatchException("Netflix: AndroidManifest.xml names no Application class.")
            val className = if (name.startsWith(".")) {
                doc.documentElement.getAttribute("package") + name
            } else {
                name
            }
            manifestApplicationClass = "L" + className.replace('.', '/') + ";"
        }
    }
}

@Suppress("unused")
val bypassTamperProtectionPatch = bytecodePatch(
    name = "Bypass tamper protection",
    description = "Keeps a patched (re-signed) Netflix build from killing its own process after launch using bundled libnfkill.so. Non-root compatible and preserves Widevine L1. Required for all other Netflix patches.",
    default = true,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(bundleTamperBypassPatch)
    extendWith(EXTENSION_FILE)

    execute {
        if (manifestApplicationClass.isEmpty() || classDefByOrNull(manifestApplicationClass) == null) {
            throw PatchException("Application class $manifestApplicationClass not found in DEX")
        }
        setNetflixApplicationClass(manifestApplicationClass)

        val attachBaseContext = mutableClassDefBy(manifestApplicationClass).methods.firstOrNull { method ->
            method.name == "attachBaseContext" &&
                method.returnType == "V" &&
                method.paramTypeStrings() == listOf("Landroid/content/Context;") &&
                method.implementation != null
        } ?: throw PatchException("$manifestApplicationClass does not override attachBaseContext(Context)")

        attachBaseContext.addInstruction(
            0,
            "invoke-static/range {p1 .. p1}, $RUNTIME_CLASS->onAttachBaseContext(Landroid/content/Context;)V",
        )

        markNetflixFeatureApplied(NetflixFeatureId.BYPASS_TAMPER)
    }
}
