package app.morphe.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Dependência interna do tema AMOLED (sem nome: não é opção do usuário).
// Os ícones de "Meus pedidos" são PNGs remotos de traço preto carregados via
// Glide por EquityServicesAdapter.loadImageWithRetry — sobre o fundo cinza
// eles somem. As URLs dos quatro glifos terminam em img1.png..img4.png
// (confirmado via Frida no aparelho, 2026-12-27; os UUIDs não contêm "img").
// Quando a URL casa, aplicamos o filtro cinza claro SRC_IN na ImageView
// ANTES do load (o ImageView reaplica o filtro ao drawable que o Glide
// entrega); nos demais casos limpamos o filtro, porque holders são
// reciclados entre serviços (coloridos) e pedidos.
// Registradores: o método tem .locals 2, v0/v1 livres na entrada.
// ============================================================================

private val ORDER_ICON_TINT_SMALI = """
    if-eqz p2, :no_tint
    const-string v0, "img1.png"
    invoke-virtual {p2, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v0
    if-nez v0, :do_tint
    const-string v0, "img2.png"
    invoke-virtual {p2, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v0
    if-nez v0, :do_tint
    const-string v0, "img3.png"
    invoke-virtual {p2, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v0
    if-nez v0, :do_tint
    const-string v0, "img4.png"
    invoke-virtual {p2, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v0
    if-eqz v0, :no_tint
    :do_tint
    const v0, 0xffe8e8e8
    sget-object v1, Landroid/graphics/PorterDuff${'$'}Mode;->SRC_IN:Landroid/graphics/PorterDuff${'$'}Mode;
    invoke-virtual {p1, v0, v1}, Landroid/widget/ImageView;->setColorFilter(ILandroid/graphics/PorterDuff${'$'}Mode;)V
    goto :tint_done
    :no_tint
    invoke-virtual {p1}, Landroid/widget/ImageView;->clearColorFilter()V
    :tint_done
"""

@Suppress("unused")
val yooseeEquityOrderIconTintPatch = bytecodePatch {
    compatibleWith(YOOSEE_COMPATIBILITY)

    execute {
        EquityIconLoadFingerprint.method.addInstructionsWithLabels(0, ORDER_ICON_TINT_SMALI)
    }
}
