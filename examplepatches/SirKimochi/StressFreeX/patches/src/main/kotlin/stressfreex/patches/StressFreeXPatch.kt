package stressfreex.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STATS = "Lcom/x/models/a9;"
private const val RENDER = "Lcom/x/ui/common/user/e0;"
private const val HEADER = "Lcom/x/profile/header/e8;"
private const val HEADER_STATE = "Lcom/x/profile/header/b7;"
private const val DRAWER = "Lcom/arkivanov/decompose/router/pages/e;"
private const val USER_ROW = "Lcom/x/urt/items/user/j;"
private const val SOCIAL = "Lcom/x/models/sc;"
private const val FOLLOW_CONTEXT = "Lcom/x/models/xa;"
private const val CHAT = "Lcom/x/dm/ui/chat/y;"
private const val SPACES = "Lcom/google/android/gms/internal/mlkit_vision_text_common/yb;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val CHAT_TEXT_SIG = "(IILandroidx/compose/runtime/r0;Landroidx/compose/runtime/r0;Z)Ljava/lang/String;"
private const val CHAT_TEXT = "Lads_mobile_sdk/cj;->b"
private const val FOLLOWS_YOU = 0x7f133bd7
private const val FORMAT = "Lcom/facebook/soloader/nativeloader/a;"
private const val FORMAT_SIG = "(JLandroid/content/res/Resources;)Ljava/lang/String;"
private val newX = Compatibility(packageName = "com.twitter.android", name = "X", appIconColor = null as Int?, targets = listOf(AppTarget(version = "12.53.0-prod.01", minSdk = 32)))

private fun MutableMethod.uniqueRef(reference: String): Int {
    val list = implementation!!.instructions
    val matched = list.indices.filter { i ->
        (list[i] as? ReferenceInstruction)?.reference?.toString() == reference
    }
    if (matched.size != 1) throw PatchException("Expected one matching instruction for $reference in $name, got ${matched.size}")
    return matched.single()
}

private fun MutableMethod.guardRegisters(expected: Int) {
    if (implementation?.registerCount != expected)
        throw PatchException("NewX method $name changed register layout")
}

private fun helper(name: String, args: List<String>, returnType: String, registers: Int, code: String, owner: String = RENDER): MutableMethod =
    ImmutableMethod(
        owner, name, args.map { ImmutableMethodParameter(it, null, null) },
        returnType, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null, null, MutableMethodImplementation(registers)
    ).toMutable().apply { addInstructions(0, code.trimIndent()) }

private fun numericHelper(name: String, original: String) = helper(
    name, listOf("J", "Landroid/content/res/Resources;"), "Ljava/lang/String;", 6,
    """
    const-wide v0, -0x8000000000000000L
    cmp-long v2, p0, v0
    if-nez v2, :normal
    const-string v0, ""
    return-object v0
    :normal
    invoke-static {p0, p1, p2}, ${FORMAT}->${original}$FORMAT_SIG
    move-result-object v0
    return-object v0
    """
)


// Internal dependency: the display-only sentinel is rendered as an empty number.
// Both counter patches share it, so selecting both never modifies the formatter twice.
val stressFreeXCountFormatter = patch {
    execute {
        val countClass = mutableClassDefBy(RENDER)
        val number = countClass.methods.single {
            it.name == "h" && it.parameterTypes.take(2).map(CharSequence::toString) == listOf("J", "I")
        }
        number.guardRegisters(45)
        val exact = number.uniqueRef("${FORMAT}->B$FORMAT_SIG")
        val compact = number.uniqueRef("${FORMAT}->i0$FORMAT_SIG")
        for (index in listOf(exact, compact)) {
            val instruction = number.implementation!!.instructions[index]
            val invoke = instruction as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            if (instruction.opcode != Opcode.INVOKE_STATIC || invoke?.registerCount != 3 ||
                invoke.registerC != 1 || invoke.registerD != 2 || invoke.registerE != 13)
                throw PatchException("Count formatter call changed")
        }
        if (countClass.methods.any { it.name.startsWith("stressFreeXFormat") })
            throw PatchException("Stress Free X formatter already applied")
        countClass.methods.add(numericHelper("stressFreeXFormatExact", "B"))
        countClass.methods.add(numericHelper("stressFreeXFormatCompact", "i0"))
        number.replaceInstruction(exact, "invoke-static {v1, v2, v13}, ${RENDER}->stressFreeXFormatExact$FORMAT_SIG")
        number.replaceInstruction(compact, "invoke-static {v1, v2, v13}, ${RENDER}->stressFreeXFormatCompact$FORMAT_SIG")
    }
}

