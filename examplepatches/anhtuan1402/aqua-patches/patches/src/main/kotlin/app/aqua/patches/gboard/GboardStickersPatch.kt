package app.aqua.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

internal val gboardAquaExtensionPatch = patch(description = "Shared Aqua runtime for Gboard.") {
    extendWith("extensions/coloros17-gboard.mpe")
}

@Suppress("unused")
val gboardPersonalStickersPatch = patch(
    name = "Aqua Personal Stickers",
    description = "Save images in a private sticker tray. Drag Aqua Stickers from the Gboard tools menu onto the toolbar to insert PNGs in supported chats.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(gboardAquaExtensionPatch)
    execute {
        // Gboard filters both restored toolbar positions and newly added items through
        // this same list of valid access-point IDs.
        val order = mutableClassDefBy("Lmxs;").methods.single {
            it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;"
        }
        val code = order.implementation!!.instructions.toList()
        val array = code.indices.single { i ->
            (code[i] as? ReferenceInstruction)?.reference?.toString() ==
                "Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;" &&
                code[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (code[i + 2] as? ReferenceInstruction)?.reference?.toString() ==
                "Lxah;->o([Ljava/lang/Object;)Lxah;"
        }
        val r = (code[array + 1] as OneRegisterInstruction).registerA
        val panel = "Ldev/coloros17/gboard/extension/stickers/StickerPanel;"
        val add = mutableClassDefBy("Lmyh;").methods.single {
            it.name == "g" && it.parameterTypes.joinToString("") == "Lmvf;Z" &&
                it.implementation!!.registerCount == 8 &&
                it.implementation!!.instructions.any { ins ->
                    (ins as? ReferenceInstruction)?.reference?.toString() == "onAccessPointAdded"
                }
        }
        order.addInstructions(array + 2, """
            invoke-static/range {v$r .. v$r}, ${panel}->includeInOrder([Ljava/lang/String;)[Ljava/lang/String;
            move-result-object v$r
        """.trimIndent())

        // Register a separate action with the same holder that owns Clipboard/GIF.
        // The ID guard prevents recursive registration and preserves dragged positions.
        add.addInstructions(0, """
            invoke-static {}, ${panel}->id()Ljava/lang/String;
            move-result-object v0
            iget-object v1, p1, Lmvf;->b:Ljava/lang/String;
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :stock
            iget-object v1, p0, Lmyh;->h:Lbar;
            invoke-virtual {v1, v0}, Lbar;->containsKey(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :stock
            invoke-static {}, Lmvf;->c()Lmva;
            move-result-object v1
            invoke-virtual {v1, v0}, Lmva;->l(Ljava/lang/String;)V
            invoke-static {}, ${panel}->icon()Landroid/graphics/drawable/Icon;
            move-result-object v2
            iput-object v2, v1, Lmva;->c:Landroid/graphics/drawable/Icon;
            const-string v2, "Aqua Stickers"
            iput-object v2, v1, Lmva;->d:Ljava/lang/String;
            invoke-virtual {v1}, Lmva;->n()V
            invoke-static {}, ${panel}->action()Ljava/lang/Runnable;
            move-result-object v2
            invoke-virtual {v1, v2}, Lmva;->q(Ljava/lang/Runnable;)V
            invoke-virtual {v1}, Lmva;->a()Lmvf;
            move-result-object v1
            invoke-virtual {p0, v1, p2}, Lmyh;->g(Lmvf;Z)V
        """.trimIndent(), ExternalLabel("stock", add.getInstruction(0)))

        var service = mutableClassDefBy("Lcom/android/inputmethod/latin/LatinIME;")
        while (service.superclass != "Landroid/inputmethodservice/InputMethodService;") {
            service = mutableClassDefBy(requireNotNull(service.superclass))
        }
        fun hook(name: String, signature: String, callback: String) {
            val method = service.methods.single {
                it.name == name && it.parameterTypes.joinToString("") == signature && it.returnType == "V"
            }
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, Ldev/coloros17/gboard/extension/stickers/StickerPanel;->" +
                    "${callback}(Landroid/inputmethodservice/InputMethodService;)V",
            )
        }
        hook("onStartInputView", "Landroid/view/inputmethod/EditorInfo;Z", "attach")
        hook("onFinishInputView", "Z", "detach")
        hook("onDestroy", "", "detach")
    }

    // Use the final package name even when the user also selects Package Rename.
    finalize {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0)
            val ns = "http://schemas.android.com/apk/res/android"
            fun register(tag: String, name: String) = doc.createElement(tag).apply {
                setAttributeNS(ns, "android:name", "dev.coloros17.gboard.extension.stickers.$name")
                setAttributeNS(ns, "android:exported", "false")
                app.appendChild(this)
            }
            register("activity", "StickerActivity").apply {
                setAttributeNS(ns, "android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                setAttributeNS(ns, "android:excludeFromRecents", "true")
                setAttributeNS(ns, "android:taskAffinity", "")
            }
            register("provider", "StickerProvider").apply {
                val pkg = doc.documentElement.getAttribute("package")
                setAttributeNS(ns, "android:authorities", "$pkg.aqua.stickers")
                setAttributeNS(ns, "android:grantUriPermissions", "true")
            }
        }
    }
}
