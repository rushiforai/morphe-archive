package app.morphe.patches.util

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException

/**
 * Checking that a call injected into the app can actually reach what it names.
 *
 * <p>A call is resolved by its **exact** descriptor. Naming a parameter after the type of the
 * register being handed over rather than after the type the extension declares therefore asks
 * for a method that is not there — and nothing catches it: the Kotlin compiles, the extension
 * compiles, the smali assembles, the patch applies, and the class verifies. It throws
 * `NoSuchMethodError` the first time the instruction is reached, which is on a device.
 *
 * <p>That shipped once. `syncUpActionsPatch` asked for
 * `perform(Landroidx/fragment/app/FragmentActivity; I)Z` where the extension declares
 * `perform(Landroid/app/Activity; I)Z`, and because the hook is the first instruction of the one
 * method every action in the app goes through, **every** action stopped working — Sync's own
 * included. A `NoSuchMethodError` is an `Error`, so Sync's own `catch (Exception)` around the
 * tap did not even log it.
 *
 * <p>Checked here instead, where it is a patch failure naming the two descriptors.
 */
internal fun BytecodePatchContext.requireExtensionMethod(call: String) {
    val of = Regex("""^(L[\w/$;]+;)->([\w<>$]+)\(([^)]*)\)(.+)$""").matchEntire(call.trim())
        ?: throw PatchException("Not a method descriptor to check: $call")
    val (owner, named, parameters, returns) = of.destructured

    // Whatever the smali is written with, compared without it: the assembler does not care
    // whether the parameters are spaced apart and neither should this.
    fun String.bare() = replace(" ", "")
    val wanted = "$named(${parameters.bare()})${returns.bare()}"

    val extension = classDefByOrNull(owner)
        ?: throw PatchException("$owner is not in the app, so $wanted cannot be called")

    val found = extension.methods.map { method ->
        "${method.name}(${method.parameters.joinToString("")})${method.returnType}"
    }
    if (wanted in found) return

    val sameName = found.filter { it.substringBefore('(') == named }
    throw PatchException(
        "$owner declares no $wanted. " +
                if (sameName.isEmpty()) {
                    "It declares nothing called $named at all."
                } else {
                    "It declares $sameName — the descriptor has to be the one the extension " +
                            "declares, not the type of the register being handed over."
                },
    )
}

/** The same, for every call a patch is about to inject. */
internal fun BytecodePatchContext.requireExtensionMethods(vararg calls: String) =
    calls.forEach { requireExtensionMethod(it) }