private fun countPatch(hideFollowers: Boolean) = patch(
    name = if (hideFollowers) "Hide own follower count" else "Hide own following count",
    description = if (hideFollowers)
        "Hides your follower number in the drawer and your own profile. Other accounts and your following count are unchanged."
    else "Hides your following number in the drawer and your own profile. Other accounts and your follower count are unchanged."
) {
    compatibleWith(newX)
    dependsOn(stressFreeXCountFormatter)
    execute {
        val drawerClass = mutableClassDefBy(DRAWER)
        val profileClass = mutableClassDefBy(HEADER)
        val countClass = mutableClassDefBy(RENDER)
        val stateClass = mutableClassDefBy(HEADER_STATE)
        val drawer = drawerClass.methods.single {
            it.name == "e" && it.parameterTypes.firstOrNull()?.toString() == "Lcom/x/main/drawer/d0;"
        }
        val profile = profileClass.methods.single {
            it.name == "k" && it.parameterTypes.firstOrNull()?.toString() == HEADER_STATE
        }
        drawer.guardRegisters(24)
        profile.guardRegisters(68)
        // Confirm the app's own-profile state field using its generated toString.
        val stateString = stateClass.methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }
        val ownFieldIndex = stateString.uniqueRef("${HEADER_STATE}->M:Z")
        val before = stateString.implementation!!.instructions
        if ((before.getOrNull(ownFieldIndex - 2) as? ReferenceInstruction)?.reference?.toString() != ", isOwnProfile=")
            throw PatchException("Could not verify own-profile state")
        val drawCall = drawer.uniqueRef(
            "${RENDER}->n(${STATS}Landroidx/compose/ui/Modifier;Landroidx/compose/ui/text/b1;" +
                "Landroidx/compose/ui/text/font/u;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;" +
                "Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Ljava/util/List;ZFLandroidx/compose/runtime/Composer;III)V"
        )
        val range = drawer.implementation!!.instructions[drawCall] as? RegisterRangeInstruction
        if (range?.startRegister != 0 || range.registerCount != 15)
            throw PatchException("Drawer call layout changed")
        val statsRead = profile.uniqueRef("${HEADER_STATE}->f:$STATS")
        val statsField = profile.implementation!!.instructions[statsRead] as? TwoRegisterInstruction
        if (statsField?.registerA != 9 || statsField.registerB != 1 ||
            profile.implementation!!.instructions[statsRead].opcode != Opcode.IGET_OBJECT)
            throw PatchException("Profile stats register layout changed")
        val suffix = if (hideFollowers) "Followers" else "Following"
        val clone = "stressFreeXHide$suffix"
        val scoped = "stressFreeXOwn$suffix"
        if (countClass.methods.any { it.name == clone || it.name == scoped })
            throw PatchException("Stress Free X count patch already applied")

        // Clone only the counts passed to the renderer, keeping the other number
        // (including its sentinel if the other patch is selected). Never alter stored data.
        val a = if (hideFollowers) "iget-wide v1, p0, ${STATS}->a:J" else "const-wide v1, -0x8000000000000000L"
        val b = if (hideFollowers) "const-wide v3, -0x8000000000000000L" else "iget-wide v3, p0, ${STATS}->b:J"
        countClass.methods.add(helper(clone, listOf(STATS), STATS, 8, """
            if-eqz p0, :unchanged
            new-instance v0, $STATS
            $a
            $b
            iget-object v5, p0, ${STATS}->c:Ljava/lang/Long;
            iget-object v6, p0, ${STATS}->d:Ljava/lang/Long;
            invoke-direct/range {v0 .. v6}, ${STATS}-><init>(JJLjava/lang/Long;Ljava/lang/Long;)V
            return-object v0
            :unchanged
            return-object p0
        """))
        countClass.methods.add(helper(scoped, listOf(HEADER_STATE, STATS), STATS, 3, """
            if-eqz p0, :unchanged
            iget-boolean v0, p0, ${HEADER_STATE}->M:Z
            if-eqz v0, :unchanged
            invoke-static {p1}, ${RENDER}->$clone($STATS)$STATS
            move-result-object v0
            return-object v0
            :unchanged
            return-object p1
        """))
        drawer.addInstructions(drawCall, """
            invoke-static {v0}, ${RENDER}->$clone($STATS)$STATS
            move-result-object v0
        """.trimIndent())
        profile.addInstructions(statsRead + 1, """
            invoke-static {v1, v9}, ${RENDER}->$scoped($HEADER_STATE$STATS)$STATS
            move-result-object v9
        """.trimIndent())
    }
}

@Suppress("unused")
val hideOwnFollowerCount = countPatch(true)

@Suppress("unused")
val hideOwnFollowingCount = countPatch(false)

