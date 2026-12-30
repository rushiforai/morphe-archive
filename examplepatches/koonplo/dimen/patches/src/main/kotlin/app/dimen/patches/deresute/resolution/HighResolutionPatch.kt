package app.dimen.patches.deresute.resolution

import app.dimen.patches.deresute.shared.Arm64
import app.dimen.patches.deresute.shared.Arm64Signature
import app.dimen.patches.deresute.shared.Constants.COMPATIBILITY_DERESUTE
import app.dimen.patches.deresute.shared.Constants.LIBIL2CPP
import app.dimen.patches.deresute.shared.Elf64Map
import app.dimen.patches.deresute.shared.readWordLE
import app.dimen.patches.deresute.shared.resolveSignatures
import app.dimen.patches.deresute.shared.writeWordsLE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import java.io.RandomAccessFile
import java.util.logging.Logger

private val logger = Logger.getLogger("DeresuteHighResolutionPatch")

// IEEE-754 float constants in .rodata
private const val FLOAT_16_DIV_9_BITS = 0x3FE38E39
private const val FLOAT_NEG_16_DIV_9_BITS = 0xBFE38E39.toInt()

// Reusable ARM64 instructions
private val MOVZ_W0_65536F = Arm64.movzWHigh(0, 0x4780) // movz w0, #0x4780, lsl #16 (65536.0f)
private const val FMOV_S0_W0 = 0x1E270000               // fmov s0, w0
private const val MOV_W0_WZR = 0x2A1F03E0               // mov  w0, wzr
private val MOV_W0_1 = Arm64.movzW(0, 1)                // mov  w0, #1
private val MOV_W0_2 = Arm64.movzW(0, 2)                // mov  w0, #2
private val MOV_W8_3 = Arm64.movzW(8, 3)                // mov  w8, #3

private const val FMOV_S0_1_0 = 0x1E2E1000              // fmov s0, #1.0
private const val FMOV_S3_0_5 = 0x1E2C1003              // fmov s3, #0.5
private const val FMOV_S3_1_0 = 0x1E2E1003              // fmov s3, #1.0
private const val FMOV_S3_1_5 = 0x1E2F1003              // fmov s3, #1.5
private const val FMOV_S3_2_0 = 0x1E201003              // fmov s3, #2.0

private const val B_PLUS_0X0C = 0x14000003              // b    #+0xc
private const val B_PLUS_0X2C = 0x1400000B              // b    #+0x2c
private const val FMUL_S1_S1_S3 = 0x1E230821            // fmul s1, s1, s3
private const val FMUL_S0_S2_S3 = 0x1E230840            // fmul s0, s2, s3
private const val FMOV_S0_S8 = 0x1E204100               // fmov s0, s8
private const val FMOV_S1_S8 = 0x1E204101               // fmov s1, s8
private const val LDP_S1_S0_X20_0X38 = 0x2D470281       // ldp  s1, s0, [x20, #0x38]

private const val LDP_X20_X19_SP_0X10 = 0xA9414FF4.toInt()
private const val LDP_X30_X21_SP_0X20 = 0xA8C257FE.toInt()

// ---------------------------------------------------------------------------
// Core resolution signatures (3D Live / MV / Classic Photo Studio)
// ---------------------------------------------------------------------------

/**
 * `Cute.QualityManager.GetStretchResolution()` (v11.7.0 RVA 0x05071C6C, file offset 0x0506DC6C).
 *
 * Returns `65536.0f` instead of capping 3D Live/MV width to 1280px or 2732px, causing
 * `GetLiveResolution` to bypass downscaling and render at exact native device resolution.
 */
private val GET_STRETCH_RESOLUTION_SIG = Arm64Signature(
    name = "Cute.QualityManager.GetStretchResolution",
    knownOffset = 0x0506DC6CL,
    pattern = listOf(
        Arm64.anyOf(Arm64.exact(0xA9BE57FE.toInt()), Arm64.exact(MOVZ_W0_65536F)),
        Arm64.anyOf(Arm64.exact(0xA9014FF4.toInt()), Arm64.exact(FMOV_S0_W0)),
        Arm64.anyOf(Arm64.adrp(21), Arm64.exact(Arm64.RET)),
        Arm64.adrp(20),
        Arm64.adrp(19),
        Arm64.ldrb(8, 21),
        Arm64.ldrX(20, 20),
        Arm64.ldrX(19, 19),
        Arm64.exact(0x370001E8),         // tbnz w8, #0, +0x3c
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.exact(0x52800028),         // mov  w8, #1
        Arm64.strb(8, 21),
        Arm64.exact(0xF9400280.toInt()), // ldr  x0, [x20]
        Arm64.BL,
        Arm64.exact(0xF9400268.toInt()), // ldr  x8, [x19]
        Arm64.exact(0xAA0003F3.toInt()), // mov  x19, x0
        Arm64.exact(0xB940E109.toInt()), // ldr  w9, [x8, #0xe0]
        Arm64.exact(0x35000069),         // cbnz w9, +0xc
        Arm64.exact(0xAA0803E0.toInt()), // mov  x0, x8
        Arm64.BL,
        Arm64.exact(0xAA1303E0.toInt()), // mov  x0, x19
        Arm64.exact(0xAA1F03E1.toInt()), // mov  x1, xzr
        Arm64.exact(0xAA1F03E2.toInt()), // mov  x2, xzr
        Arm64.BL,                        // UnityEngine.Object.op_Equality
        Arm64.exact(0x37000540),         // tbnz w0, #0, +0xa8
        Arm64.exact(0xF9400280.toInt()),
        Arm64.BL,
        Arm64.cbzX(0),
        Arm64.ldrX(0, 0),
        Arm64.cbzX(0),
        Arm64.exact(0xF9400008.toInt()),
        Arm64.exact(0x12800001),         // mov  w1, #-1
        Arm64.masked(0xA9400109.toInt(), 0xFFC003FF.toInt()), // ldp x9, x2, [x8, #vtable_off]
        Arm64.exact(0xD63F0120.toInt()), // blr  x9
        Arm64.exact(0x7100101F),         // cmp  w0, #4
        Arm64.exact(0x540003E1),         // b.ne +0x7c
        Arm64.exact(0xF9400280.toInt()),
        Arm64.BL,
        Arm64.cbzX(0),
        Arm64.ldrX(8, 0),
        Arm64.cbzX(8),
        Arm64.ldrW(19, 8),
        Arm64.adrp(8),
        Arm64.ldrX(8, 8),
        Arm64.exact(0xF9400100.toInt()),
        Arm64.BL,
        Arm64.cbzX(0),
        Arm64.ldrX(8, 0),
        Arm64.cbzX(8),
        Arm64.adrp(20),
        Arm64.ldrX(20, 20),
        Arm64.exact(0x71004A7F),         // cmp  w19, #0x12
        Arm64.movzWAny(9),               // mov  w9, #opt_off_1
        Arm64.movzWAny(10),              // mov  w10, #opt_off_2
        Arm64.exact(0xF9400280.toInt()),
        Arm64.exact(0x9A890149.toInt()), // csel x9, x10, x9, eq
        Arm64.exact(0xB8696913.toInt()), // ldr  w19, [x8, x9]
        Arm64.exact(0xB940E00A.toInt()),
        Arm64.exact(0x3500006A),
        Arm64.BL,
        Arm64.exact(0xF9400280.toInt()),
        Arm64.exact(0xF9405C08.toInt()),
        Arm64.exact(0x7100067F),         // cmp  w19, #1
        Arm64.exact(0x54000101),         // b.ne +0x20
        Arm64.exact(0xBD400500.toInt()), // ldr  s0, [x8, #4]
        Arm64.exact(0x14000003),         // b    +0xc
        Arm64.exact(0x52A89408),         // mov  w8, #0x44a00000 (1280.0f)
        Arm64.exact(0x1E270100),         // fmov s0, w8
        Arm64.exact(LDP_X20_X19_SP_0X10),
        Arm64.exact(LDP_X30_X21_SP_0X20),
        Arm64.exact(Arm64.RET),
    ),
)

