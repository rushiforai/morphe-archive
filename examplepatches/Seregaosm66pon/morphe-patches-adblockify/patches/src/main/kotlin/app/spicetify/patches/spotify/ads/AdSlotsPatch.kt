package app.spicetify.patches.spotify.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.spicetify.patches.spotify.settings.enableSetting
import app.spicetify.patches.spotify.settings.settingsPatch
import app.spicetify.patches.spotify.spotifyCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Every ad slot request goes through one static method, the "dispatcher". Its callers pass a slot (an id such as
 * "preroll" or "app-open") and an action ("now", "fetch" or "clear"). It builds a job that sends the request to
 * Spotify's native ad service, and returns a shared "no ad" value when that service has no ad. This patch makes
 * the method return that same value for "now" and "fetch" before any request is sent. "clear" and "clear_all" are
 * left alone so Spotify can still empty its slots.
 *
 * These class names are obfuscated and change with every Spotify build, so each supported build has its own
 * [AdSlotNames]. The patch picks the one whose dispatcher matches, checks the shape of every class it relies on,
 * and throws a PatchException naming the one that changed, instead of patching something else.
 */
private class AdSlotNames(
    val version: String,
    val dispatcher: String,
    val slot: String,
    val action: String,
    val noAd: String,
    val requestJob: String,
    val continuation: String,
) {
    val parameters get() = listOf(dispatcher, slot, action, "Ljava/util/Map;", continuation, "I")
}

private val SUPPORTED_BUILDS = listOf(
    AdSlotNames("9.2.4.2644", "Lp/e5d1;", "Lp/hx0;", "Lp/v3d1;", "Lp/x3d1;", "Lp/kdr0;", "Lp/gnn;"),
    AdSlotNames("9.2.8.2982", "Lp/zze1;", "Lp/jx0;", "Lp/rye1;", "Lp/tye1;", "Lp/pre1;", "Lp/j5o;"),
)

/** This patch's own compatibility, so adding a build here does not claim it for the other patches. */
private val adSlotsCompatibility = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1DB954,
    targets = listOf(
        AppTarget(
            version = "9.2.4.2644",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 148916300),
            isExperimental = false,
        ),
        AppTarget(version = "9.2.8.2982", isExperimental = true),
    ),
)

private const val EXTENSION_AD_SLOTS = "Lapp/spicetify/extension/spotify/ads/AdSlots;"
private const val SUPPORTED = "Use Spotify 9.2.4.2644 or 9.2.8.2982."

/**
 * Puts the hook into the ad slot dispatcher of the supported Spotify build. [suppressMethod] is the static
 * method of AdSlots the hook asks: "suppress" follows the Spicetify settings switch, "suppressAlways" does not.
 */
private fun BytecodePatchContext.hookAdSlots(suppressMethod: String) {
    val names = SUPPORTED_BUILDS.firstOrNull { build ->
        classDefByOrNull(build.dispatcher)?.methods?.any {
            it.name == "a" &&
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes == build.parameters
        } == true
    } ?: throw PatchException("Spotify ad slot dispatcher was not found. $SUPPORTED")

    val dispatcher = names.dispatcher
    val slot = names.slot
    val action = names.action
    val noAd = names.noAd
    val requestJob = names.requestJob

    fun requireClass(type: String) = classDefByOrNull(type)
        ?: throw PatchException("Spotify ad slot code changed: missing $type. $SUPPORTED")

    fun requireStringField(type: String, name: String) {
        val found = requireClass(type).fields.any { it.name == name && it.type == "Ljava/lang/String;" }
        if (!found) throw PatchException("Spotify ad slot code changed: $type has no String field $name.")
    }

    requireStringField(slot, "a")      // slot id, for example "preroll"
    requireStringField(action, "a")    // action value: "now", "fetch" or "clear"
    requireClass(requestJob)
    requireClass(noAd).fields.singleOrNull {
        it.name == "a" && it.type == noAd && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("Spotify ad slot code changed: $noAd has no static field a.")

    val method = mutableClassDefBy(dispatcher).methods.single {
        it.name == "a" && it.parameterTypes == names.parameters
    }

    val implementation = method.implementation
        ?: throw PatchException("$dispatcher->a has no code.")
    val instructions = implementation.instructions.toList()

    val strings = instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    val types = instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
    if ("sponsored_context_switch" !in strings || requestJob !in types) {
        throw PatchException("$dispatcher->a no longer builds the ad slot request job.")
    }

    // If both Block ad slot requests and (no settings) are selected, keep settings-backed suppress.
    val existingHookIndex = instructions.indexOfFirst {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == EXTENSION_AD_SLOTS
    }
    if (existingHookIndex >= 0) {
        val existingMethod = ((instructions[existingHookIndex] as ReferenceInstruction).reference as MethodReference).name
        if (existingMethod != suppressMethod && suppressMethod == "suppress") {
            method.replaceInstruction(
                existingHookIndex,
                "invoke-static {v0, v1}, $EXTENSION_AD_SLOTS->suppress(Ljava/lang/String;Ljava/lang/String;)Z",
            )
        }
        return
    }

    val first = method.getInstruction(0)
    if (first.opcode != Opcode.AND_INT_LIT8) {
        throw PatchException("$dispatcher->a no longer starts by applying default arguments.")
    }
    // The hook writes v0 and v1 before the original code runs, so they must be locals, not parameters.
    val parameterRegisters = method.parameterTypes.fold(0) { count, type ->
        count + if (type == "J" || type == "D") 2 else 1
    }
    if (implementation.registerCount < parameterRegisters + 2) {
        throw PatchException("$dispatcher->a has no free registers for its hook.")
    }

    // p1 is the slot and p2 the action. Copy them via /from16 into locals v0/v1 before running 4-bit opcodes.
    method.addInstructionsWithLabels(0, """
        move-object/from16 v0, p1
        move-object/from16 v1, p2
        if-eqz v0, :proceed
        if-eqz v1, :proceed
        iget-object v0, v0, $slot->a:Ljava/lang/String;
        iget-object v1, v1, $action->a:Ljava/lang/String;
        invoke-static {v0, v1}, $EXTENSION_AD_SLOTS->$suppressMethod(Ljava/lang/String;Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :proceed
        sget-object v0, $noAd->a:$noAd
        return-object v0
    """.trimIndent(), ExternalLabel("proceed", first))
}

@Suppress("unused")
val adSlotsPatch = bytecodePatch(
    name = "Block ad slot requests",
    description = "Suppresses now/fetch ad requests on app-open, preroll and marquee slots (letting clear/clear_all " +
        "and other slots pass through), with a switch in Spicetify settings. Needs Spotify 9.2.4.2644. " +
        "Experimental and untested on a device: it may not stop all audio ads.",
    default = true,
) {
    compatibleWith(spotifyCompatibility)
    dependsOn(settingsPatch)

    execute {
        hookAdSlots("suppress")
        enableSetting("blockAdSlots")
    }
}

@Suppress("unused")
val adSlotsStandalonePatch = bytecodePatch(
    name = "Block ad slot requests (no settings)",
    description = "Suppresses now/fetch ad requests on app-open, preroll and marquee slots without Spicetify settings, " +
        "so it also works on Spotify 9.2.8.2982. Do not select it together with Block ad slot requests or other " +
        "Spicetify patches. Experimental and untested on a device.",
    default = false,
) {
    compatibleWith(adSlotsCompatibility)
    extendWith("extensions/spotify.mpe")

    execute {
        hookAdSlots("suppressAlways")
    }
}
