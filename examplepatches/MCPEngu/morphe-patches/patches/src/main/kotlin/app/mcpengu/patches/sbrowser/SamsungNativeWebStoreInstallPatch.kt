package app.mcpengu.patches.sbrowser

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER

private const val LIBTERRACE = "lib/arm64-v8a/libterrace.so"

// WebstorePrivateBeginInstallWithManifest3Function, feature gate block (arm64, 31.0.2.63,
// Chrome/148.0.0.55, VA 0x4361394).
//
// The beginInstallWithManifest3 implementation checks the base::Feature
// "enable-download-webstore" (never enabled by default in Samsung Internet). When the
// feature is disabled, tbz branches to 0x43614d4 -> NotAllowlisted friction helper
// -> "User cancelled install" error and webstorePrivate.Result user_cancelled.
// Fallthrough at 0x43613ac (mov w0, #0x130) is the inlined enabled install path:
//
//   adrp x8, #0xad32000      88 4e 03 b0   (feature-singleton page)
//   adrp x1, #0x91c000       c1 2d fe f0   page of "enable-download-webstore"
//   add  x1, x1, #0x24a      21 28 09 91   -> the feature-name string
//   ldr  x0, [x8, #0xbc0]    00 e1 45 f9   feature singleton
//   bl   <feature check>     a3 14 84 94   returns w0, bit0 = enabled
//   tbz  w0, #0, <disabled>  60 09 00 36   disabled -> 0x43614d4 ("User cancelled install")
//   mov  w0, #0x130          00 26 80 52   (fallthrough = enabled install path)
//
// The patch replaces the tbz with NOP so the enabled fallthrough runs unconditionally.
// Same length (4 bytes); the disabled path stays intact for any other caller.
private val GUARD = intArrayOf(
    0x88, 0x4e, 0x03, 0xb0, // adrp x8, #0xad32000
    0xc1, 0x2d, 0xfe, 0xf0, // adrp x1, #0x91c000
    0x21, 0x28, 0x09, 0x91, // add  x1, x1, #0x24a
    0x00, 0xe1, 0x45, 0xf9, // ldr  x0, [x8, #0xbc0]
    0xa3, 0x14, 0x84, 0x94, // bl   <feature check>
    0x60, 0x09, 0x00, 0x36, // tbz  w0, #0, <disabled>
    0x00, 0x26, 0x80, 0x52, // mov  w0, #0x130
).map { it.toByte() }.toByteArray()

private val TBZ_OFFSET = 20
private val TBZ = intArrayOf(0x60, 0x09, 0x00, 0x36).map { it.toByte() }.toByteArray()

// DownloadCrx (webstore_installer.cc, arm64, 31.0.2.63, Chrome/148.0.0.55) contains a SECOND
// "enable-download-webstore" feature check that gates the download-URL construction (VA 0x43cac44):
//
//   adrp x8, #0xad32000      48 4b 03 90   (feature-singleton page)
//   adrp x1, #0x91c000       81 2a fe d0   page of "enable-download-webstore"
//   add  x1, x1, #0x24a      21 28 09 91   -> the feature-name string
//   ldr  x0, [x8, #0xbc0]    00 e1 45 f9   feature singleton
//   bl   <feature check>     77 6e 82 94   returns w0, bit0 = enabled
//   tbz  w0, #0, <off-path>  00 1e 00 36   disabled -> 0x43cb018
//   add  x8, sp, #0x180       (fallthrough = enabled -> URL with prodversion)
//
// The two paths build the same base URL and the same escaped x= value (id=…&installsource=…&uc), but only
// the ENABLED path appends "&prodversion=<version>". Without prodversion Google's update2/crx endpoint
// answers HTTP 204 ("Download interrupted").
//
// The patch rewrites the tbz into a NOP so the prodversion-bearing URL construction always runs:
//
//   tbz w0, #0, <off-path>   00 1e 00 36   ->   nop   1f 20 03 d5
//
// Same length (4 bytes). The disabled path stays intact for any other caller that reaches it.
private val GUARD_C = intArrayOf(
    0x48, 0x4b, 0x03, 0x90, // adrp x8, #0xad32000
    0x81, 0x2a, 0xfe, 0xd0, // adrp x1, #0x91c000
    0x21, 0x28, 0x09, 0x91, // add  x1, x1, #0x24a
    0x00, 0xe1, 0x45, 0xf9, // ldr  x0, [x8, #0xbc0]
    0x77, 0x6e, 0x82, 0x94, // bl   <feature check>
    0x00, 0x1e, 0x00, 0x36, // tbz  w0, #0, <off-path>
).map { it.toByte() }.toByteArray()

