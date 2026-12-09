package app.strava.patches.upsell

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA
import app.strava.patches.shared.CoroutineSingletonsFingerprint
import app.strava.patches.shared.ModularBindViewFingerprint
import app.strava.patches.shared.ModuleDispatcherFingerprint
import app.strava.patches.shared.PredictionsCardFingerprint
import app.strava.patches.shared.StravaTargets
import app.strava.patches.shared.UpsellSheetFingerprint
import app.strava.patches.shared.prefGate
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// Module types are hidden by SHAPE, not by a fixed list, so upsell/promo types Strava adds on
// the server stay covered. Tokens never include a bare "ad" (would hit "load-…" etc.).
private val HIDE_IF_CONTAINS = listOf(
    "upsell", "sub-preview-banner", "yis", "year-in-sport", "runna-banner", "sponsored",
    "promo", "advertisement", "feed-ad", "native-ad", "dfp", "prediction", "recap", "mega-share",
)
private val HIDE_IF_EQUALS = listOf("subscriber-feature-header")

/**
 * Dispatcher preamble: hide the module when `morphe.hide.<type>` is true, defaulting to the
 * shape predicate. Uses v0–v4 (`.locals 5`, all written before read in the original body).
 */
private fun moduleGate(): String {
    fun test(op: String, token: String, n: Int) = """
        const-string v2, "$token"
        invoke-virtual {v1, v2}, Ljava/lang/String;->$op
        move-result v2
        if-eqz v2, :t$n
        const/4 v3, 0x1
        :t$n
    """.trimIndent()
    val contains = "contains(Ljava/lang/CharSequence;)Z"
    val equals = "equals(Ljava/lang/Object;)Z"
    val tests = HIDE_IF_CONTAINS.map { contains to it } + HIDE_IF_EQUALS.map { equals to it }
    return """
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v0
        if-eqz v0, :show
        const-string v1, "com.strava_preferences"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        invoke-virtual {p1}, Lcom/strava/modularframework/data/GenericLayoutModule;->getType()Ljava/lang/String;
        move-result-object v1
        if-eqz v1, :show
        const/4 v3, 0x0
        ${tests.mapIndexed { i, (op, token) -> test(op, token, i) }.joinToString("\n")}
        new-instance v4, Ljava/lang/StringBuilder;
        const-string v2, "morphe.hide."
        invoke-direct {v4, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
        invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
        move-result-object v4
        invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
        move-result-object v1
        invoke-interface {v0, v1, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
        if-eqz v0, :show
        const/4 v0, 0x0
        return-object v0
    """.trimIndent()
}

/** Prepends `prefGate(key) + exit` to the method; the original body runs when the pref is off. */
private fun MutableMethod.gate(key: String, default: Boolean, exit: String, at: Int = 0) =
    addInstructionsWithLabels(at, prefGate(key, default, "show") + "\n" + exit, ExternalLabel("show", getInstruction(at)))

/** Index right after `invoke-super …onCreate(Bundle)`. */
private fun MutableMethod.afterSuperOnCreate(): Int {
    val index = implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_SUPER && (it as ReferenceInstruction).reference.toString().contains("->onCreate(")
    }
    if (index < 0) throw PatchException("super.onCreate not found in $definingClass")
    return index + 1
}

private fun BytecodePatchContext.onCreate(type: String) =
    mutableClassDefBy(type).methods.first { it.name == "onCreate" && it.parameters.size == 1 }

private const val FINISH = "invoke-virtual {p0}, Landroid/app/Activity;->finish()V\nreturn-void"
private const val SETTINGS_ITEM = "Lcom/strava/settings/view/settings/b"

