package app.yologurt.patches.vivaldi.panels

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val VIEW = "Landroid/view/View;"
private const val LINEAR_LAYOUT = "Landroid/widget/LinearLayout;"
private const val MARGIN_PARAMS = "Landroid/view/ViewGroup\$MarginLayoutParams;"

// Panel numbers Vivaldi uses: 0 Bookmarks, 1 History, 2 Notes, 3 Translate, 4 Downloads.
// After the patch the pages are 0 Bookmarks, 1 History, 2 Downloads.
private const val TAB_TO_PAGE = "patch_panelTabToPage"
private const val SELECT_PAGE = "patch_selectPanelPage"
private const val FIX_URL = "patch_fixPanelUrl"
private const val SETUP_TABS = "patch_setupPanelTabs"
private const val NOTES_TRANSLATE_FALLBACK_URL = "chrome-native://bookmarks/folder/"

/** Builds the Panels screen: its pages, the tab bar and the tab buttons. */
internal object PanelsSetupFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "tabs_view"),
        resourceLiteral(ResourceType.ID, "notes_tab_button"),
        resourceLiteral(ResourceType.ID, "translate_tab_button"),
    )
)

/** Opens a panel by its URL. */
internal object PanelsOpenUrlFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("vivaldi://translate"),
        string("last_used_panel"),
    )
)

/** Creates a panel page for the pages list. */
internal object PanelsPageAdapterFingerprint : Fingerprint(
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
    filters = listOf(
        string("chrome-native://bookmarks/folder/1"),
        string("vivaldi-native://notes/folder/1"),
    )
)

