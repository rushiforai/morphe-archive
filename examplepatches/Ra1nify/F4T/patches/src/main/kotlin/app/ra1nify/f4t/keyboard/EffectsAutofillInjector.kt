package app.ra1nify.f4t.keyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.ra1nify.f4t.shared.addInstructionsBeforeReturns
import app.ra1nify.f4t.shared.findApplicationOnCreate
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CANVAS = "Landroid/graphics/Canvas;"
private const val EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
private const val IME_SERVICE = "Lcom/oplus/keyboard/service/ImeService;"
private const val PER_KEY_BOUNDS = "Lapp/ra1nify/f4t/extension/keyboard/PerKeyBounds;"
private const val AUTOFILL_STRIP = "Lapp/ra1nify/f4t/extension/keyboard/AutofillStrip;"
private const val AUTOFILL_BUTTON = "Lapp/ra1nify/f4t/extension/keyboard/AutofillButton;"
private const val KEY_EFFECTS = "Lapp/ra1nify/f4t/extension/keyboard/KeyboardTouch;"
private const val FOOTPRINT_PICKER = "Lapp/ra1nify/f4t/extension/keyboard/FootPrintPicker;"
private const val AI_WRITER_RELAY = "Lapp/ra1nify/f4t/extension/keyboard/AiWriterRelay;"
private const val DOCUMENT_ACTIVITY = "Lcom/oplus/keyboard/ai/activity/DocumentEmptyActivity;"

