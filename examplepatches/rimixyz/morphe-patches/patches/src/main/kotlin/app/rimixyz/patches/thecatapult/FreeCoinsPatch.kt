package app.rimixyz.patches.thecatapult

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THECATAPULT
import app.rimixyz.patches.shared.verifyTarget
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Packs de Coins (dinheiro real) creditados sem compra.
 *
 * O grant genuíno mora no IL2CPP: cada botão da loja chama um wrapper
 * `Unity_PurchaiseIAP.Buy_*coins` que carrega o SKU estático e faz
 * tail-call para `Buy_ProductID` (abre o fluxo do Play). Concluída a
 * compra, `ProcessPurchase` casa o produto e chama `Buy_Coins(amount)`
 * → `NewDataController.AddMoney`.
 *
 * Este patch reescreve os quatro wrappers (e o `Buy_no_ads`) no
 * `libil2cpp.so` do split arm64: entram com a quantia em `w1` e saltam
 * direto para `Buy_Coins` (ou `Bouth_ADS` no no-ads), pulando o fluxo do
 * Play por inteiro. Nada de recibo fabricado: o BillingClient nem é
 * acionado. Endereços validados por disassembly capstone do .so exato
 * v1.4.1 (SHA-256 fac3fbf0358e00179ba632b86aeab1b46002c0c390ddf1b6035482af011029b5);
 * cada escrita confere antes as palavras esperadas do wrapper e falha
 * alto se o build divergir.
 *
 * Protótipo manual equivalente testado no LDPlayer (2026-12-07): taps nos
 * packs creditaram 115000 persistidos sem diálogo de pagamento. A escrita
 * via `resourceFile(..., copy = false)` no split é o spike deste patch —
 * se o merge do bundle não aplicar a troca, o teste no aparelho denuncia
 * (saldo continua 0).
 *
 * Efeito colateral fiel ao caminho real: o tail de `Buy_Coins` roda igual
 * (refresh de UI + `Bouth_ADS`), então comprinhas de coins também ligam
 * o estado no-ads, como no jogo original. `PaidEventAfterPurchase`
 * (analytics) não dispara — telemetria fora de escopo.
 *
 * Sem PairIP nesta build. Evidência: disassembly completo em
 * The-Catapult-20261207-140943/analysis/04-coins-grant.md.
 */
@Suppress("unused")
val freeCoinsInTheCatapultPatch = patch(
    name = "Free coins",
    description = "Makes the real-money coin packs (1,000 / 5,000 / 15,000 / 100,000) free: tapping a pack credits the coins locally without opening the Play billing flow. Pinned to the analyzed v1.4.1 build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_THECATAPULT)

    execute {
        verifyTarget(COMPATIBILITY_THECATAPULT)

        val soFile = resourceFile("lib/arm64-v8a/libil2cpp.so")
        val bytes = soFile.readBytes()
        patchCoinWrappers(bytes)
        soFile.writeBytes(bytes)
    }
}

// Endereços virtuais (base de carga 0) resolvidos via CodeRegistration do
// libil2cpp.so v1.4.1 — ver análise. Índices de instrução dentro do wrapper
// (0x48 bytes = 18 instruções): 14 = ldr x8,[x8,#0xb8], 15 = ldr x1,[x8,#slot],
// 17 = b Buy_ProductID.
private const val BUY_COINS_VA = 0x16609acL
private const val BOUTH_ADS_VA = 0x1660b60L
private const val LDR_X8_B8 = 0xF9405D08.toInt()
private const val NOP = 0xD503201F.toInt()

private data class CoinWrapper(
    val va: Long,
    val amount: Int?,
    val slotLdr: Int,
)

private val COIN_WRAPPERS = listOf(
    CoinWrapper(0x165fd7cL, 1000, 0xF9401501.toInt()),
    CoinWrapper(0x166004cL, 5000, 0xF9401901.toInt()),
    CoinWrapper(0x1660094L, 15000, 0xF9401D01.toInt()),
    CoinWrapper(0x16600dcL, 100000, 0xF9402101.toInt()),
    CoinWrapper(0x1660124L, null, 0xF9402501.toInt()),
)

private fun patchCoinWrappers(bytes: ByteArray) {
    val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    check(bytes.size >= 64 && buf.get(4).toInt() == 2 && buf.get(5).toInt() == 1) {
        "TheCatapult: libil2cpp.so não é ELF64 LE"
    }
    val phOff = buf.getLong(32)
    val phEntSize = buf.getShort(54).toInt()
    val phNum = buf.getShort(56).toInt()

    data class Segment(val offset: Long, val vaddr: Long, val fileSize: Long)

    val segments = (0 until phNum).mapNotNull { i ->
        val p = (phOff + i * phEntSize).toInt()
        if (buf.getInt(p) == 1) {
            Segment(buf.getLong(p + 8), buf.getLong(p + 16), buf.getLong(p + 32))
        } else {
            null
        }
    }
    check(segments.isNotEmpty()) { "TheCatapult: PT_LOAD não encontrado no libil2cpp.so" }

    fun vaToOffset(va: Long): Int {
        val seg = segments.firstOrNull { va in it.vaddr until it.vaddr + it.fileSize }
            ?: error("TheCatapult: VA 0x${va.toString(16)} fora dos segmentos carregáveis")
        return (seg.offset + (va - seg.vaddr)).toInt()
    }

    fun readU32(off: Int): Int = buf.getInt(off)
    fun writeU32(off: Int, word: Int) {
        buf.putInt(off, word)
    }

    fun encodeBranch(pc: Long, target: Long): Int =
        0x14000000 or (((target - pc) / 4) and 0x3FFFFFF).toInt()

    for (wrapper in COIN_WRAPPERS) {
        val base = vaToOffset(wrapper.va)
        val ldrX8Off = base + 14 * 4
        val ldrX1Off = base + 15 * 4
        val tailOff = base + 17 * 4

        check(readU32(ldrX8Off) == LDR_X8_B8 && readU32(ldrX1Off) == wrapper.slotLdr) {
            "TheCatapult: wrapper em 0x${wrapper.va.toString(16)} diverge do build v1.4.1 " +
                "(ldr x8=0x${readU32(ldrX8Off).toUInt().toString(16)}, ldr x1=0x${readU32(ldrX1Off).toUInt().toString(16)})"
        }
        check((readU32(tailOff) ushr 26) == 0x05) {
            "TheCatapult: tail-call inesperado no wrapper 0x${wrapper.va.toString(16)}"
        }

        val amount = wrapper.amount
        if (amount == null) {
            writeU32(ldrX1Off, NOP)
            writeU32(tailOff, encodeBranch(wrapper.va + 17 * 4, BOUTH_ADS_VA))
        } else if (amount <= 0xFFFF) {
            writeU32(ldrX1Off, 0x52800000 or (amount shl 5) or 1)
            writeU32(tailOff, encodeBranch(wrapper.va + 17 * 4, BUY_COINS_VA))
        } else {
            writeU32(ldrX8Off, 0x52800000 or ((amount and 0xFFFF) shl 5) or 1)
            writeU32(ldrX1Off, 0x72A00000 or (((amount ushr 16) and 0xFFFF) shl 5) or 1)
            writeU32(tailOff, encodeBranch(wrapper.va + 17 * 4, BUY_COINS_VA))
        }
    }
}
