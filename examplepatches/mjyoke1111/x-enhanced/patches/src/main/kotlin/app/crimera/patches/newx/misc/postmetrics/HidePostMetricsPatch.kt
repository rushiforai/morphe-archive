package app.crimera.patches.newx.misc.postmetrics

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.declaredParameterRegister
import app.crimera.patches.common.parameterDescriptors
import app.crimera.patches.common.parameterRegisterStart
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.models.ResolvedNewXInlineActionModels
import app.crimera.patches.newx.models.fieldForToStringLabel
import app.crimera.patches.newx.models.newXInlineActionModelResolutionPatch
import app.crimera.patches.newx.models.requirePublicFields
import app.crimera.patches.newx.models.resolvedNewXInlineActionModels
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXMultiChoice
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.choice
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstruction
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val OBJECT_ARRAY_DESCRIPTOR = "[Ljava/lang/Object;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val LONG_OBJECT_DESCRIPTOR = "Ljava/lang/Long;"
private const val ENUM_DESCRIPTOR = "Ljava/lang/Enum;"
private const val RESOURCES_DESCRIPTOR = "Landroid/content/res/Resources;"
private const val COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"
private const val UI_COMMON_SCOPE = "Lcom/x/ui/common/"
private const val INLINE_ACTION_BAR_SCOPE = "Lcom/x/inlineactionbar/"
private const val POST_DETAIL_SCOPE = "Lcom/x/postdetail/"
private const val URT_POST_SCOPE = "Lcom/x/urt/items/post/"

private const val POST_METRICS_FILTER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/PostMetricsFilter;"
private const val FILTER_INLINE_COUNT_DESCRIPTOR =
    "$POST_METRICS_FILTER_DESCRIPTOR->filterInlineActionCount($OBJECT_DESCRIPTOR$LONG_OBJECT_DESCRIPTOR)$LONG_OBJECT_DESCRIPTOR"
private const val FILTER_INLINE_LABEL_DESCRIPTOR =
    "$POST_METRICS_FILTER_DESCRIPTOR->filterInlineActionLabel($OBJECT_DESCRIPTOR$STRING_DESCRIPTOR)$STRING_DESCRIPTOR"
private const val FILTER_ENTRY_COUNT_DESCRIPTOR =
    "$POST_METRICS_FILTER_DESCRIPTOR->filterInlineActionEntryCount($OBJECT_DESCRIPTOR)$LONG_OBJECT_DESCRIPTOR"
private const val SHOULD_HIDE_STAT_DESCRIPTOR =
    "$POST_METRICS_FILTER_DESCRIPTOR->shouldHidePostDetailStat($OBJECT_ARRAY_DESCRIPTOR)Z"
private const val FILTER_VIEW_COUNT_DESCRIPTOR =
    "$POST_METRICS_FILTER_DESCRIPTOR->filterViewCount($LONG_OBJECT_DESCRIPTOR)$LONG_OBJECT_DESCRIPTOR"
private const val ENUM_NAME_DESCRIPTOR = "$ENUM_DESCRIPTOR->name()$STRING_DESCRIPTOR"

private object PostDetailViewCountToStringFingerprint : Fingerprint(
    definingClass = URT_POST_SCOPE,
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("PostDetailViewCount(text=")),
)

@Suppress("unused")
val hideNewXPostMetricsPatch =
    patch(
        name = "NewX: Hide post metrics",
        description = "Hides selected engagement counts while keeping action buttons clickable.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch, newXInlineActionModelResolutionPatch)

        newXMultiChoice(
            id = "newx.post_actions_media.hidden_post_metrics",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_hide_post_metrics"),
            order = 230,
            defaultValue = emptySet(),
            options =
                listOf(
                    choice("Reply", "piko_newx_inline_action_reply"),
                    choice("Retweet", "piko_newx_inline_action_repost"),
                    choice("Favorite", "piko_newx_inline_action_like"),
                    choice("AddRemoveBookmarks", "piko_newx_inline_action_bookmark"),
                    choice("ViewCount", "piko_newx_inline_action_view_count"),
                ),
        )

        execute {
            val inlineActionModels = resolvedNewXInlineActionModels()
            val countField = resolveInlineActionCountField(inlineActionModels)
            mutableClassDefBy(inlineActionModels.inlineActionEntryDescriptor)
                .requirePublicFields(listOf(inlineActionModels.inlineActionTypeField, countField))

            val filterClass = mutableClassDefBy(POST_METRICS_FILTER_DESCRIPTOR)
            patchActionTypeNameBridge(filterClass, inlineActionModels.inlineActionTypeField)
            patchEntryCountBridge(filterClass, countField)

            patchInlineActionButtonComposable(inlineActionModels)
            patchInlineActionBarCountMeasurement(countField)
            patchPostDetailStatLookup(inlineActionModels)
            patchPostDetailViewCountComposables()
        }
    }

