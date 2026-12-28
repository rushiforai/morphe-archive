package app.polishapps.patches.gg.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.polishapps.patches.inpost.shared.mutableMethod
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.singleClass
import app.polishapps.patches.inpost.shared.singleMethod
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_GG
import app.polishapps.patches.shared.prependReturn
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val AUDIENCE_NETWORK_PROVIDER = "Lcom/facebook/ads/AudienceNetworkContentProvider;"

/** The two ad units of the people directory: the large ad on the search screen and the ads between results. */
private val DIRECTORY_AD_UNITS = listOf("admobPubdirNativeAdUnitId", "admobPubdirNativeListAdUnitId")

private val Instruction.reference
    get() = (this as? ReferenceInstruction)?.reference

/** The `CoroutineStart` constant built from the name LAZY: the first field stored after that string is loaded. */
private fun BytecodePatchContext.lazyStart(type: String): FieldReference {
    val instructions = classDefByOrNull(type)?.methods?.singleOrNull { it.name == "<clinit>" }
        ?.implementation?.instructions?.toList()
        ?: throw PatchException("$type static initializer not found")
    val name = instructions.indexOfFirst { (it.reference as? StringReference)?.string == "LAZY" }
    if (name < 0) throw PatchException("$type: LAZY not found")
    return instructions.drop(name).firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != Opcode.SPUT_OBJECT) return@firstNotNullOfOrNull null
        (instruction.reference as FieldReference).takeIf { it.type == type }
    } ?: throw PatchException("$type: LAZY is not stored")
}

/** Reads the ad unit [key] from the configuration as an empty string, which the app treats as "no ad here". */
private fun MutableMethod.blankConfigValue(key: String) {
    val code = instructions.toList()
    val load = code.indexOfFirst { (it.reference as? StringReference)?.string == key }
    val result = (load + 1..load + 2).firstOrNull { code.getOrNull(it)?.opcode == Opcode.MOVE_RESULT_OBJECT }
    if (load < 0 || result == null) throw PatchException("$definingClass: $key is not read")
    replaceInstruction(result, "const-string v${(code[result] as OneRegisterInstruction).registerA}, \"\"")
}

/**
 * The ad holder starts the Google ad SDK with `async` as soon as the main screen opens. Starting that
 * coroutine lazily leaves the SDK off until something awaits it, which only the optional "watch an ad to
 * reset the message limit" button still does.
 */
private fun BytecodePatchContext.startSdkLazily(constructor: MutableMethod) {
    val code = constructor.instructions.toList()
    val index = code.indexOfLast { instruction ->
        instruction.opcode == Opcode.INVOKE_STATIC &&
            (instruction.reference as? MethodReference)?.parameterTypes?.let { it.size == 5 && it[4].toString() == "I" } == true
    }
    if (index < 0) throw PatchException("${constructor.definingClass}: SDK start not found")
    val type = (code[index].reference as MethodReference).parameterTypes[2].toString()
    val lazy = lazyStart(type)
    val call = code[index] as FiveRegisterInstruction

    // Kotlin's $default bridge: the last argument is a mask of the arguments to ignore, here the start mode.
    constructor.addInstructions(
        index,
        """
            sget-object v${call.registerE}, $type->${lazy.name}:$type
            const/4 v${call.registerG}, 0x0
        """,
    )
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banners in the contact list, chats and Lucky Pick (Szczęśliwy traf), the full screen " +
        "ads and the ads in the people directory, and stops the Google and Meta ad SDKs from starting with the app. " +
        "The optional button that resets the message limit after watching an ad keeps working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GG)

    execute {
        // The app shows no ads for the first hour after installation. Every banner and full screen ad asks
        // this method whether that hour has passed.
        val firstAdDelay = singleMethod("first ad delay check") { _, method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                "first_ad_delay_minutes" in method.strings()
        }
        firstAdDelay.prependReturn(
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // The suspend function that decides whether to load a full screen ad. It asks for ad consent before
        // it checks the delay, so it has to answer no by itself to keep the consent form away.
        methodIn(firstAdDelay.definingClass, "full screen ad check") { method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.size == 2 &&
                "com.google.android.gms.ads.APPLICATION_ID" in method.strings()
        }.prependReturn(
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )

        val adHolder = singleClass("ad holder") { classDef ->
            classDef.methods.any { it.name == "<init>" && it.strings().containsAll(DIRECTORY_AD_UNITS) }
        }
        val constructor = mutableMethod(
            adHolder,
            adHolder.methods.single { it.name == "<init>" },
        )
        DIRECTORY_AD_UNITS.forEach(constructor::blankConfigValue)
        startSdkLazily(constructor)

        // Lucky Pick shows a loaded ad or starts the next draw, but refuses to do either in a re-signed app.
        // Go straight to the draw.
        val nextDraw = singleMethod("Lucky Pick draw") { _, method ->
            method.returnType == "Z" && method.parameterTypeNames().let { it.size == 2 && it[1] == "Z" } &&
                "App corrupted. Please reinstall the app." in method.strings()
        }
        val draw = methodIn(nextDraw.definingClass, "draw start") { method ->
            method.returnType == "V" && method.parameterTypeNames() == listOf("Z") &&
                "roulette_pick" in method.strings()
        }
        nextDraw.prependReturn(
            """
                move-object/from16 v0, p0
                const/4 v1, 0x0
                invoke-virtual { v0, v1 }, ${draw.definingClass}->${draw.name}(Z)V
                const/4 v0, 0x1
                return v0
            """,
        )

        // A ContentProvider that loads Meta's ad SDK before the app runs.
        methodIn(AUDIENCE_NETWORK_PROVIDER, "onCreate") { method ->
            method.name == "onCreate" && method.returnType == "Z" && method.parameterTypes.isEmpty()
        }.prependReturn(
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
