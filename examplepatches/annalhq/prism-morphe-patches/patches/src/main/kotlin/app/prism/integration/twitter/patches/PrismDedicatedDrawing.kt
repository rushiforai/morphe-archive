package app.prism.integration.twitter.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GROK = "Lcom/x/urt/items/post/grok/"
private const val TAP = "Lkotlin/jvm/functions/Function0;"
private const val MENU = "Lkotlin/jvm/functions/Function1;"
private const val ICON = "Lkotlin/jvm/functions/Function3;"
private const val COMPOSABLE = "Landroidx/compose/runtime/internal/"

internal fun bindDedicatedDrawing(
    stockIcon: Method,
    postRow: Method,
    lookup: MethodReference,
    iconRender: MethodReference,
    iconConstructor: MethodReference,
    iconId: Int,
    savedIconId: Int,
    labelId: Int,
    editLabelId: Int,
) {
    val button = Fingerprint(
        isStatic = true,
        returnType = "V",
        parameters = listOf(GROK, "Ljava/util/List;", "Z", TAP, MENU, "Landroidx/compose/material3/",
            MODIFIER, COMPOSABLE, COMPOSER, "I", "I"),
    ).matchAllOrNull()?.singleOrNull()?.originalMethod
        ?: throw PatchException("Expected one NewX inline button renderer")
    val buttonState = postRow.instructions.filter { it.opcode == Opcode.INVOKE_STATIC }
        .mapNotNull { it.getReference<MethodReference>() }.distinct().singleOrNull {
            it.parameterTypes == listOf(COMPOSER) && it.returnType == button.parameterTypes[0].toString()
        } ?: throw PatchException("Expected the NewX inline button's local UI state factory")
    val colors = Fingerprint(
        definingClass = "Landroidx/compose/material3/",
        isStatic = true,
        returnType = button.parameterTypes[5].toString(),
        parameters = listOf("F", "I", "J", "Z"),
    ).matchAllOrNull()?.singleOrNull()?.originalMethod
        ?: throw PatchException("Expected the NewX inline button color factory")
    val contentType = button.parameterTypes[7].toString()
    val contentConstructor = classDefByOrNull(contentType)?.methods?.singleOrNull {
        it.name == "<init>" && it.parameterTypes == listOf("I", "Z", OBJECT)
    } ?: throw PatchException("Expected the NewX Compose content wrapper")

    val iconInstructions = stockIcon.instructions
    val calls = iconInstructions.mapNotNull { it.getReference<MethodReference>() }.distinct()
    val size = calls.singleOrNull { it.parameterTypes == listOf(MODIFIER, "F") && it.returnType == MODIFIER }
        ?: throw PatchException("Expected the NewX inline icon size modifier")
    val tintFactory = calls.singleOrNull {
        it.definingClass.startsWith("Lcom/x/compose/theme/") && it.parameterTypes in listOf(listOf(COMPOSER, "I"), listOf(COMPOSER))
    } ?: throw PatchException("Expected the NewX inline icon theme accessor")
    val tint = iconInstructions.mapNotNull { it.getReference<FieldReference>() }.distinct().singleOrNull {
        it.definingClass == tintFactory.returnType && it.type == "J"
    } ?: throw PatchException("Expected the NewX inline icon theme tint")
    val modifier = iconInstructions.filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { it.getReference<FieldReference>() }.distinct().singleOrNull {
            it.definingClass == it.type && it.type.startsWith("Landroidx/compose/ui/") &&
                classDefByOrNull(it.type)?.interfaces?.contains(MODIFIER) == true
        } ?: throw PatchException("Expected the NewX default icon modifier")

    adaptSharedGrokButton(button, lookup, labelId, editLabelId)
    bindDedicatedBridge("drawButton", listOf(TAP, MENU, ICON, OBJECT, OBJECT), 11, """
        check-cast p4, $COMPOSER
        invoke-static {p4}, $buttonState
        move-result-object v0
        invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
        move-result-object v1
        const/4 v2, 0x0
        move-object v3, p0
        move-object v4, p1
        const/4 v5, 0x0
        const/4 v6, 0x7
        const-wide/16 v7, 0x0
        invoke-static {v5, v6, v7, v8, v2}, $colors
        move-result-object v5
        move-object/from16 v6, p3
        check-cast v6, $MODIFIER
        const/high16 v9, 0x42400000
        invoke-static {v6, v9}, $size
        move-result-object v6
        new-instance v7, $contentType
        const v9, 0x5052494d
        invoke-direct {v7, v9, v2, p2}, $contentConstructor
        move-object/from16 v8, p4
        const/4 v9, 0x0
        const/4 v10, 0x0
        invoke-static/range {v0 .. v10}, $button
        return-void
    """)
    val tintArgs = if (tintFactory.parameterTypes.size == 1) "p1" else "p1, v5"
    bindDedicatedBridge("drawIcon", listOf(OBJECT, OBJECT, "F"), 9, """
        check-cast p1, $COMPOSER
        invoke-static {p0}, $SAVED_POSTS->isSaved($OBJECT)Z
        move-result v1
        if-eqz v1, :unsaved
        const v1, $savedIconId
        goto :draw
        :unsaved
        const v1, $iconId
        :draw
        new-instance v0, ${iconConstructor.definingClass}
        invoke-direct {v0, v1}, $iconConstructor
        const v1, $labelId
        invoke-static {p1, v1}, $lookup
        move-result-object v1
        sget-object v2, $modifier
        invoke-static {v2, p2}, $size
        move-result-object v2
        const/4 v5, 0x0
        invoke-static {$tintArgs}, $tintFactory
        move-result-object v3
        iget-wide v3, v3, $tint
        move-object v6, p1
        const/4 v7, 0x0
        const/16 v8, 0x10
        invoke-static/range {v0 .. v8}, $iconRender
        return-void
    """)
}
