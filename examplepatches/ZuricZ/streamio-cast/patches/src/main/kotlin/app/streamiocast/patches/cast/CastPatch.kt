package app.streamiocast.patches.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import app.streamiocast.patches.shared.Constants.COMPATIBILITY_STREMIO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val EXTENSION_PACKAGE = "app/streamiocast/extension"
internal const val EXTENSION_CAST_HOOK = "L$EXTENSION_PACKAGE/CastHook;"
internal const val EXTENSION_CAST_CONFIG = "L$EXTENSION_PACKAGE/CastConfig;"
internal const val EXTENSION_LIBRARY_RESOURCES = "L$EXTENSION_PACKAGE/LibraryResources;"
internal const val EXTENSION_CAST_ACTIVITY_NAME = "app.streamiocast.extension.CastActivity"
internal const val EXTENSION_CAST_OPTIONS_PROVIDER_NAME = "app.streamiocast.extension.CastOptionsProvider"

private val R_CLASS = Regex("""^L(.+)/R\$([a-z]+);$""")

private const val EXTENSION_RESOURCE = "/extensions/extension.mpe"

/** Class types of the app before the extension is merged. Filled by [appClassesPatch]. */
private val appClasses = HashSet<String>()

/**
 * Runs before the extension is merged (the extension of a patch is merged right before it runs,
 * after its dependencies), so it sees only the app's own classes.
 */
private val appClassesPatch = patch {
    execute {
        appClasses.clear()
        classDefForEach { appClasses += it.type }
    }
}

@Suppress("unused")
val castPatch = patch(
    name = "Cast to Chromecast",
    description = "Adds casting to a Chromecast: a cast button over Stremio's player, and a cast " +
        "screen in place of the external player when \"Play in external player\" is on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STREMIO)

    dependsOn(appClassesPatch, castResourcesPatch)

    extendWith(EXTENSION_RESOURCE.removePrefix("/"))

    val receiverId by stringOption(
        key = "receiverId",
        default = "C0CAF481",
        values = mapOf(
            "Stremio receiver" to "C0CAF481",
            "Default Media Receiver" to "CC1AD845",
        ),
        title = "Receiver app ID",
        description = "The Cast receiver app that plays the video on the Chromecast: Stremio's own " +
            "receiver, or Google's generic Default Media Receiver if Stremio's no longer works.",
        required = true,
    ) { it != null && it.matches(Regex("[0-9A-F]{8}")) }

    execute {
        // 1. Send the external player intent to CastActivity.
        ExternalPlayerIntentFingerprint.method.apply {
            val returns = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
            if (returns.isEmpty()) throw PatchException("No return-object in the external player contract")

            returns.asReversed().forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    """
                        invoke-static/range { v$register .. v$register }, $EXTENSION_CAST_HOOK->wrap(Landroid/content/Intent;)Landroid/content/Intent;
                        move-result-object v$register
                    """,
                )
            }

            val contextRegister = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
            addInstructions(
                0,
                "invoke-static/range { $contextRegister .. $contextRegister }, $EXTENSION_CAST_HOOK->onCreateIntent(Landroid/content/Context;)V",
            )
        }

        // 2. Receiver app id.
        CastConfigReceiverIdFingerprint.method.returnEarly(receiverId!!)

        // 3. The cast button over Stremio's player.
        val player = PlayerButtonHooks.apply(appClasses)
        CastConfigMpvLibClassFingerprint.method.returnEarly(player.mpvLibClass.orEmpty())
        CastConfigStremioPlayerFingerprint.method.returnEarly(player.stremioPlayer.orEmpty())
        CastConfigBarButtonFingerprint.method.returnEarly(ControlBarButtonHook.apply(appClasses).orEmpty())

        // 4. Members that extension code needs in app classes that R8 shrank (see SharedClasses).
        val shared = SharedClasses.fix(appClasses, EXTENSION_RESOURCE)

        // 5. R classes for LibraryResources to set at runtime: those that came with the extension,
        // and the app's R classes that got fields for the extension in step 4.
        val rClasses = ArrayList<String>()
        classDefForEach { classDef ->
            if (classDef.type !in appClasses && R_CLASS.matches(classDef.type)) rClasses += classDef.type
        }
        rClasses += shared.mergedRClasses
        LibraryResourcesRClassNamesFingerprint.method.returnEarly(
            rClasses.map { it.substring(1, it.length - 1).replace('/', '.') }.sorted().joinToString(","),
        )
    }
}
