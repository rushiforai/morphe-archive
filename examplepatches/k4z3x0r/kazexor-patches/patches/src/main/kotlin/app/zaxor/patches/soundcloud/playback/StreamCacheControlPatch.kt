// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/StreamCacheControlPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Configurable ExoPlayer stream cache capacity, safe storage fallback & auto-prune
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.GuardExit
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.STREAM_CACHE_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.insertGuard
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val streamCacheControlPatch = patch(
    name = "Stream cache control",
    description = "Configures SoundCloud's ExoPlayer stream cache capacity (250 MB – 20 GB with >= 1 GiB free-space guard), adds unwritable OEM storage fallback, auto-prunes stale chunks, and provides one-tap clear on next launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.STREAM_CACHE_CONTROL)

        val cacheSizeMethod = exactMethod(
            "${SC_ROOT}playback/CountryBasedPlayerCacheSizeProvider;",
            name = "a",
            returnType = "J",
        )
        cacheSizeMethod.insertGuard(
            call = "invoke-static {}, $STREAM_CACHE_CLASS->hasCustomSize()Z",
            exit = GuardExit.Custom(
                readAnswer = "move-result",
                smali = """
                    invoke-static {}, $STREAM_CACHE_CLASS->customSize()J
                    move-result-wide v0
                    return-wide v0
                """.trimIndent(),
            ),
        )

        val cachingModule = "${SC_ROOT}playback/ExoPlayerCachingModule\$Companion;"
        val folderMethods = listOfNotNull(
            exactMethodOrNull(cachingModule, "d", "Ljava/io/File;"),
            exactMethodOrNull(cachingModule, "f", "${SC_ROOT}exoplayer/ExoStreamingCacheConfig;"),
            exactMethodOrNull(cachingModule, "b", "${SC_ROOT}exoplayer/ExoOfflineCacheConfig;"),
        )
        for (method in folderMethods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (i in insns.lastIndex downTo 0) {
                val insn = insns[i]
                val ref = insn.methodRefOrNull() ?: continue
                if (insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ref.definingClass == "Landroid/content/Context;" &&
                    (ref.name == "getExternalFilesDir" || ref.name == "getExternalFilesDirs")
                ) {
                    val call = insn as FiveRegisterInstruction
                    val isPlural = ref.name == "getExternalFilesDirs"
                    val targetName = if (isPlural) "safeExternalFilesDirs" else "safeExternalFilesDir"
                    val resultType = if (isPlural) "[Ljava/io/File;" else "Ljava/io/File;"
                    method.replaceInstruction(
                        i,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                            "$STREAM_CACHE_CLASS->$targetName(Landroid/content/Context;Ljava/lang/String;)$resultType",
                    )
                }
            }
        }

        val openCache = exactMethodOrNull(
            "${SC_ROOT}exoplayer/ExoStreamingCache;",
            name = "a",
            returnType = "Landroidx/media3/datasource/cache/SimpleCache;",
        ) ?: throw PatchException("SoundCloud ExoStreamingCache.a() not found")
        openCache.addInstructions(
            0,
            """
                iget-object v0, p0, ${SC_ROOT}exoplayer/ExoStreamingCache;->a:${SC_ROOT}exoplayer/ExoStreamingCacheConfig;
                iget-object v0, v0, ${SC_ROOT}exoplayer/ExoStreamingCacheConfig;->c:Ljava/io/File;
                invoke-static { v0 }, $STREAM_CACHE_CLASS->beforeOpen(Ljava/io/File;)V
            """.trimIndent(),
        )
    }
}
