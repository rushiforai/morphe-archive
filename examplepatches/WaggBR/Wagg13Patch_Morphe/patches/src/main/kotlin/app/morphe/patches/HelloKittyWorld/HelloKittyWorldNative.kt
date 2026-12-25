package app.morphe.patches.hellokittyworld

import app.morphe.patcher.patch.PatchException

// Ferramentas para editar instrucoes AArch64 dentro do libil2cpp.so (8.7, arm64-v8a).
//
// O libil2cpp.so e Unity IL2CPP (sem simbolos C++ exportados; as funcoes foram recuperadas
// com Il2CppDumper + Kuna, RVAs do dump.cs). As assinaturas sao o inicio exato de cada
// funcao alvo no binario da 8.7, verificadas unicas nos 78 MB (findUnique exige exatamente
// uma ocorrencia e, senao, o patch aborta em vez de escrever no lugar errado).
// File offset = RVA - 0x4000 neste binario.
//
// Idempotencia: o Morphe aplica sempre a partir do APK original (o bundle e reconstruido a
// cada apply), e os dois patches deste app tocam funcoes disjuntas, entao findUnique sobre a
// assinatura original e a propria guarda de versao/estado: se a assinatura nao existir, o
// patch aborta com PatchException em vez de escrever.

internal const val HK_LIB = "lib/arm64-v8a/libil2cpp.so"

// Moeda exibida/considerada disponivel depois do patch (analogo do "Infinite sun" do PvZFree).
internal const val HK_FREE_CURRENCY_AMOUNT = 999_999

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
            if (found != -1) throw PatchException("HelloKitty: $what signature is not unique.")
            found = i
        }
        i++
    }
    if (found == -1) throw PatchException("HelloKitty: $what signature not found (wrong game version?).")
    return found
}

internal fun ByteArray.writeWords(at: Int, vararg words: Int) {
    if (at < 0 || at + words.size * 4 > size) {
        throw PatchException("HelloKitty: replacement at 0x${at.toString(16)} exceeds $size bytes")
    }
    var p = at
    for (word in words) {
        this[p] = word.toByte()
        this[p + 1] = (word ushr 8).toByte()
        this[p + 2] = (word ushr 16).toByte()
        this[p + 3] = (word ushr 24).toByte()
        p += 4
    }
}

// Localiza a assinatura (UNICA) e sobrescreve o inicio da funcao com o replacement.
// Bounds checados antes de escrever (patcher-notes §17).
internal fun ByteArray.patchFunction(sig: ByteArray, what: String, replacement: IntArray) {
    val at = findUnique(sig, what)
    writeWords(at, *replacement)
}

// Codificacao das poucas instrucoes AArch64 que os patches precisam (mesmas formulas do
// PvzFreeNative, conferidas com llvm-mc).
internal object A64 {
    val RET = 0xD65F03C0L.toInt()
    val MOV_W0_1 = 0x52800020 // mov w0, #1
    val MOV_W0_0 = 0x52800000 // mov w0, #0

    fun movzW(rd: Int, imm16: Int) = 0x52800000 or (imm16 shl 5) or rd
    fun movkWHigh(rd: Int, imm16: Int) = 0x72A00000 or (imm16 shl 5) or rd

    // w<rd> = value (0..Int.MAX_VALUE) em duas instrucoes (movz + movk lsl#16)
    fun loadW(rd: Int, value: Int) = intArrayOf(movzW(rd, value and 0xFFFF), movkWHigh(rd, value ushr 16))
}

// --- Assinaturas (inicio exato de cada funcao, unicas no libil2cpp.so 8.7) ---

// IAPService.IsOwned(string) @ RVA 0x21279FC — HashSet.Contains(GetBaseProductId(id))
internal val SIG_IS_OWNED = hex("fe57bea9f44f01a9154e01d0a8865239")
// CurrencyManager.HasCurrency(string) @ RVA 0x3CB5C18 — amount > 0
internal val SIG_HAS_CURRENCY = hex("fe0f1ff87efeff97c00000b4081840b9")
// CurrencyManager.GetCurrencyAmount(string) @ RVA 0x3CB5C3C — GameCurrencyData.+0x18
internal val SIG_GET_CURRENCY_AMOUNT = hex("fe0f1ff875feff97800000b4001840b9")
// CurrencyManager.SubstractCurrency(string, int) @ RVA 0x3CB5C60 — tail-call AddCurrency(-n)
internal val SIG_SUBSTRACT_CURRENCY = hex("e203024be3031faae4031faae5031f2a")
// AdsManager.IsInterstitialReady(bool) @ RVA 0x3C90A70
internal val SIG_IS_INTERSTITIAL_READY = hex("fe57bea9f44f01a9157300b0a89a4939")
// AdsManager.IsRewardedVideoReady() @ RVA 0x3C914E4
internal val SIG_IS_REWARDED_VIDEO_READY = hex("fe4fbfa91373009068b24939c8000037")
// AdsManager.IsIronSourceRewardLoaded() @ RVA 0x3C91424 — primeiros 16 bytes sao compartilhados
// AdsManager.IsIronSourceInterstitialLoaded() @ RVA 0x3C91484 com o par; assinatura estendida
// ate o byte 21 (divergencia 0xaa vs 0xae no ldr do campo estatico).
internal val SIG_IS_IRONSOURCE_REWARD_LOADED = hex("fe0f1ef8f44f01a913730090345900f068aa493994")
internal val SIG_IS_IRONSOURCE_INTERSTITIAL_LOADED = hex("fe0f1ef8f44f01a913730090345900f068ae493994")
// AdsManager.IsBannerEnabled() @ RVA 0x3C90494
internal val SIG_IS_BANNER_ENABLED = hex("fe0f1ff8081040f9880000b400b54039")
// AdsManager.ShowBanner() @ RVA 0x3C90B60
internal val SIG_SHOW_BANNER = hex("fe0f1ff8081040f9880100b408b54039")