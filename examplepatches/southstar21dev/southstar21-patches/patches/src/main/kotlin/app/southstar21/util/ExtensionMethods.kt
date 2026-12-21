package app.southstar21.util

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

/**
 * The extension's method [name] of [definingClass]: a stub that returns a default until a patch
 * puts its own code first (a bridge to the app's obfuscated code, a value from an option...).
 */
fun extensionMethod(
    definingClass: String,
    name: String,
    returnType: String,
    parameters: List<String> = listOf(),
) = Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = returnType,
    parameters = parameters,
)

/**
 * Every patch's extension class has a `public static boolean isIncluded()` returning false.
 * Calling this from the patch makes it return true, so the patch shows up in the
 * southstar21 Patches menu and its code runs.
 */
context(_: BytecodePatchContext)
fun markExtensionIncluded(extensionClass: String) {
    extensionMethod(extensionClass, "isIncluded", "Z").method.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )
}
