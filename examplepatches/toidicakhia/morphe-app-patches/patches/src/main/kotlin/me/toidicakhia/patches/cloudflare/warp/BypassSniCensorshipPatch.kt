package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.shared.option.textOption

private const val PATCH = "Bypass SNI censorship"
private const val SNI_OPTION_KEY = "sniHostname"
private const val DEFAULT_SNI = "www.cloudflare.com"
private const val MAX_SNI_BYTES = 30
private const val SNI_OCCURRENCES_PER_LIBRARY = 3

// The four MASQUE hostnames appear three times each in .rodata, once per
// connection path. Their lengths are materialized into registers beside the
// string pointers and used as the TLS SNI slice length.
private val ORIGINAL_SNIS = listOf("consumer-masque.cloudflareclient.com", "consumer-masque-proxy.cloudflareclient.com",
    "zt-masque.cloudflareclient.com", "zt-masque-proxy.cloudflareclient.com").map { it.toByteArray(Charsets.US_ASCII) }

private class CodeSite(val offset: Int, val expected: ByteArray, val patch: (Int) -> ByteArray)

private class AbiSpec(val path: String, val sites: List<CodeSite>)

private fun le32(value: Int): ByteArray = byteArrayOf((value and 0xFF).toByte(), ((value ushr 8) and 0xFF).toByte(),
    ((value ushr 16) and 0xFF).toByte(), ((value ushr 24) and 0xFF).toByte())

private fun arm64Movz(offset: Int, register: Int, original: Int): CodeSite {
    fun encode(value: Int) = le32(0x52800000 or (value shl 5) or register)
    return CodeSite(offset, encode(original)) { length -> encode(length) }
}

private fun thumbMovs8(offset: Int, register: Int, original: Int): CodeSite {
    val opcode = (0x20 or register).toByte()
    return CodeSite(offset = offset,
        expected = byteArrayOf(original.toByte(), opcode)) { length -> byteArrayOf(length.toByte(), opcode) }
}

private fun thumbMovw(offset: Int, register: Int, original: Int): CodeSite = CodeSite(
    offset = offset,
    expected = byteArrayOf(0x4F, 0xF0.toByte(), original.toByte(), register.toByte()),
) { length -> byteArrayOf(0x4F, 0xF0.toByte(), length.toByte(), register.toByte()) }

private fun x86MovImm32(offset: Int, original: Int, vararg opcodes: Int): CodeSite {
    val prefix = ByteArray(opcodes.size) { opcodes[it].toByte() }
    return CodeSite(offset, prefix + le32(original)) { length -> prefix + le32(length) }
}

// File offsets inside each 6.38.12 libwarp_mobile.so, verified against the
// original instruction bytes before anything is rewritten.
private val ABI_SPECS = listOf(
    AbiSpec(
        path = "lib/arm64-v8a/libwarp_mobile.so",
        sites = listOf(
            arm64Movz(0xA79704, 13, 30),
            arm64Movz(0xA79770, 9, 36),
            arm64Movz(0xA79774, 10, 42),
            arm64Movz(0xB429E0, 11, 36),
            arm64Movz(0xB429EC, 12, 42),
            arm64Movz(0xB429FC, 9, 30),
            arm64Movz(0xB5AA00, 11, 36),
            arm64Movz(0xB5AA0C, 12, 42),
            arm64Movz(0xB5AA20, 9, 30),
        ),
    ),
    AbiSpec(
        path = "lib/armeabi-v7a/libwarp_mobile.so",
        sites = listOf(
            thumbMovs8(0x587C0E, 7, 36),
            thumbMovw(0x587C38, 3, 30),
            thumbMovs8(0x587C3E, 3, 36),
            thumbMovs8(0x587C42, 7, 42),
            thumbMovs8(0x5A1B2C, 6, 36),
            thumbMovw(0x5A1B56, 3, 30),
            thumbMovs8(0x5A1B5C, 3, 36),
            thumbMovs8(0x5A1B60, 6, 42),
            thumbMovw(0x5E9CBC, 3, 36),
            thumbMovw(0x5E9CD8, 0, 30),
            thumbMovs8(0x5E9CDE, 0, 36),
            thumbMovs8(0x5E9CE2, 3, 42),
        ),
    ),
    AbiSpec(
        path = "lib/x86/libwarp_mobile.so",
        sites = listOf(
            x86MovImm32(0xBE52C5, 36, 0xBA),
            x86MovImm32(0xBE52E4, 42, 0xB8),
            x86MovImm32(0xBE52EC, 30, 0xBF),
            x86MovImm32(0xC9E6E1, 36, 0xBA),
            x86MovImm32(0xC9E71F, 42, 0xB8),
            x86MovImm32(0xC9E727, 30, 0xBB),
            x86MovImm32(0xCBBABE, 36, 0xBA),
            x86MovImm32(0xCBBAF5, 42, 0xB8),
            x86MovImm32(0xCBBAFD, 30, 0xBF),
        ),
    ),
    AbiSpec(
        path = "lib/x86_64/libwarp_mobile.so",
        sites = listOf(
            x86MovImm32(0xADF27A, 42, 0xB8),
            x86MovImm32(0xADF27F, 36, 0xB9),
            x86MovImm32(0xADF2A1, 30, 0xBF),
            x86MovImm32(0xB2F975, 42, 0xB9),
            x86MovImm32(0xB2F97A, 36, 0xBA),
            x86MovImm32(0xB2F995, 30, 0x41, 0xBF),
            x86MovImm32(0xB877F3, 42, 0xB8),
            x86MovImm32(0xB877F8, 36, 0xB9),
            x86MovImm32(0xB87817, 30, 0xBF),
        ),
    ),
)

