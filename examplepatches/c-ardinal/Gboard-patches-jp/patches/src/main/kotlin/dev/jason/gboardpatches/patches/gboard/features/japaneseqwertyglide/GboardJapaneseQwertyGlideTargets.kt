package dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardJapaneseQwertyGlideTargets {
    private const val METADATA = "Lcom/google/android/libraries/inputmethod/metadata"
    private const val GESTURE_HANDLER =
        "Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;"

    const val HANDLER_INFO_ARRAY = "[$METADATA/KeyboardViewDef\$MotionEventHandlerInfo;"
    const val VIEW_DEF_HANDLER_INFOS_FIELD = "$METADATA/KeyboardViewDef;->i:$HANDLER_INFO_ARRAY"
    const val MANAGER_HANDLER_INFOS_FIELD = "Lppe;->h:$HANDLER_INFO_ARRAY"
    const val HANDLER_CONTEXT_MANAGER_FIELD = "Lppd;->b:Lppe;"
    const val MANAGER_DELEGATE_FIELD = "Lppe;->b:Lpnq;"
    const val MANAGER_SEND = "Lpnq;->O(Lojj;)V"
    const val KEYBOARD = "Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;"
    const val DELIGHT5_FIELD =
        "$GESTURE_HANDLER->m:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;"
    const val FIND_VIEW_BY_ID = "Landroid/view/View;->findViewById(I)Landroid/view/View;"

    val managerInit = GboardMethodTarget(
        classType = "Lppe;",
        name = "<init>",
        parameterTypes = listOf(
            "Landroid/content/Context;",
            "Lpnq;",
            "$METADATA/KeyboardDef;",
            "$METADATA/KeyboardViewDef;",
            "Lpnp;",
        ),
        returnType = "V",
    )
    val gestureReady = GboardMethodTarget(
        classType = GESTURE_HANDLER,
        name = "s",
        parameterTypes = emptyList(),
        returnType = "Z",
    )
    val gestureInputArea = GboardMethodTarget(
        classType = GESTURE_HANDLER,
        name = "c",
        parameterTypes = listOf("Landroid/view/View;"),
        returnType = "Landroid/view/ViewGroup;",
    )
    val handlerContextSend = GboardMethodTarget(
        classType = "Lppd;",
        name = "o",
        parameterTypes = listOf("Lojj;"),
        returnType = "V",
    )
    val keyboardActivate = GboardMethodTarget(
        classType = KEYBOARD,
        name = "e",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Ljava/lang/Object;"),
        returnType = "V",
    )
    val japaneseImeEvent = GboardMethodTarget(
        classType = "Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;",
        name = "p",
        parameterTypes = listOf("Lojj;"),
        returnType = "Z",
    )
    val mozcCommit = GboardMethodTarget(
        classType = "Liko;",
        name = "b",
        parameterTypes = listOf("Lmli;", "Z", "Landroid/view/inputmethod/EditorInfo;"),
        returnType = "Ljava/lang/String;",
    )
    const val SIMPLE_JAPANESE_IME = "Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;"
    const val JAPANESE_PRIME_KEYBOARD =
        "Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;"
    const val CANDIDATE_VIEW_SET = "Lhob;->b(Ljava/util/List;Lozm;Z)V"
    const val IME_SESSION_EXECUTOR_FIELD = "$SIMPLE_JAPANESE_IME->b:Limz;"
    const val SESSION_EXECUTOR_PREPARE = "Limz;->j()V"

    /** Renders the Mozc candidate list on the kana keyboard. */
    val kanaCandidatesRender = GboardMethodTarget(
        classType = JAPANESE_PRIME_KEYBOARD,
        name = "c",
        parameterTypes = listOf("Ljava/util/List;", "Lozm;", "Z"),
        returnType = "V",
    )

    /** Selects a candidate; the stock body casts ozm.m to the Mozc candidate data. */
    val japaneseImeSelectCandidate = GboardMethodTarget(
        classType = SIMPLE_JAPANESE_IME,
        name = "t",
        parameterTypes = listOf("Lozm;", "Z"),
        returnType = "V",
    )
    val keyboardDeactivate = GboardMethodTarget(
        classType = KEYBOARD,
        name = "f",
        parameterTypes = emptyList(),
        returnType = "V",
    )
}