@Suppress("unused")
val removeUpsellsPatch = bytecodePatch(
    name = "Remove upsells & promos",
    description = "Hides subscription banners, upgrade pop-ups and screens, sponsored and promo " +
        "cards, the Performance Predictions banner and the Settings \"Subscriptions\" section. " +
        "Each group can be turned back on from Extra Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        // Server-driven modular UI: one gate at the dispatcher.
        ModuleDispatcherFingerprint.method.apply {
            addInstructionsWithLabels(0, moduleGate(), ExternalLabel("show", getInstruction(0)))
        }

        // Home-feed banners built by converters outside the dispatcher (.locals 6–16, v0–v2 dead).
        mapOf(
            "Lcom/strava/subscriptions/ui/modularui/modularcomponents/converters/ActivityReplayUpsellCardConverter;" to "activity-replay-upsell-card",
            "Lcom/strava/subscriptions/ui/modularui/modularcomponents/converters/SubPreviewBannerLargeConverter;" to "sub-preview-banner-large",
            "Lcom/strava/subscriptions/ui/modularui/modularcomponents/converters/SubPreviewBannerSmallConverter;" to "sub-preview-banner-small",
            "Lcom/strava/modularcomponentsconverters/SubscriberFeatureHeaderConverter;" to "subscriber-feature-header",
        ).forEach { (type, key) ->
            mutableClassDefBy(type).methods
                .first { it.name == "createModule" && it.parameters.size == 3 }
                .gate("morphe.hide.$key", true, "const/4 v0, 0x0\nreturn-object v0")
        }

        // Client-rendered Maps "Explore anywhere with confidence" card (.locals 40).
        mutableClassDefBy(StravaTargets.MAPS_DATA_PEEK_CLASS).methods
            .first { it.name == StravaTargets.MAPS_DATA_PEEK_METHOD && it.returnType == "V" && it.parameters.size == 5 }
            .gate("morphe.hide.maps-data-peek", true, "return-void")

        // Every subscription bottom-sheet upsell goes through this one method (.locals 4).
        UpsellSheetFingerprint.method.gate("morphe.hide.upsell_sheets", true, "return-void")

        // Dedicated upsell screens close straight after super.onCreate.
        listOf(
            "Lcom/strava/subscriptionsyearinsport/upsell/YearInSportUpsellActivity;",
            "Lcom/strava/subscriptionsdatapeek/BestEffortsDataPeekUpsellActivity;",
            "Lcom/strava/subscriptionsdeviceconnect/DeviceConnectUpsellActivity;",
        ).forEach { type ->
            onCreate(type).apply { gate("morphe.hide.upsell_screens", true, FINISH, afterSuperOnCreate()) }
        }

        // Celebration pop-ups: shown by default, hidden when the Extra Settings toggle is on.
        listOf(
            "Lcom/strava/celebrations/view/CelebrationActivity;",
            "Lcom/strava/challenges/challengecelebration/ChallengeCelebrationBottomSheetActivity;",
        ).forEach { type ->
            onCreate(type).apply { gate("morphe.hide.celebrations", false, FINISH, afterSuperOnCreate()) }
        }
        val sheet = "Lcom/strava/celebrations/view/CelebrationBottomSheetDialogFragment;"
        mutableClassDefBy(sheet).methods.add(
            ImmutableMethod(
                sheet,
                "show",
                listOf(
                    ImmutableMethodParameter("Landroidx/fragment/app/FragmentManager;", null, null),
                    ImmutableMethodParameter("Ljava/lang/String;", null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(6),
            ).toMutable().apply {
                addInstructions(
                    0,
                    prefGate("morphe.hide.celebrations", false, "show") + """

                        return-void
                        :show
                        invoke-super {p0, p1, p2}, Lcom/strava/celebrations/view/Hilt_CelebrationBottomSheetDialogFragment;->show(Landroidx/fragment/app/FragmentManager;Ljava/lang/String;)V
                        return-void
                    """.trimIndent(),
                )
            },
        )

        // Settings "Subscriptions" section: drop its header, "Your Strava Subscription" and Runna
        // rows where the list is built. (Its header shares one composable call with every other
        // section header, so it cannot be removed at render time.)
        mutableClassDefBy(StravaTargets.SETTINGS_ADD_CLASS).methods
            .first { it.name == StravaTargets.SETTINGS_ADD_METHOD && it.parameterTypes.map(CharSequence::toString) == listOf("$SETTINGS_ITEM;") }
            .apply {
                addInstructionsWithLabels(
                    0,
                    """
                        instance-of v0, p1, $SETTINGS_ITEM${'$'}d${'$'}e;
                        if-nez v0, :drop
                        instance-of v0, p1, $SETTINGS_ITEM${'$'}h;
                        if-nez v0, :drop
                        instance-of v0, p1, $SETTINGS_ITEM${'$'}e${'$'}d0;
                        if-eqz v0, :keep
                        :drop
                        return-void
                    """.trimIndent(),
                    ExternalLabel("keep", getInstruction(0)),
                )
            }
        mutableClassDefBy(StravaTargets.SUBSCRIPTION_ROW_CLASS).methods
            .first { it.name == "a" && AccessFlags.STATIC.isSet(it.accessFlags) && it.parameters.size == 5 }
            .addInstructions(0, "return-void")

        // Stability: Strava's "print module data" debug flag makes every ViewHolder run
        // kotlin-reflect over its data class, which crashes on metadata-less ones. Pin it false.
        ModularBindViewFingerprint.method.apply {
            val index = implementation!!.instructions.indexOfFirst { it.opcode == Opcode.SGET_BOOLEAN }
            if (index < 0) throw PatchException("Module-data logger flag read not found in bindView")
            val register = (getInstruction(index) as OneRegisterInstruction).registerA
            replaceInstruction(index, "const/16 v$register, 0x0")
        }

        // Performance Predictions: the static home card, and the live server banner behind it.
        PredictionsCardFingerprint.method.gate("morphe.hide.performance-predictions-banner", true, "return-void")

        val suspended = CoroutineSingletonsFingerprint.method.implementation!!.instructions
            .first { it.opcode == Opcode.SPUT_OBJECT }
            .let { (it as ReferenceInstruction).reference as FieldReference }
        val repo = "Lcom/strava/performancepredictions/data/RaceBannerRepositoryImpl;"
        val remote = "Lcom/strava/performancepredictions/data/remote/RaceBannerRemoteDataSource;"
        mutableClassDefBy(repo).methods.apply {
            // The 3-instruction delegate has only p0/p1, so rebuild it with room for the gate.
            // When hidden it parks on COROUTINE_SUSPENDED and never resumes: the flow never emits.
            val original = first { it.name == "getSuggestedRaces" }
            val continuation = original.parameterTypes.single()
            remove(original)
            add(
                ImmutableMethod(
                    repo, original.name, original.parameters, original.returnType, original.accessFlags,
                    original.annotations, null, MutableMethodImplementation(5),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        prefGate("morphe.hide.performance-predictions-banner", true, "show") + """

                            sget-object v0, ${suspended.definingClass}->${suspended.name}:${suspended.type}
                            return-object v0
                            :show
                            iget-object v0, p0, $repo->remoteDataSource:$remote
                            invoke-virtual {v0, p1}, $remote->getSuggestedRaces($continuation)Ljava/lang/Object;
                            move-result-object v0
                            return-object v0
                        """.trimIndent(),
                    )
                },
            )
        }
    }
}
