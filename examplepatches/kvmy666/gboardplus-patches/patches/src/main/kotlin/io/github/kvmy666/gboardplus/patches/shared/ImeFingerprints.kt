package io.github.kvmy666.gboardplus.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef

private const val EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"

/**
 * The `onStartInputView` override of [ime]. It is pinned to the exact class, so a second candidate
 * cannot satisfy the fingerprint.
 */
fun imeOnStartInputViewFingerprint(ime: ClassDef): Fingerprint = Fingerprint(
    definingClass = { ime.type },
    name = "onStartInputView",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(EDITOR_INFO, "Z"),
    filters = listOf(string("onStartInputView(EditorInfo{%s}, %b)")),
)

/** The `onStartInput` override of [ime]. */
fun imeOnStartInputFingerprint(ime: ClassDef): Fingerprint = Fingerprint(
    definingClass = { ime.type },
    name = "onStartInput",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(EDITOR_INFO, "Z"),
    filters = listOf(string("onStartInput(EditorInfo{%s}, %b)")),
)

/** The `onUpdateSelection` override of [ime]. */
fun imeOnUpdateSelectionFingerprint(ime: ClassDef): Fingerprint = Fingerprint(
    definingClass = { ime.type },
    name = "onUpdateSelection",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I", "I", "I", "I", "I"),
    filters = listOf(string("GoogleInputMethodService.onUpdateSelection")),
)

/** The `onFinishInputView` override of [ime]. */
fun imeOnFinishInputViewFingerprint(ime: ClassDef): Fingerprint = Fingerprint(
    definingClass = { ime.type },
    name = "onFinishInputView",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(string("onFinishInputView")),
)

/**
 * The signature gate method: a static `(Context, String)Z` that calls `Arrays.equals([B[B)Z`, whose
 * class also has the `(Context, String)[B` SHA-256 digest method.
 */
fun signatureGateFingerprint(): Fingerprint = Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = listOf(CONTEXT, STRING),
    filters = listOf(methodCall(GboardTarget.ARRAYS_EQUALS)),
    custom = { _, classDef -> GboardTarget.hasDigestMethod(classDef) },
)
