// patches/src/main/kotlin/app/zaxor/patches/spotify/system/FixThirdPartyWidgetsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable 3rd-party launcher widget binding fix
// Derived from pablobaro/pablobaro-morphe-patches FixThirdPartyLaunchersWidgetsPatch (GPL-3.0), upgraded to live toggle.

package app.zaxor.patches.spotify.system

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import app.zaxor.patches.spotify.shared.stringRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private object SpCanBindAppWidgetFp : Fingerprint(
    returnType = "Z",
    strings = listOf("android.permission.BIND_APPWIDGET"),
    filters = listOf(opcode(Opcode.AND_INT_LIT8)),
)

private object SpCanBindAppWidgetNoFlagsFp : Fingerprint(
    returnType = "Z",
    strings = listOf("android.permission.BIND_APPWIDGET"),
)

@Suppress("unused")
val fixThirdPartyWidgetsPatch = bytecodePatch(
    name = "Fix third-party launchers widgets",
    description = "Allows Spotify home-screen widgets to bind cleanly on Nova, Lawnchair, Niagara, Smart Launcher, and other third-party launchers (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.FIX_THIRD_PARTY_WIDGETS)
        val log = Logger.getLogger("SpotifyThirdPartyWidgets")

        // Path A (Spotify <= 9.1.x): standalone boolean helper method
        val match = SpCanBindAppWidgetFp.matchOrNull() ?: SpCanBindAppWidgetNoFlagsFp.matchOrNull()
        if (match != null) {
            val method = match.method
            val returnIndices = method.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN }
                .map { it.index }
                .reversed()
            for (idx in returnIndices) {
                val reg = (method.getInstruction(idx) as OneRegisterInstruction).registerA
                method.replaceInstruction(
                    idx,
                    "invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->shouldAllowThirdPartyWidgets(Z)Z",
                )
                method.addInstructions(
                    idx + 1,
                    """
                        move-result v$reg
                        return v$reg
                    """.trimIndent(),
                )
            }
            log.info("Hooked legacy BIND_APPWIDGET boolean method ${method.definingClass}->${method.name}")
            return@execute
        }

        // Path B (Spotify 9.2.4+ / 9.2.6+): R8-inlined PackageManager.checkPermission("android.permission.BIND_APPWIDGET", pkg)
        val candidateClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.methods.any { m ->
                    m.implementation?.instructions?.any {
                        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                            it.stringRefOrNull() == "android.permission.BIND_APPWIDGET"
                    } == true
                }
            ) {
                candidateClasses += cls.type
            }
        }
        var hookedInline = 0
        for (type in candidateClasses) {
            val cls = mutableClassDefBy(type)
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val targets = mutableListOf<Pair<Int, Int>>()
                for (i in insns.indices) {
                    if ((insns[i].opcode == Opcode.CONST_STRING || insns[i].opcode == Opcode.CONST_STRING_JUMBO) &&
                        insns[i].stringRefOrNull() == "android.permission.BIND_APPWIDGET"
                    ) {
                        val end = minOf(insns.size - 1, i + 7)
                        for (j in i + 1 until end) {
                            val ref = insns[j].methodRefOrNull()
                            if (ref?.definingClass == "Landroid/content/pm/PackageManager;" &&
                                ref.name == "checkPermission" &&
                                insns.getOrNull(j + 1)?.opcode == Opcode.MOVE_RESULT
                            ) {
                                val reg = (insns[j + 1] as OneRegisterInstruction).registerA
                                targets += (j + 2) to reg
                                break
                            }
                        }
                    }
                }
                for ((insertAt, reg) in targets.asReversed()) {
                    m.addInstructions(
                        insertAt,
                        """
                            invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->overrideBindWidgetPermissionResult(I)I
                            move-result v$reg
                        """.trimIndent(),
                    )
                    hookedInline++
                    log.info("Hooked inlined BIND_APPWIDGET checkPermission in $type->${m.name}")
                }
            }
        }
        if (hookedInline == 0) {
            throw app.morphe.patcher.patch.PatchException(
                "BIND_APPWIDGET permission check not found on this Spotify version (neither legacy method nor inline checkPermission).",
            )
        }
    }
}
