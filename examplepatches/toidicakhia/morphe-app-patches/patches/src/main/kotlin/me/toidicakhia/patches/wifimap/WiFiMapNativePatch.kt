package me.toidicakhia.patches.wifimap

import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WIFIMAP_COMPATIBILITY
import java.security.MessageDigest

internal const val WIFIMAP_LIBDEXPROTECTOR_PATH = "lib/arm64-v8a/libdexprotector.so"

private const val LIBDEXPROTECTOR_SHA256_ARM64 =
    "7f1f47cddeb0a894d3c89cb37f6ab0fada5b9e0d815b1881b7684759ea8e0a48"
private const val LIBDEXPROTECTOR_SHA256_X86_64 =
    "476733d6502fb62f30126a69764e608355811f5a131fea8e984a5b34f4bcd26e"
private const val LIBDEXPROTECTOR_SHA256_ARMV7 =
    "37a7c14046ac89d197cba47185acf68df41656f5dee6a81676d54194ca0cfc10"

private const val ELF32_PHDR_OFFSET = 0x34
private const val ELF32_PHDR_SIZE = 32
private const val ELF32_PHDR_COUNT = 9
private const val ARM32_NEW_SEGMENT_OFFSET = 0x70000
private const val ARM32_NEW_SEGMENT_VADDR = 0x70000
private const val ARM32_JNI_ONLOAD_HOOK_SITE = 0x30a
private const val ARM32_JNI_ONLOAD_HOOK_BYTES = 0x26002100L // movs r1,#0; movs r6,#0

private const val ELF64_PHDR_OFFSET = 0x40
private const val ELF64_PHDR_SIZE = 56
private const val ELF64_PHDR_COUNT = 8
private const val PT_LOAD = 1
private const val PT_PHDR = 6
private const val STUB_OFFSET_IN_SEGMENT = 0x200

private const val ARM64_NEW_SEGMENT_OFFSET = 0x80000
private const val ARM64_NEW_SEGMENT_VADDR = 0x80000
private const val ARM64_JNI_ONLOAD_CALL_SITE = 0x488
private const val ARM64_JNI_ONLOAD_CALL_WORD = 0xd63f0100 // blr x8

private const val X64_NEW_SEGMENT_OFFSET = 0x84000
private const val X64_NEW_SEGMENT_VADDR = 0x84000
private const val X64_JNI_ONLOAD_CALL_SITE = 0x566
private const val X64_JNI_ONLOAD_CHECK_BYTES = 0x1d74c08548L // test rax,rax; je +0x1d (5 bytes)

/**
 * ARM64 stub appended as a new executable PT_LOAD segment to libdexprotector.so.
 *
 * JNI_OnLoad() is patched to call this stub instead of branching straight to
 * the unpacked libdp JNI entry (x8). The stub:
 *  - derives the libdp load base from the entry pointer (entry - 0x486b0),
 *  - temporarily makes the libdp text pages containing the patched code
 *    writable (0x24000, 0x40000, 0x48000, 0x6c000 and 0x83000),
 *  - applies the 18-word write table: environment/integrity chain bypasses at
 *    0x48ce8/0x48d24/0x48dec, signer-count and SipHash compare bypasses in the
 *    APK signing-block validator (0x24fc8, 0x25064), native-dispatch selection
 *    (0x4075c), entry self-hash match branches (0x4925c, 0x497d0, 0x49af8),
 *    dex-container image-hash match (0x6c9a4) and class-loader image hash
 *    compare (0x83c5c),
 *  - overwrites the key-derivation result with the original DexProtector master
 *    key (stored in the write table),
 *  - restores the text page protection and jumps to the original libdp entry
 *    with x0/x1 preserved.
 *
 * All offsets, the write table and the master key target WiFi Map 8.6.83.
 */
