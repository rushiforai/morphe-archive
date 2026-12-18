package app.aqua.patches.facebook

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.BitSet

private const val VIDEO_DATA_SOURCE = "Lcom/facebook/video/engine/api/VideoDataSource;"
private const val FB_USER_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val CONTEXT = "Landroid/content/Context;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val LIST = "Ljava/util/List;"
private const val BOXED_BOOLEAN = "Ljava/lang/Boolean;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val OBJECT = "Ljava/lang/Object;"
private const val LIST_ADD = "$LIST->add(Ljava/lang/Object;)Z"

private const val PATCH = "Download any reel"
private const val SIDEBAR = "UDDSideBarComponent"
private const val DOWNLOAD_ROW = "fds_control_download_video"
private const val TEST_ID = "download_button"
private const val HELPER = "aquaReelDownloadButton"
private const val VERTICAL_UFI_FLAG = "fdsConfig.enableFDSVerticalUfiFbReels"
private const val VERTICAL_UFI = "$FB_REEL_DOWNLOAD->verticalUfi(Z)Z"
private const val LABEL = "$FB_REEL_DOWNLOAD->label()Ljava/lang/String;"
private const val DOWNLOAD_BUTTON = "$FB_REEL_DOWNLOAD->downloadButton()Z"
private const val TAP_SLOT = 1
private const val SIDEBAR_BLOCK_ARGUMENTS = 6
private const val FACTORY_BLOCK = 40

private val ANSWERS = setOf(
    Opcode.MOVE_RESULT,
    Opcode.MOVE_RESULT_WIDE,
    Opcode.MOVE_RESULT_OBJECT,
    Opcode.MOVE_EXCEPTION,
)
private val NARROW_CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)
private val PLAYER_COPIES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

private class ButtonFactoryLayout(val actions: Int, val trailingBooleans: Int, val extras: Int = 0) {
    val label get() = 2 + actions
    val icon get() = 4 + actions
    val int get() = 14 + actions + extras
}

private class SidebarBlockPlace(
    val index: Int,
    val session: Int,
    val scoped: Int,
    val player: Int,
    val story: Int,
    val buttons: Int,
    val markers: Int,
    val scratch: Int,
)

private class LayoutBranch(val join: Int, val register: Int)

