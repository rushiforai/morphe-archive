package app.dimen.patches.deresute.framerate

import app.dimen.patches.deresute.shared.Arm64
import app.dimen.patches.deresute.shared.Arm64Signature
import app.dimen.patches.deresute.shared.Constants.COMPATIBILITY_DERESUTE
import app.dimen.patches.deresute.shared.Constants.LIBIL2CPP
import app.dimen.patches.deresute.shared.Elf64Map
import app.dimen.patches.deresute.shared.resolveSignatures
import app.dimen.patches.deresute.shared.writeWordsLE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.RandomAccessFile
import java.util.logging.Logger

private val logger = Logger.getLogger("DeresuteUnlockFrameRatePatch")

private const val SET_TARGET_FRAME_RATE_ICALL = "UnityEngine.Application::set_targetFrameRate(System.Int32)"

/** `mov w0, w19`, original argument register copy in `Application.set_targetFrameRate`. */
private const val MOV_W0_W19 = 0x2A1303E0

/** `mov w19, w0`, original parameter save in `Stage.GalleryPsUtil.ChangeTargetFps`. */
private const val MOV_W19_W0 = 0x2A0003F3

/** Float constants passed to `CySpring.SetAttenuationFactor(fps, 1.7f, 2.05f)`. */
private const val FLOAT_1_7_BITS = 0x3FD9999A
private const val FLOAT_2_05_BITS = 0x40033333

/**
 * `UnityEngine.Application.set_targetFrameRate(int value)` (v11.7.0 RVA 0x07B19D40, file offset 0x07B15D40).
 *
 * Every frame rate write in the game flows through this icall wrapper. Replacing `mov w0, w19`
 * at `+0x2C` with `movz w0, #fps` forces all scenes (menus, room, commu, 3D/2D live, MV, Photo
 * Studio, Starlight Spot) to run at the selected target frame rate while updating Unity's native
 * `Application.targetFrameRate` so `get_targetFrameRate()` stays consistent.
 */
private val SET_TARGET_FRAME_RATE_SIG = Arm64Signature(
    name = "UnityEngine.Application.set_targetFrameRate",
    knownOffset = 0x07B15D40L,
    pattern = listOf(
        Arm64.exact(0xF81E0FFE.toInt()), // +00 str  x30, [sp, #-0x20]!
        Arm64.exact(0xA9014FF4.toInt()), // +04 stp  x20, x19, [sp, #0x10]
        Arm64.adrp(20),                  // +08 adrp x20, #cache_page
        Arm64.ldrX(1, 20),               // +0C ldr  x1, [x20, #cache_off]
        Arm64.exact(0x2A0003F3),         // +10 mov  w19, w0
        Arm64.exact(0xB50000C1.toInt()), // +14 cbnz x1, +0x18
        Arm64.adrp(0),                   // +18 adrp x0, #icall_name_page
        Arm64.addX(0, 0),                // +1C add  x0, x0, #icall_name_off
        Arm64.BL,                        // +20 bl   il2cpp_resolve_icall
        Arm64.exact(0xAA0003E1.toInt()), // +24 mov  x1, x0
        Arm64.strX(0, 20),               // +28 str  x0, [x20, #cache_off]
        Arm64.anyOf(                     // +2C mov  w0, w19  (patched -> movz w0, #fps)
            Arm64.exact(MOV_W0_W19),
            Arm64.movzWAny(0),
        ),
        Arm64.exact(0xA9414FF4.toInt()), // +30 ldp  x20, x19, [sp, #0x10]
        Arm64.exact(0xF84207FE.toInt()), // +34 ldr  x30, [sp], #0x20
        Arm64.exact(0xD61F0020.toInt()), // +38 br   x1
    ),
    extraCheck = { file, elf, offset ->
        val va = elf.decodeAdrpAdd(file, offset + 0x18L)
        va != null && elf.matchesCStringAt(file, va, SET_TARGET_FRAME_RATE_ICALL)
    },
)

/**
 * `Stage.GalleryPsUtil.ChangeTargetFps(int targetFps)` (v11.7.0 RVA 0x03841030, file offset 0x0383D030).
 *
 * Unlike `Director.Update()` (which reads `Application.get_targetFrameRate()`), classic Photo
 * Studio passes its `targetFps` argument (`w19`) directly to `CySpring.SetAttenuationFactor`.
 * Replacing `mov w19, w0` at `+0x18` with `movz w19, #fps` keeps skirt/hair spring physics in
 * sync with the unlocked frame rate.
 */
