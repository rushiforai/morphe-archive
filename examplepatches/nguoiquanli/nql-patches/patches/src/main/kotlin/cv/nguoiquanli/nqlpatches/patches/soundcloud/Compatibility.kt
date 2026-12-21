package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.patch.*

internal val soundcloud = Compatibility(
    name = "SoundCloud", packageName = "com.soundcloud.android",
    apkFileType = ApkFileType.APKM, appIconColor = 0xFF5500,
    signatures = setOf("aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2"),
)
internal const val INTERFACE = "Interface"
internal const val PLAYBACK = "Playback & Features"
internal const val PRIVACY = "Ads & Privacy"

internal val soundCloudExtension = bytecodePatch {
    extendWith("extensions/extension.mpe")
}
