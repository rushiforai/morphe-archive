/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val NOTIFICATION = "Lcom/weather/corgikit/sdui/rendernodes/notification/"
private const val STATE = "${NOTIFICATION}ManageNotificationUiState;"
private const val ROW = "${NOTIFICATION}AlertsInLocation;"
private const val MARKETING_TYPE = "${NOTIFICATION}MarketingAlertType;"
private const val ALERT_TYPE = "Lcom/weather/upsx/model/AlertType;"
private const val PERSISTENT_MAP = "Lkotlinx/collections/immutable/PersistentMap;"

private val notificationDefaultsFingerprint = Fingerprint(
    returnType = PERSISTENT_MAP,
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/context/usecases/notification/NotificationSelectionsKt;" &&
            method.name == "defaultNotificationSelections"
    },
)

private val onboardingSubscriptionsFingerprint = Fingerprint(
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/sdui/rendernodes/onboarding/CompleteOnboardingUseCase;" &&
            method.name == "subscribeAlerts" && method.implementation != null
    },
)

@Suppress("unused")
val hideNewsNotificationsPatch = patch(
    name = "Hide news and promotion notifications",
    description = "Removes Breaking News, Top Stories and App News and Promotions from Notifications and skips their default opt-ins.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Notifications")

    execute {
        val state = mutableClassDefBy(STATE)
        state.methods.add(
            ImmutableMethod(
                STATE,
                "fakhFilterNewsNotifications",
                listOf(ImmutableMethodParameter("Ljava/util/Map;", null, null)),
                "Ljava/util/Map;",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(7),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        new-instance v0, Ljava/util/LinkedHashMap;
                        invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V
                        invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;
                        move-result-object v1
                        invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
                        move-result-object v1

                        :next
                        invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                        move-result v2
                        if-eqz v2, :done
                        invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                        move-result-object v2
                        check-cast v2, Ljava/util/Map${'$'}Entry;
                        invoke-interface {v2}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
                        move-result-object v3
                        check-cast v3, $ROW
                        invoke-virtual {v3}, $ROW->getMarketingAlertType()$MARKETING_TYPE
                        move-result-object v4
                        sget-object v5, $MARKETING_TYPE->TOP_STORIES:$MARKETING_TYPE
                        if-eq v4, v5, :next
                        sget-object v5, $MARKETING_TYPE->MARKETING:$MARKETING_TYPE
                        if-eq v4, v5, :next
                        invoke-virtual {v3}, $ROW->getLocationWrapper()${NOTIFICATION}LocationWrapper;
                        move-result-object v4
                        instance-of v4, v4, ${NOTIFICATION}GlobalLocation;
                        if-nez v4, :next
                        invoke-interface {v2}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;
                        move-result-object v2
                        invoke-interface {v0, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        goto :next

                        :done
                        return-object v0
                    """,
                )
            },
        )
        for (name in listOf("getTrendingTopics", "getOtherUpdates")) {
            val getter = state.methods.single { it.name == name && it.parameterTypes.isEmpty() }
            val result = getter.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            if (result < 0) throw PatchException("Missing return in $name")
            val register = (getter.implementation!!.instructions[result] as OneRegisterInstruction).registerA
            getter.addInstructions(
                result,
                """
                    invoke-static/range {v$register .. v$register}, $STATE->fakhFilterNewsNotifications(Ljava/util/Map;)Ljava/util/Map;
                    move-result-object v$register
                """,
            )
        }

        val defaults = notificationDefaultsFingerprint.method
        val result = defaults.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        if (result < 0) throw PatchException("Missing notification defaults result")
        val register = (defaults.implementation!!.instructions[result] as OneRegisterInstruction).registerA
        if (register < 2 || register > 15) throw PatchException("Unexpected notification defaults registers")
        defaults.addInstructions(
            result,
            """
                sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                const-string v0, "Onboarding:topStories"
                invoke-interface {v$register, v0, v1}, $PERSISTENT_MAP->put(Ljava/lang/Object;Ljava/lang/Object;)$PERSISTENT_MAP
                move-result-object v$register
                const-string v0, "Onboarding:appNewsAndMarketing"
                invoke-interface {v$register, v0, v1}, $PERSISTENT_MAP->put(Ljava/lang/Object;Ljava/lang/Object;)$PERSISTENT_MAP
                move-result-object v$register
            """,
        )

        // The locale guard is the only entrance to the automatic Breaking News opt-in.
        val onboarding = onboardingSubscriptionsFingerprint.method
        val instructions = onboarding.implementation!!.instructions
        val news = instructions.indices.single {
            (instructions[it] as? ReferenceInstruction)?.reference?.toString() == "$ALERT_TYPE->NEWS:$ALERT_TYPE"
        }
        val guard = news - 2
        val branch = instructions[guard]
        if (branch.opcode != Opcode.IF_EQZ || instructions[guard - 1].opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Missing Breaking News onboarding guard")
        }
        onboarding.addInstructions(guard, "const/16 v${(branch as OneRegisterInstruction).registerA}, 0x0")
    }
}
