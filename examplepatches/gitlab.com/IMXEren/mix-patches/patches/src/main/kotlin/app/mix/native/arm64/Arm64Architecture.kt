/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native.arm64

import app.mix.native.NativeArchitecture
import app.mix.native.NativeOpcode

/** AArch64 backend metadata and semantic instruction encoder. */
object Arm64Architecture : NativeArchitecture {
    override val abi = "arm64-v8a"
    override val elfMachine = 183

    override fun encode(opcode: NativeOpcode, address: Long): ByteArray = when (opcode) {
        NativeOpcode.RETURN -> byteArrayOf(0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())

        // mov w0, #0  (MOVZ W0, #0 = 0x52800000, little-endian).
        NativeOpcode.MOV_ZERO -> byteArrayOf(0x00, 0x00, 0x80.toByte(), 0x52)
    }
}
