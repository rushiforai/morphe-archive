package app.template.patches.flashscore.ads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.flashscore.premium.subscriptionKeyField
import app.template.patches.flashscore.shared.ForcedConfigValue
import app.template.patches.flashscore.shared.forceRemoteConfigValues
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Since 26.11.4 R8 repackages Google's next-generation Mobile Ads SDK into ads_mobile_sdk.* (only
// AdActivity and a few internal classes keep their names), so the SDK surface can no longer be
// hooked by name (same as 365Scores 14.9.8). The patch works at the app layer instead, on
// kept classes, stable config key names and stable preference keys:
//   1. The ADS_ENABLED remote-config switch answers false. It is the app's own ads kill switch:
//      AdvertZone, the zone id resolver, the embedded list/news ad components and the screens'
//      ad states all read it. ADS_AMAZON_ENABLED (APS bidding) answers false too.
//   2. AdvertZone (every ad slot, including its bookmaker WebView provider) collapses itself
//      instead of loading, so no empty placeholder is left behind. The sponsored bookmaker
//      strip, bonus strip and odds are not ad slots; Hide betting content covers them.
//   3. The interstitial manager has no ad unit id, so it takes its own "no unit configured" exit
//      and never loads or shows an interstitial (it does not read ADS_ENABLED).
//   4. The video player never receives a VMAP response, so IMA video ads are never requested.
//   5. Meta Audience Network's content provider (manifest-declared, auto-starts the SDK) returns
//      early, so that SDK is not started at process start.
//   6. The Settings screen's "Upgrade to Flashscore+ / Remove banner ads" row stays hidden: there are
//      no banners left to remove. A real subscriber's "manage" row is untouched.
// The Google SDK itself may still initialise (its app-side caller is an R8-merged lambda with no
// stable anchor); with no ad requested it shows nothing.
private const val ADS_HELPER_NAME = "morpheAdsGet"
private const val ADS_ENABLED = "ADS_ENABLED"
private const val UPGRADE_OFFER_HELPER_NAME = "morpheUpgradeOfferState"
private const val SETTINGS_ACTIVITY = "Leu/livesport/LiveSport_cz/view/settings/SettingsActivity;"
private val FORCED_KEYS = linkedMapOf(
    ADS_ENABLED to ForcedConfigValue.FALSE,
    "ADS_AMAZON_ENABLED" to ForcedConfigValue.FALSE,
)

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads."
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    execute {
        // 1. Remote config: ads off. Chains with Hide betting content's helper on the same get().
        forceRemoteConfigValues(
            patchName = "Disable ads",
            helperName = ADS_HELPER_NAME,
            forced = FORCED_KEYS,
            required = setOf(ADS_ENABLED),
        )

        // 2. AdvertZone: do what the app itself does when ads are disabled (GONE, then the
        // (I)V helper that resets the min height and reports the visibility) and return
        // before any provider is picked. The helper is found by its setMinHeight call.
        val advertZone = AdvertZoneLoadFingerprint.classDef.type
        val collapse = mutableClassDefBy(advertZone).methods.singleOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroidx/constraintlayout/widget/ConstraintLayout;" &&
                        ref.name == "setMinHeight"
                } == true
        } ?: throw PatchException("AdvertZone has no single (I)V setMinHeight helper")
        // The load method has many locals, so p0 is beyond the 4-bit range of invoke-virtual.
        AdvertZoneLoadFingerprint.method.addInstructionsChecked(
            0,
            """
                move-object/from16 v0, p0
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                invoke-virtual {v0, v1}, $advertZone->${collapse.name}(I)V
                return-void
            """.trimIndent()
        )

        // 3. Interstitials: the manager's ad unit id getter (its only ()String method) answers "".
        // Its load entry point checks that id's length first and returns when it is empty, which
        // is required here so an empty id is a state the app handles.
        val manager = InterstitialManagerConstructorFingerprint.classDef
        val unitId = manager.methods.singleOrNull {
            it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        } ?: throw PatchException("${manager.type} has no single ()String ad unit id getter")
        val guarded = manager.methods.any { method ->
            val refs = method.implementation?.instructions
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                ?.toList().orEmpty()
            val call = refs.indexOfFirst { it.definingClass == manager.type && it.name == unitId.name && it.parameterTypes.isEmpty() }
            call >= 0 && refs.getOrNull(call + 1)?.let { it.definingClass == "Ljava/lang/String;" && it.name == "length" } == true
        }
        if (!guarded) throw PatchException("${manager.type}: no method checks ${unitId.name}()'s length before loading")
        unitId.addInstructionsChecked(
            0,
            """
                const-string v0, ""
                return-object v0
            """.trimIndent()
        )

        // 4. Video ads: drop the VMAP response before it is stored on the media item.
        VideoMediaConstructorFingerprint.method.addInstructionsChecked(0, "const/4 p3, 0x0")

        // 5. Meta Audience Network: its ContentProvider (declared in the manifest, so it runs at
        // process start) returns at once without initialising the SDK. The stock body ends with
        // false on both paths and Android ignores onCreate()'s return value, so true is harmless.
        // The Vungle provider is left alone.
        MetaAudienceNetworkProviderFingerprint.method.addInstructionsChecked(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 6. The upgrade row.
        hideUpgradeOffer()
    }
}

