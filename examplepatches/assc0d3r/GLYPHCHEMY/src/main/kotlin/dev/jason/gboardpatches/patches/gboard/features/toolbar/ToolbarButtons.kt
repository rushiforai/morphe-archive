package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

internal data class NativeToolbarButton(
    val id: String,
    val icon: String,
    val labelRes: String? = null,
    val labelLiteral: String? = null,
    val contentDescriptionRes: String? = null,
    val contentDescriptionLiteral: String? = null,
    val actionCtor: String,
    val actionArgs: List<Int> = emptyList(),
) {
    init {
        require((labelRes != null) != (labelLiteral != null)) {
            "Exactly one of labelRes / labelLiteral must be set on $id"
        }
        require(
            contentDescriptionRes == null || contentDescriptionLiteral == null,
        ) {
            "At most one of contentDescriptionRes / contentDescriptionLiteral must be set on $id"
        }
        require(actionCtor.startsWith("Ldev/jason/gboardpatches/extension/")) {
            "actionCtor on $id must live in the extension: $actionCtor"
        }
        val paramList = actionCtor.substringAfter("-><init>(", "").substringBefore(")")
        require(actionCtor.contains("-><init>(")) {
            "actionCtor on $id must be a constructor descriptor: $actionCtor"
        }
        require(paramList.all { it == 'I' }) {
            "actionCtor on $id must take only Int parameters (one per actionArgs entry): $actionCtor"
        }
        require(paramList.length == actionArgs.size) {
            "actionCtor on $id declares ${paramList.length} Int parameters but " +
                "actionArgs has ${actionArgs.size}: $actionCtor vs $actionArgs"
        }
        require(actionArgs.size <= 1) {
            "actionArgs on $id carries ${actionArgs.size} parameters; only one Int slot is " +
                "emitted today, and the shape that needs more is also the place to generalize this"
        }
        actionArgs.forEach { arg ->
            require(arg in -32768..MAX_CONST_16_SAFE) {
                "actionArgs on $id contains $arg — the emission picks const/4 in -8..7 and " +
                    "const/16 down to -32768; outside that range the smali fails to assemble"
            }
        }
        labelLiteral?.let { requireSmaliSafe(it, "labelLiteral", id) }
        contentDescriptionLiteral?.let { requireSmaliSafe(it, "contentDescriptionLiteral", id) }
        requireSmaliSafe(id, "id", id)
    }

    val effectiveContentDescriptionRes: String?
        get() = contentDescriptionRes ?: if (contentDescriptionLiteral == null) labelRes else null
    val effectiveContentDescriptionLiteral: String?
        get() = contentDescriptionLiteral ?: if (contentDescriptionRes == null) labelLiteral else null
}

internal fun BytecodePatchContext.emitNativeToolbarButtons(
    builder: AccessPointBuilder,
    buttons: List<NativeToolbarButton>,
) {
    check(buttons.isNotEmpty()) { "emitNativeToolbarButtons called with no buttons" }

    val (canvas, init, tailIndex) = resolveControllerInit(scratch = listOf(0, 1, 2))

    val emission = buttons.joinToString("\n\n") { it.toSmali(builder, canvas.registerCall) }
    init.addInstructions(tailIndex, emission)
}

private fun NativeToolbarButton.toSmali(
    builder: AccessPointBuilder,
    registerCall: String,
): String {
    val labelSetters = if (labelRes != null)
        """
            const v1, $labelRes
            invoke-virtual { v0, v1 }, ${builder.setLabel}
        """.trimIndent()
    else
        """
            const/4 v1, 0x0
            invoke-virtual { v0, v1 }, ${builder.setLabel}
            const-string v1, "$labelLiteral"
            iput-object v1, v0, ${builder.labelField}
        """.trimIndent()

    val descSetters = if (effectiveContentDescriptionRes != null)
        """
            const v1, $effectiveContentDescriptionRes
            invoke-virtual { v0, v1 }, ${builder.setContentDescription}
        """.trimIndent()
    else
        """
            const/4 v1, 0x0
            invoke-virtual { v0, v1 }, ${builder.setContentDescription}
            const-string v1, "$effectiveContentDescriptionLiteral"
            iput-object v1, v0, ${builder.contentDescriptionField}
        """.trimIndent()

    val argSetup = if (actionArgs.isEmpty()) ""
    else {
        val arg = actionArgs.single()
        val constOp = if (arg in -8..MAX_CONST_4_VALUE) "const/4" else "const/16"
        "\n        $constOp v2, $arg"
    }
    val ctorRegisters = if (actionArgs.isEmpty()) "v1" else "v1, v2"

    return """
        invoke-static { }, ${builder.newBuilder}
        move-result-object v0

        const-string v1, "$id"
        invoke-virtual { v0, v1 }, ${builder.setId}

        const v1, $icon
        invoke-virtual { v0, v1 }, ${builder.setIcon}

        $labelSetters
        $descSetters

        new-instance v1, ${actionCtor.substringBefore("->")}$argSetup
        invoke-direct { $ctorRegisters }, $actionCtor
        invoke-virtual { v0, v1 }, ${builder.setAction}

        invoke-virtual { v0 }, ${builder.build}
        move-result-object v0

        const/4 v1, 0x1
        invoke-virtual { p0, v0, v1 }, $registerCall
    """.trimIndent()
}