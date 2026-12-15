package app.leoo0x1.patches.pixelcamera.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.newLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The method [name] of [classDescriptor] with the given smali [parameterTypes].
 *
 * @throws PatchException If the class or the method does not exist, which means the patch
 * does not support the version of the APK.
 */
internal fun mutableMethod(
    classDescriptor: String,
    name: String,
    vararg parameterTypes: String
): MutableMethod = mutableClassDefBy(classDescriptor).methods.firstOrNull { method ->
    method.name == name &&
        (parameterTypes.isEmpty() || method.parameterTypes.map { it.toString() } == parameterTypes.toList())
} ?: throw PatchException("Could not find $classDescriptor->$name(${parameterTypes.joinToString("")})")

/**
 * The body of the method.
 *
 * @throws PatchException If the method has no body, such as a native or abstract method.
 */
internal val MutableMethod.implementationOrThrow: MutableMethodImplementation
    get() = implementation ?: throw PatchException("The method $definingClass->$name has no body.")

/**
 * Makes a void method return immediately without doing anything. The original body stays as
 * unreachable code, which keeps its labels, try blocks and register frame valid.
 */
internal fun MutableMethod.stubVoid() = addInstructions(0, "return-void")

/**
 * Makes a method with a primitive or object return type return 0 or null. The original body
 * stays as unreachable code, which keeps its labels, try blocks and register frame valid.
 */
internal fun MutableMethod.stubReturnValue() {
    val returnInstruction = if (returnType.startsWith("L") || returnType.startsWith("[")) {
        "return-object v0"
    } else {
        "return v0"
    }

    addInstructions(0, "const/4 v0, 0x0\n$returnInstruction")
}

/**
 * Replaces the first `const-string` instruction holding [oldValue] with one holding
 * [newValue], keeping the register the original instruction wrote to.
 */
internal fun MutableMethod.replaceConstString(oldValue: String, newValue: String) {
    val index = implementationOrThrow.instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            (instruction.reference as? StringReference)?.string == oldValue
    }
    if (index < 0) {
        throw PatchException("The method $definingClass->$name has no string \"$oldValue\".")
    }

    val register = getInstruction<OneRegisterInstruction>(index).registerA
    replaceInstruction(index, "const-string v$register, \"$newValue\"")
}

/**
 * Replaces the body with an implicit `ACTION_VIEW` image intent that starts the
 * system image gallery, without a package, data URI or chooser wrapper.
 *
 * Android's resolver then offers every installed image/gallery app with "Just once" /
 * "Always" and remembers the choice. The concrete `image/jpeg` type still matches the
 * same image wildcard filters in the resolver, but AOSP Gallery's
 * `GalleryUtils.determineTypeBits()` only treats the exact image wildcard as
 * photos-only; a concrete type falls through to the all-media view, so videos are
 * listed too.
 *
 * The `startActivity` call is wrapped in a
 * `try/catch (ActivityNotFoundException)` instead of calling `resolveActivity()`:
 * the app's `<queries>` block does not declare `VIEW` for image MIME types, so
 * `resolveActivity()` returns null on Android 11+ even though starting the implicit
 * intent works.
 *
 * Only v0, v1 and p0 are used, so the method's original `.locals` / `.registers`
 * frame stays valid. [successResult] runs when an activity was started and
 * [failResult] runs when no activity handled the intent; both must end with a return.
 */
internal fun MutableMethod.replaceWithGalleryLaunch(
    successResult: String,
    failResult: String,
) {
    val implementation = implementationOrThrow
    val originalSize = implementation.instructions.size

    addInstructions(
        0,
        """
            new-instance v0, Landroid/content/Intent;
            const-string v1, "android.intent.action.VIEW"
            invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
            const-string v1, "image/jpeg"
            invoke-virtual {v0, v1}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;
            iget-object v1, p0, Lmbw;->h:Landroid/app/Activity;
        """
    )

    val setupSize = implementation.instructions.size - originalSize
    val invokeIndex = setupSize

    addInstructions(
        invokeIndex,
        "invoke-virtual {v1, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V"
    )

    val afterInvokeIndex = invokeIndex + 1
    val beforeSuccessSize = implementation.instructions.size
    addInstructions(afterInvokeIndex, successResult)
    val successSize = implementation.instructions.size - beforeSuccessSize
    val catchIndex = afterInvokeIndex + successSize

    addInstructions(
        catchIndex,
        """
            move-exception v0
            $failResult
        """
    )

    implementation.addCatch(
        "Landroid/content/ActivityNotFoundException;",
        newLabel(invokeIndex),
        newLabel(afterInvokeIndex),
        newLabel(catchIndex)
    )
}
