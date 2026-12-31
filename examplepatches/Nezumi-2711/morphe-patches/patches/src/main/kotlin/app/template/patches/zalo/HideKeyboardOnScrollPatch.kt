package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

// Hide keyboard on scroll (issue 130).

private const val CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"

private fun Method.takes(vararg types: String) = returnType == "V" && !AccessFlags.STATIC.isSet(accessFlags) &&
    parameterTypes.map { it.toString() } == types.toList()

@Suppress("unused")
val hideKeyboardOnScrollPatch = patch(
    name = "Hide keyboard on scroll",
    description = "Hides the keyboard when a chat is dragged towards older messages, with a switch in Nezumi's " +
        "Settings.",
    default = true,
) {
    category("Chat")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_KEYBOARD_ON_SCROLL)

        // The message list's scroll listener: the only ChatView field whose class handles both scroll callbacks.
        val listener = classDefBy(CHAT_VIEW).fields.map { it.type }.distinct()
            // Obfuscated classes sit in the default package; the rest includes framework classes the APK lacks.
            .filter { it.startsWith("L") && '/' !in it }
            .single { type ->
                val methods = classDefBy(type).methods
                methods.any { it.takes(RECYCLER_VIEW, "I") } && methods.any { it.takes(RECYCLER_VIEW, "I", "I") }
            }
        val methods = mutableClassDefBy(listener).methods
        val stateChanged = methods.single { it.takes(RECYCLER_VIEW, "I") }
        val scrolled = methods.single { it.takes(RECYCLER_VIEW, "I", "I") }

        stateChanged.addInstructions(
            0,
            "invoke-static/range {p1 .. p2}, $KEYBOARD_ON_SCROLL->onScrollState(Landroid/view/View;I)V",
        )
        scrolled.addInstructions(
            0,
            "invoke-static/range {p1 .. p3}, $KEYBOARD_ON_SCROLL->onScrolled(Landroid/view/View;II)V",
        )

        registerHooks(PatchId.HIDE_KEYBOARD_ON_SCROLL, stateChanged)
        registerTouched(PatchId.HIDE_KEYBOARD_ON_SCROLL, scrolled)
        attachNezumiSettings("attachHideKeyboardOnScroll")
    }
}
