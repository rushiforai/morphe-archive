package app.template.patches.strava.upsell

import app.template.patches.strava.shared.*

/**
 * Data-driven rules behind Strava's modular upsell dispatcher gate.
 *
 * The dispatcher receives every modular module the server sends, so it is the
 * one interception point that can hide server-driven promos. Two independent
 * signals identify them:
 *
 *  - TYPE rules match the module's client-declared type string. The client
 *    ships every type it can render (155 in 490.15), so the server cannot
 *    invent one — but Strava renames types between releases, which is how the
 *    "Suggested Challenges" promo survived the type-only gate.
 *  - NAME rules match the module's server-provided element/page names. Those
 *    strings are not compiled into the APK, but their vocabulary is stable
 *    across releases and is what De-Vanced filters on.
 *
 * A module is hidden when either signal matches. Both rule sets are additive,
 * so new server vocabulary does not need a client update to be covered.
 */

internal enum class UpsellMatch {
    CONTAINS,
    EQUALS,
}

internal data class UpsellRule(
    val needle: String,
    val match: UpsellMatch,
)

/** Pref that vetoes every name-matched (server-named) promo module. */
internal const val MODULAR_PROMO_PREF_KEY = "morphe.hide.modular-promos"

/**
 * Module type of the server-driven suggestion carousel.
 *
 * The Morphe Settings toggle that turns the name-based promo rules off also
 * clears this type's own veto key, so the carousel comes back even though it
 * matches both rule sets.
 */
internal const val SUGGESTION_CAROUSEL_TYPE = "suggestion-carousel"

/**
 * Module types that are upsell/ad/promo shaped.
 *
 * `suggestion-carousel` is the server-driven suggestion carousel: in 490.15
 * it carries the whole home-feed "Suggested Challenges" promo (section header,
 * promo cards with a `badge_text` chip and a call-to-action button, and the
 * "Explore All Challenges" link) as one module.
 */
internal val MODULAR_UPSELL_TYPE_RULES: List<UpsellRule> = listOf(
    UpsellRule("upsell", UpsellMatch.CONTAINS),
    UpsellRule("sub-preview-banner", UpsellMatch.CONTAINS),
    UpsellRule("subscriber-feature-header", UpsellMatch.EQUALS),
    UpsellRule("recap-progress-entrypoint", UpsellMatch.EQUALS),
    UpsellRule("yis-2026", UpsellMatch.CONTAINS),
    UpsellRule("year-in-sport-2026", UpsellMatch.CONTAINS),
    UpsellRule("runna-banner", UpsellMatch.CONTAINS),
    UpsellRule("sponsored", UpsellMatch.CONTAINS),
    UpsellRule("promoted", UpsellMatch.CONTAINS),
    UpsellRule("advertisement", UpsellMatch.CONTAINS),
    UpsellRule("feed-ad", UpsellMatch.CONTAINS),
    UpsellRule("native-ad", UpsellMatch.CONTAINS),
    UpsellRule("dfp", UpsellMatch.CONTAINS),
    UpsellRule("promo", UpsellMatch.CONTAINS),
    UpsellRule("prediction", UpsellMatch.CONTAINS),
    UpsellRule("year-in-sport", UpsellMatch.CONTAINS),
    UpsellRule("yis", UpsellMatch.CONTAINS),
    UpsellRule("recap", UpsellMatch.CONTAINS),
    UpsellRule("mega-share", UpsellMatch.CONTAINS),
    UpsellRule(SUGGESTION_CAROUSEL_TYPE, UpsellMatch.EQUALS),
)

/**
 * Server-provided element/page names that identify promo modules.
 *
 * Vocabulary proven by De-Vanced's "Hide distractions" patch. "challenge" and
 * "club" are deliberately absent: those are the real destination pages, and
 * hiding them would break navigating to a challenge or a club.
 */
internal val MODULAR_UPSELL_NAME_RULES: List<UpsellRule> = listOf(
    UpsellRule("_upsell", UpsellMatch.CONTAINS),
    UpsellRule("promo", UpsellMatch.EQUALS),
    UpsellRule("top_of_tab_promo", UpsellMatch.EQUALS),
    UpsellRule("suggested_follows", UpsellMatch.EQUALS),
    UpsellRule("suggested_challenges", UpsellMatch.EQUALS),
)

