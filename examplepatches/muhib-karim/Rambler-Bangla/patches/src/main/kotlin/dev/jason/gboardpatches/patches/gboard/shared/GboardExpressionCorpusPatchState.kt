package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

internal enum class GboardExpressionCorpusPatchState { STOCK, CUSTOM_ONLY, TAB_ONLY, COMPOSED }

internal fun MutableMethod.requireGboardExpressionCorpusPatchState(): GboardExpressionCorpusPatchState {
    check(definingClass == "Lgyo;" && name == "a" && returnType == "Lwns;" && parameterTypes == CORPUS_PARAMS) {
        "Refusing non-target expression corpus method $definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    }
    check(accessFlags == EXPECTED_ACCESS_FLAGS) { "Unexpected access flags in $CORPUS_DESC: $accessFlags" }
    return when (val fp = gboardStructuralFingerprint()) {
        "c071e8a7f60078eb4470e8abb45518697d7793ae17b939a5dab118432c7b94bf" -> GboardExpressionCorpusPatchState.STOCK
        "74b1e0d9ce128bc5d2635e6d12400ba8f3b13f740a1306b3874b978833017ad0" -> GboardExpressionCorpusPatchState.CUSTOM_ONLY
        "bdcdf808949e414c9efb3c210601571d6a13350eb6c42ef4b675eb20135a5e8f" -> GboardExpressionCorpusPatchState.TAB_ONLY
        "31eca2eb752633ad1e09cfab1d90f5772462c2a69211e9990d2ba9517bcf004d" -> GboardExpressionCorpusPatchState.COMPOSED
        else -> error("Unexpected expression corpus structure in $CORPUS_DESC: $fp")
    }
}

private val CORPUS_PARAMS = listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
private const val CORPUS_DESC = "Lgyo;->a(Landroid/view/inputmethod/EditorInfo;Z)Lwns;"
private val EXPECTED_ACCESS_FLAGS = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
