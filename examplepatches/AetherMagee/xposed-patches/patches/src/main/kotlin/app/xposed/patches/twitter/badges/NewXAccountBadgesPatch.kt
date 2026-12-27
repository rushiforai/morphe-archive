package app.xposed.patches.twitter.badges

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.smali.toInstructions
import app.xposed.patches.twitter.Constants.COMPATIBILITY_NEW_X
import app.xposed.patches.twitter.Constants.EXTENSION_PATH
import app.xposed.patches.twitter.Constants.HOOKS_CLASS
import app.xposed.patches.twitter.Constants.NEWX_COMPOSE_CLASS
import app.xposed.patches.twitter.Constants.NEWX_HOOKS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val ANDROID_CANVAS = "Landroid/graphics/Canvas;"

private fun String.toJavaClassName() = substring(1, length - 1).replace('/', '.')

private fun returnString(value: String) =
    """
    const-string v0, "$value"
    return-object v0
    """

private val Method.instructionList: List<Instruction>
    get() = implementation?.instructions?.toList().orEmpty()

/**
 * Resolves the field printed for [label] inside a Kotlin data-class `toString()`.
 * Tracks register origins through both plain `StringBuilder.append(...)` sequences and
 * R8-outlined helpers (e.g. `helper("a=", this.a, ", b=", this.b, ...)` where R8 hoists
 * `const-string` loads ahead of `iget` instructions).
 */
private fun Method.fieldForToStringLabel(label: String, opcode: Opcode): FieldReference {
    val regString = HashMap<Int, String>()
    val regField = HashMap<Int, Pair<Opcode, FieldReference>>()
    var awaitingNextInvoke = false

    for (insn in instructionList) {
        when (insn.opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                val r = (insn as OneRegisterInstruction).registerA
                regString[r] = ((insn as ReferenceInstruction).reference as StringReference).string
                regField.remove(r)
            }
            Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT,
            Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
            -> {
                val r = (insn as TwoRegisterInstruction).registerA
                regField[r] = insn.opcode to (insn as ReferenceInstruction).reference as FieldReference
                regString.remove(r)
            }
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
            -> {
                val dst = (insn as TwoRegisterInstruction).registerA
                val src = insn.registerB
                regString[src]?.let { regString[dst] = it } ?: regString.remove(dst)
                regField[src]?.let { regField[dst] = it } ?: regField.remove(dst)
            }
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
            Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE,
            Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE,
            Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
            -> {
                val regs = insn.registersUsed
                if (awaitingNextInvoke) {
                    val found = regs.firstNotNullOfOrNull { r ->
                        regField[r]?.takeIf { it.first == opcode }?.second
                    }
                    if (found != null) return found
                }
                val labelPos = regs.indexOfFirst { regString[it] == label }
                if (labelPos >= 0) {
                    val inSameCall = regs.drop(labelPos + 1).firstNotNullOfOrNull { r ->
                        regField[r]?.takeIf { it.first == opcode }?.second
                    }
                    if (inSameCall != null) return inSameCall
                    awaitingNextInvoke = true
                }
            }
            else -> {
                if (insn is OneRegisterInstruction && insn.opcode.setsRegister()) {
                    regString.remove(insn.registerA)
                    regField.remove(insn.registerA)
                }
            }
        }
    }
    throw PatchException("No $opcode for \"$label\" in $definingClass->$name")
}

private fun <T> requireOne(label: String, candidates: List<T>): T = when (candidates.size) {
    1 -> candidates.single()
    0 -> throw PatchException("Failed to resolve $label (0 matches)")
    else -> throw PatchException("Ambiguous $label (${candidates.size} matches): ${candidates.take(5)}")
}

private fun MutableClass.replaceBridge(name: String, localRegisters: Int, smali: String) {
    val old = requireOne("bridge $type->$name", methods.filter { it.name == name })
    val totalRegisters = localRegisters + old.numberOfParameterRegisters
    val fresh = MutableMethod(
        ImmutableMethod(
            old.definingClass,
            old.name,
            old.parameters,
            old.returnType,
            old.accessFlags,
            old.annotations,
            old.hiddenApiRestrictions,
            MutableMethodImplementation(totalRegisters),
        ),
    )
    fresh.addInstructions(smali.toInstructions(fresh))
    methods.remove(old)
    methods.add(fresh)
}

/** Finds all classes matching [predicate] across all dexes. */
private fun BytecodePatchContext.findClasses(predicate: (ClassDef) -> Boolean): List<ClassDef> {
    val matches = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (predicate(classDef)) matches.add(classDef)
    }
    return matches
}