private val DEX_PROTECTOR_STUB_ARM64: ByteArray = byteArrayOf(
        0xff.toByte(), 0x03.toByte(), 0x01.toByte(), 0xd1.toByte(), 0xe0.toByte(), 0x07.toByte(), 0x01.toByte(), 0xa9.toByte(), 0xfd.toByte(), 0x7b.toByte(), 0x02.toByte(), 0xa9.toByte(), 0xf0.toByte(), 0x03.toByte(), 0x08.toByte(), 0xaa.toByte(),
        0x09.toByte(), 0xd6.toByte(), 0x90.toByte(), 0xd2.toByte(), 0x89.toByte(), 0x00.toByte(), 0xa0.toByte(), 0xf2.toByte(), 0x11.toByte(), 0x02.toByte(), 0x09.toByte(), 0xcb.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x00.toByte(), 0xf9.toByte(),
        0x20.toByte(), 0x22.toByte(), 0x41.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x86.toByte(), 0xd2.toByte(), 0x62.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(),
        0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x20.toByte(), 0x92.toByte(), 0x40.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x84.toByte(), 0xd2.toByte(),
        0x62.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(),
        0x20.toByte(), 0x02.toByte(), 0x41.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x82.toByte(), 0xd2.toByte(), 0x62.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(),
        0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x20.toByte(), 0xb2.toByte(), 0x41.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x82.toByte(), 0xd2.toByte(),
        0x62.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(),
        0x20.toByte(), 0x0e.toByte(), 0x42.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x82.toByte(), 0xd2.toByte(), 0x62.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(),
        0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x4b.toByte(), 0x08.toByte(), 0x00.toByte(), 0x10.toByte(), 0x4c.toByte(), 0x02.toByte(), 0x80.toByte(), 0xd2.toByte(),
        0x6d.toByte(), 0x01.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x6e.toByte(), 0x09.toByte(), 0x40.toByte(), 0xb9.toByte(), 0x2f.toByte(), 0x02.toByte(), 0x0d.toByte(), 0x8b.toByte(), 0xee.toByte(), 0x01.toByte(), 0x00.toByte(), 0xb9.toByte(),
        0x6b.toByte(), 0x41.toByte(), 0x00.toByte(), 0x91.toByte(), 0x8c.toByte(), 0x05.toByte(), 0x00.toByte(), 0xf1.toByte(), 0x41.toByte(), 0xff.toByte(), 0xff.toByte(), 0x54.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(),
        0x20.toByte(), 0xba.toByte(), 0x42.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x82.toByte(), 0xd2.toByte(), 0x62.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(),
        0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0x6b.toByte(), 0x05.toByte(), 0x00.toByte(), 0x10.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x2c.toByte(), 0xba.toByte(), 0x42.toByte(), 0x91.toByte(),
        0x8c.toByte(), 0x61.toByte(), 0x08.toByte(), 0x91.toByte(), 0x69.toByte(), 0x29.toByte(), 0x40.toByte(), 0xa9.toByte(), 0x89.toByte(), 0x29.toByte(), 0x00.toByte(), 0xa9.toByte(), 0x69.toByte(), 0x29.toByte(), 0x41.toByte(), 0xa9.toByte(),
        0x89.toByte(), 0x29.toByte(), 0x01.toByte(), 0xa9.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x20.toByte(), 0x22.toByte(), 0x41.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x86.toByte(), 0xd2.toByte(),
        0xa2.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(),
        0x20.toByte(), 0x92.toByte(), 0x40.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x84.toByte(), 0xd2.toByte(), 0xa2.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(),
        0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x20.toByte(), 0x02.toByte(), 0x41.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x82.toByte(), 0xd2.toByte(),
        0xa2.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(),
        0x20.toByte(), 0xb2.toByte(), 0x41.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x82.toByte(), 0xd2.toByte(), 0xa2.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(),
        0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xf1.toByte(), 0x03.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x20.toByte(), 0x0e.toByte(), 0x42.toByte(), 0x91.toByte(), 0x01.toByte(), 0x00.toByte(), 0x82.toByte(), 0xd2.toByte(),
        0xa2.toByte(), 0x00.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x48.toByte(), 0x1c.toByte(), 0x80.toByte(), 0xd2.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0xd4.toByte(), 0xe0.toByte(), 0x07.toByte(), 0x41.toByte(), 0xa9.toByte(),
        0xfd.toByte(), 0x7b.toByte(), 0x42.toByte(), 0xa9.toByte(), 0xff.toByte(), 0x03.toByte(), 0x01.toByte(), 0x91.toByte(), 0x00.toByte(), 0x02.toByte(), 0x1f.toByte(), 0xd6.toByte(), 0x1f.toByte(), 0x20.toByte(), 0x03.toByte(), 0xd5.toByte(),
        0xb7.toByte(), 0x90.toByte(), 0x5b.toByte(), 0xff.toByte(), 0xb2.toByte(), 0x78.toByte(), 0xf0.toByte(), 0x82.toByte(), 0x91.toByte(), 0xca.toByte(), 0x10.toByte(), 0x12.toByte(), 0xa9.toByte(), 0x80.toByte(), 0x25.toByte(), 0xc5.toByte(),
        0x76.toByte(), 0x3b.toByte(), 0xd0.toByte(), 0x08.toByte(), 0x9f.toByte(), 0xc4.toByte(), 0x43.toByte(), 0x3d.toByte(), 0xa7.toByte(), 0x9d.toByte(), 0x54.toByte(), 0xbd.toByte(), 0x23.toByte(), 0x9c.toByte(), 0xfe.toByte(), 0xc5.toByte(),
        0xe8.toByte(), 0x8c.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x80.toByte(), 0x52.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x24.toByte(), 0x8d.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xe8.toByte(), 0x03.toByte(), 0x1f.toByte(), 0x2a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xec.toByte(), 0x8d.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x6d.toByte(), 0x00.toByte(), 0x00.toByte(), 0x14.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x78.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x08.toByte(), 0x7d.toByte(), 0x32.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x7c.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xe0.toByte(), 0xe3.toByte(), 0x02.toByte(), 0x91.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x80.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x09.toByte(), 0x29.toByte(), 0x40.toByte(), 0xa9.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x84.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x09.toByte(), 0x28.toByte(), 0x00.toByte(), 0xa9.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x88.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x09.toByte(), 0x29.toByte(), 0x41.toByte(), 0xa9.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x8c.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x09.toByte(), 0x28.toByte(), 0x01.toByte(), 0xa9.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x90.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x1f.toByte(), 0x00.toByte(), 0x00.toByte(), 0x14.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xc8.toByte(), 0x4f.toByte(), 0x02.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x03.toByte(), 0x00.toByte(), 0x00.toByte(), 0x14.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x64.toByte(), 0x50.toByte(), 0x02.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x1f.toByte(), 0x20.toByte(), 0x03.toByte(), 0xd5.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x5c.toByte(), 0x07.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x14.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xf8.toByte(), 0x9a.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x07.toByte(), 0x00.toByte(), 0x00.toByte(), 0x14.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x5c.toByte(), 0x92.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x07.toByte(), 0x00.toByte(), 0x00.toByte(), 0x14.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xd0.toByte(), 0x97.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x09.toByte(), 0x00.toByte(), 0x00.toByte(), 0x14.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xa4.toByte(), 0xc9.toByte(), 0x06.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xee.toByte(), 0x03.toByte(), 0x09.toByte(), 0xaa.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x5c.toByte(), 0x3c.toByte(), 0x08.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x1f.toByte(), 0x20.toByte(), 0x03.toByte(), 0xd5.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte()
    )

/**
 * x86_64 stub appended as a new executable PT_LOAD segment to libdexprotector.so.
 *
 * The outer JNI_OnLoad() is patched to call this stub with rax holding the
 * DexProtector hidden entry pointer (libdp base + 0x71dd0). The stub:
 *  - derives the libdp base from rax (entry - 0x71dd0),
 *  - mprotects and patches the libdp image pages:
 *    - 0x726f4: redirects the tag-KDF call through a helper that first copies
 *      the original master key (b7905bff...fec5) into the KDF input buffer, so
 *      the tag is computed from the original key instead of the repack-dependent
 *      one,
 *    - 0x72332 / 0x72697 / 0x7300c: self-hash `je` turned into unconditional
 *      `jmp` (matching-hash path),
 *    - 0x72d5b..0x72d60: self-hash mismatch handler skipped,
 *    - 0x90942 / 0x905c6: inside the 0x8fe30 APK signature validator, SipHash
 *      mismatch branch noped and signer-count `ja` turned into `jmp`,
 *    - 0x53ba8: selects the real DexProtector native dispatcher (0x54110)
 *      instead of the poison JNI pointer installed on integrity mismatch,
 *    - 0x94b89..0x94bd2: forces the dex-container integrity loop to match,
 *    - 0xa50dd: forces the libdp image hash branch so the JNI/class setup at
 *      0x65430 runs,
 *  - restores the page protections and returns to JNI_OnLoad with rax = entry.
 *
 * All offsets and the master key target WiFi Map 8.6.83 x86_64 (verified on an
 * x86_64 Android 16 emulator; the stock app launches to MainActivity).
 */
