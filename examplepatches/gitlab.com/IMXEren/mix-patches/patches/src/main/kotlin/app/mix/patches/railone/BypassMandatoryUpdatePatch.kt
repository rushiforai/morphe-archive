/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.railone

import app.mix.native.NativeInstruction
import app.mix.native.arm64.Arm64Library
import app.mix.native.arm64.asmPattern
import app.mix.native.dart.dartFrameEntries
import app.mix.native.dart.decoded
import app.mix.native.dart.isIndexedFrameLoad
import app.mix.native.dart.nextDartFrameEntry
import app.mix.patches.railone.shared.Constants.ARM64_LIBAPP_PATH
import app.mix.patches.railone.shared.Constants.COMPATIBILITY_RAILONE
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

@Suppress("unused")
val bypassMandatoryUpdatePatch = patch(
    name = "Bypass mandatory update",
    description = "Skips mandatory updates and ignores certificate pin mismatches. The server may detect the spoofed version and ban your account.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_RAILONE)

    execute {
        val entries = listApkEntries("lib/")
        require(ARM64_LIBAPP_PATH in entries) { "$ARM64_LIBAPP_PATH not found in the APK" }

        val file = resourceFile(ARM64_LIBAPP_PATH)
        val bytes = file.readBytes()
        val library = Arm64Library.parse(bytes, ARM64_LIBAPP_PATH)
        val certOffset = locateCertificateCallback(library)
        val update = locateVersionUpdate(library)

        val versionName = packageMetadata.versionName
        require(versionName.isNotBlank()) { "missing APK versionName" }
        val versionOriginal = versionName.toByteArray()
        val versionOffset = findUniquePattern(bytes, versionOriginal, "app version literal")
        val versionSpoofed = versionName.map { if (it in '0'..'9') '9' else it }.joinToString("").toByteArray()

        CERT_CALLBACK_RETURN_ASM.bytes().copyInto(bytes, destinationOffset = certOffset)
        val returnAddress = library.elf.fileOffsetToVa(update.returnOffset.toLong())!!
        val writeAddress = library.elf.fileOffsetToVa(update.writeOffset.toLong())!!
        asmPattern("b 0x${returnAddress.toString(16)}")
            .bytes(writeAddress)
            .copyInto(bytes, destinationOffset = update.writeOffset)
        versionSpoofed.copyInto(bytes, destinationOffset = versionOffset)
        file.writeBytes(bytes)
    }
}

private val CERT_CALLBACK_RETURN_ASM = asmPattern("""
    add x0, x22, #0x20
    ret x30
""")

internal data class VersionUpdateSite(val writeOffset: Int, val returnOffset: Int)

private fun uniqueOffset(offsets: List<Int>, label: String): Int {
    require(offsets.size == 1) {
        "Expected one $label in $ARM64_LIBAPP_PATH, found ${offsets.size}: " +
            offsets.joinToString { "0x${it.toString(16)}" }
    }
    return offsets.single()
}

private val CERT_CALLBACK_ASM = asmPattern("""
    stp x29, x30, [x15, ?]!
    mov x29, x15
    sub x15, x15, ?
    ldr x0, [x29, ?]
    ldur w?, [x0, ?]
    add x?, x?, x28, lsl #32
    ldr x?, [x26, ?]
    cmp x15, x?
    b.ls ?
    . @*
    ldr x?, [x?, ?]
    cmp w?, w?
    b.eq ?
    cmp w?, w22
    b.eq ?
    . @*
    ldr x?, [x?, ?]
    cmp w?, w?
    b.ne ?
    . @*
    bl
""")

private val VERSION_ENTRY_ASM = asmPattern("""
    stp x29, x30, [x15, ?]!
    mov x29, x15
    sub x15, x15, ?
    stur x22, [x29, ?]
    movz x0, #0x0
    movn
    .
    movn
    . @*
    ldr x?, [x26, ?]
    cmp x15, x?
    b.ls ?
    . @*
    bl
    movn
""")

private val UPDATE_WRITE_ASM = asmPattern("""
    bl
    movn
    .
    tbz w0, #?, ?
""")

private val NO_UPDATE_RETURN_ASM = asmPattern("""
    movn
    .
    str x?, [x15, ?]
    movz x?, #0x0
    ldr x0, [x15, ?]
    . @*
    blr x30
""")

internal fun isNoUpdateReturn(instructions: List<NativeInstruction>, index: Int): Boolean =
    index + 6 <= instructions.size && NO_UPDATE_RETURN_ASM.matches(instructions.subList(index, minOf(index + 16, instructions.size))) &&
        instructions[index + 2].rt == instructions[index + 1].rt &&
        instructions[index + 2].rn == instructions[index + 4].rn &&
        instructions[index + 2].immediateOffset == instructions[index + 4].immediateOffset &&
        isIndexedFrameLoad(instructions[index + 1], instructions[index].rd, instructions[index + 2].rt)

internal fun locateCertificateCallback(library: Arm64Library): Int = uniqueOffset(
    dartFrameEntries(library).filter { CERT_CALLBACK_ASM.matches(decoded(library, it, 40)) },
    "badCertificateCallback",
)

internal fun locateVersionUpdate(library: Arm64Library): VersionUpdateSite {
    val prologues = dartFrameEntries(library)
    val candidates = prologues.filter { VERSION_ENTRY_ASM.matches(decoded(library, it, 80)) }.mapNotNull { entry ->
        val next = nextDartFrameEntry(library, prologues, entry) ?: return@mapNotNull null
        val instructions = library.decodeRange(
            library.elf.fileOffsetToVa(entry.toLong())!!,
            library.elf.fileOffsetToVa(next.toLong())!!,
        )
        val sites = (1 until instructions.size).filter { index ->
            index + 1 < instructions.size && UPDATE_WRITE_ASM.matches(instructions, index - 1) &&
                isIndexedFrameLoad(instructions[index + 1], instructions[index].rd, 0)
        }
        if (sites.size == 1) Triple(entry, instructions, sites.single()) else null
    }
    uniqueOffset(candidates.map { it.first }, "_doForVersionUpdate")
    val (_, instructions, site) = candidates.single()
    val write = instructions[site]
    val returns = instructions.indices.filter { index ->
        index > 0 && isNoUpdateReturn(instructions, index) &&
            instructions[index - 1].mnemonic == "b" &&
            (instructions[index - 1].branchTarget ?: 0) > instructions[index].address
    }
    require(returns.size == 1) { "Expected one no-update return in _doForVersionUpdate, found ${returns.size}" }
    val returnAddress = instructions[returns.single()].address
    val distance = returnAddress - write.address
    require(distance > 0 && distance % 4 == 0L && distance / 4 < (1 shl 25)) {
        "No-update return is out of branch range"
    }
    return VersionUpdateSite(
        library.vaToFileOffset(write.address).toInt(),
        library.vaToFileOffset(returnAddress).toInt(),
    )
}
