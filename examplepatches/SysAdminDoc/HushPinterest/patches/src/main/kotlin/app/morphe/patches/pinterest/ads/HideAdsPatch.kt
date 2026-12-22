/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.HOOK_TARGETS
import app.morphe.patches.pinterest.misc.extension.HookTarget
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.misc.extension.localRegisterCount
import app.morphe.patches.pinterest.misc.extension.patchLog
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.recordTargets
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.methodsWithString
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.strings
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PATCH = "Hide ads"
private const val ADS = "$EXTENSION_PACKAGE/ads/Ads;"

/** The [HOOK_TARGETS] stub that records each ad-only view and how many of its two methods are held. */
internal const val AD_VIEW_TARGETS = "adViews"

/** The consent vendor Pinterest names when it starts Google's mobile ads SDK, an enum constant. */
internal const val GOOGLE_MOBILE_ADS = "GOOGLE_MOBILE_ADS"

/** The consent vendor Pinterest names for Meta's Audience Network, an enum constant. */
internal const val META_AUDIENCE_NETWORK = "META_AUDIENCE_NETWORK"

/** The experiment Pinterest reads to switch every interstitial off from its server. */
internal const val INTERSTITIAL_KILLSWITCH = "android_ad_interstitial_killswitch"

/**
 * The experiments for Pinterest's own full-screen ad and the Google one, asked one at a time. 14.46.0
 * dropped the Google experiment: its check answers yes for the Google kinds without asking.
 */
internal const val HOUSE_INTERSTITIAL = "android_ad_house_interstitial"
internal const val GMA_INTERSTITIAL = "android_ad_gma_interstitial"

/** The source Pinterest gives its holiday and season promos in Search, and that source's name in a link. */
internal const val SEASONAL_PROMO = "slp_rec_seasonal"
private const val SOURCE_PARAMETER = "rs"

/** The extension's stub that reads a Search story's source, or its link. */
internal const val STORY_SOURCE = "storySource"

/**
 * Takes promoted pins out of the home feed, search, related pins and boards, and folds away the
 * views Pinterest only builds for an ad.
 *
 * The pins go where every page of items reaches one of three list holders ([feedListHookPatch]),
 * so an ad is gone before Pinterest counts it as shown. The four ad-only views keep their names.
 * Each one's own `setVisibility` and `onMeasure` hold it at GONE and zero size while the switch is
 * on, so it stays folded away however often Pinterest shows it again (the closeup's floating ad bar
 * shows itself on scroll). A build that renamed all four still gets the list filter, with a warning.
 *
 * Pinterest's main screen also starts Google's mobile ads SDK for accounts in its GMA experiment.
 * That launch step returns first while the switch is on, so the SDK never starts and Pinterest's own
 * "started" check keeps every Google ad load, resume and pause path idle (2026-10-05).
 *
 * 14.43.0 added Meta's Audience Network, which fills ad slots with Meta's native ads. Every way in
 * (the SDK start, the bidder token Pinterest registers, each slot's load) first asks Pinterest's
 * third-party consent check about that vendor, so the check answers no for Meta alone while the
 * switch is on. Pinterest then takes the path it takes when someone turns that consent off: the SDK
 * never starts, the token goes up empty and each slot fails as "consent_revoked" (2026-11-05).
 *
 * Since late October tapping a pin can open a full-screen ad first, with a "Continue in" countdown.
 * Pinterest asks two questions before one: its killswitch read, which every interstitial path
 * checks first, and its experiment check for the house and Google kinds. While the switch is on the
 * killswitch reads as on and the experiment check says no, so the pin-click gate opens the pin at
 * once on its own killswitch path and no prefetch runs. That gate serves both triggers Pinterest
 * wires up, a related pin tapped on a closeup and a search result. The side-swipe trigger is
 * declared, but nothing hands it to the gate (14.44.0, 2026-11-14). 14.47.0 moves the gate into the
 * killswitch's class and wires up the side swipe through it; the result it builds there answers a
 * killswitch read as on with its KILL_SWITCH result before any experiment check, so a swipe gets no
 * ad either (2026-12-12).
 *
 * Search also gets holiday and season promos that carry no ad mark at all, only the source they came
 * from (#67). Their story has no JSON names to read, so [storySource] finds the two fields through the
 * presenter that draws those promos and the extension's stub reads them (2026-12-21).
 *
 * The four views keep their names in 14.39.0.
 */
