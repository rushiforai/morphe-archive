package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.newInstance
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HIGHLIGHT = "Lapp/tweakbox/extension/reddit/ChatSearchHighlight;"
private const val OBJECT = "Ljava/lang/Object;"

private object BubbleTextFingerprint : Fingerprint(
    filters = listOf(literal(0x77d9905f)),
)

private object AnnotationBuilderFingerprint : Fingerprint(
    strings = listOf("Nothing to pop."),
)

private object SpanStyleFingerprint : Fingerprint(
    strings = listOf("SpanStyle(color=", ", background="),
)

private object StateFactoryFingerprint : Fingerprint(
    parameters = listOf(OBJECT),
    filters = listOf(newInstance("Landroidx/compose/runtime/ParcelableSnapshotMutableState;")),
)

internal fun installHighlights(timeline: FieldReference, id: FieldReference) {
    val hook = BubbleTextFingerprint.match()
    val text = hook.method.returnType
    check(hook.method.parameterTypes.first().toString() == timeline.definingClass)
    val builder = AnnotationBuilderFingerprint.classDef.type
    val style = SpanStyleFingerprint.classDef.type
    val copy = Fingerprint(definingClass = builder, name = "<init>", parameters = listOf(text)).originalMethod
    val apply = Fingerprint(definingClass = builder, parameters = listOf(style, "I", "I"), returnType = "V").originalMethod
    val build = Fingerprint(definingClass = builder, parameters = emptyList(), returnType = text).originalMethod
    val constructor = SpanStyleFingerprint.classDef.methods.single {
        it.name == "<init>" && it.parameterTypes.size == 15 && it.parameterTypes.last().toString() == "I"
    }
    val factory = StateFactoryFingerprint.originalMethod
    val state = factory.body.instructions.filterIsInstance<ReferenceInstruction>()
        .map { it.reference }.filterIsInstance<MethodReference>().single { it.name == "<init>" }.definingClass
    replaceBridge(HIGHLIGHT, "create", 1) {
        """
            invoke-static {p0}, $factory
            move-result-object v0
            return-object v0
        """
    }
    replaceBridge(HIGHLIGHT, "observe", 1) {
        """
            check-cast p0, $state
            invoke-virtual {p0}, $state->getValue()$OBJECT
            move-result-object v0
            return-object v0
        """
    }
    replaceBridge(HIGHLIGHT, "publish", 0) {
        """
            check-cast p0, $state
            invoke-virtual {p0, p1}, $state->setValue(${OBJECT})V
            return-void
        """
    }
    replaceBridge(HIGHLIGHT, "eventId", 1) {
        """
            check-cast p0, ${timeline.definingClass}
            iget-object v0, p0, $timeline
            if-eqz v0, :missing
            iget-object v0, v0, $id
            return-object v0
            :missing
            const/4 v0, 0x0
            return-object v0
        """
    }
    replaceBridge(HIGHLIGHT, "copy", 1) {
        """
            check-cast p0, $text
            new-instance v0, $builder
            invoke-direct {v0, p0}, $copy
            return-object v0
        """
    }
    // Keep Compose defaults except for the background bit. The packed long takes two registers.
    replaceBridge(HIGHLIGHT, "background", 20) {
        """
            new-instance v0, $style
            const-wide/16 v1, 0x0
            const-wide/16 v3, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x0
            const/4 v9, 0x0
            const-wide/16 v10, 0x0
            const/4 v12, 0x0
            const/4 v13, 0x0
            const/4 v14, 0x0
            move-wide/from16 v15, p0
            const/16 v17, 0x0
            const/16 v18, 0x0
            const v19, 0xf7ff
            invoke-direct/range {v0 .. v19}, $constructor
            return-object v0
        """
    }
    replaceBridge(HIGHLIGHT, "add", 0) {
        """
            check-cast p0, $builder
            check-cast p1, $style
            invoke-virtual {p0, p1, p2, p3}, $apply
            return-void
        """
    }
    replaceBridge(HIGHLIGHT, "build", 1) {
        """
            check-cast p0, $builder
            invoke-virtual {p0}, $build
            move-result-object v0
            return-object v0
        """
    }
    val code = hook.method.body.instructions
    val end = code.last()
    check(end.opcode == Opcode.RETURN_OBJECT)
    val result = (end as OneRegisterInstruction).registerA
    hook.method.addInstructions(
        code.lastIndex,
        """
            invoke-static {p0, v$result}, $HIGHLIGHT->highlight($OBJECT$OBJECT)$OBJECT
            move-result-object v$result
            check-cast v$result, $text
        """,
    )
}
