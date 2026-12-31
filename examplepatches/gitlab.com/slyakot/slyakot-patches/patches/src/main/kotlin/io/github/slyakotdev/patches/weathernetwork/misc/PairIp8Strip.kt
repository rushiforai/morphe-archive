package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val PAIRIP8_RESTORER =
    "Lio/github/slyakotdev/extension/weathernetwork/PairipRestorerV8;"

internal fun applyPairIp8Strip() {
    // Remove PairIP's manifest hooks. MainApplication is the real app class
    // (com.pairip.application.Application only extends it to run SignatureCheck
    // and the license check).
    resourceXml("AndroidManifest.xml").use { manifest ->
        val application = manifest.elements("application").first()
        check(application.attribute("android:name") == "com.pairip.application.Application") {
            "Unexpected application class: ${application.attribute("android:name")}"
        }
        application.setAttribute("android:name", "com.pelmorex.gap.MainApplication")
        manifest.elements("activity")
            .filter { it.attribute("android:name") == "com.pairip.licensecheck.LicenseActivity" }
            .toList()
            .forEach { it.remove() }
        manifest.elements("provider")
            .filter { it.attribute("android:name") == "com.pairip.licensecheck.LicenseContentProvider" }
            .toList()
            .forEach { it.remove() }
    }

    // Keep a no-op libpairipcore.so so the DT_NEEDED imports of libreactnative
    // and libhermesvm still resolve; their DT_INIT calls ExecuteProgram, which
    // the stub exports as a no-op. The `.data` blocks those DT_INIT programs
    // would decrypt are patched directly into the libraries.
    resourceFile("lib/arm64-v8a/libpairipcore.so")
        .writeBytes(PairipNativeLibraryPatcher.pairipcoreStub())
    for ((libraryName, patchResource) in PairIp8NativePatcher.libraries) {
        PairIp8NativePatcher.patch(
            resourceFile("lib/arm64-v8a/$libraryName"),
            patchResource,
        )
    }

    // Neutralise the PairIP Java entry points.
    mutableClassDefBy("Lcom/pairip/VMRunner;").apply {
        methods.single { it.name == "<clinit>" }.returnEarly()
        methods.single { it.name == "invoke" }.returnEarly(null as Void?)
    }
    mutableClassDefBy("Lcom/pairip/licensecheck/LicenseClient;").apply {
        methods.filter { it.name == "checkLicense" || it.name == "initializeLicenseCheck" }
            .forEach { it.returnEarly() }
    }
    mutableClassDefByOrNull("Lcom/pairip/application/Application;")?.let { application ->
        application.virtualMethods
            .filter { it.name == "attachBaseContext" }
            .forEach { it.returnEarly() }
    }

    // Restore the 1,464 PairIP-hidden strings in place of the PairIP startup VM.
    val launch = mutableClassDefBy("Lcom/pairip/StartupLauncher;")
        .methods.single { it.name == "launch" }
    val invokeIndex = launch.implementation!!.instructions.indexOfFirst { instruction ->
        (instruction as? ReferenceInstruction)?.reference?.toString() == VMRUNNER_INVOKE
    }
    check(invokeIndex >= 0) { "Could not find VMRunner.invoke in StartupLauncher.launch" }
    launch.replaceInstruction(
        invokeIndex,
        "invoke-static {}, $PAIRIP8_RESTORER->restore()V",
    )

    // Inline the real bodies of the methods PairIP wrapped in hidden-dex
    // reflection trampolines (see PairIp8Trampolines.kt).
    for (spec in pairIp8Trampolines) {
        val classDef = mutableClassDefBy(spec.className)
        val candidates = classDef.methods.filter { method ->
            method.name == spec.methodName &&
                method.parameterTypes.map { it.toString() } == spec.parameterTypes &&
                method.returnType == spec.returnType
        }
        check(candidates.size == 1) {
            "Expected one ${spec.methodName} in ${spec.className}, found ${candidates.size}"
        }
        val method = candidates.single()
        method.setAddedLocalRegisters(spec.extraLocalRegisters)
        val body = PairIp8NativePatcher.bundled(spec.resource)
            .bufferedReader()
            .use { it.readText() }
        val instructionCount = method.implementation?.instructions?.count() ?: 0
        if (instructionCount > 0) {
            method.removeInstructions(0, instructionCount)
        }
        method.addInstructions(0, body)
        spec.catchType?.let { catchType ->
            val implementation = method.implementation
                ?: error("Method ${spec.className}.${spec.methodName} has no implementation")
            implementation.addCatch(
                catchType,
                implementation.newLabelForIndex(spec.tryStartIndex),
                implementation.newLabelForIndex(spec.tryEndIndex),
                implementation.newLabelForIndex(spec.catchHandlerIndex),
            )
        }
    }

    // Replace the remaining 20 VMRunner wrappers with their reconstructed bodies.
    for (spec in pairIp8VirtualizedMethods) {
        val classDef = mutableClassDefBy(spec.className)
        val method = if (spec.methodName != null) {
            val candidates = classDef.methods.filter { candidate ->
                candidate.name == spec.methodName &&
                    candidate.parameterTypes.map { it.toString() } == spec.parameterTypes &&
                    candidate.returnType == spec.returnType
            }
            check(candidates.size == 1) {
                "Expected one ${spec.methodName} in ${spec.className}, found ${candidates.size}"
            }
            candidates.single()
        } else {
            val candidates = classDef.methods.filter { candidate ->
                candidate.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference?.toString() == VMRUNNER_INVOKE
                } == true
            }
            check(candidates.size == 1) {
                "Expected one VMRunner method in ${spec.className}, found ${candidates.size}"
            }
            candidates.single()
        }
        val instructionCount = method.implementation?.instructions?.count() ?: 0
        if (instructionCount > 0) {
            method.removeInstructions(0, instructionCount)
        }
        val body = PairIp8NativePatcher.bundled(spec.resource)
            .bufferedReader()
            .use { it.readText() }
        method.addInstructions(0, body)
        spec.catchType?.let { catchType ->
            val implementation = method.implementation
                ?: error("Method ${spec.className} has no implementation")
            implementation.addCatch(
                catchType,
                implementation.newLabelForIndex(spec.tryStartIndex),
                implementation.newLabelForIndex(spec.tryEndIndex),
                implementation.newLabelForIndex(spec.catchHandlerIndex),
            )
        }
    }
}

private fun MutableMethod.setAddedLocalRegisters(extra: Int) {
    if (extra <= 0) return
    val implementation = implementation ?: error("Method $name has no implementation")
    val setter = implementation.javaClass.getDeclaredMethod(
        "setAddedRegisterCount",
        Int::class.javaPrimitiveType,
    )
    setter.isAccessible = true
    setter.invoke(implementation, extra)
}
