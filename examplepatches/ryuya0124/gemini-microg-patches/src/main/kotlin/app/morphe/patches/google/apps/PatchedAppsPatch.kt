package app.morphe.patches.google.apps

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import app.morphe.patches.google.common.patchLogger
import app.morphe.patches.google.haptics.geminiHapticsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val RUNTIME = "Lapp/geminipatch/extension/PatchedApps;"
private const val CONTEXT = "Landroid/content/Context;"
private const val INTENT = "Landroid/content/Intent;"
private const val PACKAGES = "Landroid/content/pm/PackageManager;"
private const val STRING = "Ljava/lang/String;"
private const val BUNDLE = "Landroid/os/Bundle;"

/** [receiver] is what the static replacement takes for the instance; an Activity is passed as its Context. */
class RedirectedCall(
    val owner: String, val name: String, val parameters: List<String>, val result: String, val receiver: String = owner
) {
    val replacement get() = "$RUNTIME->$name($receiver${parameters.joinToString("")})$result"
}

/** Android's own API only, so a new Google version needs no new names here. */
val redirectedCalls = listOf(
    RedirectedCall(PACKAGES, "getPackageInfo", listOf(STRING, "I"), "Landroid/content/pm/PackageInfo;"),
    RedirectedCall(PACKAGES, "getApplicationInfo", listOf(STRING, "I"), "Landroid/content/pm/ApplicationInfo;"),
    RedirectedCall(PACKAGES, "getApplicationIcon", listOf(STRING), "Landroid/graphics/drawable/Drawable;"),
    RedirectedCall(PACKAGES, "getLaunchIntentForPackage", listOf(STRING), INTENT),
    RedirectedCall(PACKAGES, "getInstalledPackages", listOf("I"), "Ljava/util/List;"),
    RedirectedCall(PACKAGES, "getInstalledApplications", listOf("I"), "Ljava/util/List;"),
    RedirectedCall(PACKAGES, "queryIntentActivities", listOf(INTENT, "I"), "Ljava/util/List;"),
    RedirectedCall(PACKAGES, "queryIntentServices", listOf(INTENT, "I"), "Ljava/util/List;"),
    RedirectedCall(PACKAGES, "resolveActivity", listOf(INTENT, "I"), "Landroid/content/pm/ResolveInfo;"),
    RedirectedCall(PACKAGES, "resolveService", listOf(INTENT, "I"), "Landroid/content/pm/ResolveInfo;"),
    RedirectedCall(INTENT, "resolveActivity", listOf(PACKAGES), "Landroid/content/ComponentName;"),
    RedirectedCall(CONTEXT, "startActivity", listOf(INTENT), "V"),
    RedirectedCall(CONTEXT, "startActivity", listOf(INTENT, BUNDLE), "V"),
    RedirectedCall("Landroid/app/Activity;", "startActivity", listOf(INTENT), "V", CONTEXT),
    RedirectedCall("Landroid/app/Activity;", "startActivity", listOf(INTENT, BUNDLE), "V", CONTEXT),
    RedirectedCall("Landroid/media/session/MediaController;", "getPackageName", emptyList(), STRING),
)

val patchedAppsPatch = bytecodePatch(
    name = "Use patched apps in Gemini",
    description = "Lets Gemini open and control Morphe versions of other apps, such as YouTube Music. " +
        "Choose between the original and the patched version of each app in Gemini settings under Patched apps.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_HAPTICS))
    // Its settings list shows the entry, and its extension contains the runtime.
    dependsOn(geminiHapticsPatch)
    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        val virtualCalls = listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
        var total = 0
        for (call in redirectedCalls) {
            var redirected = 0
            Fingerprint(
                filters = listOf(methodCall(
                    definingClass = call.owner, name = call.name, parameters = call.parameters,
                    returnType = call.result, opcodes = virtualCalls
                )),
                custom = { _, clazz -> !clazz.type.startsWith("Lapp/geminipatch/extension/") }
            ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val invocation = when (val instruction = instructions[index]) {
                    is FiveRegisterInstruction -> {
                        check(instruction.registerCount == call.parameters.size + 1)
                        val registers = listOf(instruction.registerC, instruction.registerD, instruction.registerE)
                            .take(instruction.registerCount).joinToString(", ") { "v$it" }
                        "invoke-static {$registers}"
                    }
                    is RegisterRangeInstruction -> {
                        check(instruction.registerCount == call.parameters.size + 1)
                        "invoke-static/range {v${instruction.startRegister} .. " +
                            "v${instruction.startRegister + instruction.registerCount - 1}}"
                    }
                    else -> error("Unexpected app lookup: $instruction")
                }
                // Same width and result, so branches and the following move-result stay valid.
                replaceInstruction(index, "$invocation, ${call.replacement}")
                redirected++
            }
            // Some of these are rare. A version without one of them needs no change there.
            patchLogger.info("[Patched apps] ${call.owner}->${call.name}: $redirected calls")
            total += redirected
        }
        check(total > 0) { "No app lookups found" }
        check(classDefBy("Landroidx/preference/Preference;").methods.any {
            it.name == "<init>" && it.parameterTypes == listOf(CONTEXT, "Landroid/util/AttributeSet;")
        }) { "Gemini plain preference changed" }
        mutableClassDefBy(classDefBy(RUNTIME)).methods.single { it.name == "included" }.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """.trimIndent())
    }
}
