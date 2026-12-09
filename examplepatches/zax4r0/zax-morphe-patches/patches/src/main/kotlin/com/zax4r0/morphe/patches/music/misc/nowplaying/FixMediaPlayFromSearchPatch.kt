package com.zax4r0.morphe.patches.music.misc.nowplaying

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.zax4r0.morphe.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC

@Suppress("unused")
val fixMediaPlayFromSearchPatch = patch(
    name = "Fix Now Playing media search",
    description = "Prevents YouTube Music's GoodIntentions intent sanitizer from dropping " +
        "query, title, artist, and focus extras on MEDIA_PLAY_FROM_SEARCH intents, " +
        "allowing Pixel Now Playing to play songs directly when the app package is renamed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        val method = GoodIntentionsSanitizeFingerprint.method

        // Locate the Android Intent parameter dynamically so the patch keeps working
        // even if Google adds or reorders parameters in future releases.
        val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
        var intentParamRegister = if (isStatic) 0 else 1
        var foundIntentParam = false
        for (paramType in method.parameterTypes) {
            if (paramType == "Landroid/content/Intent;") {
                foundIntentParam = true
                break
            }
            intentParamRegister += if (paramType == "J" || paramType == "D") 2 else 1
        }

        if (!foundIntentParam) {
            throw PatchException(
                "Could not find Intent parameter in GoodIntentions method: ${method.definingClass}->${method.name}"
            )
        }

        // Bypass GoodIntentions ONLY for MEDIA_PLAY_FROM_SEARCH intents;
        // all other intents continue through the original sanitizer untouched.
        method.addInstructions(
            0,
            """
                move-object/from16 t0, p$intentParamRegister
                if-eqz t0, :continue
                invoke-virtual { t0 }, Landroid/content/Intent;->getAction()Ljava/lang/String;
                move-result-object t1
                const-string t0, "android.media.action.MEDIA_PLAY_FROM_SEARCH"
                invoke-virtual { t0, t1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :continue
                move-object/from16 t0, p$intentParamRegister
                return-object t0
                :continue
                nop
            """,
        )
    }
}