/** Resolves and bakes the per-key geometry chain. */
internal fun injectPerKeyChain(bodyClassType: String) {
    val bodyClass = classDefByOrNull(bodyClassType)
        ?: throw PatchException("keyboard body class $bodyClassType not found; per-key chain cannot be resolved")

    val onDraws = bodyClass.methods.filter { method ->
        method.name == "onDraw" && method.parameterTypes == listOf(CANVAS) && method.returnType == "V"
    }
    if (onDraws.size != 1) {
        throw PatchException(
            "found ${onDraws.size} onDraw(Canvas) method(s) in $bodyClassType, expected exactly 1"
        )
    }
    val drawInvokes = onDraws.single().invokedDescriptors()

    val shapeCandidates = bodyClass.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            !method.name.startsWith("<") &&
            method.parameterTypes.isEmpty() &&
            !isPrimitiveOrVoid(method.returnType) &&
            method.returnType != bodyClassType &&
            classDefByOrNull(method.returnType)?.hasListField() == true
    }
    val getters = shapeCandidates.filter { it.descriptor() in drawInvokes }
    if (getters.size != 1) {
        throw PatchException(
            "per-key model getter: shape candidates=${shapeCandidates.size}, " +
                "invoked by onDraw=${getters.size}, expected exactly 1"
        )
    }
    val getter = getters.single()
    val modelType = getter.returnType
    val modelClass = classDefByOrNull(modelType)
        ?: throw PatchException("per-key model class $modelType not found")

    val intIntMethods = modelClass.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes == listOf("I", "I") &&
            !isPrimitiveOrVoid(method.returnType) &&
            method.returnType != "Ljava/lang/Object;"
    }
    val entityTypes = intIntMethods.map { it.returnType }.distinct().filter { type ->
        (classDefByOrNull(type)?.intFields()?.size ?: 0) >= 4
    }
    if (entityTypes.size != 1) {
        throw PatchException(
            "per-key entity: ${entityTypes.size} candidate class(es) from ${intIntMethods.size} " +
                "(int,int) method(s) on $modelType, expected exactly 1"
        )
    }
    val entityType = entityTypes.single()
    val entityClass = classDefByOrNull(entityType)
        ?: throw PatchException("per-key entity class $entityType not found")

    val modelListFields = modelClass.fields.filter { it.type == "Ljava/util/List;" }
    val hitCandidates = modelClass.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes == listOf("I", "I") &&
            method.returnType == entityType &&
            method.fieldReads().any { read ->
                modelListFields.any { field -> read == field.descriptor() }
            } &&
            method.fieldReads().count { read ->
                read.startsWith("$entityType->") && read.endsWith(":I")
            } >= 2
    }
    if (hitCandidates.size != 1) {
        throw PatchException(
            "per-key hit test: ${hitCandidates.size} candidate(s) on $modelType returning $entityType, expected exactly 1"
        )
    }
    val hitTest = hitCandidates.single()

    val hitAllRefs = hitTest.fieldRefsAll()
    val hitReadIntFields = entityClass.intFields().filter { hitAllRefs.contains(it.descriptor()) }
    if (hitReadIntFields.size < 4) {
        throw PatchException(
            "per-key bounds: hit test reads ${hitReadIntFields.size} entity int field(s) " +
                "(${hitReadIntFields.joinToString { it.name }}), expected at least 4"
        )
    }
    val quad = convergeBoundsFields(hitReadIntFields, entityClass)
        ?: throw PatchException(
            "per-key bounds: cannot converge 4 rectangle fields from ${hitReadIntFields.size} " +
                "hit-read ints (${hitReadIntFields.joinToString { it.name }})"
        )

    // Per-key draw method: (Canvas, entity) invoking the static key-background method.
    var bgMethod: Method? = null
    var bgCount = 0
    // Newer hosts renamed the pressed key (bgKeyPressedBlur -> bgKeyPressed); try the
    // pairs in order and stop at the first pair with candidates.
    for (pressedKey in listOf("bgKeyPressedBlur", "bgKeyPressed")) {
        var pairCount = 0
        var pairMethod: Method? = null
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[1] == "Z" &&
                    method.returnType == "Landroid/graphics/drawable/Drawable;" &&
                    method.usesString("bgKeyNormalBlur") &&
                    method.usesString(pressedKey)
                ) {
                    pairCount += 1
                    pairMethod = method
                }
            }
        }
        if (pairCount > 0) {
            bgCount = pairCount
            bgMethod = pairMethod
            break
        }
    }
    if (bgCount != 1) {
        throw PatchException(
            "found $bgCount key background method(s) for per-key draw filtering, expected exactly 1"
        )
    }
    val bg = bgMethod
        ?: throw PatchException("key background method vanished during scan (count=$bgCount)")
    val drawCandidates = bodyClass.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes == listOf(CANVAS, entityType) &&
            method.returnType == "V" &&
            method.invokedDescriptors().contains(bg.descriptor())
    }
    if (drawCandidates.size != 1) {
        throw PatchException(
            "per-key draw: ${drawCandidates.size} candidate(s) (Canvas,entity)->void invoking " +
                "the key background method in $bodyClassType, expected exactly 1"
        )
    }
    val drawMethod = drawCandidates.single()

    // Redraw entry (optional): single-key (entity) invalidator preferred, no-arg fallback next.
    val singleRedraw = bodyClass.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            !method.name.startsWith("<") &&
            method.parameterTypes == listOf(entityType) &&
            method.returnType == "V" &&
            method.invokedDescriptors().any { it.contains("->invalidate[]V") } &&
            method.invokedDescriptors().contains(drawMethod.descriptor())
    }
    val redrawPair: Pair<String, String> = if (singleRedraw.size == 1) {
        singleRedraw.single().name to "entity"
    } else {
        val bodyBoolFields = bodyClass.fields.filter { it.type == "Z" }
        val fallback = bodyClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                !method.name.startsWith("<") &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.invokedDescriptors().contains("Landroid/view/View;->invalidate[]V") &&
                method.invokedDescriptors().any { it.startsWith("Landroid/graphics/Rect;->union[") } &&
                method.fieldWrites().any { write ->
                    bodyBoolFields.any { field -> write == field.descriptor() }
                }
        }
        if (fallback.size == 1) {
            fallback.single().name to "none"
        } else {
            println(
                "[keyboard] per-key redraw fallback unresolved (single=${singleRedraw.size}, " +
                    "fallback=${fallback.size}); motion redraw will use invalidate"
            )
            "" to ""
        }
    }

    val args = listOf(
        dotted(bodyClassType),
        getter.name,
        dotted(modelType),
        hitTest.name,
        dotted(entityType),
        quad[0].name,
        quad[1].name,
        quad[2].name,
        quad[3].name,
        redrawPair.first,
        redrawPair.second,
        drawMethod.name,
    )
    // Single packed argument: one const-string register fits every host register count,
    // unlike a wide invoke that can push outs_size past a small method's registers.
    val packed = args.joinToString("|")
    val smali = """
        const-string v0, "$packed"
        invoke-static {v0}, $PER_KEY_BOUNDS->configure(Ljava/lang/String;)V
    """.trimIndent()
    val (_, onCreate, _) = findApplicationOnCreate()
    onCreate.addInstructions(0, smali)
    println(
        "[keyboard] per-key chain resolved: ${getter.definingClass}->${getter.name} -> " +
            "${hitTest.definingClass}->${hitTest.name} -> $entityType fields " +
            quad.joinToString(",") { it.name } +
            " redraw=${redrawPair.first.ifEmpty { "none" }}(${redrawPair.second})"
    )

    // Motion transforms live inside the per-key draw: begin at head, end before every return.
    val mutableBody = mutableClassDefByOrNull(bodyClassType)
        ?: throw PatchException("keyboard body class $bodyClassType vanished during scan")
    val mutableDraws = mutableBody.methods.filterIsInstance<MutableMethod>().filter { method ->
        method.name == drawMethod.name &&
            method.parameterTypes == drawMethod.parameterTypes &&
            method.returnType == drawMethod.returnType
    }
    if (mutableDraws.size != 1) {
        throw PatchException(
            "per-key draw ${drawMethod.descriptor()} matches ${mutableDraws.size} mutable method(s), expected exactly 1"
        )
    }
    val mutableDraw = mutableDraws.single()
    mutableDraw.addInstructions(
        0,
        "invoke-static {p1, p2, p0}, $KEY_EFFECTS->beginKeyDraw(Landroid/graphics/Canvas;Ljava/lang/Object;Landroid/view/View;)V",
    )
    // Skip the buffer bake entirely for motion-active keys (mirrors the realOS around-hook
    // returning without proceeding): the transformed face is painted by the screen-space
    // overlay redraw, so no at-rest ghost remains in the cached buffer.
    val skipFree = mutableDraw.findFreeRegister(1, *mutableDraw.paramRegisters())
    mutableDraw.addInstructionsWithLabels(
        1,
        """
        invoke-static {p2}, $KEY_EFFECTS->shouldSkipBake(Ljava/lang/Object;)Z
        move-result v$skipFree
        if-eqz v$skipFree, :draw
        return-void
        :draw
        nop
        """.trimIndent(),
    )
    val drawReturns = mutableDraw.instructions.indices.filter { index ->
        mutableDraw.instructions[index].opcode == Opcode.RETURN_VOID
    }
    if (drawReturns.isEmpty()) {
        throw PatchException("${drawMethod.descriptor()} has no return-void to end the motion transform")
    }
    mutableDraw.addInstructionsBeforeReturns(setOf(Opcode.RETURN_VOID)) { _, _, _ ->
        "invoke-static {p1}, $KEY_EFFECTS->endKeyDraw(Landroid/graphics/Canvas;)V"
    }
    // End of the body draw frame: clear the frame-time snapshot so live checks outside a
    // frame use wall-clock uptime (mirrors the realOS end-of-frame clearing).
    val mutableOnDraws = mutableBody.methods.filterIsInstance<MutableMethod>().filter { method ->
        method.name == "onDraw" &&
            method.parameterTypes == listOf(CANVAS) &&
            method.returnType == "V"
    }
    if (mutableOnDraws.size != 1) {
        throw PatchException(
            "found ${mutableOnDraws.size} mutable onDraw(Canvas) method(s) in $bodyClassType, expected exactly 1"
        )
    }
    mutableOnDraws.single().addInstructionsBeforeReturns(setOf(Opcode.RETURN_VOID)) { _, _, _ ->
        "invoke-static {}, $KEY_EFFECTS->endDrawFrame()V"
    }
    println("[keyboard] motion transforms wired in ${drawMethod.descriptor()} (${drawReturns.size} return(s))")
}

