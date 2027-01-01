package app.voidhack.patches.applemusic.appearance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.navigation.TabletNavTabs
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicGlassExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.playerTouchDispatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

private const val EXTENSION = "Lapp/voidhack/extension/applemusic/glass/LiquidGlass;"
private const val SHEET_BRIDGE = "Lapp/voidhack/extension/applemusic/glass/GlassPlayerSheet;"
private const val TOP_NAV = "Lapp/voidhack/extension/applemusic/glass/GlassTopNav;"
private const val ROW_LAYOUT_BRIDGE = "Lapp/voidhack/extension/applemusic/glass/GlassRowLayout;"
private const val TAB_CLICKER_BRIDGE = "Lapp/voidhack/extension/applemusic/glass/GlassTabClicker;"
private const val GLASS_HAZE = "Lapp/voidhack/extension/applemusic/glass/GlassHaze;"
private const val HAZE_NODE_BRIDGE = "Lapp/voidhack/extension/applemusic/glass/GlassHaze\$Node;"
private const val VIEW = "Landroid/view/View;"
private const val TOUCH_EVENT = "Landroid/view/MotionEvent;"
private const val COORDINATOR = "Landroidx/coordinatorlayout/widget/CoordinatorLayout;"
private const val COORDINATOR_BEHAVIOR = "Landroidx/coordinatorlayout/widget/CoordinatorLayout\$c;"
private const val BEHAVIOR = "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;"
private const val LAYOUT_PARAMS = "Landroid/view/ViewGroup\$LayoutParams;"
private const val NAV_TABS_VM = "Lcom/apple/android/music/common/NavTabsViewModel;"
private const val MUSIC_CONTENT_FRAG = "Lcom/apple/android/music/common/fragment/MusicContentFragment;"

internal object MusicContentViewCreated : Fingerprint(
    definingClass = "Lcom/apple/android/music/common/fragment/MusicContentFragment;",
    name = "onViewCreated",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.count {
            it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == BLUR_VIEW
        } == 3
    },
)

private object EpoxySwipeDraw : Fingerprint(
    returnType = "V",
    strings = listOf(
        "com.apple.android.music.playback.playbackstate.EXTRA_CAN_ADD_TO_QUEUE_SECTION",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[1] == VIEW &&
            method.parameterTypes[2] == "F" &&
            method.parameterTypes[3] == "Landroid/graphics/Canvas;"
    },
)

private object LibrarySwipeDraw : Fingerprint(
    returnType = "V",
    strings = listOf(
        "com.apple.android.music.playback.playbackstate.EXTRA_CAN_ADD_TO_QUEUE_SECTION",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 7 &&
            method.parameterTypes[0] == "Landroid/graphics/Canvas;" &&
            method.parameterTypes[1] == "Landroidx/recyclerview/widget/RecyclerView;" &&
            method.parameterTypes[3] == "F" &&
            method.parameterTypes[4] == "F" &&
            method.parameterTypes[5] == "I" &&
            method.parameterTypes[6] == "Z"
    },
)

private object DropdownMenuCompose : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        val body = method.implementation?.instructions ?: emptyList()
        body.any { it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == BLUR_TARGET } &&
            body.any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Lcom/apple/android/music/utils/ExtensionsKt;" &&
                    call.parameterTypes.size == 3 && call.parameterTypes[1] == "F" && call.parameterTypes[0] == call.returnType
            }
    },
)

private object LayoutNodeInsertError : Fingerprint(
    strings = listOf(" because it already has a parent or an owner. This tree: "),
)

private object HazeEffectLookup : Fingerprint(
    strings = listOf("HazeEffectNode-getOrCreateRenderEffect"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 5 },
)

private object PopupLayoutVisibleBounds : Fingerprint(
    name = "getVisibleDisplayBounds",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.methods.any { it.name == "getParentLayoutCoordinates" && it.parameterTypes.isEmpty() } &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == VIEW && ref.name == "getWindowVisibleDisplayFrame"
            } == true
    },
)

internal object PlayerSheetSlide : Fingerprint(
    custom = { method, owner ->
        (method.name == "b" || method.name == "glassNativeSlide") &&
            owner.superclass == "Lcom/google/android/material/bottomsheet/BottomSheetBehavior\$c;" &&
            owner.instanceFields.any { it.type == "Lcom/apple/android/music/player/fragment/PlayerMainFragment;" } &&
            method.implementation != null
    },
    parameters = listOf("Landroid/view/View;", "F"),
    returnType = "V",
    strings = listOf("View.NO_ID"),
)

