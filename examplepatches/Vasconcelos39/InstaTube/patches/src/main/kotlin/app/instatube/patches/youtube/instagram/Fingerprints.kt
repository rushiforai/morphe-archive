/*
 * Fingerprints da barra inferior do YouTube (PivotBar).
 *
 * Adaptados do Morphe Patches (GPLv3):
 * https://github.com/MorpheApp/morphe-patches
 * arquivo patches/src/main/kotlin/app/morphe/patches/youtube/misc/navigation/Fingerprints.kt
 * Copyright 2026 Morphe. Originalmente derivado do ReVanced
 * (https://github.com/ReVanced/revanced-patches).
 *
 * Este arquivo é distribuído sob a GPLv3, como o original. Ver LICENSE e NOTICE.
 */
package app.instatube.patches.youtube.instagram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/** A barra inferior do YouTube. O nome desta classe não é ofuscado. */
internal const val PIVOT_BAR_CLASS =
    "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"

internal object PivotBarConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        string("com.google.android.apps.youtube.app.endpoint.flags"),
    )
)

/** Método que cria as abas da barra (Início, Shorts, Inscrições...). */
internal object InitializeButtonsFingerprint : Fingerprint(
    classFingerprint = PivotBarConstructorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("FEvideo_picker")
    )
)

/** Enum de ícones do YouTube: diz qual aba está sendo criada (TAB_SHORTS, PIVOT_SUBSCRIPTIONS...). */
internal object NavigationEnumFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    strings = listOf(
        "PIVOT_HOME",
        "TAB_SHORTS",
        "CREATION_TAB_LARGE",
        "PIVOT_SUBSCRIPTIONS",
        "TAB_ACTIVITY",
        "VIDEO_LIBRARY_WHITE",
        "INCOGNITO_CIRCLE",
    ),
    custom = { _, classDef ->
        // Não casar com código de extensões (nosso ou do Morphe).
        !classDef.type.startsWith("Lapp/morphe") && !classDef.type.startsWith("Lapp/instatube")
    }
)

/** Cria a view de uma aba a partir de um Drawable (YouTube 21.42 e anteriores). */
internal object PivotBarButtonsCreateDrawableViewFingerprint : Fingerprint(
    definingClass = PIVOT_BAR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/view/View;",
    custom = { method, _ ->
        // Só um método de criação de view tem um Drawable como primeiro parâmetro.
        method.parameterTypes.firstOrNull() == "Landroid/graphics/drawable/Drawable;"
    }
)

/** Cria a view de uma aba a partir de um recurso de imagem (Criar, Você; todas no 21.43+). */
internal object PivotBarButtonsCreateResourceStyledViewFingerprint : Fingerprint(
    definingClass = PIVOT_BAR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/view/View;",
    parameters = listOf("L", "Z", "I", "L")
)

/** Todos os toques na barra passam por aqui antes de virarem clique numa aba. */
internal object PivotBarDispatchTouchEventFingerprint : Fingerprint(
    definingClass = PIVOT_BAR_CLASS,
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;")
)