private val TBZ_C_OFFSET = 20
private val TBZ_C = intArrayOf(0x00, 0x1e, 0x00, 0x36).map { it.toByte() }.toByteArray()
private val NOP = intArrayOf(0x1f, 0x20, 0x03, 0xd5).map { it.toByte() }.toByteArray()

/**
 * Enables the native Chrome Web Store install flow in Samsung Internet.
 *
 * Samsung ships the complete Chromium webstorePrivate machinery (beginInstallWithManifest3,
 * completeInstall, the CRX downloader and the TinExtensionInstallDialogView confirmation
 * dialog) but gates the install behind the "enable-download-webstore" base::Feature, which
 * is never enabled: beginInstallWithManifest3 resolves user_cancelled and the store's own
 * install button can never complete. This patches both feature checks in `libterrace.so`
 * so the real install path and prodversion URL builder run unconditionally.
 */
@Suppress("unused")
internal val samsungNativeWebStoreInstallPatch = resourcePatch(
    description =
        "Enables the native Chrome Web Store install flow so extensions can be " +
            "installed from the store's own install button.",
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        val lib = get(LIBTERRACE, copy = true)
        if (!lib.isFile) {
            throw PatchException(
                "$LIBTERRACE not found in the APK; this patch only supports arm64-v8a builds.",
            )
        }

        val matches = NativeLibPatcher.findUpToTwoEach(lib, listOf(GUARD, GUARD_C))
        val index = NativeLibPatcher.requireUnique(
            matches,
            GUARD,
            "enable-download-webstore gate pattern not found in $LIBTERRACE; " +
                "the native layout changed for this Samsung Browser version.",
            "enable-download-webstore gate pattern is not unique in $LIBTERRACE; " +
                "refusing to patch an ambiguous match.",
        )
        val indexC = NativeLibPatcher.requireUnique(
            matches,
            GUARD_C,
            "DownloadCrx prodversion gate pattern not found in $LIBTERRACE; " +
                "the native layout changed for this Samsung Browser version.",
            "DownloadCrx prodversion gate pattern is not unique in $LIBTERRACE; " +
                "refusing to patch an ambiguous match.",
        )

        val tbz2At = index + TBZ_OFFSET
        val tbzAt = indexC + TBZ_C_OFFSET

        NativeLibPatcher.patchInPlace(lib) { ch ->
            val actual = NativeLibPatcher.readBytesAt(ch, tbz2At, 4)
            if (!actual.contentEquals(TBZ)) {
                throw PatchException(
                    "Expected tbz (" + TBZ.joinToString(" ") { "%02x".format(it) } +
                        ") at offset 0x${tbz2At.toString(16)} but found " +
                        actual.joinToString(" ") { "%02x".format(it) },
                )
            }
            val actualC = NativeLibPatcher.readBytesAt(ch, tbzAt, 4)
            if (!actualC.contentEquals(TBZ_C)) {
                throw PatchException(
                    "Expected tbz (" + TBZ_C.joinToString(" ") { "%02x".format(it) } +
                        ") at offset 0x${tbzAt.toString(16)} but found " +
                        actualC.joinToString(" ") { "%02x".format(it) },
                )
            }
            NativeLibPatcher.writeAt(ch, tbz2At, NOP)
            NativeLibPatcher.writeAt(ch, tbzAt, NOP)
        }
    }
}
