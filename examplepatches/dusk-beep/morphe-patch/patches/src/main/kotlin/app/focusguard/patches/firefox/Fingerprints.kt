package app.focusguard.patches.firefox

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * GeckoView's `WebExtensionController`.
 *
 * GeckoView requires embedders to keep its classes and members readable in every build that uses
 * it, and its consumer rules enforce that in Firefox. Firefox 162 is the first release that
 * obfuscates everything else with R8: it removed `-dontobfuscate` and now keeps only Fenix,
 * GeckoView and a few other classes readable, which renamed all mozilla-components classes, fields
 * and methods, including the engine class that owns the WebExtension management methods these
 * fingerprints target. The kept GeckoView API is therefore used as the anchor that locates the
 * renamed code in every Firefox version, obfuscated or not.
 */
internal const val GECKOVIEW_EXTENSION_CONTROLLER = "Lorg/mozilla/geckoview/WebExtensionController;"

/**
 * GeckoView's `GeckoResult.OnExceptionListener` interface, also kept readable by the GeckoView
 * consumer rules. The Firefox engine registers an instance of it on the GeckoResult of uninstalling
 * a WebExtension, and that listener reads the extension's id field, which locates the id field even
 * in builds where R8 renamed the WebExtension class and its fields.
 */
internal const val GECKOVIEW_EXCEPTION_LISTENER =
    "Lorg/mozilla/geckoview/GeckoResult\$OnExceptionListener;"

/**
 * The Firefox engine method that disables a WebExtension: `GeckoEngine.disableWebExtension(ext,
 * source, onSuccess, onError)` and its renamed forms.
 *
 * The method is matched by what it does, calling GeckoView's `WebExtensionController.disable`, and
 * by the mozilla-components API contract it implements, returning void. Neither the defining class
 * nor the method name is declared: Firefox 160 names them `GeckoEngine` and `disableWebExtension`,
 * but Firefox 162 renames both with R8 obfuscation. Everything the injected guard needs (the
 * extension parameter, the error callback, register numbers) is derived from the matched method and
 * verified by the patch before anything is modified.
 */
internal object DisableWebExtensionFingerprint :
    Fingerprint(
        returnType = "V",
        filters =
            listOf(
                methodCall(
                    definingClass = GECKOVIEW_EXTENSION_CONTROLLER,
                    name = "disable",
                ),
            ),
    )

/**
 * The Firefox engine method that uninstalls a WebExtension: `GeckoEngine.uninstallWebExtension(ext,
 * onSuccess, onError)` and its renamed forms.
 *
 * See [DisableWebExtensionFingerprint]: the method is matched through the kept GeckoView
 * `WebExtensionController.uninstall` call it makes, not through names R8 may have renamed.
 */
internal object UninstallWebExtensionFingerprint :
    Fingerprint(
        returnType = "V",
        filters =
            listOf(
                methodCall(
                    definingClass = GECKOVIEW_EXTENSION_CONTROLLER,
                    name = "uninstall",
                ),
            ),
    )

/**
 * The Firefox engine method that grants or revokes private browsing access to a WebExtension:
 * `GeckoEngine.setAllowedInPrivateBrowsing(ext, allowed, onSuccess, onError)` and its renamed
 * forms.
 *
 * See [DisableWebExtensionFingerprint]: the method is matched through the kept GeckoView
 * `WebExtensionController.setAllowedInPrivateBrowsing` call it makes, not through names R8 may have
 * renamed.
 */
internal object SetAllowedInPrivateBrowsingFingerprint :
    Fingerprint(
        returnType = "V",
        filters =
            listOf(
                methodCall(
                    definingClass = GECKOVIEW_EXTENSION_CONTROLLER,
                    name = "setAllowedInPrivateBrowsing",
                ),
            ),
    )

/**
 * The exception listener the Firefox engine registers on the GeckoResult of uninstalling a
 * WebExtension: `onException(exception)`.
 *
 * GeckoView declares the listener interface as `OnExceptionListener<V>`, whose method
 * `onException(Throwable)` returns a `GeckoResult<V>`, so it erases to
 * `onException(Ljava/lang/Throwable;)Lorg/mozilla/geckoview/GeckoResult;` in every Firefox build:
 * the erased return type is GeckoView's own result class, never the `Object` of the type
 * parameter. The fingerprint declares exactly that erased shape; with `Ljava/lang/Object;` it
 * matched no listener in any Firefox version, and the patch aborted with "Firefox has no
 * exception listener that reads the id of a WebExtension".
 *
 * The listener reports the failure through the engine's error callback, and to pass the add-on
 * id to it, it reads the id field of the WebExtension being uninstalled. That read is the only
 * place the patch can observe which field of the WebExtension class is the id when R8 renamed
 * them all, so this fingerprint resolves it. The id must not be guessed from the remaining String
 * fields of the class, because the class declares more than one (the id and the update URL).
 *
 * More than one listener can match: Firefox reads the same id field in the exception listener of
 * updating a WebExtension as well. That is expected, and the patch verifies all matches read the
 * same String field of the same class. The listener itself is a compiler generated class named
 * `GeckoEngine$$ExternalSyntheticLambda1` in Firefox 160 and renamed in obfuscated builds, so like
 * the target methods it is matched by what it implements and reads, not by its name.
 */
internal object UninstallErrorListenerFingerprint :
    Fingerprint(
        // The class implementing GeckoView's kept listener interface, not the interface itself.
        interfaces = listOf(GECKOVIEW_EXCEPTION_LISTENER),
        name = "onException",
        parameters = listOf("Ljava/lang/Throwable;"),
        returnType = "Lorg/mozilla/geckoview/GeckoResult;",
        filters =
            listOf(
                fieldAccess(
                    // The id field is declared on the WebExtension class of the matched uninstall
                    // method, whose first parameter carries it. The lambda is evaluated when this
                    // fingerprint is matched, after the uninstall method is matched.
                    definingClass = {
                      UninstallWebExtensionFingerprint.method.parameters.first().type
                    },
                    type = "Ljava/lang/String;",
                    opcode = Opcode.IGET_OBJECT,
                ),
            ),
    )
