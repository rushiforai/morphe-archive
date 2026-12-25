package app.template.patches.tflix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_TFLIX
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// ============================================================================
// Fingerprints (verified against TFLIX 4.0 / build 12, com.tflix.rebuilt)
// ============================================================================

/** w1/C.onClick: stream click handler holding the `last_opened` 12-hour sponsor gate. */
private object StreamClickGateFingerprint : Fingerprint(
    definingClass = "Lw1/C;",
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(string("support_prompt"), string("last_opened")),
)

/** SponsorActivity.onCreate: builds the buzzonclick bet-site browser ad screen ("Close sponsor"). */
private object SponsorOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/tflix/rebuilt/SponsorActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("Close sponsor"),
        string("https://buzzonclick.com/jump/next.php?r=10478902"),
    ),
)

/** MainActivity.a (static): builds the ADVERTISEMENT / event-sponsor banner block. */
private object FeedBannerBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/tflix/rebuilt/MainActivity;",
    name = "a",
    returnType = "V",
    parameters = listOf(
        "Lcom/tflix/rebuilt/MainActivity;",
        "Landroid/widget/LinearLayout;",
        "I",
        "I",
    ),
    filters = listOf(string("ADVERTISEMENT")),
)

/** q1/b.b: reads tflix_force_update from Remote Config and notifies its listeners. */
private object ForceUpdateReaderFingerprint : Fingerprint(
    definingClass = "Lq1/b;",
    name = "b",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("tflix_force_update")),
)

// ============================================================================
// User-configurable options
// ============================================================================

internal val hideFeedBannerOption = booleanOption(
    key = "hideFeedBanner",
    default = true,
    title = "Hide ad banners",
    description = "Removes the ADVERTISEMENT / event-sponsor banner block from the feed.",
)

internal val bypassForceUpdateOption = booleanOption(
    key = "bypassForceUpdate",
    default = true,
    title = "Bypass update prompts & force-update",
    description = "Suppresses update dialogs and the force-update gate; update manually when desired.",
)

internal val hidePromoOption = booleanOption(
    key = "hidePromoMarquee", default = true, title = "Hide promo announcement bar",
    description = "Hides the scrolling website and Firestick code announcement.",
)
internal val welcomeOffOption = booleanOption(
    key = "welcomePromptOffByDefault", default = true, title = "Disable welcome prompt by default",
    description = "Starts with the community welcome prompt off; the in-app setting can turn it back on.",
)

// ============================================================================
// Patch
// ============================================================================