/**
 * `Cute.QualityManager.GetStretchResolutionGalleryPS()` (v11.7.0 RVA 0x05071DC0, file offset 0x0506DDC0).
 *
 * Returns `65536.0f` deterministically (unlike a bare `ret`, which would leave `s0` uninitialized
 * because `GetGalleryPsResolution` does not load `s0` beforehand).
 */
private val GET_STRETCH_RESOLUTION_GALLERY_PS_SIG = Arm64Signature(
    name = "Cute.QualityManager.GetStretchResolutionGalleryPS",
    knownOffset = 0x0506DDC0L,
    pattern = listOf(
        Arm64.anyOf(Arm64.exact(0xF81E0FFE.toInt()), Arm64.exact(MOVZ_W0_65536F)),
        Arm64.anyOf(Arm64.exact(0xA9014FF4.toInt()), Arm64.exact(FMOV_S0_W0)),
        Arm64.anyOf(Arm64.adrp(19), Arm64.exact(Arm64.RET)),
        Arm64.adrp(20),
        Arm64.ldrb(8, 19),
        Arm64.ldrX(20, 20),
        Arm64.exact(0x370001E8),
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.exact(0x52800028),
        Arm64.strb(8, 19),
        Arm64.exact(0xF9400280.toInt()),
        Arm64.BL,
        Arm64.exact(0x370003E0),
        Arm64.adrp(8), Arm64.ldrX(8, 8),
        Arm64.exact(0xF9400100.toInt()),
        Arm64.BL,
        Arm64.cbzX(0),
        Arm64.ldrX(8, 0),
        Arm64.cbzX(8),
        Arm64.adrp(9), Arm64.ldrX(9, 9),
        Arm64.ldurX(20, 8),
        Arm64.ldrW(19, 8),
        Arm64.exact(0xF9400120.toInt()),
        Arm64.exact(0xB940E009.toInt()),
        Arm64.exact(0x35000049),
        Arm64.BL,
        Arm64.exact(0xAA1403E0.toInt()),
        Arm64.exact(0xAA1303E1.toInt()),
        Arm64.exact(0xAA1F03E2.toInt()),
        Arm64.BL,
        Arm64.exact(0x36000160),
        Arm64.adrp(19), Arm64.ldrX(19, 19),
        Arm64.exact(0xF9400260.toInt()),
        Arm64.exact(0xB940E008.toInt()),
        Arm64.exact(0x35000068),
        Arm64.BL,
        Arm64.exact(0xF9400260.toInt()),
        Arm64.exact(0xF9405C08.toInt()),
        Arm64.exact(0xBD400500.toInt()),
        Arm64.exact(0x14000003),
        Arm64.exact(0x52A89408),         // mov  w8, #0x44a00000 (1280.0f)
        Arm64.exact(0x1E270100),         // fmov s0, w8
        Arm64.exact(LDP_X20_X19_SP_0X10),
        Arm64.exact(0xF84207FE.toInt()), // ldr  x30, [sp], #0x20
        Arm64.exact(Arm64.RET),
    ),
)

/**
 * `Cute.QualityManager.GetGalleryPsResolution()` at `+0x50` (v11.7.0 RVA 0x05072134, file offset 0x0506E134).
 *
 * Replaces the downscaling branch with a configurable multiplier (`1.0x`, `1.5x`, or `2.0x`)
 * applied directly to `_deviceResolution`.
 */
private val GET_GALLERY_PS_RESOLUTION_SIG = Arm64Signature(
    name = "Cute.QualityManager.GetGalleryPsResolution",
    knownOffset = 0x0506E134L,
    pattern = listOf(
        Arm64.exact(0x2D470A61),         // +00 ldp  s1, s2, [x19, #0x38]
        Arm64.exact(0x1E202020),         // +04 fcmp s1, s0
        Arm64.anyOf(                     // +08 b.gt +0xc  -> b +0xc
            Arm64.exact(0x5400006C),
            Arm64.exact(B_PLUS_0X0C),
        ),
        Arm64.exact(0x1E202040),         // +0C fcmp s2, s0
        Arm64.exact(0x5400026D),         // +10 b.le +0x4c
        Arm64.exact(0x1E211800),         // +14 fdiv s0, s0, s1
        Arm64.anyOf(                     // +18 fmov s3, #0.5 -> fmov s3, #scale
            Arm64.exact(FMOV_S3_0_5),
            Arm64.exact(FMOV_S3_1_0),
            Arm64.exact(FMOV_S3_1_5),
            Arm64.exact(FMOV_S3_2_0),
        ),
        Arm64.anyOf(                     // +1C fmul s1, s1, s0 -> fmul s1, s1, s3
            Arm64.exact(0x1E200821),
            Arm64.exact(FMUL_S1_S1_S3),
        ),
        Arm64.exact(0x52AFF008),         // +20 mov  w8, #0x7f800000
        Arm64.anyOf(                     // +24 fmul s0, s0, s2 -> fmul s0, s2, s3
            Arm64.exact(0x1E220800),
            Arm64.exact(FMUL_S0_S2_S3),
        ),
        Arm64.anyOf(                     // +28 fadd s1, s1, s3 -> nop
            Arm64.exact(0x1E232821),
            Arm64.exact(Arm64.NOP),
        ),
        Arm64.exact(0x52B9E009),         // +2C mov  w9, #-0x31000000
        Arm64.exact(0x1E270102),         // +30 fmov s2, w8
        Arm64.anyOf(                     // +34 fadd s0, s0, s3 -> nop
            Arm64.exact(0x1E232800),
            Arm64.exact(Arm64.NOP),
        ),
        Arm64.exact(0x1E380028),         // +38 fcvtzs w8, s1
        Arm64.exact(0x1E270124),         // +3C fmov s4, w9
        Arm64.exact(0x1E380009),         // +40 fcvtzs w9, s0
        Arm64.exact(0x1E222020),         // +44 fcmp s1, s2
        Arm64.exact(0x1E220101),         // +48 scvtf s1, w8
        Arm64.exact(0x1E220123),         // +4C scvtf s3, w9
        Arm64.exact(0x1E210C88),         // +50 fcsel s8, s4, s1, eq
        Arm64.exact(0x1E222000),         // +54 fcmp s0, s2
        Arm64.exact(0x1E230C89),         // +58 fcsel s9, s4, s3, eq
    ),
)

