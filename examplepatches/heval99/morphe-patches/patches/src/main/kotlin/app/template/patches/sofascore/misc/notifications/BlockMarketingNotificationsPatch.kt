package app.template.patches.sofascore.misc.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.spoiler.FcmMessageReceivedFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal val BLOCK_MARKETING_NOTIFICATIONS = HevalFeature(
    id = FEATURE,
    calm = true,
    name = "Hide promo banners",
    description = "Hides promotional banners, offer sheets and pop-up campaigns.",
    category = SofascoreControlsCategory.POPUPS,
)

private const val FEATURE = "sofascore.block_marketing_notifications"

/** Promotional push alerts and the local Pro offer reminder (added 2026-11-29, on by default, Calm). */
internal val BLOCK_PROMO_ALERTS = HevalFeature(
    id = "sofascore.block_promo_alerts",
    calm = true,
    name = "Block promo alerts",
    description = "Blocks promotional push alerts and offer reminders.",
    category = SofascoreControlsCategory.POPUPS,
    icon = "bell",
)

private const val PROMO_ALERTS_CLASS = "Lapp/template/extension/sofascore/PromoAlerts;"
private const val REMOTE_MESSAGE = "Lcom/google/firebase/messaging/RemoteMessage;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val DIALOG_FRAGMENT = "Landroidx/fragment/app/DialogFragment;"

// The local "special offer ends soon" reminder (a manifest receiver, so its name is kept): onReceive
// posts the Pro upgrade notification.
internal object ProOfferAlarmReceiverFingerprint : Fingerprint(
    definingClass = "Lcom/sofascore/results/event/aiInsights/EventAiInsightsAlarmReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)

// Promotional banner views (class names kept: referenced from layouts).
private val PROMO_BANNERS = listOf(
    "Lcom/sofascore/results/event/details/view/promotion/PromotionBannerView;",
    "Lcom/sofascore/results/featuredtournament/view/PromotionalOffersBannerView;",
)

// Firebase In-App Messaging's display callback. Its implementations (the FIAM display component
// and an R8 lambda wrapping it) are obfuscated, but they implement this kept interface and the
// interface keeps the method name.
private const val FIAM_DISPLAY = "Lcom/google/firebase/inappmessaging/FirebaseInAppMessagingDisplay;"

/**
 * The FirebaseInAppMessagingDisplay.displayMessage implementations to gate, so server-side In-App
 * Messaging campaigns (promo modals, cards, banners) never render while the feature is on. Empty
 * when the app does not bundle FIAM; fails when it does but no implementation has a body to gate.
 * An implementation that is already only `return-void` (a no-op stub) needs no gate.
 */
private fun BytecodePatchContext.inAppMessagingDisplays(): List<MutableMethod> {
    var bundled = false
    val displays = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type == FIAM_DISPLAY) bundled = true
        if (FIAM_DISPLAY in classDef.interfaces) displays += classDef
    }
    if (!bundled) return emptyList()
    val methods = displays.flatMap { classDef ->
        mutableClassDefBy(classDef).methods.filter {
            it.name == "displayMessage" && it.returnType == "V" && it.implementation != null &&
                it.getInstruction(0).opcode != Opcode.RETURN_VOID
        }
    }
    if (methods.isEmpty()) throw PatchException("No FirebaseInAppMessagingDisplay.displayMessage implementation found")
    return methods
}

/**
 * Keeps the view GONE while the feature is on, through setVisibility(int): an existing override
 * gets a gate that sets the argument to GONE; otherwise one is added that does the same and calls
 * the superclass. Returns the edit to make once every site is validated.
 */