private val DEX_PROTECTOR_STUB_X86_64: ByteArray = byteArrayOf(
        0x50.toByte(), 0x51.toByte(), 0x52.toByte(), 0x56.toByte(), 0x57.toByte(), 0x41.toByte(), 0x50.toByte(), 0x41.toByte(), 0x51.toByte(), 0x41.toByte(), 0x52.toByte(), 0x41.toByte(), 0x53.toByte(), 0x53.toByte(), 0x55.toByte(), 0x41.toByte(),
        0x54.toByte(), 0x41.toByte(), 0x55.toByte(), 0x41.toByte(), 0x56.toByte(), 0x41.toByte(), 0x57.toByte(), 0x48.toByte(), 0x89.toByte(), 0xc3.toByte(), 0x49.toByte(), 0x89.toByte(), 0xc4.toByte(), 0x48.toByte(), 0xc7.toByte(), 0xc0.toByte(),
        0xd0.toByte(), 0x1d.toByte(), 0x07.toByte(), 0x00.toByte(), 0x49.toByte(), 0x29.toByte(), 0xc4.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x20.toByte(), 0x07.toByte(), 0x00.toByte(), 0xbe.toByte(),
        0x00.toByte(), 0x20.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x03.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(),
        0x48.toByte(), 0x8d.toByte(), 0x05.toByte(), 0x1f.toByte(), 0x02.toByte(), 0x00.toByte(), 0x00.toByte(), 0x49.toByte(), 0x8d.toByte(), 0x8c.toByte(), 0x24.toByte(), 0xf9.toByte(), 0x26.toByte(), 0x07.toByte(), 0x00.toByte(), 0x48.toByte(),
        0x29.toByte(), 0xc8.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xf4.toByte(), 0x26.toByte(), 0x07.toByte(), 0x00.toByte(), 0xe8.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0xf5.toByte(),
        0x26.toByte(), 0x07.toByte(), 0x00.toByte(), 0x89.toByte(), 0x07.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x32.toByte(), 0x23.toByte(), 0x07.toByte(), 0x00.toByte(), 0xeb.toByte(), 0x41.toByte(), 0xc6.toByte(),
        0x84.toByte(), 0x24.toByte(), 0x97.toByte(), 0x26.toByte(), 0x07.toByte(), 0x00.toByte(), 0xeb.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x0c.toByte(), 0x30.toByte(), 0x07.toByte(), 0x00.toByte(), 0xeb.toByte(),
        0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x5b.toByte(), 0x2d.toByte(), 0x07.toByte(), 0x00.toByte(), 0xe9.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x5c.toByte(), 0x2d.toByte(), 0x07.toByte(),
        0x00.toByte(), 0xe5.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x5d.toByte(), 0x2d.toByte(), 0x07.toByte(), 0x00.toByte(), 0xf5.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x5e.toByte(),
        0x2d.toByte(), 0x07.toByte(), 0x00.toByte(), 0xff.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x5f.toByte(), 0x2d.toByte(), 0x07.toByte(), 0x00.toByte(), 0xff.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(),
        0x24.toByte(), 0x60.toByte(), 0x2d.toByte(), 0x07.toByte(), 0x00.toByte(), 0x90.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x00.toByte(), 0x09.toByte(), 0x00.toByte(), 0xbe.toByte(), 0x00.toByte(),
        0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x03.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(), 0x41.toByte(),
        0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x42.toByte(), 0x09.toByte(), 0x09.toByte(), 0x00.toByte(), 0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x43.toByte(), 0x09.toByte(), 0x09.toByte(), 0x00.toByte(),
        0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xc6.toByte(), 0x05.toByte(), 0x09.toByte(), 0x00.toByte(), 0xeb.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x09.toByte(), 0x00.toByte(), 0xbe.toByte(), 0x00.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x05.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x00.toByte(), 0x0f.toByte(), 0x05.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x20.toByte(), 0x07.toByte(), 0x00.toByte(), 0xbe.toByte(), 0x00.toByte(), 0x20.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xba.toByte(), 0x05.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(),
        0x00.toByte(), 0x30.toByte(), 0x05.toByte(), 0x00.toByte(), 0xbe.toByte(), 0x00.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x03.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(),
        0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xa8.toByte(), 0x3b.toByte(), 0x05.toByte(), 0x00.toByte(), 0xeb.toByte(), 0x49.toByte(), 0x8d.toByte(),
        0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x30.toByte(), 0x05.toByte(), 0x00.toByte(), 0xbe.toByte(), 0x00.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x05.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x40.toByte(), 0x09.toByte(), 0x00.toByte(), 0xbe.toByte(),
        0x00.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x03.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(),
        0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x89.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0xb0.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x8a.toByte(), 0x4b.toByte(), 0x09.toByte(),
        0x00.toByte(), 0x01.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0x8b.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xbf.toByte(),
        0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0xc6.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xc0.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0x45.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(),
        0x24.toByte(), 0xc1.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0xc0.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xc2.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0x00.toByte(), 0x41.toByte(),
        0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xc3.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0xb0.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xc4.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(),
        0x01.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xc5.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xcf.toByte(), 0x4b.toByte(),
        0x09.toByte(), 0x00.toByte(), 0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xd0.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(),
        0xd1.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xd2.toByte(), 0x4b.toByte(), 0x09.toByte(), 0x00.toByte(), 0x90.toByte(), 0x49.toByte(), 0x8d.toByte(),
        0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x40.toByte(), 0x09.toByte(), 0x00.toByte(), 0xbe.toByte(), 0x00.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x05.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x50.toByte(), 0x0a.toByte(), 0x00.toByte(), 0xbe.toByte(),
        0x00.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(), 0x03.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(),
        0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xdd.toByte(), 0x50.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x90.toByte(), 0x41.toByte(), 0xc6.toByte(), 0x84.toByte(), 0x24.toByte(), 0xde.toByte(), 0x50.toByte(), 0x0a.toByte(),
        0x00.toByte(), 0x90.toByte(), 0x49.toByte(), 0x8d.toByte(), 0xbc.toByte(), 0x24.toByte(), 0x00.toByte(), 0x50.toByte(), 0x0a.toByte(), 0x00.toByte(), 0xbe.toByte(), 0x00.toByte(), 0x10.toByte(), 0x00.toByte(), 0x00.toByte(), 0xba.toByte(),
        0x05.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb8.toByte(), 0x0a.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0x05.toByte(), 0x48.toByte(), 0x89.toByte(), 0xd8.toByte(), 0x41.toByte(), 0x5f.toByte(),
        0x41.toByte(), 0x5e.toByte(), 0x41.toByte(), 0x5d.toByte(), 0x41.toByte(), 0x5c.toByte(), 0x5d.toByte(), 0x5b.toByte(), 0x41.toByte(), 0x5b.toByte(), 0x41.toByte(), 0x5a.toByte(), 0x41.toByte(), 0x59.toByte(), 0x41.toByte(), 0x58.toByte(),
        0x5f.toByte(), 0x5e.toByte(), 0x5a.toByte(), 0x59.toByte(), 0x58.toByte(), 0xc3.toByte(), 0x4c.toByte(), 0x8b.toByte(), 0x14.toByte(), 0x24.toByte(), 0x49.toByte(), 0x81.toByte(), 0xea.toByte(), 0xf9.toByte(), 0x26.toByte(), 0x07.toByte(),
        0x00.toByte(), 0x56.toByte(), 0x52.toByte(), 0x51.toByte(), 0x41.toByte(), 0x50.toByte(), 0x48.toByte(), 0x83.toByte(), 0xec.toByte(), 0x08.toByte(), 0x48.toByte(), 0x8d.toByte(), 0x35.toByte(), 0x47.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x00.toByte(), 0x48.toByte(), 0x89.toByte(), 0xfa.toByte(), 0xb9.toByte(), 0x20.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0f.toByte(), 0xb6.toByte(), 0x06.toByte(), 0x88.toByte(), 0x02.toByte(), 0x48.toByte(), 0xff.toByte(),
        0xc6.toByte(), 0x48.toByte(), 0xff.toByte(), 0xc2.toByte(), 0xff.toByte(), 0xc9.toByte(), 0x75.toByte(), 0xf1.toByte(), 0x4c.toByte(), 0x8b.toByte(), 0x44.toByte(), 0x24.toByte(), 0x08.toByte(), 0x48.toByte(), 0x8b.toByte(), 0x4c.toByte(),
        0x24.toByte(), 0x10.toByte(), 0x48.toByte(), 0x8b.toByte(), 0x54.toByte(), 0x24.toByte(), 0x18.toByte(), 0x48.toByte(), 0x8b.toByte(), 0x74.toByte(), 0x24.toByte(), 0x20.toByte(), 0x48.toByte(), 0xc7.toByte(), 0xc0.toByte(), 0x00.toByte(),
        0x72.toByte(), 0x06.toByte(), 0x00.toByte(), 0x4c.toByte(), 0x01.toByte(), 0xd0.toByte(), 0xff.toByte(), 0xd0.toByte(), 0x48.toByte(), 0x83.toByte(), 0xc4.toByte(), 0x08.toByte(), 0x41.toByte(), 0x58.toByte(), 0x59.toByte(), 0x5a.toByte(),
        0x5e.toByte(), 0xc3.toByte(), 0x66.toByte(), 0x0f.toByte(), 0x1f.toByte(), 0x44.toByte(), 0x00.toByte(), 0x00.toByte(), 0xb7.toByte(), 0x90.toByte(), 0x5b.toByte(), 0xff.toByte(), 0xb2.toByte(), 0x78.toByte(), 0xf0.toByte(), 0x82.toByte(),
        0x91.toByte(), 0xca.toByte(), 0x10.toByte(), 0x12.toByte(), 0xa9.toByte(), 0x80.toByte(), 0x25.toByte(), 0xc5.toByte(), 0x76.toByte(), 0x3b.toByte(), 0xd0.toByte(), 0x08.toByte(), 0x9f.toByte(), 0xc4.toByte(), 0x43.toByte(), 0x3d.toByte(),
        0xa7.toByte(), 0x9d.toByte(), 0x54.toByte(), 0xbd.toByte(), 0x23.toByte(), 0x9c.toByte(), 0xfe.toByte(), 0xc5.toByte()
    )

