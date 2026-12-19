package app.template.patches.mydialog.power

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD
import app.template.patches.shared.HERMES_BUNDLE_PATH
import app.template.patches.shared.hermesApply

/**
 * Removes the AI overlay FAB button itself — not just its menu.
 *
 * The FAB is the React Native component `FloatingWidget`: a 60x60 absolute
 * button (right: 15, bottom: 80 on Android) with a TouchableOpacity and the
 * server-driven item menu ("Help center" / "Request status" / "Chat with Dia").
 * The component renders UNCONDITIONALLY — its defaultProps are
 * {highlight: false, iconUrl: null}, so even with `fabConfig` = null it still
 * draws the button, and starving the config data (the old approach, see the
 * `fabItems`/`fabImage` renames below) only removed the menu. That is why the
 * button itself needs a bytecode-level kill.
 *
 * All edits run through the shared [hermesApply] (one magic-checked read, one
 * SHA-1 trailer recompute) in this order:
 *
 * 1. **Structural kill (the removal).** The first 4 bytes of the component's
 *    Hermes function body (function #29956 in the 18.7.3 bundle, 764 bytes,
 *    2 params, frame size 33, no exception handlers) are rewritten with
 *    `LoadConstNull r0; Ret r0` (opcodes 0x77/0x5C). The function component
 *    then returns null and React renders nothing. See [FloatingWidgetKill] for
 *    the verified anchor and its re-audit procedure.
 * 2. **Menu starvation (defence in depth).** "fabItems" -> "fabItem0" and
 *    "fabImage" -> "fabImag0": every `localConfig.fabItems`/`localConfig.fabImage`
 *    lookup resolves undefined, so the store's SET_FAB_CONFIG_OK dispatch is
 *    skipped and no menu data reaches the store even if the component kill is
 *    ever reverted.
 * 3. **Patch-id footer row.** "Device ID" (the side-menu footer row label) ->
 *    "ID ⚡5.4": the footer reads "ID ⚡<patch-version>: <device id>", surfacing
 *    the installed patch release. The app-version row is deliberately NOT
 *    touched — its values (config.appVersion/appBuildNo) feed every API request
 *    body, and polluting them risks server-side format checks. Bump the label
 *    text on each patch release.
 */
@Suppress("unused")
val myDialogRemoveAiFabPatch = patch(
    name = "Remove AI assistant FAB (+ footer patch id)",
    description = "Removes the AI overlay FAB button itself (not just its menu) from " +
        "every screen, and surfaces the Morphe patch version on the side-menu " +
        "footer (\"ID ⚡<version>\" next to the device id).",
    default = true,
) {
    category("Ads")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)

    execute {
        hermesApply(
            setOf(
                "fabItems" to "fabItem0",
                "fabImage" to "fabImag0",
                "Device ID" to "ID ⚡5.4",
            ).map { (from, to) ->
                from.toByteArray(Charsets.UTF_8) to to.toByteArray(Charsets.UTF_8)
            }.toSet(),
            "$HERMES_BUNDLE_PATH (MyDialog FAB removal)",
        ) { bytes ->
            try {
                FloatingWidgetKill.apply(bytes)
            } catch (e: IllegalStateException) {
                throw PatchException(
                    "$HERMES_BUNDLE_PATH: ${e.message} — the component's Hermes " +
                        "bytecode shape changed; re-audit with hbc-disassembler " +
                        "and refresh the FloatingWidgetKill fingerprint",
                    e,
                )
            }
        }
    }
}

