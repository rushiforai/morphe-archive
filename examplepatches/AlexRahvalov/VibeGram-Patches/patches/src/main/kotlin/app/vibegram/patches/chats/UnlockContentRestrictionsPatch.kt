package app.vibegram.patches.chats

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.vibegram.patches.settings.vibeGramSettingsPatch
import com.android.tools.smali.dexlib2.Opcode

/**
 * Unlocks copying, forwarding/saving, and screenshots in chats and channels
 * with content protection (noforwards / FLAG_SECURE), with live toggles under
 * "Настройки VibeGram -> Чаты -> Ограничения контента" (both off by default).
 *
 * Scoped FLAG_SECURE predicates deliberately leave Telegram's Passcode Lock Screen
 * (LaunchActivity.c1 / Lcx5) and Secret Chats (currentEncryptedChat != null) protected.
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211):
 * - Lx87;->E2(J)Z (MessagesController.isChatNoForwards(long))
 * - Lx87;->m2(Lorg/telegram/tgnet/TLRPC$Chat;)Z (MessagesController.isChatNoForwards(Chat))
 * - Lx87;->Q2(Lorg/telegram/tgnet/TLRPC$UserFull;)Z (MessagesController.isPeerNoForwards(UserFull))
 * - Lci1;->run()Z (ChatActivity FlagSecureReason predicate, preserves Secret Chats)
 * - Lzl8;->run()Z (ProfileActivity FlagSecureReason predicate, preserves Secret Chats)
 * - Lab1;->run()Z (ChatMessageCell media FlagSecureReason predicate)
 * - Luyb;->J0(Z)V (Media/caption viewer FLAG_SECURE & selectable text controller)
 */
@Suppress("unused")
val unlockContentRestrictionsPatch = patch(
    name = "Unlock Content Restrictions",
    description = "Optionally allow copying, saving, and screenshots in protected chats and channels (off by default; keeps Passcode lock and Secret Chats protected).",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    dependsOn(vibeGramSettingsPatch)

    execute {
        val appCreateMatch = restrictionsAppOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramContentRestrictions;->init(Landroid/content/Context;)V
            """
        )

        val isChatNoFwdLongMatch = isChatNoForwardsLongFingerprint.matchAll(1..1).single()
        isChatNoFwdLongMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramContentRestrictions;->isCopyForwardUnlocked()Z
                move-result v0
                if-eqz v0, :vg_nofwd_long_default
                const/4 v0, 0x0
                return v0
                :vg_nofwd_long_default
            """
        )

        val isChatNoFwdObjMatch = isChatNoForwardsChatFingerprint.matchAll(1..1).single()
        isChatNoFwdObjMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramContentRestrictions;->isCopyForwardUnlocked()Z
                move-result v0
                if-eqz v0, :vg_nofwd_chat_default
                const/4 v0, 0x0
                return v0
                :vg_nofwd_chat_default
            """
        )

        val isUserNoFwdMatch = isPeerNoForwardsUserFullFingerprint.matchAll(1..1).single()
        isUserNoFwdMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramContentRestrictions;->isCopyForwardUnlocked()Z
                move-result v0
                if-eqz v0, :vg_nofwd_user_default
                const/4 v0, 0x0
                return v0
                :vg_nofwd_user_default
            """
        )

        // ChatActivity FlagSecureReason predicate: preserve Secret Chats (Lvr1.h != null),
        // unlock protected chats/channels only when the screenshots toggle is enabled.
        val chatFlagSecureMatch = chatFlagSecurePredicateFingerprint.matchAll(1..1).single()
        chatFlagSecureMatch.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lci1;->b:Lvr1;
                if-eqz v0, :vg_ci1_default
                iget-object v0, v0, Lvr1;->h:Lorg/telegram/tgnet/TLRPC${'$'}EncryptedChat;
                if-nez v0, :vg_ci1_default
                invoke-static {}, LVibeGramContentRestrictions;->isScreenshotsUnlocked()Z
                move-result v0
                if-eqz v0, :vg_ci1_default
                const/4 v0, 0x0
                return v0
                :vg_ci1_default
            """
        )

        // ProfileActivity FlagSecureReason predicate: preserve Secret Chat profiles (E2 != null).
        val profileFlagSecureMatch = profileFlagSecurePredicateFingerprint.matchAll(1..1).single()
        profileFlagSecureMatch.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lzl8;->b:Lorg/telegram/ui/ProfileActivity;
                if-eqz v0, :vg_zl8_default
                iget-object v0, v0, Lorg/telegram/ui/ProfileActivity;->E2:Lorg/telegram/tgnet/TLRPC${'$'}EncryptedChat;
                if-nez v0, :vg_zl8_default
                invoke-static {}, LVibeGramContentRestrictions;->isScreenshotsUnlocked()Z
                move-result v0
                if-eqz v0, :vg_zl8_default
                const/4 v0, 0x0
                return v0
                :vg_zl8_default
            """
        )

        // ChatMessageCell media FlagSecureReason predicate (Secret Chats stay protected via Lci1).
        val mediaFlagSecureMatch = mediaFlagSecurePredicateFingerprint.matchAll(1..1).single()
        mediaFlagSecureMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramContentRestrictions;->isScreenshotsUnlocked()Z
                move-result v0
                if-eqz v0, :vg_ab1_default
                const/4 v0, 0x0
                return v0
                :vg_ab1_default
            """
        )

        val viewerSecureMatch = viewerFlagSecureFingerprint.matchAll(1..1).single()
        viewerSecureMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramContentRestrictions;->isScreenshotsUnlocked()Z
                move-result v0
                if-eqz v0, :vg_uyb_secure_default
                const/4 p1, 0x0
                :vg_uyb_secure_default
            """
        )
    }
}

private val restrictionsAppOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/a;" &&
            method.name == "onCreate" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val isChatNoForwardsLongFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lx87;",
            name = "m2",
            parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
            returnType = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "E2" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "J" &&
            method.returnType == "Z"
    }
)

private val isChatNoForwardsChatFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Chat;",
            name = "noforwards",
            type = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "m2" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Lorg/telegram/tgnet/TLRPC\$Chat;" &&
            method.returnType == "Z"
    }
)

private val isPeerNoForwardsUserFullFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "Lorg/telegram/tgnet/TLRPC\$UserFull;",
            name = "noforwards_peer_enabled",
            type = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "Q2" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Lorg/telegram/tgnet/TLRPC\$UserFull;" &&
            method.returnType == "Z"
    }
)

private val chatFlagSecurePredicateFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lvr1;",
            name = "h",
            type = "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;"
        ),
        methodCall(
            definingClass = "Lvr1;",
            name = "Z7",
            parameters = emptyList(),
            returnType = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lci1;" &&
            method.name == "run" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Z"
    }
)

private val profileFlagSecurePredicateFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lorg/telegram/ui/ProfileActivity;",
            name = "E2",
            type = "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;"
        ),
        methodCall(
            definingClass = "Lorg/telegram/ui/ProfileActivity;",
            name = "A2",
            parameters = emptyList(),
            returnType = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lzl8;" &&
            method.name == "run" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Z"
    }
)

private val mediaFlagSecurePredicateFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;",
            name = "noforwards",
            type = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lab1;" &&
            method.name == "run" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Z"
    }
)

private val viewerFlagSecureFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/widget/TextView;",
            name = "setTextIsSelectable",
            parameters = listOf("Z"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Luyb;" &&
            method.name == "J0" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Z" &&
            method.returnType == "V"
    }
)
