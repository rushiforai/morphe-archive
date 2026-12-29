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
 * Hides sponsored messages in Telegram channels, video ads, and feed ads,
 * with a live toggle under "Настройки VibeGram -> Чаты -> Реклама".
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211):
 * - Lx87;->J2()Z (MessagesController.isSponsoredDisabled)
 * - Lx87;->N1(J)Lu87; (MessagesController.getSponsoredMessages)
 * - Lorg/telegram/messenger/video/VideoAds;->load()V
 * - Lni7;->F1(I)V (TL_feed$TL_feed_getSponsoredMessages loader)
 */
@Suppress("unused")
val hideSponsoredMessagesPatch = patch(
    name = "Hide Sponsored Messages",
    description = "Hide sponsored messages in channels, video ads, and feeds with a live toggle in VibeGram Settings.",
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
        val appCreateMatch = sponsoredAppOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramSponsoredMessages;->init(Landroid/content/Context;)V
            """
        )

        val isDisabledMatch = isSponsoredDisabledFingerprint.matchAll(1..1).single()
        isDisabledMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramSponsoredMessages;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_sponsored_default_flag
                const/4 v0, 0x1
                return v0
                :vg_sponsored_default_flag
            """
        )

        val getSponsoredMatch = getSponsoredMessagesFingerprint.matchAll(1..1).single()
        getSponsoredMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramSponsoredMessages;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_sponsored_default_get
                const/4 v0, 0x0
                return-object v0
                :vg_sponsored_default_get
            """
        )

        val videoAdsMatch = videoAdsLoadFingerprint.matchAll(1..1).single()
        videoAdsMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramSponsoredMessages;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_videoads_default
                return-void
                :vg_videoads_default
            """
        )

        val feedAdsMatch = feedSponsoredLoadFingerprint.matchAll(1..1).single()
        feedAdsMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramSponsoredMessages;->isEnabled()Z
                move-result v0
                if-eqz v0, :vg_feed_ads_default
                return-void
                :vg_feed_ads_default
            """
        )
    }
}

private val sponsoredAppOnCreateFingerprint = Fingerprint(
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

private val isSponsoredDisabledFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "Lorg/telegram/tgnet/TLRPC\$UserFull;",
            name = "sponsored_enabled",
            type = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "J2" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Z"
    }
)

private val getSponsoredMessagesFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;",
            name = "<init>",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "N1" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "J" &&
            method.returnType == "Lu87;"
    }
)

private val videoAdsLoadFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;",
            name = "<init>",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/video/VideoAds;" &&
            method.name == "load" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val feedSponsoredLoadFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/tl/TL_feed\$TL_feed_getSponsoredMessages;",
            name = "<init>",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lni7;" &&
            method.name == "F1" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "I" &&
            method.returnType == "V"
    }
)