@Suppress("unused")
val hideFollowsYou = patch(
    name = "Hide Follows you indicator",
    description = "Hides the Follows you indicator in profile headers, user lists, summary cards, XChat and Spaces. The actual follow relationship is unchanged."
) {
    compatibleWith(newX)
    execute {
        val profileClass = mutableClassDefBy(HEADER)
        val badge = profileClass.methods.single {
            it.name == "n" && it.parameterTypes.firstOrNull()?.toString() == "Lcom/x/models/yi;"
        }
        val badgeRead = badge.uniqueRef("Lcom/x/models/j3;->b:Z")
        val badgeCode = badge.implementation!!.instructions
        val badgeField = badgeCode[badgeRead] as? TwoRegisterInstruction
        if (badgeField?.registerA != 7 || badgeField.registerB != 7 || badgeCode[badgeRead].opcode != Opcode.IGET_BOOLEAN)
            throw PatchException("Follows you condition changed")
        fun MutableMethod.guardBadgeResource() {
            if (implementation!!.instructions.count { it.opcode == Opcode.CONST && (it as? NarrowLiteralInstruction)?.narrowLiteral == FOLLOWS_YOU } != 1)
                throw PatchException("Follows you string resource changed in $name")
        }
        badge.guardBadgeResource()

        // The URT user-row presenter also generates/display social context from
        // server-supplied Follow(text=...) or its own local Follows you resource.
        // Filter only the transient display context, never the underlying user.
        val rowClass = mutableClassDefBy(USER_ROW)
        val row = rowClass.methods.single {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroidx/compose/runtime/Composer;", "I") &&
                it.returnType == "Lcom/x/urt/items/user/l;"
        }
        row.guardRegisters(25)
        row.guardBadgeResource()
        val localFollows = row.uniqueRef("Lcom/x/models/j3;->b:Z")
        val localField = row.implementation!!.instructions[localFollows] as? TwoRegisterInstruction
        if (localField?.registerA != 5 || localField.registerB != 5 ||
            row.implementation!!.instructions[localFollows].opcode != Opcode.IGET_BOOLEAN)
            throw PatchException("User row Follows you condition changed")
        val castIndex = row.uniqueRef(SOCIAL)
        val cast = row.implementation!!.instructions[castIndex] as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
        if (cast?.registerA != 11 || row.implementation!!.instructions[castIndex].opcode != Opcode.CHECK_CAST)
            throw PatchException("User row social context layout changed")
        val rowConstructor = row.uniqueRef("Lcom/x/urt/items/user/l;-><init>(Lcom/x/models/yi;$SOCIAL" +
            "Lcom/x/models/ah;Lcom/x/models/t2;Lcom/x/subsystem/friendship/b;Lkotlin/jvm/functions/Function1;ZZ)V")
        val rowRange = row.implementation!!.instructions[rowConstructor] as? RegisterRangeInstruction
        if (rowRange?.startRegister != 9 || rowRange.registerCount != 9 || castIndex >= rowConstructor)
            throw PatchException("User row state constructor layout changed")
        val contextModel = mutableClassDefBy(FOLLOW_CONTEXT)
        val contextString = contextModel.methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }
        if (contextString.implementation!!.instructions.none {
            (it as? ReferenceInstruction)?.reference?.toString() == "Follow(text="
        }) throw PatchException("Follow context model changed")
        if (rowClass.methods.any { it.name == "stressFreeXFilterFollowContext" })
            throw PatchException("Follows you row patch already applied")

        // A separate user summary card constructs its own label based on
        // the same relationship bit. Keep the user's Following label intact.
        val cardClass = mutableClassDefBy(RENDER)
        val card = cardClass.methods.single {
            it.name == "p" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Lcom/x/models/g5;", "Landroidx/compose/ui/Modifier;", "Landroidx/compose/runtime/Composer;", "I"
            )
        }
        card.guardRegisters(27)
        card.guardBadgeResource()
        val cardRead = card.uniqueRef("Lcom/x/models/j3;->b:Z")
        val cardField = card.implementation!!.instructions[cardRead] as? TwoRegisterInstruction
        if (cardField?.registerA != 2 || cardField.registerB != 1 ||
            card.implementation!!.instructions[cardRead].opcode != Opcode.IGET_BOOLEAN)
            throw PatchException("Summary card relationship layout changed")

        // XChat uses a shared relationship-to-display-string mapper for the
        // conversation picker and share recipient picker. Only suppress the
        // Follows you resource; all other statuses retain their original text.
        // Keep the original Compose string helper call and its group balancing.
        val chatClass = mutableClassDefBy(CHAT)
        val chat = chatClass.methods.single {
            it.name == "X" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lcom/x/dm/api/repo/c;", COMPOSER) && it.returnType == "Ljava/lang/String;"
        }
        chat.guardRegisters(4)
        chat.guardBadgeResource()
        val chatText = chat.uniqueRef(CHAT_TEXT + CHAT_TEXT_SIG)
        val chatCode = chat.implementation!!.instructions
        val chatInvoke = chatCode[chatText] as? FiveRegisterInstruction
        if (chatCode[chatText].opcode != Opcode.INVOKE_STATIC ||
            chatInvoke?.registerCount != 5 || chatInvoke.registerC != 1 ||
            chatInvoke.registerD != 2 || chatInvoke.registerE != 3 ||
            chatInvoke.registerF != 3 || chatInvoke.registerG != 0 ||
            chatCode.getOrNull(chatText + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            chatCode.getOrNull(chatText + 2)?.opcode != Opcode.RETURN_OBJECT)
            throw PatchException("XChat relationship label renderer changed")
        if (chatClass.methods.any { it.name == "stressFreeXChatLabel" })
            throw PatchException("Stress Free X chat label already applied")

        // Spaces participant mini-profile renders the badge and its preceding
        // spacer only when this local presentation flag is true.
        val spacesClass = mutableClassDefBy(SPACES)
        val spaces = spacesClass.methods.single {
            it.name == "d" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Lcom/x/spaces/ui/profile/a;", "Lkotlin/jvm/functions/Function0;", "Z",
                "Landroidx/compose/ui/Modifier;", COMPOSER, "I", "I"
            ) && it.returnType == "V"
        }
        val spacesBadge = spacesClass.methods.single {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroidx/compose/ui/Modifier;", COMPOSER, "I") && it.returnType == "V"
        }
        spacesBadge.guardBadgeResource()
        spaces.guardRegisters(65)
        val spacesRead = spaces.uniqueRef("Lcom/x/spaces/ui/profile/a;->f:Z")
        val spacesCall = spaces.uniqueRef("${SPACES}->a(Landroidx/compose/ui/Modifier;${COMPOSER}I)V") 
        val spacesCode = spaces.implementation!!.instructions
        val spacesField = spacesCode[spacesRead] as? TwoRegisterInstruction
        val spacesBranch = spacesCode.getOrNull(spacesRead + 1)
        val jumpOffset = (spacesBranch as? OffsetInstruction)?.codeOffset
        if (spacesField?.registerA != 2 || spacesField.registerB != 0 ||
            spacesCode[spacesRead].opcode != Opcode.IGET_BOOLEAN ||
            spacesBranch?.opcode != Opcode.IF_EQZ ||
            (spacesBranch as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA != 2 ||
            jumpOffset == null || spacesCall <= spacesRead + 1 ||
            spacesCode.subList(spacesRead + 1, spacesCall + 1).sumOf { it.codeUnits } > jumpOffset)
            throw PatchException("Spaces participant badge condition changed")

        chatClass.methods.add(helper("stressFreeXChatLabel",
            listOf("I", "I", "Landroidx/compose/runtime/r0;", "Landroidx/compose/runtime/r0;", "Z"),
            "Ljava/lang/String;", 7, """
            invoke-static {p0, p1, p2, p3, p4}, $CHAT_TEXT$CHAT_TEXT_SIG
            move-result-object v0
            const v1, 0x7f133bd7
            if-ne p1, v1, :keep
            const-string v0, ""
            :keep
            return-object v0
        """, CHAT))
        chat.replaceInstruction(chatText, "invoke-static {v1, v2, v3, v3, v0}, ${CHAT}->stressFreeXChatLabel$CHAT_TEXT_SIG")
        spaces.replaceInstruction(spacesRead, "const/4 v2, 0x0")

        rowClass.methods.add(helper("stressFreeXFilterFollowContext", listOf(SOCIAL, USER_ROW), SOCIAL, 5, """
            instance-of v0, p0, $FOLLOW_CONTEXT
            if-eqz v0, :keep
            move-object v0, p0
            check-cast v0, $FOLLOW_CONTEXT
            iget-object v0, v0, ${FOLLOW_CONTEXT}->b:Ljava/lang/String;
            const-string v1, "Follows you"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
            move-result v1
            if-nez v1, :hide
            iget-object v1, p1, ${USER_ROW}->f:Landroid/content/Context;
            const v2, 0x7f133bd7
            invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;
            move-result-object v1
            invoke-virtual {v1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
            move-result v1
            if-eqz v1, :keep
            :hide
            const/4 v0, 0x0
            return-object v0
            :keep
            return-object p0
        """, USER_ROW))
        // Insert before passing the social context to the user-row state.
        // v0 is the row presenter; all existing data in the row remains intact.
        row.replaceInstruction(localFollows, "const/4 v5, 0x0")
        row.addInstructions(castIndex + 1, """
            invoke-static {v11, v0}, ${USER_ROW}->stressFreeXFilterFollowContext($SOCIAL$USER_ROW)$SOCIAL
            move-result-object v11
        """.trimIndent())
        card.replaceInstruction(cardRead, "const/4 v2, 0x0")
        badge.replaceInstruction(badgeRead, "const/4 v7, 0x0")
    }
}
