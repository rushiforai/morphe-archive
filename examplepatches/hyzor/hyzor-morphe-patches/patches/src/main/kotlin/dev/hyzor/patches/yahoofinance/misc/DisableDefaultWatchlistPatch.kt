/*
 * Original patch for this bundle, 2026.
 */

package dev.hyzor.patches.yahoofinance.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.yahoofinance.shared.Constants.INCEPTION_ONBOARDING
import dev.hyzor.patches.yahoofinance.shared.Constants.ONBOARDING_V2
import dev.hyzor.patches.yahoofinance.shared.Constants.PORTFOLIO_DOMAIN
import dev.hyzor.patches.yahoofinance.shared.Constants.SEARCH_USECASE
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE
import dev.hyzor.patches.yahoofinance.shared.methodByShape
import dev.hyzor.patches.yahoofinance.shared.parameterRegisterCount

private const val CONTINUATION = "Lkotlin/coroutines/jvm/internal/c;"
private const val UNIT = "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0"
private const val EMPTY_LIST = "sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;\nreturn-object v0"

private fun Method.references(test: (Any) -> Boolean) = implementation?.instructions?.any {
    it is ReferenceInstruction && test(it.reference)
} == true

/** The list-creation request in portfolio/v2/domain: takes a List and returns the response. */
private fun MethodReference.isListCreation() = definingClass.startsWith(PORTFOLIO_DOMAIN) &&
    returnType == "Ljava/lang/Object;" &&
    parameterTypes.size >= 8 &&
    parameterTypes.any { it.toString() == "Ljava/util/List;" }

private fun Method.createsWatchlist() = references { it is MethodReference && it.isListCreation() }

/** The v2 onboarding coroutine that seeds a first watchlist from OnboardingV2ViewModel. */
private fun Method.seedsV2Watchlist(): Boolean {
    val creates = createsWatchlist()
    val readsSeed = references {
        it is FieldReference && it.type == "Ljava/util/List;" && it.definingClass.startsWith(ONBOARDING_V2)
    }
    return creates && readsSeed
}

/** The legacy onboarding coroutine that seeds a first watchlist with PREF_HOME_DEFAULT_WATCHLIST_CREATED. */
private fun Method.seedsInceptionWatchlist(): Boolean {
    val storesFlag = references {
        it is StringReference && it.string == "PREF_HOME_DEFAULT_WATCHLIST_CREATED"
    }
    return storesFlag && createsWatchlist()
}

/** The search flow that builds a search flow for a symbol count and returns its default symbols. */
private fun Method.buildsSymbolSearch() = references {
    it is MethodReference &&
        it.definingClass.startsWith(SEARCH_USECASE) &&
        it.name == "<init>" &&
        it.parameterTypes.map { type -> type.toString() } == listOf("Lkotlinx/coroutines/flow/o;", "I", "I")
}

private fun requireLocals(method: MutableMethod, count: Int, role: String) {
    val implementation = method.implementation
        ?: throw PatchException("$role ${method.definingClass}->${method.name} has no code")
    val locals = implementation.registerCount - method.parameterRegisterCount()
    if (locals < count) {
        throw PatchException(
            "$role ${method.definingClass}->${method.name} needs $count local registers, has $locals",
        )
    }
}

// Yahoo Finance 26.25.1 — Disable default watchlist.
//
// On a fresh install the app creates a default watchlist ("My List" while signed
// out, "My Watchlist" after sign-in) and seeds it with TSLA, AAPL, GOOG, NVDA,
// AMZN, MSFT and META. It happens in three places:
//
//   - home/onboarding/v2/m0: the v2 onboarding coroutine creates it from the
//     static seed list on OnboardingV2ViewModel.
//   - inception/onboarding/j: the legacy onboarding coroutine creates it on
//     completion, or adds the seed symbols to an existing empty watchlist.
//   - home/p8: Home's refresh retries the creation while
//     PREF_HOME_DEFAULT_WATCHLIST_CREATED is false, getting the seed symbols
//     from search.usecase.d (numSymbol = 7; the advanced chart calls the same
//     flow with 5 and is left alone).
//
// The two onboarding coroutines return Unit at entry, and the search flow returns
// an empty list only when it asks for 7 symbols, so Home's "list is empty" guard
// skips the creation. Creating a watchlist from a quote page or the add-symbol
// screen is untouched.

@Suppress("unused")
val disableDefaultWatchlistPatch = patch(
    name = "Disable default watchlist",
    description = "Stops the app from creating and seeding its default watchlist on new or empty accounts.",
) {
    compatibleWith(YAHOO_FINANCE)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        val v2 = methodByShape(
            ONBOARDING_V2,
            "invokeSuspend",
            listOf("Ljava/lang/Object;"),
            "Ljava/lang/Object;",
        ) { it.seedsV2Watchlist() }
        requireLocals(v2, 1, "v2 onboarding watchlist seed")
        v2.addInstructions(0, UNIT)

        val legacy = methodByShape(
            INCEPTION_ONBOARDING,
            null,
            listOf("Ljava/util/List;", CONTINUATION),
            "Ljava/lang/Object;",
        ) { it.seedsInceptionWatchlist() }
        requireLocals(legacy, 1, "legacy onboarding watchlist seed")
        legacy.addInstructions(0, UNIT)

        val symbols = methodByShape(
            SEARCH_USECASE,
            "invokeSuspend",
            listOf("Ljava/lang/Object;"),
            "Ljava/lang/Object;",
        ) { it.buildsSymbolSearch() }
        requireLocals(symbols, 2, "search symbol count guard")
        val symbolCount = symbols.implementation?.instructions.orEmpty()
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == symbols.definingClass && it.type == "I" && it.name != "label" }
            ?: throw PatchException(
                "search symbol count guard ${symbols.definingClass}->${symbols.name} has no int count field",
            )
        symbols.addInstructions(
            0,
            """
                iget v0, p0, ${symbolCount.definingClass}->${symbolCount.name}:I
                const/4 v1, 0x7
                if-ne v0, v1, :msp_orig
                $EMPTY_LIST
            """,
            ExternalLabel("msp_orig", symbols.getInstruction(0)),
        )
    }
}