internal fun applyFacebookReelSidebarButton() {
    if (classDefByOrNull(FUNCTION1) == null) {
        throw PatchException("$PATCH: $FUNCTION1 not found in Facebook APK")
    }

    val names = reportedFieldNames(VIDEO_DATA_SOURCE, "videoHdUri")
    val hdField = names["videoHdUri"]
    val sdField = names["videoUri"]
    val manifestField = names["abrManifestContent"]
    if (hdField == null || sdField == null || manifestField == null) {
        throw PatchException("$PATCH: missing VideoDataSource fields in ${names.keys}")
    }

    val allClasses = mutableListOf<ClassDef>()
    classDefForEach { if (!it.type.startsWith("Lapp/aqua/")) allClasses.add(it) }

    val sidebars = mutableListOf<Pair<String, String>>()
    for (cls in allClasses) {
        for (method in cls.methods) {
            if (isSidebarBuilder(method, cls.methods)) {
                sidebars += cls.type to method.name
            }
        }
    }
    if (sidebars.size != 1) {
        throw PatchException("$PATCH: expected 1 UDDSideBarComponent builder, found ${sidebars.size}")
    }

    val (sidebarClass, sidebarName) = sidebars.single()
    val builderClass = mutableClassDefBy(sidebarClass)
    val sidebar = builderClass.methods.singleOrNull { it.name == sidebarName }
        ?: throw PatchException("$PATCH: ambiguous $sidebarName on $sidebarClass")
    val instructions = sidebar.instructions()

    val factoryCallers = reachedFactoryCallers(sidebar, builderClass.methods) { call ->
        classDefByOrNull(call.definingClass)?.let { resolveMethod(it, call) }
    }
    if (factoryCallers.isEmpty()) {
        throw PatchException("$PATCH: no button factory callers behind $sidebarClass->$sidebarName")
    }
    val factoryCalls = factoryCallers.flatMap { it.instructions() }

    val (renderClass, render) = sidebarRender(allClasses, sidebar)
    val component = mutableClassDefBy(renderClass)
    val scopedType = render.parameterTypes.singleOrNull()?.toString()
        ?: throw PatchException("$PATCH: expected 1 parameter on $renderClass->${render.name}")

    val factories = factoryCalls.mapNotNull { it.methodReference() }
        .filter(::isButtonFactory)
        .distinctBy { "${it.definingClass}->${it.name}" }
    if (factories.size != 1) {
        throw PatchException("$PATCH: expected 1 button factory, found ${factories.size}")
    }
    val factory = factories.single()
    val parameters = factory.parameterTypes.map(CharSequence::toString)
    val layout = buttonFactoryLayout(parameters)
        ?: throw PatchException("$PATCH: unexpected button factory shape $parameters")

    val modeType = parameters[1]
    val labelType = parameters[layout.label]
    val iconType = parameters[layout.icon]

    val modes = factoryCalls.mapNotNull { insn ->
        insn.fieldReference()?.takeIf { insn.opcode == Opcode.SGET_OBJECT && it.type == modeType }
    }.distinctBy { "${it.definingClass}->${it.name}" }
    if (modes.size != 1) {
        throw PatchException("$PATCH: expected 1 mode constant of $modeType, found ${modes.size}")
    }
    val mode = modes.single()

    val iconWrappers = factoryCalls.mapNotNull { insn ->
        insn.methodReference()?.takeIf {
            it.name == "<init>" &&
                it.parameterTypes.size == 1 &&
                mutableClassDefByOrNull(it.definingClass)?.superclass == iconType
        }
    }.distinctBy { it.definingClass }
    if (iconWrappers.size != 1) {
        throw PatchException("$PATCH: expected 1 icon wrapper of $iconType, found ${iconWrappers.size}")
    }
    val iconWrapper = iconWrappers.single()
    val iconEnumType = iconWrapper.parameterTypes.single().toString()

    var icon: FieldReference? = null
    for (cls in allClasses) {
        for (method in cls.methods) {
            val list = method.instructions()
            if (list.none { it.stringReference() == DOWNLOAD_ROW }) continue
            for (insn in list) {
                val field = insn.fieldReference() ?: continue
                if (insn.opcode == Opcode.SGET_OBJECT && field.type == iconEnumType && icon == null) {
                    icon = field
                }
            }
        }
    }
    val downloadIcon = icon ?: throw PatchException("$PATCH: no icon of $iconEnumType found for $DOWNLOAD_ROW")

    val playerField = component.fields.singleOrNull { field ->
        mutableClassDefByOrNull(field.type.toString())?.fields?.any {
            it.type.toString() == "Lcom/facebook/video/engine/api/VideoPlayerParams;"
        } == true
    } ?: throw PatchException("$PATCH: player field not found on $renderClass")

    val contextField = mutableClassDefBy(scopedType).fields.singleOrNull { it.type.toString() == CONTEXT }
        ?: throw PatchException("$PATCH: Context field not found on $scopedType")

    val markers = iconMarkers(sidebar, iconEnumType) { call ->
        classDefByOrNull(call.definingClass)?.let { resolveStatic(it, call) }
    }
    if (markers.size != 1) {
        throw PatchException("$PATCH: expected 1 icon marker, found ${markers.size}")
    }
    val marker = markers.single()

    val helper = ImmutableMethod(
        sidebarClass,
        HELPER,
        listOf(
            ImmutableMethodParameter(FB_USER_SESSION, null, null),
            ImmutableMethodParameter(scopedType, null, null),
            ImmutableMethodParameter(playerField.type.toString(), null, null),
            ImmutableMethodParameter(OBJECT, null, null),
            ImmutableMethodParameter(LIST, null, null),
            ImmutableMethodParameter(LIST, null, null),
        ),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(FACTORY_BLOCK + parameters.size + 6),
    ).toMutable().apply {
        val btn = buildButton(
            factory = factory,
            parameters = parameters,
            actions = layout.actions,
            extras = layout.extras,
            trailingBooleans = layout.trailingBooleans,
            mode = mode,
            icon = "${downloadIcon.definingClass}->${downloadIcon.name}:$iconEnumType",
            iconWrapperClass = iconWrapper.definingClass,
            iconEnumType = iconEnumType,
            labelType = labelType,
            scopedType = scopedType,
            contextField = contextField.name,
            hdField = hdField,
            sdField = sdField,
            manifestField = manifestField,
            marker = "${marker.definingClass}->${marker.name}($iconEnumType)${marker.returnType}",
        )
        addInstructions(
            0,
            """
                invoke-static { }, $DOWNLOAD_BUTTON
                move-result v0
                if-eqz v0, :no_download
                $btn
                :no_download
                return-void
            """.trimIndent(),
        )
    }
    builderClass.methods.add(helper)

    val assemblyIndex = sidebarAssemblyIndex(instructions)
    if (assemblyIndex <= 0) throw PatchException("$PATCH: $sidebarName does not assemble a sidebar")
    val assemblyRef = instructions[assemblyIndex].methodReference()!!
    val start = (instructions[assemblyIndex] as RegisterRangeInstruction).startRegister

    fun argReg(type: String): Int {
        val at = assemblyRef.parameterTypes.indexOfFirst { it.toString() == type }
        if (at < 0) throw PatchException("$PATCH: sidebar assembly takes no $type")
        return start + at
    }

    val playerParam = if (sidebar === render) {
        null
    } else {
        sidebar.parameterTypes.indices.singleOrNull { sidebar.parameterTypes[it].toString() == playerField.type.toString() }
            ?: throw PatchException("$PATCH: player param missing on $sidebarClass->$sidebarName")
    }

    val parking = if (playerParam != null) {
        null
    } else {
        instructions.withIndex().firstNotNullOfOrNull { (idx, insn) ->
            val field = insn.fieldReference() ?: return@firstNotNullOfOrNull null
            if (field.definingClass != sidebarClass || field.name != playerField.name) return@firstNotNullOfOrNull null
            val read = insn as? TwoRegisterInstruction ?: return@firstNotNullOfOrNull null
            val next = instructions.getOrNull(idx + 1) as? TwoRegisterInstruction
            next?.takeIf {
                instructions[idx + 1].opcode == Opcode.MOVE_OBJECT_FROM16 && it.registerB == read.registerA
            }?.let { idx + 1 to it.registerA }
        }
    }
    if (playerParam == null && parking == null) {
        throw PatchException("$PATCH: player is not parked in $sidebarName")
    }

    val playerReg = parking?.second ?: sidebar.parameterRegisterNumber(playerParam!!)
    val playerCopies = if (playerParam == null) {
        emptyList()
    } else {
        instructions.withIndex()
            .filter { (_, insn) -> insn.opcode in PLAYER_COPIES && (insn as TwoRegisterInstruction).registerB == playerReg }
            .map { (idx, insn) -> idx to (insn as TwoRegisterInstruction).registerA }
    }

    val storyType = assemblyRef.parameterTypes.map(CharSequence::toString)
        .singleOrNull { type ->
            type.startsWith("L") && type != FB_USER_SESSION && component.fields.any { it.type.toString() == type }
        } ?: throw PatchException("$PATCH: story type not found on $renderClass")

    val place = sidebar.sidebarBlockPlace(
        assemblyIndex = assemblyIndex,
        session = argReg(FB_USER_SESSION),
        scoped = argReg(scopedType),
        story = argReg(storyType),
        buttons = argReg(LIST),
        markers = argReg(ARRAY_LIST),
        player = playerReg,
        parkedAt = parking?.first,
        playerParameter = playerParam,
        playerCopies = playerCopies,
    )

    val r = place.scratch
    val helperSig = "$sidebarClass->$HELPER($FB_USER_SESSION$scopedType${playerField.type}$OBJECT$LIST$LIST)V"
    sidebar.addInstructionsAtControlFlowLabel(
        place.index,
        """
            invoke-static { }, $FB_REEL_DOWNLOAD->showsButton()Z
            move-result v$r
            if-eqz v$r, :aqua_facebooks_own
            move-object/from16 v$r, v${place.session}
            move-object/from16 v${r + 1}, v${place.scoped}
            move-object/from16 v${r + 2}, v${place.player}
            move-object/from16 v${r + 3}, v${place.story}
            move-object/from16 v${r + 4}, v${place.buttons}
            move-object/from16 v${r + 5}, v${place.markers}
            invoke-static/range { v$r .. v${r + 5} }, $helperSig
            :aqua_facebooks_own
            nop
        """.trimIndent(),
    )

    // Ensure accounts on the older button layout also get UDDSideBarComponent when enabled.
    val layoutMethod = sidebarLayoutMethod(allClasses, component.methods.single { it.name == render.name && it.parameterTypes == render.parameterTypes }, sidebar)
    val reader = verticalUfiReader(allClasses)
    val branch = layoutBranch(layoutMethod, reader)
    if (branch != null) {
        layoutMethod.addInstructionsAtControlFlowLabel(
            branch.join,
            """
                invoke-static/range { v${branch.register} .. v${branch.register} }, $VERTICAL_UFI
                move-result v${branch.register}
            """.trimIndent(),
        )
    }
}