/**
 * The Settings screen's flow collector casts the row's state and hides the row when it is HIDDEN. The
 * state goes through a helper right after that cast: SUBSCRIBE becomes HIDDEN, the rest passes.
 */
private fun BytecodePatchContext.hideUpgradeOffer() {
    val state = UpgradeOfferStateFingerprint.classDef.type
    val constants = UpgradeOfferStateFingerprint.method.implementation!!.instructions.toList()
    val hidden = subscriptionKeyField(state, constants, "HIDDEN")
    val subscribe = subscriptionKeyField(state, constants, "SUBSCRIBE")
    if (hidden == null || subscribe == null) throw PatchException("Disable ads: $state has no HIDDEN or SUBSCRIBE field")

    // The only class holding the Settings activity whose method compares the state with HIDDEN and
    // sets a view's visibility.
    val renderers = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.fields.any { it.type == SETTINGS_ACTIVITY }) {
            classDef.methods.filter { it.rendersUpgradeOffer(hidden) }.forEach { renderers += classDef to it }
        }
    }
    val (rendererClass, renderer) = renderers.singleOrNull()
        ?: throw PatchException("Disable ads: ${renderers.size} upgrade row renderers, expected one")

    val mutableClass = mutableClassDefBy(rendererClass)
    val method = mutableClass.methods.single {
        it.name == renderer.name && it.returnType == renderer.returnType &&
            it.parameterTypes.map(CharSequence::toString) == renderer.parameterTypes.map(CharSequence::toString)
    }
    val casts = method.implementation!!.instructions.withIndex().filter { (_, insn) ->
        insn.opcode == Opcode.CHECK_CAST && ((insn as ReferenceInstruction).reference as TypeReference).type == state
    }
    val cast = casts.singleOrNull()
        ?: throw PatchException("Disable ads: ${casts.size} casts to $state in the upgrade row renderer, expected one")
    val register = (cast.value as OneRegisterInstruction).registerA

    val helper = ImmutableMethod(
        rendererClass.type, UPGRADE_OFFER_HELPER_NAME, listOf(ImmutableMethodParameter(state, null, null)), state,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(2),
    ).toMutable()
    helper.addInstructionsWithLabelsChecked(
        0,
        """
            sget-object v0, $subscribe
            if-ne p0, v0, :keep
            sget-object p0, $hidden
            :keep
            return-object p0
        """.trimIndent()
    )
    mutableClass.methods.add(helper)

    method.requireNoBranchTargetAt(cast.index + 1, "upgrade row state")
    method.addInstructionsChecked(
        cast.index + 1,
        """
            invoke-static/range { v$register .. v$register }, ${rendererClass.type}->$UPGRADE_OFFER_HELPER_NAME($state)$state
            move-result-object v$register
        """.trimIndent()
    )
}

private fun Method.rendersUpgradeOffer(hidden: FieldReference): Boolean {
    val references = implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference } ?: return false
    return references.any { it is FieldReference && it == hidden } &&
        references.any { it is MethodReference && it.name == "setVisibility" && it.definingClass == "Landroid/view/View;" }
}
