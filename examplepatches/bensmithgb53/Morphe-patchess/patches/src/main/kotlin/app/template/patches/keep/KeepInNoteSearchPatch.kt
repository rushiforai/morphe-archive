package app.template.patches.keep

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_GOOGLE_KEEP
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val SEARCH_HELPER_CLASS = "Lapp/template/extension/KeepInNoteSearchHelper;"

@Suppress("unused")
val keepInNoteSearchPatch = patch(
    name = "In-note search",
    description = "Adds a compact pill search bar with match highlighting and up/down navigation inside the note editor top bar.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GOOGLE_KEEP)

    dependsOn(keepGmsCoreSupportPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Bind the circular search button right after docked_toolbar (bU) is stored in Ljln.
        val setupMethod = EditorViewSetupFingerprint.method
        val setupInsns = setupMethod.implementation!!.instructions
        val bUStoreIndex = setupInsns.indexOfFirst {
            it.opcode == Opcode.IPUT_OBJECT &&
                (it as ReferenceInstruction).reference.toString().endsWith("->bU:Landroid/view/View;")
        }
        require(bUStoreIndex >= 0) { "Could not locate bU store in EditorViewSetupFingerprint" }
        val bUStore = setupInsns[bUStoreIndex] as TwoRegisterInstruction

        setupMethod.addInstructions(
            bUStoreIndex + 1,
            """
                invoke-static {v${bUStore.registerB}, v${bUStore.registerA}}, $SEARCH_HELPER_CLASS->bindDockedSearchButton(Ljava/lang/Object;Landroid/view/View;)V
            """
        )

        // 2. Bind match counter & hide close button right after bT.setVisibility(...) in Ljln.az(I)V.
        val modeMethod = EditorFindInNoteModeFingerprint.method
        val modeInsns = modeMethod.implementation!!.instructions
        val bTReadIndex = modeInsns.indexOfLast {
            it.opcode == Opcode.IGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString().endsWith("->bT:Landroid/view/View;")
        }
        require(bTReadIndex >= 0) { "Could not locate bT read in EditorFindInNoteModeFingerprint" }
        val bTSetVisIndex = (bTReadIndex + 1 until modeInsns.size).firstOrNull { idx ->
            val insn = modeInsns[idx]
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                (insn as ReferenceInstruction).reference.toString() == "Landroid/view/View;->setVisibility(I)V"
        } ?: error("Could not locate bT.setVisibility in EditorFindInNoteModeFingerprint")
        val bTSetVis = modeInsns[bTSetVisIndex] as FiveRegisterInstruction

        modeMethod.addInstructions(
            bTSetVisIndex + 1,
            """
                invoke-static {v${bTSetVis.registerC}}, $SEARCH_HELPER_CLASS->bindFindInNoteBar(Landroid/view/View;)V
            """
        )

        // 3. Add circular Material 3 search button next to the formatting [A] button in docked_toolbar.
        listOf(
            "res/layout/editor_docked_toolbar_default_controls.xml",
            "res/layout/editor_docked_toolbar_bottom_bar_experiment_controls.xml"
        ).forEach { layoutPath ->
            document(layoutPath).use { doc ->
                val root = doc.documentElement
                val buttons = root.getElementsByTagName("com.google.android.material.button.MaterialButton")
                var formattingBtn: Element? = null
                for (i in 0 until buttons.length) {
                    val el = buttons.item(i) as? Element ?: continue
                    if (el.getAttribute("android:id").endsWith("editor_toggle_formatting_button")) {
                        formattingBtn = el
                        break
                    }
                }
                if (formattingBtn != null) {
                    val searchBtn = doc.createElement("com.google.android.material.button.MaterialButton")
                    searchBtn.setAttribute("android:id", "@+id/keep_find_in_note_button")
                    searchBtn.setAttribute("android:tag", "keep_find_in_note_button")
                    searchBtn.setAttribute("style", "@style/DockedToolbarButton")
                    searchBtn.setAttribute("android:layout_width", "wrap_content")
                    searchBtn.setAttribute("android:layout_height", "wrap_content")
                    searchBtn.setAttribute("android:contentDescription", "@string/keep_menu_find")
                    searchBtn.setAttribute("android:tooltipText", "@string/keep_menu_find")
                    searchBtn.setAttribute("app:icon", "@drawable/gs_search_vd_theme_24")
                    searchBtn.setAttribute("app:layout_constraintBottom_toBottomOf", "parent")
                    searchBtn.setAttribute("app:layout_constraintStart_toEndOf", "@id/editor_toggle_formatting_button")
                    searchBtn.setAttribute("app:layout_constraintTop_toTopOf", "parent")
                    val nextSibling = formattingBtn.nextSibling
                    if (nextSibling != null) {
                        root.insertBefore(searchBtn, nextSibling)
                    } else {
                        root.appendChild(searchBtn)
                    }
                }
            }
        }

        // 4. Replace X close button in find_in_note_bar with match counter TextView.
        document("res/layout/find_in_note_bar.xml").use { doc ->
            val root = doc.documentElement
            val buttons = root.getElementsByTagName("com.google.android.material.button.MaterialButton")
            var nextBtn: Element? = null
            var closeBtn: Element? = null
            for (i in 0 until buttons.length) {
                val el = buttons.item(i) as? Element ?: continue
                val id = el.getAttribute("android:id")
                when {
                    id.endsWith("find_next_button") -> nextBtn = el
                    id.endsWith("find_close_button") -> closeBtn = el
                }
            }
            if (closeBtn != null) {
                closeBtn.setAttribute("android:visibility", "gone")
            }
            if (nextBtn != null) {
                nextBtn.setAttribute("app:layout_constraintEnd_toStartOf", "@id/keep_find_match_count")
            }
            val counter = doc.createElement("TextView")
            counter.setAttribute("android:id", "@+id/keep_find_match_count")
            counter.setAttribute("android:tag", "keep_find_match_count")
            counter.setAttribute("android:layout_width", "wrap_content")
            counter.setAttribute("android:layout_height", "wrap_content")
            counter.setAttribute("android:textSize", "13sp")
            counter.setAttribute("android:textColor", "?attr/colorOnSurfaceVariant")
            counter.setAttribute("android:singleLine", "true")
            counter.setAttribute("android:gravity", "center")
            counter.setAttribute("android:paddingHorizontal", "6dp")
            counter.setAttribute("android:layout_marginEnd", "16dp")
            counter.setAttribute("android:visibility", "gone")
            counter.setAttribute("app:layout_constraintBottom_toBottomOf", "parent")
            counter.setAttribute("app:layout_constraintEnd_toEndOf", "parent")
            counter.setAttribute("app:layout_constraintTop_toTopOf", "parent")
            root.appendChild(counter)
        }

        // 5. Style Keep's native "Find in note" bar (res/drawable/find_search_bar_background.xml)
        // as a Material 3 SearchBar pill without the white/primary outline stroke.
        document("res/drawable/find_search_bar_background.xml").use { doc ->
            val shape = doc.documentElement
            val toRemove = mutableListOf<Element>()
            val children = shape.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i) as? Element ?: continue
                when (node.tagName) {
                    "solid" -> node.setAttribute("android:color", "?attr/colorSurfaceBright")
                    "corners" -> node.setAttribute("android:radius", "28dp")
                    "stroke" -> toRemove.add(node)
                }
            }
            toRemove.forEach { shape.removeChild(it) }
        }
    }
}
