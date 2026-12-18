package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.rawResourcePatch

// Plants vs. Zombies FREE 3.19.0 - valor configuravel de sol.
//
// Diferente do "Infinite sun" (que trava o saldo num valor fixo), este patch permite
// escolher quanto de sol cada partida comeca (startingSun) e quanto cada sol coletado
// adiciona (sunPerPickup). O teto de 9990 do jogo e respeitado pelos validadores.
// (INIT_LEVEL_START_SUN e compartilhado em PvzFreeNative.kt)
//
// Opcoes: intOption com required=false e validator que ACEITA null. O campo numerico da UI
// chama setValue(null) ao ser apagado; com required=true isso lancava
// ValueRequiredException e o validator antigo ({ it != null && ... }) lancava
// ValueValidationException. A UI entao restaurava o ultimo valor valido ("5"), que ficava
// colado na frente de qualquer numero digitado (100 -> 510). Com required=false e null
// aceito, o campo pode ficar vazio durante a edicao e o execute usa o default.
// Nao trocar para stringOption: o CLI -O converte numeros para Integer e rejeita o valor.

@Suppress("unused")
val pvzFreeCustomSunPatch = rawResourcePatch(
    name = "Custom sun value",
    description = "Sets the starting sun and the amount each sun pickup adds.",
    default = false,
) {
    val startingSun by intOption(
        key = "startingSun",
        default = 50,
        title = "Starting sun",
        description = "How much sun each level starts with (0..9990).",
        required = false,
    ) { it == null || it in 0..9990 }

    val sunPerPickup by intOption(
        key = "sunPerPickup",
        default = 25,
        title = "Sun per pickup",
        description = "How much sun each collected sun adds (1..9990).",
        required = false,
    ) { it == null || it in 1..9990 }

    compatibleWith(PVZ_FREE_COMPATIBILITY)
    dependsOn(pvzFreeFixNotificationPatch)

    execute {
        val start = startingSun ?: 50
        val pickup = sunPerPickup ?: 25
        if (start !in 0..9990) throw PatchException("PvZ: invalid startingSun.")
        if (pickup !in 1..9990) throw PatchException("PvZ: invalid sunPerPickup.")
        val lib = get(PVZ_LIB) ?: throw PatchException("PvZ: $PVZ_LIB not found.")
        val bytes = lib.readBytes()

        val fn = bytes.findOriginalSunMoneyFunction()
        if (bytes.hasInfiniteSunPatchAt(fn)) {
            throw PatchException(PVZ_SUN_PATCH_CONFLICT_MESSAGE)
        }

        // Board::AddSunMoney +0x1C: movz/movk w12 (pickup), mov x9,#0x58C4, add x11,x8,x9
        // Usa x8 (this, carregado em +0x14) direto: a instrucao original "mov x10,x8" em +0x24
        // e sobrescrita por este bloco de 4 palavras, entao x10 nao pode ser usado.
        // 0x8B09010B = add x11,x8,x9,LSL #0 (imm6=0). NUNCA 0x8B09910B: imm6=36 = LSL #36,
        // que soma 0x58C4<<36 ao this e gera SIGSEGV em "ldr w10,[x11]".
        val load12 = A64.loadW(12, pickup)
        bytes.writeWords(fn + 0x1C, load12[0], load12[1], 0xD28B1889.toInt(), 0x8B09010B.toInt())

        // Board::InitLevel: ambos os ramos de sol inicial passam a gravar startingSun.
        val init = bytes.findUnique(INIT_LEVEL_START_SUN, "Board::InitLevel start sun")
        val store = A64.strWReg(8, 9, 10)
        val load8 = A64.loadW(8, start)
        bytes.writeWords(init + 0x08, load8[0], load8[1], store)
        bytes.writeWords(init + 0x1C, load8[0], load8[1], store)

        lib.writeBytes(bytes)
    }
}
