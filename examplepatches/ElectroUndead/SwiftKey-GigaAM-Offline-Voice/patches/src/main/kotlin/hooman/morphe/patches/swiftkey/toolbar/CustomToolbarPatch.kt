package hooman.morphe.patches.swiftkey.toolbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.addFreeRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import hooman.morphe.patches.swiftkey.Localized
import hooman.morphe.patches.swiftkey.addLocalizedStrings
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

private const val TOOLBAR = "Lcom/touchtype/keyboard/toolbar/Toolbar;"
private const val BRIDGE = "Lapp/morphe/extension/swiftkey/ToolbarBridge;"
private const val HOOKS = "Lapp/morphe/extension/swiftkey/ToolbarHooks;"
private const val ACTIVITY = "app.morphe.extension.swiftkey.ToolbarSettingsActivity"

// The render method is (I, Object)V on Toolbar; its R8 name changes per release
// (g in 9.13.19.3, e in 9.13.21.4), so pin by class + signature only.
private object ToolbarRenderFingerprint : Fingerprint(
    definingClass = TOOLBAR, returnType = "V", parameters = listOf("I", "Ljava/lang/Object;")
)
private object ToolbarStateFingerprint : Fingerprint(
    name = "toString", returnType = "Ljava/lang/String;", parameters = emptyList(),
    strings = listOf("ToolbarItemState(dynamicToolbarItems=")
)
// The More menu's controller owns the click listener opening the stock six-slot editor.
// Its <init> null-checks the panel field via Intrinsics with the exact string
// "toolbarPanel" and wires exactly one View.setOnClickListener. Its R8 name
// changes every release (Lrd0/p1; in 9.13.19.3, Ltd0/t1; in 9.13.21.4), so the
// entry is found structurally in execute{} instead of by a pinned fingerprint.

private val customToolbarResources = resourcePatch {
    compatibleWith(swiftKeyCompatibility)
    execute {
        val packageName = document("AndroidManifest.xml").use { it.documentElement.getAttribute("package") }
        // The native home icons are white and are tinted only for known keys.
        // Give the new preference its own icon that resolves the current theme.
        get("res/drawable/clean_toolbar_icon.xml").apply { parentFile.mkdirs() }.writeText("""
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp" android:height="24dp"
                android:viewportWidth="24" android:viewportHeight="24">
                <path android:fillColor="?android:attr/textColorPrimary"
                    android:pathData="M3,5L21,5L21,19L3,19ZM5,7L5,17L19,17L19,7ZM6,8L8,8L8,10L6,10ZM10,8L12,8L12,10L10,10ZM14,8L18,8L18,10L14,10ZM6,12L8,12L8,14L6,14ZM10,12L18,12L18,14L10,14Z"
                    android:fillType="evenOdd"/>
            </vector>
        """.trimIndent())
        addLocalizedStrings(mapOf(
            "clean_toolbar_title" to Localized(
                ru = "Настройка панели",
                en = "Toolbar settings",
                es = "Personalizar barra de herramientas",
            ),
            "clean_toolbar_summary" to Localized(
                ru = "Выберите элементы, их количество и порядок на панели",
                en = "Choose the items, their number and order on the toolbar",
                es = "Elige los elementos de la barra, cuántos y en qué orden",
            ),
        ))
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length != 1) throw PatchException("Expected one SwiftKey application")
            apps.item(0).appendChild(doc.createElement("activity").apply {
                setAttribute("android:name", ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:label", "@string/clean_toolbar_title")
                setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                setAttribute("android:parentActivityName", "com.touchtype.materialsettingsx.NavigationActivity")
            })
        }

    }
}