private fun resolveInlineActionCountField(
    models: ResolvedNewXInlineActionModels,
): FieldReference {
    val entryClass =
        classDefByOrNull(models.inlineActionEntryDescriptor)
            ?: throw PatchException("NewX InlineActionEntry class not found: ${models.inlineActionEntryDescriptor}")
    val toStringMethod =
        requireExactlyOne(
            "NewX InlineActionEntry toString()",
            entryClass.methods.filter { method ->
                method.name == "toString" &&
                    method.returnType == STRING_DESCRIPTOR &&
                    method.parameterTypes.isEmpty()
            },
        )
    val countField = toStringMethod.fieldForToStringLabel(", count=")
    if (countField.type != LONG_OBJECT_DESCRIPTOR) {
        throw PatchException("Expected NewX InlineActionEntry count field to be Long, got: $countField")
    }
    return countField
}

private fun patchActionTypeNameBridge(
    filterClass: MutableClass,
    actionTypeField: FieldReference,
) {
    val bridge =
        replaceStaticBridge(
            owner = filterClass,
            name = "actionTypeNameOf",
            returnType = STRING_DESCRIPTOR,
            minLocals = 2,
        )
    val entryReg = bridge.p0Register
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        constInt(0, 0)
        ifEqz(entryReg, Target.Local("ret_null"))
        move(1, entryReg, OBJECT_DESCRIPTOR)
        checkCast(1, actionTypeField.definingClass)
        iget(1, 1, actionTypeField)
        ifEqz(1, Target.Local("ret_null"))
        invokeVirtual(methodReference(ENUM_NAME_DESCRIPTOR), 1)
        moveResult(0, STRING_DESCRIPTOR)
        label("ret_null")
        returnObject(0)
    }
}

private fun patchEntryCountBridge(
    filterClass: MutableClass,
    countField: FieldReference,
) {
    val bridge =
        replaceStaticBridge(
            owner = filterClass,
            name = "entryCountOf",
            returnType = LONG_OBJECT_DESCRIPTOR,
            minLocals = 2,
        )
    val entryReg = bridge.p0Register
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        constInt(0, 0)
        ifEqz(entryReg, Target.Local("ret_null"))
        move(1, entryReg, OBJECT_DESCRIPTOR)
        checkCast(1, countField.definingClass)
        iget(0, 1, countField)
        label("ret_null")
        returnObject(0)
    }
}

private fun replaceStaticBridge(
    owner: MutableClass,
    name: String,
    returnType: String,
    minLocals: Int,
): MutableMethod {
    val placeholder =
        requireExactlyOne(
            "NewX PostMetricsFilter.$name placeholder",
            owner.methods.filter { method ->
                method.name == name &&
                    method.parameterDescriptors() == listOf(OBJECT_DESCRIPTOR) &&
                    method.returnType == returnType
            },
        )
    val registerCount = minLocals + 1
    val implementation =
        MethodImplementationBuilder(registerCount).apply {
            addInstruction("return-void".toInstruction())
        }.methodImplementation
    val bridge =
        MutableMethod(
            ImmutableMethod(
                owner.type,
                name,
                listOf(ImmutableMethodParameter(OBJECT_DESCRIPTOR, emptySet(), null)),
                returnType,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                implementation,
            ),
        )
    val bridgeImpl =
        bridge.implementation
            ?: throw PatchException("NewX PostMetricsFilter.$name bridge has no implementation")
    bridgeImpl.removeInstruction(bridgeImpl.instructions.lastIndex)
    owner.methods.remove(placeholder)
    owner.methods.add(bridge)
    return bridge
}

/**
 * Hooks NewX's shared inline action button composable (`com.x.ui.common.t1->a`) at entry to clear
 * both the numeric `Long` count and pre-formatted `String` count label for hidden metrics without
 * affecting clickability or accessibility labels.
 */