/**
 * Emit the smali for one rule set.
 *
 * The value register holds the string under test, the scratch register holds
 * the needle and then the boolean result, and the flag register is set to 1
 * as soon as any rule matches.
 */
internal fun buildUpsellRuleSmali(
    rules: List<UpsellRule>,
    valueRegister: String,
    scratchRegister: String,
    flagRegister: String,
    labelPrefix: String,
): String = buildString {
    rules.forEachIndexed { index, rule ->
        val nextLabel = "$labelPrefix${index + 1}"
        val signature = when (rule.match) {
            UpsellMatch.CONTAINS -> "contains(Ljava/lang/CharSequence;)Z"
            UpsellMatch.EQUALS -> "equals(Ljava/lang/Object;)Z"
        }
        appendLine("    const-string $scratchRegister, \"${rule.needle}\"")
        appendLine(
            "    invoke-virtual {$valueRegister, $scratchRegister}, " +
                "Ljava/lang/String;->$signature",
        )
        appendLine("    move-result $scratchRegister")
        appendLine("    if-eqz $scratchRegister, :$nextLabel")
        appendLine("    const/4 $flagRegister, 0x1")
        appendLine("    :$nextLabel")
    }
}

/**
 * The full dispatcher gate.
 *
 * Registers (the dispatcher is cloned with two extra locals before this runs):
 *   v0 application -> shared preferences
 *   v1 module type -> pref key
 *   v2 rule needle -> boolean result
 *   v3 type match flag
 *   v4 name match flag (element or page matched)
 *   v5 element/page name -> matched flag -> type decision
 *   v6 parent entry -> name decision
 *   p1 module
 *
 * The element and page names are read through the module's public
 * accessors, never through its fields: the `element` and `parentEntry`
 * fields of `GenericLayoutModule` are private, and reading them from the
 * dispatcher class compiles cleanly but throws an `IllegalAccessError` at
 * runtime. The parent entry itself comes from the public
 * `getParentEntry$modular_framework()` accessor and is checked for null
 * before the name predicates run, because `getElement()` and `getPage()`
 * walk up to the parent entry and throw when there is none.
 *
 * Every register is assigned before it is read on all paths: the ART
 * verifier merges an undefined register with a defined one into "Undefined"
 * and rejects the whole class, which crashes the app as soon as the modular
 * framework renders a module.
 */