private fun method(definingClass: String, name: String, parameters: List<String>, returnType: String, registers: Int, smali: String) =
    ImmutableMethod(
        definingClass,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable().apply { addInstructions(0, smali) }

private val MutableMethod.instructionList get() = implementation!!.instructions.toList()

@Suppress("unused")
val hideNotesAndTranslatePanelsPatch = patch(
    name = "Hide Notes and Translate panels",
    description = "Removes the Notes and Translate panels and their buttons from Panels, and centers the remaining buttons.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)
    category("Other")

    execute {
        val setup = PanelsSetupFingerprint.method
        val panels = mutableClassDefBy(PanelsSetupFingerprint.classDef.type)
        val panelsType = panels.type

        val pagesField = panels.fields.singleOrNull { it.type == RECYCLER_VIEW }
            ?: throw PatchException("Could not find the Panels pages list")
        val selectTab = panels.methods.singleOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf("I") && m.returnType == "V" &&
                m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "panelSavedTab"
                } == true
        } ?: throw PatchException("Could not find the Panels tab select method")
        val selectTabRef = "$panelsType->${selectTab.name}(I)V"

        // 1. Helpers.
        panels.methods.add(
            method(
                panelsType, TAB_TO_PAGE, listOf("I"), "I", 2,
                """
                    const/4 v0, 0x4
                    if-ne p0, v0, :not_downloads
                    const/4 v0, 0x2
                    return v0
                    :not_downloads
                    const/4 v0, 0x2
                    if-eq p0, v0, :removed
                    const/4 v0, 0x3
                    if-eq p0, v0, :removed
                    return p0
                    :removed
                    const/4 v0, 0x0
                    return v0
                """
            )
        )
        // Page 0, 1, 2 to tab 0, 1, 4.
        panels.methods.add(
            method(
                panelsType, SELECT_PAGE, listOf(panelsType, "I"), "V", 2,
                """
                    mul-int/2addr p1, p1
                    invoke-virtual { p0, p1 }, $selectTabRef
                    return-void
                """
            )
        )
        panels.methods.add(
            method(
                panelsType, FIX_URL, listOf("Ljava/lang/String;"), "Ljava/lang/String;", 3,
                """
                    if-eqz p0, :keep
                    const-string v0, "vivaldi://notes"
                    invoke-virtual { p0, v0 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v1
                    if-nez v1, :removed
                    const-string v0, "vivaldi-native://notes"
                    invoke-virtual { p0, v0 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v1
                    if-nez v1, :removed
                    const-string v0, "vivaldi://translate"
                    invoke-virtual { p0, v0 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v1
                    if-nez v1, :removed
                    :keep
                    return-object p0
                    :removed
                    const-string v0, "$NOTES_TRANSLATE_FALLBACK_URL"
                    return-object v0
                """
            )
        )

        val notesTab = resourceId(ResourceType.ID, "notes_tab")
        val translateTab = resourceId(ResourceType.ID, "translate_tab")
        val bookmarksTab = resourceId(ResourceType.ID, "bookmarks_tab")
        panels.methods.add(
            method(
                panelsType, SETUP_TABS, listOf(LINEAR_LAYOUT), "V", 4,
                """
                    const/16 v1, 0x8
                    const v0, $notesTab
                    invoke-virtual { p0, v0 }, $VIEW->findViewById(I)$VIEW
                    move-result-object v0
                    if-eqz v0, :no_notes
                    invoke-virtual { v0, v1 }, $VIEW->setVisibility(I)V
                    :no_notes
                    const v0, $translateTab
                    invoke-virtual { p0, v0 }, $VIEW->findViewById(I)$VIEW
                    move-result-object v0
                    if-eqz v0, :no_translate
                    invoke-virtual { v0, v1 }, $VIEW->setVisibility(I)V
                    :no_translate
                    invoke-virtual { p0 }, $LINEAR_LAYOUT->getOrientation()I
                    move-result v0
                    if-nez v0, :done
                    const/4 v0, 0x1
                    invoke-virtual { p0, v0 }, $LINEAR_LAYOUT->setGravity(I)V
                    const v0, $bookmarksTab
                    invoke-virtual { p0, v0 }, $VIEW->findViewById(I)$VIEW
                    move-result-object v0
                    if-eqz v0, :done
                    invoke-virtual { v0 }, $VIEW->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                    move-result-object v1
                    instance-of v2, v1, $MARGIN_PARAMS
                    if-eqz v2, :done
                    check-cast v1, $MARGIN_PARAMS
                    const/4 v2, 0x0
                    invoke-virtual { v1, v2 }, $MARGIN_PARAMS->setMarginStart(I)V
                    invoke-virtual { v0, v1 }, $VIEW->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                    :done
                    return-void
                """
            )
        )

        // 2. Hide the two buttons and center the rest, right after the tab bar is found.
        val tabsViewId = resourceId(ResourceType.ID, "tabs_view")
        setup.instructionList.let { instructions ->
            val idIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST && (it as WideLiteralInstruction).wideLiteral == tabsViewId
            }
            val storeIndex = (idIndex until instructions.size).firstOrNull {
                it > idIndex && instructions[it].opcode == Opcode.IPUT_OBJECT &&
                    ((instructions[it] as ReferenceInstruction).reference as FieldReference).type == LINEAR_LAYOUT
            } ?: throw PatchException("Could not find where the Panels tab bar is saved")
            val register = (instructions[storeIndex] as TwoRegisterInstruction).registerA
            setup.addInstructions(
                storeIndex + 1,
                "invoke-static/range { v$register .. v$register }, $panelsType->$SETUP_TABS($LINEAR_LAYOUT)V"
            )
        }

        // 3. Only three pages: Bookmarks, History, Downloads.
        val adapter = mutableClassDefBy(PanelsPageAdapterFingerprint.classDef.type)
        val countMethod = adapter.methods.singleOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "I" && it.name != "<init>"
        } ?: throw PatchException("Could not find the Panels page count")
        countMethod.addInstructions(0, "const/4 p0, 0x3\nreturn p0")
        val typeMethod = adapter.methods.singleOrNull {
            it.parameterTypes.map { p -> p.toString() } == listOf("I") && it.returnType == "I"
        } ?: throw PatchException("Could not find the Panels page type")
        // Page 0, 1, 2 shows panel 0, 1, 4.
        typeMethod.addInstructions(0, "mul-int p0, p1, p1\nreturn p0")

        // 4. Scroll to the right page for a panel.
        fun MutableMethod.mapPageScrolls(): Int {
            var count = 0
            val instructions = instructionList
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@forEachIndexed
                val ref = (instruction as ReferenceInstruction).reference as MethodReference
                if (ref.definingClass != RECYCLER_VIEW || ref.returnType != "V" ||
                    ref.parameterTypes.map { it.toString() } != listOf("I")
                ) return@forEachIndexed
                val call = instruction as FiveRegisterInstruction
                val loaded = (maxOf(0, index - 3) until index).any {
                    val load = instructions[it]
                    load.opcode == Opcode.IGET_OBJECT && (load as TwoRegisterInstruction).registerA == call.registerC &&
                        ((load as ReferenceInstruction).reference as FieldReference).let { f ->
                            f.definingClass == panelsType && f.name == pagesField.name
                        }
                }
                if (!loaded) return@forEachIndexed

                val helper = "patch_scrollPanelTo_${ref.name}"
                if (panels.methods.none { it.name == helper }) {
                    panels.methods.add(
                        method(
                            panelsType, helper, listOf(RECYCLER_VIEW, "I"), "V", 2,
                            """
                                invoke-static { p1 }, $panelsType->$TAB_TO_PAGE(I)I
                                move-result p1
                                invoke-virtual { p0, p1 }, $ref
                                return-void
                            """
                        )
                    )
                }
                replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD} }, $panelsType->$helper(${RECYCLER_VIEW}I)V"
                )
                count++
            }
            return count
        }

        // Opening a panel by URL, which also sends Notes and Translate URLs to Bookmarks.
        val openUrl = PanelsOpenUrlFingerprint.method
        if (openUrl.mapPageScrolls() == 0) throw PatchException("Could not find the Panels page scroll")
        openUrl.addInstructions(
            0,
            """
                invoke-static { p1 }, $panelsType->$FIX_URL(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
                invoke-static { p2 }, $panelsType->$FIX_URL(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """
        )

        // Tapping a tab button. The listener is made in a small method taking (panel number, button).
        val listenerType = panels.methods.firstNotNullOfOrNull { m ->
            if (m.parameterTypes.map { it.toString() } != listOf("I", VIEW)) return@firstNotNullOfOrNull null
            m.implementation?.instructions?.firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
                ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
        } ?: throw PatchException("Could not find the Panels tab button listener")
        val listener = mutableClassDefBy(listenerType)
        if (listener.methods.sumOf { it.mapPageScrolls() } == 0) {
            throw PatchException("Could not find the tab button page scroll")
        }

        // 5. Swiping between pages: the page number it lands on selects the panel.
        val snapBase = setup.instructionList.firstNotNullOfOrNull {
            if (it.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            val ref = (it as ReferenceInstruction).reference as MethodReference
            ref.definingClass.takeIf {
                ref.parameterTypes.map { p -> p.toString() } == listOf(RECYCLER_VIEW) && ref.returnType == "V" &&
                    !ref.definingClass.startsWith("Landroid")
            }
        } ?: throw PatchException("Could not find the Panels swipe helper")
        val snapType = setup.instructionList.asSequence()
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .distinct()
            .firstOrNull { classDefByOrNull(it)?.superclass == snapBase }
            ?: throw PatchException("Could not find the Panels swipe handler")
        var swipeCalls = 0
        mutableClassDefBy(snapType).methods.forEach { m ->
            m.instructionList.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@forEachIndexed
                if (((instruction as ReferenceInstruction).reference as MethodReference).toString() != selectTabRef) return@forEachIndexed
                val call = instruction as FiveRegisterInstruction
                m.replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD} }, $panelsType->$SELECT_PAGE(${panelsType}I)V"
                )
                swipeCalls++
            }
        }
        if (swipeCalls == 0) throw PatchException("Could not find where swiping selects a panel")
    }
}
