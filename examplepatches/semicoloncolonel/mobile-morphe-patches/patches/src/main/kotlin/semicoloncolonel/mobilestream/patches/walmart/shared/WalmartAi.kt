package semicoloncolonel.mobilestream.patches.walmart.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.shared.misc.AI_FILTER
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.hasSignature
import semicoloncolonel.mobilestream.patches.shared.misc.prependGate

// ─────────────────────────────────────────────────────────────────────────────
// Disable AI, shared by Walmart and Sam's Club.
//
// Walmart 26.38 and Sam's Club 26.11.50 switch their AI features with remote
// config keys: converse.sparkyAssistant.* (the Sparky assistant and its entry points),
// ads.sparky.* (sponsored prompts inside Sparky), feature.search.genAI.* (AI
// compare and category pages) and feature.search.aiWizard.* (the Sparky pill
// in search). Every key is read through one config API interface in
// glass.platform.config.api: getBoolean() for a value, and H6() for a flow
// that emits the value as it changes. Both are gated so AI keys read as off.
// AiFeatureFilter.isWalmartAiKey has the matching rule.
//
// Two keys are left on: feature.search.unifiedSearchSparky.enabled and
// feature.search.sparky.nonProductQuery.enabled. Walmart 26.42.3 marks some
// searches with the experience UNIFIED_SEARCH_SPARKY or NON_PRODUCT, and with
// these keys on the app opens such a search in the view the server built it
// for. With them off the app shows the classic results page, which then has a
// result count and filters but no products (issue 422).
// ─────────────────────────────────────────────────────────────────────────────

private const val AI_CONFIG_PACKAGE = "Lglass/platform/config/"

internal fun BytecodePatchContext.disableWalmartAi() {
    // The config API interface: the one in glass.platform.config.api with getBoolean(String, Z).
    val interfaces = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("${AI_CONFIG_PACKAGE}api/") &&
            AccessFlags.INTERFACE.isSet(classDef.accessFlags) &&
            classDef.methods.any { it.name == "getBoolean" && it.hasSignature("Z", "Ljava/lang/String;", "Z") }
        ) {
            interfaces += classDef.type
        }
    }
    if (interfaces.isEmpty()) throw PatchException("Walmart config API interface not found")

    val isImplementation = { classDef: com.android.tools.smali.dexlib2.iface.ClassDef ->
        classDef.type.startsWith(AI_CONFIG_PACKAGE) &&
            !AccessFlags.INTERFACE.isSet(classDef.accessFlags) &&
            classDef.interfaces.any { it in interfaces }
    }

    // getBoolean(key, default): an AI key reads as false.
    val values = forEachMatchingMethod(
        isImplementation,
        { it.name == "getBoolean" && it.hasSignature("Z", "Ljava/lang/String;", "Z") },
    ) { method ->
        method.prependGate(
            """
                invoke-static/range { p1 .. p1 }, $AI_FILTER->isWalmartAiKey(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :msp_orig
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
    if (values == 0) throw PatchException("Walmart config getBoolean not found")

    // The flow variant (String, Z) -> Flow: an AI key is swapped for a key that does not
    // exist, so the flow emits the default, which is set to false.
    forEachMatchingMethod(
        isImplementation,
        { method ->
            method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Z") &&
                method.returnType.startsWith("Lkotlinx/coroutines/flow/")
        },
    ) { method ->
        method.prependGate(
            """
                invoke-static/range { p1 .. p1 }, $AI_FILTER->isWalmartAiKey(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :msp_orig
                const-string p1, "msp.ai.disabled"
                const/4 p2, 0x0
            """.trimIndent(),
        )
    }
}