internal fun buildModularUpsellGateSmali(): String {
    val typeRules = buildUpsellRuleSmali(
        rules = MODULAR_UPSELL_TYPE_RULES,
        valueRegister = "v1",
        scratchRegister = "v2",
        flagRegister = "v3",
        labelPrefix = "morphe_type",
    )
    val elementRules = buildUpsellRuleSmali(
        rules = MODULAR_UPSELL_NAME_RULES,
        valueRegister = "v5",
        scratchRegister = "v2",
        flagRegister = "v4",
        labelPrefix = "morphe_element",
    )
    val pageRules = buildUpsellRuleSmali(
        rules = MODULAR_UPSELL_NAME_RULES,
        valueRegister = "v5",
        scratchRegister = "v2",
        flagRegister = "v4",
        labelPrefix = "morphe_page",
    )

    return buildString {
        appendLine("    invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;")
        appendLine("    move-result-object v0")
        appendLine("    if-eqz v0, :morphe_show")
        appendLine("    const-string v1, \"com.strava_preferences\"")
        appendLine("    const/4 v2, 0x0")
        appendLine("    invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;")
        appendLine("    move-result-object v0")
        appendLine("")
        appendLine("    # Type predicate: the client-declared type string.")
        appendLine("    invoke-virtual {p1}, Lcom/strava/modularframework/data/GenericLayoutModule;->getType()Ljava/lang/String;")
        appendLine("    move-result-object v1")
        appendLine("    const/4 v3, 0x0")
        append(typeRules)
        appendLine("")
        appendLine("    # Name match flag. It has to be defined before any read:")
        appendLine("    # the ART verifier rejects the whole class when a register is")
        appendLine("    # read while it is still undefined on some path, which is what")
        appendLine("    # made the patched app fail to verify at runtime.")
        appendLine("    const/4 v4, 0x0")
        appendLine("")
        appendLine("    # Name predicates need the module's parent entry: getElement()")
        appendLine("    # and getPage() walk up to it and throw when it is missing.")
        appendLine("    # The parent entry comes from the public accessor, never from")
        appendLine("    # the private field: ART enforces field access at runtime and")
        appendLine("    # throws an IllegalAccessError the first time the gate runs.")
        appendLine("    invoke-virtual {p1}, Lcom/strava/modularframework/data/GenericLayoutModule;->getParentEntry\$modular_framework()Lcom/strava/modularframework/data/ModularEntry;")
        appendLine("    move-result-object v6")
        appendLine("    if-eqz v6, :morphe_no_name_check")
        appendLine("")
        appendLine("    # Name predicate (element): server-provided element name.")
        appendLine("    invoke-virtual {p1}, Lcom/strava/modularframework/data/GenericLayoutModule;->getElement()Ljava/lang/String;")
        appendLine("    move-result-object v5")
        appendLine("    if-eqz v5, :morphe_no_element")
        append(elementRules)
        appendLine("    :morphe_no_element")
        appendLine("")
        appendLine("    # Name predicate (page): the page the module is rendered on.")
        appendLine("    invoke-virtual {p1}, Lcom/strava/modularframework/data/GenericLayoutModule;->getPage()Ljava/lang/String;")
        appendLine("    move-result-object v5")
        appendLine("    if-eqz v5, :morphe_no_page")
        append(pageRules)
        appendLine("    :morphe_no_page")
        appendLine("    :morphe_no_name_check")
        appendLine("")
        appendLine("    # Combined match flag.")
        appendLine("    const/4 v5, 0x0")
        appendLine("    if-eqz v3, :morphe_no_type")
        appendLine("    const/4 v5, 0x1")
        appendLine("    :morphe_no_type")
        appendLine("    if-eqz v4, :morphe_no_name")
        appendLine("    const/4 v5, 0x1")
        appendLine("    :morphe_no_name")
        appendLine("    if-eqz v5, :morphe_show")
        appendLine("")
        appendLine("    # Type decision: morphe.hide.<type> veto (default true = hide).")
        appendLine("    # Only consulted for modules that matched a type rule.")
        appendLine("    # The neutral value is \"do not veto\" (1): a module that")
        appendLine("    # matched only a name rule must not be hidden by the type")
        appendLine("    # decision.")
        appendLine("    const/4 v5, 0x1")
        appendLine("    if-eqz v3, :morphe_type_decided")
        appendLine("    new-instance v6, Ljava/lang/StringBuilder;")
        appendLine("    const-string v2, \"morphe.hide.\"")
        appendLine("    invoke-direct {v6, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V")
        appendLine("    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;")
        appendLine("    move-result-object v6")
        appendLine("    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;")
        appendLine("    move-result-object v1")
        appendLine("    const/4 v2, 0x1")
        appendLine("    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z")
        appendLine("    move-result v2")
        appendLine("    move v5, v2")
        appendLine("    :morphe_type_decided")
        appendLine("")
        appendLine("    # Name decision: $MODULAR_PROMO_PREF_KEY veto (default true = hide).")
        appendLine("    # Only consulted for modules that matched a name rule.")
        appendLine("    # The neutral value is \"do not veto\" (1), as above.")
        appendLine("    const/4 v6, 0x1")
        appendLine("    if-eqz v4, :morphe_name_decided")
        appendLine("    const-string v1, \"$MODULAR_PROMO_PREF_KEY\"")
        appendLine("    const/4 v2, 0x1")
        appendLine("    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z")
        appendLine("    move-result v2")
        appendLine("    move v6, v2")
        appendLine("    :morphe_name_decided")
        appendLine("")
        appendLine("    # Hide only when EVERY applicable veto says hide.")
        appendLine("    # A module that matched both rule sets is hidden only when")
        appendLine("    # both vetoes are on, so either toggle can bring it back:")
        appendLine("    # combining them with OR made the default-true global veto")
        appendLine("    # override the per-type override and silently defeated the")
        appendLine("    # Morphe Settings row for that module type.")
        appendLine("    if-eqz v5, :morphe_show")
        appendLine("    if-eqz v6, :morphe_show")
        appendLine("    const/4 v0, 0x0")
        appendLine("    return-object v0")
        // :morphe_show is not defined here: addInstructionsWithLabels() appends
        // the external label definition, and a second definition would be a
        // duplicate label that breaks the smali compiler.
    }
}