private fun BytecodePatchContext.keepGone(type: String): () -> Unit {
    val classDef = mutableClassDefBy(type)
    val existing = classDef.methods.firstOrNull {
        it.name == "setVisibility" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
    }
    if (existing != null) return { existing.addHevalGate(FEATURE) { "const/16 p1, 0x8" } }
    val superclass = classDef.superclass ?: throw PatchException("$type has no superclass")
    return {
        // Three registers: v0 for the gate, p0 and p1.
        val method = ImmutableMethod(
            type,
            "setVisibility",
            listOf(ImmutableMethodParameter("I", null, null)),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    invoke-super {p0, p1}, $superclass->setVisibility(I)V
                    return-void
                """.trimIndent(),
            )
            addHevalGate(FEATURE) { "const/16 p1, 0x8" }
        }
        classDef.methods.add(method)
    }
}

/**
 * The name R8 gave DialogFragment.dismiss(): the method that only calls dismissInternal(false, false).
 * dismissAllowingStateLoss() passes true first, so it needs a second constant.
 */
private fun BytecodePatchContext.dismissName(): String {
    val matches = classDefBy(DIALOG_FRAGMENT).methods.filter { method ->
        if (method.returnType != "V" || method.parameterTypes.isNotEmpty() || !AccessFlags.PUBLIC.isSet(method.accessFlags)) return@filter false
        val code = method.implementation?.instructions?.toList() ?: return@filter false
        if (code.map { it.opcode } != listOf(Opcode.CONST_4, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID)) return@filter false
        val no = (code[0] as OneRegisterInstruction).registerA
        val call = code[1] as FiveRegisterInstruction
        val target = (code[1] as ReferenceInstruction).reference as MethodReference
        (code[0] as NarrowLiteralInstruction).narrowLiteral == 0 && call.registerD == no && call.registerE == no &&
            target.definingClass == DIALOG_FRAGMENT && target.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
    }
    return matches.singleOrNull()?.name ?: throw PatchException("$DIALOG_FRAGMENT has ${matches.size} dismiss() candidates, expected one")
}

// A Heval Controls feature: on by default, like the always-on patch it replaced.
@Suppress("unused")
val blockMarketingNotificationsPatch = sofascoreControls.featurePatch(
    BLOCK_MARKETING_NOTIFICATIONS,
    // The Manager patch keeps its name; the Patch settings row was reworded (2026-11-11) and the description (2026-11-22).
    name = "Block marketing notifications",
    description = "Hides promo banners, pop-ups and promotional notifications.",
) {
    // Validate every site before the first edit.
    classDefBy(PROMO_ALERTS_CLASS)
    val push = FcmMessageReceivedFingerprint.method
    val bundles = classDefBy(REMOTE_MESSAGE).fields.filter {
        it.type == BUNDLE && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val bundle = bundles.singleOrNull()
        ?: throw PatchException("$REMOTE_MESSAGE has ${bundles.size} Bundle fields, expected one (the message)")
    val proOffer = ProOfferAlarmReceiverFingerprint.method
    val promotionModal = PromotionModalFingerprint.method
    val banners = PROMO_BANNERS.map { keepGone(it) }
    val displays = inAppMessagingDisplays()

    // Dismiss the sheet as soon as it is created instead of populating it, so the promotional
    // content never renders.
    val dismissEarly = """
        invoke-virtual {p0}, $DIALOG_FRAGMENT->${dismissName()}()V
        return-void
    """.trimIndent()
    promotionModal.addHevalGate(FEATURE) { dismissEarly }

    banners.forEach { it() }

    displays.forEach { it.hevalReturnEarly(FEATURE) }

    // Promo alerts: the push receiver returns at entry for a promotional "notification" payload (the
    // message bundle is RemoteMessage's only Bundle field; the rule is PromoAlerts.blocksPush, which
    // passes data-only messages). Spoiler-free's gate sits at the same index; each falls through
    // into the other. The Pro offer reminder returns at once.
    push.addHevalGate(BLOCK_PROMO_ALERTS.id) { v ->
        """
            move-object/from16 $v, p1
            iget-object $v, $v, $REMOTE_MESSAGE->${bundle.name}:$BUNDLE
            invoke-static { $v }, $PROMO_ALERTS_CLASS->blocksPush($BUNDLE)Z
            move-result $v
            if-eqz $v, :heval_stock
            return-void
        """
    }
    proOffer.hevalReturnEarly(BLOCK_PROMO_ALERTS.id)
    sofascoreControls.register(BLOCK_PROMO_ALERTS)
}