/** Finds a method on [type] or any of its super-interfaces. */
private fun BytecodePatchContext.findInterfaceMethod(
    type: String,
    predicate: (Method) -> Boolean,
): Pair<String, Method> {
    val visited = HashSet<String>()
    val queue = ArrayDeque<String>()
    queue.add(type)
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        if (!visited.add(current)) continue
        val cls = classDefByOrNull(current) ?: continue
        cls.methods.firstOrNull(predicate)?.let { return current to it }
        cls.superclass?.let(queue::add)
        cls.interfaces.forEach(queue::add)
    }
    throw PatchException("Could not find interface method on $type")
}

private fun Method.hasString(value: String): Boolean = instructionList.any {
    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
        ((it as ReferenceInstruction).reference as StringReference).string == value
}

@Suppress("unused")
val newXAccountBadgesPatch = bytecodePatch(
    name = "NewX: Account location badges",
    description = "Shows X-Posed style country badges next to names and highlights or hides posts " +
        "from chosen countries in NewX, without reporting passive engagement with them. " +
        "Data comes from the X-Posed community cache, falling back to X's \"About this account\". " +
        "Tap a badge for account details and settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NEW_X)

    extendWith(EXTENSION_PATH)

    execute {
        // 1. App startup & Activity lifecycle tracking (runs after super.onCreate, avoiding Piko's index-0 hook).
        NewXApplicationOnCreateFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIndex < 0) throw PatchException("No return-void in XApplication.onCreate")
            addInstructions(
                returnIndex,
                "invoke-static/range { p0 .. p0 }, $NEWX_HOOKS_CLASS->onAppCreate(Landroid/app/Application;)V",
            )
        }

        // 2. GraphQL client capture + AboutProfile repository & metadata fields for X fallback.
        AboutRepositoryClassExtensionFingerprint.method.addInstructions(
            0,
            returnString(AboutProfileRepositoryFingerprint.originalClassDef.type.toJavaClassName()),
        )
        NewXGraphqlApiConstructorFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIndex < 0) throw PatchException("No return-void in GraphqlApiImpl.<init>")
            addInstructions(
                returnIndex,
                "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->onGraphqlApi(Ljava/lang/Object;)V",
            )
        }
        val aboutMeta = NewXProfileAboutMetadataToStringFingerprint
        val basedInCountryField = aboutMeta.originalMethod.fieldForToStringLabel("ProfileAboutMetadata(basedInCountry=", Opcode.IGET_OBJECT)
        val appSourceField = aboutMeta.originalMethod.fieldForToStringLabel(", appSource=", Opcode.IGET_OBJECT)
        val affiliateDataField = aboutMeta.originalMethod.fieldForToStringLabel(", affiliateData=", Opcode.IGET_OBJECT)
        val accurateField = aboutMeta.originalMethod.fieldForToStringLabel(", isLocationAccurate=", Opcode.IGET_BOOLEAN)
        val affiliateUsernameField = NewXAffiliateDataToStringFingerprint.originalMethod
            .fieldForToStringLabel(", username=", Opcode.IGET_OBJECT)
        AboutFieldsExtensionFingerprint.method.addInstructions(
            0,
            returnString(
                listOf(
                    aboutMeta.originalClassDef.type.toJavaClassName(),
                    basedInCountryField.name,
                    appSourceField.name,
                    affiliateDataField.name,
                    accurateField.name,
                    affiliateUsernameField.name,
                ).joinToString("|"),
            ),
        )

        // 3. Passive engagement suppression & posts-seen stats (unobfuscated Thrift models).
        ScribeFieldsExtensionFingerprint.method.addInstructions(
            0,
            returnString(
                listOf(
                    "com.x.thrift.clientapp.gen.LogEvent",
                    "event_name",
                    "items",
                    "com.x.thrift.clientapp.gen.Item",
                    "tweet_details",
                    "author_id",
                    "id",
                    "item_type",
                ).joinToString("|"),
            ),
        )
        NewXUserEventReporterFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                move-object/from16 v0, p1
                invoke-static { v0 }, $HOOKS_CLASS->shouldDropEvent(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :keep
                return-void
                """,
                ExternalLabel("keep", getInstruction(0)),
            )
        }

        // 4. Resolve NewX model & Compose targets and populate NewXCompose bridge bodies.
        val affiliateBadgeClass = NewXAffiliateBadgeToStringFingerprint.originalClassDef
        val affiliateBadgeType = affiliateBadgeClass.type
        val affiliateBadgeUrlField = NewXAffiliateBadgeToStringFingerprint.originalMethod
            .fieldForToStringLabel(", badgeImageUrl=", Opcode.IGET_OBJECT)
        val clickUrlType = NewXAffiliateBadgeToStringFingerprint.originalMethod
            .fieldForToStringLabel(", onClickOpenUrl=", Opcode.IGET_OBJECT).type
        // 12.53 moves the nullable click URL first and adds a dark image URL.
        // Use the same sentinel for both themes.
        val (badgeCtorParams, badgeCtorArgs) = requireOne(
            "Affiliate badge constructor",
            affiliateBadgeClass.methods.filter { it.name == "<init>" }.mapNotNull { ctor ->
                val params = ctor.parameterTypes.joinToString("")
                when (params) {
                    "$STRING$STRING$clickUrlType" -> params to "p0, p1, v1"
                    "$clickUrlType$STRING$STRING$STRING" -> params to "v1, p0, p1, p1"
                    else -> null
                }
            },
        )

        val timelinePostStateType = NewXFocalPostStateToStringFingerprint.originalMethod
            .fieldForToStringLabel("FocalPostState(timelinePostState=", Opcode.IGET_OBJECT).type
        val availablePostClass = NewXAvailablePostToStringFingerprint.originalClassDef
        val availablePostType = availablePostClass.type
        val postEntryIdField = NewXAvailablePostToStringFingerprint.originalMethod
            .fieldForToStringLabel("AvailablePost(entryId=", Opcode.IGET_OBJECT)
        val postAuthorField = NewXAvailablePostToStringFingerprint.originalMethod
            .fieldForToStringLabel(", author=", Opcode.IGET_OBJECT)
        val quotedPostField = NewXAvailablePostToStringFingerprint.originalMethod
            .fieldForToStringLabel(", quotePostState=", Opcode.IGET_OBJECT)

        val (userIdOwner, userGetIdMethod) = findInterfaceMethod(postAuthorField.type) { m ->
            m.name == "getId" && m.parameterTypes.isEmpty()
        }
        val userIdClass = classDefBy(userGetIdMethod.returnType)
        val userIdLongField = requireOne(
            "UserIdentifier long field in ${userIdClass.type}",
            userIdClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "J" },
        )
        val (usernameOwner, userFormattedHandleMethod) = findInterfaceMethod(postAuthorField.type) { m ->
            m.parameterTypes.isEmpty() && m.returnType == STRING && m.hasString("@")
        }

        val unitClass = classDefBy("Lkotlin/Unit;")
        val unitField = requireOne(
            "kotlin.Unit singleton field",
            unitClass.fields.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lkotlin/Unit;" },
        )

        val intStateClass = NewXMutableIntStateToStringFingerprint.originalClassDef
        val intStateGetter = requireOne(
            "MutableIntState int getter",
            intStateClass.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "I" &&
                    m.name != "describeContents" &&
                    m.name != "hashCode"
            },
        )
        val intStateSetter = requireOne(
            "MutableIntState int setter",
            intStateClass.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "<init>" &&
                    m.parameterTypes.map { it.toString() } == listOf("I") &&
                    m.returnType == "V"
            },
        )

        val modifierCompanionClass = NewXModifierCompanionToStringFingerprint.originalClassDef
        val modifierCompanionField = requireOne(
            "Modifier.Companion static field",
            modifierCompanionClass.fields.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.type == modifierCompanionClass.type
            },
        )

        val drawContentMethod = NewXDrawContentFingerprint.originalMethod
        val drawScopeClass = NewXDrawContentFingerprint.originalClassDef
        val canvasDrawScopeField = requireOne(
            "LayoutNodeDrawScope CanvasDrawScope field",
            drawScopeClass.fields.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.type.startsWith("Landroidx/compose/ui/graphics/drawscope/")
            },
        )
        val drawParamsClass = NewXDrawParamsToStringFingerprint.originalClassDef
        val drawParamsCanvasField = requireOne(
            "DrawParams canvas field",
            drawParamsClass.fields.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.type.startsWith("Landroidx/compose/ui/graphics/")
            },
        )
        val drawParamsSizeField = requireOne(
            "DrawParams size field",
            drawParamsClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "J" },
        )
        val canvasDrawScopeClass = classDefBy(canvasDrawScopeField.type)
        val drawParamsField = requireOne(
            "CanvasDrawScope DrawParams field",
            canvasDrawScopeClass.fields.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == drawParamsClass.type
            },
        )
        val androidCanvasClass = requireOne(
            "AndroidCanvas implementation",
            findClasses { c ->
                c.type.startsWith("Landroidx/compose/ui/graphics/") &&
                    drawParamsCanvasField.type in c.interfaces &&
                    c.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == ANDROID_CANVAS }
            },
        )
        val androidCanvasField = requireOne(
            "AndroidCanvas internalCanvas field",
            androidCanvasClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == ANDROID_CANVAS },
        )

        // Distinguish Modifier.drawWithContent from Modifier.drawBehind: its node does not call drawContent().
        val drawWithContentMethod = resolveDrawWithContent(drawScopeClass.type, drawContentMethod)
        val modifierSizeMethod = NewXModifierSizeFingerprint.originalMethod
        val modifierFillMaxWidthMethod = requireOne(
            "Modifier.fillMaxWidth(Float)",
            classDefBy(modifierSizeMethod.definingClass).methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == MODIFIER &&
                    m.parameterTypes.map { it.toString() } == listOf(MODIFIER, "F") &&
                    m.instructionList.any { insn ->
                        insn.opcode == Opcode.SGET_OBJECT &&
                            insn.getReference<FieldReference>()?.name == "Horizontal"
                    }
            },
        )
        val modifierClickableMethod = NewXModifierClickableFingerprint.originalMethod
        val boxMethod = NewXBoxFingerprint.originalMethod

        val smallPersistentVectorClass = NewXSmallPersistentVectorFingerprint.originalClassDef
        val smallPersistentVectorEmptyField = requireOne(
            "SmallPersistentVector EMPTY field",
            smallPersistentVectorClass.fields.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.type == smallPersistentVectorClass.type
            },
        )
        val smallPersistentVectorAddAll = requireOne(
            "SmallPersistentVector addAll(Collection) method",
            smallPersistentVectorClass.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.map { it.toString() } == listOf("Ljava/util/Collection;")
            },
        )

        val composeBridge = mutableClassDefBy(NEWX_COMPOSE_CLASS)
        composeBridge.replaceBridge(
            "unit",
            localRegisters = 1,
            smali = """
                sget-object v0, Lkotlin/Unit;->${unitField.name}:Lkotlin/Unit;
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "newIntState",
            localRegisters = 2,
            smali = """
                new-instance v0, ${intStateClass.type}
                const/4 v1, 0x0
                invoke-direct { v0, v1 }, ${intStateClass.type}-><init>(I)V
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "readIntState",
            localRegisters = 1,
            smali = """
                check-cast p0, ${intStateClass.type}
                invoke-virtual { p0 }, ${intStateClass.type}->${intStateGetter.name}()I
                move-result v0
                return v0
            """,
        )
        composeBridge.replaceBridge(
            "writeIntState",
            localRegisters = 0,
            smali = """
                check-cast p0, ${intStateClass.type}
                invoke-virtual { p0, p1 }, ${intStateClass.type}->${intStateSetter.name}(I)V
                return-void
            """,
        )
        composeBridge.replaceBridge(
            "modifierCompanion",
            localRegisters = 1,
            smali = """
                sget-object v0, ${modifierCompanionClass.type}->${modifierCompanionField.name}:${modifierCompanionClass.type}
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "modifierSize",
            localRegisters = 1,
            smali = """
                check-cast p0, $MODIFIER
                invoke-static { p0, p1, p2 }, ${modifierSizeMethod.definingClass}->${modifierSizeMethod.name}($MODIFIER${"FF"})$MODIFIER
                move-result-object v0
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "modifierFillMaxWidth",
            localRegisters = 1,
            smali = """
                check-cast p0, $MODIFIER
                const/high16 v0, 0x3f800000
                invoke-static { p0, v0 }, ${modifierFillMaxWidthMethod.definingClass}->${modifierFillMaxWidthMethod.name}($MODIFIER${"F"})$MODIFIER
                move-result-object v0
                return-object v0
            """,
        )
        val clickableParams = modifierClickableMethod.parameterTypes.joinToString("")
        composeBridge.replaceBridge(
            "modifierClickable",
            localRegisters = 7,
            smali = """
                check-cast p0, $MODIFIER
                move-object v0, p0
                const/4 v1, 0x1
                move-object v2, p1
                const/4 v3, 0x0
                const/4 v4, 0x0
                move-object v5, p2
                const/16 v6, 0xd
                invoke-static/range { v0 .. v6 }, ${modifierClickableMethod.definingClass}->${modifierClickableMethod.name}($clickableParams)$MODIFIER
                move-result-object v0
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "modifierDrawWithContent",
            localRegisters = 1,
            smali = """
                check-cast p0, $MODIFIER
                invoke-static { p0, p1 }, ${drawWithContentMethod.definingClass}->${drawWithContentMethod.name}($MODIFIER$FUNCTION1)$MODIFIER
                move-result-object v0
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "drawContent",
            localRegisters = 0,
            smali = """
                check-cast p0, ${drawScopeClass.type}
                invoke-virtual { p0 }, ${drawScopeClass.type}->${drawContentMethod.name}()V
                return-void
            """,
        )
        composeBridge.replaceBridge(
            "nativeCanvas",
            localRegisters = 1,
            smali = """
                check-cast p0, ${drawScopeClass.type}
                iget-object v0, p0, ${drawScopeClass.type}->${canvasDrawScopeField.name}:${canvasDrawScopeField.type}
                iget-object v0, v0, ${canvasDrawScopeClass.type}->${drawParamsField.name}:${drawParamsField.type}
                iget-object v0, v0, ${drawParamsClass.type}->${drawParamsCanvasField.name}:${drawParamsCanvasField.type}
                check-cast v0, ${androidCanvasClass.type}
                iget-object v0, v0, ${androidCanvasClass.type}->${androidCanvasField.name}:$ANDROID_CANVAS
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "drawSize",
            localRegisters = 2,
            smali = """
                check-cast p0, ${drawScopeClass.type}
                iget-object v0, p0, ${drawScopeClass.type}->${canvasDrawScopeField.name}:${canvasDrawScopeField.type}
                iget-object v0, v0, ${canvasDrawScopeClass.type}->${drawParamsField.name}:${drawParamsField.type}
                iget-wide v0, v0, ${drawParamsClass.type}->${drawParamsSizeField.name}:J
                return-wide v0
            """,
        )
        composeBridge.replaceBridge(
            "emitBox",
            localRegisters = 1,
            smali = """
                check-cast p0, $MODIFIER
                check-cast p1, $COMPOSER
                const/4 v0, 0x0
                invoke-static { p0, p1, v0 }, ${boxMethod.definingClass}->${boxMethod.name}($MODIFIER${COMPOSER}I)V
                return-void
            """,
        )
        composeBridge.replaceBridge(
            "toPersistentList",
            localRegisters = 1,
            smali = """
                sget-object v0, ${smallPersistentVectorClass.type}->${smallPersistentVectorEmptyField.name}:${smallPersistentVectorClass.type}
                invoke-virtual { v0, p0 }, ${smallPersistentVectorClass.type}->${smallPersistentVectorAddAll.name}(Ljava/util/Collection;)${smallPersistentVectorAddAll.returnType}
                move-result-object v0
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "newImageBadge",
            localRegisters = 2,
            smali = """
                new-instance v0, $affiliateBadgeType
                const/4 v1, 0x0
                invoke-direct { v0, $badgeCtorArgs }, $affiliateBadgeType-><init>($badgeCtorParams)V
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "imageBadgeUrl",
            localRegisters = 1,
            smali = """
                instance-of v0, p0, $affiliateBadgeType
                if-eqz v0, :not_image
                check-cast p0, $affiliateBadgeType
                iget-object v0, p0, $affiliateBadgeType->${affiliateBadgeUrlField.name}:$STRING
                return-object v0
                :not_image
                const/4 v0, 0x0
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "postAuthorUserId",
            localRegisters = 2,
            smali = """
                instance-of v0, p0, $availablePostType
                if-eqz v0, :none
                check-cast p0, $availablePostType
                iget-object v0, p0, $availablePostType->${postAuthorField.name}:${postAuthorField.type}
                if-eqz v0, :none
                invoke-interface { v0 }, $userIdOwner->${userGetIdMethod.name}()${userGetIdMethod.returnType}
                move-result-object v0
                if-eqz v0, :none
                iget-wide v0, v0, ${userIdClass.type}->${userIdLongField.name}:J
                return-wide v0
                :none
                const-wide/16 v0, 0x0
                return-wide v0
            """,
        )
        composeBridge.replaceBridge(
            "postAuthorHandle",
            localRegisters = 1,
            smali = """
                instance-of v0, p0, $availablePostType
                if-eqz v0, :none
                check-cast p0, $availablePostType
                iget-object v0, p0, $availablePostType->${postAuthorField.name}:${postAuthorField.type}
                if-eqz v0, :none
                invoke-interface { v0 }, $usernameOwner->${userFormattedHandleMethod.name}()$STRING
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "postEntryId",
            localRegisters = 1,
            smali = """
                instance-of v0, p0, $availablePostType
                if-eqz v0, :none
                check-cast p0, $availablePostType
                iget-object v0, p0, $availablePostType->${postEntryIdField.name}:${postEntryIdField.type}
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        composeBridge.replaceBridge(
            "quotedPost",
            localRegisters = 1,
            smali = """
                instance-of v0, p0, $availablePostType
                if-eqz v0, :none
                check-cast p0, $availablePostType
                iget-object v0, p0, $availablePostType->${quotedPostField.name}:${quotedPostField.type}
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // 5. Inject sentinel badges into single-line and two-line user headers.
        // Unconditionally clear param 2's $changed bits (0x180) so Compose always checks the
        // potentially replaced PersistentList against the slot table consistently on every frame.
        NewXUserHeaderSingleLineFingerprint.method.apply {
            val badgesType = parameterTypes[2].toString()
            val changedParam = numberOfParameterRegisters - 3
            val defaultMaskParam = numberOfParameterRegisters - 1
            addInstructionsWithLabels(
                0,
                """
                move/from16 v0, p$changedParam
                and-int/lit16 v0, v0, -0x181
                move/16 p$changedParam, v0
                move-object/from16 v0, p2
                move-object/from16 v1, p3
                move/from16 v2, p$defaultMaskParam
                invoke-static { v0, v1, v2 }, $NEWX_HOOKS_CLASS->withBadgesSingleLine(Ljava/lang/Object;Ljava/lang/String;I)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :unchanged
                check-cast v0, $badgesType
                move-object/16 p2, v0
                and-int/lit8 v2, v2, -0x5
                move/16 p$defaultMaskParam, v2
                """,
                ExternalLabel("unchanged", getInstruction(0)),
            )
        }

        // Index-0 badges rewrite preserves Piko DynamicColorPatch's Text(...) tint hooks in the same method.
        NewXUserHeaderTwoLineFingerprint.method.apply {
            val badgesType = parameterTypes[2].toString()
            val changedParam = numberOfParameterRegisters - 3
            addInstructionsWithLabels(
                0,
                """
                move/from16 v0, p$changedParam
                and-int/lit16 v0, v0, -0x181
                move/16 p$changedParam, v0
                move-object/from16 v0, p2
                move-object/from16 v1, p1
                invoke-static { v0, v1 }, $NEWX_HOOKS_CLASS->withBadges(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :unchanged
                check-cast v0, $badgesType
                move-object/16 p2, v0
                """,
                ExternalLabel("unchanged", getInstruction(0)),
            )
        }

        // 6. Render our vector BadgeDrawable inside ImageBadgeRenderer when it sees our sentinel URL.
        patchImageBadgeRenderer(affiliateBadgeType)

        // 7. Highlight & hide timeline posts (including divider & autoplay) at TimelinePostState.Content.
        val timelinePostClass = mutableClassDefBy(timelinePostStateType)
        val timelineContentMethod = requireOne(
            "TimelinePostState Content method in $timelinePostStateType",
            timelinePostClass.methods.filter { m ->
                val params = m.parameterTypes.map { it.toString() }
                m.implementation != null &&
                    m.returnType == "V" &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    params.size in 6..7 &&
                    params[1] == "Z" &&
                    params[3] == MODIFIER &&
                    // 12.53 adds a boolean after the modifier, which stays at p4.
                    (params.size == 6 || params[4] == "Z") &&
                    params.takeLast(2) == listOf(COMPOSER, "I")
            },
        )
        timelineContentMethod.apply {
            val changedParam = numberOfParameterRegisters - 1
            addInstructions(
                0,
                """
                move/from16 v0, p$changedParam
                and-int/lit16 v0, v0, -0xc01
                move/16 p$changedParam, v0
                move-object/from16 v0, p0
                move-object/from16 v1, p4
                invoke-static { v0, v1 }, $NEWX_HOOKS_CLASS->onTimelinePost(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-nez v0, :show
                return-void
                :show
                check-cast v0, $MODIFIER
                move-object/16 p4, v0
                """,
            )
        }

        // 8. Highlight & hide quoted posts independently of their outer post.
        patchQuotePostWrapper(timelinePostStateType)
    }
}