internal object MainActivityCreated : Fingerprint(
    definingClass = "Lcom/apple/android/music/common/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

private const val BLUR_VIEW = "Leightbitlab/com/blurview/BlurView;"
private const val BLUR_TARGET = "Leightbitlab/com/blurview/BlurTarget;"
private const val TABLET_GLASS = "Lapp/voidhack/extension/applemusic/glass/TabletGlass;"

// Export only the styled widget. Inflating either original screen would also start its fragments.
private fun ResourcePatchContext.previewMenu(source: Element, name: String) {
    val preview = source.cloneNode(false) as Element
    for (namespace in listOf("xmlns:android", "xmlns:app")) {
        preview.setAttribute(namespace, source.ownerDocument.documentElement.getAttribute(namespace))
    }
    preview.removeAttribute("android:tag")
    preview.setAttribute("app:menu", "@menu/bottom_navigation_menu_multiply")
    get("res/layout/voidhack_glass_$name.xml", false).outputStream().use { output ->
        TransformerFactory.newInstance().newTransformer().transform(DOMSource(preview), StreamResult(output))
    }
}

private val tabletDrawerResources = resourcePatch {
    execute {
        get("res/layout/fragment_music_content.xml").inputStream().use { source ->
            document(source).use { layout ->
                val bars = layout.getElementsByTagName("com.google.android.material.bottomnavigation.BottomNavigationView")
                val bar = (0 until bars.length).map { bars.item(it) as Element }
                    .single { it.getAttribute("android:id").substringAfter('/') == "bottom_nav_view" }
                previewMenu(bar, "navigation")
            }
        }
        document("res/layout/button_c.xml").use { layout ->
            val icon = layout.getElementsByTagName("ImageView").item(0)
            val glass = layout.createElement("app.voidhack.extension.applemusic.glass.GlassCollectionButton")
            glass.setAttribute("android:layout_width", "@dimen/minimum_button_height")
            glass.setAttribute("android:layout_height", "@dimen/minimum_button_height")
            glass.setAttribute("android:layout_gravity", "center")
            glass.setAttribute("android:importantForAccessibility", "no")
            icon.parentNode.insertBefore(glass, icon)
        }
        document("res/layout-w600dp/activity_main.xml").use { layout ->
            val drawer = layout.getElementsByTagName("com.google.android.material.navigation.NavigationView")
                .item(0) as Element
            drawer.setAttribute("app:itemTextColor", "@color/voidhack_drawer_label")
            drawer.setAttribute("app:itemIconTint", "@color/voidhack_drawer_label")
            drawer.setAttribute("app:insetForeground", "@android:color/transparent")
            drawer.setAttribute("app:bottomInsetScrimEnabled", "false")
            previewMenu(drawer, "drawer")
        }
        // Bound Search's Apple Music / Library tab ripple so long-pressing a tab does not
        // draw an oversized circular highlight over the search bar and results list.
        document("res/layout/fragment_search_view_pager.xml").use { layout ->
            val tabs = layout.getElementsByTagName("com.google.android.material.tabs.TabLayout")
            for (i in 0 until tabs.length) {
                (tabs.item(i) as Element).setAttribute("app:tabUnboundedRipple", "false")
            }
        }
        for (path in listOf("drawable-w600dp/bg_drawer_item_pill.xml", "color/voidhack_drawer_label.xml")) {
            val destination = get("res/$path", false)
            destination.parentFile.mkdirs()
            checkNotNull(MusicContentViewCreated::class.java.getResourceAsStream("/applemusic/glass/$path"))
                .use { input -> destination.outputStream().use { input.copyTo(it) } }
        }
    }
}

@Suppress("unused")
val liquidGlassBottomBarPatch = appleMusicBytecodePatch(
    name = "Liquid Glass bottom bar",
    description = "Adds live refractive glass to Apple Music's mini-player, bottom tabs, tablet sidebar, top navigation, floating buttons, playlist actions and search bar, with an animated selection lens and a glass transition between the mini-player and Now Playing. Android 13 or newer is required for refraction and for adjusting blur and opacity in settings.",
) {
    category("Appearance")
    dependsOn(appleMusicGlassExtension)

    dependsOn(tabletDrawerResources, playerTouchDispatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableSettingsEntry("liquidGlass")
        MusicContentViewCreated.method.addInstruction(
            0,
            "invoke-static/range {p1 .. p1}, $EXTENSION->install(Landroid/view/View;)V",
        )
        val blur = mutableClassDefBy(BLUR_VIEW)
        blur.addBlurUpdateBridge()
        val setup = blur.methods.singleOrNull { it.parameterTypes == listOf(BLUR_TARGET) } ?: run {
            val helper = MusicContentViewCreated.method.instructions.mapNotNull {
                (it as? ReferenceInstruction)?.reference as? MethodReference
            }.distinct().single { it.parameterTypes == listOf(BLUR_VIEW, BLUR_TARGET, "Landroid/app/Activity;") }
            mutableClassDefBy(helper.definingClass).methods.single { it == helper && AccessFlags.STATIC.isSet(it.accessFlags) }
        }
        setup.addInstruction(0, "invoke-static/range {p0 .. p1}, $TABLET_GLASS->bind(${VIEW}${VIEW})V")
        val draw = blur.methods.single { it.name == "draw" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") }
        draw.addInstructionsWithLabels(0,
            """
                invoke-static {p0, p1}, $TABLET_GLASS->draw(${VIEW}Landroid/graphics/Canvas;)Z
                move-result v0
                if-eqz v0, :native_blur
                return-void
            """,
            ExternalLabel("native_blur", draw.getInstruction(0)),
        )
        val materialRefs = patchTabletTopNav()
        patchOptionBlurMaterial(materialRefs)
        patchHazeControls()
        patchArtistActions()
        patchPopupMultiWindowPosition(materialRefs)
        patchTabletSwipeDecorations()
        patchPlayerSlide()
        patchControlDrag()

        val activity = MainActivityCreated.classDef
        val dispatch = activity.methods.single { it.name == "voidhackDispatchPlayerTouch" }
        dispatch.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $EXTENSION->onPlayerControlTouch(Landroid/app/Activity;${TOUCH_EVENT})Z
            move-result v0
            if-eqz v0, :native
            return v0
        """, ExternalLabel("native", dispatch.getInstruction(0)))
    }
}

private fun MutableClass.addBlurUpdateBridge() {
    val detach = methods.single { it.name == "onDetachedFromWindow" }.instructions.toList()
    val controller = detach.filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }.single { it.definingClass == BLUR_VIEW }
    val toggle = detach.filter { it.opcode == Opcode.INVOKE_INTERFACE }
        .map { (it as ReferenceInstruction).reference as MethodReference }.single {
            it.definingClass == controller.type && it.parameterTypes == listOf("Z") && it.returnType == controller.type
        }
    interfaces.add("Lapp/voidhack/extension/applemusic/glass/LiquidGlass\$NativeBlur;")
    addPlayerMethod("glassAutoUpdate", listOf("Z"), "V", 3, """
        iget-object v0, p0, $controller
        invoke-interface {v0, p1}, $toggle
        return-void
    """)
}

private data class MaterialComposeRefs(
    val modifierType: String,
    val shadowRef: MethodReference,
    val bgRef: MethodReference,
    val borderRef: MethodReference,
    val layoutCoordsType: String,
    val nodeCoordType: String,
)

private fun BytecodePatchContext.patchTabletTopNav(): MaterialComposeRefs {
    val topNav = TabletNavTabs.method
    val insns = topNav.instructions.toList()

    // 1. Identify Compose Modifier material chain in top_nav_tabs Row composable (o.invoke).
    val shadowIdx = insns.indexOfFirst { insn ->
        if (insn.opcode != Opcode.INVOKE_STATIC) return@indexOfFirst false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
        ref.definingClass == "Lcom/apple/android/music/utils/ExtensionsKt;" &&
            ref.parameterTypes.size == 3 &&
            ref.parameterTypes[1] == "F" &&
            ref.parameterTypes[0] == ref.returnType
    }
    check(shadowIdx >= 0) { "TopNavCompose: shadow modifier call not found" }
    val shadowRef = (insns[shadowIdx] as ReferenceInstruction).reference as MethodReference
    val modifierType = shadowRef.returnType
    val shapeType = shadowRef.parameterTypes[2].toString()

    val bgIdx = (shadowIdx + 1 until insns.size).first { i ->
        val insn = insns[i]
        if (insn.opcode != Opcode.INVOKE_STATIC) return@first false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@first false
        ref.returnType == modifierType && ref.parameterTypes == listOf(modifierType, "J", shapeType)
    }
    val bgRef = (insns[bgIdx] as ReferenceInstruction).reference as MethodReference
    val bgCall = insns[bgIdx] as FiveRegisterInstruction
    val colorLo = bgCall.registerD
    val colorHi = bgCall.registerE
    check(colorHi == colorLo + 1) { "TopNavCompose: non-contiguous long color registers $colorLo/$colorHi" }

    val borderIdx = (bgIdx + 1 until insns.size).first { i ->
        val insn = insns[i]
        if (insn.opcode != Opcode.INVOKE_STATIC) return@first false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@first false
        ref.returnType == modifierType && ref.parameterTypes == listOf("F", "J", modifierType, shapeType)
    }
    val borderRef = (insns[borderIdx] as ReferenceInstruction).reference as MethodReference
    val borderMoveIdx = borderIdx + 1
    check(insns[borderMoveIdx].opcode == Opcode.MOVE_RESULT_OBJECT) { "TopNavCompose: expected move-result-object after border" }
    val borderResultReg = (insns[borderMoveIdx] as OneRegisterInstruction).registerA

    val onPositionedCallIdx = (shadowIdx - 1 downTo 0).first { i ->
        val insn = insns[i]
        if (insn.opcode != Opcode.INVOKE_STATIC) return@first false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@first false
        ref.returnType == modifierType && ref.parameterTypes.size == 2 && ref.parameterTypes[0] == modifierType
    }
    val function1Type = ((insns[onPositionedCallIdx] as ReferenceInstruction).reference as MethodReference)
        .parameterTypes[1].toString()
    val onPosMoveIdx = onPositionedCallIdx + 1
    check(insns[onPosMoveIdx].opcode == Opcode.MOVE_RESULT_OBJECT) { "TopNavCompose: expected move-result-object after onGloballyPositioned" }
    val cleanModReg = (insns[onPosMoveIdx] as OneRegisterInstruction).registerA

    val onPositionedClassType = (onPositionedCallIdx - 1 downTo 0).firstNotNullOf { i ->
        if (insns[i].opcode == Opcode.NEW_INSTANCE) {
            ((insns[i] as ReferenceInstruction).reference as TypeReference).type
        } else null
    }

    val getBottomTabsIdx = insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == NAV_TABS_VM && ref.name == "getGetBottomTabsLiveData"
    }
    check(getBottomTabsIdx >= 0) { "TopNavCompose: getGetBottomTabsLiveData not found" }

    val tabClickNewIdx = (getBottomTabsIdx + 1 until insns.size).first { insns[it].opcode == Opcode.NEW_INSTANCE }
    val tabClickClassType = ((insns[tabClickNewIdx] as ReferenceInstruction).reference as TypeReference).type
    val clickerCastIdx = (tabClickNewIdx + 1 until insns.size).first { i ->
        insns[i].opcode == Opcode.CHECK_CAST &&
            ((insns[i] as ReferenceInstruction).reference as? TypeReference)?.type == function1Type
    }
    val clickerReg = (insns[clickerCastIdx] as OneRegisterInstruction).registerA

    val iterableCastIdx = (clickerCastIdx + 1 until insns.size).first { i ->
        insns[i].opcode == Opcode.CHECK_CAST &&
            ((insns[i] as ReferenceInstruction).reference as? TypeReference)?.type == "Ljava/lang/Iterable;"
    }
    val listReg = (insns[iterableCastIdx] as OneRegisterInstruction).registerA
    check(listReg < 16 && clickerReg < 16) {
        "TopNavCompose: list/clicker registers out of 4-bit range ($listReg, $clickerReg)"
    }

    val tabItemCallIdx = (iterableCastIdx + 1 until insns.size).first { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == MUSIC_CONTENT_FRAG &&
            ref.parameterTypes.size == 5 &&
            ref.parameterTypes[1] == "J" &&
            ref.returnType == "V"
    }
    val tabItemMethodRef = (insns[tabItemCallIdx] as ReferenceInstruction).reference as MethodReference

    // Inject into TopNavCompose.method in descending index order so indices stay exact.
    topNav.addInstruction(
        iterableCastIdx + 1,
        "invoke-static {v$listReg, v$clickerReg}, $TOP_NAV->onTabsComposed(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    topNav.addInstructions(
        borderMoveIdx + 1,
        """
            invoke-static/range {v$borderResultReg .. v$borderResultReg}, $TOP_NAV->endPillModifier(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$borderResultReg
        """,
    )
    topNav.addInstruction(
        bgIdx,
        "invoke-static/range {v$colorLo .. v$colorHi}, $TOP_NAV->onPillSurfaceColor(J)V",
    )
    topNav.addInstruction(
        onPosMoveIdx + 1,
        "invoke-static/range {v$cleanModReg .. v$cleanModReg}, $TOP_NAV->beginPillModifier(Ljava/lang/Object;)V",
    )

    // 2. Bridge GlassTabClicker onto the tab selection lambda (com.apple.android.music.common.fragment.n).
    val clickClass = mutableClassDefBy(tabClickClassType)
    val clickInvoke = clickClass.methods.single {
        it.name == "invoke" && it.parameterTypes == listOf("Ljava/lang/Object;") && it.returnType == "Ljava/lang/Object;"
    }
    clickClass.interfaces.add(TAB_CLICKER_BRIDGE)
    clickClass.addPlayerMethod(
        "glassClickTab", listOf("Ljava/lang/Object;"), "V", 2,
        """
            invoke-virtual {p0, p1}, $clickInvoke
            return-void
        """,
    )

    // 3. Patch MusicContentFragment.g1: clear native flat active indicator on API 33+ and publish selected tab.
    val musicFrag = mutableClassDefBy(MUSIC_CONTENT_FRAG)
    val g1 = musicFrag.methods.single {
        it.name == tabItemMethodRef.name &&
            it.parameterTypes == tabItemMethodRef.parameterTypes &&
            it.returnType == "V"
    }
    val g1Insns = g1.instructions.toList()
    val getSelectedTabIdx = g1Insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == NAV_TABS_VM && ref.name == "getSelectedTab"
    }
    check(getSelectedTabIdx >= 0) { "MusicContentFragment tab composable: getSelectedTab not found" }
    val tabModelType = tabItemMethodRef.parameterTypes[0].toString()
    val tabReg = (getSelectedTabIdx - 1 downTo 0).firstNotNullOf { i ->
        val insn = g1Insns[i]
        if (insn.opcode == Opcode.IGET_OBJECT) {
            val f = (insn as ReferenceInstruction).reference as FieldReference
            if (f.definingClass == tabModelType) (insn as TwoRegisterInstruction).registerB else null
        } else null
    }
    val searchSgetIdx = (getSelectedTabIdx + 1 until g1Insns.size).first { i ->
        g1Insns[i].opcode == Opcode.SGET_OBJECT &&
            ((g1Insns[i] as ReferenceInstruction).reference as FieldReference).name == "SEARCH"
    }
    val selectedReg = (searchSgetIdx - 1 downTo getSelectedTabIdx).firstNotNullOf { i ->
        if (g1Insns[i].opcode == Opcode.MOVE) (g1Insns[i] as TwoRegisterInstruction).registerA else null
    }
    check(tabReg < 16 && selectedReg < 16) {
        "MusicContentFragment tab composable: tab/selected registers out of 4-bit range ($tabReg, $selectedReg)"
    }
    // Insert after SEARCH sget-object (the merge target of the boolean branch) so both true/false paths run it.
    g1.addInstruction(
        searchSgetIdx + 1,
        "invoke-static {v$tabReg, v$selectedReg}, $TOP_NAV->onTabSelected(Ljava/lang/Object;Z)V",
    )
    g1.addInstructions(
        0,
        """
            invoke-static/range {p2 .. p3}, $TOP_NAV->activeIndicatorColor(J)J
            move-result-wide p2
        """,
    )

    // 3b. Capture the actual Compose active tab color (AppleColors.keyColor) so the dragged
    // glass lens ink matches the resting selected tab color across dark/light themes.
    val constructors = g1Insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.name == "<init>" }
    for ((capture, arity) in listOf(listOf("Z") to 2, listOf(MUSIC_CONTENT_FRAG, tabModelType, "Z") to 3)) {
        val lambda = constructors.single { it.parameterTypes == capture }
        val colorMethod = mutableClassDefBy(lambda.definingClass).methods.single {
            it.name == "invoke" && it.parameterTypes == List(arity) { "Ljava/lang/Object;" }
        }
        val colorInsns = colorMethod.instructions.toList()
        val selectedBoolIdx = colorInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_BOOLEAN &&
                ((insn as ReferenceInstruction).reference as FieldReference).definingClass == colorMethod.definingClass
        }
        check(selectedBoolIdx >= 0) { "${colorMethod.definingClass}: selected boolean read not found" }
        val activeColorIdx = (selectedBoolIdx + 1 until colorInsns.size).first { i ->
            colorInsns[i].opcode == Opcode.IGET_WIDE &&
                ((colorInsns[i] as ReferenceInstruction).reference as FieldReference).type == "J"
        }
        val colorReg = (colorInsns[activeColorIdx] as TwoRegisterInstruction).registerA
        colorMethod.addInstruction(
            activeColorIdx + 1,
            "invoke-static/range {v$colorReg .. v${colorReg + 1}}, $TOP_NAV->onActiveTabColor(J)V",
        )
    }

    // 4. Patch onGloballyPositioned callback (C3295k0.invoke) to publish Row LayoutCoordinates & top_nav_blur.
    val posClass = mutableClassDefBy(onPositionedClassType)
    val posInvoke = posClass.methods.single {
        it.name == "invoke" && it.parameterTypes == listOf("Ljava/lang/Object;")
    }
    val posInsns = posInvoke.instructions.toList()
    val setCoordsIdx = posInsns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == NAV_TABS_VM && ref.name == "setTopNavTabsCoordinates"
    }
    check(setCoordsIdx >= 0) { "TopNav onGloballyPositioned: setTopNavTabsCoordinates not found" }
    val setCoordsRef = (posInsns[setCoordsIdx] as ReferenceInstruction).reference as MethodReference
    val layoutCoordsType = setCoordsRef.parameterTypes.single().toString()
    val coordsReg = (posInsns[setCoordsIdx] as FiveRegisterInstruction).registerD
    val blurGetIdx = (setCoordsIdx + 1 until posInsns.size).first { i ->
        posInsns[i].opcode == Opcode.IGET_OBJECT &&
            ((posInsns[i] as ReferenceInstruction).reference as FieldReference).type == BLUR_VIEW
    }
    val blurReg = (posInsns[blurGetIdx] as TwoRegisterInstruction).registerA
    val blurIfEqzIdx = blurGetIdx + 1
    check(posInsns[blurIfEqzIdx].opcode == Opcode.IF_EQZ) { "TopNav onGloballyPositioned: expected if-eqz after BlurView field" }

    posInvoke.addInstruction(
        blurIfEqzIdx + 1,
        "invoke-static/range {v$blurReg .. v$blurReg}, $TOP_NAV->onRowPositioned($VIEW)V",
    )
    posInvoke.addInstruction(
        setCoordsIdx + 1,
        "invoke-static/range {v$coordsReg .. v$coordsReg}, $TOP_NAV->onRowCoordinates(Ljava/lang/Object;)V",
    )

    // 5. Bridge GlassRowLayout onto Compose NodeCoordinator so GlassTopNav reads exact child bounds with zero reflection.
    val layoutCoordsClass = classDefBy(layoutCoordsType)
    val sizeMethod = layoutCoordsClass.methods.single { it.parameterTypes.isEmpty() && it.returnType == "J" }
    val localPosIfaceMethod = layoutCoordsClass.methods.single {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
            it.parameterTypes == listOf(layoutCoordsType, "J") &&
            it.returnType == "J"
    }
    val layoutNodeType = LayoutNodeInsertError.classDef.type
    val layoutNodeClass = classDefBy(layoutNodeType)
    // LayoutInfo.childrenInfo (w()) is a 3-instruction delegator to LayoutNode.foldedChildren (A()) -> List<LayoutNode>.
    val childrenMethod = layoutNodeClass.methods.single { method ->
        if (method.parameterTypes.isNotEmpty() || method.returnType != "Ljava/util/List;") return@single false
        val body = method.implementation?.instructions?.toList() ?: return@single false
        body.size == 3 && body[0].opcode == Opcode.INVOKE_VIRTUAL && run {
            val ref = (body[0] as ReferenceInstruction).reference as MethodReference
            ref.definingClass == layoutNodeType && ref.parameterTypes.isEmpty() && ref.returnType == "Ljava/util/List;"
        }
    }

    var nodeCoordType: String? = null
    var nodeFieldRef: FieldReference? = null
    classDefForEach { cls ->
        if (nodeCoordType != null) return@classDefForEach
        if (!AccessFlags.ABSTRACT.isSet(cls.accessFlags) || !cls.interfaces.contains(layoutCoordsType)) return@classDefForEach
        val field = cls.instanceFields.singleOrNull {
            it.type == layoutNodeType && AccessFlags.FINAL.isSet(it.accessFlags)
        } ?: return@classDefForEach
        nodeCoordType = cls.type
        nodeFieldRef = field
    }
    val resolvedNodeCoordType = checkNotNull(nodeCoordType) { "Compose NodeCoordinator not found" }
    val resolvedNodeField = checkNotNull(nodeFieldRef) { "Compose NodeCoordinator.layoutNode field not found" }

    var nodeChainField: FieldReference? = null
    var outerCoordField: FieldReference? = null
    for (field in layoutNodeClass.instanceFields) {
        if (!AccessFlags.FINAL.isSet(field.accessFlags)) continue
        val chainCls = classDefByOrNull(field.type) ?: continue
        if (chainCls.instanceFields.none { it.type == layoutNodeType }) continue
        val outer = chainCls.instanceFields.singleOrNull { it.type == resolvedNodeCoordType } ?: continue
        nodeChainField = field
        outerCoordField = outer
        break
    }
    val resolvedChainField = checkNotNull(nodeChainField) { "Compose LayoutNode.nodes field not found" }
    val resolvedOuterField = checkNotNull(outerCoordField) { "Compose NodeChain.outerCoordinator field not found" }

    val nodeCoord = mutableClassDefBy(resolvedNodeCoordType)
    nodeCoord.interfaces.add(ROW_LAYOUT_BRIDGE)
    nodeCoord.addPlayerMethod(
        "glassRowChildren", emptyList(), "Ljava/util/List;", 2,
        """
            iget-object v0, p0, ${resolvedNodeField.definingClass}->${resolvedNodeField.name}:${resolvedNodeField.type}
            invoke-virtual {v0}, $layoutNodeType->${childrenMethod.name}()Ljava/util/List;
            move-result-object v0
            return-object v0
        """,
    )
    nodeCoord.addPlayerMethod(
        "glassChildOffset", listOf("Ljava/lang/Object;"), "J", 5,
        """
            check-cast p1, $layoutNodeType
            iget-object v0, p1, ${resolvedChainField.definingClass}->${resolvedChainField.name}:${resolvedChainField.type}
            iget-object v0, v0, ${resolvedOuterField.definingClass}->${resolvedOuterField.name}:${resolvedOuterField.type}
            const-wide/16 v1, 0x0
            invoke-virtual {p0, v0, v1, v2}, $resolvedNodeCoordType->${localPosIfaceMethod.name}(${layoutCoordsType}J)J
            move-result-wide v0
            return-wide v0
        """,
    )
    nodeCoord.addPlayerMethod(
        "glassChildSize", listOf("Ljava/lang/Object;"), "J", 4,
        """
            check-cast p1, $layoutNodeType
            iget-object v0, p1, ${resolvedChainField.definingClass}->${resolvedChainField.name}:${resolvedChainField.type}
            iget-object v0, v0, ${resolvedOuterField.definingClass}->${resolvedOuterField.name}:${resolvedOuterField.type}
            invoke-virtual {v0}, $resolvedNodeCoordType->${sizeMethod.name}()J
            move-result-wide v0
            return-wide v0
        """,
    )

    return MaterialComposeRefs(modifierType, shadowRef, bgRef, borderRef, layoutCoordsType, resolvedNodeCoordType)
}

private fun BytecodePatchContext.patchOptionBlurMaterial(refs: MaterialComposeRefs) {
    // 1. DropdownMenu popup over option_button_blur (Ba/D.invoke).
    val dropdown = DropdownMenuCompose.method
    val dropInsns = dropdown.instructions.toList()
    val androidViewIdx = dropInsns.indexOfFirst { insn ->
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@indexOfFirst false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
        ref.returnType == "V" &&
            ref.parameterTypes.size == 6 &&
            ref.parameterTypes[1] == refs.modifierType &&
            ref.parameterTypes[4] == "I" &&
            ref.parameterTypes[5] == "I"
    }
    check(androidViewIdx >= 0) { "DropdownMenuCompose: AndroidView call not found" }
    val androidViewRef = (dropInsns[androidViewIdx] as ReferenceInstruction).reference as MethodReference

    // fillMaxWidth produces the clean dropdown modifier before Apple adds its
    // color scheme, shadow, background and stroke (inlined on 7.0.x).
    val cleanCall = (androidViewIdx + 1 until dropInsns.size).first { i ->
        val ref = (dropInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.returnType == refs.modifierType && ref.parameterTypes == listOf(refs.modifierType, "F")
    }
    check(dropInsns[cleanCall + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
    val dropCleanReg = (dropInsns[cleanCall + 1] as OneRegisterInstruction).registerA
    val dropBorderIdx = dropInsns.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_STATIC && (insn as ReferenceInstruction).reference == refs.borderRef
    }
    check(dropBorderIdx >= 0) { "DropdownMenuCompose: border modifier call not found" }
    val dropBorderMoveIdx = dropBorderIdx + 1
    check(dropInsns[dropBorderMoveIdx].opcode == Opcode.MOVE_RESULT_OBJECT)
    val dropResReg = (dropInsns[dropBorderMoveIdx] as OneRegisterInstruction).registerA

    dropdown.addInstructions(
        dropBorderMoveIdx + 1,
        """
            invoke-static/range {v$dropResReg .. v$dropResReg}, $TABLET_GLASS->endMaterialModifier(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$dropResReg
        """,
    )
    dropdown.addInstruction(
        cleanCall + 2,
        "invoke-static/range {v$dropCleanReg .. v$dropCleanReg}, $TABLET_GLASS->beginMaterialModifier(Ljava/lang/Object;)V",
    )
    dropdown.addInstruction(
        androidViewIdx + 1,
        "invoke-static {}, $TABLET_GLASS->markOptionBlur()V",
    )

    // Compose feeds such as New supply Haze instead of a local BlurTarget. Their menus
    // can still use the activity's live backdrop across the popup window.
    fun localCast(type: String) = (0 until androidViewIdx).single { i ->
        val insn = dropInsns[i]
        insn.opcode == Opcode.CHECK_CAST && ((insn as ReferenceInstruction).reference as TypeReference).type == type
    }
    val activityCast = localCast("Landroid/app/Activity;")
    val targetCast = localCast(BLUR_TARGET)
    check(activityCast < targetCast)
    val activityReg = (dropInsns[activityCast] as OneRegisterInstruction).registerA
    val targetReg = (dropInsns[targetCast] as OneRegisterInstruction).registerA
    dropdown.addInstructionsWithLabels(
        targetCast,
        """
            if-nez v$targetReg, :check_target
            invoke-static/range {v$activityReg .. v$activityReg}, $TABLET_GLASS->findDropdownBlurTarget(Landroid/app/Activity;)$VIEW
            move-result-object v$targetReg
        """,
        ExternalLabel("check_target", dropdown.getInstruction(targetCast)),
    )

    // 2. Floating circular/pill option buttons over option_button_blur (Ba/C.e).
    // The native menu owner constructs this exact dropdown lambda and hosts
    // the floating button composable. R8 flattens its package in 7.1.
    val dropdownType = dropdown.definingClass
    val owners = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.methods.any { method -> method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == dropdownType
            } == true }) owners += cls.type
    }
    val optMethod = owners.flatMap { mutableClassDefBy(it).methods }.single { method ->
        val calls = method.implementation?.instructions?.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.orEmpty()
        calls.containsAll(listOf(androidViewRef, refs.shadowRef, refs.bgRef, refs.borderRef))
    }
    val optInsns = optMethod.instructions.toList()
    val optAndroidViewIdx = optInsns.indexOfFirst { (it as? ReferenceInstruction)?.reference == androidViewRef }
    val optShadowIdx = optInsns.indexOfFirst { (it as? ReferenceInstruction)?.reference == refs.shadowRef }
    val optHazeIdx = (optAndroidViewIdx + 1 until optShadowIdx).single { index ->
        val call = (optInsns[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.returnType == refs.modifierType && call.parameterTypes.firstOrNull() == refs.modifierType &&
            call.parameterTypes.size >= 3 && call.parameterTypes[1].startsWith("L") && call.parameterTypes[2].startsWith("L")
    }
    val optBorderIdx = optInsns.indexOfFirst { (it as? ReferenceInstruction)?.reference == refs.borderRef }
    val modifierJoin = (optHazeIdx + 1 until optShadowIdx).single { index ->
        val call = (optInsns[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == refs.modifierType && call.returnType == refs.modifierType &&
            call.parameterTypes == listOf(refs.modifierType)
    }
    check(optInsns[modifierJoin + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
    val optCleanReg = (optInsns[modifierJoin + 1] as OneRegisterInstruction).registerA
    val optBorderMoveIdx = optBorderIdx + 1
    check(optInsns[optBorderMoveIdx].opcode == Opcode.MOVE_RESULT_OBJECT)
    val optResReg = (optInsns[optBorderMoveIdx] as OneRegisterInstruction).registerA

    optMethod.addInstructions(
        optBorderMoveIdx + 1,
        """
            invoke-static/range {v$optResReg .. v$optResReg}, $TABLET_GLASS->endMaterialModifier(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$optResReg
        """,
    )
    optMethod.addInstruction(
        modifierJoin + 2,
        "invoke-static/range {v$optCleanReg .. v$optCleanReg}, $TABLET_GLASS->beginMaterialModifier(Ljava/lang/Object;)V",
    )
    check(optInsns[optHazeIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
    for (index in listOf(optHazeIdx + 2, optAndroidViewIdx + 1)) {
        optMethod.addInstruction(index, "invoke-static {}, $TABLET_GLASS->markOptionBlur()V")
    }

    val haze = (optInsns[optHazeIdx] as ReferenceInstruction).reference as MethodReference
    if (haze.parameterTypes.size == 3) patchSearchMaterial(haze)
}

private fun BytecodePatchContext.patchSearchMaterial(haze: MethodReference) {
    val modifier = haze.returnType
    val search = mutableListOf<MethodReference>()
    classDefForEach { owner ->
        owner.methods.filterTo(search) { method ->
            method.parameterTypes.size == 12 && method.parameterTypes.slice(1..3) == listOf("Ljava/lang/String;", "Z", "Z") &&
                method.implementation?.instructions?.any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.returnType == modifier && call.parameterTypes.take(3) == haze.parameterTypes
                } == true
        }
    }
    val target = search.single()
    val method = mutableClassDefBy(target.definingClass).methods.single { it == target }
    val body = method.instructions.toList()
    val hazeIndex = body.indexOfFirst {
        val call = (it as? ReferenceInstruction)?.reference as? MethodReference
        call?.returnType == modifier && call.parameterTypes.take(3) == haze.parameterTypes
    }
    val tintIndex = (hazeIndex + 2 until body.size).single { index ->
        val call = (body[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.returnType == modifier && call.parameterTypes == listOf(modifier, target.parameterTypes[4], "J", target.parameterTypes[10], "I")
    }
    check(body[hazeIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT && body[tintIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
    val clean = (body[tintIndex] as RegisterRangeInstruction).startRegister
    val tinted = (body[tintIndex + 1] as OneRegisterInstruction).registerA
    method.addInstructions(tintIndex + 2, """
        invoke-static/range {v$tinted .. v$tinted}, $TABLET_GLASS->endMaterialModifier(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$tinted
    """)
    method.addInstruction(tintIndex, "invoke-static/range {v$clean .. v$clean}, $TABLET_GLASS->beginMaterialModifier(Ljava/lang/Object;)V")
    method.addInstruction(hazeIndex + 2, "invoke-static {}, $TABLET_GLASS->markOptionBlur()V")
}

private fun BytecodePatchContext.patchHazeControls() {
    val lookup = HazeEffectLookup.method
    mutableClassDefBy(lookup.parameterTypes.first().toString()).addHazeRefreshBridge()
    val instructions = lookup.instructions.toList()
    val paramsIndex = instructions.indices.single { index ->
        val call = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.name == "<init>" && call.parameterTypes.size == 10 &&
            call.parameterTypes.take(7) == listOf("F", "F", "F", "J", "J", "Ljava/util/List;", "F")
    }
    val constructor = instructions[paramsIndex] as RegisterRangeInstruction
    val params = ((constructor as ReferenceInstruction).reference as MethodReference).definingClass
    val factory = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .single { it.parameterTypes == listOf(lookup.parameterTypes.first(), params) }
    val body = classDefBy(factory.definingClass).methods.single { it == factory }.implementation!!.instructions.toList()
    val contextIndex = body.indices.single { index ->
        val field = (body[index] as? ReferenceInstruction)?.reference as? FieldReference
        field?.definingClass == "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;" &&
            ((body.getOrNull(index + 3) as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Landroid/content/Context;"
    }
    val contextLocal = (body[contextIndex] as ReferenceInstruction).reference as FieldReference
    val readLocal = (body[contextIndex + 1] as ReferenceInstruction).reference as MethodReference
    val wrapper = body.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .single { it.name == "<init>" && it.parameterTypes == listOf("Landroid/graphics/RenderEffect;") }
    val endTrace = instructions.indexOfFirst {
        val call = (it as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == "Landroid/os/Trace;" && call.name == "endSection"
    }
    check(endTrace > paramsIndex && instructions[endTrace + 1].opcode == Opcode.RETURN_OBJECT)
    val result = (instructions[endTrace + 1] as OneRegisterInstruction).registerA
    val base = constructor.startRegister
    check(constructor.registerCount == 13 && base + 11 < 16 && result < 16)
    val context = base + 1
    val node = base + 8
    lookup.addInstructionsWithLabels(paramsIndex + 1, """
        if-nez v${base + 10}, :native_haze
        if-nez v${base + 11}, :native_haze
        move v${base + 2}, v$context
        move-object/from16 v$node, p0
        sget-object v$context, $contextLocal
        invoke-static {v$node, v$context}, $readLocal
        move-result-object v$context
        check-cast v$context, Landroid/content/Context;
        invoke-static/range {v$context .. v${base + 7}}, $GLASS_HAZE->create(Landroid/content/Context;FFJJ)Landroid/graphics/RenderEffect;
        move-result-object v$context
        if-eqz v$context, :native_haze
        invoke-static {v$node}, $GLASS_HAZE->track($HAZE_NODE_BRIDGE)V
        new-instance v$result, ${wrapper.definingClass}
        invoke-direct {v$result, v$context}, $wrapper
        goto/16 :finish_haze
    """, ExternalLabel("native_haze", lookup.getInstruction(paramsIndex + 1)),
        ExternalLabel("finish_haze", lookup.getInstruction(endTrace)))
}

private fun MutableClass.addHazeRefreshBridge() {
    val bodies = methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" }
        .mapNotNull { it.implementation?.instructions?.toList() }
    val (read, draw) = bodies.flatMap { body ->
        body.indices.mapNotNull { index ->
            if (body[index].opcode != Opcode.CONST || (body[index] as NarrowLiteralInstruction).narrowLiteral != 524283 ||
                body.getOrNull(index - 1)?.opcode != Opcode.IGET || body.getOrNull(index + 1)?.opcode != Opcode.AND_INT_2ADDR ||
                body.getOrNull(index + 6)?.opcode != Opcode.IF_EQZ || body.getOrNull(index + 7)?.opcode != Opcode.INVOKE_STATIC
            ) return@mapNotNull null
            body[index - 1] to body[index + 7]
        }
    }.single()
    val flags = (read as ReferenceInstruction).reference as FieldReference
    val invalidateDraw = (draw as ReferenceInstruction).reference as MethodReference
    check(flags.definingClass == type && flags.type == "I")
    check(invalidateDraw.returnType == "V" && invalidateDraw.parameterTypes.single().toString() in interfaces)
    check((read as TwoRegisterInstruction).registerB == (draw as FiveRegisterInstruction).registerC)
    val dirtyBit = 32
    check(bodies.any { body ->
        body.indices.any { index ->
            body[index].opcode == Opcode.OR_INT_LIT8 && (body[index] as NarrowLiteralInstruction).narrowLiteral == dirtyBit &&
                body.getOrNull(index - 1)?.opcode == Opcode.IGET && (body[index - 1] as ReferenceInstruction).reference == flags &&
                body.getOrNull(index + 1)?.opcode == Opcode.IPUT && (body[index + 1] as ReferenceInstruction).reference == flags
        }
    })

    interfaces.add(HAZE_NODE_BRIDGE)
    addPlayerMethod("glassRefreshHaze", emptyList(), "V", 2, """
        iget v0, p0, $flags
        or-int/lit8 v0, v0, $dirtyBit
        iput v0, p0, $flags
        invoke-static {p0}, $invalidateDraw
        return-void
    """)
}

/**
 * Fixes Compose PopupLayout misplacement in multi-window / freeform (e.g. Samsung Pop-up View and
 * split-screen). Apple Music's bundled PopupLayout computes anchor bounds via localToScreen() but
 * passes 0-based visible window dimensions to PopupPositionProvider and then subtracts
 * composeView.getLocationOnScreen(), causing right-aligned DropdownMenus to fail bounds checks,
 * fall back to windowWidth - popupWidth, become negative after subtracting window X, and clamp to
 * the top-left of the freeform window. Using localToWindow() for top-level popups and writing the
 * resulting window-relative coordinates directly to TYPE_APPLICATION_SUB_PANEL keeps fullscreen
 * identical while fixing freeform and split-screen placement on both axes.
 */
private fun BytecodePatchContext.patchPopupMultiWindowPosition(refs: MaterialComposeRefs) {
    val layoutCoordsType = refs.layoutCoordsType
    val layoutCoordsJMethods = classDefBy(layoutCoordsType).methods
        .filter { it.parameterTypes == listOf("J") && it.returnType == "J" }
        .map { it.name }
        .toSet()
    // 7.0.x inlines the window transform in NodeCoordinator. On 7.1 it
    // delegates to the Compose owner's matrix-only transform. The screen
    // transform additionally reads and adds the window's screen offset.
    fun mapsToWindow(body: Iterable<Instruction>) =
        body.any { it.opcode == Opcode.IGET_OBJECT &&
            ((it as ReferenceInstruction).reference as FieldReference).type == "[F" } &&
        body.none { it.opcode == Opcode.IGET_WIDE } &&
        body.any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.parameterTypes == listOf("J", "[F") && ref.returnType == "J"
        }
    val candidates = classDefBy(refs.nodeCoordType).methods.filter { method ->
        method.name in layoutCoordsJMethods && method.parameterTypes == listOf("J") && method.returnType == "J" &&
            method.implementation?.instructions?.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == refs.nodeCoordType && ref.parameterTypes == listOf("J") && ref.returnType == "J"
            } == true
    }
    val localToWindowMethod = candidates.singleOrNull { mapsToWindow(it.implementation!!.instructions) } ?: run {
        val transforms = mutableSetOf<MethodReference>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Landroidx/compose/ui/platform/") && cls.superclass == "Landroid/view/ViewGroup;") {
                cls.methods.filter { it.parameterTypes == listOf("J") && it.returnType == "J" &&
                    it.implementation?.instructions?.let(::mapsToWindow) == true }.forEach { transforms.add(it) }
            }
        }
        candidates.single { method ->
            method.implementation!!.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                insn.opcode == Opcode.INVOKE_INTERFACE && transforms.any {
                    it.name == ref?.name && it.parameterTypes == ref.parameterTypes &&
                        ref.definingClass in classDefBy(it.definingClass).interfaces
                }
            }
        }
    }

    val popupClass = mutableClassDefBy(PopupLayoutVisibleBounds.classDef.type)

    // 1. In PopupLayout.updatePosition(), keep window-relative popup coordinates directly without
    //    subtracting composeView.getLocationOnScreen().
    val updatePosition = popupClass.methods.single { method ->
        if (method.parameterTypes.isNotEmpty() || method.returnType != "V") return@single false
        val body = method.implementation?.instructions ?: return@single false
        var hasLocOnScreen = false
        var hasUpdateViewLayout = false
        for (insn in body) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass == VIEW && ref.name == "getLocationOnScreen") hasLocOnScreen = true
            else if (ref.definingClass == "Landroid/view/ViewManager;" && ref.name == "updateViewLayout") {
                hasUpdateViewLayout = true
            }
        }
        hasLocOnScreen && hasUpdateViewLayout
    }
    val posInsns = updatePosition.instructions.toList()
    val locOnScreenIdx = posInsns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == VIEW && ref.name == "getLocationOnScreen"
    }
    val isInPopupIdx = (locOnScreenIdx + 1 until posInsns.size - 1).first { i ->
        val insn = posInsns[i]
        insn.opcode == Opcode.IGET_BOOLEAN &&
            ((insn as ReferenceInstruction).reference as FieldReference).definingClass == popupClass.type &&
            posInsns[i + 1].opcode == Opcode.IF_EQZ
    }
    val isInPopupField = (posInsns[isInPopupIdx] as ReferenceInstruction).reference as FieldReference
    val flagReg = (posInsns[isInPopupIdx] as TwoRegisterInstruction).registerA
    check(flagReg < 16) { "PopupLayout.updatePosition: flag register out of 4-bit range ($flagReg)" }
    updatePosition.replaceInstruction(isInPopupIdx, "const/4 v$flagReg, 0x1")

    // 2. In PopupLayout.updateParentBounds(), use localToWindow() for top-level popups (!isInPopup)
    //    so anchorBounds shares the 0-based coordinate space of visible windowSize.
    val updateParentBounds = popupClass.methods.single { method ->
        if (method.parameterTypes.isNotEmpty() || method.returnType != "V") return@single false
        val body = method.implementation?.instructions ?: return@single false
        var hasParentCoords = false
        var hasCoordsPos = false
        for (insn in body) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass == popupClass.type && ref.name == "getParentLayoutCoordinates") {
                hasParentCoords = true
            } else if (ref.definingClass == layoutCoordsType &&
                ref.parameterTypes == listOf("J") &&
                ref.returnType == "J"
            ) {
                hasCoordsPos = true
            }
        }
        hasParentCoords && hasCoordsPos
    }
    val parentInsns = updateParentBounds.instructions.toList()
    val screenPosIdx = parentInsns.indexOfFirst { insn ->
        if (insn.opcode != Opcode.INVOKE_INTERFACE) return@indexOfFirst false
        val ref = (insn as ReferenceInstruction).reference as MethodReference
        ref.definingClass == layoutCoordsType && ref.parameterTypes == listOf("J") && ref.returnType == "J"
    }
    check(screenPosIdx >= 0 && parentInsns[screenPosIdx + 1].opcode == Opcode.MOVE_RESULT_WIDE) {
        "PopupLayout.updateParentBounds: localToScreen call or move-result-wide not found"
    }
    val screenCall = parentInsns[screenPosIdx] as FiveRegisterInstruction
    val coordsReg = screenCall.registerC
    val zeroLo = screenCall.registerD
    val zeroHi = screenCall.registerE
    val resReg = (parentInsns[screenPosIdx + 1] as OneRegisterInstruction).registerA
    val thisReg = checkNotNull(updateParentBounds.implementation).registerCount - 1
    val shrInsn = parentInsns[screenPosIdx + 3]
    check(shrInsn.opcode == Opcode.SHR_LONG) {
        "PopupLayout.updateParentBounds: expected shr-long at +3, got ${shrInsn.opcode}"
    }
    val tempReg = (shrInsn as ThreeRegisterInstruction).registerA
    check(
        tempReg < 16 && thisReg < 16 &&
            tempReg !in setOf(coordsReg, zeroLo, zeroHi, resReg, resReg + 1, thisReg),
    ) {
        "PopupLayout.updateParentBounds: unsafe temp register $tempReg (this=$thisReg)"
    }
    updateParentBounds.addInstructionsWithLabels(
        screenPosIdx,
        """
            iget-boolean v$tempReg, v$thisReg, ${isInPopupField.definingClass}->${isInPopupField.name}:Z
            if-nez v$tempReg, :use_screen
            invoke-interface {v$coordsReg, v$zeroLo, v$zeroHi}, $layoutCoordsType->${localToWindowMethod.name}(J)J
            move-result-wide v$resReg
            goto :after_pos
        """,
        ExternalLabel("use_screen", updateParentBounds.getInstruction(screenPosIdx)),
        ExternalLabel("after_pos", updateParentBounds.getInstruction(screenPosIdx + 2)),
    )
}

private fun BytecodePatchContext.patchTabletSwipeDecorations() {
    // 1. Epoxy swipe-to-Play-Next / Delete decorator (Search, Album, Playlist, Recently Searched):
    //    - Uses itemView.getRight() instead of itemView.getWidth() for swipe width calculations,
    //      which over-extends swipe strips on horizontally padded tablet rows.
    //    - Treats swipeProgress == 0f as the right-swipe branch and paints ic_swipe_playnext at
    //      itemView.left - margin - iconW into the tablet's left margin on the final recover frame.
    val epoxySwipe = EpoxySwipeDraw.method
    val epoxyInsns = epoxySwipe.instructions.toList()
    var widthFixes = 0
    for (i in 0 until epoxyInsns.size - 2) {
        val insn = epoxyInsns[i]
        if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue
        val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: continue
        if (ref.definingClass != VIEW || ref.name != "getRight" || ref.parameterTypes.isNotEmpty() || ref.returnType != "I") {
            continue
        }
        if (epoxyInsns[i + 1].opcode != Opcode.MOVE_RESULT || epoxyInsns[i + 2].opcode != Opcode.INT_TO_FLOAT) {
            continue
        }
        val reg = (insn as FiveRegisterInstruction).registerC
        epoxySwipe.replaceInstruction(i, "invoke-virtual {v$reg}, $VIEW->getWidth()I")
        widthFixes++
    }
    check(widthFixes == 4) { "EpoxySwipeDraw: expected 4 getRight()->int-to-float sites, found $widthFixes" }
    epoxySwipe.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p2 .. p4}, $TABLET_GLASS->prepareSwipeCanvas(${VIEW}FLandroid/graphics/Canvas;)Z
            move-result v0
            if-eqz v0, :proceed
            return-void
        """,
        ExternalLabel("proceed", epoxySwipe.getInstruction(0)),
    )

    // 2. Library details ItemTouchHelper swipe decorator: clip to row bounds and skip dX == 0 drawing.
    val libSwipe = LibrarySwipeDraw.method
    val libInsns = libSwipe.instructions.toList()
    val regCount = checkNotNull(libSwipe.implementation).registerCount
    val p0 = regCount - 8
    val canvasReg = libInsns.take(6).firstNotNullOf { insn ->
        if (insn.opcode == Opcode.MOVE_OBJECT_FROM16 && (insn as TwoRegisterInstruction).registerB == p0 + 1) {
            insn.registerA
        } else null
    }
    val dxReg = libInsns.take(6).firstNotNullOf { insn ->
        if (insn.opcode == Opcode.MOVE_FROM16 && (insn as TwoRegisterInstruction).registerB == p0 + 4) {
            insn.registerA
        } else null
    }
    val itemViewIdx = libInsns.indexOfFirst { insn ->
        insn.opcode == Opcode.IGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as FieldReference).type == VIEW
    }
    check(itemViewIdx >= 0) { "LibrarySwipeDraw: itemView iget-object not found" }
    val itemViewReg = (libInsns[itemViewIdx] as TwoRegisterInstruction).registerA
    val actionCheckIdx = (itemViewIdx + 1 until libInsns.size).first { libInsns[it].opcode == Opcode.IF_NE }
    val superIdx = libInsns.indexOfLast { it.opcode == Opcode.INVOKE_SUPER_RANGE }
    check(superIdx > actionCheckIdx) { "LibrarySwipeDraw: super onChildDraw call not found" }
    val scratchReg = (libInsns[actionCheckIdx] as TwoRegisterInstruction).registerB
    check(itemViewReg < 16 && dxReg < 16 && canvasReg < 16 && scratchReg < 16) {
        "LibrarySwipeDraw: registers out of 4-bit range ($itemViewReg, $dxReg, $canvasReg, $scratchReg)"
    }
    libSwipe.addInstructionsWithLabels(
        actionCheckIdx + 1,
        """
            invoke-static {v$itemViewReg, v$dxReg, v$canvasReg}, $TABLET_GLASS->prepareSwipeCanvas(${VIEW}FLandroid/graphics/Canvas;)Z
            move-result v$scratchReg
            if-nez v$scratchReg, :skip_swipe_draw
        """,
        ExternalLabel("skip_swipe_draw", libSwipe.getInstruction(superIdx)),
    )
}

private fun BytecodePatchContext.patchPlayerSlide() {
    val host = PlayerSheetSlide.classDef
    val slide = PlayerSheetSlide.method
    val updateViews = host.methods.single {
        it.name == "d" && it.parameterTypes == listOf("F") && it.returnType == "V"
    }
    val layoutCall = updateViews.instructions.withIndex().single { (_, instruction) ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.name == "setLayoutParams" && reference.parameterTypes == listOf(LAYOUT_PARAMS)
    }
    val registers = layoutCall.value as FiveRegisterInstruction
    updateViews.replaceInstruction(
        layoutCall.index,
        "invoke-static {v${registers.registerC}, v${registers.registerD}}, " +
            "$EXTENSION->layoutPlayerBackground($VIEW$LAYOUT_PARAMS)V",
    )

    // The native callback reuses p1. Keep the original sheet and progress in the
    // wrapper and publish them after the native artwork and visibility updates.
    host.methods.remove(slide)
    slide.setName("glassNativeSlide")
    host.methods.add(slide)
    host.addPlayerMethod("b", listOf(VIEW, "F"), "V", 3,
        """
            invoke-virtual {p0, p1, p2}, $slide
            invoke-static {p1, p2}, $EXTENSION->onPlayerSlide(${VIEW}F)V
            return-void
        """,
    )
}

private fun BytecodePatchContext.patchControlDrag() {
    val behavior = mutableClassDefBy(BEHAVIOR)
    fun method(name: String, returnType: String, vararg parameters: String) =
        behavior.methods.single {
            it.name == name && it.returnType == returnType && it.parameterTypes == parameters.toList()
        }

    val fromView = method("D", BEHAVIOR, VIEW)
    val top = method("G", "I", "I")
    val onSlide = method("B", "V", "I")
    val setInternalState = method("N", "V", "I")
    val settle = method("P", "V", VIEW, "I", "Z")
    val intercept = method("l", "Z", COORDINATOR, VIEW, TOUCH_EVENT)
    val touch = method("w", "Z", COORDINATOR, VIEW, TOUCH_EVENT)

    // Resolve obfuscated fields through the methods that read them. These are
    // the LayoutParams behavior, current sheet state, and the draggable flag.
    val layoutType = fromView.instructions.firstField(Opcode.IGET_OBJECT, COORDINATOR_BEHAVIOR).definingClass
    val state = setInternalState.instructions.firstField(Opcode.IGET, "I")
    val draggable = intercept.instructions.firstField(Opcode.IGET_BOOLEAN, "Z")
    val layout = mutableClassDefBy(layoutType)
    layout.interfaces.add(SHEET_BRIDGE)

    layout.addPlayerMethod("glassPlayerCanDrag", listOf(VIEW), "Z", 4,
        """
            invoke-static {p1}, $fromView
            move-result-object v0
            iget-boolean v1, v0, $draggable
            if-eqz v1, :no
            iget v0, v0, $state
            const/4 v1, 0x3
            if-ne v0, v1, :no
            const/4 v0, 0x1
            return v0
            :no
            const/4 v0, 0x0
            return v0
        """,
    )
    layout.addPlayerMethod("glassPlayerTop", listOf(VIEW, "I"), "I", 4,
        """
            invoke-static {p1}, $fromView
            move-result-object v0
            invoke-virtual {v0, p2}, $top
            move-result v0
            return v0
        """,
    )
    layout.addPlayerMethod("glassPlayerDrag", listOf(VIEW, "I"), "V", 6,
        """
            invoke-static {p1}, $fromView
            move-result-object v0
            iget v1, v0, $state
            const/4 v2, 0x3
            if-eq v1, v2, :clamp
            const/4 v2, 0x1
            if-ne v1, v2, :end
            :clamp
            const/4 v1, 0x3
            invoke-virtual {v0, v1}, $top
            move-result v1
            invoke-static {p2, v1}, Ljava/lang/Math;->max(II)I
            move-result p2
            const/4 v1, 0x4
            invoke-virtual {v0, v1}, $top
            move-result v1
            invoke-static {p2, v1}, Ljava/lang/Math;->min(II)I
            move-result p2
            invoke-virtual {p1}, $VIEW->getTop()I
            move-result v1
            sub-int v1, p2, v1
            if-eqz v1, :end
            const/4 v2, 0x1
            invoke-virtual {v0, v2}, $setInternalState
            invoke-virtual {p1, v1}, $VIEW->offsetTopAndBottom(I)V
            invoke-virtual {v0, p2}, $onSlide
            :end
            return-void
        """,
    )
    layout.addPlayerMethod("glassPlayerSettle", listOf(VIEW, "Z"), "V", 6,
        """
            invoke-static {p1}, $fromView
            move-result-object v0
            iget v1, v0, $state
            const/4 v2, 0x1
            if-ne v1, v2, :end
            const/4 v1, 0x3
            if-eqz p2, :settle
            const/4 v1, 0x4
            :settle
            const/4 v2, 0x0
            invoke-virtual {v0, p1, v1, v2}, $settle
            :end
            return-void
        """,
    )

    // A foreground control can overlap a nested scrolling child. For this
    // stream, let the child receive taps while our recognizer owns sheet motion.
    for (native in listOf(intercept, touch)) {
        native.addInstructionsWithLabels(0,
            """
                invoke-static/range {p2 .. p2}, $EXTENSION->ownsPlayerControlTouch($VIEW)Z
                move-result v0
                if-eqz v0, :native_touch
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("native_touch", native.getInstruction(0)),
        )
    }
}

private fun Iterable<Instruction>.firstField(
    opcode: Opcode, type: String,
): FieldReference = asSequence()
    .filter { it.opcode == opcode }
    .map { (it as ReferenceInstruction).reference as FieldReference }
    .first { it.type == type }

internal fun MutableClass.addPlayerMethod(
    name: String, parameters: List<String>, returns: String, registers: Int, code: String,
) {
    val method = MutableMethod(
        ImmutableMethod(
            type, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, returns,
            AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ),
    )
    method.addInstructions(0, code)
    methods.add(method)
}
