/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * re-derived for Telegraph (Graph Messenger) 13.4.6.2.
 *
 * O libtmessages.49.so confere o certificado da APK em duas rotinas ARM64:
 *  - 0x167f7b8 (antiga stringTableKeyDerivation): deriva as chaves que
 *    decifram 38 strings nativas a partir do SHA-256 do certificado.
 *  - 0x1680324 (antiga certificateComparison): compara o hash do certificado
 *    com o digest stock embutido (ofuscado) e grava o veredito que libera o
 *    bloco principal de processamento em 0xcce1a0.
 *
 * Em 13.4.6.2 os padrões antigos mudaram: esta classe localiza os novos
 * blocos (relatório report-native-certcheck.md §5) e força os dois buffers
 * de hash (H1/H2) a conterem o digest stock, preservando o flag byte vindo
 * de /proc/self/maps na derivação das chaves e pulando apenas as checagens
 * anti-tamper (fstat/canary).
 */
package app.morphe.patches.telegraph.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegraph.shared.Arm64
import app.morphe.patches.telegraph.shared.MaskedPattern
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val DIGEST_SIZE = 32
private const val KEY_DERIVATION_BLOCK_LENGTH = 0x10c
private const val NOP = 0xd503201f.toInt()
private const val RET = 0xd65f03c0.toInt()

private val OR_OPS = listOf(
    21 to 2,
    21 to 5,
    21 to 0xd,
    21 to 0x18,
    22 to 0x8,
    22 to 0xc,
    22 to 0x10,
    22 to 0x1d,
)

internal object NativeCertificateChecks {
    const val LIBRARY = "lib/arm64-v8a/libtmessages.49.so"

    // Âncora do bloco de derivação de chaves (0x167f98c na 13.4.6.2). 36 bytes únicos.
    private val keyDerivationBlock = MaskedPattern(
        "keyDerivationBlock",
        "a8 03 56 38 a9 16 40 39 e1 83 00 91 e2 03 1f aa e3 03 1f aa e4 03 1f aa " +
            "28 01 08 2a e5 03 1f aa a8 16 00 39",
    )

    // Site de chamada da comparação: add x0,x26,#0x38; BL; CBZ w0,<falha>;
    // ldur x9,[x29,#-0xc0]; ldur x8,[x29,#-0xb0]; mov w11,#... (0x16805b4 na 13.4.6.2).
    private val comparisonCallSite = MaskedPattern(
        "comparisonCallSite",
        "40 e3 00 91 ?? ?? ?? ?? ?? ?? ?? ?? a9 03 54 f8 a8 03 55 f8 ab 36 90 52",
    )

    fun spoofCertificateDigest(library: ByteArray, stockCertificateDigest: ByteArray) {
        if (stockCertificateDigest.size != DIGEST_SIZE) {
            throw PatchException("Stock certificate digest must be $DIGEST_SIZE bytes")
        }
        val code = ByteBuffer.wrap(library).order(ByteOrder.LITTLE_ENDIAN)

        patchKeyDerivation(code, library, keyDerivationBlock.singleIn(library), stockCertificateDigest)
        patchCertificateComparison(code, library, comparisonCallSite.singleIn(library), stockCertificateDigest)
    }

    /** Site A: substitui a orquestração de OR+fstat/canary por H1/H2 = stock digest. */
    private fun patchKeyDerivation(
        code: ByteBuffer,
        library: ByteArray,
        blockStart: Int,
        stockCertificateDigest: ByteArray,
    ) {
        val resumeAt = blockStart + KEY_DERIVATION_BLOCK_LENGTH
        if (resumeAt + 4 > library.size) {
            throw PatchException("keyDerivationBlock: resume address 0x${resumeAt.toString(16)} out of range")
        }
        val expectedResume = byteArrayOf(0xa8.toByte(), 0x03, 0x54, 0xf8.toByte())
        if (!library.copyOfRange(resumeAt, resumeAt + 4).contentEquals(expectedResume)) {
            throw PatchException("keyDerivationBlock: unexpected instructions at resume 0x${resumeAt.toString(16)}")
        }

        val digestIndex = 4 + OR_OPS.size * 3 + 1 + 1 // 30
        val digestAddress = blockStart + digestIndex * 4
        val words = ArrayList<Int>(digestIndex + 1)

        words.add(adr(8, digestAddress - blockStart))
        words.add(ldpQ0Q1(8))
        words.add(stpQ(21))
        words.add(stpQ(22))
        words.add(ldurb(9, 29, -0xa0))
        for ((register, offset) in OR_OPS) {
            words.add(ldrbUnsigned(10, register, offset))
            words.add(orrW(10, 10, 9))
            words.add(strbUnsigned(10, register, offset))
        }
        val branchPc = blockStart + words.size * 4
        words.add(Arm64.branch((resumeAt - branchPc) / Arm64.INSTRUCTION_BYTES))
        if (words.size != digestIndex) {
            throw PatchException("keyDerivationBlock: unexpected code length ${words.size}")
        }
        if (words.size * 4 + DIGEST_SIZE > KEY_DERIVATION_BLOCK_LENGTH) {
            throw PatchException("keyDerivationBlock: replacement overruns the block")
        }

        words.forEachIndexed { index, word -> code.putInt(blockStart + index * 4, word) }
        code.position(digestAddress)
        code.put(stockCertificateDigest)

        // Limpa o restante do bloco antigo (anti-tamper) que passou a ser inalcançável.
        var address = digestAddress + DIGEST_SIZE
        while (address < resumeAt) {
            code.putInt(address, NOP)
            address += Arm64.INSTRUCTION_BYTES
        }
    }