private fun patchInlineActionButtonComposable(
    models: ResolvedNewXInlineActionModels,
) {
    val actionTypeDescriptor = models.postActionTypeDescriptor
    val match =
        requireExactlyOne(
            "NewX shared inline action button composable",
            Fingerprint(
                definingClass = UI_COMMON_SCOPE,
                returnType = "V",
                custom = { method, _ ->
                    if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
                    val params = method.parameterDescriptors()
                    params.firstOrNull() == actionTypeDescriptor &&
                        params.count { it == LONG_OBJECT_DESCRIPTOR } == 1 &&
                        COMPOSER_DESCRIPTOR in params
                },
            ).scopedMatchAll(),
        )
    val original = match.method
    val params = original.parameterDescriptors()
    val longParamIndex =
        requireExactlyOne(
            "NewX inline action button Long count parameter in $original",
            params.indices.filter { params[it] == LONG_OBJECT_DESCRIPTOR },
        )
    val labelParamIndex = longParamIndex + 1
    if (params.getOrNull(labelParamIndex) != STRING_DESCRIPTOR) {
        throw PatchException(
            "Expected formatted count String parameter immediately after Long count in $original",
        )
    }

    val missingLocals = 2 - parameterRegisterStart(original)
    val method =
        if (missingLocals > 0) {
            val widened = original.cloneMutable(additionalRegisters = missingLocals)
            val ownerClass = match.classDef
            ownerClass.methods.remove(original)
            ownerClass.methods.add(widened)
            widened
        } else {
            original
        }

    val actionTypeReg = declaredParameterRegister(method, 0)
    val countReg = declaredParameterRegister(method, longParamIndex)
    val labelReg = declaredParameterRegister(method, labelParamIndex)

    method.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        // v0 and v1 are entry-dead locals below the parameter block.
        move(0, actionTypeReg, OBJECT_DESCRIPTOR)
        move(1, countReg, OBJECT_DESCRIPTOR)
        invokeStatic(methodReference(FILTER_INLINE_COUNT_DESCRIPTOR), 0, 1)
        moveResult(countReg, LONG_OBJECT_DESCRIPTOR)

        move(1, labelReg, OBJECT_DESCRIPTOR)
        invokeStatic(methodReference(FILTER_INLINE_LABEL_DESCRIPTOR), 0, 1)
        moveResult(labelReg, STRING_DESCRIPTOR)
    }
}

/**
 * Hooks inline action bar count formatting composables (`com.x.inlineactionbar.b->i` and
 * `com.x.inlineactionbar.z->c`) so hidden metrics are also omitted from layout width calculations
 * (preventing ghost whitespace next to icon-only buttons).
 */
private fun patchInlineActionBarCountMeasurement(countField: FieldReference) {
    val matches =
        Fingerprint(
            definingClass = INLINE_ACTION_BAR_SCOPE,
            returnType = "V",
            custom = { method, _ ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
                val params = method.parameterDescriptors()
                if (COMPOSER_DESCRIPTOR !in params) return@Fingerprint false
                val insns = method.implementation?.instructions ?: return@Fingerprint false
                var readsCountField = false
                var callsResourceCountFormatter = false
                for (insn in insns) {
                    if (insn.opcode == Opcode.IGET_OBJECT) {
                        val field = insn.getReference<FieldReference>()
                        if (field != null &&
                            field.definingClass == countField.definingClass &&
                            field.name == countField.name &&
                            field.type == countField.type
                        ) {
                            readsCountField = true
                        }
                    } else if (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) {
                        val ref = insn.getReference<MethodReference>()
                        if (ref != null &&
                            ref.returnType == STRING_DESCRIPTOR &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("J", RESOURCES_DESCRIPTOR)
                        ) {
                            callsResourceCountFormatter = true
                        }
                    }
                }
                readsCountField && callsResourceCountFormatter
            },
        ).scopedMatchAll()
    if (matches.isEmpty()) {
        throw PatchException("Expected at least one NewX inline action bar count formatting composable")
    }

    matches.forEach { match ->
        val method = match.method
        val countReadIndex =
            requireExactlyOne(
                "NewX inline action bar count field read in $method",
                method.instructions.indices.filter { index ->
                    val insn = method.getInstruction(index)
                    if (insn.opcode != Opcode.IGET_OBJECT) return@filter false
                    val field = insn.getReference<FieldReference>() ?: return@filter false
                    field.definingClass == countField.definingClass &&
                        field.name == countField.name &&
                        field.type == countField.type
                },
            )
        val countRead = method.getInstruction<TwoRegisterInstruction>(countReadIndex)
        val dstReg = countRead.registerA
        val entryReg = countRead.registerB

        method.insertHook(
            index = countReadIndex,
            excludedRegisters = listOf(dstReg, entryReg),
            relocateBranchTargets = false,
        ) {
            invokeStatic(methodReference(FILTER_ENTRY_COUNT_DESCRIPTOR), entryReg)
            moveResult(dstReg, LONG_OBJECT_DESCRIPTOR)
            goto(Target.AfterOriginal(1))
        }
    }
}

