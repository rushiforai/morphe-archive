package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONTROLLER = "Lapp/voidhack/extension/applemusic/menus/BottomBarMinimizer;"
private const val LISTENER = "Lapp/voidhack/extension/applemusic/menus/BottomBarScrollListener;"
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val VIEW = "Landroid/view/View;"
private const val LYRICS_BACKGROUND = "Lcom/apple/android/music/player/LyricsBackgroundLayerView;"

private object LyricsTimerTick : Fingerprint(
    name = "run", parameters = emptyList(), returnType = "V",
    filters = listOf(
        methodCall(name = "getMediaBrowser"),
        methodCall(name = "getPlaybackState", returnType = "I"),
        methodCall(definingClass = LYRICS_FRAGMENT, parameters = listOf("I"), returnType = "J"),
    ),
    custom = { _, owner ->
        "Ljava/lang/Runnable;" in owner.interfaces && owner.instanceFields.any { it.type == LYRICS_FRAGMENT }
    },
)

@Suppress("unused")
val minimizeBottomBarOnScrollPatch = bytecodePatch(
    name = "Minimize bottom bar on scroll",
    description = "Combines the mini-player and bottom tabs into one row when scrolling down on phones. The left button can follow the current tab or open a tab you choose.",
    default = false,
) {
    dependsOn(recordApplied("Minimize bottom bar on scroll"))
    category("Navigation")

    dependsOn(appleMusicSettingsPatch, playerTouchDispatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableSettingsEntry("minimizeBottomBar")
        bindScrollListener()
        bindPlayerScroller()
        val dispatch = MainActivityCreated.classDef.methods.single { it.name == "voidhackDispatchPlayerTouch" }
        dispatch.addInstruction(
            dispatch.instructions.lastIndex,
            "invoke-static {p0, p1}, $CONTROLLER->afterTouch(Landroid/app/Activity;Landroid/view/MotionEvent;)V",
        )
        MusicContentViewCreated.method.addInstruction(
            0, "invoke-static/range {p1 .. p1}, $CONTROLLER->install($VIEW)V",
        )
        PlayerSheetSlide.method.addInstruction(
            0, "invoke-static/range {p1 .. p2}, $CONTROLLER->onSheetSlide(${VIEW}F)V",
        )
        PlayerSheetSlide.classDef.methods.single {
            it.name == "c" && it.parameterTypes == listOf(VIEW, "I") && it.returnType == "V"
        }.addInstruction(0, "invoke-static/range {p1 .. p2}, $CONTROLLER->onSheetState(${VIEW}I)V")

        val tick = LyricsTimerTick.method
        val fragment = LyricsTimerTick.classDef.instanceFields.single { it.type == LYRICS_FRAGMENT }
        tick.addInstructionsWithLabels(0, """
            iget-object v0, p0, $fragment
            invoke-virtual {v0}, $LYRICS_FRAGMENT->getView()$VIEW
            move-result-object v0
            invoke-static {v0, p0}, $CONTROLLER->deferLyrics(${VIEW}Ljava/lang/Runnable;)Z
            move-result v0
            if-eqz v0, :continue_tick
            return-void
        """, ExternalLabel("continue_tick", tick.getInstruction(0)))

        val resume = mutableClassDefBy(LYRICS_BACKGROUND).methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation?.instructions?.count { instruction ->
                    val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == "Landroid/animation/ValueAnimator;" && call.name == "resume"
                } == 3
        }
        check(resume.implementation!!.registerCount > 1)
        resume.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p0}, $CONTROLLER->keepBackgroundPaused($VIEW)Z
            move-result v0
            if-eqz v0, :resume_background
            return-void
        """, ExternalLabel("resume_background", resume.getInstruction(0)))
    }
}

private fun BytecodePatchContext.bindScrollListener() {
    // Match the adapter to Apple Music's obfuscated listener class and callbacks.
    val recycler = classDefBy(RECYCLER)
    val listenerType = recycler.methods.single { it.name == "setOnScrollListener" }.parameterTypes.single().toString()
    val callbacks = classDefBy(listenerType).methods
    val listener = mutableClassDefBy(LISTENER)
    listener.setSuperClass(listenerType)
    listener.methods.single { it.name == "<init>" }.replaceInstruction(0, "invoke-direct {p0}, $listenerType-><init>()V")
    for (name in listOf("onScrolled", "onScrollStateChanged")) {
        val callback = listener.methods.single { it.name == name }
        val native = callbacks.single { it.parameterTypes == callback.parameterTypes && it.returnType == "V" }
        listener.methods.remove(callback)
        callback.setName(native.name)
        listener.methods.add(callback)
    }
    for (operation in listOf("add", "remove")) {
        val native = recycler.methods.single { method ->
            method.parameterTypes == listOf(listenerType) && method.returnType == "V" &&
                method.implementation?.instructions?.any { instruction ->
                    val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    call?.name == operation && call.parameterTypes == listOf("Ljava/lang/Object;")
                } == true
        }
        val bridge = listener.methods.single { it.name == operation }
        val index = bridge.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "${operation}OnScrollListener"
        }
        check(index >= 0) { "Missing RecyclerView $operation listener bridge" }
        bridge.replaceInstruction(index, "invoke-virtual {p1, p0}, $native")
    }
}

private fun BytecodePatchContext.bindPlayerScroller() {
    val scroller = "Landroid/widget/OverScroller;"
    val compact = "Lapp/voidhack/extension/applemusic/menus/CompactPlayerScroller;"
    val settle = classDefBy("Lcom/google/android/material/bottomsheet/BottomSheetBehavior;").methods.single {
        it.name == "P" && it.parameterTypes == listOf(VIEW, "I", "Z") && it.returnType == "V"
    }
    val smoothSlide = settle.implementation!!.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference as? MethodReference
    }.single { it.parameterTypes == listOf(VIEW, "I", "I") && it.returnType == "Z" }
    val helper = mutableClassDefBy(smoothSlide.definingClass)
    val captured = helper.instanceFields.single { it.type == VIEW }
    val constructor = helper.methods.single { it.name == "<init>" }
    val allocation = constructor.instructions.withIndex().single { (_, insn) ->
        insn.opcode == Opcode.NEW_INSTANCE && (insn as ReferenceInstruction).reference.toString() == scroller
    }
    val init = constructor.instructions.withIndex().single { (_, insn) ->
        val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == scroller && call.name == "<init>" &&
            call.parameterTypes == listOf("Landroid/content/Context;", "Landroid/view/animation/Interpolator;")
    }
    val args = init.value as FiveRegisterInstruction
    check((allocation.value as OneRegisterInstruction).registerA == args.registerC)
    constructor.replaceInstruction(allocation.index, "new-instance v${args.registerC}, $compact")
    constructor.replaceInstruction(init.index,
        "invoke-direct {v${args.registerC}, v${args.registerD}, v${args.registerE}}, " +
            "$compact-><init>(Landroid/content/Context;Landroid/view/animation/Interpolator;)V")

    // Both drag release and programmatic expansion converge here. v0 holds a
    // consumed duration weight. Only the return flag and helper are used afterwards.
    val start = helper.methods.single { it.parameterTypes == List(4) { "I" } && it.returnType == "Z" }
    val scroll = start.instructions.withIndex().single { (_, insn) ->
        val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == scroller && call.name == "startScroll" && call.parameterTypes == List(5) { "I" }
    }
    check((scroll.value as RegisterRangeInstruction).startRegister == 1 &&
        start.implementation!!.registerCount == 15 && start.instructions[scroll.index - 1].opcode == Opcode.FLOAT_TO_INT)
    start.addInstructions(scroll.index, """
        iget-object v0, p0, $captured
        invoke-static {v1, v0, v5, v6}, $compact->prepare(${scroller}${VIEW}II)I
        move-result v6
    """)
}
