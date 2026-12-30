package app.template.patches.firefox.misc.promotions

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.returnEarly
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.params
import app.template.patches.firefox.shared.registers
import app.template.patches.firefox.shared.returnNull
import app.template.patches.firefox.shared.returnUnit
import app.template.patches.firefox.shared.settingsGetter
import app.template.patches.firefox.shared.smali
import app.template.patches.firefox.shared.typeRef
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val NIMBUS_MESSAGING_STORAGE = "Lmozilla/components/service/nimbus/messaging/NimbusMessagingStorage;"
internal const val MESSAGE_NOTIFICATION_WORKER = "Lorg/mozilla/fenix/messaging/MessageNotificationWorker;"
internal const val HOME_ACTIVITY = "Lorg/mozilla/fenix/HomeActivity;"
internal const val SET_AS_DEFAULT_PROMPT_LAMBDA = "Lorg/mozilla/fenix/HomeActivity\$maybeShowSetAsDefaultBrowserPrompt\$1;"
internal const val ONBOARDING_MAPPER_LAMBDA_PREFIX = "Lorg/mozilla/fenix/onboarding/view/OnboardingMapperKt\$\$"
internal const val ONBOARDING_CARD_DATA = "Lorg/mozilla/fenix/nimbus/OnboardingCardData;"
internal const val ONBOARDING_CARD_TYPE = "Lorg/mozilla/fenix/nimbus/OnboardingCardType;"
internal const val CONTINUOUS_ONBOARDING_FEATURE = "Lorg/mozilla/fenix/onboarding/continuous/ContinuousOnboardingFeature;"
internal const val SHOW_REVIEW_PROMPT_BINDING = "Lorg/mozilla/fenix/reviewprompt/ShowReviewPromptBinding;"