private fun reportedFieldNames(owner: String, marker: String): Map<String, String> {
    val dumps = mutableClassDefBy(owner).methods.filter { m -> m.instructions().any { it.stringReference() == marker } }
    if (dumps.size != 1) throw PatchException("$PATCH: expected 1 debug dump on $owner for $marker, found ${dumps.size}")
    val dump = dumps.single()
    val instructions = dump.instructions()
    val names = mutableMapOf<String, String>()
    fun scan(from: Int, step: Int): String? {
        var name: String? = null
        var index = from
        while (index in instructions.indices) {
            val insn = instructions[index]
            if (insn.opcode.name.startsWith("invoke")) return name
            insn.stringReference()?.let { name = it }
            index += step
        }
        return null
    }
    instructions.forEachIndexed { index, insn ->
        val field = insn.fieldReference()
        if (field != null && field.definingClass == owner) {
            val name = scan(index + 1, 1) ?: scan(index - 1, -1)
            if (name != null) names[name] = field.name
        }
    }
    return names
}

private fun isSidebarBuilder(method: Method, siblings: Iterable<Method>): Boolean =
    namesSidebar(method) &&
        (sidebarAssemblyIndex(method.instructions()) >= 0 || buttonFactoryCallers(method, siblings).isNotEmpty()) &&
        siblings.none { outer -> outer.isNot(method) && namesSidebar(outer) && sidebarAssemblyIndex(outer.instructions()) >= 0 && outer.calls(method) }

