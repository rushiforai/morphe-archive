package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.PatchException

// Ferramentas para editar instrucoes AArch64 dentro do libpvz.so (3.19.0, arm64-v8a).
//
// O libpvz.so exporta todos os simbolos C++ e foi compilado sem otimizacao (-O0), entao cada
// funcao do jogo tem um corpo previsivel e um endereco com nome (Board::AddSunMoney etc.).
// As assinaturas usadas pelos patches sao o inicio exato dessas funcoes, copiado do binario
// da 3.19.0; findUnique exige exatamente uma ocorrencia, senao o patch aborta em vez de
// escrever no lugar errado.

internal const val PVZ_LIB = "lib/arm64-v8a/libpvz.so"

internal const val PVZ_SUN_PATCH_CONFLICT_MESSAGE =
    "PvZ: Infinite sun and Custom sun value cannot be applied together."

internal val INIT_LEVEL_START_SUN = hex(
    "e92340f98a188bd2c812805228692ab806000014e92340f98a188bd24806805228692ab801000014",
)

// Campo Board::mSunMoney (int) no objeto Board.
internal const val SUN_MONEY_OFFSET = 0x58C4

internal fun hex(text: String): ByteArray =
    ByteArray(text.length / 2) { text.substring(it * 2, it * 2 + 2).toInt(16).toByte() }

internal fun ByteArray.findUnique(pattern: ByteArray, what: String): Int {
    var found = -1
    var i = 0
    while (i <= size - pattern.size) {
        var match = true
        var j = 0
        while (j < pattern.size) {
            if (this[i + j] != pattern[j]) {
                match = false
                break
            }
            j++
        }
        if (match) {
            if (found != -1) throw PatchException("PvZ: $what signature is not unique.")
            found = i
        }
        i++
    }
    if (found == -1) throw PatchException("PvZ: $what signature not found (wrong game version?).")
    return found
}

internal fun ByteArray.readWord(at: Int): Int =
    (this[at].toInt() and 0xFF) or
        ((this[at + 1].toInt() and 0xFF) shl 8) or
        ((this[at + 2].toInt() and 0xFF) shl 16) or
        ((this[at + 3].toInt() and 0xFF) shl 24)

internal fun ByteArray.writeWords(at: Int, vararg words: Int) {
    var p = at
    for (word in words) {
        this[p] = word.toByte()
        this[p + 1] = (word ushr 8).toByte()
        this[p + 2] = (word ushr 16).toByte()
        this[p + 3] = (word ushr 24).toByte()
        p += 4
    }
}

internal fun ByteArray.writePvzBl(sourceFileOffset: Int, targetFileOffset: Int) {
    writeWords(sourceFileOffset, A64.bl(sourceFileOffset, targetFileOffset))
}

internal fun ByteArray.requirePvzCodeCave(offset: Int, size: Int) {
    if (offset < 0 || offset + size > this.size) {
        throw PatchException("PvZ: PvZ code cave out of bounds.")
    }
    for (i in 0 until size) {
        if (this[offset + i] != 0.toByte()) {
            throw PatchException("PvZ: non-empty PvZ code cave.")
        }
    }
}

// Codificacao das poucas instrucoes AArch64 que os patches precisam (conferidas com llvm-mc).
internal object A64 {
    val RET = 0xD65F03C0L.toInt()
    val MOV_W0_1 = 0x52800020
    val MOV_W8_WZR = 0x2A1F03E8
    val MOV_X8_X0 = 0xAA0003E8L.toInt()
    val LDR_W8_X8_0x1C = 0xB9401D08L.toInt()
    val LSR_W8_W8_1 = 0x53017D08

    fun movX(rd: Int, imm16: Int) = 0xD2800000L.toInt() or (imm16 shl 5) or rd
    fun movzW(rd: Int, imm16: Int) = 0x52800000 or (imm16 shl 5) or rd
    fun movkWHigh(rd: Int, imm16: Int) = 0x72A00000 or (imm16 shl 5) or rd

    // str w<rt>, [x<rn>, x<rm>]
    fun strWReg(rt: Int, rn: Int, rm: Int) = 0xB8206800L.toInt() or (rm shl 16) or (rn shl 5) or rt

