package app.morphe.patches.pinterest

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.pinterest.PinterestCompatibility.PINTEREST

// ============================================================================
// VERSÕES: analisado no Pinterest 14.47.0; a classe e o método existem, com a mesma forma, na 14.44,
// 14.45 e 14.46 (conferido no DEX). Testado em aparelho no Poco X6 (garnet), Pinterest 14.47.0;
// para 14.44-14.46 só a forma no DEX foi conferida, sem teste em aparelho.
//
// A barra de navegação flutuante (FloatingBottomNavBar, classe de nome limpo, um LinearLayout) é uma
// faixa larga; os botões (casa, busca, perfil) são views filhas com fundo próprio. Por isso o patch NÃO
// troca o fundo da barra: ele só avisa a extensão quando a barra entra na tela. A extensão procura, em
// tempo de execução, as views filhas com fundo visível e tamanho de botão e coloca o "vidro" nelas
// (desfoque do conteúdo atrás + fundo original translúcido + brilho e borda de luz). Quando o app troca
// o fundo de um botão (ex.: mudar de aba), a extensão aplica o vidro de novo.
// Sem depender de nomes ofuscados dos botões: a busca é feita pela estrutura de Views.
//
// O "expo glass effect" (GlassView) do Expo é uma API só do iOS 26. O Android não tem equivalente
// nativo de desfoque do que fica atrás de uma View, por isso o visual é recriado na extensão.
//
// Âncoras: só a classe com nome limpo e a assinatura pública onAttachedToWindow().
// ============================================================================

private const val EXT = "Lapp/morphe/extension/pinterest/GlassNavBar;"
private const val BAR = "Lcom/pinterest/navigation/view/FloatingBottomNavBar;"
private const val CONTEXT_MENU = "Lcom/pinterest/ui/menu/ContextMenuView;"

private object BarAttachedFingerprint : Fingerprint(
    definingClass = BAR,
    name = "onAttachedToWindow",
    returnType = "V",
    parameters = listOf(),
)

// Menu circular de long-press do pin: ContextMenuView.a(List) é o método de exibição — limpa a
// lista anterior, adiciona os itens (ContextMenuItemView) e calcula as posições em arco; é ele
// que recebe a lista final de itens já pronta. Conferido no smali 14.47.0
// (smali_classes7/com/pinterest/ui/menu/ContextMenuView.smali:450, fim em :1167).
// Registradores: método de instância, p0 = this (a própria ContextMenuView, uma View).
// O método tem .locals 18, então p0 = v18: fora dos 4 bits do invoke-static comum
// ("Invalid register: v18. Must be between v0 and v15") — por isso invoke-static/range.
// A injeção vai na entrada; a extensão adia a busca dos itens para o preDraw, quando eles já
// foram adicionados e medidos. Se a âncora não bater, o fingerprint falha alto no apply.
private object ContextMenuShowFingerprint : Fingerprint(
    definingClass = CONTEXT_MENU,
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)

@Suppress("unused")
val pinterestGlassNavBarPatch = bytecodePatch(
    // Título e descrição visíveis ao usuário: sempre em inglês, simples e curtos.
    name = "Glass navigation bar",
    description = "Gives the bottom navigation buttons a frosted glass look.",
) {
    // Estilo do vidro da barra: dropdown (stringOption COM values vira StringDropdown no
    // Manager, mesmo padrão de PvZFreeFastRechargePatch). "Separate buttons" (padrão) = vidro
    // em cada botão, como o patch original; "Single pill" = vidro único no contêiner dos botões.
    val glassStyle by stringOption(
        key = "glassStyle",
        default = "separate",
        values = mapOf(
            "Separate buttons" to "separate",
            "Single pill" to "pill",
        ),
        title = "Glass style",
        description = "Separate buttons: glass on each navigation button. Single pill: one glass pill behind all buttons.",
        required = true,
    ) { it == "separate" || it == "pill" }

    compatibleWith(PINTEREST)

    // OBRIGATÓRIO: leva a classe GlassNavBar para o APK (mesmo caminho dos outros patches do Pinterest).
    extendWith("extensions/extension.mpe")

    execute {
        // Liga a busca dos botões e a captura do desfoque quando a barra entra na tela.
        // p0 = a própria barra (FloatingBottomNavBar é uma View). O estilo escolhido só troca
        // a entrada da extensão; o ponto de injeção é o mesmo.
        val style = glassStyle ?: "separate"
        val entry = if (style == "pill") "onAttachedPill" else "onAttached"
        BarAttachedFingerprint.method.addInstructions(0, "invoke-static { p0 }, $EXT->$entry(Landroid/view/View;)V")

        // Vidro nos itens do menu de long-press do pin (independente do estilo da barra).
        // p0 = a própria ContextMenuView (ver ContextMenuShowFingerprint).
        ContextMenuShowFingerprint.method.addInstructions(0, "invoke-static/range { p0 .. p0 }, $EXT->onContextMenuShown(Landroid/view/View;)V")
    }
}
