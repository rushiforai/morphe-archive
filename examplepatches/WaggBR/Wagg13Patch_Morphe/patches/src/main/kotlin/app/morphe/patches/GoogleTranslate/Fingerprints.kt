/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.googletranslate

import app.morphe.patcher.Fingerprint

// Só classes declaradas no AndroidManifest.xml mantêm o nome (o resto é R8: hwp, jmq, qsh...).

// protected final onCreate(Bundle): é a Activity da tela principal (home, histórico, barra de
// navegação inferior). Sem accessFlags: o Morphe exige igualdade exata e o método é protected final.
object TranslateActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/translate/TranslateActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// qsh.c(Context, qpo, okl): monta o mapa token->cor (yfx) do resolvedor de cores a partir do
// tema do contexto da APLICAÇÃO. É daqui que vêm as cores de superfície/container do Compose
// (a Activity não tem tema próprio no manifest, então mexer só no tema dela não tinha efeito).
// Gancho no fim do método, com o mapa já montado em qsh.b/qsg.b.
object TranslateColorSchemeFingerprint : Fingerprint(
    definingClass = "Lqsh;",
    name = "c",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lqpo;", "Lokl;"),
)
