package dev.jason.gboardpatches.patches.gboard.features.ocr

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.GboardFieldTarget
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Gboard 18.8.1 OCR targets.
 *
 * The open-source Play Services text-recognition plumbing Gboard embeds was re-obfuscated, but its
 * shape is unchanged, so every entry below is anchored on a signature rather than on the old name:
 *
 * | 18.6.3                    | 18.8.1                        | role                                  |
 * | ------------------------- | ----------------------------- | ------------------------------------- |
 * | `Laaby;` / `Laabb;`       | `Lbaks;` / `Lbaje;`           | OCR module descriptor + interface     |
 * | `Laabn;`                  | `Lbajx;`                      | non-Latin thin recogniser             |
 * | `Laabt;`                  | `Lbakk;`                      | TextRecognizer holding the request    |
 * | `Lzer;->a`                | `Lbaki;->a`                   | module request builder                |
 * | `Lkzf;`                   | `Lxli;`                       | one requested optional module         |
 * | `Llgl;`/`Lquw;`/`Llfv;`   | (dropped)                     | Play Core install plumbing            |
 * | `Lzey;`                   | `Lazjo;`                      | ML Kit context singleton              |
 * | `Lliv;`                   | `Lyaz;`                       | Play Core module loader / availability |
 * | `Lliu;`                   | `Lyay;`                       | Play Core version policy              |
 * | `Llii;`                   | `Lyak;`                       | `IObjectWrapper` around a Context     |
 * | `Laabe;` / `Laabd;`       | `Lbajh;` / `Lbajg;`           | recogniser creator / recogniser stub  |
 * | `Lejy;`                   | `Lhrd;`                       | generated AIDL stub base              |
 * | `Leka;`                   | `Lhrf;`                       | generated AIDL parcel helpers         |
 * | `Laabj;`                  | `Lbajq;`                      | optional module payload               |
 * | `Llxk;`                   | `Lzdv;`                       | Play Services `Task`                  |
 *
 * The Play Core install plumbing (`Llgl;` &co. in 18.6.3) is no longer asserted: the runtime reaches
 * it only from the settings sheet's module download and the request shape moved into `Lazjz;`. The
 * anchors kept here are exactly the ones the extension resolves reflectively.
 */
internal object GboardOcrPatchTargets {
    // com.google.android.gms.tasks.Task: `l(Lzdk;)V` is the listener registration, `i` its executor
    // overload. Same shape as 18.6.3's `Llxk;->l(Llxd;)V` with the listener interface renamed.
    val taskCompletionListener = GboardMethodTarget("Lzdv;", "l", listOf("Lzdk;"), "V")
    val taskCompletionBridge = GboardMethodTarget(
        "Lzdv;", "i", listOf("Ljava/util/concurrent/Executor;", "Lzdk;"), "V"
    )