@Suppress("unused")
val hideAdsPatch = patch(
    name = PATCH,
    description = "Removes promoted pins from your home feed, search, related pins and boards, and hides panels " +
        "that only hold ads. Good for a cleaner feed. On by default. Turn it off in HushPinterest " +
        "settings > Feed.",
    default = true,
) {
    category("Ads")
    dependsOn(settingsPatch, pinterestExtensionPatch, feedListHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("hideAds")
        requireStatusMethod("feedAds")
        requireStatusMethod("adViews")
        requireStatusMethod("googleAds")
        requireStatusMethod("metaAds")
        requireStatusMethod("interstitialAds")
        requireStub(HOOK_TARGETS, AD_VIEW_TARGETS)
        requireStub(ADS, STORY_SOURCE)
        val googleAds = googleAdsStart()
        val answer = googleAds?.freeLocalsAt(PATCH, 0, 1)?.single()
        val metaConsent = metaConsentCheck()
        val metaAnswer = metaConsent?.freeLocalsAt(PATCH, 0, 1)?.single()
        val interstitials = interstitialChecks()
        val killAnswer = interstitials?.first?.freeLocalsAt(PATCH, 0, 1)?.single()
        val experimentAnswer = interstitials?.second?.freeLocalsAt(PATCH, 0, 1)?.single()

        val story = storySource()

        if (feedListHoldersHooked > 0) enableCapability("feedAds")

        if (story != null) {
            // p0 is any item on a page, p1 asks for the link instead of the source.
            writeStub(ADS, STORY_SOURCE, 3, """
                instance-of v0, p0, ${story.source.definingClass}
                if-eqz v0, :hush_no_story
                check-cast p0, ${story.source.definingClass}
                if-nez p1, :hush_link
                iget-object v0, p0, ${story.source}
                return-object v0
                :hush_link
                iget-object p0, p0, ${story.action}
                if-eqz p0, :hush_no_story
                invoke-virtual { p0 }, ${story.link}
                move-result-object v0
                return-object v0
                :hush_no_story
                const/4 v0, 0x0
                return-object v0
            """.trimIndent())
        }

        var folded = 0
        val views = mutableListOf<HookTarget>()
        AD_ONLY_VIEWS.forEach { type ->
            // The view's own name is the id the extension's HookTargets knows it by.
            val id = type.substringAfterLast('/').removeSuffix(";")
            val view = mutableClassDefByOrNull(type)
            if (view == null) {
                views += HookTarget(id, 0, VIEW_METHODS.size)
                patchLog.warning("$PATCH: this build has no $type, so that panel isn't folded away")
                return@forEach
            }
            val held = VIEW_METHODS.count { (name, parameters, helper) -> hold(view, name, parameters, helper) }
            views += HookTarget(id, held, VIEW_METHODS.size)
            if (held == 0) {
                patchLog.warning("$PATCH: $type can't take an override of setVisibility or onMeasure, so that panel isn't folded away")
                return@forEach
            }
            folded++
        }
        if (folded > 0) enableCapability("adViews")
        else patchLog.warning("$PATCH: none of the ${AD_ONLY_VIEWS.size} ad-only views is in this build; the list filter still runs")
        recordTargets(AD_VIEW_TARGETS, views)

        if (googleAds != null && answer != null) {
            googleAds.addInstructions(0, """
                invoke-static { }, $ADS->skipGoogleAds()Z
                move-result v$answer
                if-eqz v$answer, :hush_start_google_ads
                return-void
            """, ExternalLabel("hush_start_google_ads", googleAds.getInstruction(0)))
            enableCapability("googleAds")
        }

        if (metaConsent != null && metaAnswer != null) {
            // p1 is the vendor asked about; the extension answers true only for Meta.
            metaConsent.addInstructions(0, """
                invoke-static/range { p1 .. p1 }, $ADS->skipMetaConsent(Ljava/lang/Object;)Z
                move-result v$metaAnswer
                if-eqz v$metaAnswer, :hush_ask_meta_consent
                const/4 v$metaAnswer, 0x0
                return v$metaAnswer
            """, ExternalLabel("hush_ask_meta_consent", metaConsent.getInstruction(0)))
            enableCapability("metaAds")
        }

        if (interstitials != null && killAnswer != null && experimentAnswer != null) {
            val (killswitch, experiment) = interstitials
            // Both or neither, so the one capability means every interstitial question is answered.
            killswitch.addInstructions(0, """
                invoke-static { }, $ADS->killInterstitials()Z
                move-result v$killAnswer
                if-eqz v$killAnswer, :hush_read_killswitch
                const/4 v$killAnswer, 0x1
                return v$killAnswer
            """, ExternalLabel("hush_read_killswitch", killswitch.getInstruction(0)))
            experiment.addInstructions(0, """
                invoke-static { }, $ADS->skipInterstitials()Z
                move-result v$experimentAnswer
                if-eqz v$experimentAnswer, :hush_ask_interstitial
                const/4 v$experimentAnswer, 0x0
                return v$experimentAnswer
            """, ExternalLabel("hush_ask_interstitial", experiment.getInstruction(0)))
            enableCapability("interstitialAds")
        }

        enableStatus("hideAds")
    }
}

