package app.ayufa.patches.kakaotalk.ad

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ayufa.patches.kakaotalk.ad.fingerprints.BirthdayFriendsBizBoardBindFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.FriendListChipBizBoardBindFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.FriendTabGlobalAdModelFingerprint
import app.ayufa.patches.kakaotalk.shared.Constants.COMPATIBILITY_KAKAO

@Suppress("unused")
val disableFriendListsAdPatch = patch(
    name = "Disable Friend Lists ad",
    description = "Disables the friend tab BizBoard and global-region ads in KakaoTalk.",
) {
    compatibleWith(COMPATIBILITY_KAKAO)

    execute {
        FriendListChipBizBoardBindFingerprint.method.returnEarly()
        BirthdayFriendsBizBoardBindFingerprint.method.returnEarly()
        FriendTabGlobalAdModelFingerprint.method.returnEarly(null)
    }
}