private fun parseSniHostname(value: String?): String? {
    val host = value?.trim()?.lowercase() ?: return null
    if (host.isEmpty() || host.length > MAX_SNI_BYTES) return null
    val labels = host.split('.')
    if (labels.any { label ->
            label.isEmpty() ||
                label.length > 63 ||
                label.first() == '-' ||
                label.last() == '-' ||
                label.any { ch -> ch !in 'a'..'z' && ch !in '0'..'9' && ch != '-' }
        }
    ) {
        return null
    }
    return host
}

private fun findAll(haystack: ByteArray, needle: ByteArray): List<Int> {
    val result = ArrayList<Int>()
    var index = 0
    while (index <= haystack.size - needle.size) {
        var matched = true
        for (i in needle.indices) {
            if (haystack[index + i] != needle[i]) {
                matched = false
                break
            }
        }
        if (matched) {
            result += index
            index += needle.size
        } else {
            index++
        }
    }
    return result
}

private fun patchWarpLibrary(spec: AbiSpec, original: ByteArray, replacement: ByteArray): ByteArray {
    val slots = ArrayList<Pair<Int, Int>>(ORIGINAL_SNIS.size * SNI_OCCURRENCES_PER_LIBRARY)
    for (sni in ORIGINAL_SNIS) {
        val positions = findAll(original, sni)
        if (positions.size != SNI_OCCURRENCES_PER_LIBRARY) {
            val label = String(sni, Charsets.US_ASCII)
            throw PatchException(
                "$PATCH: ${spec.path} expected $SNI_OCCURRENCES_PER_LIBRARY occurrences of $label " +
                    "but found ${positions.size}; this patch targets 1.1.1.1 6.38.12",
            )
        }
        positions.forEach { slots += it to sni.size }
    }
    slots.sortBy { it.first }
    for (index in 1 until slots.size) {
        val previous = slots[index - 1]
        if (slots[index].first < previous.first + previous.second) {
            throw PatchException("$PATCH: ${spec.path} has overlapping MASQUE SNI slots")
        }
    }

    val patched = original.copyOf()
    for ((offset, slotLength) in slots) {
        replacement.copyInto(patched, destinationOffset = offset)
        patched.fill(0, offset + replacement.size, offset + slotLength)
    }

    for (site in spec.sites) {
        val end = site.offset + site.expected.size
        if (site.offset < 0 || end > patched.size) {
            throw PatchException(
                "$PATCH: ${spec.path} is too short for expected code offset 0x${site.offset.toString(16)}",
            )
        }
        val current = patched.copyOfRange(site.offset, end)
        if (!current.contentEquals(site.expected)) {
            throw PatchException(
                "$PATCH: ${spec.path} does not match 1.1.1.1 6.38.12 at offset " +
                    "0x${site.offset.toString(16)} (found ${current.toHex()}, expected ${site.expected.toHex()})",
            )
        }
        val bytes = site.patch(replacement.size)
        if (bytes.size != site.expected.size) {
            throw PatchException("$PATCH: internal code patch size mismatch at offset 0x${site.offset.toString(16)}")
        }
        bytes.copyInto(patched, site.offset)
    }
    return patched
}