@Suppress("unused")
val customToolbarPatch = bytecodePatch(
    name = "Toolbar settings",
    description = "Adds a local toolbar editor to SwiftKey settings. Choose and reorder shortcuts; the item reorder button opens it. You can pick fewer or more shortcuts: the stock layout distributes the visible icons, and the More item stays available.",
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(customToolbarResources)
    extendWith("extensions/swiftkey.mpe")
    execute {
        val clickRef = "Landroid/view/View;->setOnClickListener(Landroid/view/View\$OnClickListener;)V"
        data class EntryCandidate(val type: String, val signature: String, val panelFirst: Boolean)
        val entryCandidates = mutableListOf<EntryCandidate>()
        classDefForEach { cls ->
            cls.methods.filter { it.name == "<init>" }.forEach { candidate ->
                val insns = candidate.implementation?.instructions?.toList() ?: return@forEach
                fun stringAt(i: Int) =
                    ((insns.getOrNull(i) as? ReferenceInstruction)?.reference as? StringReference)?.string
                if (insns.indices.none { stringAt(it) == "toolbarPanel" }) return@forEach
                val clicks = insns.count {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == clickRef
                }
                if (clicks == 1) entryCandidates += EntryCandidate(cls.type, candidate.toString(), stringAt(0) == "toolbarPanel")
            }
        }
        val preferred = entryCandidates.filter { it.panelFirst }.ifEmpty { entryCandidates }
        val best = preferred.singleOrNull()
            ?: throw PatchException("SwiftKey: toolbar editor entry was not unique (${entryCandidates.size} candidates)")
        val entry = mutableClassDefBy(best.type).methods.single { it.toString() == best.signature }
        val clickSites = entry.instructions.withIndex().filter { (_, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                "Landroid/view/View;->setOnClickListener(Landroid/view/View\$OnClickListener;)V"
        }
        if (clickSites.size != 1) throw PatchException("SwiftKey: toolbar editor entry was not unique")
        val click = clickSites.single()
        val replacement = when (val instruction = click.value) {
            is FiveRegisterInstruction -> "invoke-static {v${instruction.registerC}, v${instruction.registerD}}, "
            is RegisterRangeInstruction -> "invoke-static/range {v${instruction.startRegister} .. v${instruction.startRegister + 1}}, "
            else -> throw PatchException("SwiftKey: unsupported editor click invocation")
        } + "$HOOKS->bindEditor(Landroid/view/View;Landroid/view/View\$OnClickListener;)V"
        entry.replaceInstruction(click.index, replacement)

        val state = ToolbarStateFingerprint.method.definingClass
        val stateClass = classDefBy(state)
        val expectedFields = mapOf("a" to "Ljava/util/List;", "b" to "Ljava/util/ArrayList;",
            "c" to "Ljava/util/List;", "d" to "I")
        if (!expectedFields.all { (name, type) -> stateClass.fields.count { it.name == name && it.type == type } == 1 })
            throw PatchException("SwiftKey toolbar state fields changed")
        val ctor = stateClass.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/util/List;", "Ljava/util/ArrayList;", "Ljava/util/List;", "I")
        } ?: throw PatchException("SwiftKey toolbar state constructor changed")
        val originalRender = ToolbarRenderFingerprint.method
        val getter = originalRender.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.singleOrNull { it.returnType == state && it.parameterTypes.isEmpty() }
            ?: throw PatchException("SwiftKey toolbar model getter was not unique")
        val modelField = classDefBy(TOOLBAR).fields.singleOrNull { it.type == getter.definingClass }
            ?: throw PatchException("SwiftKey toolbar model field was not unique")
        val itemInterface = originalRender.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.map { it.definingClass }.distinct().mapNotNull { classDefByOrNull(it) }
            .singleOrNull { candidate ->
                listOf("getItemId" to "I", "g" to "Ljava/lang/String;", "d" to "I").all { (name, result) ->
                    candidate.methods.count { it.name == name && it.returnType == result && it.parameterTypes.isEmpty() } == 1
                }
            }?.type ?: throw PatchException("SwiftKey toolbar item interface was not unique")

        val bridge = mutableClassDefBy(BRIDGE)
        fun rewrite(name: String, body: String) {
            val method = bridge.methods.single { it.name == name }.addFreeRegisters(6).first
            method.removeInstructions(0, method.instructions.size)
            method.addInstructions(0, body)
        }
        for ((name, hostName, result) in listOf(Triple("itemId", "getItemId", "I"),
            Triple("caption", "g", "Ljava/lang/String;"), Triple("icon", "d", "I"))) {
            val objectResult = result.startsWith("L")
            rewrite(name, """
                check-cast p0, $itemInterface
                invoke-interface {p0}, $itemInterface->$hostName()$result
                move-result${if (objectResult) "-object" else ""} v0
                return${if (objectResult) "-object" else ""} v0
            """)
        }
        rewrite("transformState", """
            if-nez p0, :non_null
            return-object p0
            :non_null
            check-cast p0, $state
            iget-object v0, p0, $state->a:Ljava/util/List;
            iget-object v1, p0, $state->b:Ljava/util/ArrayList;
            iget-object v2, p0, $state->c:Ljava/util/List;
            invoke-static {v0, v1, v2}, $HOOKS->transformState(Ljava/util/List;Ljava/util/List;Ljava/util/List;)[Ljava/util/ArrayList;
            move-result-object v3
            if-nez v3, :apply_parts
            return-object p0
            :apply_parts
            const/4 v4, 0x0
            aget-object v1, v3, v4
            const/4 v4, 0x1
            aget-object v2, v3, v4
            const/4 v4, 0x2
            aget-object v4, v3, v4
            iget v5, p0, $state->d:I
            new-instance v0, $state
            invoke-direct {v0, v1, v2, v4, v5}, $ctor
            return-object v0
        """)
        rewrite("refresh", """
            check-cast p0, $TOOLBAR
            iget-object v0, p0, $modelField
            invoke-virtual {v0}, $getter
            move-result-object v0
            const/4 v1, 0x0
            invoke-virtual {p0, v1, v0}, $TOOLBAR->${originalRender.name}(ILjava/lang/Object;)V
            return-void
        """)

        val getterMethod = mutableClassDefBy(getter.definingClass).methods.single {
            it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == state
        }
        val returnIndices = getterMethod.instructions.indices.filter {
            getterMethod.instructions[it].opcode == Opcode.RETURN_OBJECT
        }
        if (returnIndices.isEmpty())
            throw PatchException("SwiftKey toolbar getter has no return-object instruction")
        for (retIdx in returnIndices.reversed()) {
            val reg = (getterMethod.instructions[retIdx] as OneRegisterInstruction).registerA
            val invoke = if (reg > 15) "invoke-static/range {v$reg .. v$reg}" else "invoke-static {v$reg}"
            getterMethod.replaceInstruction(
                retIdx,
                "$invoke, $BRIDGE->transformState(Ljava/lang/Object;)Ljava/lang/Object;"
            )
            getterMethod.addInstructions(
                retIdx + 1,
                """
                    move-result-object v$reg
                    check-cast v$reg, $state
                    return-object v$reg
                """
            )
        }

        originalRender.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $HOOKS->onToolbarRender(Landroid/view/View;)V"
        )

        // Enforce mod top-bar heights and candidate weights right before ConstraintLayout.onMeasure
        // runs on SwiftKey's RootConstraintLayout and candidates_view, so Pass-1 measure, layout,
        // and InputMethodService.onComputeInsets report the exact target height with zero host-app
        // search-bar / insets jump on language switch.
        classDefByOrNull("Landroidx/constraintlayout/widget/ConstraintLayout;")?.let { cl ->
            mutableClassDefBy(cl.type).methods.firstOrNull {
                it.name == "onMeasure" && it.parameterTypes == listOf("I", "I") && it.returnType == "V"
            }?.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $HOOKS->beforeConstraintLayoutMeasure(Landroid/view/View;)V"
            )
        }
    }
}