// ---------------------------------------------------------------------------
// Rich graphics & GPU tier signatures
// ---------------------------------------------------------------------------

/**
 * `Cute.QualityManager.CheckGPUQuality()` at `+0x140` (v11.7.0 RVA 0x05070FC4, file offset 0x0506CFC4).
 *
 * Sets `this._gpuQualityLevel = GPUQualityLevel.Level_4 (3)` and returns immediately, preventing
 * `ChangeResolutionAdjust` / `ChangeResolutionAdjustGalleryPs` from halving resolution to 0.5x on
 * unrecognized GPUs. Verifies that the function epilogue uses the expected register-restore pair
 * before writing.
 */
private val CHECK_GPU_QUALITY_SIG = Arm64Signature(
    name = "Cute.QualityManager.CheckGPUQuality",
    knownOffset = 0x0506CFC4L,
    pattern = listOf(
        Arm64.exact(0x52800028),         // +00 mov  w8, #1
        Arm64.strb(8, 21),               // +04 strb w8, [x21, #init_flag]
        Arm64.anyOf(                     // +08 mov  x0, xzr -> mov w8, #3
            Arm64.exact(0xAA1F03E0.toInt()),
            Arm64.exact(MOV_W8_3),
        ),
        Arm64.anyOf(                     // +0C str  wzr, [x19, #off] -> str w8, [x19, #off]
            Arm64.strW(31, 19),
            Arm64.strW(8, 19),
        ),
        Arm64.anyOf(                     // +10 bl   get_graphicsDeviceName -> ldp x20, x19, [sp, #0x10]
            Arm64.BL,
            Arm64.exact(LDP_X20_X19_SP_0X10),
        ),
        Arm64.anyOf(                     // +14 ldr  x8, [x20] -> ldp x30, x21, [sp], #0x20
            Arm64.exact(0xF9400288.toInt()),
            Arm64.exact(LDP_X30_X21_SP_0X20),
        ),
        Arm64.anyOf(                     // +18 mov  x20, x0 -> ret
            Arm64.exact(0xAA0003F4.toInt()),
            Arm64.exact(Arm64.RET),
        ),
        Arm64.exact(0xAA0803E0.toInt()), // +1C mov  x0, x8
        Arm64.BL,                        // +20
        Arm64.tbnz(0, 0),                // +24
        Arm64.adrp(21),                  // +28
        Arm64.ldrX(21, 21),              // +2C
        Arm64.exact(0xF94002A0.toInt()), // +30 ldr  x0, [x21]
        Arm64.BL,                        // +34
        Arm64.cbzX(0),                   // +38
        Arm64.ldrX(8, 0),                // +3C ldr  x8, [x0, #0x728]
        Arm64.cbzX(8),                   // +40
        Arm64.exact(0xF94002A0.toInt()), // +44 ldr  x0, [x21]
        Arm64.BL,                        // +48
        Arm64.cbzX(0),                   // +4C
        Arm64.ldrX(0, 0),                // +50 ldr  x0, [x0, #0x728]
    ),
    extraCheck = { file, _, offset ->
        // Verify CheckGPUQuality's epilogue matches our restore sequence within the next 1 KiB.
        val searchBytes = minOf(1024L, file.length() - (offset + 0x54L)).toInt()
        if (searchBytes < 12) {
            false
        } else {
            val words = IntArray(searchBytes / 4)
            file.seek(offset + 0x54L)
            val raw = ByteArray(words.size * 4)
            file.readFully(raw)
            java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(words)
            var foundEpilogue = false
            for (i in 0 until words.size - 2) {
                if (words[i] == LDP_X20_X19_SP_0X10 &&
                    words[i + 1] == LDP_X30_X21_SP_0X20 &&
                    words[i + 2] == Arm64.RET
                ) {
                    foundEpilogue = true
                    break
                }
            }
            foundEpilogue
        }
    },
)

/**
 * `Cute.QualityManager.CheckRichModeAndroid()` (v11.7.0 RVA 0x05070B28, file offset 0x0506CB28).
 *
 * Returns `RichSupportLevel.Recommendation (2)` regardless of graphics API / texture format check.
 */
