package app.template.patches.taskito.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_TASKITO
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

internal const val TASKITO_FEATURES = "Lcom/fenchtose/reflog/features/"
internal const val TASKITO_LAUNCH_ARBITER = "Lcom/fenchtose/reflog/core/launch/LaunchArbiter;"
internal val TASKITO_TIPS = listOf("reminders_intro", "import_calendar", "theme settings")
internal val TASKITO_REVIEW_SHEET = listOf("in_app_review_flow_started", "in_app_review_positive_cta")

private fun Method.calls() = implementation?.instructions?.toList().orEmpty().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

// Says whether a timeline tip may show now (banners.m.d). The analytics question has its own check and stays.
internal object TipEligibleFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Context;", "L", "L"),
    strings = TASKITO_TIPS,
    custom = { method, _ -> method.definingClass.startsWith("${TASKITO_FEATURES}banners/") },
)

/** The What's new check (whatsnew.d.f): once per launch it asks the launch queue for its turn and shows the sheet. */
internal fun Method.isWhatsNewCheck() = definingClass.startsWith("${TASKITO_FEATURES}whatsnew/") && returnType == "V" && parameterTypes.isEmpty() &&
    calls().let { calls ->
        calls.any { it.definingClass == TASKITO_LAUNCH_ARBITER && it.returnType == "I" } &&
            calls.any { it.definingClass == TASKITO_LAUNCH_ARBITER && it.returnType == "V" }
    }

internal object WhatsNewFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ -> method.isWhatsNewCheck() },
)

/** Publishes the review card's state (review.c.N) when the last one is long enough ago. */
internal fun Method.isReviewCard() = definingClass.startsWith("${TASKITO_FEATURES}user/review/") && returnType == "V" &&
    parameterTypes.size == 2 && parameterTypes[0].startsWith("L") && parameterTypes[1].toString() == "I" &&
    calls().let { calls -> calls.any { it.name == "elapsedRealtime" } && calls.any { it.name == "setValue" } }

internal object ReviewCardFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ -> method.isReviewCard() },
)

// The older review sheet (onboarding.k.H).
internal object ReviewSheetFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = TASKITO_REVIEW_SHEET,
    custom = { method, _ -> method.definingClass.startsWith("${TASKITO_FEATURES}user/onboarding/") },
)

/** The state of the introduction's timeline page (onboarding.pages.w0), told by its toString. */
internal fun ClassDef.isTimelinePageState() = type.startsWith("${TASKITO_FEATURES}onboarding/pages/") && methods.any { method ->
    method.name == "toString" && method.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith("OnboardingTimelineRevealState(") == true
    } == true
}

/** That page's button (onboarding.pages.w1.x0): asks for a review first when the state says so, else goes on. */
internal fun Method.isTimelinePageButton(state: String) = definingClass.startsWith("${TASKITO_FEATURES}onboarding/pages/") && returnType == "V" &&
    parameterTypes.size == 3 && parameterTypes[0].toString() == state && parameterTypes[2].toString() == "Landroid/view/View;" &&
    calls().count { it.definingClass == state && it.returnType == "Z" } == 2

/** The button and the index where it tests reviewEligible, its first question. */
private fun BytecodePatchContext.timelinePageButton(): Pair<MutableMethod, Int> {
    val pages = mutableListOf<ClassDef>()
    classDefForEach { if (it.type.startsWith("${TASKITO_FEATURES}onboarding/pages/")) pages += it }
    val state = pages.singleOrNull { it.isTimelinePageState() }?.type ?: throw PatchException("Disable nags: no single timeline page state")
    val found = pages.flatMap { it.methods }.singleOrNull { it.isTimelinePageButton(state) }
        ?: throw PatchException("Disable nags: no single button of the timeline page")
    val button = mutableClassDefBy(found.definingClass).methods.single { MethodUtil.methodSignaturesMatch(it, found) }
    val question = button.instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call -> call.definingClass == state && call.returnType == "Z" } == true
    }
    val answer = button.getInstruction(question + 1)
    val test = button.getInstruction(question + 2)
    if (answer.opcode != Opcode.MOVE_RESULT || test.opcode != Opcode.IF_EQZ ||
        (answer as OneRegisterInstruction).registerA != (test as OneRegisterInstruction).registerA
    ) throw PatchException("Disable nags: the timeline page's button does not start with reviewEligible")
    return button to question + 2
}

// 2026-12-23, 26.12.3: each step gives the answer stock gives when there is nothing to show.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Removes the rating prompts, timeline tips and the What's new sheet.",
) {
    compatibleWith(COMPATIBILITY_TASKITO)

    execute {
        TipEligibleFingerprint.method.addInstructionsChecked(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
        WhatsNewFingerprint.method.returnEarly()
        ReviewCardFingerprint.method.returnEarly()
        ReviewSheetFingerprint.method.returnEarly()
        // Not eligible: the introduction's button goes on to the next page, as in the stock app.
        val (button, test) = timelinePageButton()
        val eligible = button.getInstruction<OneRegisterInstruction>(test).registerA
        button.addInstructionsChecked(test, "const/4 v$eligible, 0x0")
    }
}
