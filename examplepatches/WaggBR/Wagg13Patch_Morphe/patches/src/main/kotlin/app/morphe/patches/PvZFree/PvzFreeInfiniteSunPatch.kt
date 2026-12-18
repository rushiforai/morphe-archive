package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.rawResourcePatch

// Plants vs. Zombies FREE 3.19.0 - sol infinito.
//
// Todo o sol vive em Board::mSunMoney (int em Board+0x58C4) e passa por quatro pontos:
//   Board::InitLevel()          grava o sol inicial (50, 150 na primeira aventura...)
//   Board::AddSunMoney(int)     soma ao pegar um sol e limita em 9990
//   Board::TakeSunMoney(int)    desconta o custo da planta; retorna bool
//   Board::CanTakeSunMoney(int) diz se da para pagar; retorna bool
//
// Como o binario e -O0, cada funcao tem um corpo linear e leaf-safe para ser reescrito:
//   - AddSunMoney: em vez de somar, grava o valor escolhido no campo (sem teto de 9990).
//     Pegar sol continua "funcionando", so que o saldo nunca passa nem cai do valor.
//   - TakeSunMoney / CanTakeSunMoney: viram "return true" (sem descontar, sempre pode pagar).
//   - InitLevel: os dois ramos de sol inicial 150 e 50 (fase normal e primeira aventura)
//     passam a gravar o valor escolhido, entao a partida ja comeca cheia.
//     Modos especiais (Last Stand, I, Zombie, Whack-a-Zombie, etc.) ficam como estao;
//     neles o sol so "enche" na primeira vez que se pega um sol.
// A trava de 9990 e o aviso de conquista com 8000+ ficam de fora porque AddSunMoney e
// reescrita por inteiro.
//
// Assinaturas: inicio exato de cada funcao na libpvz.so 3.19.0 (arm64-v8a).
internal val ADD_SUN_MONEY = hex(
    "ffc300d1fd7b02a9fd830091a0831ff8a1431fb8a8835ff8e80700f9ac435fb889188bd2ea0308aa4b01098b6a0140b9",
)
private val TAKE_SUN_MONEY = hex(
    "ff0301d1fd7b03a9fdc30091a0031ff8a1c31eb8a0035ff8e00700f9a8c35eb8e81b00b988188bd2086868b8e81700b9",
)
private val CAN_TAKE_SUN_MONEY = hex(
    "ffc300d1fd7b02a9fd830091e00b00f9e10f00b9e00b40f9e80f40b9e80b00b988188bd2086868b8e80700b9",
)
// Dois ramos consecutivos de Board::InitLevel: sol 150 (primeira aventura) e sol 50 (padrao).
// (INIT_LEVEL_START_SUN agora e compartilhado em PvzFreeNative.kt)

@Suppress("unused")
val pvzFreeInfiniteSunPatch = rawResourcePatch(
    name = "Infinite sun",
    description = "Every level starts with a huge amount of sun that never goes up or down, " +
        "so you can plant anything at any time.",
    default = true,
) {
    val sunAmount by intOption(
        key = "sunAmount",
        default = 99_999,
        values = mapOf(
            "99,999" to 99_999,
            "9,999" to 9_999,
        ),
        title = "Sun amount",
        description = "How much sun you have during a level.",
        required = true,
    ) { it != null && it in 1..Int.MAX_VALUE }

    compatibleWith(PVZ_FREE_COMPATIBILITY)
    dependsOn(pvzFreeFixNotificationPatch)

    execute {
        val amount = sunAmount!!
        val lib = get(PVZ_LIB) ?: throw PatchException("PvZ: $PVZ_LIB not found.")
        val bytes = lib.readBytes()
        val load = A64.loadW(8, amount)

        val fn = bytes.findOriginalSunMoneyFunction()
        if (bytes.hasCustomSunValuePatchAt(fn)) {
            throw PatchException(PVZ_SUN_PATCH_CONFLICT_MESSAGE)
        }

        // Board::AddSunMoney(this = x0, amount = w1): this->mSunMoney = valor; return
        bytes.writeWords(
            fn,
            A64.movX(9, SUN_MONEY_OFFSET), load[0], load[1], A64.strWReg(8, 0, 9), A64.RET,
        )

        // Board::TakeSunMoney / CanTakeSunMoney: return true, sem descontar nada.
        bytes.writeWords(
            bytes.findUnique(TAKE_SUN_MONEY, "Board::TakeSunMoney"),
            A64.MOV_W0_1, A64.RET,
        )
        bytes.writeWords(
            bytes.findUnique(CAN_TAKE_SUN_MONEY, "Board::CanTakeSunMoney"),
            A64.MOV_W0_1, A64.RET,
        )

        // Board::InitLevel: x9 = this e x10 = 0x58C4 ja estao carregados em cada ramo;
        // trocamos "mov w8,#imm; str" por "movz; movk; str" (o "b" seguinte era um salto
        // para a proxima instrucao, entao a sequencia cabe sem mexer em mais nada).
        val init = bytes.findUnique(INIT_LEVEL_START_SUN, "Board::InitLevel start sun")
        val store = A64.strWReg(8, 9, 10)
        bytes.writeWords(init + 0x08, load[0], load[1], store) // ramo 150
        bytes.writeWords(init + 0x1C, load[0], load[1], store) // ramo 50

        lib.writeBytes(bytes)
    }
}