private val CHECK_RICH_MODE_ANDROID_SIG = Arm64Signature(
    name = "Cute.QualityManager.CheckRichModeAndroid",
    knownOffset = 0x0506CB28L,
    pattern = listOf(
        Arm64.anyOf(Arm64.exact(0xF81F0FFE.toInt()), Arm64.exact(MOV_W0_2)),
        Arm64.anyOf(Arm64.exact(0xAA1F03E0.toInt()), Arm64.exact(Arm64.RET)),
        Arm64.BL,                        // +08 bl   get_graphicsDeviceType
        Arm64.exact(0x71002C1F),         // +0C cmp  w0, #0xb
        Arm64.exact(0x540000E1),         // +10 b.ne +0x1c
        Arm64.exact(0x528005A0),         // +14 mov  w0, #0x2d
        Arm64.exact(0xAA1F03E1.toInt()), // +18 mov  x1, xzr
        Arm64.BL,                        // +1C bl   SupportsTextureFormat
        Arm64.exact(0x370000E0),         // +20 tbnz w0, #0, +0x1c
        Arm64.exact(MOV_W0_WZR),         // +24 mov  w0, wzr
        Arm64.exact(0x1400000B),         // +28 b    +0x2c
        Arm64.exact(0xAA1F03E0.toInt()), // +2C mov  x0, xzr
        Arm64.BL,                        // +30 bl   get_graphicsDeviceType
        Arm64.exact(0x7100201F),         // +34 cmp  w0, #8
        Arm64.exact(0x54FFFF61),         // +38 b.ne -0x14
        Arm64.exact(0x528005E0),         // +3C mov  w0, #0x2f
        Arm64.exact(0xAA1F03E1.toInt()), // +40 mov  x1, xzr
        Arm64.BL,                        // +44 bl   SupportsTextureFormat
        Arm64.exact(0x7200001F),         // +48 tst  w0, #1
        Arm64.exact(0x52800048),         // +4C mov  w8, #2
        Arm64.exact(0x1A9F1100),         // +50 csel w0, w8, wzr, ne
        Arm64.exact(0xF84107FE.toInt()), // +54 ldr  x30, [sp], #0x10
        Arm64.exact(Arm64.RET),          // +58 ret
    ),
)

/**
 * `Cute.QualityManager.IsEnableRichResolution()` (v11.7.0 RVA 0x05071EB0, file offset 0x0506DEB0).
 *
 * Additional function beyond the 2022.3.37f1 report: unlocks the in-game High Resolution UI toggle
 * even on devices whose `_deviceResolution.x <= 1334.0f`.
 */
private val IS_ENABLE_RICH_RESOLUTION_SIG = Arm64Signature(
    name = "Cute.QualityManager.IsEnableRichResolution",
    knownOffset = 0x0506DEB0L,
    pattern = listOf(
        Arm64.anyOf(Arm64.exact(0xFC1D0FE8.toInt()), Arm64.exact(MOV_W0_1)),
        Arm64.anyOf(Arm64.exact(0xA90157FE.toInt()), Arm64.exact(Arm64.RET)),
        Arm64.exact(0xA9024FF4.toInt()), // +08 stp  x20, x19, [sp, #0x20]
        Arm64.adrp(21),                  // +0C
        Arm64.adrp(20),                  // +10
        Arm64.ldrb(8, 21),               // +14
        Arm64.ldrX(20, 20),              // +18
        Arm64.exact(0xAA0003F3.toInt()), // +1C mov  x19, x0
        Arm64.exact(0x370000C8),         // +20 tbnz w8, #0, +0x18
        Arm64.adrp(0),
        Arm64.ldrX(0, 0),
        Arm64.BL,
        Arm64.exact(0x52800028),
        Arm64.strb(8, 21),
        Arm64.exact(0xF9400280.toInt()),
        Arm64.exact(0xBD403A68.toInt()), // +3C ldr  s8, [x19, #0x38]
        Arm64.exact(0xB940E008.toInt()),
        Arm64.exact(0x35000068),
        Arm64.BL,
        Arm64.exact(0xF9400280.toInt()),
        Arm64.exact(0xF9405C08.toInt()),
        Arm64.exact(0xA9424FF4.toInt()),
        Arm64.exact(0xA94157FE.toInt()),
        Arm64.exact(0xBD400900.toInt()), // +5C ldr  s0, [x8, #8] (RichHighResolutionBorder = 1334.0f)
        Arm64.exact(0x1E202100),         // +60 fcmp s8, s0
        Arm64.exact(0x1A9FD7E0),         // +64 cset w0, gt
        Arm64.exact(0xFC4307E8.toInt()), // +68 ldr  d8, [sp], #0x30
        Arm64.exact(Arm64.RET),          // +6C ret
    ),
)

// ---------------------------------------------------------------------------
// Letterbox / ultrawide camera rect signatures
// ---------------------------------------------------------------------------

/**
 * `Stage.UIManager.CalcLetterBox(...)` at `+0x80` (v11.7.0 RVA 0x03736550, file offset 0x03732550).
 *
 * Replaces `fdiv s0, s0, s2` (`screenWidth / screenHeight`) with `fmov s0, #1.0` so the `> 16/9`
 * letterbox calculation is always skipped.
 */
private val UI_MANAGER_CALC_LETTER_BOX_SIG = Arm64Signature(
    name = "Stage.UIManager.CalcLetterBox",
    knownOffset = 0x03732550L,
    pattern = listOf(
        Arm64.adrp(8),                   // +00 adrp x8, #rodata (16/9)
        Arm64.ldrS(1, 8),                // +04 ldr  s1, [x8, #imm]
        Arm64.exact(0x1E2202C0),         // +08 scvtf s0, w22
        Arm64.exact(0x1E220282),         // +0C scvtf s2, w20
        Arm64.anyOf(                     // +10 fdiv s0, s0, s2 -> fmov s0, #1.0
            Arm64.exact(0x1E221800),
            Arm64.exact(FMOV_S0_1_0),
        ),
        Arm64.exact(0x1E212000),         // +14 fcmp s0, s1
        Arm64.exact(0x5400020D),         // +18 b.le +0x40
        Arm64.adrp(8),                   // +1C adrp x8, #rodata (-16/9)
        Arm64.ldrS(1, 8),                // +20 ldr  s1, [x8, #imm]
        Arm64.exact(0x1E280800),         // +24 fmul s0, s0, s8
        Arm64.exact(0x52AFF008),         // +28 mov  w8, #0x7f800000
        Arm64.exact(0x1E270102),         // +2C fmov s2, w8
        Arm64.exact(0x1E210901),         // +30 fmul s1, s8, s1
        Arm64.exact(0x1E212800),         // +34 fadd s0, s0, s1
        Arm64.exact(0x52B00009),         // +38 mov  w9, #-0x80000000
        Arm64.exact(0x1E380008),         // +3C fcvtzs w8, s0
    ),
    extraCheck = { file, elf, offset ->
        val vaPos = elf.decodeAdrpLdrS(file, offset)
        val vaNeg = elf.decodeAdrpLdrS(file, offset + 0x1CL)
        vaPos != null && elf.matchesFloatBitsAt(file, vaPos, FLOAT_16_DIV_9_BITS) &&
            vaNeg != null && elf.matchesFloatBitsAt(file, vaNeg, FLOAT_NEG_16_DIV_9_BITS)
    },
)

/**
 * `Stage.UIManager.Awake()` at `+0x148` (v11.7.0 RVA 0x037341B8, file offset 0x037301B8).
 *
 * Replaces `fdiv s0, s0, s2` with `fmov s0, #1.0` so `UIManager` does not clamp the UI camera on
 * screens wider than 16:9.
 */