@Suppress("unused")
val hidePromotionalPromptsPatch = bytecodePatch(
    name = "Hide promotional prompts",
    description = "Hides default browser, rating and promo prompts.",
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    execute {
        // â”€â”€ 1. Nimbus messages (home cards, notifications): there is never a next message â”€â”€â”€
        //  getNextMessage(surface, messages, attributes) is the public entry every surface asks; its
        //  private 4-argument overload is only called from it. The result is nullable.
        concreteMethod(NIMBUS_MESSAGING_STORAGE, "getNextMessage", listOf("Ljava/lang/String;", "Ljava/util/List;", "Ljava/util/Map;"))
            .returnNull()

        // â”€â”€ 2. Microsurveys read as switched off â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        settingsGetter("getMicrosurveyFeatureEnabled").returnEarly(false)

        // â”€â”€ 3. The message notification worker succeeds without posting anything â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        //  162.0 renamed the Kotlin Continuation parameter (Ly64) and WorkManager's
        //  Result.Success (androidx.work.b$a$c), so find doWork by shape and construct the same
        //  success class its stock body builds.
        val worker = mutableClassDefBy(MESSAGE_NOTIFICATION_WORKER)
        val doWork = worker.methods.singleOrNull {
            it.name == "doWork" && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 1
        } ?: throw PatchException("$MESSAGE_NOTIFICATION_WORKER->doWork(Continuation) not found")
        val successType = doWork.insns().firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                insn.typeRef()?.takeIf { it.startsWith("Landroidx/work/") && '$' in it }
            } else null
        } ?: throw PatchException("$MESSAGE_NOTIFICATION_WORKER->doWork builds no androidx.work result")
        val successInit = doWork.insns().firstNotNullOfOrNull { insn ->
            insn.methodRef()?.takeIf {
                insn.opcode == Opcode.INVOKE_DIRECT && it.definingClass == successType && it.name == "<init>" &&
                    it.parameterTypes.isEmpty()
            }
        } ?: throw PatchException("$MESSAGE_NOTIFICATION_WORKER->doWork builds no $successType")
        doWork.addInstructionsChecked(
            0,
            """
                new-instance v0, $successType
                invoke-direct {v0}, ${successInit.smali()}
                return-object v0
            """,
        )

        // â”€â”€ 4. "Set as default browser" system prompt at start: Firefox reads as default â”€â”€â”€â”€
        //  162.0 no longer calls Browsers.isDefaultBrowser in onCreate. The prompt is built from
        //  HomeActivity$maybeShowSetAsDefaultBrowserPrompt$1 and a shared Liw action, guarded by
        //  shouldShowSetAsDefaultPrompt() && !uc2$a.b(Context) && sdk >= Q. Force the
        //  default-browser check true (the same result the old patch forced) so the prompt is skipped.
        val onCreate = concreteMethod(HOME_ACTIVITY, "onCreate", listOf("Landroid/os/Bundle;"))
        val onCreateInsns = onCreate.insns()
        val prompt = onCreateInsns.indices.singleOrNull { i ->
            onCreateInsns[i].opcode == Opcode.SGET_OBJECT &&
                onCreateInsns[i].fieldRef()?.let {
                    it.definingClass == SET_AS_DEFAULT_PROMPT_LAMBDA && it.name == "INSTANCE" &&
                        it.type == SET_AS_DEFAULT_PROMPT_LAMBDA
                } == true
        } ?: throw PatchException("$HOME_ACTIVITY.onCreate does not build $SET_AS_DEFAULT_PROMPT_LAMBDA")
        val skip = (prompt - 1 downTo maxOf(0, prompt - 12)).firstOrNull {
            onCreateInsns[it].opcode == Opcode.IF_NEZ
        } ?: throw PatchException("$HOME_ACTIVITY.onCreate: no if-nez guard before the default-browser prompt")
        val defaultRegister = (onCreateInsns[skip] as OneRegisterInstruction).registerA
        val moveResult = (skip - 1 downTo maxOf(0, skip - 40)).firstOrNull {
            onCreateInsns[it].opcode == Opcode.MOVE_RESULT &&
                (onCreateInsns[it] as OneRegisterInstruction).registerA == defaultRegister
        } ?: throw PatchException("$HOME_ACTIVITY.onCreate: the prompt guard has no move-result v$defaultRegister")
        val guardCall = onCreateInsns[moveResult - 1]
        val guardRef = guardCall.methodRef()
        if (guardCall.opcode != Opcode.INVOKE_STATIC || guardRef == null || guardRef.returnType != "Z" ||
            guardRef.parameterTypes.map(CharSequence::toString) != listOf("Landroid/content/Context;")
        ) {
            throw PatchException(
                "$HOME_ACTIVITY.onCreate: the default-browser prompt guard is not a static (Context)Z call: " +
                    "${guardCall.opcode} $guardRef",
            )
        }
        onCreate.requireNoBranchTargetAt(moveResult + 1, "forcing the default-browser check true")
        onCreate.addInstructionChecked(moveResult + 1, "const/4 v$defaultRegister, 0x1")

        // â”€â”€ 5. Onboarding: no "Set as default" card and no Sync sign-in page â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        //  toPageUiData filters the Nimbus cards through an R8 lambda capturing boolean flags
        //  (showDefaultBrowser, showNotification, showAddWidget, showToolbar up to 159.0.1; only
        //  showDefaultBrowser in 160.0), found by shape: the only Function1 in OnboardingMapperKt
        //  whose <init> takes nothing but booleans. Its first flag is forced false. The Sync
        //  sign-in card has no flag (it only checks the card's enabled), so the filter answers
        //  false for SYNC_SIGN_IN. Terms of service and marketing pages stay (and any
        //  notification, widget or toolbar card an older build has); sign-in in the menu and
        //  settings is untouched.
        val lambdas = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(ONBOARDING_MAPPER_LAMBDA_PREFIX) &&
                "Lkotlin/jvm/functions/Function1;" in classDef.interfaces &&
                classDef.methods.any { m -> m.name == "<init>" && m.params().let { it.isNotEmpty() && it.all { p -> p == "Z" } } }
            ) {
                lambdas += classDef.type
            }
        }
        val lambdaType = lambdas.singleOrNull()
        if (lambdaType == null && lambdas.isNotEmpty()) {
            throw PatchException("Expected at most one OnboardingMapperKt Function1 with an all-boolean <init>, found $lambdas")
        }
        if (lambdaType != null) {
        val lambda = firefoxClass(lambdaType)
        val flags = lambda.methods.single { it.name == "<init>" }.params().size
        val lambdaInit = concreteMethod(lambda.type, "<init>", List(flags) { "Z" })
        val filter = concreteMethod(lambda.type, "invoke", listOf("Ljava/lang/Object;"))
        // Proves p1 is the DEFAULT_BROWSER flag (158.0: f$0, WhenMappings case 1 = ordinal 1)
        // before anything is edited; a reordered capture list fails here instead of hiding
        // another card. p1 = v(registers - flags): this plus the boolean flags (four up to 159.0.1,
        // one in 160.0 once the notification, widget and toolbar cards left the enum).
        proveOnboardingCardFlag(
            lambdaType = lambda.type,
            init = lambdaInit,
            initRegister = lambdaInit.implementation!!.registerCount - flags,
            filter = filter,
            enumType = ONBOARDING_CARD_TYPE,
            constant = "DEFAULT_BROWSER",
        )
        lambdaInit.addInstructionChecked(0, "const/4 p1, 0x0")

        val filterInsns = filter.insns()
        if (filterInsns.firstOrNull()?.let { it.opcode == Opcode.CHECK_CAST && it.typeRef() == ONBOARDING_CARD_DATA } != true) {
            throw PatchException("${lambda.type}->invoke does not start by casting to $ONBOARDING_CARD_DATA")
        }
        val cardTypeCasts = filterInsns.indices.filter {
            filterInsns[it].opcode == Opcode.CHECK_CAST && filterInsns[it].typeRef() == ONBOARDING_CARD_TYPE
        }
        val cardTypeCast = cardTypeCasts.singleOrNull()
            ?: throw PatchException("${lambda.type}->invoke casts to $ONBOARDING_CARD_TYPE ${cardTypeCasts.size} times, expected 1")
        val cardType = (filterInsns[cardTypeCast] as OneRegisterInstruction).registerA
        val locals = filter.implementation!!.registerCount - 2
        // A scratch local other than the card type, written before it is read on the stock path
        // (158.0: v1, set by the WhenMappings sget-object or the const/4 0x1 that follows).
        val scratch = (0 until minOf(locals, 16)).firstOrNull { it != cardType }
            ?: throw PatchException("${lambda.type}->invoke has no scratch register")
        val nextUse = filterInsns.drop(cardTypeCast + 1).firstOrNull { scratch in it.registers() }
        if (nextUse == null || nextUse.opcode !in setOf(Opcode.SGET_OBJECT, Opcode.CONST_4, Opcode.CONST_16)) {
            throw PatchException("${lambda.type}->invoke reads v$scratch before writing it (${nextUse?.opcode})")
        }
        filter.addInstructionsWithLabelsChecked(
            cardTypeCast + 1,
            """
                sget-object v$scratch, $ONBOARDING_CARD_TYPE->SYNC_SIGN_IN:$ONBOARDING_CARD_TYPE
                if-ne v$cardType, v$scratch, :stock
                const/4 v$scratch, 0x0
                invoke-static {v$scratch}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v$scratch
                return-object v$scratch
            """,
            ExternalLabel("stock", filter.getInstruction(cardTypeCast + 1)),
        )
        }

        // â”€â”€ 6. Follow-up onboarding (day 2/3 default browser, day 5 sign-in, day 7 VPN) â”€â”€â”€â”€â”€
        concreteMethod(CONTINUOUS_ONBOARDING_FEATURE, "start", emptyList()).returnEarly()

        // â”€â”€ 7. The automatic rating prompt never opens â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        //  The binding that reacts to "eligible" returns Unit at once. Settings > Rate on Google
        //  Play calls tryLaunchPlayStoreReview directly and keeps working. 162.0 renamed the
        //  Kotlin Flow and Continuation types, so match onState by shape.
        val reviewPrompt = mutableClassDefBy(SHOW_REVIEW_PROMPT_BINDING)
        val onState = reviewPrompt.methods.singleOrNull {
            it.name == "onState" && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 2
        } ?: throw PatchException("$SHOW_REVIEW_PROMPT_BINDING->onState(Flow, Continuation) not found")
        onState.returnUnit()

        // -- 8. The "set as default browser" banner in the menu, and its dot on the menu button --
        //  Both ask this getter; the banner's own close button stores the same false.
        settingsGetter("getShouldShowMenuBanner").returnEarly(false)
    }
}