private fun ByteArray.toHex(): String = joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }

private val warpSniUiPatch = patch(
    description = "Adds the Custom SNI settings row and applies the configured MASQUE SNI at startup.",
) {
    compatibleWith(WARP_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val appClass = mutableClassDefBy("Lcom/cloudflare/app/App;")
        val appConstructor = appClass.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("$PATCH: App.<init>() not found")
        val constructorInstructions = appConstructor.implementation?.instructions
            ?: throw PatchException("$PATCH: App.<init>() has no implementation")
        val loadIndex = constructorInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                (instruction as? ReferenceInstruction)?.reference?.toString() ==
                "Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V"
        }
        if (loadIndex < 0) {
            throw PatchException("$PATCH: App.<init>() loadLibrary call not found")
        }
        appConstructor.replaceInstruction(loadIndex, "nop")

        val appOnCreate = appClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("$PATCH: App.onCreate() not found")
        val appInstructions = appOnCreate.implementation?.instructions
            ?: throw PatchException("$PATCH: App.onCreate() has no implementation")
        val superIndex = appInstructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        if (superIndex < 0) {
            throw PatchException("$PATCH: App.onCreate() super call not found")
        }
        appOnCreate.addInstructions(
            superIndex + 1,
            "invoke-static {p0}, Lme/toidicakhia/extension/warp/WarpSniRuntime;->loadLibrary(Landroid/content/Context;)V",
        )

        val settingsClass = mutableClassDefBy("Lcom/cloudflare/app/presentation/settings/SettingsActivity;")
        val settingsOnCreate = settingsClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("$PATCH: SettingsActivity.onCreate(Bundle) not found")
        val settingsInstructions = settingsOnCreate.implementation?.instructions
            ?: throw PatchException("$PATCH: SettingsActivity.onCreate(Bundle) has no implementation")
        val returnIndex = settingsInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) {
            throw PatchException("$PATCH: SettingsActivity.onCreate(Bundle) return not found")
        }
        settingsOnCreate.addInstructions(
            returnIndex,
            "invoke-static {p0}, Lme/toidicakhia/extension/warp/WarpSniSettings;->attach(Landroid/app/Activity;)V",
        )
    }
}

@Suppress("unused")
val bypassSniCensorshipPatch = patch(
    name = PATCH,
    description = "Rewrites the MASQUE TLS SNI hostnames in libwarp_mobile.so to a frontable Cloudflare hostname so WARP can pass SNI filtering, and adds a Custom SNI row in WARP Settings > Advanced to override the hostname at runtime. Pinned gateway certificate checks stay intact.",
    default = true,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    dependsOn(warpSniUiPatch)

    val sniHostname by textOption(
        key = SNI_OPTION_KEY,
        default = DEFAULT_SNI,
        title = "MASQUE SNI hostname",
        description = "Default frontable hostname built into the patched MASQUE TLS SNI (1-$MAX_SNI_BYTES ASCII hostname characters). Default www.cloudflare.com works with Cloudflare's pinned MASQUE gateway certificate; other examples include cdnjs.cloudflare.com, imagedelivery.net, static.cloudflareinsights.com, developers.cloudflare.com or any custom hostname. The same value can be changed at runtime from WARP Settings > Advanced > Custom SNI.",
        fallback = DEFAULT_SNI,
        required = true,
        validator = { parseSniHostname(it) != null },
    )

    execute {
        val hostname = parseSniHostname(sniHostname)
            ?: throw PatchException("$PATCH: invalid SNI hostname; use 1-$MAX_SNI_BYTES ASCII hostname characters")
        val replacement = hostname.toByteArray(Charsets.US_ASCII)
        var patchedAbis = 0
        for (spec in ABI_SPECS) {
            val library = resourceFile(spec.path, copy = true)
            if (!library.exists()) continue
            val original = library.readBytes()
            library.writeBytes(patchWarpLibrary(spec, original, replacement))
            patchedAbis++
        }
        if (patchedAbis == 0) {
            throw PatchException("$PATCH: none of the libwarp_mobile.so ABI libraries were found")
        }
    }
}