private val UI_MANAGER_AWAKE_SIG = Arm64Signature(
    name = "Stage.UIManager.Awake",
    knownOffset = 0x037301B8L,
    pattern = listOf(
        Arm64.adrp(8),                   // +00 adrp x8, #rodata (16/9)
        Arm64.ldrS(1, 8),                // +04 ldr  s1, [x8, #imm]
        Arm64.exact(0x1E220280),         // +08 scvtf s0, w20
        Arm64.exact(0x1E2202A2),         // +0C scvtf s2, w21
        Arm64.anyOf(                     // +10 fdiv s0, s0, s2 -> fmov s0, #1.0
            Arm64.exact(0x1E221800),
            Arm64.exact(FMOV_S0_1_0),
        ),
        Arm64.exact(0x1E212000),         // +14 fcmp s0, s1
        Arm64.exact(0x1A9FD7E9),         // +18 cset w9, gt
        Arm64.exact(0x12000008),         // +1C and  w8, w0, #1
        Arm64.exact(0x0A000129),         // +20 and  w9, w9, w0
        Arm64.exact(0x39004308),         // +24 strb w8, [x24, #0x10]
        Arm64.exact(0x36000069),         // +28 tbz  w9, #0, +0xc
        Arm64.exact(0x52800121),         // +2C mov  w1, #9
        Arm64.exact(0x1400000C),         // +30 b    +0x30
    ),
    extraCheck = { file, elf, offset ->
        val va = elf.decodeAdrpLdrS(file, offset)
        va != null && elf.matchesFloatBitsAt(file, va, FLOAT_16_DIV_9_BITS)
    },
)

/**
 * `Stage.LiveUtils.CalcCameraRect(ref Rect rect, eLetterBox letterBox)` (v11.7.0 RVA 0x038F524C,
 * file offset 0x038F124C).
 *
 * Returns `false` (`mov w0, wzr; ret`) so every caller uses full-screen `(0, 0, 1, 1)` without
 * side/vertical black bars or ultrawide Hor- FOV cropping (`LiveTimelineControl`). This also fixes
 * the vertical squashing bug caused by patching the target aspect to 31:5 (which triggered the
 * `TopBottom` letterbox check on 16:9/20:9 displays).
 */
private val LIVE_UTILS_CALC_CAMERA_RECT_SIG = Arm64Signature(
    name = "Stage.LiveUtils.CalcCameraRect",
    knownOffset = 0x038F124CL,
    pattern = listOf(
        Arm64.anyOf(Arm64.exact(0xA9BD5FFE.toInt()), Arm64.exact(MOV_W0_WZR)),
        Arm64.anyOf(Arm64.exact(0xA90157F6.toInt()), Arm64.exact(Arm64.RET)),
        Arm64.exact(0xA9024FF4.toInt()), // +08 stp  x20, x19, [sp, #0x20]
        Arm64.adrp(21),
        Arm64.adrp(22),
        Arm64.ldrb(8, 21),
        Arm64.ldrX(22, 22),
        Arm64.exact(0x2A0103F3),         // +1C mov  w19, w1
        Arm64.exact(0xAA0003F4.toInt()), // +20 mov  x20, x0
        Arm64.exact(0x370000C8),
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.exact(0x52800028),
        Arm64.strb(8, 21),
        Arm64.exact(0xF94002C0.toInt()),
        Arm64.exact(0xB940E008.toInt()),
        Arm64.exact(0x35000048),
        Arm64.BL,
        Arm64.BL,                        // +4C bl   IsVerticalLive
        Arm64.exact(0x36000060),
        Arm64.exact(0x2A1F03F7),         // +54 mov  w23, wzr
        Arm64.exact(0x14000007),
        Arm64.exact(0xF94002C0.toInt()),
        Arm64.exact(0xB940E008.toInt()),
        Arm64.exact(0x35000048),
        Arm64.BL,
        Arm64.BL,                        // +6C bl   IsVerticalMV
        Arm64.exact(0x52000017),         // +70 eor  w23, w0, #1
    ),
)

/**
 * `Stage.LiveUtils.CalcCameraRectForVerticalLive(ref Rect rect, bool is16v9)` (v11.7.0 RVA
 * 0x038F5328, file offset 0x038F1328).
 *
 * Additional function beyond the 2022.3.37f1 report: returning `false` removes 9:16 / 3:4 black
 * bars in Vertical Live / Smart Live and portrait Photo Studio.
 */
private val LIVE_UTILS_CALC_CAMERA_RECT_VERTICAL_SIG = Arm64Signature(
    name = "Stage.LiveUtils.CalcCameraRectForVerticalLive",
    knownOffset = 0x038F1328L,
    pattern = listOf(
        Arm64.anyOf(Arm64.exact(0x6DBC23E9), Arm64.exact(MOV_W0_WZR)),
        Arm64.anyOf(Arm64.exact(0xF9000BFE.toInt()), Arm64.exact(Arm64.RET)),
        Arm64.exact(0xA90257F6.toInt()),
        Arm64.exact(0xA9034FF4.toInt()),
        Arm64.adrp(21),
        Arm64.adrp(22),
        Arm64.ldrb(8, 21),
        Arm64.ldrX(22, 22),
        Arm64.exact(0x2A0103F4),
        Arm64.exact(0xAA0003F3.toInt()),
        Arm64.exact(0x370000C8),
        Arm64.adrp(0), Arm64.ldrX(0, 0), Arm64.BL,
        Arm64.exact(0x52800028),
        Arm64.strb(8, 21),
        Arm64.exact(0xAA1F03E0.toInt()),
        Arm64.BL,                        // get_width
        Arm64.exact(0x2A0003F5),
        Arm64.exact(0xAA1F03E0.toInt()),
        Arm64.BL,                        // get_height
        Arm64.exact(0x2A0003E8),
        Arm64.exact(0xF94002C0.toInt()),
        Arm64.exact(0x1E2202A9),         // scvtf s9, w21
        Arm64.exact(0x1E220108),         // scvtf s8, w8
        Arm64.exact(0xB940E009.toInt()),
        Arm64.exact(0x360000F4),         // tbz w20, #0, +0x1c
        Arm64.exact(0x35000049),
        Arm64.BL,
        Arm64.exact(0x1E245000),         // fmov s0, #9.0
        Arm64.exact(0x1E261001),         // fmov s1, #16.0
        Arm64.exact(0x52800041),         // mov  w1, #2
        Arm64.exact(0x14000006),
        Arm64.exact(0x35000049),
        Arm64.BL,
        Arm64.exact(0x1E211000),         // fmov s0, #3.0
        Arm64.exact(0x1E221001),         // fmov s1, #4.0
        Arm64.exact(0x52800021),         // mov  w1, #1
    ),
)