private fun namesSidebar(method: Method) = method.instructions().any { it.stringReference() == SIDEBAR }

private fun Method.isNot(other: Method) =
    name != other.name || returnType != other.returnType ||
        parameterTypes.map(CharSequence::toString) != other.parameterTypes.map(CharSequence::toString)

private fun Method.calls(callee: Method) = instructions().any { insn ->
    insn.methodReference()?.let { call ->
        call.definingClass == callee.definingClass &&
            call.name == callee.name &&
            call.returnType == callee.returnType &&
            call.parameterTypes.map(CharSequence::toString) == callee.parameterTypes.map(CharSequence::toString)
    } == true
}

private fun sidebarAssemblyIndex(code: List<Instruction>): Int = code.indexOfFirst { insn ->
    (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
        insn.methodReference()?.let { call -> call.parameterTypes.count { it.toString() == ARRAY_LIST } == 2 } == true
}

private fun buttonFactoryCallers(builder: Method, siblings: Iterable<Method>): List<Method> {
    if (callsButtonFactory(builder)) return listOf(builder)
    return calledStatics(builder, siblings).filter(::callsButtonFactory)
}

private fun calledStatics(builder: Method, siblings: Iterable<Method>): List<Method> {
    val called = builder.instructions()
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .mapNotNull { it.methodReference() }
        .filter { it.definingClass == builder.definingClass }
    return siblings.filter { sibling ->
        AccessFlags.STATIC.isSet(sibling.accessFlags) &&
            called.any { call ->
                call.name == sibling.name &&
                    call.returnType == sibling.returnType &&
                    call.parameterTypes.map(CharSequence::toString) == sibling.parameterTypes.map(CharSequence::toString)
            }
    }
}

private fun resolveMethod(owner: ClassDef, call: MethodReference): Method? = owner.methods.firstOrNull { m ->
    m.name == call.name && m.returnType == call.returnType &&
        m.parameterTypes.map(CharSequence::toString) == call.parameterTypes.map(CharSequence::toString)
}

private fun resolveStatic(owner: ClassDef, call: MethodReference): Method? = owner.methods.firstOrNull { m ->
    AccessFlags.STATIC.isSet(m.accessFlags) &&
        m.name == call.name && m.returnType == call.returnType &&
        m.parameterTypes.map(CharSequence::toString) == call.parameterTypes.map(CharSequence::toString)
}

private fun reachedFactoryCallers(
    builder: Method,
    siblings: Iterable<Method>,
    resolve: (MethodReference) -> Method?,
): List<Method> {
    val direct = buttonFactoryCallers(builder, siblings)
    if (direct.isNotEmpty()) return direct
    val kinds = calledStatics(builder, siblings)
        .flatMap { it.instructions() }
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        .mapNotNull { it.methodReference() }
        .distinctBy { it.toString() }
        .mapNotNull(resolve)
        .filter(::callsButtonFactory)
        .distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes}" }
    if (kinds.isNotEmpty()) return kinds
    return builder.instructions()
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .mapNotNull { it.methodReference() }
        .filter { it.definingClass != builder.definingClass && !isButtonFactory(it) }
        .distinctBy { it.toString() }
        .mapNotNull(resolve)
        .filter { AccessFlags.STATIC.isSet(it.accessFlags) && callsButtonFactory(it) }
        .distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes}" }
}