    // cmp w<reg>, #<imm>  (subs wzr, w<reg>, #imm)
    fun cmpW(reg: Int, imm: Int) = 0x7100001F or (imm shl 10) or (reg shl 5)

    // b.eq <byteOffset>  (PC-relative, byteOffset relative to this instruction)
    fun bEq(byteOffset: Int) = 0x54000000 or (((byteOffset / 4) and 0x7FFFF) shl 5)

    // mov w<rd>, w<rm>
    fun movW(rd: Int, rm: Int) = 0x2A0003E0 or (rm shl 16) or rd

    // ldr x<rt>, [sp, #<offset>]  (unsigned offset, multiple of 8)
    fun ldrXFromSp(rt: Int, offset: Int) = 0xF9400000.toInt() or ((offset / 8) shl 10) or (31 shl 5) or rt

    // ldr w<rt>, [x<rn>, #<offset>]  (unsigned offset, multiple of 4)
    fun ldrW(rt: Int, rn: Int, offset: Int) = 0xB9400000.toInt() or ((offset / 4) shl 10) or (rn shl 5) or rt

    // str w<rt>, [x<rn>, #<offset>]  (unsigned offset, multiple of 4)
    fun strW(rt: Int, rn: Int, offset: Int) = 0xB9000000.toInt() or ((offset / 4) shl 10) or (rn shl 5) or rt

    // bl from sourceFileOffset to targetFileOffset (shared +0x4000 bias cancels)
    fun bl(sourceFileOffset: Int, targetFileOffset: Int) =
        0x94000000.toInt() or (((targetFileOffset - sourceFileOffset) / 4) and 0x03FFFFFF)

    // w<rd> = value (0..Int.MAX_VALUE) em duas instrucoes
    fun loadW(rd: Int, value: Int) = intArrayOf(movzW(rd, value and 0xFFFF), movkWHigh(rd, value ushr 16))
}

// --- Sun patch conflict helpers ---

internal fun ByteArray.findOriginalSunMoneyFunction(): Int {
    return try {
        findUnique(ADD_SUN_MONEY, "Board::AddSunMoney")
    } catch (e: PatchException) {
        val knownOffset = 0x1ABD33C
        if (knownOffset >= 0 && knownOffset + 5 * 4 <= size &&
            (hasInfiniteSunPatchAt(knownOffset) || hasCustomSunValuePatchAt(knownOffset))
        ) {
            knownOffset
        } else {
            throw e
        }
    }
}

internal fun ByteArray.hasInfiniteSunPatchAt(functionOffset: Int): Boolean {
    if (functionOffset < 0 || functionOffset + 5 * 4 > size) return false
    val w0 = readWord(functionOffset)
    val w1 = readWord(functionOffset + 0x04)
    val w2 = readWord(functionOffset + 0x08)
    val w3 = readWord(functionOffset + 0x0C)
    val w4 = readWord(functionOffset + 0x10)
    return w0 == 0xD28B1889.toInt() &&
        (w1 and 0x1F) == 8 && (w1 and 0x7FE00000) == 0x52800000 &&
        (w2 and 0x1F) == 8 && (w2 and 0x7FE00000) == 0x72A00000.toInt() &&
        w3 == A64.strWReg(8, 0, 9) &&
        w4 == A64.RET
}

internal fun ByteArray.hasCustomSunValuePatch(): Boolean {
    return try {
        hasCustomSunValuePatchAt(findOriginalSunMoneyFunction())
    } catch (e: PatchException) {
        false
    }
}

internal fun ByteArray.hasCustomSunValuePatchAt(functionOffset: Int): Boolean {
    if (functionOffset < 0 || functionOffset + 0x1C + 4 * 4 > size) return false
    val o = functionOffset + 0x1C
    return (readWord(o) and 0x1F) == 12 &&
        (readWord(o + 0x04) and 0x1F) == 12 &&
        readWord(o + 0x08) == 0xD28B1889.toInt() &&
        readWord(o + 0x0C) == 0x8B09010B.toInt()
}