/**
 * armeabi-v7a (Thumb-2) stub appended as a new executable PT_LOAD segment to
 * libdexprotector.so.
 *
 * JNI_OnLoad is patched to call this stub right after the unpacked libdp entry
 * pointer has been loaded into r2. The stub:
 *  - derives the libdp base from the entry pointer (r2 & ~1 - 0x3cec8),
 *  - mprotects the libdp pages holding the patched and generated code
 *    (0x1c000, 0x24000, 0x3d000, 0x3e000, 0x51000 and 0x72000),
 *  - neutralises two integrity-check mismatch branches (0x3d512, 0x3d944),
 *  - bypasses the APK signing-block validator (0x1c710 signer-count check,
 *    0x1c784 SipHash compare),
 *  - forces the dex-container image-hash checks to match (0x246b0 and 0x246e4),
 *  - forces the class-loader image-hash compare to match (0x51d8a bne -> nop),
 *  - skips the entry self-hash mismatch responses (0x3e048 7-call response,
 *    0x3e3f8 zero-mix poison),
 *  - forces the native-dispatch selection to the real dispatcher (0x720dc
 *    cbz -> b, avoiding the poison JNI CallStaticObjectMethod pointer),
 *  - writes a 100-byte Thumb block at libdp+0x3d95a (replacing the tag check)
 *    that stores the original DexProtector master key into the stack context
 *    ([sp,#176]) and branches to the post-check code at libdp+0x3d9ca,
 *  - restores the page protection and returns to JNI_OnLoad with r1=r6=0.
 *
 * All offsets and the master key target WiFi Map 8.6.83 armeabi-v7a.
 */
