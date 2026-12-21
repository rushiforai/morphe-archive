package app.bigyank.patches.shealth

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal const val SAMSUNG_ACCOUNT_PACKAGE = "com.osp.app.signin"
internal const val DUMMY_ACCOUNT_PACKAGE = "com.notsamsung.dummy"

/**
 * Replaces every `com.osp.app.signin` occurrence in dex.
 *
 * Const-strings (including prefixed strings such as `com.osp.app.signin:action`
 * and `const-string/jumbo`) go through the patcher's one-pass [replaceStrings]
 * with a CONTAINS filter. Static field defaults — which replaceStrings does not
 * touch, e.g. `Util.SAMSUNG_ACCOUNT_TYPE` — are swept separately.
 */
internal fun replaceSigninPackageInDex() {
    replaceStrings(string(SAMSUNG_ACCOUNT_PACKAGE, StringComparisonType.CONTAINS) to DUMMY_ACCOUNT_PACKAGE)
    replaceSigninStaticFieldDefaults()
}

private fun replaceSigninStaticFieldDefaults() {
    classDefForEach { classDef ->
        val fields = classDef.fields.mapNotNull { field ->
            val initial = field.initialValue as? StringEncodedValue ?: return@mapNotNull null
            if (SAMSUNG_ACCOUNT_PACKAGE !in initial.value) return@mapNotNull null
            field to initial.value.replace(SAMSUNG_ACCOUNT_PACKAGE, DUMMY_ACCOUNT_PACKAGE)
        }
        if (fields.isEmpty()) return@classDefForEach

        val mutableClass = mutableClassDefBy(classDef)
        fields.forEach { (field, newValue) ->
            val mutableField = mutableClass.fields.firstOrNull { candidate ->
                candidate.name == field.name && candidate.type == field.type
            } ?: throw PatchException(
                "Signin package replace: field ${field.name} missing from mutable ${classDef.type}",
            )
            val encoded = mutableField.getInitialValue() as? MutableStringEncodedValue
                ?: throw PatchException(
                    "Signin package replace: field ${classDef.type}->${field.name} has no mutable string initial value",
                )
            encoded.setValue(newValue)
        }
    }
}
