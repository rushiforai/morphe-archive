package app.template.patches.brave.userscripts

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.brave.menu.addPageMenuAction
import app.template.patches.brave.menu.addPageMenuRow
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/template/extension/bravemonkey/BraveMonkey;"
private const val EXTENSION_PACKAGE = "app.template.extension.bravemonkey"
// The page-menu row id (see addPageMenuRow); the title is looked up by name at runtime (BraveMonkey.titleId).
private const val MENU_ID = 0x0b3a1001
private const val MENU_TITLE_NAME = "bravemonkey_userscripts"
private const val MANIFEST = "AndroidManifest.xml"
private const val STRINGS = "res/values/strings.xml"
private const val NO_ACTION_BAR = "@android:style/Theme.Material.NoActionBar"

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference

/**
 * Declares the extension's three screens in the manifest (the install screen answers
 * `bravemonkey-install://install` links) and adds the menu row's title. Names are fully
 * qualified, so the app's own package does not matter.
 */
private val userscriptsResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        document(MANIFEST).use { doc ->
            val applications = doc.getElementsByTagName("application")
            if (applications.length == 0) throw PatchException("$MANIFEST has no <application>")
            val application = applications.item(0) as Element

            fun activity(name: String, exported: Boolean): Element =
                doc.createElement("activity").also {
                    it.setAttribute("android:name", "$EXTENSION_PACKAGE.$name")
                    it.setAttribute("android:exported", exported.toString())
                    it.setAttribute("android:theme", NO_ACTION_BAR)
                    it.setAttribute("android:excludeFromRecents", "true")
                    it.setAttribute("android:windowSoftInputMode", "adjustResize")
                    application.appendChild(it)
                }

            val install = activity("UserscriptInstallActivity", exported = true)
            val filter = doc.createElement("intent-filter").also { install.appendChild(it) }
            filter.appendChild(doc.createElement("action").also {
                it.setAttribute("android:name", "android.intent.action.VIEW")
            })
            filter.appendChild(doc.createElement("category").also {
                it.setAttribute("android:name", "android.intent.category.DEFAULT")
            })
            filter.appendChild(doc.createElement("category").also {
                it.setAttribute("android:name", "android.intent.category.BROWSABLE")
            })
            filter.appendChild(doc.createElement("data").also {
                it.setAttribute("android:scheme", "bravemonkey-install")
                it.setAttribute("android:host", "install")
            })
            activity("UserscriptManagerActivity", exported = false)
            activity("UserscriptEditorActivity", exported = false)
        }

        decode(STRINGS)
        document(STRINGS).use { strings ->
            val resources = strings.getElementsByTagName("resources").item(0) as Element
            resources.appendChild(strings.createElement("string").also {
                it.setAttribute("name", MENU_TITLE_NAME)
                it.textContent = "Userscripts"
            })
        }
    }
}

@Suppress("unused")
val userscriptsPatch = bytecodePatch(
    name = "Userscripts",
    description = "Adds a userscript manager to the Brave menu that runs scripts on the pages you visit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    dependsOn(userscriptsResourcePatch)
    extendWith("extensions/bravemonkey.mpe")

    execute {
        // ── 1. App start: install the extension before any activity or tab exists ──────────
        ApplicationOnCreateFingerprint.method.addInstructionsChecked(
            0,
            "invoke-static {p0}, $EXTENSION->install(Landroid/app/Application;)V",
        )

        // ── 2. Page loaded: hand the finished tab to the extension ─────────────────────────
        //  Chromium's primary-main-frame load callback. The method has no free register, but the
        //  tab observer dispatch it makes already holds the TabImpl in the register it passes as
        //  the Tab argument, so that register is read, not overwritten. The call goes in right
        //  after the TabImpl is loaded and before the observers run; the extension only reads the
        //  tab and filters on http/https and incognito itself.
        val load = PageLoadFinishedFingerprint.method
        val loadInsns = load.instructions.toList()
        val dispatch = loadInsns.indexOfFirst {
            val ref = it.ref()
            it.opcode == Opcode.INVOKE_INTERFACE && ref is MethodReference && ref.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf(TAB_TYPE, GURL_TYPE)
        }
        if (dispatch < 0) throw PatchException("${load.name}: the TabObserver dispatch is gone")
        val tabRegister = (loadInsns[dispatch] as FiveRegisterInstruction).registerD
        val tabLoad = (0 until dispatch).lastOrNull {
            val ref = loadInsns[it].ref()
            loadInsns[it].opcode == Opcode.IGET_OBJECT && ref is FieldReference && ref.type == TAB_IMPL_TYPE &&
                (loadInsns[it] as TwoRegisterInstruction).registerA == tabRegister
        } ?: throw PatchException("${load.name}: nothing loads the TabImpl into v$tabRegister before the dispatch")
        if (tabRegister >= 16) throw PatchException("${load.name}: the tab register v$tabRegister does not fit")
        load.requireNoBranchTargetAt(tabLoad + 1, "page-loaded hook")
        load.addInstructionsChecked(
            tabLoad + 1,
            "invoke-static {v$tabRegister}, $EXTENSION->onPageLoad(Ljava/lang/Object;)V",
        )

        // ── 3. Menu row: "Userscripts" before Exit in the page menu ─────────────────────────
        //  A verbatim copy of the Exit row with the id, title and icon replaced (see addPageMenuRow).
        addPageMenuRow(MENU_ID, "$EXTENSION->titleId(Landroid/content/Context;)I")

        // ── 4. Menu click: open the manager when the row's id is chosen ────────────────────
        addPageMenuAction(MENU_ID, "invoke-static {p0}, $EXTENSION->openManager(Landroid/app/Activity;)V")
    }
}
