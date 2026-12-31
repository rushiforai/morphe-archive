package io.github.jibrilfr.truequeue.patches.queue

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.addPatchInterface
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.jibrilfr.truequeue.patches.shared.EXTENSION
import io.github.jibrilfr.truequeue.patches.shared.invoke
import io.github.jibrilfr.truequeue.patches.shared.wrap

private const val SECTIONS = "$EXTENSION/queue/QueueSections;"
private const val DECORATION = "$EXTENSION/queue/SectionDecoration;"
private const val LIST_ACCESS = "$EXTENSION/queue/ListAccess;"
private const val SHOWN_LIST = "$EXTENSION/queue/ShownList;"

/** Shows a title above the songs of the user, and another one above the rest of the playlist. */
internal fun addQueueSections() {
    makeDecoration()

    mutableClassDefBy(RECYCLER_VIEW).apply {
        addPatchInterface(LIST_ACCESS, "truequeue_addDecoration", AddDecorationFingerprint.originalMethod)
        addPatchInterface(LIST_ACCESS, "truequeue_refreshDecorations", RefreshDecorationsFingerprint.originalMethod)
    }

    val list = QueuePageFingerprint.instructionMatches.last()
    val listRegister = list.getInstruction<OneRegisterInstruction>().registerA
    QueuePageFingerprint.method.addInstructions(
        list.index + 1,
        "invoke-static { v$listRegister }, $SECTIONS->created(Landroid/view/ViewGroup;)V",
    )

    val rowView = RowViewFingerprint.originalMethod
    BindRowFingerprint.originalMethod.wrap("truequeue_bindRow") { callOriginal ->
        """
            $callOriginal
            ${rowView.invoke} { p0 }, $rowView
            move-result-object v0
            invoke-static { v0, p3 }, $SECTIONS->bound(Landroid/view/View;Ljava/lang/Object;)V
            return-void
        """
    }

    followDrags()
}

/** Makes the decoration of the extension a decoration of the app. */
private fun makeDecoration() {
    val parent = decorationType()
    val measure = MeasureDecorationFingerprint.originalMethod
    val draw = DrawListFingerprint.instructionMatches.single().methodReference

    mutableClassDefBy(DECORATION).apply {
        setSuperClass(parent)
        methods.single { it.name == "<init>" }
            .replaceInstruction(0, "invoke-direct { p0 }, $parent-><init>()V")
        addMethod(
            name = measure.name,
            parameters = measure.parameterTypes.map { it.toString() },
            smali = """
                invoke-super { p0, p1, p2, p3, p4 }, $measure
                invoke-virtual { p0, p1, p2 }, $DECORATION->measure(Landroid/graphics/Rect;Landroid/view/View;)V
                return-void
            """,
        )
        addMethod(
            name = draw.name,
            parameters = draw.parameterTypes.map { it.toString() },
            smali = """
                invoke-virtual { p0, p1, p2 }, $DECORATION->draw(Landroid/graphics/Canvas;Landroid/view/ViewGroup;)V
                return-void
            """,
        )
    }
}

/** Moves the titles while the user drags a song from a part of the queue to the other. */
private fun followDrags() {
    val listType = QueueListFingerprint.originalMethod.returnType
    mutableClassDefBy(ShownListFingerprint.originalClassDef).apply {
        addPatchInterface(
            SHOWN_LIST,
            "truequeue_size",
            """
                invoke-interface { p0 }, $listType->size()I
                move-result v0
                return v0
            """,
        )
        addPatchInterface(
            SHOWN_LIST,
            "truequeue_get",
            """
                invoke-interface { p0, p1 }, $listType->get(I)Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
        )
    }

    DragFingerprint.originalMethod.wrap("truequeue_drag") { callOriginal ->
        """
            $callOriginal
            iget v0, p0, ${shownListField()}
            invoke-static { v0, p0, p1, p2 }, $KEEPER->dragging(I${SHOWN_LIST}II)V
            return-void
        """
    }
}