/** Wires the two native shadow passes for motion transforms. */
internal fun injectShadowPasses(bodyClassType: String) {
    val bodyClass = classDefByOrNull(bodyClassType)
        ?: throw PatchException("keyboard body class $bodyClassType not found; shadow passes cannot be resolved")
    val onDraws = bodyClass.methods.filter { method ->
        method.name == "onDraw" && method.parameterTypes == listOf(CANVAS) && method.returnType == "V"
    }
    if (onDraws.size != 1) {
        throw PatchException(
            "found ${onDraws.size} onDraw(Canvas) method(s) in $bodyClassType, expected exactly 1"
        )
    }
    val shapeCandidates = onDraws.single().invokedDescriptors()
        .mapNotNull { descriptor -> resolveInvokedMethod(descriptor) }
        .filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes == listOf(CANVAS, "Ljava/util/List;", "Z") &&
                method.returnType == "V"
        }
        .distinctBy { it.descriptor() }
    val underlays = shapeCandidates.filter { method ->
        method.invokedDescriptors().any { it.startsWith("Landroid/graphics/Canvas;->drawBitmap[") }
    }
    val overlays = shapeCandidates.filter { method ->
        method.invokedDescriptors().contains("Landroid/graphics/Canvas;->isHardwareAccelerated[]Z")
    }
    if (underlays.size != 1 || overlays.size != 1 ||
        underlays.single().descriptor() == overlays.single().descriptor()
    ) {
        throw PatchException(
            "shadow passes from onDraw: shape=${shapeCandidates.size}, " +
                "underlay=${underlays.size}, overlay=${overlays.size}, expected exactly 1 of each (distinct)"
        )
    }

    fun wireShadowPass(method: Method, isOverlay: Boolean, label: String) {
        val mutable = (mutableClassDefByOrNull(method.definingClass)
            ?: throw PatchException("shadow pass class ${method.definingClass} vanished during scan"))
            .methods.filterIsInstance<MutableMethod>()
            .singleOrNull { candidate ->
                candidate.name == method.name &&
                    candidate.parameterTypes == method.parameterTypes &&
                    candidate.returnType == method.returnType
            }
            ?: throw PatchException("mutable copy of ${method.descriptor()} not found")

        val headFree = mutable.findFreeRegister(0, *mutable.paramRegisters())
        mutable.addInstructions(
            0,
            """
            const/4 v$headFree, ${if (isOverlay) "0x1" else "0x0"}
            invoke-static {p0, p1, p2, v$headFree}, $KEY_EFFECTS->beginShadowPass(Landroid/graphics/Canvas;Ljava/util/List;ZZ)Ljava/util/List;
            move-result-object v$headFree
            move-object p1, v$headFree
            """.trimIndent(),
        )

        val returns = mutable.instructions.indices.filter { index ->
            mutable.instructions[index].opcode == Opcode.RETURN_VOID
        }
        if (returns.isEmpty()) {
            throw PatchException("${method.descriptor()} has no return-void to end the shadow pass")
        }
        val classDotted = dotted(method.definingClass)
        // Tail points cover every branch to a return (partition pop is idempotent).
        val snapshot = mutable.instructions.toList()
        val addressByIndex = mutableListOf<Int>()
        var address = 0
        for (instruction in snapshot) {
            addressByIndex += address
            address += instruction.codeUnits
        }
        val indexByAddress = addressByIndex.withIndex().associate { it.value to it.index }
        val points = mutableListOf<Int>()
        for (returnIndex in returns) {
            points += returnIndex
            snapshot.forEachIndexed { index, instruction ->
                val offset = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction)
                    ?.codeOffset ?: return@forEachIndexed
                if (indexByAddress[addressByIndex[index] + offset] == returnIndex) {
                    points += index
                }
            }
        }
        for (pointIndex in points.distinct().sortedDescending()) {
            val frees = mutable.freeRegistersAt(pointIndex, 3, *mutable.paramRegisters())
            mutable.addInstructions(
                pointIndex,
                """
                const-string v${frees[0]}, "$classDotted"
                const-string v${frees[1]}, "${method.name}"
                const/4 v${frees[2]}, ${if (isOverlay) "0x1" else "0x0"}
                invoke-static {p0, p2, v${frees[2]}, v${frees[0]}, v${frees[1]}}, $KEY_EFFECTS->endShadowPass(Landroid/graphics/Canvas;ZILjava/lang/String;Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
        println("[keyboard] shadow $label pass wired in ${method.descriptor()} (${returns.size} return(s), ${points.distinct().size} tail point(s))")
    }

    wireShadowPass(underlays.single(), isOverlay = false, label = "underlay")
    wireShadowPass(overlays.single(), isOverlay = true, label = "overlay")
}

private fun resolveInvokedMethod(descriptor: String): Method? {
    val definingClass = descriptor.substringBefore("->")
    val classDef = classDefByOrNull(definingClass) ?: return null
    return classDef.methods.firstOrNull { it.descriptor() == descriptor }
}

/**
 * Wires the inline autofill strip: adds the two framework inline-suggestion overrides to the
 * IME service (delegating to the extension) and resets the strip on input start/finish.
 * The toolbar container class is resolved here and baked into the response entry call.
 */
internal fun injectAutofill() {
    var toolbarType: String? = null
    var toolbarCount = 0
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/oplus/keyboard/input/view/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.parameterTypes == listOf("Ljava/util/List;") &&
                method.returnType == "V" &&
                method.usesString("key_toolbar_align_right")
            ) {
                toolbarCount += 1
                toolbarType = classDef.type
            }
        }
    }
    if (toolbarCount != 1 || toolbarType == null) {
        throw PatchException(
            "found $toolbarCount toolbar layout method(s) (List->void using " +
                "\"key_toolbar_align_right\" in input.view), expected exactly 1"
        )
    }

    val imeService = mutableClassDefByOrNull(IME_SERVICE)
        ?: throw PatchException("IME service $IME_SERVICE not found; inline autofill cannot be wired")
    val declaredNames = imeService.methods.map { it.name }.toSet()
    if ("onCreateInlineSuggestionsRequest" in declaredNames ||
        "onInlineSuggestionsResponse" in declaredNames
    ) {
        throw PatchException(
            "$IME_SERVICE already declares inline suggestion methods; refusing to add duplicates"
        )
    }

    imeService.addMethod(
        name = "onCreateInlineSuggestionsRequest",
        parameters = listOf("Landroid/os/Bundle;"),
        returnType = "Landroid/view/inputmethod/InlineSuggestionsRequest;",
        smali = """
            const-string v0, "${dotted(toolbarType)}"
            invoke-static {p0, p1, v0}, $AUTOFILL_STRIP->createRequest(Ljava/lang/Object;Landroid/os/Bundle;Ljava/lang/String;)Landroid/view/inputmethod/InlineSuggestionsRequest;
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )
    imeService.addMethod(
        name = "onInlineSuggestionsResponse",
        parameters = listOf("Landroid/view/inputmethod/InlineSuggestionsResponse;"),
        smali = """
            const-string v0, "${dotted(toolbarType)}"
            invoke-static {p0, p1, v0}, $AUTOFILL_STRIP->onResponse(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
            return-void
        """.trimIndent(),
    )

    val resets = listOf(
        "onStartInput" to listOf(EDITOR_INFO, "Z"),
        "onFinishInputView" to listOf("Z"),
    )
    for ((name, params) in resets) {
        val methods = imeService.methods.filterIsInstance<MutableMethod>().filter { method ->
            method.name == name && method.parameterTypes == params && method.returnType == "V"
        }
        if (methods.size != 1) {
            throw PatchException(
                "found ${methods.size} $name method(s) declared in $IME_SERVICE, expected exactly 1"
            )
        }
        methods.single().addInstructions(
            0,
            "invoke-static {p0}, $AUTOFILL_STRIP->onReset(Ljava/lang/Object;)V",
        )
    }
    println("[keyboard] inline autofill wired on $IME_SERVICE (toolbar container $toolbarType)")
}

