package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption

// Plants vs. Zombies FREE 3.19.0 - recarga das cartas.
//
// Plant::GetRefreshTime(SeedType, SeedType) devolve o tempo de recarga (em ticks) de uma
// carta. Quem chama: SeedPacket::WasPlanted (ao plantar), SeedPacket::SetPacketType e
// SeedChooserScreen::CloseSeedChooser, que gravam o valor em SeedPacket::mRefreshTime.
// SeedPacket::Update faz mRefreshCounter++ e libera a carta quando counter > mRefreshTime,
// entao tempo 0 libera a carta no tick seguinte.
//
// A funcao tem dois caminhos que terminam em
//     bl GetPlantDefinition ; str x0,[sp(,#8)] ; ldr x8,[sp(,#8)] ; ldr w8,[x8,#0x1c] ; stur w8,[x29,#-4]
// (0x1c = campo "refresh time" da definicao da planta). Nos dois, as tres instrucoes depois
// do bl sao reescritas para "mov x8,x0 ; ldr w8,[x8,#0x1c] ; mov w8,wzr", e o
// stur original grava o resultado. Tamanho e fluxo da funcao nao mudam.
//
// Opcao: stringOption COM values (presets) vira um StringDropdown na UI - o usuario escolhe
// entre os dois rotulos, sem precisar digitar nenhum numero. "Tempo Original" nao altera o
// binario. intOption (usado antes) sempre renderiza um campo numerico, mesmo com values.
//
// Assinatura: a funcao inteira (148 bytes) na libpvz.so 3.19.0 arm64-v8a.
private val GET_REFRESH_TIME = hex(
    "ffc300d1fd7b02a9fd830091a0831fb8a1431fb8a0835fb8618a4a948000003601000014bfc31fb8" +
        "17000014a8835fb808c10071a101005401000014a8435fb8080500312001005401000014a0435fb8" +
        "fb824a94e00700f9e80740f9081d40b9a8c31fb808000014a0835fb8f4824a94e00300f9e80340f9" +
        "081d40b9a8c31fb801000014a0c35fb8fd7b42a9ffc30091c0035fd6",
)

private const val MODE_INSTANT = "instant"
private const val MODE_ORIGINAL = "original"

@Suppress("unused")
val pvzFreeFastRechargePatch = rawResourcePatch(
    name = "Faster plant recharge",
    description = "Plants are ready again immediately, or keep the original recharge time.",
    default = true,
) {
    val rechargeMode by stringOption(
        key = "rechargeMode",
        default = MODE_INSTANT,
        values = mapOf(
            "Instantâneo" to MODE_INSTANT,
            "Tempo Original" to MODE_ORIGINAL,
        ),
        title = "Recharge time",
        description = "Instantâneo: a carta fica pronta no proximo tick. Tempo Original: sem alteracao.",
        required = true,
    ) { it == MODE_INSTANT || it == MODE_ORIGINAL }

    compatibleWith(PVZ_FREE_COMPATIBILITY)
    dependsOn(pvzFreeFixNotificationPatch)

    execute {
        val mode = rechargeMode ?: MODE_INSTANT
        if (mode != MODE_ORIGINAL) {
            val lib = get(PVZ_LIB) ?: throw PatchException("PvZ: $PVZ_LIB not found.")
            val bytes = lib.readBytes()
            val fn = bytes.findUnique(GET_REFRESH_TIME, "Plant::GetRefreshTime")

            // caminho A (tipo de semente "imitater"): offsets 0x54..0x5C; caminho B: 0x70..0x78
            bytes.writeWords(fn + 0x54, A64.MOV_X8_X0, A64.LDR_W8_X8_0x1C, A64.MOV_W8_WZR)
            bytes.writeWords(fn + 0x70, A64.MOV_X8_X0, A64.LDR_W8_X8_0x1C, A64.MOV_W8_WZR)

            lib.writeBytes(bytes)
        }
    }
}