/**
 * Locates and kills the `FloatingWidget` React component (the AI FAB button)
 * inside a Hermes bundle by overwriting its function body's first 4 bytes with
 * `LoadConstNull r0; Ret r0`.
 *
 * The anchor is the component body's opcode prefix as emitted by the 18.7.3
 * Metro/Hermes toolchain (hbc-disassembler pass over
 * assets/index.android.bundle, function #29956 "FloatingWidget", 764 bytes,
 * 2 params, frame size 33, no exception handlers):
 *
 * ```
 * 6c 08 01                      LoadParam r8, 1
 * 32 0c                         CreateEnvironment r12
 * 2a 0c 00 08                   StoreToEnvironment r12, 0, r8
 * 29 0f 00                      GetEnvironment r15, 0
 * 2e 00 0f 03                   LoadFromEnvironment r0, r15, 3
 * 36 02 00 01 ??                GetByIdShort r2, r0, 1, id?  ('useState')
 * 76 03                         LoadConstUndefined r3
 * 79 01                         LoadConstFalse r1
 * 53 02 02 03 01                Call2 r2, r2, r3, r1
 * 2e 04 0f 02                   LoadFromEnvironment r4, r15, 2
 * 36 01 04 02 ??                GetByIdShort r1, r4, 2, id?  ('default')
 * 6e 07 02                      LoadConstUInt8 r7, 2
 * 54 02 01 03 02 07             Call3 r2, r1, r3, r2, r7
 * 7a 01                         LoadConstZero r1
 * 49 10 02 01                   GetByVal r16, r2, r1
 * 2a 0c 01 10                   StoreToEnvironment r12, 1, r16
 * 6e 05 01                      LoadConstUInt8 r5, 1
 * 49 02 02 05                   GetByVal r2, r2, r5
 * 2a 0c 02 02                   StoreToEnvironment r12, 2, r2
 * 36 06 00 03 ??                GetByIdShort r6, r0, 3, id?  ('useRef')
 * 2e 02 0f 04                   LoadFromEnvironment r2, r15, 4
 * ```
 *
 * Re-audit procedure for a new fixture: `hbc-disassembler assets/index.android.bundle`,
 * grep for `FloatingWidget`, confirm the body still opens like the listing above,
 * and update the fingerprint if the toolchain reshaped the register allocation.
 * String-ids are wildcarded ([WILDCARD]) because they shift across bundles.
 * On the 18.7.3 fixture this matches exactly once (0x005CBB48); any other match
 * count fails closed rather than guessing.
 */
internal object FloatingWidgetKill {

    /** Sentinel for a wildcarded byte (the shifting Hermes string-ids). */
    const val WILDCARD = -1

    val PATTERN = intArrayOf(
        0x6c, 0x08, 0x01,
        0x32, 0x0c,
        0x2a, 0x0c, 0x00, 0x08,
        0x29, 0x0f, 0x00,
        0x2e, 0x00, 0x0f, 0x03,
        0x36, 0x02, 0x00, 0x01, WILDCARD,
        0x76, 0x03,
        0x79, 0x01,
        0x53, 0x02, 0x02, 0x03, 0x01,
        0x2e, 0x04, 0x0f, 0x02,
        0x36, 0x01, 0x04, 0x02, WILDCARD,
        0x6e, 0x07, 0x02,
        0x54, 0x02, 0x01, 0x03, 0x02, 0x07,
        0x7a, 0x01,
        0x49, 0x10, 0x02, 0x01,
        0x2a, 0x0c, 0x01, 0x10,
        0x6e, 0x05, 0x01,
        0x49, 0x02, 0x02, 0x05,
        0x2a, 0x0c, 0x02, 0x02,
        0x36, 0x06, 0x00, 0x03, WILDCARD,
        0x2e, 0x02, 0x0f, 0x04,
    )

    /** Byte offsets of every occurrence of [PATTERN] in [data]. */
    fun find(data: ByteArray): List<Int> {
        val hits = ArrayList<Int>(1)
        val m = PATTERN.size
        var i = 0
        val n = data.size
        outer@ while (i <= n - m) {
            for (j in 0 until m) {
                val p = PATTERN[j]
                if (p != WILDCARD && data[i + j] != p.toByte()) {
                    i++
                    continue@outer
                }
            }
            hits.add(i)
            i++
        }
        return hits
    }

    /**
     * Overwrites the matched function body's first 4 bytes with
     * `LoadConstNull r0; Ret r0`. Throws [IllegalStateException] unless the
     * pattern matches exactly once (fail closed).
     */
    fun apply(data: ByteArray) {
        val hits = find(data)
        when (hits.size) {
            1 -> {}
            0 -> throw IllegalStateException(
                "FloatingWidget body pattern not found — re-audit with hbc-disassembler " +
                    "and refresh the FloatingWidgetKill fingerprint",
            )
            else -> throw IllegalStateException(
                "FloatingWidget body pattern matched ${hits.size} times, expected exactly 1",
            )
        }
        val at = hits[0]
        data[at] = 0x77      // LoadConstNull
        data[at + 1] = 0x00  // r0
        data[at + 2] = 0x5c  // Ret
        data[at + 3] = 0x00  // r0
    }
}