/**
 * Wires the autofill toolbar button: registers the item into the tool catalog, the
 * state-manager transform, the toolbox data and the toolbar layout, and serves its icons.
 * All five anchors must resolve uniquely or the whole inject fails closed.
 */
internal fun injectAutofillButton() {
    // §10 toolbar item icon class: input.ui.data *()Drawable using colorToolbarIconNormal.
    var iconMethod: Method? = null
    var iconCount = 0
    // §12 toolbox data: input.toolbox *()List using iconToolboxSwitchBoard.
    var toolboxDataMethod: Method? = null
    var toolboxCount = 0
    // §14 theme icon loader: static (String, ThemeCompatMode) -> Drawable.
    var themeIconMethod: Method? = null
    var themeIconCount = 0
    // §9 toolbar layout: input.view (List)V using key_toolbar_align_right.
    var layoutMethod: Method? = null
    var layoutCount = 0

    val toolStateManagerClasses = mutableSetOf<String>()
    classDefForEach { classDef ->
        val type = classDef.type
        val inManager = type.startsWith("Lcom/oplus/keyboard/input/manager/")
        if (inManager && classDef.methods.any { it.usesString("ToolStateManager") }) {
            toolStateManagerClasses += type
        }
        classDef.methods.forEach { method ->
            if (type.startsWith("Lcom/oplus/keyboard/input/ui/data/") &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "Landroid/graphics/drawable/Drawable;" &&
                method.usesString("colorToolbarIconNormal")
            ) {
                iconCount += 1
                iconMethod = method
            }
            if (type.startsWith("Lcom/oplus/keyboard/input/toolbox/") &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "Ljava/util/List;" &&
                method.usesString("iconToolboxSwitchBoard")
            ) {
                toolboxCount += 1
                toolboxDataMethod = method
            }
            if (type.startsWith("Lcom/oplus/keyboard/input/view/") &&
                method.parameterTypes == listOf("Ljava/util/List;") &&
                method.returnType == "V" &&
                method.usesString("key_toolbar_align_right")
            ) {
                layoutCount += 1
                layoutMethod = method
            }
            if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes == listOf(
                    "Ljava/lang/String;",
                    "Lcom/oplus/keyboard/base/theme/enums/ThemeCompatMode;",
                ) &&
                method.returnType == "Landroid/graphics/drawable/Drawable;"
            ) {
                themeIconCount += 1
                themeIconMethod = method
            }
        }
    }
    // §11 catalog create + §13 transform live on the ToolStateManager classes.
    var catalogMethod: Method? = null
    var catalogCount = 0
    var transformMethod: Method? = null
    var transformCount = 0
    for (type in toolStateManagerClasses) {
        val classDef = classDefByOrNull(type) ?: continue
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes == listOf("Landroid/content/Context;") &&
                method.returnType != "V" && method.returnType != "Z"
            ) {
                catalogCount += 1
                catalogMethod = method
            }
            if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes == listOf("Ljava/util/List;", "Ljava/util/List;") &&
                (method.returnType == "Lkotlin/Pair;" || method.returnType.endsWith("Pair;"))
            ) {
                transformCount += 1
                transformMethod = method
            }
        }
    }

    fun exactlyOne(count: Int, label: String): Method {
        val found = when (label) {
            "icon" -> iconMethod
            "catalog" -> catalogMethod
            "transform" -> transformMethod
            "toolbox" -> toolboxDataMethod
            "layout" -> layoutMethod
            else -> themeIconMethod
        }
        if (count != 1 || found == null) {
            throw PatchException("autofill toolbar: found $count $label anchor(s), expected exactly 1")
        }
        return found
    }
    val icon = exactlyOne(iconCount, "icon")
    val catalog = exactlyOne(catalogCount, "catalog")
    val transform = exactlyOne(transformCount, "transform")
    val toolbox = exactlyOne(toolboxCount, "toolbox")
    val layout = exactlyOne(layoutCount, "layout")
    val themeIcon = exactlyOne(themeIconCount, "theme icon")
    val itemClassDotted = dotted(icon.definingClass)

    fun mutableMethodOf(method: Method): MutableMethod =
        (mutableClassDefByOrNull(method.definingClass)
            ?: throw PatchException("class ${method.definingClass} vanished during scan"))
            .methods.filterIsInstance<MutableMethod>()
            .singleOrNull { candidate ->
                candidate.name == method.name &&
                    candidate.parameterTypes == method.parameterTypes &&
                    candidate.returnType == method.returnType
            }
            ?: throw PatchException("mutable copy of ${method.descriptor()} not found")

    // 1. Transform (static (List,List)Pair): replace both list params with prepared copies.
    val transformMutable = mutableMethodOf(transform)
    val transformFrees = transformMutable.freeRegistersAt(0, 2, *transformMutable.paramRegisters())
    transformMutable.addInstructions(
        0,
        """
        const-string v${transformFrees[0]}, "$itemClassDotted"
        invoke-static {p0, p1, v${transformFrees[0]}}, $AUTOFILL_BUTTON->prepareTransform(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)[Ljava/lang/Object;
        move-result-object v${transformFrees[0]}
        const/4 v${transformFrees[1]}, 0x0
        aget-object p0, v${transformFrees[0]}, v${transformFrees[1]}
        check-cast p0, Ljava/util/List;
        const/4 v${transformFrees[1]}, 0x1
        aget-object p1, v${transformFrees[0]}, v${transformFrees[1]}
        check-cast p1, Ljava/util/List;
        """.trimIndent(),
    )

    // 2. Catalog create (static (Context)): rewrite the returned catalog before each return.
    val catalogMutable = mutableMethodOf(catalog)
    val catalogReturns = catalogMutable.instructions.indices.filter { index ->
        catalogMutable.instructions[index].opcode == Opcode.RETURN_OBJECT
    }
    if (catalogReturns.isEmpty()) {
        throw PatchException("${catalog.descriptor()} has no return-object")
    }
    catalogMutable.addInstructionsBeforeReturns(setOf(Opcode.RETURN_OBJECT)) { pointIndex, returnIndex, snapshot ->
        val register = (snapshot[returnIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("return-object at $returnIndex in ${catalog.descriptor()} has no readable register")
        val free = catalogMutable.findFreeRegister(
            pointIndex, register, *catalogMutable.paramRegisters(),
        )
        """
        const-string v$free, "$itemClassDotted"
        invoke-static {v$register, p0, v$free}, $AUTOFILL_BUTTON->fixCatalog(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
        move-result-object v$register
        check-cast v$register, ${catalog.returnType}
        """.trimIndent()
    }

    // 3. Toolbox data (instance ()List): rewrite the returned list before each return.
    val toolboxMutable = mutableMethodOf(toolbox)
    val toolboxReturns = toolboxMutable.instructions.indices.filter { index ->
        toolboxMutable.instructions[index].opcode == Opcode.RETURN_OBJECT
    }
    if (toolboxReturns.isEmpty()) {
        throw PatchException("${toolbox.descriptor()} has no return-object")
    }
    // In-place mutation only (no result write-back): safe to also run before conditional
    // branches that jump straight to the return, where register types must stay intact
    // for the fall-through path (the host still calls ArrayList.removeIf on the register).
    run {
        val snapshot = toolboxMutable.instructions.toList()
        val returnIndices = snapshot.indices.filter { index ->
            snapshot[index].opcode == Opcode.RETURN_OBJECT
        }
        if (returnIndices.isEmpty()) {
            throw PatchException("${toolbox.descriptor()} has no return-object")
        }
        val addressByIndex = mutableListOf<Int>()
        var address = 0
        for (instruction in snapshot) {
            addressByIndex += address
            address += instruction.codeUnits
        }
        val indexByAddress = addressByIndex.withIndex().associate { it.value to it.index }
        val points = mutableListOf<Pair<Int, Int>>()
        for (returnIndex in returnIndices) {
            points += returnIndex to returnIndex
            snapshot.forEachIndexed { index, instruction ->
                val offset = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction)
                    ?.codeOffset ?: return@forEachIndexed
                if (indexByAddress[addressByIndex[index] + offset] == returnIndex) {
                    points += index to returnIndex
                }
            }
        }
        for ((pointIndex, returnIndex) in points.distinct().sortedByDescending { it.first }) {
            val register = (snapshot[returnIndex] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException(
                    "return-object at $returnIndex in ${toolbox.descriptor()} has no readable register"
                )
            toolboxMutable.addInstructions(
                pointIndex,
                "invoke-static {v$register, p0}, $AUTOFILL_BUTTON->transformToolboxInPlace(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
    }

    // 4. Toolbar layout (instance (List)V): prepare the list argument, bind clicks at the end.
    val layoutMutable = mutableMethodOf(layout)
    val layoutFree = layoutMutable.findFreeRegister(0, *layoutMutable.paramRegisters())
    layoutMutable.addInstructions(
        0,
        """
        const-string v$layoutFree, "$itemClassDotted"
        invoke-static {p1, p0, v$layoutFree}, $AUTOFILL_BUTTON->prepareLayoutList(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
        move-result-object v$layoutFree
        check-cast v$layoutFree, Ljava/util/List;
        move-object p1, v$layoutFree
        """.trimIndent(),
    )
    layoutMutable.addInstructionsBeforeReturns(setOf(Opcode.RETURN_VOID)) { _, _, _ ->
        "invoke-static {p0}, $AUTOFILL_BUTTON->bindToolbarClicks(Ljava/lang/Object;)V"
    }

    // 5. Item icon (instance ()Drawable): serve our drawable for our item id.
    val iconMutable = mutableMethodOf(icon)
    val iconFree = iconMutable.findFreeRegister(0, *iconMutable.paramRegisters())
    iconMutable.addInstructions(
        0,
        """
        invoke-static {p0}, $AUTOFILL_BUTTON->iconForItem(Ljava/lang/Object;)Landroid/graphics/drawable/Drawable;
        move-result-object v$iconFree
        if-eqz v$iconFree, :f4t_skip
        return-object v$iconFree
        :f4t_skip
        nop
        """.trimIndent(),
    )

    // 6. Theme icon loader (static (String,Mode)Drawable): serve our drawable for our names.
    val themeMutable = mutableMethodOf(themeIcon)
    val themeFree = themeMutable.findFreeRegister(0, *themeMutable.paramRegisters())
    themeMutable.addInstructions(
        0,
        """
        invoke-static {p0, p1}, $AUTOFILL_BUTTON->themeIcon(Ljava/lang/Object;Ljava/lang/Object;)Landroid/graphics/drawable/Drawable;
        move-result-object v$themeFree
        if-eqz v$themeFree, :f4t_skip
        return-object v$themeFree
        :f4t_skip
        nop
        """.trimIndent(),
    )

    // Capture the IME service instance for click dispatch.
    val imeService = mutableClassDefByOrNull(IME_SERVICE)
        ?: throw PatchException("IME service $IME_SERVICE not found for toolbar capture")
    val createInputViews = imeService.methods.filterIsInstance<MutableMethod>().filter { method ->
        method.name == "onCreateInputView" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Landroid/view/View;"
    }
    if (createInputViews.size != 1) {
        throw PatchException(
            "found ${createInputViews.size} onCreateInputView() method(s) declared in $IME_SERVICE, expected exactly 1"
        )
    }
    createInputViews.single().addInstructions(
        0,
        "invoke-static {p0}, $AUTOFILL_BUTTON->captureIme(Ljava/lang/Object;)V",
    )

    // Custom footprint picker result lands here.
    val documentActivity = mutableClassDefByOrNull(DOCUMENT_ACTIVITY)
        ?: throw PatchException("document activity $DOCUMENT_ACTIVITY not found for footprint picker")
    val activityResults = documentActivity.methods.filterIsInstance<MutableMethod>().filter { method ->
        method.name == "onActivityResult" &&
            method.parameterTypes == listOf("I", "I", "Landroid/content/Intent;") &&
            method.returnType == "V"
    }
    if (activityResults.size != 1) {
        throw PatchException(
            "found ${activityResults.size} onActivityResult(I,I,Intent) method(s) in $DOCUMENT_ACTIVITY, expected exactly 1"
        )
    }
    val onActivityResult = activityResults.single()
    onActivityResult.addInstructions(
        0,
        "invoke-static {p0, p1, p2, p3}, $FOOTPRINT_PICKER->onActivityResult(Ljava/lang/Object;IILandroid/content/Intent;)V\n" +
            "invoke-static {p0, p1, p2, p3}, $AI_WRITER_RELAY->onRelayResult(Landroid/app/Activity;IILandroid/content/Intent;)V",
    )
    // The host finishes itself after every result; keep the relay task alive for the
    // asynchronous entry service lookup while preserving the stock exit for other results.
    val finishIndices = onActivityResult.instructions.indices.filter { index ->
        val reference = (onActivityResult.instructions[index] as? ReferenceInstruction)?.reference
            as? MethodReference
        reference != null && reference.name == "finish" &&
            reference.parameterTypes.isEmpty() && reference.returnType == "V"
    }
    if (finishIndices.size != 1) {
        throw PatchException(
            "found ${finishIndices.size} finish() call(s) in $DOCUMENT_ACTIVITY->onActivityResult(), " +
                "expected exactly 1"
        )
    }
    onActivityResult.replaceInstruction(
        finishIndices.single(),
        "invoke-static {p0}, $AI_WRITER_RELAY->finishUnlessRelay(Landroid/app/Activity;)V",
    )

    println(
        "[keyboard] autofill toolbar wired: transform=${transform.descriptor()} catalog=${catalog.descriptor()} " +
            "toolbox=${toolbox.descriptor()} layout=${layout.descriptor()} icon=${icon.descriptor()} " +
            "themeIcon=${themeIcon.descriptor()}"
    )
}

// ---- per-key chain helpers ----

private fun convergeBoundsFields(
    fields: List<Field>,
    entityClass: ClassDef,
): List<Field>? {
    val fieldSet = fields.map { it.descriptor() }.toSet()

    fun orientByNames(candidates: List<Field>): List<Field>? {
        fun pick(vararg hints: String): Field? =
            candidates.filter { f -> hints.any { f.name.lowercase().contains(it) } }.singleOrNull()

        val left = pick("left", "start", "x1", "xstart", "minx")
        val right = pick("right", "end", "x2", "xend", "maxx")
        val top = pick("top", "y1", "ystart", "miny")
        val bottom = pick("bottom", "y2", "yend", "maxy")
        if (left == null || right == null || top == null || bottom == null) return null
        val quad = listOf(left, right, top, bottom)
        return quad.takeIf { it.map { f -> f.descriptor() }.toSet().size == 4 }
    }

    fun orientByDescriptor(four: List<Field>): List<Field>? {
        if (four.size != 4) return null
        if (four.map { it.descriptor() }.toSet().size != 4) return null
        return four.sortedBy { it.descriptor() }
    }

    orientByNames(fields)?.let { return it }

    fun usedFields(method: Method): List<Field> {
        val refs = method.fieldRefsAll()
        return fields.filter { refs.contains(it.descriptor()) }
    }

    for (method in entityClass.methods) {
        val used = usedFields(method)
        if (used.size == 4) {
            orientByDescriptor(used)?.let { return it }
        }
    }

    val paired = mutableSetOf<String>()
    val pairedFields = mutableListOf<Field>()
    for (method in entityClass.methods) {
        val used = usedFields(method)
        if (used.size == 2) {
            for (field in used) {
                if (paired.add(field.descriptor())) pairedFields.add(field)
            }
        }
    }
    if (pairedFields.size == 4) {
        orientByDescriptor(pairedFields)?.let { return it }
    }

    return null
}

private fun ClassDef.hasListField(): Boolean =
    fields.any { it.type == "Ljava/util/List;" }

private fun ClassDef.intFields(): List<Field> =
    fields.filter { it.type == "I" }

private fun Field.descriptor(): String = "$definingClass->$name:$type"

private fun dotted(type: String): String =
    type.removePrefix("L").removeSuffix(";").replace('/', '.')

private fun isPrimitiveOrVoid(type: String): Boolean =
    type == "V" || type == "Z" || type == "I" || type == "J" || type == "F" ||
        type == "D" || type == "B" || type == "C" || type == "S"

private fun Method.descriptor(): String =
    "$definingClass->$name$parameterTypes$returnType"

private fun Method.invokedDescriptors(): Set<String> =
    implementation?.instructions?.mapNotNull { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.let { "${it.definingClass}->${it.name}${it.parameterTypes}${it.returnType}" }
    }?.toSet() ?: emptySet()

private val FIELD_READ_OPCODES = setOf(
    com.android.tools.smali.dexlib2.Opcode.IGET,
    com.android.tools.smali.dexlib2.Opcode.IGET_WIDE,
    com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT,
    com.android.tools.smali.dexlib2.Opcode.IGET_BOOLEAN,
    com.android.tools.smali.dexlib2.Opcode.IGET_BYTE,
    com.android.tools.smali.dexlib2.Opcode.IGET_CHAR,
    com.android.tools.smali.dexlib2.Opcode.IGET_SHORT,
    com.android.tools.smali.dexlib2.Opcode.SGET,
    com.android.tools.smali.dexlib2.Opcode.SGET_WIDE,
    com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT,
    com.android.tools.smali.dexlib2.Opcode.SGET_BOOLEAN,
    com.android.tools.smali.dexlib2.Opcode.SGET_BYTE,
    com.android.tools.smali.dexlib2.Opcode.SGET_CHAR,
    com.android.tools.smali.dexlib2.Opcode.SGET_SHORT,
)

private val FIELD_WRITE_OPCODES = setOf(
    com.android.tools.smali.dexlib2.Opcode.IPUT,
    com.android.tools.smali.dexlib2.Opcode.IPUT_WIDE,
    com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT,
    com.android.tools.smali.dexlib2.Opcode.IPUT_BOOLEAN,
    com.android.tools.smali.dexlib2.Opcode.IPUT_BYTE,
    com.android.tools.smali.dexlib2.Opcode.IPUT_CHAR,
    com.android.tools.smali.dexlib2.Opcode.IPUT_SHORT,
    com.android.tools.smali.dexlib2.Opcode.SPUT,
    com.android.tools.smali.dexlib2.Opcode.SPUT_WIDE,
    com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT,
    com.android.tools.smali.dexlib2.Opcode.SPUT_BOOLEAN,
    com.android.tools.smali.dexlib2.Opcode.SPUT_BYTE,
    com.android.tools.smali.dexlib2.Opcode.SPUT_CHAR,
    com.android.tools.smali.dexlib2.Opcode.SPUT_SHORT,
)

private fun Method.fieldReads(): Set<String> =
    implementation?.instructions?.mapNotNull { instruction ->
        if (instruction.opcode !in FIELD_READ_OPCODES) return@mapNotNull null
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        reference?.let { "${it.definingClass}->${it.name}:${it.type}" }
    }?.toSet() ?: emptySet()

private fun Method.fieldRefsAll(): Set<String> =
    implementation?.instructions?.mapNotNull { instruction ->
        if (instruction.opcode !in FIELD_READ_OPCODES &&
            instruction.opcode !in FIELD_WRITE_OPCODES
        ) {
            return@mapNotNull null
        }
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        reference?.let { "${it.definingClass}->${it.name}:${it.type}" }
    }?.toSet() ?: emptySet()

/** Parameter register numbers of this method (params occupy the top registers). */
private fun MutableMethod.paramRegisters(): IntArray {
    val body = implementation
        ?: throw PatchException("$definingClass->$name has no mutable implementation")
    var insWords = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (param in parameterTypes) insWords += if (param == "J" || param == "D") 2 else 1
    val start = body.registerCount - insWords
    return (start until body.registerCount).toList().toIntArray()
}

/** Allocates existing registers only; fails the patch when none are free. */
private fun MutableMethod.freeRegistersAt(index: Int, count: Int, vararg excluded: Int): IntArray {
    val provider = getFreeRegisterProvider(index, count, *excluded)
    return IntArray(count) { provider.getFreeRegister() }
}

private fun Method.fieldWrites(): Set<String> =
    implementation?.instructions?.mapNotNull { instruction ->
        if (instruction.opcode !in FIELD_WRITE_OPCODES) return@mapNotNull null
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        reference?.let { "${it.definingClass}->${it.name}:${it.type}" }
    }?.toSet() ?: emptySet()

private fun Method.usesString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is StringReference && reference.string == value
    } == true