private fun isButtonFactory(ref: MethodReference): Boolean =
    ref.parameterTypes.count { it.toString() == FUNCTION1 } == 4 &&
        ref.parameterTypes.firstOrNull()?.toString() == FB_USER_SESSION

private fun callsButtonFactory(method: Method): Boolean =
    method.instructions().any { it.methodReference()?.let(::isButtonFactory) == true }

private fun buttonFactoryLayout(parameters: List<String>): ButtonFactoryLayout? {
    val action = parameters.getOrNull(2) ?: return null
    val actions = parameters.drop(2).takeWhile { it == action }.size
    if (actions !in 1..2) return null
    val afterIcon = 5 + actions
    val extras = (afterIcon until parameters.size).firstOrNull { parameters[it] == BOXED_BOOLEAN }?.minus(afterIcon) ?: return null
    if (extras != 0 && extras != 2) return null
    if (parameters.subList(afterIcon, afterIcon + extras).any { !it.startsWith("L") }) return null
    val layout = ButtonFactoryLayout(actions, parameters.size - 15 - actions - extras, extras)
    if (layout.trailingBooleans !in 3..4) return null
    if (parameters[layout.label + 1] != parameters[layout.label]) return null
    if (parameters.subList(layout.int - 4, layout.int).any { it != FUNCTION1 }) return null
    if (parameters[layout.int] != "I" || parameters.drop(layout.int + 1).any { it != "Z" }) return null
    return layout
}

private fun sidebarRender(allClasses: List<ClassDef>, sidebar: Method): Pair<String, Method> {
    if (sidebar.parameterTypes.size == 1) return sidebar.definingClass to sidebar
    val renders = mutableListOf<Pair<String, Method>>()
    for (cls in allClasses) {
        for (m in cls.methods) {
            if (m.parameterTypes.size != 1) continue
            val scoped = m.parameterTypes.single().toString()
            val params = sidebar.parameterTypes.map(CharSequence::toString)
            if (params.count { it == scoped } == 1 && m.instructions().any { insn ->
                    insn.methodReference()?.let {
                        it.definingClass == sidebar.definingClass &&
                            it.name == sidebar.name &&
                            it.parameterTypes.map(CharSequence::toString) == params
                    } == true
                }
            ) {
                renders += cls.type to m
            }
        }
    }
    return renders.singleOrNull()
        ?: throw PatchException("$PATCH: expected 1 render for ${sidebar.definingClass}->${sidebar.name}, found ${renders.size}")
}

private fun iconMarkers(builder: Method, iconEnumType: String, resolve: (MethodReference) -> Method?): List<MethodReference> {
    fun markersIn(method: Method) = method.instructions().mapNotNull { it.methodReference() }.filter {
        it.parameterTypes.size == 1 && it.parameterTypes.single().toString() == iconEnumType && it.returnType != "V"
    }
    val own = markersIn(builder)
    val found = own.ifEmpty {
        builder.instructions()
            .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
            .mapNotNull { it.methodReference() }
            .filter { call -> call.returnType == "V" && call.parameterTypes.any { it.toString() == iconEnumType } }
            .distinctBy { it.toString() }
            .mapNotNull(resolve)
            .flatMap(::markersIn)
    }
    return found.distinctBy { "${it.definingClass}->${it.name}" }
}