// ---------------------------------------------------------------------------
// Additional Starlight Spot (Plat) resolution signatures
// ---------------------------------------------------------------------------

/**
 * `Plat.GalleryPsReController.SetResolution(bool isVertical)` at `+0xB0` (v11.7.0 RVA 0x049B37E0,
 * file offset 0x049AF7E0).
 *
 * Always selects `s8` (`_deviceResolution.y`) instead of downscaling to `720.0f` / `1280.0f` when
 * the Photo Studio Re high-resolution toggle is off.
 */
private val PLAT_GALLERY_PS_RE_SET_RESOLUTION_SIG = Arm64Signature(
    name = "Plat.GalleryPsReController.SetResolution",
    knownOffset = 0x049AF7E0L,
    pattern = listOf(
        Arm64.exact(0x52A88689),         // +00 mov  w9, #0x44340000 (720.0f)
        Arm64.exact(0x52A8940A),         // +04 mov  w10, #0x44a00000 (1280.0f)
        Arm64.ldrX(21, 21),              // +08
        Arm64.exact(0x1E270120),         // +0C fmov s0, w9
        Arm64.exact(0x1E270141),         // +10 fmov s1, w10
        Arm64.exact(0x7100011F),         // +14 cmp  w8, #0
        Arm64.exact(0x12000273),         // +18 and  w19, w19, #1
        Arm64.anyOf(                     // +1C fcsel s0, s0, s8, eq -> fmov s0, s8
            Arm64.exact(0x1E280C00),
            Arm64.exact(FMOV_S0_S8),
        ),
        Arm64.anyOf(                     // +20 fcsel s1, s1, s8, eq -> fmov s1, s8
            Arm64.exact(0x1E280C21),
            Arm64.exact(FMOV_S1_S8),
        ),
        Arm64.exact(0xAA1403E0.toInt()), // +24 mov  x0, x20
        Arm64.exact(0x2A1303E1),         // +28 mov  w1, w19
        Arm64.exact(0xAA1F03E2.toInt()), // +2C mov  x2, xzr
        Arm64.BL,                        // +30 bl   SetScreenResolutionPlat
    ),
)

/**
 * `Plat.LiveVRController.SetResolution(bool isVertical)` at `+0xA8` (v11.7.0 RVA 0x04AA7E60,
 * file offset 0x04AA3E60).
 *
 * Always branches to the native `_deviceResolution` path instead of the `720.0f x 1280.0f` cap.
 */
private val PLAT_LIVE_VR_SET_RESOLUTION_SIG = Arm64Signature(
    name = "Plat.LiveVRController.SetResolution",
    knownOffset = 0x04AA3E60L,
    pattern = listOf(
        Arm64.cbzX(8),                   // +00
        Arm64.cbzX(20),                  // +04
        Arm64.exact(0xF9401108.toInt()), // +08 ldr  x8, [x8, #0x20]
        Arm64.cbzX(8),                   // +0C
        Arm64.exact(0xB9402508.toInt()), // +10 ldr  w8, [x8, #0x24]
        Arm64.adrp(21),                  // +14
        Arm64.ldrX(21, 21),              // +18
        Arm64.exact(0x7100051F),         // +1C cmp  w8, #1
        Arm64.anyOf(                     // +20 b.ne +0x2c -> b +0x2c
            Arm64.exact(0x54000161),
            Arm64.exact(B_PLUS_0X2C),
        ),
        Arm64.adrp(22),
        Arm64.ldrX(22, 22),
        Arm64.exact(0xF94002C0.toInt()),
        Arm64.exact(0xB940E008.toInt()),
        Arm64.exact(0x35000068),
        Arm64.BL,
        Arm64.exact(0xF94002C0.toInt()),
        Arm64.exact(0xF9405C08.toInt()),
        Arm64.exact(0x91001109.toInt()), // add  x9, x8, #4
        Arm64.exact(0x14000003),         // b    +0xc
        Arm64.exact(0x9100F288.toInt()), // add  x8, x20, #0x3c
        Arm64.exact(0x9100E289.toInt()), // add  x9, x20, #0x38
        Arm64.exact(0xBD400100.toInt()), // ldr  s0, [x8]
        Arm64.exact(0xBD400121.toInt()), // ldr  s1, [x9]
    ),
)

/**
 * `Plat.SceneControllerBase.SetResolution(bool isVertical)` at `+0x60` (v11.7.0 RVA 0x04AAB9BC,
 * file offset 0x04AA79BC).
 *
 * Replaces the fixed `Vector2(1080.0f, 1920.0f)` load (`ldp s0, s1, [x8]`) with
 * `ldp s1, s0, [x20, #0x38]` (`s0 = _deviceResolution.y`, `s1 = _deviceResolution.x`) so QHD/1440p
 * displays render Starlight Spot scenes at full native resolution.
 */
private val PLAT_SCENE_CONTROLLER_SET_RESOLUTION_SIG = Arm64Signature(
    name = "Plat.SceneControllerBase.SetResolution",
    knownOffset = 0x04AA79BCL,
    pattern = listOf(
        Arm64.exact(0xF94002A8.toInt()), // +00 ldr  x8, [x21]
        Arm64.exact(0xAA0003F4.toInt()), // +04 mov  x20, x0
        Arm64.exact(0xB940E109.toInt()), // +08 ldr  w9, [x8, #0xe0]
        Arm64.exact(0x35000089),         // +0C cbnz w9, +0x10
        Arm64.exact(0xAA0803E0.toInt()), // +10 mov  x0, x8
        Arm64.BL,                        // +14
        Arm64.exact(0xF94002A8.toInt()), // +18 ldr  x8, [x21]
        Arm64.exact(0xB4000274.toInt()), // +1C cbz  x20, +0x4c
        Arm64.exact(0xF9405D08.toInt()), // +20 ldr  x8, [x8, #0xb8]
        Arm64.adrp(21),                  // +24
        Arm64.exact(0x12000273),         // +28 and  w19, w19, #1
        Arm64.exact(0xAA1403E0.toInt()), // +2C mov  x0, x20
        Arm64.anyOf(                     // +30 ldp  s0, s1, [x8] -> ldp s1, s0, [x20, #0x38]
            Arm64.exact(0x2D400500),
            Arm64.exact(LDP_S1_S0_X20_0X38),
        ),
        Arm64.ldrX(21, 21),              // +34
        Arm64.exact(0x2A1303E1),         // +38 mov  w1, w19
        Arm64.exact(0xAA1F03E2.toInt()), // +3C mov  x2, xzr
        Arm64.BL,                        // +40 bl   SetScreenResolutionPlat
        Arm64.exact(0xF94002A0.toInt()), // +44 ldr  x0, [x21]
        Arm64.BL,                        // +48
        Arm64.exact(0xB40000E0.toInt()), // +4C cbz  x0, +0x1c
        Arm64.exact(0x2A1303E1),         // +50 mov  w1, w19
        Arm64.exact(0xA9424FF4.toInt()), // +54 ldp  x20, x19, [sp, #0x20]
        Arm64.exact(0xA94157F6.toInt()), // +58 ldp  x22, x21, [sp, #0x10]
        Arm64.exact(0xAA1F03E2.toInt()), // +5C mov  x2, xzr
        Arm64.exact(0xF84307FE.toInt()), // +60 ldr  x30, [sp], #0x30
        Arm64.B,                         // +64 b    Plat.SceneManager.SetCanvasMatch
    ),
)

