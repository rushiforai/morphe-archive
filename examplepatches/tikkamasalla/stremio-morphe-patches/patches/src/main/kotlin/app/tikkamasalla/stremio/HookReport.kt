package app.tikkamasalla.stremio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.util.logging.Logger

/** Morphe prints loggers below "app.morphe" only; any other name is dropped without a word. */
@PublishedApi
internal val hookLog: Logger = Logger.getLogger("app.morphe.patches.stremio")

/** The extension's list of features without a hook, read at app start and by the Mod settings screen. */
private object InactiveFeaturesStub : Fingerprint(
    definingClass = "Lapp/tikkamasalla/stremio/introskip/HookStatus;",
    name = "inactive",
    parameters = listOf(),
)

/**
 * Runs one hook. A hook that does not fit this Stremio version is logged and gives null, so the rest of the patch
 * still applies. Most features have another hook for other versions: when none landed, the caller says [inactive].
 */
inline fun <T : Any> tryHook(what: String, hook: () -> T): T? = try {
    hook()
} catch (e: Exception) {
    hookLog.info("hook not in this Stremio version: $what (${e.message ?: e.javaClass.simpleName})")
    null
}

/** Reports a feature that does not work in this Stremio version: a warning while patching, and an entry in the app's own list. */
fun BytecodePatchContext.inactive(feature: String) {
    val list = InactiveFeaturesStub.method
    val text = ((list.implementation!!.instructions.first() as ReferenceInstruction).reference as StringReference).string
    if (feature in text.split("; ")) return
    hookLog.warning("NOT AVAILABLE on Stremio ${packageMetadata.versionName}: $feature")
    // Built directly: a name pasted into smali text would need escaping, and a wrong one would abort the patch.
    val all = ImmutableStringReference(if (text.isEmpty()) feature else "$text; $feature")
    list.replaceInstruction(0, BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 0, all))
}
