/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * HTTP Injector 6.5.0 (com.evozi.injector) - native premium bootstrap.
 *
 * The app ships packed with SecNeo/Bangcle: classes.dex is a 22 KB wrapper shell and the
 * real code lives encrypted in libdatajar.so, decrypted into memory at runtime. No
 * bytecode fingerprint of the app can resolve at patch time, and the packer plus the
 * app's own sentinel (libevozi_sentinel.so) kill a re-signed APK ("application is
 * tampered" toast, then exit; a stock DexHelper even segfaults on a foreign signature).
 *
 * This patch reproduces the mechanism of the reference modded builds:
 *
 *  - lib/arm64-v8a/libDexHelper.so
 *                      the relinked SecNeo loader from the reference build (sha-256
 *                      9f31e8d48b75...), bundled in resources/httpinjector/. Its code is
 *                      the stock loader relinked with one extra dependency,
 *                      libdexfix.so, loaded first, with the tamper checks in its
 *                      XOR-packed region rewritten. An in-place DT_NEEDED insertion
 *                      into the stock binary was tried first (plus those same check
 *                      rewrites) and does NOT survive on device: the loader binds the
 *                      exact identity of its runtime dependency, so the relinked
 *                      binary is installed as-is.
 *  - lib/arm64-v8a/libdexfix.so
 *                      the reference build's runtime patcher (bundled in
 *                      resources/httpinjector/, sha-256 eb94244319b1...). A worker
 *                      thread waits for the packer to decrypt the real dex, finds it
 *                      by a 32-byte code signature and stubs seven check methods in
 *                      memory (return false / return-void / return static field),
 *                      then clears the dex checksum. The reference build shows a
 *                      credit toast on startup ("MOD By: ...") through a direct
 *                      native JNI Toast call that bypasses the shell's Java toast
 *                      entry points (both neutralized by this patch); see
 *                      IA-Tools docs/httpinjector-premium-bypass.md.
 *  - lib/arm64-v8a/libevozi_sentinel.so
 *                      48-byte in-place patch at file offset 0x48134: the epilogue
 *                      becomes stores of 0xD503201F (NOP opcode as a constant) into
 *                      five integrity-state globals + ret.
 *  - lib/arm64-v8a/libtoastfilter.so
 *                      loaded at the end of H.load(); JNI_OnLoad replaces the
 *                      NewString/NewStringUTF and CallStatic* entries of the
 *                      process JNIEnv table so the reference build's native
 *                      "MOD By: MafiaSSS" credit string and its Toast call are
 *                      both suppressed. The two Java toast entries above are
 *                      neutralized too, but are not on the native path.
 *  - lib/arm64-v8a/libdatajar.so
 *                      the Tools network-speed description carries a literal
 *                      "[Ad] " prefix in a length-prefixed DEX string; removing
 *                      it (and shrinking its length byte) clears the last ad
 *                      label in the UI.
 *  - res/layout/fragment_tools.xml + fragment_main.xml
 *                      ad containers hidden (premium is ad-free by definition; the
 *                      Tools tab otherwise keeps showing a native ad above the
 *                      debug-mode toggle, plus the "Network Speed" cross-promo
 *                      card, cardViewPromote, whose summary is prefixed "[Ad] ").
 *
 * Verified on device (Moto G6 Play, arm64, Magisk root): stock 6.5.0 self-kills in ~4 s;
 * this build boots, stays alive with premium active and no ad in the Tools tab.
 */

package app.morphe.patches.httpinjector

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.util.inputStreamFromBundledResource
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private const val LIB_DIR = "lib/arm64-v8a"
private const val RUNTIME_LIB = "libdexfix.so"
private const val SENTINEL_LIB = "libevozi_sentinel.so"
private const val DEX_HELPER_LIB = "libDexHelper.so"
private const val TOAST_FILTER_LIB = "libtoastfilter.so"
private const val DATA_JAR_LIB = "libdatajar.so"

// Length-prefixed DEX string inside the encrypted app payload (libdatajar.so):
// "[Ad] Monitor your network usage in real time and show statistics at a glance".
private const val AD_LABEL_TEXT =
    "[Ad] Monitor your network usage in real time and show statistics at a glance"
private const val AD_LABEL_CLEAN =
    "Monitor your network usage in real time and show statistics at a glance"

// Sentinel: unique 48-byte window in the stock build (file offset 0x48134) and its replacement.
private const val SENTINEL_ORIGINAL_HEX =
    "f04749a9ec3747a9ea2f46a9e82745a9e61f44a9e41743a9e20f42a9e00741a9e07b40a9ff0304912ef9ff58ee010e8b"
private const val SENTINEL_PATCHED_HEX =
    "e903845269a0ba7228fefff009fd02b9092109b9099109b909d909b948fefff0e07b40a9ff030491096109b9c0035fd6"

// Hidden essential patch: the re-signed APK cannot boot without it, so it is never
// offered as a user choice. Every visible HTTP Injector patch depends on it.
@Suppress("unused")
val httpInjectorNativeBootstrapPatch = resourcePatch(
    description = "Boots the SecNeo-packed HTTP Injector after re-signing (sentinel neutralized, " +
        "relinked packer loader, runtime premium patcher) and hides the ad containers " +
        "(premium is ad-free).",
) {
    compatibleWith(HTTP_INJECTOR_COMPATIBILITY)

    execute {
        patchSentinel()
        patchDexHelper()
        get("$LIB_DIR/$RUNTIME_LIB").writeBytes(bundledResource(RUNTIME_LIB))
        get("$LIB_DIR/$TOAST_FILTER_LIB").writeBytes(bundledResource(TOAST_FILTER_LIB))
        removeNetworkSpeedAdLabel()
        hideAdContainers()
    }
}