private fun buildButton(
    factory: MethodReference,
    parameters: List<String>,
    actions: Int,
    extras: Int,
    trailingBooleans: Int,
    mode: FieldReference,
    icon: String,
    iconWrapperClass: String,
    iconEnumType: String,
    labelType: String,
    scopedType: String,
    contextField: String,
    hdField: String,
    sdField: String,
    manifestField: String,
    marker: String,
): String {
    val signature = "${factory.definingClass}->${factory.name}" +
        parameters.joinToString("", "(", ")") + factory.returnType
    val shift = actions - 1
    val tail = shift + extras
    val handlerInits = (1..6).joinToString("\n") { slot ->
        val saves = if (slot == TAP_SLOT) 1 else 0
        """
            new-instance v20, $FB_REEL_DOWNLOAD
            move-object/from16 v21, v4
            move-object/from16 v22, v5
            const-string v23, "$hdField"
            const-string v24, "$sdField"
            const-string v25, "$manifestField"
            const/16 v26, 0x$slot
            const/16 v27, 0x$saves
            invoke-direct/range { v20 .. v27 }, $FB_REEL_DOWNLOAD-><init>($OBJECT${CONTEXT}Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZ)V
            move-object/from16 v${8 + slot}, v20
        """.trimIndent()
    }
    val trailing = (0 until trailingBooleans).joinToString("\n") { index ->
        val value = if (index == 1) 1 else 0
        "        const/16 v${56 + tail + index}, 0x$value"
    }

    return """
        move-object/from16 v0, p1
        iget-object v0, v0, $scopedType->$contextField:$CONTEXT
        move-object/from16 v5, v0
        move-object/from16 v4, p2
        move-object/from16 v6, p0

        $handlerInits
        invoke-static { }, $LABEL
        move-result-object v1

        const/4 v2, 0x0
        move-object/from16 v42, v2
${(1..shift).joinToString("") { "        move-object/from16 v${42 + it}, v2\n" }}
        new-instance v2, $labelType
        invoke-direct { v2, v1, v9 }, $labelType-><init>(Ljava/lang/String;$FUNCTION1)V
        move-object/from16 v${43 + shift}, v2

        new-instance v2, $labelType
        invoke-direct { v2, v1, v10 }, $labelType-><init>(Ljava/lang/String;$FUNCTION1)V
        move-object/from16 v${44 + shift}, v2

        sget-object v7, $icon
        new-instance v2, $iconWrapperClass
        invoke-direct { v2, v7 }, $iconWrapperClass-><init>($iconEnumType)V
        move-object/from16 v${45 + shift}, v2

        move-object/from16 v40, v6
        sget-object v41, ${mode.definingClass}->${mode.name}:${mode.type}
${(0 until extras).joinToString("") { "        const/16 v${46 + shift + it}, 0x0\n" }}
        sget-object v${46 + tail}, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        sget-object v${47 + tail}, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        const-string v${48 + tail}, "$TEST_ID"
        const-string v${49 + tail}, ""
        const/16 v${50 + tail}, 0x0
        move-object/from16 v${51 + tail}, v11
        move-object/from16 v${52 + tail}, v12
        move-object/from16 v${53 + tail}, v13
        move-object/from16 v${54 + tail}, v14
        const/16 v${55 + tail}, 0x11
$trailing

        invoke-static/range { v40 .. v${55 + tail + trailingBooleans} }, $signature
        move-result-object v0
        move-object/from16 v1, p4
        invoke-interface { v1, v0 }, $LIST_ADD

        sget-object v2, $icon
        invoke-static { v2 }, $marker
        move-result-object v2
        move-object/from16 v1, p5
        invoke-interface { v1, v2 }, $LIST_ADD
    """.trimIndent()
}

private fun verticalUfiReader(allClasses: List<ClassDef>): MethodReference {
    val readers = allClasses.asSequence()
        .flatMap { it.methods }
        .flatMap { m ->
            val code = m.instructions()
            code.indices.filter { code[it].stringReference() == VERTICAL_UFI_FLAG }.mapNotNull { named ->
                (named - 1 downTo maxOf(0, named - 6)).firstNotNullOfOrNull { at ->
                    code[at].takeIf { it.opcode == Opcode.INVOKE_INTERFACE || it.opcode == Opcode.INVOKE_INTERFACE_RANGE }
                        ?.methodReference()
                }?.takeIf { it.returnType == "Z" && it.parameterTypes.isEmpty() }
            }
        }
        .distinctBy(MethodReference::toString)
        .toList()
    return readers.singleOrNull()
        ?: throw PatchException("$PATCH: expected 1 config read for $VERTICAL_UFI_FLAG, found ${readers.size}")
}

private fun sidebarLayoutMethod(allClasses: List<ClassDef>, render: MutableMethod, builder: MutableMethod): MutableMethod {
    if (render === builder) return render
    val reader = verticalUfiReader(allClasses).toString()
    fun reads(method: Method) = method.instructions().any { it.methodReference()?.toString() == reader }
    return if (!reads(render) && reads(builder)) builder else render
}

