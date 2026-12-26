package app.zen.patches

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Приложение «Дзен» (ru.zen.android). Патчи проверены на 26.12.2, 26.12.1, 26.12.0 и 26.11.2. */
val ZEN_COMPATIBILITY = Compatibility(
    name = "Дзен",
    packageName = "ru.zen.android",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x000000,
    targets = listOf(
        // Проверенные версии: Morphe Manager не показывает предупреждение «Неподдерживаемая версия».
        AppTarget(version = "26.12.2"),
        AppTarget(version = "26.12.1"),
        AppTarget(version = "26.12.0"),
        AppTarget(version = "26.11.2"),
        // Остальные версии не проверялись: перед патчингом будет предупреждение.
        AppTarget(version = null, isExperimental = true),
    ),
)

/** Совпадение по имени исходного файла (оно не обфусцируется R8, в отличие от имён классов). */
internal fun sourceFile(name: String): (Method, ClassDef) -> Boolean =
    { _, classDef -> classDef.sourceFile == name }

internal fun Method.indexOfMethodCall(definingClass: String, name: String): Int =
    instructions.indexOfFirst {
        val ref = it.getReference<MethodReference>()
        ref != null && ref.definingClass == definingClass && ref.name == name
    }

internal fun Method.indexOfString(value: String): Int =
    instructions.indexOfFirst { it.getReference<StringReference>()?.string == value }

internal fun FieldReference.smali() = "$definingClass->$name:$type"

internal fun fail(message: String): Nothing = throw PatchException(message)
