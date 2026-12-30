package com.nth.patches.daytracker.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.nth.patches.daytracker.shared.DaytrackerConstants.COMPATIBILITY_DAYTRACKER

@Suppress("unused")
val daytrackerPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Premium features, unlimited widgets, and custom themes in DayCounter by intercepting root billing responses and seeding widget preferences.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DAYTRACKER)

    execute {
        // 1. Seed "isPayed" = true in HomeWidgetPreferences on app launch (App.onCreate)
        DaytrackerAppOnCreateFingerprint.method.addInstructions(
            0,
            """
                const-string t0, "HomeWidgetPreferences"
                const/4 t1, 0x0
                invoke-virtual {p0, t0, t1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
                move-result-object t0
                invoke-interface {t0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                const-string t2, "isPayed"
                const/4 t3, 0x1
                invoke-interface {t1, t2, t3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                invoke-interface {t1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            """.trimIndent()
        )

        // 2. Intercept root Flutter MethodChannel purchase query (getAvailableItemsByType)
        //    Inject mock active purchase items for both daycounter.all and daycounter.all2
        //    when JSONArray is empty, then immediately return success.
        DaytrackerFlutterInappPurchaseFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p1}, Lorg/json/JSONArray;->length()I
                move-result t0
                if-nez t0, :has_items

                ${buildMockPurchaseSmali("daycounter.all", "GPA.1234-5678-9012-34567")}
                ${buildMockPurchaseSmali("daycounter.all2", "GPA.1234-5678-9012-34568")}

                :has_items
                invoke-virtual {p1}, Lorg/json/JSONArray;->toString()Ljava/lang/String;
                move-result-object t0
                invoke-virtual {p2, t0}, Lcom/dooboolab/flutterinapppurchase/MethodResultWrapper;->success(Ljava/lang/Object;)V
                return-void
            """.trimIndent()
        )

        // 3. Force widget isPayed checks in WidgetUtilsKt to return true after move-result
        listOf(
            DaytrackerWidgetUpdateSingleFingerprint,
            DaytrackerWidgetUpdateCollectionFingerprint
        ).forEach { fingerprint ->
            val method = fingerprint.method
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            val isPayedIndex = instructions.indexOfFirst { inst ->
                (inst.opcode == Opcode.CONST_STRING || inst.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((inst as? ReferenceInstruction)?.reference as? StringReference)?.string == "isPayed"
            }
            if (isPayedIndex != -1) {
                val getBooleanOffset = instructions.subList(isPayedIndex, instructions.size)
                    .indexOfFirst { inst ->
                        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                        inst.opcode == Opcode.INVOKE_INTERFACE &&
                            ref?.definingClass == "Landroid/content/SharedPreferences;" &&
                            ref.name == "getBoolean"
                    }
                if (getBooleanOffset != -1) {
                    val moveResultIndex = isPayedIndex + getBooleanOffset + 1
                    val moveResultInst = instructions.getOrNull(moveResultIndex)
                    if (moveResultInst?.opcode == Opcode.MOVE_RESULT && moveResultInst is OneRegisterInstruction) {
                        val resultReg = moveResultInst.registerA
                        method.addInstructions(
                            moveResultIndex + 1,
                            "const/4 v$resultReg, 0x1"
                        )
                    }
                }
            }
        }
    }
}

private fun buildMockPurchaseSmali(productId: String, transactionId: String): String =
    """
        new-instance t0, Lorg/json/JSONObject;
        invoke-direct {t0}, Lorg/json/JSONObject;-><init>()V

        const-string t1, "productId"
        const-string t2, "$productId"
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

        const-string t1, "transactionId"
        const-string t2, "$transactionId"
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

        const-string t1, "transactionDate"
        const-string t2, "1696512000000"
        invoke-static {t2}, Ljava/lang/Long;->valueOf(Ljava/lang/String;)Ljava/lang/Long;
        move-result-object t2
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

        const-string t1, "transactionReceipt"
        const-string t2, "mock_receipt"
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

        const-string t1, "purchaseToken"
        const-string t2, "mock_token"
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

        const-string t1, "signatureAndroid"
        const-string t2, "mock_signature"
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

        const-string t1, "purchaseStateAndroid"
        const/4 t2, 0x1
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

        const-string t1, "autoRenewingAndroid"
        const/4 t2, 0x1
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

        const-string t1, "isAcknowledgedAndroid"
        const/4 t2, 0x1
        invoke-virtual {t0, t1, t2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

        invoke-virtual {p1, t0}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;
    """.trimIndent()
