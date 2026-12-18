package me.toidicakhia.patches.gnav.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.LIFETIME_PRODUCT_ID
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.gnav.stubReturnBoolean
import me.toidicakhia.patches.gnav.stubReturnNull
import me.toidicakhia.patches.gnav.stubVoid
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

private fun MutableMethod.firstInstructionIndexMatching(predicate: (Int) -> Boolean): Int {
    val insns = implementation?.instructions ?: return -1
    for (idx in insns.indices) {
        if (predicate(idx)) return idx
    }
    return -1
}

private fun MutableMethod.collectInstructionMethods(): List<MethodReference> =
    implementation?.instructions.orEmpty()
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

private fun MutableMethod.collectInstructionFields(): List<FieldReference> =
    implementation?.instructions.orEmpty()
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }

@Suppress("unused")
val gnavUnlockPremiumPatch = bytecodePatch(
    name = "Unlock G Navigation Premium",
    description = "Unlocks all client-side premium features (phone & watch navigation, route preview, voice reply, voice notes, account sync, and Zepp tickets) and preserves entitlement across restarts and sign-outs.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    execute {
        // 1. Entitlement JSON parser (si3.k) + resolve core types dynamically.
        val parserMethod = EntitlementJsonParserFingerprint.method
        val si3Type = parserMethod.definingClass
        val ng1Type = parserMethod.returnType
        val parserMethods = parserMethod.collectInstructionMethods()
        val parserFields = parserMethod.collectInstructionFields()

        val hg1Ctor = parserMethods.firstOrNull { mr ->
            mr.name == "<init>" &&
                mr.parameterTypes.size == 3 &&
                mr.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                mr.parameterTypes[2].toString() == "Ljava/lang/Long;"
        } ?: throw PatchException("Failed to locate lifetime entitlement constructor in $si3Type")
        val hg1Type = hg1Ctor.definingClass
        val of6Type = hg1Ctor.parameterTypes[1].toString()

        val il8Ctor = parserMethods.firstOrNull { mr ->
            mr.name == "<init>" &&
                mr.parameterTypes.size == 2 &&
                mr.parameterTypes[1].toString() == "Ljava/lang/Long;"
        } ?: throw PatchException("Failed to locate VoiceReplyAccess constructor in $si3Type")
        val il8Type = il8Ctor.definingClass
        val rl8Type = il8Ctor.parameterTypes[0].toString()

        val t26Ctor = parserMethods.firstOrNull { mr ->
            mr.name == "<init>" &&
                mr.parameterTypes.size == 3 &&
                mr.parameterTypes[1].toString() == "Ljava/lang/Long;" &&
                mr.parameterTypes[2].toString() == "Ljava/lang/Integer;"
        } ?: throw PatchException("Failed to locate PhoneNavigationAccess constructor in $si3Type")
        val t26Type = t26Ctor.definingClass
        val v26Type = t26Ctor.parameterTypes[0].toString()

        val callbackFields = parserFields.filter { fr ->
            fr.definingClass == si3Type && fr.type == "Lkotlin/jvm/functions/Function1;"
        }.distinct()
        if (callbackFields.size != 3) {
            throw PatchException("Expected 3 entitlement callbacks on $si3Type, found ${callbackFields.size}")
        }
        val voiceReplyCallback = callbackFields[0]
        val phoneNavCallback = callbackFields[1]
        val routePreviewCallback = callbackFields[2]

        parserMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v1, v0, $si3Type->${voiceReplyCallback.name}:Lkotlin/jvm/functions/Function1;
                new-instance v2, $il8Type
                sget-object v3, $rl8Type->INCLUDED:$rl8Type
                const/4 v4, 0x0
                invoke-direct {v2, v3, v4}, $il8Type-><init>(${rl8Type}Ljava/lang/Long;)V
                invoke-interface {v1, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

                iget-object v1, v0, $si3Type->${phoneNavCallback.name}:Lkotlin/jvm/functions/Function1;
                new-instance v2, $t26Type
                sget-object v3, $v26Type->FREE:$v26Type
                const-wide v5, 0x7fffffffffffffffL
                invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v5
                invoke-direct {v2, v3, v5, v4}, $t26Type-><init>(${v26Type}Ljava/lang/Long;Ljava/lang/Integer;)V
                invoke-interface {v1, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

                iget-object v1, v0, $si3Type->${routePreviewCallback.name}:Lkotlin/jvm/functions/Function1;
                const/4 v2, 0x1
                invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v2
                invoke-interface {v1, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v1, $hg1Type
                const-string v2, "$LIFETIME_PRODUCT_ID"
                sget-object v3, $of6Type->GOOGLE_PLAY:$of6Type
                invoke-direct {v1, v2, v3, v4}, $hg1Type-><init>(Ljava/lang/String;${of6Type}Ljava/lang/Long;)V
                return-object v1
            """.trimIndent(),
        )

        // 2. Local entitlement store (l86).
        val wipeStoreMethod = PremiumStoreWipeFingerprint.method
        val l86Class = mutableClassDefBy(wipeStoreMethod.definingClass)
        val l86Type = l86Class.type
        val wipeStoreMethodName = wipeStoreMethod.name
        wipeStoreMethod.stubVoid()

        var booleanGatesPatched = 0
        for (m in l86Class.methods) {
            if (m.returnType == "Z") {
                m.stubReturnBoolean(true)
                booleanGatesPatched++
            }
        }
        if (booleanGatesPatched < 4) {
            throw PatchException("Expected at least 4 boolean entitlement gates on $l86Type, found $booleanGatesPatched")
        }

        val phoneNavGetter = l86Class.methods.singleOrNull { m ->
            m.returnType == t26Type && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing PhoneNavigationAccess getter on $l86Type")
        phoneNavGetter.addInstructions(
            0,
            """
                new-instance v0, $t26Type
                sget-object v1, $v26Type->FREE:$v26Type
                const-wide v2, 0x7fffffffffffffffL
                invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v2
                const/4 v3, 0x0
                invoke-direct {v0, v1, v2, v3}, $t26Type-><init>(${v26Type}Ljava/lang/Long;Ljava/lang/Integer;)V
                return-object v0
            """,
        )

        val routePreviewGetter = l86Class.methods.singleOrNull { m ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing route preview getter on $l86Type")
        routePreviewGetter.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
            """,
        )

        val stampGetter = l86Class.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType != "V" &&
                m.returnType != t26Type &&
                m.returnType != "Ljava/lang/Boolean;" &&
                m.referencesString("seal")
        } ?: throw PatchException("Missing sealed stamp getter on $l86Type")
        val k86Type = stampGetter.returnType
        val k86Ctor = mutableClassDefBy(k86Type).methods.singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 5
        } ?: throw PatchException("Missing 5-arg stamp constructor on $k86Type")
        val k86ParamDesc = k86Ctor.parameterTypes.joinToString("") { it.toString() }
        stampGetter.addInstructions(
            0,
            """
                new-instance v0, $k86Type
                const-wide v1, 0x7fffffffffffffffL
                const-string v3, "ALL"
                const-string v4, "FREE"
                const-wide v5, 0x7fffffffffffffffL
                const/4 v7, 0x0
                invoke-direct/range {v0 .. v7}, $k86Type-><init>($k86ParamDesc)V
                return-object v0
            """,
        )

        // 3. PhoneNavigationAccess.a(J)Z & expired/paused status dialog gate (sl4.Q).
        val t26Class = mutableClassDefBy(t26Type)
        val t26ActiveMethod = t26Class.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J"
        } ?: throw PatchException("Missing active-check method on $t26Type")
        t26ActiveMethod.stubReturnBoolean(true)

        PhoneNavStatusGateFingerprint.method.stubReturnNull()

        // 4. Voice reply store (jl8 / il8).
        val jl8Class = mutableClassDefBy(VoiceReplyStoreFingerprint.classDef.type)
        val jl8Type = jl8Class.type
        val jl8CheckMethod = jl8Class.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J"
        } ?: throw PatchException("Missing voice-reply expiry check on $jl8Type")
        jl8CheckMethod.stubReturnBoolean(true)

        val jl8ReadMethod = jl8Class.methods.singleOrNull { m ->
            m.returnType == il8Type && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing voice-reply reader on $jl8Type")
        jl8ReadMethod.addInstructions(
            0,
            """
                new-instance v0, $il8Type
                sget-object v1, $rl8Type->INCLUDED:$rl8Type
                const/4 v2, 0x0
                invoke-direct {v0, v1, v2}, $il8Type-><init>(${rl8Type}Ljava/lang/Long;)V
                return-object v0
            """,
        )

        val il8Class = mutableClassDefBy(il8Type)
        val il8ActiveMethod = il8Class.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J"
        } ?: throw PatchException("Missing active-check method on $il8Type")
        il8ActiveMethod.stubReturnBoolean(true)

        // 5. Voice Notes gate (jh7.a).
        VoiceNotesGateFingerprint.method.stubReturnNull()

        // 6. Huawei voice token refresh & clear (mn5.L & mn5.X).
        val voiceTokenCheckMethod = HuaweiVoiceTokenNeedsRefreshFingerprint.method
        val gm8Type = voiceTokenCheckMethod.parameterTypes[0].toString()
        val gm8TokenField = voiceTokenCheckMethod.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == gm8Type && fr.type == "Ljava/lang/String;"
        } ?: throw PatchException("Missing token field on $gm8Type")
        voiceTokenCheckMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $gm8Type->${gm8TokenField.name}:Ljava/lang/String;
                invoke-virtual {v0}, Ljava/lang/String;->length()I
                move-result v0
                if-nez v0, :token_present
                const/4 v0, 0x1
                return v0
                :token_present
                const/4 v0, 0x0
                return v0
            """,
        )

        val mn5Class = mutableClassDefBy(voiceTokenCheckMethod.definingClass)
        val voiceTokenClearMethod = mn5Class.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.referencesDescriptorSubstring("$gm8Type-><init>") &&
                m.referencesString("")
        } ?: throw PatchException("Missing Huawei voice token clear method on ${mn5Class.type}")
        voiceTokenClearMethod.stubVoid()

        // 7. Account sync gates & revoker (hb8.l, hb8.D, z9.b, z9.f).
        val syncVerifyMethod = AccountSyncVerifyGrantFingerprint.method
        val hb8Class = mutableClassDefBy(syncVerifyMethod.definingClass)
        val hb8Type = hb8Class.type
        val q3Ctor = syncVerifyMethod.collectInstructionMethods().firstOrNull { mr ->
            mr.name == "<init>" &&
                mr.parameterTypes.size == 2 &&
                mr.parameterTypes[0].toString() == "Z" &&
                mr.parameterTypes[1].toString() != "Ljava/lang/Throwable;"
        } ?: throw PatchException("Missing AccountDataPremiumDecision constructor in $hb8Type")
        val q3Type = q3Ctor.definingClass
        val d4Type = q3Ctor.parameterTypes[1].toString()
        syncVerifyMethod.addInstructions(
            0,
            """
                new-instance v0, $q3Type
                const/4 v1, 0x1
                const/4 v2, 0x0
                invoke-direct {v0, v1, v2}, $q3Type-><init>(Z$d4Type)V
                return-object v0
            """,
        )

        val hb8LocalGrantMethod = hb8Class.methods.singleOrNull { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                m.referencesDescriptorSubstring("(JJ)Z")
        } ?: throw PatchException("Missing local account sync grant check on $hb8Type")
        hb8LocalGrantMethod.stubReturnBoolean(true)

        val syncRevokeMethod = SyncRevokeFingerprint.method
        val z9Class = mutableClassDefBy(syncRevokeMethod.definingClass)
        syncRevokeMethod.stubVoid()
        val syncAllowedMethod = z9Class.methods.singleOrNull { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                m.referencesDescriptorSubstring("$hb8Type->")
        } ?: throw PatchException("Missing account sync gate on ${z9Class.type}")
        syncAllowedMethod.stubReturnBoolean(true)

        // 8. Remote feature switches (u57.g & u57.h).
        VoiceNotesFeatureSwitchFingerprint.method.stubVoid()
        WearOsCallsFeatureSwitchFingerprint.method.stubVoid()

        // 9. Zepp watch ticket cache (yx9.a & ga9.d).
        val zeppGetMethod = ZeppTicketGetFingerprint.method
        val zeppInsns = zeppGetMethod.implementation!!.instructions
        val premReqStrIdx = zeppGetMethod.firstInstructionIndexMatching { idx ->
            val ref = (zeppInsns[idx] as? ReferenceInstruction)?.reference as? StringReference
            ref?.string == "premium_required"
        }
        if (premReqStrIdx < 2 || zeppInsns[premReqStrIdx - 1].opcode != Opcode.IF_NEZ) {
            throw PatchException("Unexpected instruction layout before 'premium_required' in ${zeppGetMethod.definingClass}")
        }
        val moveResInsn = zeppInsns[premReqStrIdx - 2] as? OneRegisterInstruction
            ?: throw PatchException("Missing condition register before 'premium_required' in ${zeppGetMethod.definingClass}")
        if (zeppInsns[premReqStrIdx - 2].opcode == Opcode.MOVE_RESULT) {
            zeppGetMethod.replaceInstruction(premReqStrIdx - 2, "const/4 v${moveResInsn.registerA}, 0x1")
        } else {
            val ifReg = (zeppInsns[premReqStrIdx - 1] as OneRegisterInstruction).registerA
            zeppGetMethod.addInstruction(premReqStrIdx - 1, "const/4 v$ifReg, 0x1")
        }

        val zeppRefreshMethod = ZeppTicketNeedsRefreshFingerprint.method
        val xx9Type = zeppRefreshMethod.parameterTypes[0].toString()
        val xx9TicketField = zeppRefreshMethod.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == xx9Type && fr.type == "Ljava/lang/String;"
        } ?: throw PatchException("Missing ticket field on $xx9Type")
        zeppRefreshMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $xx9Type->${xx9TicketField.name}:Ljava/lang/String;
                invoke-virtual {v0}, Ljava/lang/String;->length()I
                move-result v0
                if-nez v0, :ticket_present
                const/4 v0, 0x1
                return v0
                :ticket_present
                const/4 v0, 0x0
                return v0
            """,
        )

        // 10. MainActivity gates, state initialization, expiry timer, and sign-out wipe guards.
        MainActivityIsPremiumFingerprint.method.stubReturnBoolean(true)

        val refreshUiMethod = MainActivityRefreshUiFingerprint.method
        val mainActivityClass = mutableClassDefBy(refreshUiMethod.definingClass)
        val mainActivityType = mainActivityClass.type

        val s3Field = refreshUiMethod.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == mainActivityType && fr.type == ng1Type
        } ?: throw PatchException("Missing entitlement field S3 on $mainActivityType")

        val tGetter = mainActivityClass.methods.singleOrNull { m ->
            m.returnType == il8Type && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing VoiceReplyAccess StateFlow getter on $mainActivityType")
        val m3Field = tGetter.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == mainActivityType
        } ?: throw PatchException("Missing M3 field in $mainActivityType->${tGetter.name}")
        val xz5Class = mutableClassDefBy(m3Field.type)
        val setValueMethod = xz5Class.methods.singleOrNull { m ->
            m.name == "setValue" && m.parameterTypes.size == 1 && m.returnType == "V"
        } ?: throw PatchException("Missing setValue on ${xz5Class.type}")

        refreshUiMethod.addInstructions(
            1,
            """
                iget-object v1, v0, $mainActivityType->${s3Field.name}:$ng1Type
                instance-of v1, v1, $hg1Type
                if-nez v1, :s3_already_lifetime
                new-instance v1, $hg1Type
                const-string v2, "$LIFETIME_PRODUCT_ID"
                sget-object v3, $of6Type->GOOGLE_PLAY:$of6Type
                const/4 v4, 0x0
                invoke-direct {v1, v2, v3, v4}, $hg1Type-><init>(Ljava/lang/String;${of6Type}Ljava/lang/Long;)V
                iput-object v1, v0, $mainActivityType->${s3Field.name}:$ng1Type
                :s3_already_lifetime
                iget-object v1, v0, $mainActivityType->${m3Field.name}:${m3Field.type}
                new-instance v2, $il8Type
                sget-object v3, $rl8Type->INCLUDED:$rl8Type
                const/4 v4, 0x0
                invoke-direct {v2, v3, v4}, $il8Type-><init>(${rl8Type}Ljava/lang/Long;)V
                invoke-virtual {v1, v2}, ${xz5Class.type}->${setValueMethod.name}(${setValueMethod.parameterTypes[0]})V
            """,
        )

        // Neutralize signed-out local wipe in MainActivity.onCreate (if !(R3 instanceof c5) skip l86.e() & delete()).
        val onCreateMethod = MainActivityOnCreateFingerprint.method
        val onCreateInsns = onCreateMethod.implementation!!.instructions
        val wipeCallIdx = onCreateMethod.firstInstructionIndexMatching { idx ->
            val mr = (onCreateInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            mr?.definingClass == l86Type && mr.name == wipeStoreMethodName && mr.parameterTypes.isEmpty()
        }
        if (wipeCallIdx < 3) {
            throw PatchException("Missing $l86Type->$wipeStoreMethodName call in MainActivity.onCreate")
        }
        val ifNezSignedOutIdx = (wipeCallIdx downTo 1).firstOrNull { idx ->
            onCreateInsns[idx].opcode == Opcode.IF_NEZ
        } ?: throw PatchException("Missing signed-out guard before store wipe in MainActivity.onCreate")
        if (onCreateInsns[ifNezSignedOutIdx - 1].opcode != Opcode.INSTANCE_OF) {
            throw PatchException("Unexpected opcode before signed-out guard in MainActivity.onCreate")
        }
        val signedInReg = (onCreateInsns[ifNezSignedOutIdx - 1] as TwoRegisterInstruction).registerA
        onCreateMethod.replaceInstruction(ifNezSignedOutIdx - 1, "const/4 v$signedInReg, 0x1")

        // Neutralize File.delete() in jl4.m sign-out handler.
        val signOutMethod = SignOutHandlerFingerprint.method
        val signOutInsns = signOutMethod.implementation!!.instructions
        val fileDeleteIdx = signOutMethod.firstInstructionIndexMatching { idx ->
            val mr = (signOutInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            mr?.definingClass == "Ljava/io/File;" && mr.name == "delete"
        }
        if (fileDeleteIdx < 0) {
            throw PatchException("Missing File.delete() in sign-out handler ${signOutMethod.definingClass}->${signOutMethod.name}")
        }
        signOutMethod.replaceInstruction(fileDeleteIdx, "nop")

        // Upgrade non-lifetime entitlements entering jl4.n(MainActivity, ng1, int) & neutralize tm4.j0 expiry check.
        val applyStateMethod = EntitlementApplyStateFingerprint.method
        val expiryMethodRef = applyStateMethod.collectInstructionMethods().firstOrNull { mr ->
            mr.returnType == ng1Type &&
                mr.parameterTypes.size == 2 &&
                mr.parameterTypes[0].toString() == ng1Type &&
                mr.parameterTypes[1].toString() == "J"
        } ?: throw PatchException("Missing expiry downgrader call in ${applyStateMethod.definingClass}->${applyStateMethod.name}")
        val expiryMethod = mutableClassDefBy(expiryMethodRef.definingClass).methods.singleOrNull { m ->
            m.name == expiryMethodRef.name &&
                m.returnType == ng1Type &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == ng1Type &&
                m.parameterTypes[1].toString() == "J"
        } ?: throw PatchException("Missing expiry downgrader method $expiryMethodRef")
        expiryMethod.addInstructions(0, "return-object p0")

        applyStateMethod.addInstructions(
            0,
            """
                instance-of v0, p1, $hg1Type
                if-nez v0, :keep_lifetime
                new-instance p1, $hg1Type
                const-string v0, "$LIFETIME_PRODUCT_ID"
                sget-object v1, $of6Type->GOOGLE_PLAY:$of6Type
                const/4 v2, 0x0
                invoke-direct {p1, v0, v1, v2}, $hg1Type-><init>(Ljava/lang/String;${of6Type}Ljava/lang/Long;)V
                :keep_lifetime
            """,
        )

        // Neutralize premium_access SharedPreferences removal & l86.b clear in oj4.n(Context, Z).
        val forcedSignOutMethod = ForcedSignOutWipeFingerprint.method
        val forcedInsns = forcedSignOutMethod.implementation!!.instructions
        val premPrefsIdx = forcedSignOutMethod.firstInstructionIndexMatching { idx ->
            val ref = (forcedInsns[idx] as? ReferenceInstruction)?.reference as? StringReference
            ref?.string == "premium_access"
        }
        val monitorExitIdx = (premPrefsIdx downTo 0).firstOrNull { idx ->
            forcedInsns[idx].opcode == Opcode.MONITOR_EXIT
        } ?: throw PatchException("Missing monitor-exit before premium wipe in forced sign-out handler")
        val staticCacheClearIdx = (premPrefsIdx until forcedInsns.size).firstOrNull { idx ->
            forcedInsns[idx].opcode == Opcode.SPUT_OBJECT &&
                ((forcedInsns[idx] as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == l86Type
        } ?: throw PatchException("Missing static cache clear in forced sign-out handler")
        // Preserve integer constants (such as const/4 v0/v2 = 0) initialized for later instructions
        // while neutralizing SharedPreferences/cache wipe operations.
        for (idx in (monitorExitIdx + 1)..staticCacheClearIdx) {
            val opcode = forcedInsns[idx].opcode
            if (opcode != Opcode.CONST_4 && opcode != Opcode.CONST_16 && opcode != Opcode.CONST) {
                forcedSignOutMethod.replaceInstruction(idx, "nop")
            }
        }
    }
}