/**
 * Hooks the post detail engagement stat lookup (`com.x.postdetail.interactors.a->e`) so hidden
 * stat types (likes, reposts, bookmarks, replies) return `null` on post detail headers.
 */
private fun patchPostDetailStatLookup(models: ResolvedNewXInlineActionModels) {
    val actionTypeArrayDescriptor = "[${models.postActionTypeDescriptor}"
    val match =
        requireExactlyOne(
            "NewX post detail stat lookup",
            Fingerprint(
                definingClass = POST_DETAIL_SCOPE,
                returnType = LONG_OBJECT_DESCRIPTOR,
                custom = { method, _ ->
                    val params = method.parameterDescriptors()
                    params.size == 2 && params[1] == actionTypeArrayDescriptor
                },
            ).scopedMatchAll(),
        )
    val method = match.method
    val actionTypesReg = declaredParameterRegister(method, 1)

    method.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        val hideReg = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference(SHOULD_HIDE_STAT_DESCRIPTOR), actionTypesReg)
        moveResult(hideReg, "Z")
        ifEqz(hideReg, Target.Original)
        constInt(hideReg, 0)
        returnObject(hideReg)
    }
}

/**
 * Hooks the post detail timestamp/view-count header composables (`com.x.urt.items.post.b2->b/g`)
 * so hiding ViewCount omits the `"Views"` count cleanly without affecting the timestamp.
 */
private fun patchPostDetailViewCountComposables() {
    val viewCountModelMatch =
        requireExactlyOne(
            "NewX PostDetailViewCount model",
            PostDetailViewCountToStringFingerprint.scopedMatchAll(),
        )
    val viewCountModelDescriptor = viewCountModelMatch.originalClassDef.type

    val formatterMatch =
        requireExactlyOne(
            "NewX PostDetailViewCount formatter",
            Fingerprint(
                definingClass = URT_POST_SCOPE,
                returnType = viewCountModelDescriptor,
                parameters = listOf("J", RESOURCES_DESCRIPTOR),
                custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
            ).scopedMatchAll(),
        )
    val formatterRef = formatterMatch.originalMethod

    val callers =
        Fingerprint(
            definingClass = URT_POST_SCOPE,
            returnType = "V",
            custom = { method, _ ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
                val params = method.parameterDescriptors()
                if (COMPOSER_DESCRIPTOR !in params || params.count { it == LONG_OBJECT_DESCRIPTOR } != 1) {
                    return@Fingerprint false
                }
                val insns = method.implementation?.instructions ?: return@Fingerprint false
                insns.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                        return@any false
                    }
                    val ref = insn.getReference<MethodReference>() ?: return@any false
                    ref.definingClass == formatterRef.definingClass &&
                        ref.name == formatterRef.name &&
                        ref.returnType == formatterRef.returnType &&
                        ref.parameterTypes.map(CharSequence::toString) ==
                            formatterRef.parameterTypes.map(CharSequence::toString)
                }
            },
        ).scopedMatchAll()
    if (callers.isEmpty()) {
        throw PatchException("Expected at least one NewX PostDetailViewCount composable caller")
    }

    callers.forEach { callerMatch ->
        val method = callerMatch.method
        val params = method.parameterDescriptors()
        val longIndex =
            requireExactlyOne(
                "NewX PostDetailViewCount Long parameter in $method",
                params.indices.filter { params[it] == LONG_OBJECT_DESCRIPTOR },
            )
        val viewCountReg = declaredParameterRegister(method, longIndex)

        method.insertHook(
            index = 0,
            relocateBranchTargets = false,
        ) {
            invokeStatic(methodReference(FILTER_VIEW_COUNT_DESCRIPTOR), viewCountReg)
            moveResult(viewCountReg, LONG_OBJECT_DESCRIPTOR)
        }
    }
}
