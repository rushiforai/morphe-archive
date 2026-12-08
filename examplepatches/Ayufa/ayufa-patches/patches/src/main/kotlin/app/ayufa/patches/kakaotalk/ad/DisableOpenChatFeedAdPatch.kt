package app.ayufa.patches.kakaotalk.ad

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ayufa.patches.kakaotalk.ad.fingerprints.OpenChatFeedAdItemFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.OpenChatFeedAdLoadFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.OpenChatFeedAdRenderFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.OpenChatFeedAdapterFingerprint
import app.ayufa.patches.kakaotalk.misc.extension.sharedExtensionPatch
import app.ayufa.patches.kakaotalk.shared.Constants.COMPATIBILITY_KAKAO
import app.ayufa.patches.kakaotalk.shared.ListFilterGroup
import app.ayufa.patches.kakaotalk.shared.filterAdapterItems
import app.ayufa.patches.kakaotalk.shared.setListFilter

private const val EXTENSION_CLASS =
    "Lapp/ayufa/extension/kakaotalk/patches/DisableOpenChatFeedAdPatch;"

@Suppress("unused")
val disableOpenChatFeedAdPatch = patch(
    name = "Disable OpenChat feed ad",
    description = "Disables the OpenChat tab feed ad load and render paths.",
) {
    compatibleWith(COMPATIBILITY_KAKAO)
    dependsOn(sharedExtensionPatch)

    execute {
        OpenChatFeedAdLoadFingerprint.method.returnEarly()
        OpenChatFeedAdRenderFingerprint.method.returnEarly()
        setListFilter(
            EXTENSION_CLASS,
            listOf(ListFilterGroup(listOf(OpenChatFeedAdItemFingerprint.originalClassDef.type))),
        )
        filterAdapterItems(OpenChatFeedAdapterFingerprint.classDef, EXTENSION_CLASS)
    }
}