private fun layoutBranch(render: Method, reader: MethodReference): LayoutBranch? {
    val code = render.instructions()
    val ask = code.indices.filter { code[it].methodReference()?.toString() == reader.toString() }.singleOrNull() ?: return null
    val join = ask + 5
    if (join > code.lastIndex) return null
    val answer = code[ask + 1]
    if (answer.opcode != Opcode.MOVE_RESULT) return null
    val read = (answer as OneRegisterInstruction).registerA
    val flag = literalWrite(code[ask + 2], 1) ?: return null
    if (literalWrite(code[ask + 4], 0) != flag || flag == read || flag > 255) return null
    val test = code[ask + 3]
    if (test.opcode != Opcode.IF_EQ) return null
    test as TwoRegisterInstruction
    val one = when (read) {
        test.registerA -> test.registerB
        test.registerB -> test.registerA
        else -> return null
    }
    val flow = ControlFlow.of(render)
    if (flow.normal[ask + 3].toSet() != setOf(ask + 4, join) || flow.normal[ask + 4] != listOf(join)) return null
    if (render.writersReaching(ask + 3, one).any { it < 0 || literalWrite(code[it], 1) != one }) return null
    if (render.writersReaching(join, flag) != listOf(ask + 2, ask + 4)) return null
    val branches = listOf(ask + 2, ask + 4).map { render.readsAfter(it, flag).singleOrNull() ?: return null }.distinct()
    val branch = code[branches.singleOrNull() ?: return null]
    if (branch.opcode != Opcode.IF_EQZ || (branch as OneRegisterInstruction).registerA != flag) return null
    return LayoutBranch(join, flag)
}

private fun Method.sidebarBlockPlace(
    assemblyIndex: Int,
    session: Int,
    scoped: Int,
    story: Int,
    buttons: Int,
    markers: Int,
    player: Int,
    parkedAt: Int?,
    playerParameter: Int?,
    playerCopies: List<Pair<Int, Int>>,
): SidebarBlockPlace {
    val code = implementation!!.instructions.toList()
    val locals = localRegisterCount()
    val refusals = mutableListOf<String>()
    for (index in straightRunStart(assemblyIndex) until assemblyIndex) {
        if (code[index].opcode in ANSWERS) continue
        try {
            val held = listOf(session, scoped, story, buttons, markers).map { argumentAt(index, assemblyIndex, it) }
            parkedAt?.let { requireParkedAt("$PATCH: player", player, it, index) }
            val playerAt = playerParameter?.let { playerHeldAt("$PATCH: player", it, playerCopies, index) } ?: player
            val reads = held + playerAt
            val live = liveAcrossInjection(index)
            val scratch = (0..minOf(locals, 256) - SIDEBAR_BLOCK_ARGUMENTS).firstOrNull { first ->
                (first until first + SIDEBAR_BLOCK_ARGUMENTS).none { it in live || it in reads }
            } ?: throw PatchException("$PATCH: no $SIDEBAR_BLOCK_ARGUMENTS consecutive free locals at $index")
            return SidebarBlockPlace(index, held[0], held[1], playerAt, held[2], held[3], held[4], scratch)
        } catch (exception: PatchException) {
            refusals += "instruction $index: ${exception.message}"
        }
    }
    throw PatchException("$PATCH: no place for button before assembly at $assemblyIndex: ${refusals.firstOrNull()}")
}

private fun Method.straightRunStart(index: Int): Int {
    val flow = ControlFlow.of(this)
    val entries = IntArray(flow.instructions.size)
    flow.normal.forEach { next -> next.forEach { entries[it]++ } }
    var start = index
    while (start > 0 && flow.normal[start - 1] == listOf(start) && entries[start] == 1) start--
    return start
}

private fun Method.argumentAt(index: Int, callIndex: Int, argument: Int): Int {
    if (index < straightRunStart(callIndex)) {
        throw PatchException("$PATCH: jumps between $index and $callIndex")
    }
    val instructions = implementation!!.instructions.toList()
    val write = (callIndex - 1 downTo index).firstOrNull { argument in writtenRegisters(instructions[it]) }
        ?: return argument
    val move = instructions[write]
    if (move.opcode != Opcode.MOVE_OBJECT && move.opcode != Opcode.MOVE_OBJECT_FROM16 && move.opcode != Opcode.MOVE_OBJECT_16) {
        throw PatchException("$PATCH: non-move write to v$argument at $write")
    }
    return argumentAt(index, write, (move as TwoRegisterInstruction).registerB)
}

