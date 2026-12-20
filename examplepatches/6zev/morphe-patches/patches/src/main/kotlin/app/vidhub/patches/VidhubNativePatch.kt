/*
 * Patches for VidHub.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.vidhub.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.vidhub.patches.shared.VidhubConstants.VIDHUB
import app.vidhub.patches.shared.VidhubConstants.VIDHUB_MOBILE

private val NATIVE_LIBRARY = Regex("""lib/([^/]+)/[^/]+\.so""")
private val EXIT_GUARD_ABIS = setOf("arm64-v8a", "x86_64")
private val DEX_NAME = Regex("""classes\d*\.dex""")

/**
 * Adds the native exit guard and the extension dex to the APK.
 *
 * VidHub ships a NetEase NIS shell whose real code is decrypted at load time. When it decides an
 * APK was tampered with, it terminates the process through `exit_group` before any Java exception
 * is thrown. `libnesec.so` is self-decrypting, so its bytes cannot be patched statically; instead
 * this patch adds `libvipfucker.so`, whose seccomp filter traps that exit, and the compiled
 * extension that arms it and seeds the licence state. This is the same mechanism the working
 * ReSeam patch uses.
 */
@Suppress("unused")
val vidhubNativePatch = resourcePatch(
    name = "Bypass native install-source check",
    description = "Adds a native seccomp trap for the NIS tamper exit on 64-bit ABIs and bundles " +
            "the premium extension that arms it, so a re-signed VidHub starts and keeps premium.",
    default = true,
) {
    compatibleWith(VIDHUB, VIDHUB_MOBILE)
    dependsOn(vidhubPremiumPatch)

    execute {
        val entries = listApkEntries("lib/")
        if (entries.none { it.endsWith("libnesec.so") }) {
            throw PatchException("The APK has no NIS shell library (libnesec.so).")
        }

        val abis = entries.mapNotNull { NATIVE_LIBRARY.matchEntire(it)?.groupValues?.get(1) }.toSet()
        val guarded = abis intersect EXIT_GUARD_ABIS
        if (guarded.isEmpty()) {
            println("[native] no 64-bit ABI with a native exit guard; only the bytecode patch applies")
        } else {
            for (abi in guarded) {
                writeBundled("lib/$abi/libvipfucker.so", "vidhub/lib/$abi/libvipfucker.so")
                println("[native] added libvipfucker.so for $abi")
            }
        }

        writeBundled(nextDexName(), "vidhub/vidhub-premium.dex")
        println("[native] added the VidHub premium extension dex")
    }
}

private fun ResourcePatchContext.nextDexName(): String {
    val existing = listApkEntries("").filter { DEX_NAME.matches(it) }.toSet()
    var index = 2
    while ("classes$index.dex" in existing) index++
    return "classes$index.dex"
}

private fun ResourcePatchContext.writeBundled(path: String, resource: String) {
    val input = javaClass.classLoader.getResourceAsStream(resource)
        ?: throw PatchException("Bundled resource $resource is missing from the patch bundle")

    val output = get(path, false)
    output.parentFile?.mkdirs()
    input.use { source -> output.outputStream().use { target -> source.copyTo(target) } }
}
