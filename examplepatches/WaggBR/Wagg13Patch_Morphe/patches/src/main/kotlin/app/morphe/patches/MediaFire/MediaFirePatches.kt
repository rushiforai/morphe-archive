package app.morphe.patches.mediafire

import app.morphe.patcher.patch.resourcePatch

// Índices, tamanhos e hashes abaixo foram extraídos do bundle do MediaFire 5.9.18
// (desmontado com hermes-dec). HermesBundle.editFunction confere os três antes de gravar.

private const val IS_UPSELL_DENIED_PLATFORM = 11490 // "isUpsellDeniedPlatform", 48 bytes
private const val IS_UPSELL_DENIED_PLATFORM_SHA =
    "f25b54f823f27c741133dda49a30b6acdf15be0026c30fa87d9ac4d62bd80b11"

private const val SELECT_IS_PREMIUM = 8985 // seletor anônimo do Redux: user.group >= Pro, 77 bytes
private const val SELECT_IS_PREMIUM_SHA =
    "6fc0b2cfa57c3031608bd33eef9507243670d0779cc385cee40db152fd0a9c65"

private const val DARK_THEME = 8979 // "DarkTheme", 1725 bytes
private const val DARK_THEME_SHA =
    "49132fb7d2dafa77b2abbf8ffb5d3a04b680450f4bd54cc1fdae940507f603b0"

@Suppress("unused")
val mediaFireRemoveAdsPatch = resourcePatch(
    name = "Remove ads",
    description = "Removes the ads and upgrade pop-ups.",
    default = true,
) {
    compatibleWith(MEDIAFIRE_COMPATIBILITY)

    execute {
        // O app decide mostrar anúncio/upsell com Platform.isUpsellDeniedPlatform(): true nas
        // plataformas onde a loja proíbe vender dentro do app. Forçando "true", os 9 pontos que
        // a consultam param de mostrar: banner "Advertisement" do menu lateral (myfiles_pro /
        // myfiles_ultra), modal de upgrade por recurso, aviso de armazenamento cheio, etc.
        HermesBundle.edit(get(MEDIAFIRE_BUNDLE)) {
            editFunction(
                index = IS_UPSELL_DENIED_PLATFORM,
                name = "isUpsellDeniedPlatform",
                size = 48,
                sha256 = IS_UPSELL_DENIED_PLATFORM_SHA,
            ) { overwrite(HermesBundle.RETURN_TRUE) }
        }
    }
}

@Suppress("unused")
val mediaFireUnlockPremiumPatch = resourcePatch(
    name = "Unlock premium features",
    description = "Turns on the premium options inside the app. Limits set by your MediaFire account still apply.",
    default = true,
) {
    compatibleWith(MEDIAFIRE_COMPATIBILITY)

    execute {
        // O estado premium do app é o seletor Redux "isPremium" (app.user.group >= Pro).
        // Tudo que é liberado só para Pro no cliente lê esse seletor. Cotas e limites de
        // upload continuam sendo decididos pelo servidor, que não é afetado.
        HermesBundle.edit(get(MEDIAFIRE_BUNDLE)) {
            editFunction(
                index = SELECT_IS_PREMIUM,
                name = "",
                size = 77,
                sha256 = SELECT_IS_PREMIUM_SHA,
            ) { overwrite(HermesBundle.RETURN_TRUE) }
        }
    }
}

// Em cada par (offset, id antigo): offset é o do GetById dentro de DarkTheme que lê
// neutral.<cor> da paleta; o id da string da propriedade (u16, 4 bytes depois do opcode)
// passa a apontar para "black" e o índice de cache (1 byte antes) vai a 0. Só os fundos são trocados; bordas (neutral.dark), realces de
// foco/arraste/seleção e botões hover continuam como estavam para a interface não "sumir".
private const val STRING_ID_DARKER = 8212
private const val STRING_ID_DARK = 10351
private const val STRING_ID_BLACK = 14476
private const val OPCODE_GET_BY_ID = 55
private const val OPERAND_CACHE_INDEX = 3
private const val OPERAND_STRING_ID = 4
// Índice de cache 0 = cache de leitura desligado no Hermes. É obrigatório aqui: o Hermes
// aloca um slot de cache por NOME de propriedade e o cache só confere a classe oculta do
// objeto, não o nome. Trocando o nome sem zerar o slot, a leitura de "black" devolveria o
// valor em cache de "darker"/"dark" e nada mudaria na tela.
private const val CACHE_DISABLED = 0

private val AMOLED_EDITS = listOf(
    0x044 to STRING_ID_DARKER, // app.menu (barra lateral)
    0x1AE to STRING_ID_DARKER, // dialog.fill
    0x341 to STRING_ID_DARKER, // login.fill
    0x397 to STRING_ID_DARK,   // files.fill (fundo da lista de arquivos)
    0x3CC to STRING_ID_DARK,   // files.navigator.fill
    0x416 to STRING_ID_DARK,   // files.breadcrumbs.fill
    0x47F to STRING_ID_DARK,   // files.listItem.fill
    0x60B to STRING_ID_DARK,   // transfers.fill
)

@Suppress("unused")
val mediaFireAmoledThemePatch = resourcePatch(
    name = "AMOLED theme",
    description = "Makes dark mode pure black. Light mode stays the same.",
    default = true,
) {
    compatibleWith(MEDIAFIRE_COMPATIBILITY)

    execute {
        // O tema nativo do app é só "Light": o modo escuro inteiro é o objeto DarkTheme do JS,
        // montado a partir da paleta neutral (darker #1e232f, dark #282f3d, black #000000).
        // Mexer na paleta afetaria o LightTheme, que usa as mesmas chaves; por isso as trocas
        // são feitas só dentro de DarkTheme.
        HermesBundle.edit(get(MEDIAFIRE_BUNDLE)) {
            requireString(STRING_ID_DARKER, "darker")
            requireString(STRING_ID_DARK, "dark")
            requireString(STRING_ID_BLACK, "black")

            editFunction(
                index = DARK_THEME,
                name = "DarkTheme",
                size = 1725,
                sha256 = DARK_THEME_SHA,
            ) {
                for ((offset, oldId) in AMOLED_EDITS) {
                    check(u8(offset) == OPCODE_GET_BY_ID && u16(offset + OPERAND_STRING_ID) == oldId) {
                        "DarkTheme: instrução inesperada em 0x${offset.toString(16)}"
                    }
                    putU8(offset + OPERAND_CACHE_INDEX, CACHE_DISABLED)
                    putU16(offset + OPERAND_STRING_ID, STRING_ID_BLACK)
                }
            }
        }
    }
}