    /** Site B: desvia a checagem de assinatura para um gadget que força stock digest e retorna true. */
    private fun patchCertificateComparison(
        code: ByteBuffer,
        library: ByteArray,
        site: Int,
        stockCertificateDigest: ByteArray,
    ) {
        val callAddress = site + 4
        val cbzAddress = site + 8
        val callWord = code.getInt(callAddress)
        if (!Arm64.isBranchLink(callWord)) {
            throw PatchException("comparisonCallSite: expected BL at 0x${callAddress.toString(16)}")
        }
        val originalTarget = Arm64.branchLinkTarget(callWord, callAddress)
        if (originalTarget !in 0 until library.size) {
            throw PatchException("comparisonCallSite: BL target out of range")
        }

        val cbzWord = code.getInt(cbzAddress)
        if ((cbzWord and 0xff000000.toInt()) != 0x34000000 || (cbzWord and 0x1f) != 0) {
            throw PatchException("comparisonCallSite: expected 'cbz w0' at 0x${cbzAddress.toString(16)}")
        }
        val gadget = cbzAddress + signExtend(cbzWord ushr 5, 19) * 4
        if (gadget < 0 || gadget + 0x38 > library.size) {
            throw PatchException("comparisonCallSite: gadget target out of range")
        }
        if (code.getInt(gadget) != 0x5298a7e8.toInt()) {
            throw PatchException("comparisonCallSite: unexpected failure-block shape at 0x${gadget.toString(16)}")
        }

        // O código de falha 0x1680b6c..0x1680bc8 só é referenciado pelo CBZ acima.
        val gadgetWords = listOf(
            adr(8, 0x18),
            ldpQ0Q1(8),
            stpQ(0, 1, 19, 0),
            stpQ(0, 1, 20, 0),
            movzW(0, 1),
            RET,
        )
        gadgetWords.forEachIndexed { index, word -> code.putInt(gadget + index * 4, word) }
        code.position(gadget + gadgetWords.size * 4)
        code.put(stockCertificateDigest)

        code.putInt(callAddress, Arm64.branchLink((gadget - callAddress) / Arm64.INSTRUCTION_BYTES))
    }

    private fun adr(rd: Int, immBytes: Int): Int =
        0x10000000 or ((immBytes and 3) shl 29) or (((immBytes shr 2) and 0x7ffff) shl 5) or rd

    private fun ldpQ0Q1(rn: Int): Int = ldpQ0Q1(0, 1, rn, 0)

    private fun ldpQ0Q1(rt1: Int, rt2: Int, rn: Int, immUnits: Int): Int =
        0xad400000.toInt() or (immUnits shl 15) or (rt2 shl 10) or (rn shl 5) or rt1

    private fun stpQ(rn: Int): Int = stpQ(0, 1, rn, 0)

    private fun stpQ(rt1: Int, rt2: Int, rn: Int, immUnits: Int): Int =
        0xad000000.toInt() or (immUnits shl 15) or (rt2 shl 10) or (rn shl 5) or rt1

    private fun ldrbUnsigned(rt: Int, rn: Int, imm12: Int): Int =
        0x39400000 or (imm12 shl 10) or (rn shl 5) or rt

    private fun strbUnsigned(rt: Int, rn: Int, imm12: Int): Int =
        0x39000000 or (imm12 shl 10) or (rn shl 5) or rt

    private fun orrW(rd: Int, rn: Int, rm: Int): Int =
        0x2a000000 or (rm shl 16) or (rn shl 5) or rd

    private fun ldurb(rt: Int, rn: Int, imm9: Int): Int =
        0x38400000 or ((imm9 and 0x1ff) shl 12) or (rn shl 5) or rt

    private fun movzW(rd: Int, imm16: Int): Int =
        0x52800000 or ((imm16 and 0xffff) shl 5) or rd

    private fun signExtend(value: Int, bits: Int): Int =
        (value shl (Int.SIZE_BITS - bits)) shr (Int.SIZE_BITS - bits)
}
