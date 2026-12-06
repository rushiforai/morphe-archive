package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FRAGMENT = "Lcom/apple/android/music/player/fragment/PlayerLyricsViewFragment;"
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val LINEAR = "Landroidx/recyclerview/widget/LinearLayoutManager;"
private const val TEXT = "Lapp/voidhack/extension/applemusic/tablet/TabletLyricTextView;"
private const val HOST = "Lapp/voidhack/extension/applemusic/tablet/TabletLyricTextView\$Host;"

private object LyricReflowActiveLine : Fingerprint(
    parameters = listOf("I", "I"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = RECYCLER, name = "getScrollState", returnType = "I"),
        methodCall(name = "setCurrentHighlightedLine", parameters = listOf("I")),
    ),
    custom = { _, cls ->
        cls.type.startsWith("Lcom/apple/android/music/player/fragment/") && cls.fields.any { it.type == FRAGMENT }
    },
)

internal fun BytecodePatchContext.bindTabletLyricReflow() {
    val fragment = mutableClassDefBy(FRAGMENT)
    val active = LyricReflowActiveLine.method.instructions.toList()
    val fields = active.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }.distinct()
    val calls = active.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.distinct()
    val start = active.first {
        it.opcode == Opcode.IPUT && ((it as ReferenceInstruction).reference as FieldReference).definingClass == FRAGMENT
    }.let { (it as ReferenceInstruction).reference as FieldReference }
    val scrolledAway = calls.single { call ->
        call.parameterTypes.isEmpty() && call.returnType == "Z" &&
            fields.any { it.definingClass == FRAGMENT && it.type == call.definingClass }
    }
    val adapter = fields.single { it.definingClass == FRAGMENT && it.type == scrolledAway.definingClass }
    val scrollTo = calls.single { it.parameterTypes == listOf("I", "I") && it.returnType == "V" }
    val manager = fields.single { field ->
        field.definingClass == FRAGMENT &&
            (field.type == LINEAR || classDefByOrNull(field.type)?.superclass == LINEAR)
    }
    val offset = active.filter { it.opcode == Opcode.IGET }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .single { it.definingClass != FRAGMENT && it.type == "I" }
    val spacingValue = fields.single { it.type == offset.definingClass || it.type == "Ljava/lang/Object;" }
    val spacing = fields.single { it.definingClass == FRAGMENT && it.type == spacingValue.definingClass }
    val backgroundOffsets = fields.single { it.type == "Landroid/util/SparseIntArray;" }
    val linear = mutableClassDefBy(LINEAR)
    val saveState = linear.methods.single { it.parameterTypes.isEmpty() && it.returnType == "Landroid/os/Parcelable;" }
    val restoreState = linear.methods.single { it.parameterTypes == listOf("Landroid/os/Parcelable;") && it.returnType == "V" }
    val getAdapter = mutableClassDefBy(RECYCLER).methods.single { it.name == "getAdapter" }

    fragment.interfaces.add(HOST)
    val createView = fragment.methods.single { it.name == "onCreateView" }
    createView.addInstruction(0, "invoke-static/range {p0 .. p0}, $TEXT->registerHost($HOST)V")
    fragment.addHelper(
        name = "voidhackRebuildLyrics",
        parameters = emptyList(),
        returnType = "V",
        registers = 8,
        accessFlags = AccessFlags.PUBLIC.value,
        body = """
            invoke-virtual {p0}, $FRAGMENT->getRecyclerView()$RECYCLER
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0}, $getAdapter
            move-result-object v1
            if-eqz v1, :done
            iget-object v2, p0, $manager
            if-eqz v2, :done
            invoke-virtual {v2}, $saveState
            move-result-object v3
            const/4 v4, -0x1
            iget-object v5, p0, $adapter
            if-ne v1, v5, :done
            invoke-virtual {v5}, $scrolledAway
            move-result v6
            if-nez v6, :rebuild
            iget v4, p0, $start
            :rebuild
            iget-object v5, p0, $backgroundOffsets
            invoke-virtual {v5}, Landroid/util/SparseIntArray;->clear()V
            invoke-virtual {v0, v1}, $RECYCLER->setAdapter(${getAdapter.returnType})V
            if-ltz v4, :restore
            iget-object v5, p0, $spacing
            iget-object v5, v5, $spacingValue
            check-cast v5, ${offset.definingClass}
            iget v6, v5, $offset
            invoke-virtual {v2, v4, v6}, $scrollTo
            goto :done
            :restore
            invoke-virtual {v2, v3}, $restoreState
            :done
            return-void
        """,
    )
}