@Suppress("unused")
val removeSponsorAdsPatch = bytecodePatch(
    name = "Remove sponsor ads",
    description = "Skips sponsor ads and offers controls for ad banners, the promo bar, update prompts, and the welcome prompt.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TFLIX)

    val hideFeedBanner by hideFeedBannerOption()
    val bypassForceUpdate by bypassForceUpdateOption()
    val hidePromo by hidePromoOption()
    val welcomeOff by welcomeOffOption()

    execute {
        check(
            packageMetadata.packageName == "com.tflix.rebuilt" &&
                packageMetadata.versionName == "4.0" &&
                packageMetadata.versionCode == "12",
        ) { "TFLIX patch targets only version 4.0 / build 12" }

        val optionMarker =
            "ginTflixAdsOptions" + listOf(hideFeedBanner, bypassForceUpdate).joinToString("") { if (it == true) "1" else "0" }
        val gateClass = StreamClickGateFingerprint.classDef

        // Re-running this patch on an APK it already cleaned up is a no-op, not a failure.
        // The bundle re-enables every default patch on each re-apply, so this execute block
        // runs again; without the marker guard the anchor below would no longer match.
        val existingMarker = gateClass.methods.filter { it.name.startsWith("ginTflixAdsOptions") }
        if (existingMarker.isNotEmpty()) {
            check(existingMarker.size == 1 && existingMarker[0].name == optionMarker) {
                "TFLIX ads patch already applied with different options"
            }
        } else {

        // Resolve every target before mutating any of them.
        val onClick = StreamClickGateFingerprint.method
        val sponsorOnCreate = SponsorOnCreateFingerprint.method
        val sponsorClass = SponsorOnCreateFingerprint.classDef
        val bannerBuilder = FeedBannerBuilderFingerprint.method
        val bannerClass = FeedBannerBuilderFingerprint.classDef
        val forceReader = ForceUpdateReaderFingerprint.method
        val forceClass = ForceUpdateReaderFingerprint.classDef

        // ------------------------------------------------------------------
        // Core kill 1: w1/C.onClick — the 12-hour sponsor gate (`m0`
        // "12 SEC · Sponsor visit" dialog + SponsorActivity) becomes the
        // plain single-stream play path (`A`), so stream clicks go straight
        // to the player. In this 12-register method `p1` (raw v11) is the
        // MainActivity and `v0` the stream Intent built earlier in the same
        // method; both are live at the gate call site.
        // ------------------------------------------------------------------
        val m0CallIndex = onClick.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                (insn as? ReferenceInstruction)?.reference.let { ref ->
                    ref is MethodReference &&
                        ref.name == "m0" &&
                        ref.definingClass == "Lcom/tflix/rebuilt/MainActivity;"
                }
        }
        if (m0CallIndex < 0) {
            throw PatchException("Could not find the sponsor gate call (m0) in w1/C.onClick")
        }
        onClick.replaceInstruction(
            m0CallIndex,
            "invoke-virtual {v11, v0}, Lcom/tflix/rebuilt/MainActivity;->A(Landroid/content/Intent;)V",
        )

        // ------------------------------------------------------------------
        // Core kill 2: SponsorActivity.onCreate — return RESULT_OK and close
        // immediately. onActivityResult treats null data + -1 exactly like
        // the normal browser visit (stamp last_opened, show sponsor_thanks,
        // continue playback), so any code path that still opens the sponsor
        // activity self-cancels instead of showing the bet-site redirect.
        // ------------------------------------------------------------------
        sponsorOnCreate.replaceWithCleanBody(
            owner = sponsorClass,
            registerCount = sponsorOnCreate.implementation!!.registerCount,
            smaliBody = """
                invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
                const/4 v0, -0x1
                invoke-virtual {p0, v0}, Landroid/app/Activity;->setResult(I)V
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent(),
        )

        // ------------------------------------------------------------------
        // Option: hide the feed's ADVERTISEMENT banner builder (pure UI).
        // ------------------------------------------------------------------
        if (hideFeedBanner == true) {
            bannerBuilder.replaceWithCleanBody(
                owner = bannerClass,
                registerCount = bannerBuilder.implementation!!.registerCount,
                smaliBody = "return-void",
            )
        }

        // ------------------------------------------------------------------
        // Option: force-update bypass. q1/b.b is the single tflix_force_update
        // reader (its only caller is w1/U0, which calls String.length() on the
        // result without a null check); returning "" keeps that caller safe
        // while never notifying the update listeners, so no force-update
        // dialog can appear. The manual in-app update flow is untouched.
        // ------------------------------------------------------------------
        if (bypassForceUpdate == true) {
            forceReader.replaceWithCleanBody(
                owner = forceClass,
                registerCount = forceReader.implementation!!.registerCount,
                smaliBody = """
                    const-string v0, ""
                    return-object v0
                """.trimIndent(),
            )
        }

        // ------------------------------------------------------------------
        // Option marker (idempotency + bundle re-apply support)
        // ------------------------------------------------------------------
        val marker = ImmutableMethod(
            gateClass.type,
            optionMarker,
            emptyList(),
            "V",
            0x9,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(0),
        ).toMutable()
        marker.addInstructions(0, "return-void")
        check(gateClass.methods.add(marker))
        }
        applyTflixClean(hidePromo == true, bypassForceUpdate == true)
        applyTflixWelcomeDefault(welcomeOff == true)
    }
}
