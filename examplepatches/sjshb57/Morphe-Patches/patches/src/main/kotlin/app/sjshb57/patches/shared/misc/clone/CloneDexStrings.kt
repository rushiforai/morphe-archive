package app.sjshb57.patches.shared.misc.clone

import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal fun renameClonePackageStrings(originalPackage: String, clonePackage: String) {
    replaceStrings(string(originalPackage) to clonePackage)

    val classes = mutableListOf<String>()
    classDefForEach { clazz ->
        if (clazz.staticFields.any { (it.initialValue as? StringEncodedValue)?.value == originalPackage }) {
            classes += clazz.type
        }
    }
    classes.forEach { type ->
        mutableClassDefBy(type).staticFields.forEach { field ->
            val value = field.initialValue as? MutableStringEncodedValue
            if (value?.value == originalPackage) value.setValue(clonePackage)
        }
    }
}
