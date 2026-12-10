package io.github.segfawlt.zalo.patches.messages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO
import io.github.segfawlt.zalo.patches.tweaks.tweaksUiPatch

private const val OA_BLOCKER_CLASS = "Lcom/zing/zalo/patch/ZaloOABlocker;"
private const val CONTACT_PROFILE_CLASS = "Lcom/zing/zalo/control/ContactProfile;"
private const val CONVERSATION_CLASS = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
private const val CONTEXT_MENU_VIEW_CLASS = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;"
private const val POPOVER_VIEW_CLASS = "Lcom/zing/zalo/zdesign/component/popover/PopoverView;"
private const val DRAWABLE_CLASS = "Landroid/graphics/drawable/Drawable;"

private val profileManagerGetConversationFingerprint = Fingerprint(
    returnType = CONTACT_PROFILE_CLASS,
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("ProfileManager: getConversationProfile ownerId invalid")),
)

private val chatNotificationEntryFingerprint = Fingerprint(
    returnType = "V",
    filters = listOf(
        string("checkShowNotificationInternal ignore noti: "),
        string("Skip noti for msg ("),
    ),
)

@Suppress("unused")
val blockOfficialAccountsPatch = patch(
    name = "Block Official Accounts",
    description = "Allows selectively blocking any Official Account via long-press or Zalo Tweaks, plus an optional hide-all-except-allowlist mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(tweaksUiPatch)

    execute {
        val blockerCls = mutableClassDefBy(OA_BLOCKER_CLASS)

        // 1. Mark patch active so ZaloTweaksUI exposes the OA blocker settings entry.
        val activeMethod = blockerCls.methods.singleOrNull { m ->
            m.name == "isPatchActive" && m.parameters.isEmpty() && m.returnType == "Z"
        } ?: throw PatchException("Missing $OA_BLOCKER_CLASS->isPatchActive()Z")
        activeMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 2. Wire ZaloOABlocker.isOfficialProfile(ContactProfile)Z to ContactProfile's (t1 & 1) == 1 method.
        val contactProfileCls = classDefByOrNull(CONTACT_PROFILE_CLASS)
            ?: throw PatchException("Missing $CONTACT_PROFILE_CLASS")
        val oaFlagMethod = contactProfileCls.methods.singleOrNull { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@singleOrNull false
            if ((m.accessFlags and (AccessFlags.STATIC.value or AccessFlags.PRIVATE.value)) != 0 ||
                m.parameters.isNotEmpty() ||
                m.returnType != "Z" ||
                insns.size !in 6..8
            ) {
                return@singleOrNull false
            }
            val first = insns[0]
            val fRef = (first as? ReferenceInstruction)?.reference as? FieldReference
            val second = insns[1]
            val third = insns[2]
            first.opcode == Opcode.IGET &&
                fRef?.definingClass == CONTACT_PROFILE_CLASS &&
                fRef.name == "t1" &&
                fRef.type == "I" &&
                second.opcode == Opcode.CONST_4 &&
                (second as? NarrowLiteralInstruction)?.narrowLiteral == 1 &&
                third.opcode == Opcode.AND_INT_2ADDR &&
                insns[3].opcode == Opcode.IF_NE
        } ?: throw PatchException("Could not resolve ContactProfile OA flag method on $CONTACT_PROFILE_CLASS")

        val isOfficialOrig = blockerCls.methods.singleOrNull { m ->
            m.name == "isOfficialProfile" &&
                m.parameterTypes == listOf(CONTACT_PROFILE_CLASS) &&
                m.returnType == "Z"
        } ?: throw PatchException("Missing $OA_BLOCKER_CLASS->isOfficialProfile(ContactProfile)Z")
        val isOffFirstFree = isOfficialOrig.implementation!!.registerCount
        val (isOfficialMethod, isOffAdded) = isOfficialOrig.addFreeRegisters(1)
        val isOffParam = "v${isOffFirstFree - 1}"
        val isOffRes = "v$isOffFirstFree"
        isOfficialMethod.addInstructionsWithLabels(
            isOffAdded,
            """
                if-eqz $isOffParam, :oa_not_official
                invoke-virtual {$isOffParam}, $CONTACT_PROFILE_CLASS->${oaFlagMethod.name}()Z
                move-result $isOffRes
                return $isOffRes
                :oa_not_official
                const/4 $isOffRes, 0x0
                return $isOffRes
            """.trimIndent(),
        )

        // 3. Wire ZaloOABlocker.lookupCachedProfile(String)ContactProfile to ProfileManager cached lookup.
        if (profileManagerGetConversationFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique ProfileManager getConversationProfile fingerprint match")
        }
        val pmClassType = profileManagerGetConversationFingerprint.classDef.type
        val pmCacheMethodRef = profileManagerGetConversationFingerprint.method.instructions
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .distinct()
            .singleOrNull { ref ->
                ref.definingClass == pmClassType &&
                    ref.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;") &&
                    ref.returnType == CONTACT_PROFILE_CLASS
            } ?: throw PatchException("Missing cached ContactProfile lookup call in $pmClassType")

        val lookupOrig = blockerCls.methods.singleOrNull { m ->
            m.name == "lookupCachedProfile" &&
                m.parameterTypes == listOf("Ljava/lang/String;") &&
                m.returnType == CONTACT_PROFILE_CLASS
        } ?: throw PatchException("Missing $OA_BLOCKER_CLASS->lookupCachedProfile(String)ContactProfile")
        val lookupFirstFree = lookupOrig.implementation!!.registerCount
        val (lookupMethod, lookupAdded) = lookupOrig.addFreeRegisters(1)
        val lookupUidReg = "v${lookupFirstFree - 1}"
        val lookupResReg = "v$lookupFirstFree"
        lookupMethod.addInstructionsWithLabels(
            lookupAdded,
            """
                if-eqz $lookupUidReg, :oa_lookup_null
                invoke-static {$lookupUidReg}, $pmClassType->${pmCacheMethodRef.name}(Ljava/lang/String;)$CONTACT_PROFILE_CLASS
                move-result-object $lookupResReg
                return-object $lookupResReg
                :oa_lookup_null
                const/4 $lookupResReg, 0x0
                return-object $lookupResReg
            """.trimIndent(),
        )

        // 4. Hook MessagesListBuilder.a(ArrayList, Z) to filter user-blocked OAs right after self-UID guard.
        if (messagesListBuilderFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique MessagesListBuilder fingerprint match")
        }
        val msgListClass = mutableClassDefBy(messagesListBuilderFingerprint.classDef.type)
        val aMethod = msgListClass.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameters.map { it.type } == listOf("Ljava/util/ArrayList;", "Z") &&
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.SGET_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                            ?.let { it.definingClass == "Lcom/zing/zalocore/CoreUtility;" && it.type == "Ljava/lang/String;" } == true
                } == true
        } ?: throw PatchException("Missing ${msgListClass.type}->(Ljava/util/ArrayList;Z)V with CoreUtility guard")

        val aInsns = aMethod.instructions
        val selfGuardMatches = aInsns.indices.filter { idx ->
            if (idx + 3 >= aInsns.size) return@filter false
            val sget = aInsns[idx]
            if (sget.opcode != Opcode.SGET_OBJECT || sget !is ReferenceInstruction) return@filter false
            val fRef = sget.reference as? FieldReference ?: return@filter false
            if (fRef.definingClass != "Lcom/zing/zalocore/CoreUtility;" || fRef.type != "Ljava/lang/String;") {
                return@filter false
            }
            val eq = aInsns[idx + 1] as? ReferenceInstruction ?: return@filter false
            val mRef = eq.reference as? MethodReference ?: return@filter false
            mRef.name == "equals" &&
                aInsns[idx + 2].opcode == Opcode.MOVE_RESULT &&
                aInsns[idx + 3].opcode == Opcode.IF_NEZ
        }
        if (selfGuardMatches.size != 1) {
            throw PatchException(
                "Expected 1 CoreUtility self-UID guard in ${msgListClass.type}->${aMethod.name}, found ${selfGuardMatches.size}",
            )
        }
        val sgetIdx = selfGuardMatches.single()
        val tmpRegIdx = (aMethod.getInstruction(sgetIdx) as OneRegisterInstruction).registerA
        val uidRegIdx = (aMethod.getInstruction(sgetIdx + 1) as FiveRegisterInstruction).registerC
        val convIgetIdx = (sgetIdx - 1 downTo maxOf(0, sgetIdx - 30)).firstOrNull { j ->
            val insn = aInsns[j]
            val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
            insn.opcode == Opcode.IGET_OBJECT &&
                fRef?.definingClass == CONVERSATION_CLASS &&
                fRef.name == "b" &&
                fRef.type == "Ljava/lang/String;" &&
                (insn as TwoRegisterInstruction).registerA == uidRegIdx
        } ?: throw PatchException("Missing Conversation->b:String load before self-UID guard in ${msgListClass.type}->${aMethod.name}")
        val convRegIdx = (aInsns[convIgetIdx] as TwoRegisterInstruction).registerB
        if (convRegIdx !in 0..15 ||
            uidRegIdx !in 0..15 ||
            tmpRegIdx !in 0..15 ||
            convRegIdx == uidRegIdx ||
            convRegIdx == tmpRegIdx
        ) {
            throw PatchException(
                "Unexpected register layout in ${msgListClass.type}->${aMethod.name}: conv=v$convRegIdx, uid=v$uidRegIdx, tmp=v$tmpRegIdx",
            )
        }
        val ifNezInsn = aMethod.getInstruction(sgetIdx + 3) as BuilderInstruction21t
        val skipConvTarget = ifNezInsn.target.location.instruction
            ?: throw PatchException("Missing skip target instruction in ${msgListClass.type}->${aMethod.name}")

        aMethod.addInstructionsWithLabels(
            sgetIdx + 4,
            """
                invoke-static {v$convRegIdx, v$uidRegIdx}, $OA_BLOCKER_CLASS->shouldHideConversation(${CONVERSATION_CLASS}Ljava/lang/String;)Z
                move-result v$tmpRegIdx
                if-nez v$tmpRegIdx, :tweaks_skip_blocked_oa
            """.trimIndent(),
            ExternalLabel("tweaks_skip_blocked_oa", skipConvTarget),
        )

        // 5. Hook ChatNotificationEntry so blocked OAs stay silent.
        if (chatNotificationEntryFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique ChatNotificationEntry fingerprint match")
        }
        val notiMethod = chatNotificationEntryFingerprint.method
        val notiRegs = notiMethod.implementation?.registerCount ?: 0
        if ((notiMethod.accessFlags and AccessFlags.STATIC.value) != 0 ||
            notiMethod.parameters.size != 4 ||
            notiMethod.parameters[0].type != CONTACT_PROFILE_CLASS ||
            notiMethod.parameters[1].type in setOf("J", "D") ||
            notiMethod.parameters[2].type != "Z" ||
            notiMethod.parameters[3].type != "Z" ||
            notiRegs !in 6..15
        ) {
            throw PatchException(
                "Unexpected ChatNotificationEntry signature/regs ($notiRegs) in ${notiMethod.definingClass}->${notiMethod.name}",
            )
        }
        notiMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $OA_BLOCKER_CLASS->shouldSuppressNotification($CONTACT_PROFILE_CLASS)Z
                move-result v0
                if-eqz v0, :tweaks_allow_oa_noti
                return-void
            """.trimIndent(),
            ExternalLabel("tweaks_allow_oa_noti", notiMethod.getInstruction(0)),
        )

        // 6. Hook ConversationContextMenuView for 1-tap "Block this OA" on chat long-press.
        val ctxMenuCls = mutableClassDefBy(CONTEXT_MENU_VIEW_CLASS)
        val popoverMethodOrig = ctxMenuCls.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == POPOVER_VIEW_CLASS &&
                m.parameters.size == 1
        } ?: throw PatchException("Missing PopoverView builder method on $CONTEXT_MENU_VIEW_CLASS")
        val itemType = popoverMethodOrig.parameters[0].type

        val itemCls = classDefByOrNull(itemType)
            ?: throw PatchException("Missing context menu item model class $itemType")
        val itemProfileField = itemCls.instanceFields.singleOrNull { f ->
            f.type == CONTACT_PROFILE_CLASS
        } ?: throw PatchException("Missing ContactProfile field on $itemType")

        val clickDispatchOrig = ctxMenuCls.methods.singleOrNull { m ->
            if (m.parameters.isNotEmpty() || m.returnType != "V") return@singleOrNull false
            val insns = m.implementation?.instructions?.toList() ?: return@singleOrNull false
            if (insns.size < 8) return@singleOrNull false
            val f0 = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
            val f1 = (insns[1] as? ReferenceInstruction)?.reference as? FieldReference
            insns[0].opcode == Opcode.IGET_OBJECT &&
                f0?.definingClass == CONTEXT_MENU_VIEW_CLASS &&
                f0.type == itemType &&
                insns[1].opcode == Opcode.IGET_OBJECT &&
                f1?.definingClass == CONTEXT_MENU_VIEW_CLASS &&
                insns[2].opcode == Opcode.IF_EQZ &&
                insns[3].opcode == Opcode.IF_EQZ
        } ?: throw PatchException("Missing dismiss click-dispatch method on $CONTEXT_MENU_VIEW_CLASS")

        val menuItemField = (clickDispatchOrig.instructions[1] as ReferenceInstruction).reference as FieldReference
        val menuItemType = menuItemField.type
        val menuItemCls = classDefByOrNull(menuItemType)
            ?: throw PatchException("Missing menu item class $menuItemType")

        val menuItemCtor = menuItemCls.methods.singleOrNull { m ->
            m.name == "<init>" &&
                m.parameters.size == 6 &&
                m.parameterTypes[0] == "I" &&
                m.parameterTypes[1] == DRAWABLE_CLASS &&
                m.parameterTypes[2] == "Ljava/lang/String;" &&
                m.parameterTypes[3] == "Z" &&
                m.parameterTypes[5] == "I"
        } ?: throw PatchException("Missing 6-arg menu item constructor on $menuItemType")
        val styleEnumType = menuItemCtor.parameterTypes[4].toString()
        val styleEnumCls = classDefByOrNull(styleEnumType)
            ?: throw PatchException("Missing style enum class $styleEnumType")
        val styleEnumField = styleEnumCls.staticFields.firstOrNull { it.name == "DESTRUCTIVE" }
            ?: styleEnumCls.staticFields.firstOrNull { it.name == "NORMAL" }
            ?: throw PatchException("Missing DESTRUCTIVE/NORMAL enum constant on $styleEnumType")

        val getIdMethod = menuItemCls.methods.singleOrNull { m ->
            m.name == "getId" && m.parameters.isEmpty() && m.returnType == "I"
        } ?: throw PatchException("Missing getId()I on $menuItemType")

        // 6a. Wire ZaloOABlocker.extractContextMenuProfile(Object)ContactProfile.
        val extractOrig = blockerCls.methods.singleOrNull { m ->
            m.name == "extractContextMenuProfile" &&
                m.parameterTypes == listOf("Ljava/lang/Object;") &&
                m.returnType == CONTACT_PROFILE_CLASS
        } ?: throw PatchException("Missing $OA_BLOCKER_CLASS->extractContextMenuProfile(Object)ContactProfile")
        val extractFirstFree = extractOrig.implementation!!.registerCount
        val (extractMethod, extractAdded) = extractOrig.addFreeRegisters(1)
        val extractObjReg = "v${extractFirstFree - 1}"
        val extractResReg = "v$extractFirstFree"
        extractMethod.addInstructionsWithLabels(
            extractAdded,
            """
                instance-of $extractResReg, $extractObjReg, $itemType
                if-eqz $extractResReg, :oa_extract_null
                check-cast $extractObjReg, $itemType
                iget-object $extractResReg, $extractObjReg, $itemType->${itemProfileField.name}:$CONTACT_PROFILE_CLASS
                return-object $extractResReg
                :oa_extract_null
                const/4 $extractResReg, 0x0
                return-object $extractResReg
            """.trimIndent(),
        )

        // 6b. Wire ZaloOABlocker.createBlockMenuItem(Drawable, String)Object.
        val createOrig = blockerCls.methods.singleOrNull { m ->
            m.name == "createBlockMenuItem" &&
                m.parameterTypes == listOf(DRAWABLE_CLASS, "Ljava/lang/String;") &&
                m.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Missing $OA_BLOCKER_CLASS->createBlockMenuItem(Drawable, String)Object")
        val createFirstFree = createOrig.implementation!!.registerCount
        val (createMethod, createAdded) = createOrig.addFreeRegisters(7)
        val createIconReg = "v${createFirstFree - 2}"
        val createTitleReg = "v${createFirstFree - 1}"
        val r0 = "v$createFirstFree"
        val r1 = "v${createFirstFree + 1}"
        val r2 = "v${createFirstFree + 2}"
        val r3 = "v${createFirstFree + 3}"
        val r4 = "v${createFirstFree + 4}"
        val r5 = "v${createFirstFree + 5}"
        val r6 = "v${createFirstFree + 6}"
        createMethod.addInstructions(
            createAdded,
            """
                new-instance $r0, $menuItemType
                const $r1, 0x7a4f4101
                move-object/from16 $r2, $createIconReg
                move-object/from16 $r3, $createTitleReg
                const/4 $r4, 0x0
                sget-object $r5, $styleEnumType->${styleEnumField.name}:$styleEnumType
                const/4 $r6, 0x0
                invoke-direct/range {$r0 .. $r6}, $menuItemType-><init>(I${DRAWABLE_CLASS}Ljava/lang/String;Z${styleEnumType}I)V
                return-object $r0
            """.trimIndent(),
        )

        // 6c. Hook PopoverView builder: save convItem before Y6 overwrites p1, then append OA item to returned list.
        val w6OrigInsns = popoverMethodOrig.instructions
        if (w6OrigInsns.size < 2 ||
            w6OrigInsns[0].opcode != Opcode.INVOKE_VIRTUAL ||
            w6OrigInsns[1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected PopoverView builder prologue on $CONTEXT_MENU_VIEW_CLASS->${popoverMethodOrig.name}")
        }
        val y6Ref = (w6OrigInsns[0] as ReferenceInstruction).reference as? MethodReference
        if (y6Ref?.returnType != "Ljava/util/List;") {
            throw PatchException("Expected List-returning builder call at start of ${popoverMethodOrig.name}, got ${y6Ref?.returnType}")
        }
        val w6OrigRegs = popoverMethodOrig.implementation!!.registerCount
        val w6ListRegIdx = (w6OrigInsns[1] as OneRegisterInstruction).registerA
        val w6ThisRegIdx = w6OrigRegs - 2
        val w6ItemRegIdx = w6OrigRegs - 1
        if (w6OrigRegs > 15 || w6ListRegIdx > 15 || w6ThisRegIdx < 0 || w6ListRegIdx == w6ThisRegIdx) {
            throw PatchException("Unexpected register layout in ${popoverMethodOrig.name}: regs=$w6OrigRegs, list=v$w6ListRegIdx")
        }
        val (w6Method, w6Added) = popoverMethodOrig.addFreeRegisters(1)
        val w6SavedItemReg = "v$w6OrigRegs"
        // Patch in reverse instruction order so indices stay valid.
        w6Method.addInstructions(
            w6Added + 2,
            """
                invoke-static {v$w6ThisRegIdx, $w6SavedItemReg, v$w6ListRegIdx}, $OA_BLOCKER_CLASS->maybeAddContextMenuItem(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object v$w6ListRegIdx
            """.trimIndent(),
        )
        w6Method.addInstructions(
            w6Added,
            "move-object/from16 $w6SavedItemReg, v$w6ItemRegIdx",
        )

        // 6d. Hook menu click dispatch: intercept our synthetic menu ID before stock handler.
        val r5OrigRegs = clickDispatchOrig.implementation!!.registerCount
        val r5E1Reg = (clickDispatchOrig.getInstruction(0) as TwoRegisterInstruction).registerA
        val r5I1Reg = (clickDispatchOrig.getInstruction(1) as TwoRegisterInstruction).registerA
        if (r5E1Reg > 15 || r5I1Reg > 15 || r5OrigRegs > 15) {
            throw PatchException("Unexpected registers in ${clickDispatchOrig.name}: regs=$r5OrigRegs")
        }
        val (r5Method, r5Added) = clickDispatchOrig.addFreeRegisters(1)
        val r5FreeReg = "v$r5OrigRegs"
        val r5DismissTarget = (r5Method.getInstruction(r5Added + 3) as? BuilderInstruction21t)
            ?.target?.location?.instruction
            ?: throw PatchException("Missing dismiss target in $CONTEXT_MENU_VIEW_CLASS->${clickDispatchOrig.name}")

        r5Method.addInstructionsWithLabels(
            r5Added + 4,
            """
                invoke-virtual {v$r5I1Reg}, $menuItemType->${getIdMethod.name}()I
                move-result $r5FreeReg
                invoke-static {$r5FreeReg, v$r5E1Reg}, $OA_BLOCKER_CLASS->handleContextMenuClick(ILjava/lang/Object;)Z
                move-result $r5FreeReg
                if-nez $r5FreeReg, :tweaks_oa_menu_handled
            """.trimIndent(),
            ExternalLabel("tweaks_oa_menu_handled", r5DismissTarget),
        )
    }
}