private val GALLERY_PS_CHANGE_TARGET_FPS_SIG = Arm64Signature(
    name = "Stage.GalleryPsUtil.ChangeTargetFps",
    knownOffset = 0x0383D030L,
    pattern = listOf(
        Arm64.exact(0xA9BE57FE.toInt()), // +00 stp  x30, x21, [sp, #-0x20]!
        Arm64.exact(0xA9014FF4.toInt()), // +04 stp  x20, x19, [sp, #0x10]
        Arm64.adrp(21),                  // +08
        Arm64.adrp(20),                  // +0C
        Arm64.ldrb(8, 21),               // +10
        Arm64.ldrX(20, 20),              // +14
        Arm64.anyOf(                     // +18 mov  w19, w0  (patched -> movz w19, #fps)
            Arm64.exact(MOV_W19_W0),
            Arm64.movzWAny(19),
        ),
        Arm64.tbnz(8, 0),                // +1C
        Arm64.adrp(0),                   // +20
        Arm64.ldrX(0, 0),                // +24
        Arm64.BL,                        // +28
        Arm64.adrp(0),                   // +2C
        Arm64.ldrX(0, 0),                // +30
        Arm64.BL,                        // +34
        Arm64.exact(0x52800028),         // +38 mov  w8, #1
        Arm64.strb(8, 21),               // +3C
        Arm64.exact(0xF9400280.toInt()), // +40 ldr  x0, [x20]
        Arm64.adrp(20),                  // +44
        Arm64.exact(0xB940E008.toInt()), // +48 ldr  w8, [x0, #0xe0]
        Arm64.ldrX(20, 20),              // +4C
        Arm64.cbnzW(8),                  // +50
        Arm64.BL,                        // +54
        Arm64.exact(0x2A1303E0),         // +58 mov  w0, w19
        Arm64.exact(0xAA1F03E1.toInt()), // +5C mov  x1, xzr
        Arm64.BL,                        // +60 bl   Application.set_targetFrameRate
        Arm64.exact(0xF9400280.toInt()), // +64 ldr  x0, [x20]
        Arm64.exact(0xB940E008.toInt()), // +68 ldr  w8, [x0, #0xe0]
        Arm64.cbnzW(8),                  // +6C
        Arm64.BL,                        // +70
        Arm64.adrp(8),                   // +74
        Arm64.adrp(9),                   // +78
        Arm64.ldrS(1, 8),                // +7C ldr  s1, [x8, #1.7f]
        Arm64.ldrS(2, 9),                // +80 ldr  s2, [x9, #2.05f]
        Arm64.exact(0x1E220260),         // +84 scvtf s0, w19
        Arm64.exact(0xA9414FF4.toInt()), // +88 ldp  x20, x19, [sp, #0x10]
        Arm64.exact(0xAA1F03E0.toInt()), // +8C mov  x0, xzr
        Arm64.exact(0xA8C257FE.toInt()), // +90 ldp  x30, x21, [sp], #0x20
        Arm64.B,                         // +94 b    CySpring.SetAttenuationFactor
    ),
    extraCheck = { file, elf, offset ->
        val vaSpring = elf.decodeAdrpLdrS(file, offset + 0x74L, offset + 0x7CL)
        val vaGravity = elf.decodeAdrpLdrS(file, offset + 0x78L, offset + 0x80L)
        vaSpring != null && elf.matchesFloatBitsAt(file, vaSpring, FLOAT_1_7_BITS) &&
            vaGravity != null && elf.matchesFloatBitsAt(file, vaGravity, FLOAT_2_05_BITS)
    },
)

internal fun applyUnlockFrameRate(
    file: RandomAccessFile,
    fps: Int,
    skipKnownOffsets: Boolean = false,
) {
    val elf = Elf64Map.parse(file)
    val offsets = resolveSignatures(
        file = file,
        elf = elf,
        signatures = listOf(SET_TARGET_FRAME_RATE_SIG, GALLERY_PS_CHANGE_TARGET_FPS_SIG),
        skipKnownOffsets = skipKnownOffsets,
    )

    val setFpsOff = offsets.getValue(SET_TARGET_FRAME_RATE_SIG) + 0x2CL
    file.writeWordsLE(setFpsOff, Arm64.movzW(0, fps))

    val galleryFpsOff = offsets.getValue(GALLERY_PS_CHANGE_TARGET_FPS_SIG) + 0x18L
    file.writeWordsLE(galleryFpsOff, Arm64.movzW(19, fps))

    logger.info(
        "Unlocked frame rate to $fps FPS " +
            "(set_targetFrameRate@0x${setFpsOff.toString(16)}, " +
            "GalleryPsUtil.ChangeTargetFps@0x${galleryFpsOff.toString(16)})"
    )
}

@Suppress("unused")
val unlockFrameRatePatch = patch(
    name = "Unlock frame rate",
    description = "Unlocks the frame rate limit across menus, 3D/2D live stages, MVs, and Photo Studio " +
        "and synchronizes Photo Studio spring physics to the selected frame rate. " +
        "Values above 60 FPS require a high-refresh-rate display.",
) {
    compatibleWith(COMPATIBILITY_DERESUTE)

    val targetFrameRate by intOption(
        key = "targetFrameRate",
        default = 120,
        values = mapOf(
            "60 FPS" to 60,
            "90 FPS" to 90,
            "120 FPS" to 120,
            "144 FPS" to 144,
        ),
        title = "Target frame rate",
        description = "Target frame rate applied globally via Application.targetFrameRate. " +
            "Choose 60 FPS on a 60 Hz display.",
        required = true,
    ) { it != null && it in 60..240 }

    execute {
        val fps = targetFrameRate!!

        if (listApkEntries(LIBIL2CPP).isEmpty()) {
            throw PatchException(
                "$LIBIL2CPP is not in this APK. Patch the full arm64-v8a app (all splits merged), not base.apk alone."
            )
        }

        val library = resourceFile(LIBIL2CPP)
        RandomAccessFile(library, "rw").use { file ->
            applyUnlockFrameRate(file, fps)
        }
    }
}