private fun BytecodePatchContext.resolveDrawWithContent(
    drawScopeType: String,
    drawContentMethod: Method,
): Method {
    val candidates = mutableListOf<Method>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Landroidx/compose/ui/draw/")) return@classDefForEach
        for (method in cls.methods) {
            if (!AccessFlags.STATIC.isSet(method.accessFlags)) continue
            if (method.returnType != MODIFIER) continue
            if (method.parameterTypes.map { it.toString() } != listOf(MODIFIER, FUNCTION1)) continue
            val elemTypes = method.instructionList
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { it.getReference<TypeReference>()?.type }
            if (elemTypes.size != 1) continue
            val elemClass = classDefByOrNull(elemTypes.single()) ?: continue
            // Element.create() instantiates the draw Modifier.Node.
            val nodeTypes = elemClass.methods
                .flatMap { it.instructionList }
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { it.getReference<TypeReference>()?.type }
                .distinct()
            val isDrawWithContentNode = nodeTypes.any { nodeType ->
                val nodeClass = classDefByOrNull(nodeType) ?: return@any false
                val instanceFields = nodeClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
                if (instanceFields.size != 1 || instanceFields.single().type != FUNCTION1) return@any false
                val drawMethod = nodeClass.methods.singleOrNull { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.returnType == "V" &&
                        m.parameterTypes.map { it.toString() } == listOf(drawScopeType)
                } ?: return@any false
                val invokesFunction1 = drawMethod.instructionList.any { insn ->
                    val ref = insn.getReference<MethodReference>()
                    ref != null && ref.definingClass == FUNCTION1 && ref.name == "invoke"
                }
                val callsDrawContent = drawMethod.instructionList.any { insn ->
                    val ref = insn.getReference<MethodReference>()
                    ref != null && ref.definingClass == drawScopeType && ref.name == drawContentMethod.name
                }
                invokesFunction1 && !callsDrawContent
            }
            if (isDrawWithContentNode) candidates.add(method)
        }
    }
    return requireOne("Modifier.drawWithContent", candidates)
}

