package app.morphe.patches.google.drive

import app.morphe.patches.google.microg.microgExtension
import app.morphe.patches.google.microg.microgProviderPatch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import app.morphe.patches.google.common.editManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PICKER = "app.geminipatch.extension.DriveSelection"

private val registerPicker = rawResourcePatch {
    execute {
        editManifest { doc ->
            val queries = doc.elements("queries").firstOrNull() ?: doc.root.addChild("queries")
            if (queries.children("package").none { it.android("name") == "com.google.android.apps.docs" })
                queries.addChild("package").setAndroid("name", "com.google.android.apps.docs")
            doc.elements("application").single().addChild("activity").apply {
                setAndroid("name", PICKER)
                setAndroidBoolean("exported", false)
            }
        }
    }
}

val driveSelectionPatch = bytecodePatch(
    name = "Attach files from Google Drive",
    description = "Use Drive or an in-app file browser to select Drive attachments in Gemini.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_DRIVE_SELECTION))
    dependsOn(registerPicker, microgProviderPatch)
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream(microgExtension("drive-selection.bin")))
    })
    execute {
        val target = VersionHookRegistry.target(HookId.GEMINI_DRIVE_SELECTION, packageMetadata)
        val owner = mutableClassDefBy(classDefBy(requireNotNull(target.className)))
        val build = owner.methods.single { target.matches(it) }
        val literals = build.instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        check(literals.containsAll(target.anchorStrings))
        val availability = owner.methods.single { method ->
            method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType == target.methodSignatures.single()
        }
        check(AccessFlags.STATIC.isSet(availability.accessFlags) && availability.implementation!!.registerCount >= 2)
        check(availability.instructions.any { (it as? ReferenceInstruction)?.reference.toString().contains("->resolveActivity(") })
        val picker = "L" + PICKER.replace('.', '/') + ";"
        val calls = build.instructions.withIndex().filter {
            it.value.opcode == Opcode.INVOKE_VIRTUAL && (it.value as ReferenceInstruction).reference.toString() ==
                "Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;"
        }
        check(calls.size == target.expectedMatches)
        val call = calls.single()
        val args = call.value as FiveRegisterInstruction
        check(args.registerCount == 2)
        build.replaceInstruction(call.index,
            "invoke-static {v${args.registerC}, v${args.registerD}}, $picker->route(Landroid/content/Intent;Ljava/lang/String;)Landroid/content/Intent;")
        availability.addInstructions(0, """
            invoke-static/range {p0 .. p0}, $picker->availability(Landroid/content/Context;)I
            move-result v0
            return v0
        """.trimIndent())
    }
}
