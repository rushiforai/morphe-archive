package semicoloncolonel.mobilestream.patches.foxnews.shared

import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Fox News 5.55.0 is the first version that R8 obfuscates. Models, views, and
// Android components keep their names, but helpers and view models do not, and
// small private methods are inlined into their callers. Hooks whose names are
// gone are found by the strings, types, and calls in their code instead.

private fun Method.references(): List<Reference> =
    implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference } ?: emptyList()

internal fun Method.loadsString(matches: (String) -> Boolean) =
    references().any { it is StringReference && matches(it.string) }

internal fun Method.loadsString(value: String) = loadsString { it == value }

internal fun Method.calls(definingClass: String, name: String) =
    references().any { it is MethodReference && it.definingClass == definingClass && it.name == name }

internal fun Method.readsField(definingClass: String, name: String) =
    references().any { it is FieldReference && it.definingClass == definingClass && it.name == name }
