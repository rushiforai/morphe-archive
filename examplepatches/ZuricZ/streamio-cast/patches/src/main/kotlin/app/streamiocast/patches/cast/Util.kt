package app.streamiocast.patches.cast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION_PACKAGE = "app/streamiocast/extension"

/** A class of the extension, as a dex type. */
internal fun extensionType(simpleName: String) = "L$EXTENSION_PACKAGE/$simpleName;"

/** A class of the extension, as a binary name for the manifest. */
internal fun extensionClassName(simpleName: String) = EXTENSION_PACKAGE.replace('/', '.') + "." + simpleName

/** `Lcom/example/Foo$Bar;` to `com.example.Foo$Bar`. */
internal fun javaName(type: String) = type.substring(1, type.length - 1).replace('/', '.')

/** A method's name and descriptor, such as `seek(J)V`, to match it across classes. */
internal fun methodKey(method: MethodReference) = method.name + descriptor(method)

/** A method's descriptor without its name, such as `(J)V`. */
internal fun descriptor(method: MethodReference) =
    method.parameterTypes.joinToString("", "(", ")") + method.returnType

internal fun fieldKey(field: FieldReference) = field.name + ":" + field.type

/** Android R classes, such as `Landroidx/mediarouter/R$string;`. */
internal val R_CLASS = Regex("""/R\$[a-z]+;$""")

/**
 * Makes the extension's `static String name()` in [simpleName] return [value]. The extension reads
 * what the patch found (obfuscated names, the receiver option) through such methods.
 */
internal fun setExtensionString(simpleName: String, name: String, value: String) {
    Fingerprint(
        definingClass = extensionType(simpleName),
        name = name,
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
    ).method.returnEarly(value)
}