private fun BytecodePatchContext.patchImageBadgeRenderer(affiliateBadgeType: String) {
    val rendererTarget = requireOne(
        "ImageBadgeRenderer composable",
        findClasses { it.type.startsWith("Lcom/x/ui/common/user/") }.flatMap { cls ->
            cls.methods.filter { m ->
                val params = m.parameterTypes.map { it.toString() }
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    params.size == 6 &&
                    params[0] == affiliateBadgeType &&
                    params[1].startsWith("Landroidx/compose/ui/graphics/") &&
                    params[2] == MODIFIER &&
                    params[3] == "F" &&
                    params[4] == COMPOSER &&
                    params[5] == "I" &&
                    m.instructionList.any { insn ->
                        insn.getReference<MethodReference>()?.definingClass?.startsWith("Lcoil3/compose/") == true
                    }
            }
        },
    )

    val owner = mutableClassDefBy(rendererTarget.definingClass)
    val mutableOrig = owner.methods.single {
        it.name == rendererTarget.name &&
            it.parameterTypes.map { p -> p.toString() } == rendererTarget.parameterTypes.map { p -> p.toString() }
    }
    val oldRegisterCount = mutableOrig.implementation!!.registerCount
    val oldParamBase = oldRegisterCount - mutableOrig.numberOfParameterRegisters
    val (method, _) = mutableOrig.addFreeRegisters(3)
    val scratch = oldRegisterCount

    // Locate ComposerImpl.startRestartGroup(I) -> Composer, skip check (IZ)Z -> IF_EQZ, and final endRestartGroup().
    val insns = method.instructions.toList()
    val startRestartIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_VIRTUAL &&
            insn.getReference<MethodReference>()?.let { ref ->
                ref.definingClass.startsWith("Landroidx/compose/runtime/") &&
                    ref.parameterTypes.map { it.toString() } == listOf("I") &&
                    (ref.returnType == COMPOSER || ref.returnType == ref.definingClass)
            } == true
    }
    if (startRestartIdx < 0) throw PatchException("No startRestartGroup in ImageBadgeRenderer")
    val composerImplType = insns[startRestartIdx].getReference<MethodReference>()!!.definingClass
    val composerImplReg = insns[startRestartIdx].registersUsed.first()

    val shouldExecuteIdx = (startRestartIdx + 1 until insns.size).firstOrNull { idx ->
        insns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
            insns[idx].getReference<MethodReference>()?.let { ref ->
                ref.definingClass == composerImplType &&
                    ref.parameterTypes.map { it.toString() } == listOf("I", "Z") &&
                    ref.returnType == "Z"
            } == true
    } ?: throw PatchException("No shouldExecute check in ImageBadgeRenderer")

    val ifEqzIdx = (shouldExecuteIdx + 1 until minOf(shouldExecuteIdx + 5, insns.size))
        .firstOrNull { insns[it].opcode == Opcode.IF_EQZ }
        ?: throw PatchException("No if-eqz after shouldExecute in ImageBadgeRenderer")
    val insertIdx = ifEqzIdx + 1

    val endRestartIdx = insns.indexOfLast { insn ->
        insn.opcode == Opcode.INVOKE_VIRTUAL &&
            insn.getReference<MethodReference>()?.let { ref ->
                ref.definingClass == composerImplType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType.startsWith("Landroidx/compose/runtime/") &&
                    ref.returnType != COMPOSER
            } == true
    }
    if (endRestartIdx < 0) throw PatchException("No endRestartGroup in ImageBadgeRenderer")
    val endComposerReg = insns[endRestartIdx].registersUsed.first()

    method.addInstructionsWithLabels(
        insertIdx,
        """
        move-object/16 v$scratch, v$oldParamBase
        move/16 v${scratch + 1}, v${oldParamBase + 3}
        move-object/16 v${scratch + 2}, v$composerImplReg
        invoke-static/range { v$scratch .. v${scratch + 2} }, $NEWX_HOOKS_CLASS->renderBadge(Ljava/lang/Object;FLjava/lang/Object;)Z
        move-result v$scratch
        if-eqz v$scratch, :normal
        move-object/16 v$endComposerReg, v$composerImplReg
        goto/16 :end_restart
        """,
        ExternalLabel("normal", method.getInstruction(insertIdx)),
        ExternalLabel("end_restart", method.getInstruction(endRestartIdx)),
    )
}