@Suppress("unused")
val httpInjectorUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks premium features.",
    default = true,
) {
    compatibleWith(HTTP_INJECTOR_COMPATIBILITY)

    dependsOn(httpInjectorNativeBootstrapPatch)

    execute {
        // Silence every shell toast (tamper warning and the reference build's credit
        // popup both end in the SecNeo wrapper's toast Runnable).
        ShowToastFingerprint.method.addInstructions(0, "return-void")
        ToastRunnableFingerprint.method.addInstructions(0, "return-void")

        // The reference build's credit popup ("MOD By: MafiaSSS") is raised from
        // native code through JNI, bypassing the two Java entries above. Load the
        // filter at the END of H.load(), after the SecNeo loader and its runtime
        // patcher are initialized (loading it earlier changes the unpack sequence
        // and the premium banner reverts to the unpatched text). JNI_OnLoad then
        // replaces NewString/NewStringUTF and the static call entries in the
        // process JNIEnv table, so neither the credit string nor its Toast call
        // survives. v5 is free at this point (7 registers, v6 = ApplicationInfo).
        val loadMethod = LoadLibraryFingerprint.method
        // H.load() tem dois return-void; o ultimo esta no caminho de excecao.
        val insertAt = (0 until loadMethod.implementation!!.instructions.size).firstOrNull {
            loadMethod.getInstruction(it).opcode == Opcode.RETURN_VOID
        } ?: throw PatchException("HTTP Injector: H.load() has no reachable return-void.")
        loadMethod.addInstructions(
            insertAt,
            """
            const-string v5, "toastfilter"
            invoke-static {v5}, Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}

private fun bundledResource(name: String): ByteArray =
    (inputStreamFromBundledResource("httpinjector", name)
        ?: throw PatchException("Missing bundled resource: httpinjector/$name")).use { it.readBytes() }

private fun ResourcePatchContext.patchSentinel() {
    val file = get("$LIB_DIR/$SENTINEL_LIB")
    val bytes = file.readBytes()
    val original = SENTINEL_ORIGINAL_HEX.hexBytes()
    val index = bytes.findUnique(original, "libevozi_sentinel integrity check")
    SENTINEL_PATCHED_HEX.hexBytes().copyInto(bytes, index)
    file.writeBytes(bytes)
}

// The Tools tab's network-speed preference still carries a literal "[Ad] " prefix
// in a DEX string stored in clear inside libdatajar.so. Remove the prefix and
// shrink the ULEB128 length byte so the description no longer advertises an ad.
private fun ResourcePatchContext.removeNetworkSpeedAdLabel() {
    val file = get("$LIB_DIR/$DATA_JAR_LIB")
    val bytes = file.readBytes()
    val withAd = AD_LABEL_TEXT.toByteArray()
    val clean = AD_LABEL_CLEAN.toByteArray()
    val index = bytes.findUnique(withAd, "Tools network-speed [Ad] label")
    val lengthByte = index - 1
    if (lengthByte < 0 || (bytes[lengthByte].toInt() and 0xff) != withAd.size) {
        throw PatchException("HTTP Injector: unexpected length prefix for the [Ad] label.")
    }
    bytes[lengthByte] = clean.size.toByte()
    clean.copyInto(bytes, index)
    for (i in index + clean.size until index + withAd.size) bytes[i] = 0
    file.writeBytes(bytes)
}

private fun ResourcePatchContext.patchDexHelper() {
    // Relinked SecNeo loader from the reference build (see the file header for why an
    // in-place DT_NEEDED insertion into the stock binary does not survive on device).
    get("$LIB_DIR/$DEX_HELPER_LIB").writeBytes(bundledResource(DEX_HELPER_LIB))
}

// Hides the native-ad containers so no ad renders even though the SDKs stay initialized:
// Tools tab (above the debug-mode toggle) and the home tab containers.
private fun ResourcePatchContext.hideAdContainers() {
    hideContainers(
        "res/layout/fragment_tools.xml",
        // cardViewPromote is the "Network Speed" cross-promo card (its summary in
        // libdatajar.so carries the literal "[Ad] " prefix and it links to the
        // Play Store listing of another Evozi app): an advertisement, so hidden
        // with the SDK ad containers.
        listOf("native_ad_container", "fl_adplaceholder", "cardViewAds", "cardViewPromote"),
    )
    hideContainers(
        "res/layout/fragment_main.xml",
        listOf("admobAdViewContainer", "fb_native_ad_container", "fbAdViewContainer"),
    )
}

private fun ResourcePatchContext.hideContainers(layoutPath: String, ids: List<String>) {
    document(layoutPath).use { doc ->
        val elements = doc.getElementsByTagName("*")
        for (i in 0 until elements.length) {
            val element = elements.item(i) as? Element ?: continue
            val id = element.getAttribute("android:id")
            if (ids.any { id.endsWith(it) }) {
                element.setAttribute("android:visibility", "gone")
                element.setAttribute("android:layout_height", "0.0dp")
            }
        }
    }
}

private fun String.hexBytes(): ByteArray =
    ByteArray(length / 2) { substring(it * 2, it * 2 + 2).toInt(16).toByte() }

private fun ByteArray.findUnique(pattern: ByteArray, what: String): Int {
    var found = -1
    var i = 0
    while (i <= size - pattern.size) {
        if ((i until i + pattern.size).all { this[it] == pattern[it - i] }) {
            if (found != -1) throw PatchException("HTTP Injector: $what signature is not unique.")
            found = i
        }
        i++
    }
    if (found == -1) throw PatchException("HTTP Injector: $what signature not found (wrong app version?).")
    return found
}
