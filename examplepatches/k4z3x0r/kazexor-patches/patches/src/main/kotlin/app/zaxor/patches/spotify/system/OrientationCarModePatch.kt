// patches/src/main/kotlin/app/zaxor/patches/spotify/system/OrientationCarModePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Unlocks rotation & orientation lock for phones, tablets & car units

package app.zaxor.patches.spotify.system

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element
import java.util.logging.Logger

private val KNOWN_ACTIVITY_TYPES = setOf(
    "Landroid/app/Activity;",
    "Landroidx/activity/ComponentActivity;",
    "Landroidx/fragment/app/FragmentActivity;",
    "Landroidx/appcompat/app/AppCompatActivity;",
    "Landroid/support/v4/app/FragmentActivity;",
    "Landroid/support/v7/app/AppCompatActivity;",
)

private fun isActivityType(type: String, cache: MutableMap<String, Boolean>): Boolean {
    cache[type]?.let { return it }
    val visited = HashSet<String>()
    var cur: String? = type
    var depth = 0
    while (cur != null && depth < 16 && visited.add(cur)) {
        if (cur in KNOWN_ACTIVITY_TYPES) {
            cache[type] = true
            return true
        }
        cur = classDefByOrNull(cur)?.superclass
        depth++
    }
    cache[type] = false
    return false
}

@Suppress("unused")
val orientationCarModePatch = patch(
    name = "Orientation lock & car landscape mode",
    description = "Intercepts programmatic Activity.setRequestedOrientation(int) locks and manifest portrait locks so phones, tablets, and car head units respect Auto / Portrait / Landscape / Full-Sensor mode live.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ORIENTATION_CAR_MODE)
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val orient = el.getAttribute("android:screenOrientation")
                if (orient.contains("portrait", ignoreCase = true) || orient == "1") {
                    el.setAttribute("android:screenOrientation", "unspecified")
                }
            }
        }

        // Intercept programmatic Activity.setRequestedOrientation(I)V calls (e.g. SpotifyMainActivity).
        val activityTypeCache = HashMap<String, Boolean>()
        val targetTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasCall = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = insn.methodRefOrNull()
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ref?.name == "setRequestedOrientation" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                        ref.returnType == "V" &&
                        isActivityType(ref.definingClass, activityTypeCache)
                } == true
            }
            if (hasCall) targetTypes += cls.type
        }
        var hooked = 0
        for (type in targetTypes) {
            for (m in mutableClassDefBy(type).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = insn.methodRefOrNull() ?: continue
                    if (ref.name != "setRequestedOrientation" || ref.returnType != "V" ||
                        ref.parameterTypes.map(CharSequence::toString) != listOf("I") ||
                        !isActivityType(ref.definingClass, activityTypeCache)
                    ) continue
                    val rep = when (insn) {
                        is FiveRegisterInstruction ->
                            "invoke-static { v${insn.registerC}, v${insn.registerD} }, $RUNTIME_CLASS->setRequestedOrientation(Landroid/app/Activity;I)V"
                        is RegisterRangeInstruction -> {
                            val last = insn.startRegister + 1
                            "invoke-static/range { v${insn.startRegister} .. v$last }, $RUNTIME_CLASS->setRequestedOrientation(Landroid/app/Activity;I)V"
                        }
                        else -> null
                    }
                    if (rep != null) {
                        m.replaceInstruction(idx, rep)
                        hooked++
                    }
                }
            }
        }
        Logger.getLogger("SpotifyOrientation").info("Hooked $hooked programmatic setRequestedOrientation(I)V sites")
    }
}