private fun Method.requireParkedAt(what: String, register: Int, parkedAt: Int, index: Int) {
    val flow = ControlFlow.of(this)
    val writes = flow.instructions.indices.filter { it != parkedAt && register in writtenRegisters(flow.instructions[it]) }
    val reached = BitSet()
    val pending = ArrayDeque<Int>()
    fun visit(next: List<Int>) = next.forEach { if (!reached[it]) { reached.set(it); pending += it } }
    visit(listOf(0))
    writes.forEach { visit(flow.normal[it]) }
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at != parkedAt) visit(flow.normal[at])
        visit(flow.exceptional[at])
    }
    if (reached[index]) throw PatchException("$what: v$register overwritten before $index")
}

private fun Method.playerHeldAt(what: String, parameter: Int, copies: List<Pair<Int, Int>>, index: Int): Int {
    val refusal = try {
        requireParameterIntact(what, parameter, listOf(index))
        return parameterRegisterNumber(parameter)
    } catch (exception: PatchException) {
        exception
    }
    return copies.firstOrNull { (copiedAt, copy) ->
        try {
            requireParameterIntact(what, parameter, listOf(copiedAt))
            requireParkedAt(what, copy, copiedAt, index)
            true
        } catch (_: PatchException) {
            false
        }
    }?.second ?: throw refusal
}

private fun Method.localRegisterCount(): Int {
    val impl = implementation ?: throw PatchException("$definingClass->$name has no body")
    val self = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return impl.registerCount - self - parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
}

private fun Method.parameterRegisterNumber(index: Int): Int {
    val words = parameterTypes.take(index).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return localRegisterCount() + words
}

private fun Method.requireParameterIntact(what: String, parameterIndex: Int, readAt: Collection<Int>) {
    val reg = parameterRegisterNumber(parameterIndex)
    val width = if (parameterTypes[parameterIndex].toString() == "J" || parameterTypes[parameterIndex].toString() == "D") 2 else 1
    val regs = if (width == 2) setOf(reg, reg + 1) else setOf(reg)
    val flow = ControlFlow.of(this)
    val writes = flow.instructions.indices.filter { idx ->
        val insn = flow.instructions[idx]
        val dest = (insn as? OneRegisterInstruction)?.registerA
        insn.opcode.setsRegister() && dest != null &&
            (dest in regs || (insn.opcode.setsWideRegister() && dest + 1 in regs))
    }
    val reached = BitSet()
    val pending = ArrayDeque<Int>()
    fun visit(next: List<Int>) = next.forEach { if (!reached[it]) { reached.set(it); pending += it } }
    writes.forEach { visit(flow.normal[it]) }
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        visit(flow.normal[at])
        visit(flow.exceptional[at])
    }
    if (readAt.any { reached[it] }) throw PatchException("$what: param $parameterIndex overwritten")
}

private fun Method.liveAcrossInjection(index: Int): Set<Int> {
    val liveness = RegisterLiveness.of(this)
    val live = liveness.liveInto(index).toMutableSet()
    if (index > 0) ControlFlow.of(this).exceptional[index - 1].forEach { live += liveness.liveInto(it) }
    return live
}

private fun MutableMethod.addInstructionsAtControlFlowLabel(
    insertIndex: Int,
    instructions: String,
    vararg externalLabels: ExternalLabel,
) {
    val original = getInstruction(insertIndex)
    addInstruction(insertIndex + 1, original)
    val names = Regex(""":(\w+)""").findAll(instructions).map { it.groupValues[1] }.toSet()
    val labels = externalLabels.map { label ->
        names.firstOrNull { label == ExternalLabel(it, original) }?.let { ExternalLabel(it, insertIndex + 1) } ?: label
    }
    addInstructionsWithLabels(insertIndex + 1, instructions, *labels.toTypedArray())
    removeInstruction(insertIndex)
}

private fun literalWrite(instruction: Instruction, literal: Int): Int? =
    if (instruction.opcode in NARROW_CONSTANTS && (instruction as NarrowLiteralInstruction).narrowLiteral == literal) {
        (instruction as OneRegisterInstruction).registerA
    } else {
        null
    }

private fun writtenRegisters(instruction: Instruction): Set<Int> {
    val destination = (instruction as? OneRegisterInstruction)?.registerA
    if (destination == null || !instruction.opcode.setsRegister()) return emptySet()
    return if (instruction.opcode.setsWideRegister()) setOf(destination, destination + 1) else setOf(destination)
}

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldReference() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.stringReference() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
