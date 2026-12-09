// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/MeteredArtworkGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Metered cellular artwork & waveform guard (Wave V)

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.GuardExit
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXTENSION_PREFIX
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.WAVE_V_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.insertGuard
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.wrapEveryReturn
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val meteredArtworkGuardPatch = patch(
    name = "Metered cellular artwork & waveform guard",
    description = "Detects metered 4G/5G cellular connections and downscales cover artwork URLs and background waveform prefetching to conserve mobile data, restoring full HD on Wi-Fi or when OFF.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SC_METERED_ARTWORK_GUARD)
        ensureSoundCloudLifecycleHooked()

        // 1. Hook SoundCloud's artwork URI-to-URL mapper so HD CDN artwork URLs downscale on metered cellular.
        mutableClassDefByOrNull("${SC_ROOT}image/url/uri/UriToUrlMapperKt;")?.let { mapperCls ->
            mapperCls.methods.filter { m ->
                m.returnType == "Ljava/lang/String;" && m.implementation != null &&
                    m.implementation!!.instructions.any { it.opcode == Opcode.RETURN_OBJECT }
            }.forEach { method ->
                method.wrapEveryReturn(
                    Opcode.RETURN_OBJECT,
                    "$WAVE_V_CLASS->rewriteArtworkUrlLive(Ljava/lang/String;)Ljava/lang/String;",
                )
            }
        }

        // 2. Defensively hook OkHttp Request.Builder.url(String) when present so CDN artwork fetches honor metered guard.
        exactMethodOrNull(
            "Lokhttp3/Request\$Builder;",
            name = "url",
            returnType = "Lokhttp3/Request\$Builder;",
            parameters = listOf("Ljava/lang/String;"),
        )?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $WAVE_V_CLASS->rewriteArtworkUrlLive(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """.trimIndent(),
        )

        // 3. Defensively defer background waveform prefetch methods under SoundCloud's waveform packages when metered.
        val waveformClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.type.startsWith(SC_ROOT) || !cls.type.contains("/waveform/")) return@classDefForEach
            val hasPrefetch = cls.methods.any { m ->
                m.name.contains("prefetch", ignoreCase = true) && m.returnType == "V" && m.implementation != null
            }
            if (hasPrefetch) waveformClasses += cls.type
        }
        for (clsType in waveformClasses) {
            val mut = mutableClassDefBy(clsType)
            mut.methods.filter { m ->
                m.name.contains("prefetch", ignoreCase = true) &&
                    m.returnType == "V" &&
                    m.implementation != null &&
                    m.localRegisterCount() >= 1
            }.forEach { method ->
                method.insertGuard(
                    call = "invoke-static {}, $WAVE_V_CLASS->shouldDeferWaveformPrefetchLive()Z",
                    exit = GuardExit.ReturnVoid,
                    labelName = "zaxor_sc_wave_prefetch",
                )
            }
        }
    }
}