private val DEX_PROTECTOR_STUB_ARMV7: ByteArray = byteArrayOf(
        0xbf.toByte(), 0xb5.toByte(), 0x22.toByte(), 0xf0.toByte(), 0x01.toByte(), 0x04.toByte(), 0x4c.toByte(), 0xf6.toByte(), 0xc8.toByte(), 0x65.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x05.toByte(), 0x64.toByte(), 0x1b.toByte(),
        0x4d.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(),
        0x07.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x4d.toByte(), 0xf2.toByte(), 0x12.toByte(), 0x51.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(),
        0x01.toByte(), 0x00.toByte(), 0x42.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0x05.toByte(), 0x80.toByte(), 0x4d.toByte(), 0xf6.toByte(), 0x44.toByte(), 0x11.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x01.toByte(),
        0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x05.toByte(), 0x80.toByte(), 0x4c.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x01.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(),
        0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x07.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x4c.toByte(), 0xf2.toByte(), 0x10.toByte(), 0x71.toByte(),
        0xc0.toByte(), 0xf2.toByte(), 0x01.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x4e.toByte(), 0xf2.toByte(), 0x02.toByte(), 0x05.toByte(), 0x05.toByte(), 0x80.toByte(), 0x4c.toByte(), 0xf2.toByte(),
        0x84.toByte(), 0x71.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x01.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf2.toByte(), 0xaf.toByte(), 0x35.toByte(), 0x05.toByte(), 0x80.toByte(),
        0x48.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0x45.toByte(), 0x80.toByte(), 0x4c.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x01.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(),
        0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x05.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x44.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(),
        0xc0.toByte(), 0xf2.toByte(), 0x02.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x07.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(),
        0x00.toByte(), 0xdf.toByte(), 0x44.toByte(), 0xf2.toByte(), 0xb0.toByte(), 0x61.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x02.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x42.toByte(), 0xf2.toByte(),
        0x20.toByte(), 0x45.toByte(), 0xcb.toByte(), 0xf6.toByte(), 0x00.toByte(), 0x75.toByte(), 0x05.toByte(), 0x60.toByte(), 0x44.toByte(), 0xf2.toByte(), 0xe4.toByte(), 0x61.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x02.toByte(), 0x01.toByte(),
        0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x42.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x55.toByte(), 0xcb.toByte(), 0xf6.toByte(), 0x00.toByte(), 0x75.toByte(), 0x05.toByte(), 0x60.toByte(), 0x44.toByte(), 0xf2.toByte(),
        0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x02.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x05.toByte(), 0x22.toByte(),
        0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x41.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x05.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(),
        0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x07.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x41.toByte(), 0xf6.toByte(), 0x8a.toByte(), 0x51.toByte(), 0xc0.toByte(), 0xf2.toByte(),
        0x05.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x4b.toByte(), 0xf6.toByte(), 0x00.toByte(), 0x75.toByte(), 0xc4.toByte(), 0xf6.toByte(), 0x3b.toByte(), 0x05.toByte(), 0x05.toByte(), 0x60.toByte(),
        0x41.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x05.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(),
        0x05.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x4e.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(),
        0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x07.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x4e.toByte(), 0xf2.toByte(), 0x48.toByte(), 0x01.toByte(),
        0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x4e.toByte(), 0xf2.toByte(), 0x0d.toByte(), 0x05.toByte(), 0x05.toByte(), 0x80.toByte(), 0x4e.toByte(), 0xf2.toByte(),
        0xf8.toByte(), 0x31.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x4e.toByte(), 0xf2.toByte(), 0x08.toByte(), 0x05.toByte(), 0x05.toByte(), 0x80.toByte(),
        0x4e.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(),
        0x05.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x42.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x07.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(),
        0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x07.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x42.toByte(), 0xf2.toByte(), 0xdc.toByte(), 0x01.toByte(),
        0xc0.toByte(), 0xf2.toByte(), 0x07.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(), 0x4e.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x05.toByte(), 0x05.toByte(), 0x80.toByte(), 0x42.toByte(), 0xf2.toByte(),
        0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x07.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(), 0x05.toByte(), 0x22.toByte(),
        0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0x4d.toByte(), 0xf6.toByte(), 0x5a.toByte(), 0x11.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x01.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x01.toByte(), 0x00.toByte(),
        0x0b.toByte(), 0xa2.toByte(), 0x19.toByte(), 0x23.toByte(), 0x52.toByte(), 0xf8.toByte(), 0x04.toByte(), 0x1b.toByte(), 0x40.toByte(), 0xf8.toByte(), 0x04.toByte(), 0x1b.toByte(), 0x01.toByte(), 0x3b.toByte(), 0xf9.toByte(), 0xd1.toByte(),
        0x4d.toByte(), 0xf2.toByte(), 0x00.toByte(), 0x05.toByte(), 0xc0.toByte(), 0xf2.toByte(), 0x03.toByte(), 0x05.toByte(), 0x04.toByte(), 0xeb.toByte(), 0x05.toByte(), 0x00.toByte(), 0x4f.toByte(), 0xf4.toByte(), 0x80.toByte(), 0x51.toByte(),
        0x05.toByte(), 0x22.toByte(), 0x7d.toByte(), 0x27.toByte(), 0x00.toByte(), 0xdf.toByte(), 0xbf.toByte(), 0xbc.toByte(), 0x00.toByte(), 0x21.toByte(), 0x00.toByte(), 0x26.toByte(), 0x00.toByte(), 0xbd.toByte(), 0x00.toByte(), 0xbf.toByte(),
        0x49.toByte(), 0xf2.toByte(), 0xb7.toByte(), 0x00.toByte(), 0xcf.toByte(), 0xf6.toByte(), 0x5b.toByte(), 0x70.toByte(), 0xcd.toByte(), 0xf8.toByte(), 0xb0.toByte(), 0x00.toByte(), 0x47.toByte(), 0xf6.toByte(), 0xb2.toByte(), 0x00.toByte(),
        0xc8.toByte(), 0xf2.toByte(), 0xf0.toByte(), 0x20.toByte(), 0xcd.toByte(), 0xf8.toByte(), 0xb4.toByte(), 0x00.toByte(), 0x4c.toByte(), 0xf6.toByte(), 0x91.toByte(), 0x20.toByte(), 0xc1.toByte(), 0xf2.toByte(), 0x10.toByte(), 0x20.toByte(),
        0xcd.toByte(), 0xf8.toByte(), 0xb8.toByte(), 0x00.toByte(), 0x48.toByte(), 0xf2.toByte(), 0xa9.toByte(), 0x00.toByte(), 0xcc.toByte(), 0xf2.toByte(), 0x25.toByte(), 0x50.toByte(), 0xcd.toByte(), 0xf8.toByte(), 0xbc.toByte(), 0x00.toByte(),
        0x43.toByte(), 0xf6.toByte(), 0x76.toByte(), 0x30.toByte(), 0xc0.toByte(), 0xf6.toByte(), 0xd0.toByte(), 0x00.toByte(), 0xcd.toByte(), 0xf8.toByte(), 0xc0.toByte(), 0x00.toByte(), 0x4c.toByte(), 0xf2.toByte(), 0x9f.toByte(), 0x40.toByte(),
        0xc3.toByte(), 0xf6.toByte(), 0x43.toByte(), 0x50.toByte(), 0xcd.toByte(), 0xf8.toByte(), 0xc4.toByte(), 0x00.toByte(), 0x49.toByte(), 0xf6.toByte(), 0xa7.toByte(), 0x50.toByte(), 0xcb.toByte(), 0xf6.toByte(), 0x54.toByte(), 0x50.toByte(),
        0xcd.toByte(), 0xf8.toByte(), 0xc8.toByte(), 0x00.toByte(), 0x49.toByte(), 0xf6.toByte(), 0x23.toByte(), 0x40.toByte(), 0xcc.toByte(), 0xf2.toByte(), 0xfe.toByte(), 0x50.toByte(), 0xcd.toByte(), 0xf8.toByte(), 0xcc.toByte(), 0x00.toByte(),
        0x00.toByte(), 0xf0.toByte(), 0x06.toByte(), 0xb8.toByte()
    )

