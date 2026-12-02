package io.github.kubkain.patches.rutube.subscription

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

/**
 * Getter for the client-side subscription flag.
 *
 * In 31.14.2 this is `Lsp0/b;->e()Z`, a two-instruction accessor on an otherwise
 * obfuscated Kotlin data class:
 *
 *     iget-boolean v0, p0, Lsp0/b;->hasSubscription:Z
 *     return v0
 *
 * The class and method names are minified, but the *field* name is not, so the field
 * does the anchoring rather than the class. Only one class in the app has a field by
 * this name.
 *
 * That class also touches the field in `equals`, `hashCode` and `toString` (the usual
 * data-class boilerplate), so the fingerprint also pins the accessor shape: boolean
 * return, no parameters. `equals` takes an Object, `hashCode` returns an int and
 * `toString` returns a String, so not one of them can match by accident.
 */
object HasSubscriptionFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            name = "hasSubscription",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
)
