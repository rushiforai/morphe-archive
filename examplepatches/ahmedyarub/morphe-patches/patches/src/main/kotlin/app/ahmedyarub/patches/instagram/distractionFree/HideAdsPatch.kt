package app.ahmedyarub.patches.instagram.distractionFree

import app.ahmedyarub.patches.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.ahmedyarub.patches.shared.loadedStrings
import app.ahmedyarub.patches.shared.stringPoolsPatch
import app.crimera.patches.instagram.entity.decoder.MEDIA_CLASS_NAME
import app.crimera.patches.instagram.entity.decoder.mediaClassEntity
import app.morphe.library.instagram.patches.overrideMobileConfigBooleanFlag
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.getFreeRegisterProvider
import app.morphe.util.getReference
import app.morphe.util.registersUsed
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Adapted from brosssh's Instagram patches.
 * https://github.com/brosssh/morphe-patches
 *
 * The method reporting whether a feed item is an ad pod. Anchored on a log string rather than
 * on any obfuscated name, which is why it has survived app updates unchanged.
 */
private object DisableAdsFingerprint : Fingerprint(
    strings = listOf("Is ad pod"),
)

/**
 * Adapted from piko <https://github.com/crimera/piko>, GPLv3.
 *
 * The item filter of contextual feeds, the Following feed among them. Its first check is for
 * the self profile feed, whose name it reads from a string pool since 456.
 */
private object ContextualFeedFilterFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ -> "feed_contextual_self_profile" in method.loadedStrings },
)

/**
 * Where the ad controller inserts an ad into the timeline. It asks the ad's Media whether it is one.
 * Since 454 its other log string is read from a shared string table, so only `timeline_request`
 * stays in the method; the session first and the two ints and boolean last single it out.
 */
private object FeedAdInsertionFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(string("timeline_request")),
    custom = { method, _ ->
        val parameters = method.parameterTypes
        parameters.size == 10 &&
            parameters.first() == "Lcom/instagram/common/session/UserSession;" &&
            parameters.takeLast(3) == listOf("I", "I", "Z")
    },
)

/**
 * `ig_android_controller_migration::use_v2_controller`.
 *
 * Turning the v2 feed controller off keeps the app on the path where the ad pod check above
 * is actually consulted.
 */
private const val USE_V2_CONTROLLER_FLAG = "110800::0"

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides ads in the feed and in the Following feed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    dependsOn(
        stringPoolsPatch,
        mediaClassEntity,
        overrideMobileConfigBooleanFlag(
            override = USE_V2_CONTROLLER_FLAG to false
        )
    )

    execute {
        DisableAdsFingerprint.method.returnEarly(false)
        val MEDIA = MEDIA_CLASS_NAME

        fun List<Instruction>.uniqueVirtualCall(predicate: (MethodReference) -> Boolean) =
            filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
                .mapNotNull { it.getReference<MethodReference>() }
                .filter(predicate)
                .distinctBy { it.toString() }
                .singleOrNull()

        // Up to 452 and again from 454 the controller calls Media's is-ad getter; on 453 it calls
        // the getter's static helper inline, and the getter is the one Media boolean getter
        // calling that helper. From 459 R8 outlined the getter itself into a static method taking
        // one of Media's interfaces, which the controller calls with the Media.
        val insertion = FeedAdInsertionFingerprint.method.instructions.toList()
        val staticBooleans = insertion.filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter { it.returnType == "Z" && it.parameterTypes.size == 1 }
            .distinctBy { it.toString() }
        val isAdCall = insertion.uniqueVirtualCall {
            it.definingClass == MEDIA && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }?.let { "invoke-virtual" to "$MEDIA->${it.name}()Z" } ?: run {
            val helpers = staticBooleans.map { it.toString() }.toSet()
            classDefBy(MEDIA).methods.filter { getter ->
                getter.returnType == "Z" && getter.parameterTypes.isEmpty() &&
                    getter.implementation?.instructions?.any { it.getReference<MethodReference>()?.toString() in helpers } == true
            }.singleOrNull()?.let { "invoke-virtual" to "$MEDIA->${it.name}()Z" }
        } ?: run {
            val mediaTypes = mutableSetOf<String>()
            fun collect(type: String) {
                if (!mediaTypes.add(type)) return
                classDefByOrNull(type)?.let { classDef -> classDef.interfaces.forEach(::collect) }
            }
            collect(MEDIA)
            staticBooleans.singleOrNull { it.parameterTypes.single().toString() in mediaTypes }
                ?.let { "invoke-static" to it.toString() }
        } ?: throw PatchException("The ad controller does not ask Media whether it is an ad once")
        val (isAdInvoke, isAd) = isAdCall

        // The Following feed gets its ads in its own response, so the ad pod check above never
        // sees them. The filter now rejects any item whose Media is an ad.
        ContextualFeedFilterFingerprint.method.apply {
            val code = instructions
            val cast = code.first()
            val itemType = cast.getReference<TypeReference>()?.type
            val parameterRegister = implementation!!.registerCount - 1
            if (AccessFlags.STATIC.isSet(accessFlags) || cast.opcode != Opcode.CHECK_CAST ||
                cast.registersUsed != listOf(parameterRegister) || itemType == null
            ) {
                throw PatchException("The contextual feed filter does not start by casting its item")
            }

            val getMedia = code.uniqueVirtualCall {
                it.definingClass == itemType && it.parameterTypes.isEmpty() && it.returnType == MEDIA
            } ?: throw PatchException("The contextual feed filter does not read the item's Media once")

            val register = getFreeRegisterProvider(index = 1, numberOfFreeRegistersNeeded = 1).getFreeRegister()
            addInstructionsWithLabels(
                1,
                """
                if-eqz p1, :original
                invoke-virtual/range { p1 .. p1 }, $getMedia
                move-result-object v$register
                if-eqz v$register, :original
                $isAdInvoke/range { v$register .. v$register }, $isAd
                move-result v$register
                if-eqz v$register, :original
                const/16 v$register, 0x0
                return v$register
                """,
                ExternalLabel("original", code[1]),
            )
        }
    }
}
