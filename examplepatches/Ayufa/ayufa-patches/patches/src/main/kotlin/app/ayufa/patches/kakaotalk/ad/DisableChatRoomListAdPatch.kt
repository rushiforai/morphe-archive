package app.ayufa.patches.kakaotalk.ad

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patcher.util.returnEarly
import app.ayufa.patches.kakaotalk.ad.fingerprints.CecallFolderBizBoardEnabledFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.ChatListAdItemFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.ChatListBannerAdItemFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.ChatListBizBoardEnabledFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.ChatListGlobalAdEnabledFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.CommonChatRoomListSubmitFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.GlobalChatListAdItemFingerprint
import app.ayufa.patches.kakaotalk.misc.extension.sharedExtensionPatch
import app.ayufa.patches.kakaotalk.shared.Constants.COMPATIBILITY_KAKAO
import app.ayufa.patches.kakaotalk.shared.ListFilterGroup
import app.ayufa.patches.kakaotalk.shared.filterAdapterItems
import app.ayufa.patches.kakaotalk.shared.setListFilter

private const val EXTENSION_CLASS =
    "Lapp/ayufa/extension/kakaotalk/patches/DisableChatRoomListAdPatch;"

@Suppress("unused")
val disableChatRoomListAdPatch = patch(
    name = "Disable chat room list ad",
    description = "Disables chat room list and Call filter ads, including reserved ad rows.",
) {
    compatibleWith(COMPATIBILITY_KAKAO)
    dependsOn(sharedExtensionPatch)

    execute {
        ChatListBizBoardEnabledFingerprint.method.returnEarly(false)
        ChatListGlobalAdEnabledFingerprint.method.returnBoxedBooleanEarly(false)
        CecallFolderBizBoardEnabledFingerprint.method.returnBoxedBooleanEarly(false)
        setListFilter(
            EXTENSION_CLASS,
            listOf(
                ListFilterGroup(
                    listOf(
                        ChatListAdItemFingerprint.originalClassDef.type,
                        ChatListBannerAdItemFingerprint.originalClassDef.type,
                        GlobalChatListAdItemFingerprint.originalClassDef.type,
                    ),
                ),
            ),
        )
        filterAdapterItems(
            CommonChatRoomListSubmitFingerprint.classDef,
            EXTENSION_CLASS,
            listOf(CommonChatRoomListSubmitFingerprint.originalMethod),
        )
    }
}
