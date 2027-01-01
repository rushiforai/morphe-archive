package app.morphe.patches.brave

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import java.io.FileInputStream

private const val TOOLBAR_PHONE_CLASS = "org.chromium.chrome.browser.toolbar.top.ToolbarPhone"
private const val EXTENSIONS_BUTTON_TAG = "morphe_brave_extensions"
private const val EXTENSIONS_MENU_ID = "brave_extensions_menu_id"
private const val VIEW_CLASS = "Landroid/view/View;"
private const val SHIELDS_CLASS = "Lorg/chromium/chrome/browser/preferences/website/BraveShieldsContentSettings;"
private const val EXTENSIONS_BRIDGE_CLASS = "Lorg/chromium/chrome/browser/ui/extensions/ExtensionsToolbarBridge;"

private val extensionsTargets = EnableBraveExtensionsFlagHelper.compatibilities

private fun Document.viewsWithId(id: String): List<Element> {
    val all = getElementsByTagName("*")
    return (0 until all.length)
        .asSequence()
        .map { all.item(it) as Element }
        .filter { it.getAttribute("android:id") == "@id/$id" }
        .toList()
}

private fun Document.requireView(id: String): Element =
    viewsWithId(id).singleOrNull()
        ?: error("Expected one Brave toolbar view with id $id")

internal fun addExtensionsButton(phone: Document, tablet: Document) {
    check(phone.documentElement.tagName == TOOLBAR_PHONE_CLASS) {
        "Unexpected phone toolbar layout"
    }
    check(phone.viewsWithId(EXTENSIONS_MENU_ID).isEmpty()) {
        "Extensions button already present"
    }

    val toolbarButtons = phone.requireView("toolbar_buttons")
    val tabSwitcherButton = phone.requireView("tab_switcher_button")
    check(toolbarButtons.tagName == "LinearLayout" && tabSwitcherButton.parentNode == toolbarButtons)

    val button = phone.requireView("back_button").cloneNode(true) as Element
    check(button.tagName == "org.chromium.ui.widget.ChromeImageButton")

    val tabletButton = tablet.requireView("extensions_menu_button")
    val icon = tabletButton.getAttribute("android:src")
    val label = tabletButton.getAttribute("android:tooltipText")
    check(icon.startsWith("@drawable/") && label.startsWith("@string/")) {
        "Missing tablet Extensions icon or label"
    }

    button.setAttribute("android:id", "@id/$EXTENSIONS_MENU_ID")
    button.setAttribute("android:tag", EXTENSIONS_BUTTON_TAG)
    button.setAttribute("android:src", icon)
    button.setAttribute("android:tooltipText", label)
    button.setAttribute("android:contentDescription", label)
    button.setAttribute("android:visibility", "gone")
    toolbarButtons.insertBefore(button, tabSwitcherButton)
}

internal fun extensionsAllowedCall(code: List<Instruction>): String {
    val callIdx = code.indices.singleOrNull { i ->
        val insn = code[i] as? Instruction35c ?: return@singleOrNull false
        val ref = insn.reference as? MethodReference ?: return@singleOrNull false
        insn.opcode == Opcode.INVOKE_STATIC &&
            insn.registerCount == 1 &&
            ref.definingClass == "LJ/N;" &&
            ref.returnType == "Z" &&
            ref.parameterTypes == listOf("I")
    } ?: error("Cannot identify Brave's native extensions availability check")

    val selector = code.getOrNull(callIdx - 1) as? NarrowLiteralInstruction
        ?: error("Missing extensions JNI selector")
    check(selector.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST))

    val call = code[callIdx] as Instruction35c
    check((selector as OneRegisterInstruction).registerA == call.registerC)
    val ref = call.reference as MethodReference

    return """
        const v1, ${selector.narrowLiteral}
        invoke-static {v1}, ${EnableBraveExtensionsFlagHelper.formatMethodRef(ref)}
        move-result v1
    """.trimIndent()
}

private val extensionsToolbarLayout: ResourcePatch = resourcePatch(
    name = "Brave phone Extensions button layout",
    default = false,
) {
    compatibleWith(*extensionsTargets.toTypedArray())
    execute {
        decode("res/layout/**")
        val xmlFiles = get("res/layout").listFiles().orEmpty().filter { it.extension == "xml" }

        fun findLayout(marker: String): File =
            xmlFiles.singleOrNull { it.readText().contains(marker) }
                ?: error("Expected one Brave layout containing $marker")

        val phoneFile = findLayout("<$TOOLBAR_PHONE_CLASS")
        val tabletFile = findLayout("\"@id/extensions_menu_button\"")
        FileInputStream(tabletFile).use { stream ->
            document(stream).use { tablet ->
                document(phoneFile.absolutePath).use { phone ->
                    addExtensionsButton(phone, tablet)
                }
            }
        }
        writeMorphePatchMarker("extensions_toolbar")
    }
}

