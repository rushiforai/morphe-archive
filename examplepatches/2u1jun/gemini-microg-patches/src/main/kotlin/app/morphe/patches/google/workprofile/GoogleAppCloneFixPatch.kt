package app.morphe.patches.google.workprofile

import app.morphe.patches.google.common.googleClonePermissionSupport
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/**
 * Google アプリ内のハードコードされたパッケージ名をクローン版（.morphe）へ置換するパッチ
 * （※プロセス名は switch 文のコンパイル時 hashCode と整合性を保つため ProcessNameSanitizePatch で正規化されます）
 */
val googleAppCloneFixPatch = bytecodePatch(
    name = "Google App Package Clone Support",
    description = "Redirects Google package and owned permission references to .morphe. Automatic Clone Setup handles package, permission and provider isolation with the default selection.",
    default = true
) {
    compatibleWith("com.google.android.googlequicksearchbox")
    dependsOn(googleClonePermissionSupport)

    execute {
        val originalPackage = VersionHookRegistry.target(HookId.PACKAGE_CLONE_REDIRECT, packageMetadata).anchorStrings.single()
        val clonedPackage = "com.google.android.googlequicksearchbox.morphe"
        val originalRobinFileProvider = "com.google.android.apps.search.assistant.surfaces.voice.robin.fileprovider"
        val clonedRobinFileProvider = "${clonedPackage}_$originalRobinFileProvider"

        val exactReplacements = mapOf(
            originalPackage to clonedPackage,
            originalRobinFileProvider to clonedRobinFileProvider
        )

        val matchingClasses = exactReplacements.keys
            .flatMap { getAllClassesWithString(it) }
            .distinctBy { it.type }
        println("[GoogleAppCloneFixPatch] Found ${matchingClasses.size} classes referencing package/RobinFileProvider strings")

        var packageReplacements = 0
        var providerReplacements = 0

        for (classDef in matchingClasses) {
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                if (method.implementation == null) continue
                val insList = method.instructions
                for (idx in insList.indices) {
                    val ins = insList[idx]
                    if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                        val ref = (ins as ReferenceInstruction).reference
                        if (ref is StringReference) {
                            val replacement = exactReplacements[ref.string]
                            if (replacement != null) {
                                val reg = (ins as OneRegisterInstruction).registerA
                                val newRef = ImmutableStringReference(replacement)
                                val newIns = if (ins.opcode == Opcode.CONST_STRING_JUMBO) {
                                    BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, reg, newRef)
                                } else {
                                    BuilderInstruction21c(Opcode.CONST_STRING, reg, newRef)
                                }
                                method.replaceInstruction(idx, newIns)
                                if (ref.string == originalPackage) {
                                    packageReplacements++
                                } else {
                                    providerReplacements++
                                }
                            }
                        }
                    }
                }
            }
        }

        check(providerReplacements > 0) {
            "Expected at least 1 DEX reference to '$originalRobinFileProvider', got 0"
        }

        VersionHookRegistry.logHook(
            HookId.PROCESS_NAME_REDIRECT,
            "Package",
            "SUCCESS",
            "Replaced $packageReplacements exact package and $providerReplacements RobinFileProvider occurrences across ${matchingClasses.size} classes"
        )
    }
}
