package app.template.patches.sofascore.misc.promo

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_CONTROLS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Firebase Remote Config's ConfigGetParameterHandler (R8-renamed) compiles the boolean value
// patterns in its <clinit>; the TRUE pattern's source is a stable SDK string.
private const val REMOTE_CONFIG_TRUE_REGEX = "^(1|true|t|yes|y|on)$"

/**
 * One switch per Remote Config key that turns a promotional section on, with its row title. The
 * extension's SofascoreControls.promoSectionFeature maps the keys to these ids. All need a restart
 * (most are read once when a screen or the app starts). The section switches start off; the chat
 * translate prompt (Calm) starts on. What each key shows was
 * read from its call sites only, not seen on screen.
 */
internal val PROMO_SECTION_FEATURES: List<Pair<String, HevalFeature>> = listOf(
    Triple("should_show_sofa_season_2026", "sofa_season", "Sofa Season recap"),
    Triple("show_referral", "referral", "referral promotion"),
    Triple("fantasy_is_available", "fantasy", "Fantasy section"),
    Triple("show_pick_dream_team_banner", "dream_team", "Dream Team banner"),
    // Removed 2026-12-14 (no switch that changes something on its own):
    // - promotion_sevilla_and_marseille, nba_banner, promotion_sfl, promotion_utr: each only feeds a PromotionBannerView
    //   (SFL/UTR also the Promotion modal sheet) behind the Promotions setting; Block marketing notifications keeps every
    //   PromotionBannerView GONE and dismisses that sheet, and Hide betting content turns the Promotions setting off.
    // - featured_tournament_afcon_tab_enabled (behind a hard-coded 2025-12-12..2026-01-21 window) and
    //   featured_tournament_popular_players_enabled (AFCON tournament 270 only): AFCON 2025 is over.
    // - should_show_world_cup (the WORLD_CUP main tab, covered by Hide main tabs' featured switch) and
    //   show_world_cup_calendar: the 2026 World Cup is over.
    Triple("in_app_message", "in_app_messages", "in-app messages"),
).map { (key, id, title) ->
    key to HevalFeature(
        id = "sofascore.hide_promo_$id",
        name = "Hide $title",
        description = "Hides the $title.",
        checklist = "Hide promo sections",
        label = title.replaceFirstChar(Char::uppercase),
        category = SofascoreControlsCategory.PROMO_SECTIONS,
        default = false,
        restartRequired = true,
        icon = "tag",
    )
} + listOf(
    // The chat's translate prompt: with the key false the prompt is left to chat admins (added 2026-11-29).
    "chat_translate_showDialog" to HevalFeature(
        id = "sofascore.hide_popup_translate",
        name = "Hide chat translate prompt",
        description = "Hides the prompt to translate chat messages.",
        category = SofascoreControlsCategory.POPUPS,
        restartRequired = true,
        icon = "tag",
        calm = true,
    ),
)

/**
 * The same for Remote Config text keys: while a switch is on, getString(key) answers "" (nothing
 * configured). air_cash_promotion is read once into the promotion's model (empty means none); the
 * sign-in prompt's country list is empty, so no country shows the prompt (added 2026-11-29).
 */
internal val PROMO_TEXT_FEATURES: List<Pair<String, HevalFeature>> = listOf(
    "air_cash_promotion" to HevalFeature(
        id = "sofascore.hide_promo_air_cash",
        name = "Hide Air Cash promotion",
        description = "Hides the Air Cash promotion.",
        checklist = "Hide promo sections",
        label = "Air Cash promotion",
        category = SofascoreControlsCategory.PROMO_SECTIONS,
        default = false,
        restartRequired = true,
        icon = "tag",
    ),
    "social_sign_in_prompt_countries" to HevalFeature(
        id = "sofascore.hide_popup_sign_in",
        name = "Hide sign-in prompt",
        description = "Hides the reminder to sign in.",
        category = SofascoreControlsCategory.POPUPS,
        restartRequired = true,
        icon = "tag",
        calm = true,
    ),
)