@Suppress("unused")
val braveExtensionsToolbarPatch: BytecodePatch = bytecodePatch(
    name = "Brave Extensions toolbar button",
    description = "Auto-enables brave-android-extensions and shows the tablet puzzle icon next to " +
        "the phone's tab switcher. Nightly 1.103.15+ / Beta 1.103.51+.",
    default = false,
) {
    compatibleWith(*extensionsTargets.toTypedArray())
    dependsOn(extensionsToolbarLayout)
    extendWith("extensions/extension.mpe")

    execute {
        EnableBraveExtensionsFlagHelper.checkMinVersion(this)

        val toolbarPhoneType = "L${TOOLBAR_PHONE_CLASS.replace('.', '/')};"
        val toolbarSuper = classDefBy(toolbarPhoneType).superclass
            ?: error("Missing phone toolbar superclass")
        check(classDefBy(toolbarSuper).interfaces.contains("Landroid/view/View\$OnClickListener;"))

        val updateToolbarMethod = Fingerprint(
            definingClass = toolbarSuper,
            returnType = "V",
            parameters = emptyList(),
            strings = listOf("show_brave_rewards_icon"),
            custom = { method, _ ->
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.IPUT_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == SHIELDS_CLASS
                } == true
            },
        ).method

        val onClickMethod = Fingerprint(
            definingClass = toolbarSuper,
            name = "onClick",
            returnType = "V",
            parameters = listOf(VIEW_CLASS),
        ).method

        val openExtensionsMenu = Fingerprint(
            returnType = "Z",
            strings = listOf("extension_action_id"),
            custom = { method, _ ->
                val params = method.parameterTypes
                params.size == 4 &&
                    params.take(3) == listOf("I", "Z", "Landroid/os/Bundle;") &&
                    params.last().startsWith("L") &&
                    AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.implementation?.instructions?.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                            EXTENSIONS_BRIDGE_CLASS
                    } == true
            },
        ).originalMethod

        val webStoreMethod = Fingerprint(
            parameters = listOf("Lorg/chromium/chrome/browser/tab/Tab;", "Z", "Z"),
            strings = listOf("https://chromewebstore.google.com/"),
        ).originalMethod

        val allowedCheck = extensionsAllowedCall(webStoreMethod.implementation!!.instructions.toList())
        val activityType = openExtensionsMenu.definingClass
        val openMenuRef = EnableBraveExtensionsFlagHelper.formatMethodRef(openExtensionsMenu)

        val updateRegs = updateToolbarMethod.implementation!!.registerCount
        val onClickRegs = onClickMethod.implementation!!.registerCount
        check(updateRegs in 3..16 && onClickRegs in 5..16) {
            "Unexpected toolbar register layout"
        }

        updateToolbarMethod.addInstructionsWithLabels(
            0,
            """
                instance-of v0, p0, $toolbarPhoneType
                if-eqz v0, :original
                const-string v0, "$EXTENSIONS_BUTTON_TAG"
                invoke-virtual {p0, v0}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
                move-result-object v0
                if-eqz v0, :original
                $allowedCheck
                if-eqz v1, :hide_ext_btn
                invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v1
                invoke-static {v1}, $MORPHE_PREFS_CLASS->isExtensionsToolbarEnabled(Landroid/content/Context;)Z
                move-result v1
                if-eqz v1, :hide_ext_btn
                invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View${'$'}OnClickListener;)V
                const/4 v1, 0x0
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                goto :original
                :hide_ext_btn
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                :original
                nop
            """.trimIndent(),
        )

        onClickMethod.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :original
                invoke-virtual {p1}, Landroid/view/View;->getTag()Ljava/lang/Object;
                move-result-object v0
                const-string v1, "$EXTENSIONS_BUTTON_TAG"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v0
                :unwrap
                instance-of v1, v0, $activityType
                if-nez v1, :open
                instance-of v1, v0, Landroid/content/ContextWrapper;
                if-eqz v1, :done
                check-cast v0, Landroid/content/ContextWrapper;
                invoke-virtual {v0}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;
                move-result-object v0
                goto :unwrap
                :open
                check-cast v0, $activityType
                invoke-virtual {p1}, Landroid/view/View;->getId()I
                move-result v1
                const/4 v2, 0x1
                const/4 p1, 0x0
                invoke-virtual {v0, v1, v2, p1, p1}, $openMenuRef
                :done
                return-void
                :original
                nop
            """.trimIndent(),
        )

        EnableBraveExtensionsFlagHelper.apply(this)
    }
}
