package io.github.michalzembron.patches.googlenews

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

/*
 * Based on sabopura/sabopura-morphe-patches v1.20.0, a rewrite of "Enable CustomTabs" from
 * docbt/patched-up 1.10.0 (both GPLv3).
 *
 * Google News opens an article in Custom Tabs only when its browser picker (an interface with a
 * single `String pick()` method, held by CustomTabsTrampolineActivity) returns a package, and both
 * picker implementations accept only browsers from a server-side allowlist. Every implementation
 * is replaced with the extension, which picks the user's browser. When no browser supports Custom
 * Tabs it returns null, so the app keeps its in-app WebView.
 */

private const val TRAMPOLINE_ACTIVITY =
    "Lcom/google/apps/dots/android/modules/reading/customtabs/CustomTabsTrampolineActivity;"
private const val EXTENSION_CLASS = "Lio/github/michalzembron/extension/googlenews/CustomTabsBrowser;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val STRING_TYPE = "Ljava/lang/String;"

private val Method.isInstance get() = !AccessFlags.STATIC.isSet(accessFlags)

/** The single instance method of an interface such as `String pick()`, or null. */
private val ClassDef.singleInterfaceMethod: Method?
    get() = methods.filter { it.isInstance }.singleOrNull()
        ?.takeIf { AccessFlags.INTERFACE.isSet(accessFlags) }

private fun Method.isStringGetter() = returnType == STRING_TYPE && parameterTypes.isEmpty()

@Suppress("unused")
val googleNewsCustomTabsPatch = patch(
    name = "Enable CustomTabs",
    description = "Opens articles in your default browser through Custom Tabs instead of the in-app " +
        "WebView, so the browser's ad blocking and extensions apply.",
) {
    compatibleWith(GOOGLE_NEWS)
    extendWith("extensions/googlenews.mpe")

    execute {
        val picker = findBrowserPicker()
        val pickMethodName = picker.singleInterfaceMethod!!.name

        val implementations = buildList {
            classDefForEach { if (picker.type in it.interfaces) add(it) }
        }
        if (implementations.isEmpty()) throw PatchException("No implementation of browser picker ${picker.type}")

        implementations.forEach { replacePick(it, pickMethodName) }
        logger.info("Custom Tabs: picker ${picker.type}, replaced ${implementations.joinToString { it.type }}")
    }
}

/** The browser picker interface, found through the field CustomTabsTrampolineActivity holds it in. */
private fun findBrowserPicker(): ClassDef {
    val pickers = classDefBy(TRAMPOLINE_ACTIVITY).fields
        .filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
        .mapNotNull { classDefByOrNull(it.type) }
        .filter { it.singleInterfaceMethod?.isStringGetter() == true }
        .distinctBy { it.type }
    return pickers.singleOrNull()
        ?: throw PatchException("Expected one browser picker in $TRAMPOLINE_ACTIVITY, found ${pickers.map { it.type }}")
}

/** Makes [implementation]'s `pick()` return the browser the extension chooses from the picker's Context. */
private fun replacePick(implementation: ClassDef, pickMethodName: String) {
    val type = implementation.type
    val contextField = implementation.fields
        .singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == CONTEXT_TYPE }
        ?: throw PatchException("Browser picker $type has no single Context field")
    val pick = mutableClassDefBy(implementation).methods
        .singleOrNull { it.name == pickMethodName && it.isStringGetter() && it.implementation != null }
        ?: throw PatchException("Browser picker $type has no $pickMethodName()")
    // v0 must be a local register, not `this`.
    if (pick.implementation!!.registerCount < 2) throw PatchException("$type->$pickMethodName() has no free register")

    pick.addInstructions(
        0,
        """
            iget-object v0, p0, $type->${contextField.name}:$CONTEXT_TYPE
            invoke-static { v0 }, $EXTENSION_CLASS->getPackageName($CONTEXT_TYPE)$STRING_TYPE
            move-result-object v0
            return-object v0
        """,
    )
}