internal data class Elf64PatchSpec(
    val newSegmentOffset: Int,
    val newSegmentVaddr: Int,
    val jniOnLoadCallSite: Int,
    val expectedCallBytes: Long,
    val callByteCount: Int,
    val buildCallBytes: (stubVaddr: Int, site: Int) -> ByteArray,
)

internal val ARM64_SPEC = Elf64PatchSpec(
    newSegmentOffset = ARM64_NEW_SEGMENT_OFFSET,
    newSegmentVaddr = ARM64_NEW_SEGMENT_VADDR,
    jniOnLoadCallSite = ARM64_JNI_ONLOAD_CALL_SITE,
    expectedCallBytes = ARM64_JNI_ONLOAD_CALL_WORD.toLong(),
    callByteCount = 4,
    buildCallBytes = { stubVaddr, site ->
        val delta = stubVaddr - site
        if (delta % 4 != 0 || delta / 4 !in -(1 shl 25) until (1 shl 25)) {
            throw PatchException("DexProtector stub branch out of range.")
        }
        putU32LeArray(0x94000000L or ((delta / 4).toLong() and 0x03ffffffL))
    },
)

internal val X64_SPEC = Elf64PatchSpec(
    newSegmentOffset = X64_NEW_SEGMENT_OFFSET,
    newSegmentVaddr = X64_NEW_SEGMENT_VADDR,
    jniOnLoadCallSite = X64_JNI_ONLOAD_CALL_SITE,
    expectedCallBytes = X64_JNI_ONLOAD_CHECK_BYTES,
    callByteCount = 5,
    buildCallBytes = { stubVaddr, site ->
        val delta = stubVaddr - (site + 5)
        if (delta !in Int.MIN_VALUE until Int.MAX_VALUE) {
            throw PatchException("DexProtector stub branch out of range.")
        }
        byteArrayOf(
            0xe8.toByte(),
            (delta and 0xff).toByte(),
            ((delta shr 8) and 0xff).toByte(),
            ((delta shr 16) and 0xff).toByte(),
            ((delta shr 24) and 0xff).toByte(),
        )
    },
)