/** A Search story's own source, the action it opens, and that action's link. */
internal class StorySource(val source: FieldReference, val action: FieldReference, val link: MethodReference)

/**
 * Where a Search story keeps the source its promos are told by. The presenter that draws them names
 * [SEASONAL_PROMO] and has one method, taking nothing, that answers the source: the story's own text
 * field, or the `rs` of the link its action opens (14.47.0: `zs60.I3`, reading `v3f.C`, then `v3f.r`
 * and `v0f.d()`). Null, with a warning, unless all three are found once and the extension can read them.
 */
internal fun storySource(): StorySource? {
    val reads = methodsWithString(SEASONAL_PROMO).map { it.definingClass }.distinct()
        .filter { !it.startsWith(EXTENSION_ROOT) }.flatMap { classDefBy(it).methods }.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == STRING &&
                SOURCE_PARAMETER in method.strings() && method.calls().any { it.name == "getQueryParameter" }
        }
    val read = reads.singleOrNull()
    val fields = read?.instructions().orEmpty().filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }.distinctBy { "$it" }
    val source = fields.singleOrNull { it.type == STRING }
    val action = fields.singleOrNull { it.definingClass == source?.definingClass && it.type != STRING }
    val link = read?.calls().orEmpty().singleOrNull {
        it.definingClass == action?.type && it.parameterTypes.isEmpty() && it.returnType == STRING
    }
    if (source == null || action == null || link == null || !readable(source) || !readable(action) || !callable(link)) {
        patchLog.warning("$PATCH: where a Search story keeps its source wasn't found, so Pinterest's holiday promos in Search stay")
        return null
    }
    return StorySource(source, action, link)
}

private const val STRING = "Ljava/lang/String;"

private fun readable(field: FieldReference): Boolean {
    val owner = classDefByOrNull(field.definingClass) ?: return false
    return AccessFlags.PUBLIC.isSet(owner.accessFlags) && owner.fields.any {
        it.name == field.name && it.type == field.type && AccessFlags.PUBLIC.isSet(it.accessFlags)
    }
}

private fun callable(call: MethodReference): Boolean {
    val owner = classDefByOrNull(call.definingClass) ?: return false
    return AccessFlags.PUBLIC.isSet(owner.accessFlags) && owner.methods.any {
        it.name == call.name && it.parameterTypes.isEmpty() && it.returnType == call.returnType && AccessFlags.PUBLIC.isSet(it.accessFlags)
    }
}

/** The two methods each ad-only view is held by, their int parameters and the Ads helper each one goes through. */
private val VIEW_METHODS = listOf(
    Triple("setVisibility", listOf("I"), "adViewVisibility"),
    Triple("onMeasure", listOf("I", "I"), "adViewMeasureSpec"),
)

/**
 * Pinterest's one launch step that starts Google's mobile ads SDK: the instance method, taking
 * nothing, that names the [GOOGLE_MOBILE_ADS] consent vendor. Null, with a warning, unless exactly
 * one method fits.
 */
private fun googleAdsStart(): MutableMethod? {
    val starts = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.filterTo(starts) { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.SGET_OBJECT &&
                        ((instruction as ReferenceInstruction).reference as FieldReference).let { it.name == GOOGLE_MOBILE_ADS && it.type == it.definingClass }
                } == true
        }
    }
    if (starts.size != 1) {
        patchLog.warning("$PATCH: ${starts.size} launch steps start Google's ad SDK in this build instead of one, so it starts as usual")
        return null
    }
    return mutable(starts.single())
}

/**
 * Pinterest's consent check for third-party SDKs: the one instance method answering a boolean whose
 * only parameter is a vendor enum, a type with a static [META_AUDIENCE_NETWORK] constant of its own
 * type. Pinterest's ad models keep enums of that name too, and nothing asks them for consent. Null,
 * with a warning, unless exactly one method fits.
 */