    internal fun requireTaskCompletionRegistration(owner: MutableClass) {
        val method = taskCompletionListener.resolve(owner)
        check(owner.accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value))
        check(method.accessFlags == AccessFlags.PUBLIC.value) { "Expected public task registration" }
        taskCompletionBridge.resolve(owner)
    }

    fun preflight(context: BytecodePatchContext) {
        // Injection sites: the six module descriptor getters, the two module request builders and
        // the non-Latin thin recogniser init.
        listOf(configLabel, languageHint, loggingLibrary, optionalModuleName, moduleId,
            moduleAvailability, optionalModuleBuilder, moduleManagerRequest, thinRecognizerInit,
        ).forEach { it.resolve(context) }

        // Reflection anchors of dev.jason.gboardpatches.extension.ocr.GboardOcrRuntime.
        listOf(
            GboardMethodTarget("Lxli;", "<init>", listOf("Ljava/lang/String;", "I", "J", "Z"), "V"),
            GboardMethodTarget("Lazjo;", "b", emptyList(), "Lazjo;"),
            GboardMethodTarget("Lazjo;", "a", emptyList(), "Landroid/content/Context;"),
            GboardMethodTarget("Lyaz;", "a", listOf("Landroid/content/Context;", "Ljava/lang/String;"), "I"),
            GboardMethodTarget("Lyaz;", "d", listOf("Landroid/content/Context;", "Lyay;", "Ljava/lang/String;"), "Lyaz;"),
            GboardMethodTarget("Lyaz;", "c", listOf("Ljava/lang/String;"), "Landroid/os/IBinder;"),
            GboardMethodTarget("Lyak;", "<init>", listOf("Ljava/lang/Object;"), "V"),
            GboardMethodTarget("Lbajh;", "<init>", listOf("Landroid/os/IBinder;"), "V"),
            GboardMethodTarget("Lbajg;", "<init>", listOf("Landroid/os/IBinder;"), "V"),
            GboardMethodTarget("Lhrd;", "a", emptyList(), "Landroid/os/Parcel;"),
            GboardMethodTarget("Lhrd;", "J", listOf("I", "Landroid/os/Parcel;"), "Landroid/os/Parcel;"),
            GboardMethodTarget("Lhrd;", "K", listOf("I", "Landroid/os/Parcel;"), "V"),
            GboardMethodTarget("Lhrf;", "d", listOf("Landroid/os/Parcel;", "Landroid/os/IInterface;"), "V"),
            GboardMethodTarget("Lhrf;", "c", listOf("Landroid/os/Parcel;", "Landroid/os/Parcelable;"), "V"),
            GboardMethodTarget("Lbajq;", "<init>", listOf("Ljava/lang/String;", "Ljava/lang/String;",
                "Ljava/lang/String;", "Z", "I", "Ljava/lang/String;", "Z"), "V"),
            GboardMethodTarget("Lbajx;", "c", emptyList(), "V"),
            GboardMethodTarget("Lzdv;", "g", emptyList(), "Z"),
            GboardMethodTarget("Lzdv;", "e", emptyList(), "Ljava/lang/Object;"),
            GboardMethodTarget("Lzdv;", "d", emptyList(), "Ljava/lang/Exception;"),
        ).forEach { it.resolve(context) }
        listOf(
            GboardFieldTarget("Lbajx;", "a", "Landroid/content/Context;"),
            GboardFieldTarget("Lbajx;", "b", "Lbaje;"),
            GboardFieldTarget("Lbajx;", "f", "Lbajg;"),
            GboardFieldTarget("Lyaz;", "b", "Lyay;"),
            GboardFieldTarget("Lxli;", "a", "Ljava/lang/String;"),
        ).forEach { it.resolve(context) }
        check(context.mutableClass("Lbajh;").superclass == "Lhrd;")
        check(context.mutableClass("Lbajg;").superclass == "Lhrd;")
        check("Lbaje;" in context.mutableClass("Lbaks;").interfaces)
        requireTaskCompletionRegistration(context.mutableClass("Lzdv;"))
    }

    val configLabel = method("b", "Ljava/lang/String;")
    val languageHint = method("c", "Ljava/lang/String;")
    val loggingLibrary = method("d", "Ljava/lang/String;")
    val optionalModuleName = method("e", "Ljava/lang/String;")
    val moduleId = method("f", "Ljava/lang/String;")
    val moduleAvailability = method("g", "Z")

    val optionalModuleBuilder = GboardMethodTarget(
        classType = "Lbaki;",
        name = "a",
        parameterTypes = listOf("Lbaje;"),
        returnType = "[Lxli;",
    )
    val moduleManagerRequest = GboardMethodTarget(
        classType = "Lbakk;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "[Lxli;",
    )
    val thinRecognizerInit = GboardMethodTarget(
        classType = "Lbajx;",
        name = "b",
        parameterTypes = emptyList(),
        returnType = "V",
    )

    private fun method(name: String, returnType: String) = GboardMethodTarget(
        classType = "Lbaks;",
        name = name,
        parameterTypes = emptyList(),
        returnType = returnType,
    )
}