private fun sha256Hex(data: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

internal fun patchWiFiMapDexProtector(original: ByteArray, abi: String): ByteArray {
    return when (abi) {
        "arm64-v8a" -> {
            verifySha(original, LIBDEXPROTECTOR_SHA256_ARM64, abi)
            patchWiFiMapDexProtectorElf(original, DEX_PROTECTOR_STUB_ARM64, ARM64_SPEC)
        }
        "x86_64" -> {
            verifySha(original, LIBDEXPROTECTOR_SHA256_X86_64, abi)
            patchWiFiMapDexProtectorElf(original, DEX_PROTECTOR_STUB_X86_64, X64_SPEC)
        }
        "armeabi-v7a" -> {
            verifySha(original, LIBDEXPROTECTOR_SHA256_ARMV7, abi)
            patchWiFiMapDexProtectorElf32(original, DEX_PROTECTOR_STUB_ARMV7)
        }
        else -> throw PatchException("Unsupported DexProtector ABI: $abi")
    }
}

private fun verifySha(original: ByteArray, expected: String, abi: String) {
    val actualSha = sha256Hex(original)
    if (actualSha != expected) {
        throw PatchException(
            "Unexpected libdexprotector.so ($abi) SHA-256 ($actualSha); this patch targets WiFi Map 8.6.83.",
        )
    }
}

/**
 * Rewrites a DexProtector libdexprotector.so (ELF64) so its runtime engine
 * (libdp) accepts a re-signed/repacked APK:
 *
 *  - adds a ninth PT_LOAD segment holding a relocated copy of the program
 *    headers and the stub (the original program-header table has no free slot),
 *  - points e_phoff/e_phnum and PT_PHDR at the new table,
 *  - patches JNI_OnLoad to call the ABI-specific stub.
 */
internal fun patchWiFiMapDexProtectorElf(
    original: ByteArray,
    stub: ByteArray,
    spec: Elf64PatchSpec = ARM64_SPEC,
): ByteArray {
    if (original.size < ELF64_PHDR_OFFSET + ELF64_PHDR_COUNT * ELF64_PHDR_SIZE) {
        throw PatchException("libdexprotector.so is too small to contain ELF program headers.")
    }
    val phdrCount = original.getU16Le(56)
    if (phdrCount != ELF64_PHDR_COUNT) {
        throw PatchException("Unexpected libdexprotector.so program header count: $phdrCount.")
    }
    val phdrOffset = original.getU64Le(32).toInt()
    if (phdrOffset != ELF64_PHDR_OFFSET) {
        throw PatchException("Unexpected libdexprotector.so program header offset: $phdrOffset.")
    }
    var actualCall = 0L
    for (i in 0 until spec.callByteCount) {
        actualCall = actualCall or ((original[spec.jniOnLoadCallSite + i].toLong() and 0xff) shl (8 * i))
    }
    if (actualCall != spec.expectedCallBytes) {
        throw PatchException(
            "Unexpected JNI_OnLoad bytes at 0x${spec.jniOnLoadCallSite.toString(16)} in libdexprotector.so.",
        )
    }
    if (original.getU32Le(ELF64_PHDR_OFFSET) != PT_PHDR.toLong()) {
        throw PatchException("First libdexprotector.so program header is not PT_PHDR.")
    }
    if (original.size > spec.newSegmentOffset) {
        throw PatchException("libdexprotector.so is larger than the reserved stub segment offset.")
    }
    if (stub.isEmpty()) throw PatchException("Empty DexProtector stub.")

    val out = ByteArray(spec.newSegmentOffset + STUB_OFFSET_IN_SEGMENT + stub.size)
    System.arraycopy(original, 0, out, 0, original.size)

    // Copy the existing 8 program headers into the new segment and update PT_PHDR
    // to point at the relocated table (inside the new PT_LOAD so CheckPhdr passes).
    val table = ByteArray((ELF64_PHDR_COUNT + 1) * ELF64_PHDR_SIZE)
    System.arraycopy(original, ELF64_PHDR_OFFSET, table, 0, ELF64_PHDR_COUNT * ELF64_PHDR_SIZE)
    val phdrTableSize = (ELF64_PHDR_COUNT + 1).toLong() * ELF64_PHDR_SIZE
    table.putU64Le(8, spec.newSegmentOffset.toLong())      // p_offset
    table.putU64Le(16, spec.newSegmentVaddr.toLong())      // p_vaddr
    table.putU64Le(24, spec.newSegmentVaddr.toLong())      // p_paddr
    table.putU64Le(32, phdrTableSize)                      // p_filesz
    table.putU64Le(40, phdrTableSize)                      // p_memsz
    table.putU64Le(48, 8L)                                 // p_align

    // New PT_LOAD: R|X, file offset/vaddr aligned to 0x4000.
    val newPhdr = ELF64_PHDR_COUNT * ELF64_PHDR_SIZE
    val segmentSize = (STUB_OFFSET_IN_SEGMENT + stub.size).toLong()
    table.putU32Le(newPhdr, PT_LOAD.toLong())
    table.putU32Le(newPhdr + 4, 5L)                        // PF_R | PF_X
    table.putU64Le(newPhdr + 8, spec.newSegmentOffset.toLong())
    table.putU64Le(newPhdr + 16, spec.newSegmentVaddr.toLong())
    table.putU64Le(newPhdr + 24, spec.newSegmentVaddr.toLong())
    table.putU64Le(newPhdr + 32, segmentSize)
    table.putU64Le(newPhdr + 40, segmentSize)
    table.putU64Le(newPhdr + 48, 0x4000L)

    System.arraycopy(table, 0, out, spec.newSegmentOffset, table.size)
    System.arraycopy(stub, 0, out, spec.newSegmentOffset + STUB_OFFSET_IN_SEGMENT, stub.size)

    out.putU64Le(32, spec.newSegmentOffset.toLong())       // e_phoff
    out.putU16Le(56, (ELF64_PHDR_COUNT + 1).toLong())      // e_phnum

    val stubVaddr = spec.newSegmentVaddr + STUB_OFFSET_IN_SEGMENT
    val callBytes = spec.buildCallBytes(stubVaddr, spec.jniOnLoadCallSite)
    if (callBytes.size != spec.callByteCount) throw PatchException("Unexpected hook byte count.")
    System.arraycopy(callBytes, 0, out, spec.jniOnLoadCallSite, callBytes.size)
    return out
}


/**
 * Rewrites a DexProtector libdexprotector.so (ELF32 ARM) so its runtime engine
 * (libdp) accepts a re-signed/repacked APK:
 *
 *  - adds a tenth PT_LOAD segment holding a relocated copy of the program
 *    headers and the Thumb stub (the original program-header table has no free
 *    slot),
 *  - points e_phoff/e_phnum and PT_PHDR at the new table,
 *  - turns the two `movs` instructions before `blx r2` in JNI_OnLoad into a
 *    Thumb `bl stub`.
 */
internal fun patchWiFiMapDexProtectorElf32(
    original: ByteArray,
    stub: ByteArray = DEX_PROTECTOR_STUB_ARMV7,
): ByteArray {
    if (original.size < ELF32_PHDR_OFFSET + ELF32_PHDR_COUNT * ELF32_PHDR_SIZE) {
        throw PatchException("libdexprotector.so is too small to contain ELF32 program headers.")
    }
    if (original[0] != 0x7f.toByte() || original[1] != 'E'.code.toByte() ||
        original[2] != 'L'.code.toByte() || original[3] != 'F'.code.toByte() ||
        original[4].toInt() != 1 || original[5].toInt() != 1
    ) {
        throw PatchException("libdexprotector.so is not a little-endian ELF32 file.")
    }
    if (original.getU16Le(16) != 3 || original.getU16Le(18) != 40) {
        throw PatchException("libdexprotector.so is not an ARM ET_DYN shared library.")
    }
    if (original.getU32Le(28).toInt() != ELF32_PHDR_OFFSET ||
        original.getU16Le(42).toInt() != ELF32_PHDR_SIZE ||
        original.getU16Le(44).toInt() != ELF32_PHDR_COUNT
    ) {
        throw PatchException("Unexpected libdexprotector.so ELF32 program header layout.")
    }
    if (original.getU32Le(ELF32_PHDR_OFFSET).toInt() != PT_PHDR) {
        throw PatchException("First libdexprotector.so program header is not PT_PHDR.")
    }
    val actualHook = original.getU32Le(ARM32_JNI_ONLOAD_HOOK_SITE)
    if (actualHook != ARM32_JNI_ONLOAD_HOOK_BYTES) {
        throw PatchException(
            "Unexpected JNI_OnLoad bytes at 0x${ARM32_JNI_ONLOAD_HOOK_SITE.toString(16)} in libdexprotector.so.",
        )
    }
    if (original.size > ARM32_NEW_SEGMENT_OFFSET) {
        throw PatchException("libdexprotector.so is larger than the reserved stub segment offset.")
    }
    if (stub.isEmpty()) throw PatchException("Empty DexProtector stub.")

    val out = ByteArray(ARM32_NEW_SEGMENT_OFFSET + STUB_OFFSET_IN_SEGMENT + stub.size)
    System.arraycopy(original, 0, out, 0, original.size)

    val newPhdrCount = ELF32_PHDR_COUNT + 1
    val table = ByteArray(newPhdrCount * ELF32_PHDR_SIZE)
    System.arraycopy(original, ELF32_PHDR_OFFSET, table, 0, ELF32_PHDR_COUNT * ELF32_PHDR_SIZE)
    val phdrTableSize = newPhdrCount.toLong() * ELF32_PHDR_SIZE
    table.putU32Le(4, ARM32_NEW_SEGMENT_OFFSET.toLong())   // PT_PHDR p_offset
    table.putU32Le(8, ARM32_NEW_SEGMENT_VADDR.toLong())    // PT_PHDR p_vaddr
    table.putU32Le(12, ARM32_NEW_SEGMENT_VADDR.toLong())   // PT_PHDR p_paddr
    table.putU32Le(16, phdrTableSize)                      // PT_PHDR p_filesz
    table.putU32Le(20, phdrTableSize)                      // PT_PHDR p_memsz
    table.putU32Le(24, 4L)                                 // PT_PHDR p_flags (R)
    table.putU32Le(28, 4L)                                 // PT_PHDR p_align

    val newPhdr = ELF32_PHDR_COUNT * ELF32_PHDR_SIZE
    val segmentSize = (STUB_OFFSET_IN_SEGMENT + stub.size).toLong()
    table.putU32Le(newPhdr, PT_LOAD.toLong())
    table.putU32Le(newPhdr + 4, ARM32_NEW_SEGMENT_OFFSET.toLong())
    table.putU32Le(newPhdr + 8, ARM32_NEW_SEGMENT_VADDR.toLong())
    table.putU32Le(newPhdr + 12, ARM32_NEW_SEGMENT_VADDR.toLong())
    table.putU32Le(newPhdr + 16, segmentSize)
    table.putU32Le(newPhdr + 20, segmentSize)
    table.putU32Le(newPhdr + 24, 5L)                       // PF_R | PF_X
    table.putU32Le(newPhdr + 28, 0x4000L)

    System.arraycopy(table, 0, out, ARM32_NEW_SEGMENT_OFFSET, table.size)
    System.arraycopy(stub, 0, out, ARM32_NEW_SEGMENT_OFFSET + STUB_OFFSET_IN_SEGMENT, stub.size)

    out.putU32Le(28, ARM32_NEW_SEGMENT_OFFSET.toLong())     // e_phoff
    out.putU16Le(44, newPhdrCount.toLong())                // e_phnum

    val stubVaddr = ARM32_NEW_SEGMENT_VADDR + STUB_OFFSET_IN_SEGMENT
    val delta = stubVaddr - (ARM32_JNI_ONLOAD_HOOK_SITE + 4)
    if (delta < 0 || delta >= (1 shl 22) || delta % 2 != 0) {
        throw PatchException("DexProtector Thumb stub branch out of range.")
    }
    val h1 = 0xF000 or ((delta ushr 12) and 0x7FF)
    val h2 = 0xF800 or ((delta ushr 1) and 0x7FF)
    out[ARM32_JNI_ONLOAD_HOOK_SITE] = (h1 and 0xff).toByte()
    out[ARM32_JNI_ONLOAD_HOOK_SITE + 1] = ((h1 ushr 8) and 0xff).toByte()
    out[ARM32_JNI_ONLOAD_HOOK_SITE + 2] = (h2 and 0xff).toByte()
    out[ARM32_JNI_ONLOAD_HOOK_SITE + 3] = ((h2 ushr 8) and 0xff).toByte()
    return out
}

private fun putU32LeArray(value: Long): ByteArray = byteArrayOf(
    (value and 0xff).toByte(),
    ((value ushr 8) and 0xff).toByte(),
    ((value ushr 16) and 0xff).toByte(),
    ((value ushr 24) and 0xff).toByte(),
)

internal fun ByteArray.getU16Le(offset: Int): Int =
    (this[offset].toInt() and 0xff) or ((this[offset + 1].toInt() and 0xff) shl 8)

internal fun ByteArray.getU32Le(offset: Int): Long = getU16Le(offset).toLong() or
    (getU16Le(offset + 2).toLong() shl 16)

internal fun ByteArray.getU64Le(offset: Int): Long = getU32Le(offset) or
    (getU32Le(offset + 4) shl 32)

internal fun ByteArray.putU16Le(offset: Int, value: Long) {
    this[offset] = (value and 0xff).toByte()
    this[offset + 1] = ((value ushr 8) and 0xff).toByte()
}

internal fun ByteArray.putU32Le(offset: Int, value: Long) {
    for (i in 0 until 4) this[offset + i] = ((value ushr (8 * i)) and 0xff).toByte()
}

internal fun ByteArray.putU64Le(offset: Int, value: Long) {
    for (i in 0 until 8) this[offset + i] = ((value ushr (8 * i)) and 0xff).toByte()
}

private val SUPPORTED_ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64")

@Suppress("unused")
val wiFiMapDexProtectorNativePatch = resourcePatch(
    name = "Bypass DexProtector native integrity checks",
    description = "Rewrites libdexprotector.so (arm64-v8a, armeabi-v7a, x86_64) so the DexProtector runtime engine accepts a re-signed/repacked APK.",
    default = true,
) {
    compatibleWith(WIFIMAP_COMPATIBILITY)

    execute {
        val entries = listApkEntries("lib/")
        val patched = mutableListOf<String>()
        for (abi in SUPPORTED_ABIS) {
            val path = "lib/$abi/libdexprotector.so"
            if (path !in entries) continue
            val library = resourceFile(path, copy = true)
            if (!library.exists()) continue
            library.writeBytes(patchWiFiMapDexProtector(library.readBytes(), abi))
            patched += abi
        }
        if (patched.isEmpty()) {
            throw PatchException(
                "WiFi Map native patch: no supported libdexprotector.so was found " +
                    "(expected one of ${SUPPORTED_ABIS.joinToString { "lib/$it/libdexprotector.so" }}).",
            )
        }
    }
}