private fun metaConsentCheck(): MutableMethod? {
    val vendors = mutableSetOf<String>()
    val askers = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        if (owner.fields.any { it.name == META_AUDIENCE_NETWORK && it.type == owner.type && AccessFlags.STATIC.isSet(it.accessFlags) }) {
            vendors += owner.type
        }
        owner.methods.filterTo(askers) { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null && method.returnType == "Z" &&
                method.parameterTypes.size == 1
        }
    }
    val checks = askers.filter { it.parameterTypes.single().toString() in vendors }
    if (checks.size != 1) {
        patchLog.warning("$PATCH: ${checks.size} consent checks ask about Meta's ad SDK in this build instead of one, so it runs as usual")
        return null
    }
    return mutable(checks.single())
}

/**
 * Pinterest's two interstitial questions, both in one class: the killswitch read, the instance
 * method answering a boolean with no parameters that names [INTERSTITIAL_KILLSWITCH], and the
 * experiment check, the instance `(kind, Z)Z` naming [HOUSE_INTERSTITIAL] (through 14.45.0 it named
 * [GMA_INTERSTITIAL] too; 14.46.0's `w6o.b` answers yes for the Google kinds without asking). The
 * pin-click gate names the house experiment too (from 14.47.0 its result builder does), but it
 * answers no boolean. Null, with a warning, unless exactly one of each fits and each has a local
 * register for its answer.
 */
private fun interstitialChecks(): Pair<MutableMethod, MutableMethod>? {
    val reads = mutableListOf<Method>()
    val checks = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in owner.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z") continue
            val read = method.parameterTypes.isEmpty()
            val check = method.parameterTypes.size == 2 && method.parameterTypes[1].toString() == "Z"
            if (!read && !check) continue
            val strings = method.implementation?.instructions?.mapNotNullTo(mutableSetOf()) { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
            } ?: continue
            if (read && INTERSTITIAL_KILLSWITCH in strings) reads += method
            if (check && HOUSE_INTERSTITIAL in strings) checks += method
        }
    }
    if (reads.size != 1 || checks.size != 1 || reads.single().definingClass != checks.single().definingClass) {
        patchLog.warning("$PATCH: this build has ${reads.size} interstitial killswitch reads and ${checks.size} interstitial " +
            "experiment checks instead of one of each in one class, so the full-screen ad on opening a pin runs as usual")
        return null
    }
    // Nothing is live at the first instruction but the parameters, so one local is all the answer needs.
    if (reads.single().localRegisterCount() == 0 || checks.single().localRegisterCount() == 0) {
        patchLog.warning("$PATCH: the interstitial killswitch read or experiment check has no local register for an answer " +
            "in this build, so the full-screen ad on opening a pin runs as usual")
        return null
    }
    return mutable(reads.single()) to mutable(checks.single())
}

/**
 * Passes each int parameter of [view]'s own [name] through [helper] before anything else runs: at
 * the start of the method when the view declares it, or in an override added here that hands the
 * result to the superclass. Returns false, changing nothing, when a class above declares the method
 * final, which an override would break at class load.
 */
private fun hold(view: MutableClass, name: String, parameters: List<String>, helper: String): Boolean {
    val signature = parameters.joinToString("")
    val rewrite = parameters.indices.joinToString("\n") { index ->
        val register = "p${index + 1}"
        "invoke-static/range { $register .. $register }, $ADS->$helper(I)I\nmove-result $register"
    }
    val declared = view.methods.firstOrNull { method ->
        method.name == name && method.returnType == "V" && method.parameterTypes.map { it.toString() } == parameters
    }
    if (declared != null) {
        if (declared.implementation == null) return false
        declared.addInstructions(0, rewrite)
        return true
    }
    var above = view.superclass
    while (above != null) {
        val owner = classDefByOrNull(above) ?: break // a framework class: View's own aren't final
        val inherited = owner.methods.firstOrNull { method ->
            method.name == name && method.parameterTypes.map { it.toString() } == parameters
        }
        if (inherited != null && AccessFlags.FINAL.isSet(inherited.accessFlags)) return false
        above = owner.superclass
    }
    val method = ImmutableMethod(
        view.type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(parameters.size + 1),
    ).toMutable()
    method.addInstructions(
        0,
        """
            $rewrite
            invoke-super/range { p0 .. p${parameters.size} }, ${view.superclass}->$name($signature)V
            return-void
        """,
    )
    view.methods.add(method)
    return true
}
