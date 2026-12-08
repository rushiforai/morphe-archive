// patches/src/main/kotlin/app/zaxor/patches/spotify/system/DiagnoseSpotifyClientPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Read-Only Spotify Client Diagnostics
// Adapted from pablobaro/pablobaro-morphe-patches (GPL-3.0). Zero obfuscated class anchors, zero token logging.

package app.zaxor.patches.spotify.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.DIAGNOSTICS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.applySpotifyDefault
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import app.zaxor.patches.spotify.shared.resolveSpotifyApplicationOnCreate
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val diagnoseSpotifyClientPatch = patch(
    name = "Diagnose Spotify client",
    description = "Read-only client diagnostic that logs signing-certificate SHA-256, allowlisted HTTP service status codes, Home failure classes, and ClientToken acquisition outcomes without modifying playback or logging secrets.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DIAGNOSE_CLIENT)
        applySpotifyDefault("sp_diagnose_client", "true")

        var anchorsHooked = 0

        // 1. Concrete Application.onCreate()V — inject AFTER SpotifyRuntime.onApplicationCreate(p0)
        // so SpotifySettings.init(app), markApplied("diagnose_client"), and applyPatchDefault() have already run.
        val onCreate = resolveSpotifyApplicationOnCreate()
        val rtIdx = onCreate.implementation?.instructions?.indexOfFirst { insn ->
            insn.methodRefOrNull()?.let {
                it.definingClass == RUNTIME_CLASS && it.name == "onApplicationCreate"
            } == true
        } ?: -1
        if (rtIdx < 0) {
            throw PatchException("Spotify Diagnose Client: SpotifyRuntime.onApplicationCreate anchor not found in Application.onCreate().")
        }
        onCreate.addInstruction(
            rtIdx + 1,
            "invoke-static/range { p0 .. p0 }, $DIAGNOSTICS_CLASS->onStartup(Landroid/content/Context;)V",
        )
        anchorsHooked++

        // 2. Native HTTP status observer (allowlisted hosts/services only; never headers or bodies)
        classDefByOrNull("Lcom/spotify/core/http/HttpResponse;")?.let { httpCls ->
            val ctor = mutableClassDefBy(httpCls.type).methods.firstOrNull {
                it.name == "<init>" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "Ljava/lang/String;") &&
                    it.implementation != null
            }
            if (ctor != null) {
                ctor.addInstructions(0, "invoke-static/range { p1 .. p2 }, $DIAGNOSTICS_CLASS->onHttpResponse(ILjava/lang/String;)V")
                anchorsHooked++
            }
        }

        // 3. ClientToken AcquireResult observer (logs acquired/error code only; never token bytes)
        val tokenResultDesc = "Lcom/spotify/connectivity/auth/clienttoken/esperanto/proto/EsClientToken\$AcquireResult;"
        classDefByOrNull(tokenResultDesc)?.let { tokCls ->
            if (tokCls.fields.map { it.name }.containsAll(listOf("resultCase_", "result_"))) {
                val parser = mutableClassDefBy(tokCls.type).methods.firstOrNull {
                    it.returnType == tokenResultDesc &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("[B") &&
                        it.implementation != null
                }
                val returns = parser?.implementation?.instructions?.withIndex()
                    ?.filter { it.value.opcode == Opcode.RETURN_OBJECT }?.toList().orEmpty()
                if (parser != null && returns.size == 1) {
                    val (idx, insn) = returns.single()
                    val reg = (insn as OneRegisterInstruction).registerA
                    parser.addInstructions(
                        idx,
                        "invoke-static/range { v$reg .. v$reg }, $DIAGNOSTICS_CLASS->onClientTokenResult(Ljava/lang/Object;)V",
                    )
                    anchorsHooked++
                }
            }
        }

        // 4. Home failure event observer (matches any <init> starting with Throwable; zero obfuscated param pins)
        val homeFailDesc = "Lcom/spotify/home/evopage/mobius/Event\$FailedToLoadHomeStructure;"
        classDefByOrNull(homeFailDesc)?.let { hfCls ->
            val ctor = mutableClassDefBy(hfCls.type).methods.firstOrNull {
                it.name == "<init>" &&
                    it.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/Throwable;" &&
                    it.implementation != null
            }
            if (ctor != null) {
                ctor.addInstructions(0, "invoke-static/range { p1 .. p1 }, $DIAGNOSTICS_CLASS->onHomeFailure(Ljava/lang/Throwable;)V")
                anchorsHooked++
            }
        }

        if (anchorsHooked < 2) {
            throw PatchException("Spotify Diagnose Client: expected >= 2 stable diagnostic anchors, matched $anchorsHooked.")
        }
    }
}