// Several Heval Controls features in one patch: each is registered only when the app reads its key.
@Suppress("unused")
val hidePromoSectionsPatch = bytecodePatch(
    name = "Hide promo sections",
    description = "Adds switches to hide promotional sections.",
    // Two of its switches start on (chat translate prompt, sign-in reminder), so it changes the app as soon as it is selected.
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        // The value-pattern holder, by its <clinit>.
        val handlers = classDefByStrings(REMOTE_CONFIG_TRUE_REGEX).filter { classDef ->
            classDef.methods.any { method ->
                method.name == "<clinit>" && method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == REMOTE_CONFIG_TRUE_REGEX
                } == true
            }
        }
        val handler = handlers.singleOrNull()?.type
            ?: throw PatchException("Expected one Remote Config value handler, found ${handlers.map { it.type }}")

        // FirebaseRemoteConfig.getBoolean(String) (R8-renamed, the handler's getBoolean inlined):
        // the instance (String)Z that reads the handler's static Patterns. The other readers are a
        // getDouble (String)D and a no-arg Z.
        val getters = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            getters += classDef.methods.filter { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.SGET_OBJECT &&
                            ((it as ReferenceInstruction).reference as FieldReference).let { field ->
                                field.definingClass == handler && field.type == "Ljava/util/regex/Pattern;"
                            }
                    } == true
            }.map { classDef.type to it.name }
        }
        val (owner, name) = getters.singleOrNull()
            ?: throw PatchException("Expected one Remote Config getBoolean, found $getters")
        val getBoolean = mutableClassDefBy(owner).methods.single {
            it.name == name && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }

        // The extension's own key switch does not count.
        fun read(key: String) = classDefByStrings(key).any { !it.type.startsWith("Lapp/template/extension/") }
        val present = PROMO_SECTION_FEATURES.filter { (key, _) -> read(key) }
        val presentText = PROMO_TEXT_FEATURES.filter { (key, _) -> read(key) }
        // The season key is renamed every year (2025 -> 2026 in 26.11.23): its absence must fail, not silently
        // leave the switch unregistered.
        if (PROMO_SECTION_FEATURES.first { it.second.id == "sofascore.hide_promo_sofa_season" }.let { (key, _) -> present.none { it.first == key } }) {
            throw PatchException("The app no longer reads the Sofa Season key (renamed for a new year?)")
        }
        if (present.isEmpty()) throw PatchException("The app reads none of the promo section keys")
        if (presentText.isEmpty()) throw PatchException("The app reads none of the promo text keys")

        // FirebaseRemoteConfig.getString(String) (R8-renamed): the owner class's only instance
        // (String)String method.
        val getStrings = mutableClassDefBy(owner).methods.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Ljava/lang/String;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.implementation != null
        }
        val getString = getStrings.singleOrNull()
            ?: throw PatchException("Expected one Remote Config getString on $owner, found ${getStrings.map { it.name }}")

        // While a key's switch is on, getBoolean(key) answers false, as if the server had turned
        // the section off. Every other key, and every key while its switch is off, is stock.
        getBoolean.requireNoBranchTargetAt(0, "promo section gate")
        if (getBoolean.implementation!!.registerCount - 2 < 1) {
            throw PatchException("${getBoolean.definingClass}->${getBoolean.name} has no local register")
        }
        getBoolean.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range { p1 .. p1 }, $SOFASCORE_CONTROLS->hidePromoSection(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :heval_stock
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("heval_stock", getBoolean.getInstruction(0)),
        )

        // getString(key): while a text key's switch is on, "" (the stock "no value" answer).
        getString.requireNoBranchTargetAt(0, "promo text gate")
        if (getString.implementation!!.registerCount - 2 < 1) {
            throw PatchException("${getString.definingClass}->${getString.name} has no local register")
        }
        getString.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range { p1 .. p1 }, $SOFASCORE_CONTROLS->hidePromoText(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :heval_stock
                const-string v0, ""
                return-object v0
            """.trimIndent(),
            ExternalLabel("heval_stock", getString.getInstruction(0)),
        )

        present.forEach { (_, feature) -> sofascoreControls.register(feature) }
        presentText.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}
