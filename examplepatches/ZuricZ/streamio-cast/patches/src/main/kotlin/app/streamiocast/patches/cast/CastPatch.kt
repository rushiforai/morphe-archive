package app.streamiocast.patches.cast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.streamiocast.patches.shared.Constants.COMPATIBILITY_STREMIO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.util.logging.Logger

private const val EXTENSION_RESOURCE = "/extensions/extension.mpe"
private val CAST_HOOK = extensionType("CastHook")
private val CAST_BUTTON = extensionType("CastButton")

private val logger = Logger.getLogger("app.streamiocast.patches.cast.CastPatch")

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
    description = "Adds a cast button to Stremio's player that plays the video, with its subtitles, on a " +
        "Chromecast or a DLNA TV, and a remote control screen. If the button cannot be added (another Stremio version), " +
        "casting opens in place of the external player instead, with \"Play in external player\" on.",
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
        setExtensionString("CastConfig", "receiverId", receiverId!!)

        // 1. The cast button in Stremio's control bar, fed by Stremio's player interface.
        hookApplication()
        val stremioPlayer = StremioPlayerHooks.apply(appClasses).orEmpty()
        val barButton = ControlBarButtonHook.apply(appClasses).orEmpty()
        setExtensionString("CastConfig", "stremioPlayer", stremioPlayer)
        setExtensionString("CastConfig", "barButton", barButton)

        // 2. Only without the cast button: send the external player intent to CastActivity, so that
        // casting is still possible. With the button, the external player stays Stremio's own.
        if (stremioPlayer.isEmpty() || barButton.isEmpty()) {
            logger.info("No cast button, so casting opens in place of the external player")
            hookExternalPlayer()
        } else {
            logger.info("Cast button added, so the external player is left as it is")
        }

        // 3. Members that extension code needs in app classes that R8 shrank (see SharedClasses).
        val shared = SharedClasses.fix(appClasses, EXTENSION_RESOURCE)

        // 4. R classes for LibraryResources to set at runtime: those that came with the extension,
        // and the app's R classes that got fields for the extension in step 3.
        val rClasses = ArrayList<String>()
        classDefForEach { classDef ->
            if (classDef.type !in appClasses && R_CLASS.containsMatchIn(classDef.type)) rClasses += classDef.type
        }
        rClasses += shared.mergedRClasses
        setExtensionString("LibraryResources", "rClassNames", rClasses.map(::javaName).sorted().joinToString(","))
    }
}

/** Passes every intent of the external player contract through `CastHook.wrap`. */
private fun hookExternalPlayer() = ExternalPlayerIntentFingerprint.method.apply {
    val returns = implementation!!.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
    if (returns.isEmpty()) throw PatchException("No return-object in the external player contract")

    returns.asReversed().forEach { index ->
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        addInstructionsAtControlFlowLabel(
            index,
            """
                invoke-static/range { v$register .. v$register }, $CAST_HOOK->wrap(Landroid/content/Intent;)Landroid/content/Intent;
                move-result-object v$register
            """,
        )
    }

    val contextRegister = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
    addInstructions(
        0,
        "invoke-static/range { $contextRegister .. $contextRegister }, $CAST_HOOK->onCreateIntent(Landroid/content/Context;)V",
    )
}

/**
 * Calls `CastButton.onApplicationCreate` at the start of the Application's onCreate (named in the
 * manifest, so R8 kept it), adding onCreate if the class does not override it.
 */
private fun hookApplication() {
    val type = applicationClassType
    if (type == null || classDefByOrNull(type) == null) {
        logger.warning("Cast button: no Application class ($type), so no cast button in the player")
        return
    }
    val application = mutableClassDefBy(type)
    val call = "invoke-static/range { p0 .. p0 }, $CAST_BUTTON->onApplicationCreate(Landroid/app/Application;)V"
    val onCreate = application.methods.firstOrNull { methodKey(it) == "onCreate()V" }
    if (onCreate?.implementation != null) {
        onCreate.addInstructions(0, call)
        return
    }
    application.methods += ImmutableMethod(
        type, "onCreate", emptyList(), "V", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(1),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-super { p0 }, ${application.superclass}->onCreate()V
                $call
                return-void
            """,
        )
    }
}