// ---------------------------------------------------------------------------
// Optional non-live menu/room resolution signature
// ---------------------------------------------------------------------------

/**
 * `Cute.QualityManager.LimitResolution()` (v11.7.0 RVA 0x05071BDC, file offset 0x0506DBDC).
 *
 * Opt-in: NOPs out both `> 1280.0f` branches so `_gameResolution = _deviceResolution` is preserved
 * without downscaling menus, home, and room scenes.
 */
private val LIMIT_RESOLUTION_SIG = Arm64Signature(
    name = "Cute.QualityManager.LimitResolution",
    knownOffset = 0x0506DBDCL,
    pattern = listOf(
        Arm64.exact(0xF9401C08.toInt()), // +00 ldr  x8, [x0, #0x38]
        Arm64.exact(0xBD403C00.toInt()), // +04 ldr  s0, [x0, #0x3c]
        Arm64.exact(0x52A89409),         // +08 mov  w9, #0x44a00000 (1280.0f)
        Arm64.exact(0x1E270122),         // +0C fmov s2, w9
        Arm64.exact(0x1E270101),         // +10 fmov s1, w8
        Arm64.exact(0x1E222020),         // +14 fcmp s1, s2
        Arm64.exact(0xF9002008.toInt()), // +18 str  x8, [x0, #0x40]
        Arm64.anyOf(                     // +1C b.gt +0x18 -> nop
            Arm64.exact(0x540000CC),
            Arm64.exact(Arm64.NOP),
        ),
        Arm64.exact(0x52A89408),         // +20 mov  w8, #0x44a00000
        Arm64.exact(0x1E270102),         // +24 fmov s2, w8
        Arm64.exact(0x1E222000),         // +28 fcmp s0, s2
        Arm64.anyOf(                     // +2C b.gt +0x08 -> nop
            Arm64.exact(0x5400004C),
            Arm64.exact(Arm64.NOP),
        ),
        Arm64.exact(Arm64.RET),          // +30 ret
        Arm64.exact(0x52A89408),         // +34 mov  w8, #0x44a00000
        Arm64.exact(0x1E270103),         // +38 fmov s3, w8
        Arm64.exact(0x1E211863),         // +3C fdiv s3, s3, s1
    ),
)

internal data class HighResolutionConfig(
    val photoStudioScale: String = "1x",
    val unlockRichGraphics: Boolean = true,
    val removeLetterbox: Boolean = true,
    val unlockStarlightSpotResolution: Boolean = true,
    val unlockMenuResolution: Boolean = false,
)

