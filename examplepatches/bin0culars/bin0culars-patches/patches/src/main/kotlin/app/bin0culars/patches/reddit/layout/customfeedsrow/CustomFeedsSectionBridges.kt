package app.bin0culars.patches.reddit.layout.customfeedsrow

import app.bin0culars.patches.reddit.layout.glassnav.orThrow
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun installCustomFeedsSectionBridges(favoritesCall: MethodReference) {
    makeHeaderItemConstructorPublic()
    verifyIconAndVerificationClasses()
    val headerModelType = resolveHeaderModelType(favoritesCall)
    val dividerSpec = resolveDividerSpec(favoritesCall)
    val rowCtor = resolveRowModelConstructor()

    fillNewHeaderItemBridge()
    fillNewHeaderBridge(headerModelType)
    fillNewDividerBridge(dividerSpec)
    fillNewFeedRowBridge(rowCtor)
}

internal fun fillBridge(name: String, locals: Int, smali: String) {
    val extClass = mutableClassDefBy(EXTENSION_CLASS)
    val stub = extClass.methods.firstOrNull { it.name == name }
        .orThrow("Could not find bridge stub $name in $EXTENSION_CLASS")
    val paramRegisters = stub.parameterTypes.sumOf {
        val type = it.toString()
        if (type == "J" || type == "D") 2 else 1
    }
    val params = stub.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        params,
        stub.returnType,
        stub.accessFlags,
        null,
        null,
        MutableMethodImplementation(paramRegisters + locals),
    ).toMutable().apply {
        addInstructions(0, smali.trimIndent())
    }
    extClass.methods.remove(stub)
    extClass.methods.add(replacement)
}

private fun fillNewHeaderItemBridge() {
    fillBridge(
        "newHeaderItem",
        locals = 4,
        smali = """
            new-instance v0, $HEADER_ITEM_TYPE
            const-string v1, "BIN0CULARS_CUSTOM_FEEDS"
            const/4 v2, 0x0
            const-string v3, "bin0culars_custom_feeds"
            invoke-direct { v0, v1, v2, v3, p0 }, $HEADER_ITEM_TYPE-><init>(Ljava/lang/String;ILjava/lang/String;I)V
            return-object v0
        """,
    )
}

private fun fillNewHeaderBridge(headerModelType: String) {
    val headerCtorParams = "J${HEADER_ITEM_TYPE}Z${STRING_TYPE}Z"
    fillBridge(
        "newHeader",
        locals = 7,
        smali = """
            check-cast p0, $HEADER_ITEM_TYPE
            new-instance v0, $headerModelType
            const-wide v1, -0x7b696e3000000001L
            move-object v3, p0
            move v4, p1
            const/4 v5, 0x0
            const/4 v6, 0x0
            invoke-direct/range { v0 .. v6 }, $headerModelType-><init>($headerCtorParams)V
            return-object v0
        """,
    )
}

private fun fillNewDividerBridge(divider: DividerSpec) {
    fillBridge(
        "newDivider",
        locals = 1,
        smali = """
            new-instance v0, ${divider.type}
            invoke-direct { v0 }, ${divider.ctorRef.toSmali()}
            return-object v0
        """,
    )
}

private fun fillNewFeedRowBridge(rowCtor: MethodReference) {
    val lines = mutableListOf(
        "move-object/from16 v0, p4",
        "if-eqz v0, :default_icon",
        "invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z",
        "move-result v1",
        "if-nez v1, :default_icon",
        "new-instance v3, $SUBREDDIT_ICON_URL_TYPE",
        "const/4 v1, 0x0",
        "invoke-direct { v3, v1, v0 }, $SUBREDDIT_ICON_URL_TYPE-><init>(Ljava/lang/Integer;Ljava/lang/String;)V",
        "goto :icon_ready",
        ":default_icon",
        "new-instance v3, $SUBREDDIT_ICON_DEFAULT_TYPE",
        "const/4 v1, 0x0",
        "const/4 v2, 0x0",
        "invoke-direct { v3, v1, v2 }, $SUBREDDIT_ICON_DEFAULT_TYPE-><init>(ZLjava/lang/Integer;)V",
        ":icon_ready",
        "check-cast v3, $COMMUNITY_ICON_TYPE",
        "new-instance v0, ${rowCtor.definingClass}",
    )
    var reg = 1
    rowCtor.parameterTypes.forEachIndexed { idx, paramType ->
        val type = paramType.toString()
        when (idx) {
            0 -> lines.add("move-wide/from16 v$reg, p0")

            1 -> {
                // v3 already holds the CommunityIcon created above.
            }

            2, 3, 10 -> lines.add("move-object/from16 v$reg, p2")

            4, 5 -> lines.add("move-object/from16 v$reg, p3")

            9 -> lines.add("sget-object v$reg, $PROFILE_VERIFICATION_STATUS_TYPE->NOT_VERIFIED:$PROFILE_VERIFICATION_STATUS_TYPE")

            else -> if (type == STRING_TYPE) {
                lines.add("const-string v$reg, \"\"")
            } else {
                lines.add(if (reg <= 15) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0")
            }
        }
        reg += if (type == "J" || type == "D") 2 else 1
    }
    lines.add("invoke-direct/range { v0 .. v${reg - 1} }, ${rowCtor.toSmali()}")
    lines.add("return-object v0")
    fillBridge("newFeedRow", locals = reg, smali = lines.joinToString("\n"))
}