private fun BytecodePatchContext.patchQuotePostWrapper(timelinePostStateType: String) {
    val innerParams = listOf(timelinePostStateType, "Z", MODIFIER, COMPOSER, "I")
    val wrapperTarget = requireOne(
        "QuotePost wrapper composable",
        findClasses { it.type.startsWith("Lcom/x/") }.flatMap { cls ->
            cls.methods.filter { m ->
                val params = m.parameterTypes.map { it.toString() }
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") return@filter false
                if (params.size !in 5..6 || params.take(5) != innerParams) return@filter false
                if (params.size == 6 && params[5] != "I") return@filter false
                val body = m.instructionList
                val readsLingerLocal = body.any { insn ->
                    insn.opcode == Opcode.SGET_OBJECT &&
                        insn.getReference<FieldReference>()?.definingClass?.startsWith("Lcom/x/urt/linger/") == true
                }
                val innerCallCount = body.count { insn ->
                    (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        insn.getReference<MethodReference>()?.let { ref ->
                            ref.definingClass == cls.type &&
                                ref.name != m.name &&
                                ref.returnType == "V" &&
                                ref.parameterTypes.map { it.toString() } == innerParams
                        } == true
                }
                readsLingerLocal && innerCallCount == 2
            }
        },
    )

    val owner = mutableClassDefBy(wrapperTarget.definingClass)
    val mutableOrig = owner.methods.single {
        it.name == wrapperTarget.name &&
            it.parameterTypes.map { p -> p.toString() } == wrapperTarget.parameterTypes.map { p -> p.toString() }
    }
    val oldRegisterCount = mutableOrig.implementation!!.registerCount
    val (method, _) = mutableOrig.addFreeRegisters(5)
    val scratch = oldRegisterCount

    val callIndices = method.instructions.mapIndexedNotNull { idx, insn ->
        val ref = insn.getReference<MethodReference>() ?: return@mapIndexedNotNull null
        val isInner = (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            ref.definingClass == owner.type &&
            ref.name != method.name &&
            ref.returnType == "V" &&
            ref.parameterTypes.map { it.toString() } == innerParams
        idx.takeIf { isInner }
    }
    if (callIndices.size != 2) throw PatchException("Expected 2 inner quote calls, found ${callIndices.size}")

    for (callIdx in callIndices.asReversed()) {
        val callInsn = method.getInstruction(callIdx)
        val innerRef = callInsn.getReference<MethodReference>()!!
        val regs = callInsn.registersUsed
        if (regs.size != 5) throw PatchException("Unexpected register count ${regs.size} at quote call")
        val afterInsn = method.getInstruction(callIdx + 1)

        method.addInstructionsAtControlFlowLabel(
            callIdx,
            """
            move-object/16 v$scratch, v${regs[0]}
            move-object/16 v${scratch + 1}, v${regs[2]}
            move-object/16 v${scratch + 2}, v${regs[3]}
            invoke-static/range { v$scratch .. v${scratch + 2} }, $NEWX_HOOKS_CLASS->onQuotePost(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v${scratch + 2}
            if-eqz v${scratch + 2}, :skip_quote
            check-cast v${scratch + 2}, $MODIFIER
            move-object/16 v$scratch, v${regs[0]}
            move/16 v${scratch + 1}, v${regs[1]}
            const/16 v${scratch + 3}, -0x181
            move/16 v${scratch + 4}, v${regs[4]}
            and-int v${scratch + 4}, v${scratch + 4}, v${scratch + 3}
            move-object/16 v${scratch + 3}, v${regs[3]}
            invoke-static/range { v$scratch .. v${scratch + 4} }, ${innerRef.definingClass}->${innerRef.name}(${innerParams.joinToString("")})V
            """,
            ExternalLabel("skip_quote", afterInsn),
        )
        val origPos = method.instructions.indexOf(callInsn)
        if (origPos < 0) throw PatchException("Lost original quote call instruction")
        method.removeInstruction(origPos)
    }
}