internal fun applyHighResolution(
    file: RandomAccessFile,
    config: HighResolutionConfig,
    skipKnownOffsets: Boolean = false,
) {
    val photoScaleInsn = when (config.photoStudioScale) {
        "1x" -> FMOV_S3_1_0
        "1.5x" -> FMOV_S3_1_5
        "2x" -> FMOV_S3_2_0
        else -> throw PatchException("Unsupported Photo Studio scale: ${config.photoStudioScale}")
    }

    val signatures = buildList {
        add(GET_STRETCH_RESOLUTION_SIG)
        add(GET_STRETCH_RESOLUTION_GALLERY_PS_SIG)
        add(GET_GALLERY_PS_RESOLUTION_SIG)
        if (config.unlockRichGraphics) {
            add(CHECK_GPU_QUALITY_SIG)
            add(CHECK_RICH_MODE_ANDROID_SIG)
            add(IS_ENABLE_RICH_RESOLUTION_SIG)
        }
        if (config.removeLetterbox) {
            add(UI_MANAGER_CALC_LETTER_BOX_SIG)
            add(UI_MANAGER_AWAKE_SIG)
            add(LIVE_UTILS_CALC_CAMERA_RECT_SIG)
            add(LIVE_UTILS_CALC_CAMERA_RECT_VERTICAL_SIG)
        }
        if (config.unlockStarlightSpotResolution) {
            add(PLAT_GALLERY_PS_RE_SET_RESOLUTION_SIG)
            add(PLAT_LIVE_VR_SET_RESOLUTION_SIG)
            add(PLAT_SCENE_CONTROLLER_SET_RESOLUTION_SIG)
        }
        if (config.unlockMenuResolution) {
            add(LIMIT_RESOLUTION_SIG)
        }
    }

    val elf = Elf64Map.parse(file)
    val offsets = resolveSignatures(file, elf, signatures, skipKnownOffsets = skipKnownOffsets)

    // 1. Core 3D Live & Photo Studio resolution unlock
    file.writeWordsLE(
        offsets.getValue(GET_STRETCH_RESOLUTION_SIG),
        MOVZ_W0_65536F,
        FMOV_S0_W0,
        Arm64.RET,
    )
    file.writeWordsLE(
        offsets.getValue(GET_STRETCH_RESOLUTION_GALLERY_PS_SIG),
        MOVZ_W0_65536F,
        FMOV_S0_W0,
        Arm64.RET,
    )

    val galleryPsOff = offsets.getValue(GET_GALLERY_PS_RESOLUTION_SIG)
    file.writeWordsLE(galleryPsOff + 0x08L, B_PLUS_0X0C)
    file.writeWordsLE(galleryPsOff + 0x18L, photoScaleInsn, FMUL_S1_S1_S3)
    file.writeWordsLE(galleryPsOff + 0x24L, FMUL_S0_S2_S3, Arm64.NOP)
    file.writeWordsLE(galleryPsOff + 0x34L, Arm64.NOP)

    // 2. Rich graphics & GPU tier
    if (config.unlockRichGraphics) {
        val gpuOff = offsets.getValue(CHECK_GPU_QUALITY_SIG)
        // Preserve the exact _gpuQualityLevel field offset from `str wzr/w8, [x19, #off]`.
        val existingStr = file.readWordLE(gpuOff + 0x0CL)
        val strW8GpuLevel = (existingStr and 0xFFFFFFE0.toInt()) or 8
        file.writeWordsLE(
            gpuOff + 0x08L,
            MOV_W8_3,
            strW8GpuLevel,
            LDP_X20_X19_SP_0X10,
            LDP_X30_X21_SP_0X20,
            Arm64.RET,
        )
        file.writeWordsLE(offsets.getValue(CHECK_RICH_MODE_ANDROID_SIG), MOV_W0_2, Arm64.RET)
        file.writeWordsLE(offsets.getValue(IS_ENABLE_RICH_RESOLUTION_SIG), MOV_W0_1, Arm64.RET)
    }

    // 3. Letterbox / ultrawide camera rect removal
    if (config.removeLetterbox) {
        file.writeWordsLE(offsets.getValue(UI_MANAGER_CALC_LETTER_BOX_SIG) + 0x10L, FMOV_S0_1_0)
        file.writeWordsLE(offsets.getValue(UI_MANAGER_AWAKE_SIG) + 0x10L, FMOV_S0_1_0)
        file.writeWordsLE(offsets.getValue(LIVE_UTILS_CALC_CAMERA_RECT_SIG), MOV_W0_WZR, Arm64.RET)
        file.writeWordsLE(offsets.getValue(LIVE_UTILS_CALC_CAMERA_RECT_VERTICAL_SIG), MOV_W0_WZR, Arm64.RET)
    }

    // 4. Starlight Spot (Plat) native resolution
    if (config.unlockStarlightSpotResolution) {
        file.writeWordsLE(
            offsets.getValue(PLAT_GALLERY_PS_RE_SET_RESOLUTION_SIG) + 0x1CL,
            FMOV_S0_S8,
            FMOV_S1_S8,
        )
        file.writeWordsLE(offsets.getValue(PLAT_LIVE_VR_SET_RESOLUTION_SIG) + 0x20L, B_PLUS_0X2C)
        file.writeWordsLE(
            offsets.getValue(PLAT_SCENE_CONTROLLER_SET_RESOLUTION_SIG) + 0x30L,
            LDP_S1_S0_X20_0X38,
        )
    }

    // 5. Optional non-live menu/room resolution unlock
    if (config.unlockMenuResolution) {
        val limitOff = offsets.getValue(LIMIT_RESOLUTION_SIG)
        file.writeWordsLE(limitOff + 0x1CL, Arm64.NOP)
        file.writeWordsLE(limitOff + 0x2CL, Arm64.NOP)
    }

    logger.info(
        "Applied High resolution patch (${offsets.size} functions patched, " +
            "photoStudioScale=${config.photoStudioScale}, " +
            "richGraphics=${config.unlockRichGraphics}, " +
            "removeLetterbox=${config.removeLetterbox}, " +
            "starlightSpot=${config.unlockStarlightSpotResolution}, " +
            "menuResolution=${config.unlockMenuResolution})"
    )
}

@Suppress("unused")
val highResolutionPatch = patch(
    name = "High resolution",
    description = "Unlocks native device rendering resolution and 3D Rich graphics quality for " +
        "3D Live, MV, Photo Studio, and Starlight Spot, and optionally removes ultrawide and " +
        "vertical letterboxing.",
) {
    compatibleWith(COMPATIBILITY_DERESUTE)

    val photoStudioScale by stringOption(
        key = "photoStudioScale",
        default = "1x",
        values = mapOf(
            "1x (Native)" to "1x",
            "1.5x" to "1.5x",
            "2x" to "2x",
        ),
        title = "Photo Studio resolution scale",
        description = "Resolution multiplier applied in classic Photo Studio (GetGalleryPsResolution). " +
            "Higher scales increase GPU and memory usage.",
        required = true,
    ) { it == "1x" || it == "1.5x" || it == "2x" }

    val unlockRichGraphics by booleanOption(
        key = "unlockRichGraphics",
        default = true,
        title = "Unlock 3D Rich & GPU quality tier",
        description = "Forces GPU quality to Level 4 (prevents 0.5x half-resolution fallback on " +
            "unlisted GPUs), marks 3D Rich as recommended, and enables the High Resolution UI option.",
        required = true,
    )

    val removeLetterbox by booleanOption(
        key = "removeLetterbox",
        default = true,
        title = "Remove letterboxing",
        description = "Removes 16:9 / 3:4 black bars and ultrawide Hor- FOV cropping across UI, " +
            "3D Live, MV, Vertical Live, and Photo Studio.",
        required = true,
    )

    val unlockStarlightSpotResolution by booleanOption(
        key = "unlockStarlightSpotResolution",
        default = true,
        title = "Unlock Starlight Spot resolution",
        description = "Unlocks native resolution in Starlight Spot (Photo Studio Re, Live VR, and " +
            "3D Spot scenes) while keeping 4K/8K screenshot scaling and VR stereo mode intact.",
        required = true,
    )

    val unlockMenuResolution by booleanOption(
        key = "unlockMenuResolution",
        default = false,
        title = "Unlock non-live menu/room resolution",
        description = "Removes the 1280px cap in home, room, and menu scenes (QualityManager.LimitResolution). " +
            "Off by default because 2D UI assets target 720p and higher menu resolution uses more battery.",
        required = true,
    )

    execute {
        if (listApkEntries(LIBIL2CPP).isEmpty()) {
            throw PatchException(
                "$LIBIL2CPP is not in this APK. Patch the full arm64-v8a app (all splits merged), not base.apk alone."
            )
        }

        val config = HighResolutionConfig(
            photoStudioScale = photoStudioScale!!,
            unlockRichGraphics = unlockRichGraphics!!,
            removeLetterbox = removeLetterbox!!,
            unlockStarlightSpotResolution = unlockStarlightSpotResolution!!,
            unlockMenuResolution = unlockMenuResolution!!,
        )

        val library = resourceFile(LIBIL2CPP)
        RandomAccessFile(library, "rw").use { file ->
            applyHighResolution(file, config)
        }
    }
}
