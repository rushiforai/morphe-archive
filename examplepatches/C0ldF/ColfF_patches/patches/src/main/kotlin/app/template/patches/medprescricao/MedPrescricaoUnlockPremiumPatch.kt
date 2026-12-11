package app.template.patches.medprescricao

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.MEDPRESCRICAO_COMPATIBILITY

// 26.11.0: mapper f.a(ji.b0$c)mi.j has 31 registers, but the patcher smali
// assembler limits snippet registers to v0..v15, so the whole object graph
// is built in v0..v15 with the final invoke/range laid out in v6..v15.
// A full plan/payment graph is built (not nulls): Settings/Profile screens
// dereference plan/payment fields without null checks.

private const val DOMAIN = "Lbr/com/pebmed/medprescricao/v7/feature/subscription/core/domain/model/SubscriptionModel\$"
private const val STATUS = DOMAIN + "SubscriptionStatusModel;"
private const val PERIOD = DOMAIN + "PlanPeriodModel;"
private const val CURRENCY = DOMAIN + "SubscriptionCurrencyModel;"
private const val METHOD = DOMAIN + "SubscriptionPaymentMethodModel;"
private const val GATEWAY = DOMAIN + "PlanGatewayModel;"
private const val LDT = "Lkotlinx/datetime/LocalDateTime;"

@Suppress("unused")
val medPrescricaoUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks premium subscription (Afya Whitebook).",
    default = true,
) {
    compatibleWith(MEDPRESCRICAO_COMPATIBILITY)

    execute {
        // Inserted at 0: always returns a synthetic premium domain model.
        // Original body below becomes unreachable (kept intact — clearing it
        // would leave stale try-block ranges that fail dex verification).
        SubscriptionMapperFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lmi/c;
                const-string v1, "0"
                invoke-direct {v0, v1, v1, v1}, Lmi/c;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                new-instance v1, Lmi/i;
                sget-object v2, $CURRENCY->BRAZILIAN_REAL:$CURRENCY
                const-wide/16 v3, 0x0
                const-wide/16 v5, 0x0
                const-wide/16 v7, 0x0
                move-object v9, v0
                invoke-direct/range {v1 .. v9}, Lmi/i;-><init>(${CURRENCY}DDDLmi/c;)V
                move-object v10, v1
                new-instance v1, Lmi/h;
                const/4 v2, 0x1
                const-string v3, "plus"
                move-object v4, v3
                const/4 v5, 0x0
                sget-object v6, $PERIOD->YEARLY:$PERIOD
                move-object v7, v10
                const/4 v8, 0x0
                invoke-direct/range {v1 .. v9}, Lmi/h;-><init>(ILjava/lang/String;Ljava/lang/String;Z${PERIOD}Lmi/i;Ljava/lang/String;Ljava/lang/String;)V
                move-object v14, v1
                new-instance v1, Lmi/d;
                const-string v2, "0"
                invoke-direct {v1, v2}, Lmi/d;-><init>(Ljava/lang/String;)V
                new-instance v2, Lmi/e;
                const-wide/16 v3, 0x0
                const/4 v5, 0x1
                move-object v6, v1
                invoke-direct/range {v2 .. v6}, Lmi/e;-><init>(DILmi/d;)V
                move-object v10, v2
                new-instance v2, Lmi/f;
                const-wide/16 v3, 0x0
                const-string v5, "0"
                invoke-direct/range {v2 .. v5}, Lmi/f;-><init>(DLjava/lang/String;)V
                move-object v11, v2
                new-instance v1, Lmi/g;
                sget-object v2, $METHOD->CREDIT_CARD:$METHOD
                sget-object v3, $CURRENCY->BRAZILIAN_REAL:$CURRENCY
                move-object v4, v11
                move-object v5, v10
                const/4 v6, 0x0
                sget-object v7, $GATEWAY->ANDROID:$GATEWAY
                const/4 v8, 0x0
                invoke-direct/range {v1 .. v8}, Lmi/g;-><init>(${METHOD}${CURRENCY}Lmi/f;Lmi/e;Lmi/a;${GATEWAY}Lmi/b;)V
                move-object v15, v1
                new-instance v1, $LDT
                const/16 v2, 0x834
                const/4 v3, 0x1
                const/4 v4, 0x1
                const/4 v5, 0x0
                const/4 v6, 0x0
                const/4 v7, 0x0
                const/4 v8, 0x0
                invoke-direct/range {v1 .. v8}, $LDT-><init>(IIIIIII)V
                move-object v10, v1
                new-instance v1, $LDT
                const/16 v2, 0x7c6
                invoke-direct/range {v1 .. v8}, $LDT-><init>(IIIIIII)V
                move-object v12, v1
                new-instance v6, Lmi/j;
                const/4 v7, 0x1
                const/4 v8, 0x1
                const/4 v9, 0x0
                sget-object v11, $STATUS->APPROVED:$STATUS
                move-object v13, v12
                invoke-direct/range {v6 .. v15}, Lmi/j;-><init>(IZ${LDT}${LDT}${STATUS}${LDT}${LDT}Lmi/h;Lmi/g;)V
                return-object v6
            """.trimIndent(),
        )
    }
}
