/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// O desfoque das fotos é feito NO APARELHO: a imagem original é baixada e passa pelo decorador
// "decorate-image://?blurImage=true&blurRadius=N&originalUrl=..." (b.hdk). Quem liga é o setter
// ImageRequest-builder f.a(raio, boolean). Dos seis chamadores, dois recebem o boolean por
// parâmetro, vindo do modelo:
//  - UserCardComponent.o0(kgk$b, int, boolean z, bwa): raio 30, cartão de usuário (grade de curtidas/encontros).
//  - b.qsp.f0(kgk$b, boolean): raio 10 + escurecimento, cartão de foto "travada".
// O hook zera esse boolean no índice 0. O que NÃO é tocado: GalleryItemView (boolean fixo em 0),
// b.bt7 e b.g340 (desfoque decorativo de fundo/overlay), e o blur de conteúdo sensível do chat.
// Limite: se o servidor já mandar a URL da foto pré-borrada para quem não é Premium, não há o que
// desfazer no cliente; o patch só revela o que o app mesmo desfocava.
@Suppress("unused")
val badooShowPhotosPatch = bytecodePatch(
    name = "Show unblurred photos",
    description = "Turns off the on-device blur that Badoo applies to user card and locked photos.",
    default = true,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        // UserCardComponent.o0: p0=this, p1=kgk$b, p2=int, p3=boolean z, p4=bwa
        UserCardImageFingerprint.method.addInstructions(0, "const/4 p3, 0x0")
        // qsp.f0: p0=this, p1=kgk$b, p2=boolean
        DimmedPhotoCardFingerprint.method.addInstructions(0, "const/4 p2, 0x0")
    }
}
