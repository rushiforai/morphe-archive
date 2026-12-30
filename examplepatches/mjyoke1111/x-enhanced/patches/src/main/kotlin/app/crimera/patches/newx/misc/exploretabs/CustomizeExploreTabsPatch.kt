package app.crimera.patches.newx.misc.exploretabs

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.parameterDescriptors
import app.crimera.patches.common.requireAtMostOne
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.inlineactions.provesValueFromInstruction
import app.crimera.patches.newx.models.fieldForToStringLabel
import app.crimera.patches.newx.models.requirePublicFields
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
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstruction
import app.morphe.util.matchAllInClasses
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val OBJECT_ARRAY_DESCRIPTOR = "[Ljava/lang/Object;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val LIST_DESCRIPTOR = "Ljava/util/List;"
private const val ARRAY_LIST_DESCRIPTOR = "Ljava/util/ArrayList;"
private const val URP_REPO_SCOPE = "Lcom/x/repositories/urp/"
private const val NOTIFICATIONS_TAB_SCOPE = "Lcom/x/notifications/tab/"
private const val SEARCH_MODELS_SCOPE = "Lcom/x/models/search/"
private const val SEARCH_RESULT_SCOPE = "Lcom/x/search/result/"
private const val IMMUTABLE_COLLECTIONS_SCOPE = "Lkotlinx/collections/immutable/"
private const val ENUM_DESCRIPTOR = "Ljava/lang/Enum;"

private const val EXPLORE_TAB_FILTER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/ExploreTabFilter;"
private const val FILTER_EXPLORE_TABS_DESCRIPTOR =
    "$EXPLORE_TAB_FILTER_DESCRIPTOR->filterExploreTabs($LIST_DESCRIPTOR)$LIST_DESCRIPTOR"
private const val FILTER_NOTIFICATION_ARRAY_DESCRIPTOR =
    "$EXPLORE_TAB_FILTER_DESCRIPTOR->filterNotificationTabArray($OBJECT_ARRAY_DESCRIPTOR)$OBJECT_ARRAY_DESCRIPTOR"
private const val FILTER_SEARCH_TABS_DESCRIPTOR =
    "$EXPLORE_TAB_FILTER_DESCRIPTOR->filterSearchTabs($OBJECT_ARRAY_DESCRIPTOR)$OBJECT_ARRAY_DESCRIPTOR"
private const val RESOLVE_INITIAL_SEARCH_TAB_DESCRIPTOR =
    "$EXPLORE_TAB_FILTER_DESCRIPTOR->resolveInitialSearchTab($OBJECT_DESCRIPTOR$LIST_DESCRIPTOR)$OBJECT_DESCRIPTOR"
private const val OBJECT_TO_STRING_DESCRIPTOR = "$OBJECT_DESCRIPTOR->toString()$STRING_DESCRIPTOR"

private val ARRAY_CREATOR_OPCODES = setOf(Opcode.FILLED_NEW_ARRAY, Opcode.FILLED_NEW_ARRAY_RANGE)
private val REQUIRED_SEARCH_TAB_ENUM_NAMES = setOf("Top", "Latest", "People", "Media", "Lists")

internal data class ResolvedSearchTabModel(
    val modelDescriptor: String,
    val enumField: FieldReference,
)

internal data class SearchTabArraySite(
    val insertionIndex: Int,
    val arrayRegister: Int,
    val tabsListField: FieldReference,
)

private object UrpTimelineToStringFingerprint : Fingerprint(
    definingClass = URP_REPO_SCOPE,
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrpTimeline(title=")),
)

private object NotificationTabToStringFingerprint : Fingerprint(
    definingClass = NOTIFICATIONS_TAB_SCOPE,
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("Tab(notificationTabType=")),
)

@Suppress("unused")
val customizeNewXExploreAndNotificationTabsPatch =
    patch(
        name = "NewX: Customize Explore & Notification tabs",
        description = "Lets you hide selected tabs in Explore, Notifications, and Search while always keeping at least one tab.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXMultiChoice(
            id = "newx.navigation.hidden_explore_tabs",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_hidden_explore_tabs"),
            order = 220,
            defaultValue = emptySet(),
            rebootApp = false,
            options =
                listOf(
                    choice("for_you", "piko_newx_explore_tab_for_you"),
                    choice("trending", "piko_newx_explore_tab_trending"),
                    choice("news", "piko_newx_explore_tab_news"),
                    choice("sports", "piko_newx_explore_tab_sports"),
                    choice("entertainment", "piko_newx_explore_tab_entertainment"),
                ),
        )

        newXMultiChoice(
            id = "newx.navigation.hidden_notification_tabs",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_hidden_notification_tabs"),
            order = 225,
            defaultValue = emptySet(),
            rebootApp = true,
            options =
                listOf(
                    choice("All", "piko_newx_notification_tab_all"),
                    choice("Verified", "piko_newx_notification_tab_verified"),
                    choice("Mentions", "piko_newx_notification_tab_mentions"),
                    choice("Priority", "piko_newx_notification_tab_priority"),
                ),
        )

        newXMultiChoice(
            id = "newx.navigation.hidden_search_tabs",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_hide_search_tabs"),
            order = 228,
            defaultValue = emptySet(),
            rebootApp = false,
            options =
                listOf(
                    choice("Top", "piko_newx_search_tab_top"),
                    choice("Latest", "piko_newx_search_tab_latest"),
                    choice("People", "piko_newx_search_tab_people"),
                    choice("Media", "piko_newx_search_tab_media"),
                    choice("Lists", "piko_newx_search_tab_lists"),
                ),
        )

        execute {
            val urpClasses = ArrayList<ClassDef>()
            val notifClasses = ArrayList<ClassDef>()
            val searchModelClasses = ArrayList<ClassDef>()
            val searchResultClasses = ArrayList<ClassDef>()
            val notifTabArrayCreators = ArrayList<Pair<ClassDef, Method>>()

            classDefForEach { classDef ->
                val type = classDef.type
                if (type.startsWith(URP_REPO_SCOPE)) {
                    urpClasses.add(classDef)
                } else if (type.startsWith(NOTIFICATIONS_TAB_SCOPE)) {
                    notifClasses.add(classDef)
                } else if (type.startsWith(SEARCH_MODELS_SCOPE)) {
                    searchModelClasses.add(classDef)
                } else if (type.startsWith(SEARCH_RESULT_SCOPE)) {
                    searchResultClasses.add(classDef)
                }

                if (type.startsWith("Ljava/") ||
                    type.startsWith("Ljavax/") ||
                    type.startsWith("Landroid/") ||
                    type.startsWith("Landroidx/") ||
                    type.startsWith("Ldalvik/") ||
                    type.startsWith("Lapp/morphe/")
                ) {
                    return@classDefForEach
                }

                for (method in classDef.methods) {
                    val insns = method.implementation?.instructions ?: continue
                    for (insn in insns) {
                        val op = insn.opcode
                        if (op == Opcode.FILLED_NEW_ARRAY || op == Opcode.FILLED_NEW_ARRAY_RANGE) {
                            val arrType = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
                            if (arrType != null && arrType.startsWith("[$NOTIFICATIONS_TAB_SCOPE")) {
                                notifTabArrayCreators.add(classDef to method)
                                break
                            }
                        }
                    }
                }
            }

            val filterClass = mutableClassDefBy(EXPLORE_TAB_FILTER_DESCRIPTOR)
            patchExploreTabs(filterClass, urpClasses)
            patchNotificationTabs(filterClass, notifClasses, notifTabArrayCreators)
            patchSearchTabs(filterClass, searchModelClasses, searchResultClasses)
        }
    }

private fun patchExploreTabs(
    filterClass: MutableClass,
    urpClasses: List<ClassDef>,
) {
    val urpTimelineMatch =
        requireExactlyOne(
            "NewX UrpTimeline toString()",
            UrpTimelineToStringFingerprint.matchAllInClasses(urpClasses),
        )
    val urpTimelineDescriptor = urpTimelineMatch.originalClassDef.type
    val titleField = resolveUrpTimelineTitleField(urpTimelineMatch.originalMethod, urpTimelineDescriptor)
    val scribeConfigField = urpTimelineMatch.originalMethod.fieldForToStringLabel(", scribeConfig=")

    mutableClassDefBy(urpTimelineDescriptor).requirePublicFields(listOf(titleField, scribeConfigField))
    patchStringFieldBridge(filterClass, "urpTimelineTitleOf", titleField, invokeToString = false)
    patchStringFieldBridge(filterClass, "urpTimelineScribeOf", scribeConfigField, invokeToString = true)

    val urpParserMatch =
        requireExactlyOne(
            "NewX URP segmented timeline list parser",
            Fingerprint(
                definingClass = URP_REPO_SCOPE,
                returnType = LIST_DESCRIPTOR,
                custom = { method, _ ->
                    val insns = method.implementation?.instructions ?: return@Fingerprint false
                    var constructsUrpTimeline = false
                    var addsToArrayList = false
                    for (insn in insns) {
                        if (insn.opcode == Opcode.NEW_INSTANCE &&
                            insn.getReference<TypeReference>()?.type == urpTimelineDescriptor
                        ) {
                            constructsUrpTimeline = true
                        } else if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                            val ref = insn.getReference<MethodReference>()
                            if (ref != null &&
                                ref.definingClass == ARRAY_LIST_DESCRIPTOR &&
                                ref.name == "add"
                            ) {
                                addsToArrayList = true
                            }
                        }
                    }
                    constructsUrpTimeline && addsToArrayList
                },
            ).matchAllInClasses(urpClasses),
        )
    val parserMethod = urpParserMatch.method
    val returnIndices =
        parserMethod.instructions.indices.filter { index ->
            parserMethod.getInstruction(index).opcode == Opcode.RETURN_OBJECT
        }
    if (returnIndices.isEmpty()) {
        throw PatchException("No return-object found in NewX URP parser $parserMethod")
    }

    // Hook every return-object in reverse order so earlier indices stay valid; ExploreTabFilter
    // short-circuits in O(1) for null/empty/single-element lists.
    returnIndices.asReversed().forEach { returnIndex ->
        val returnInstruction = parserMethod.getInstruction<OneRegisterInstruction>(returnIndex)
        val returnReg = returnInstruction.registerA
        parserMethod.insertHook(
            index = returnIndex,
            excludedRegisters = listOf(returnReg),
            relocateBranchTargets = true,
        ) {
            invokeStatic(methodReference(FILTER_EXPLORE_TABS_DESCRIPTOR), returnReg)
            moveResult(returnReg, LIST_DESCRIPTOR)
        }
    }
}

/**
 * Resolves `UrpTimeline.title` from `UrpTimeline.toString()`.
 *
 * R8 outlines the first prefix+fields concatenation into a 5-String helper call
 * `helper("UrpTimeline(title=", this.title, ", timelineId=", this.timelineId, ...)`, so standard
 * `StringBuilder.append` tracing is supplemented with the first `String` field read after the
 * `"UrpTimeline(title="` literal.
 */
private fun resolveUrpTimelineTitleField(
    toStringMethod: Method,
    ownerDescriptor: String,
): FieldReference {
    val insns =
        toStringMethod.implementation?.instructions?.toList()
            ?: throw PatchException("UrpTimeline.toString() has no implementation")
    val prefixIndex =
        requireExactlyOne(
            "UrpTimeline(title= literal in $toStringMethod",
            insns.indices.filter { idx ->
                val insn = insns[idx]
                (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                    insn.getReference<StringReference>()?.string == "UrpTimeline(title="
            },
        )
    val prefixReg = (insns[prefixIndex] as OneRegisterInstruction).registerA

    // Check R8's outlined 5-String StringBuilder factory call: helper("UrpTimeline(title=", title, ...).
    val outlinedCalls =
        insns.indices.filter { idx ->
            if (idx <= prefixIndex) return@filter false
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                return@filter false
            }
            val ref = insn.getReference<MethodReference>() ?: return@filter false
            val params = ref.parameterTypes.map(CharSequence::toString)
            if (params.size < 2 || params[0] != STRING_DESCRIPTOR || params[1] != STRING_DESCRIPTOR) {
                return@filter false
            }
            val arg0 =
                when (insn) {
                    is FiveRegisterInstruction -> insn.registerC
                    is RegisterRangeInstruction -> insn.startRegister
                    else -> return@filter false
                }
            arg0 == prefixReg
        }
    val outlinedCallIndex =
        requireAtMostOne(
            "outlined UrpTimeline(title= concat call in $toStringMethod",
            outlinedCalls,
        )
    if (outlinedCallIndex != null) {
        val callInsn = insns[outlinedCallIndex]
        val titleReg =
            when (callInsn) {
                is FiveRegisterInstruction -> callInsn.registerD
                is RegisterRangeInstruction -> callInsn.startRegister + 1
                else -> throw PatchException("Unexpected outlined concat instruction in $toStringMethod")
            }
        val titleField =
            requireExactlyOne(
                "UrpTimeline.title field read into v$titleReg in $toStringMethod",
                insns.indices.filter { idx ->
                    if (idx >= outlinedCallIndex) return@filter false
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.IGET_OBJECT) return@filter false
                    val twoReg = insn as TwoRegisterInstruction
                    val field = insn.getReference<FieldReference>() ?: return@filter false
                    twoReg.registerA == titleReg &&
                        field.definingClass == ownerDescriptor &&
                        field.type == STRING_DESCRIPTOR
                },
            ).let { insns[it].getReference<FieldReference>()!! }
        return titleField
    }
    // Non-outlined fallback: standard StringBuilder.append chain.
    return toStringMethod.fieldForToStringLabel("UrpTimeline(title=")
}

private fun patchNotificationTabs(
    filterClass: MutableClass,
    notifClasses: List<ClassDef>,
    notifTabArrayCreators: List<Pair<ClassDef, Method>>,
) {
    val tabModelMatch =
        requireExactlyOne(
            "NewX Notification Tab model toString()",
            NotificationTabToStringFingerprint.matchAllInClasses(notifClasses),
        )
    val tabModelDescriptor = tabModelMatch.originalClassDef.type
    val tabTypeField =
        tabModelMatch.originalMethod.fieldForToStringLabel(
            "Tab(notificationTabType=",
        )
    mutableClassDefBy(tabModelDescriptor).requirePublicFields(listOf(tabTypeField))
    patchStringFieldBridge(filterClass, "notificationTabIdOf", tabTypeField, invokeToString = true)

    val tabArrayDescriptor = "[$tabModelDescriptor"
    val creatorMethods =
        notifTabArrayCreators.filter { (_, method) ->
            val insns = method.implementation?.instructions ?: return@filter false
            insns.any { insn ->
                (insn.opcode == Opcode.FILLED_NEW_ARRAY || insn.opcode == Opcode.FILLED_NEW_ARRAY_RANGE) &&
                    insn.getReference<TypeReference>()?.type == tabArrayDescriptor
            }
        }
    if (creatorMethods.isEmpty()) {
        throw PatchException("Expected at least one NewX Notification tab array creator for $tabArrayDescriptor")
    }

    val mutableClassesByType = HashMap<String, MutableClass>()
    creatorMethods.forEach { (classDef, origMethod) ->
        val mutableClass = mutableClassesByType.getOrPut(classDef.type) { mutableClassDefBy(classDef) }
        val method = requireExactlyOne(
            "NewX Notification tab array creator ${classDef.type}->${origMethod.name}",
            mutableClass.methods.filter {
                it.name == origMethod.name &&
                    it.returnType == origMethod.returnType &&
                    it.parameterTypes == origMethod.parameterTypes
            },
        )
        val arrayMoveSites =
            buildList {
                for (index in method.instructions.indices) {
                    val insn = method.getInstruction(index)
                    if (insn.opcode !in ARRAY_CREATOR_OPCODES) continue
                    if (insn.getReference<TypeReference>()?.type != tabArrayDescriptor) continue
                    val moveIndex = index + 1
                    val moveInsn = method.getInstruction<OneRegisterInstruction>(moveIndex)
                    if (moveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) {
                        throw PatchException(
                            "Expected move-result-object after filled-new-array at $index in $method",
                        )
                    }
                    add((index + 2) to moveInsn.registerA)
                }
            }
        if (arrayMoveSites.isEmpty()) {
            throw PatchException("Expected Notification tab filled-new-array sites in $method")
        }

        // Insert in reverse index order so earlier instruction indices remain accurate.
        arrayMoveSites.asReversed().forEach { (insertionIndex, arrayReg) ->
            method.insertHook(
                index = insertionIndex,
                excludedRegisters = listOf(arrayReg),
                relocateBranchTargets = false,
            ) {
                invokeStatic(methodReference(FILTER_NOTIFICATION_ARRAY_DESCRIPTOR), arrayReg)
                moveResult(arrayReg, OBJECT_ARRAY_DESCRIPTOR)
                checkCast(arrayReg, tabArrayDescriptor)
            }
        }
    }
}

private fun patchStringFieldBridge(
    owner: MutableClass,
    name: String,
    field: FieldReference,
    invokeToString: Boolean,
) {
    val placeholder =
        requireExactlyOne(
            "NewX ExploreTabFilter.$name placeholder",
            owner.methods.filter { method ->
                method.name == name &&
                    method.parameterDescriptors() == listOf(OBJECT_DESCRIPTOR) &&
                    method.returnType == STRING_DESCRIPTOR
            },
        )
    val implementation =
        MethodImplementationBuilder(3).apply {
            addInstruction("return-void".toInstruction())
        }.methodImplementation
    val bridge =
        MutableMethod(
            ImmutableMethod(
                owner.type,
                name,
                listOf(ImmutableMethodParameter(OBJECT_DESCRIPTOR, emptySet(), null)),
                STRING_DESCRIPTOR,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                implementation,
            ),
        )
    val bridgeImpl =
        bridge.implementation
            ?: throw PatchException("NewX ExploreTabFilter.$name bridge has no implementation")
    bridgeImpl.removeInstruction(bridgeImpl.instructions.lastIndex)

    val objParam = bridge.p0Register
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        constInt(0, 0)
        ifEqz(objParam, Target.Local("ret_null"))
        move(1, objParam, OBJECT_DESCRIPTOR)
        checkCast(1, field.definingClass)
        iget(1, 1, field)
        ifEqz(1, Target.Local("ret_null"))
        if (invokeToString) {
            invokeVirtual(methodReference(OBJECT_TO_STRING_DESCRIPTOR), 1)
            moveResult(0, STRING_DESCRIPTOR)
        } else {
            move(0, 1, STRING_DESCRIPTOR)
        }
        label("ret_null")
        returnObject(0)
    }

    owner.methods.remove(placeholder)
    owner.methods.add(bridge)
}

private fun patchSearchTabs(
    filterClass: MutableClass,
    searchModelClasses: List<ClassDef>,
    searchResultClasses: List<ClassDef>,
) {
    val searchTabEnumDescriptor = resolveSearchTabEnumDescriptor(searchModelClasses)
    val searchTabModel = resolveSearchTabModel(searchResultClasses, searchTabEnumDescriptor)

    ensurePublicClass(mutableClassDefBy(searchTabEnumDescriptor))
    val modelMutableClass = mutableClassDefBy(searchTabModel.modelDescriptor)
    ensurePublicClass(modelMutableClass)
    ensurePublicField(modelMutableClass, searchTabModel.enumField)
    patchObjectFieldBridge(filterClass, "readSearchTabEnum", searchTabModel.enumField)

    val tabArrayDescriptor = "[${searchTabModel.modelDescriptor}"
    val constructorMatch =
        requireExactlyOne(
            "NewX search result tab array constructor for $tabArrayDescriptor",
            Fingerprint(
                definingClass = SEARCH_RESULT_SCOPE,
                name = "<init>",
                returnType = "V",
                custom = { method, _ ->
                    val insns = method.implementation?.instructions ?: return@Fingerprint false
                    insns.any { insn ->
                        insn.opcode in ARRAY_CREATOR_OPCODES &&
                            insn.getReference<TypeReference>()?.type == tabArrayDescriptor
                    }
                },
            ).matchAllInClasses(searchResultClasses),
        )
    val constructorMethod = constructorMatch.method
    val arraySite = resolveSearchTabArraySite(constructorMethod, tabArrayDescriptor)
    injectSearchTabArrayFilterHook(constructorMethod, arraySite, tabArrayDescriptor)

    val componentClass = mutableClassDefBy(constructorMethod.definingClass)
    val pagesMethod =
        resolveSearchTabPagesMethod(
            componentClass = componentClass,
            searchTabEnumDescriptor = searchTabEnumDescriptor,
            tabsListField = arraySite.tabsListField,
        )
    injectInitialSearchTabHook(
        pagesMethod = pagesMethod,
        tabsListField = arraySite.tabsListField,
        searchTabEnumDescriptor = searchTabEnumDescriptor,
    )
}

internal fun resolveSearchTabEnumDescriptor(searchModelClasses: List<ClassDef>): String {
    val candidates =
        searchModelClasses.filter { classDef ->
            classDef.type.startsWith(SEARCH_MODELS_SCOPE) &&
                classDef.superclass == ENUM_DESCRIPTOR &&
                REQUIRED_SEARCH_TAB_ENUM_NAMES.all { requiredName ->
                    classDef.staticFields.any { field ->
                        field.name == requiredName && field.type == classDef.type
                    }
                }
        }
    return requireExactlyOne("NewX Search tab enum", candidates) { it.type }.type
}

internal fun resolveSearchTabModel(
    searchResultClasses: List<ClassDef>,
    searchTabEnumDescriptor: String,
): ResolvedSearchTabModel {
    val candidates = mutableListOf<ResolvedSearchTabModel>()
    searchResultClasses.forEach { classDef ->
        if (!classDef.type.startsWith(SEARCH_RESULT_SCOPE)) return@forEach
        val enumFields =
            classDef.instanceFields.filter { field ->
                field.type == searchTabEnumDescriptor
            }
        if (enumFields.size != 1) return@forEach
        val hasToString =
            classDef.methods.any { method ->
                method.name == "toString" &&
                    method.returnType == STRING_DESCRIPTOR &&
                    method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.any { insn ->
                        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                            insn.getReference<StringReference>()?.string?.contains("SearchTab(searchType=") == true
                    } == true
            }
        val hasEnumAndIntConstructor =
            classDef.methods.any { method ->
                method.name == "<init>" &&
                    method.parameterDescriptors() == listOf(searchTabEnumDescriptor, "I")
            }
        if (!hasToString && !hasEnumAndIntConstructor) return@forEach
        for (enumField in enumFields) {
            candidates += ResolvedSearchTabModel(classDef.type, enumField)
        }
    }
    return requireExactlyOne("NewX SearchTab wrapper model", candidates) { it.modelDescriptor }
}

internal fun resolveSearchTabArraySite(
    constructor: Method,
    tabArrayDescriptor: String,
): SearchTabArraySite {
    val code =
        constructor.implementation?.instructions?.toList()
            ?: throw PatchException("NewX search result constructor has no implementation: $constructor")
    val arrayIndices =
        code.indices.filter { index ->
            code[index].opcode in ARRAY_CREATOR_OPCODES &&
                code[index].getReference<TypeReference>()?.type == tabArrayDescriptor
        }
    val arrayIndex =
        requireExactlyOne(
            "NewX search tab filled-new-array for $tabArrayDescriptor in $constructor",
            arrayIndices,
        )
    val moveIndex = arrayIndex + 1
    val moveInsn =
        code.getOrNull(moveIndex) as? OneRegisterInstruction
            ?: throw PatchException("Expected move-result-object after filled-new-array at $arrayIndex in $constructor")
    if (moveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected move-result-object after filled-new-array at $arrayIndex in $constructor")
    }
    val arrayReg = moveInsn.registerA

    val immutableCallIndices =
        ((moveIndex + 1)..minOf(moveIndex + 4, code.lastIndex)).filter { idx ->
            val insn = code[idx]
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                return@filter false
            }
            val ref = insn.getReference<MethodReference>() ?: return@filter false
            val argReg = insn.registersUsed.firstOrNull() ?: return@filter false
            ref.definingClass.startsWith(IMMUTABLE_COLLECTIONS_SCOPE) &&
                ref.parameterTypes.map(CharSequence::toString) == listOf(OBJECT_ARRAY_DESCRIPTOR) &&
                constructor.provesValueFromInstruction(moveIndex, arrayReg, idx, argReg)
        }
    val immutableCallIndex =
        requireExactlyOne(
            "NewX search tab immutableListOf call in $constructor",
            immutableCallIndices,
        )
    val consumedArrayReg =
        code[immutableCallIndex].registersUsed.firstOrNull()
            ?: throw PatchException("NewX search tab immutableListOf call has no array register in $constructor")

    val listMoveIndex = immutableCallIndex + 1
    val listMoveInsn =
        code.getOrNull(listMoveIndex) as? OneRegisterInstruction
            ?: throw PatchException("Expected move-result-object after immutableListOf at $immutableCallIndex in $constructor")
    if (listMoveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected move-result-object after immutableListOf at $immutableCallIndex in $constructor")
    }
    val listReg = listMoveInsn.registerA

    val putIndices =
        ((listMoveIndex + 1)..minOf(listMoveIndex + 8, code.lastIndex)).filter { idx ->
            val insn = code[idx]
            if (insn.opcode != Opcode.IPUT_OBJECT) return@filter false
            val put = insn as TwoRegisterInstruction
            val field = insn.getReference<FieldReference>() ?: return@filter false
            field.definingClass == constructor.definingClass &&
                constructor.provesValueFromInstruction(listMoveIndex, listReg, idx, put.registerA)
        }
    val putIndex =
        requireExactlyOne(
            "NewX search tabs list field write in $constructor",
            putIndices,
        )
    val tabsListField =
        code[putIndex].getReference<FieldReference>()
            ?: throw PatchException("Missing search tabs list field reference at $putIndex in $constructor")

    return SearchTabArraySite(
        insertionIndex = immutableCallIndex,
        arrayRegister = consumedArrayReg,
        tabsListField = tabsListField,
    )
}

internal fun injectSearchTabArrayFilterHook(
    constructor: MutableMethod,
    site: SearchTabArraySite,
    tabArrayDescriptor: String,
) {
    constructor.insertHook(
        index = site.insertionIndex,
        excludedRegisters = listOf(site.arrayRegister),
        relocateBranchTargets = false,
    ) {
        invokeStatic(methodReference(FILTER_SEARCH_TABS_DESCRIPTOR), site.arrayRegister)
        moveResult(site.arrayRegister, OBJECT_ARRAY_DESCRIPTOR)
        checkCast(site.arrayRegister, tabArrayDescriptor)
    }
}

internal fun resolveSearchTabPagesMethod(
    componentClass: MutableClass,
    searchTabEnumDescriptor: String,
    tabsListField: FieldReference,
): MutableMethod {
    val candidates =
        componentClass.methods.filter { method ->
            method.implementation != null &&
                method.name != "<init>" &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterDescriptors() == listOf(searchTabEnumDescriptor) &&
                method.instructions.any { insn ->
                    insn.opcode == Opcode.IGET_OBJECT &&
                        insn.getReference<FieldReference>()?.toString() == tabsListField.toString()
                }
        }
    return requireExactlyOne(
        "NewX search tab pages builder in ${componentClass.type}",
        candidates,
    ) { it.toString() }
}

internal fun injectInitialSearchTabHook(
    pagesMethod: MutableMethod,
    tabsListField: FieldReference,
    searchTabEnumDescriptor: String,
) {
    val thisReg = pagesMethod.p0Register
    val tabParamReg = pagesMethod.p0Register + 1
    pagesMethod.insertHook(
        index = 0,
        excludedRegisters = listOf(thisReg, tabParamReg),
        relocateBranchTargets = false,
    ) {
        val listReg = scratchRegister(RegisterLimit.FOUR_BIT)
        val tabReg = scratchRegister(RegisterLimit.FOUR_BIT)
        move(listReg, thisReg, pagesMethod.definingClass)
        iget(listReg, listReg, tabsListField)
        move(tabReg, tabParamReg, OBJECT_DESCRIPTOR)
        invokeStatic(methodReference(RESOLVE_INITIAL_SEARCH_TAB_DESCRIPTOR), tabReg, listReg)
        moveResult(tabReg, OBJECT_DESCRIPTOR)
        checkCast(tabReg, searchTabEnumDescriptor)
        move(tabParamReg, tabReg, searchTabEnumDescriptor)
    }
}

internal fun patchObjectFieldBridge(
    owner: MutableClass,
    name: String,
    field: FieldReference,
) {
    val placeholder =
        requireExactlyOne(
            "NewX ExploreTabFilter.$name placeholder",
            owner.methods.filter { method ->
                method.name == name &&
                    method.parameterDescriptors() == listOf(OBJECT_DESCRIPTOR) &&
                    method.returnType == OBJECT_DESCRIPTOR
            },
        )
    val implementation =
        MethodImplementationBuilder(3).apply {
            addInstruction("return-void".toInstruction())
        }.methodImplementation
    val bridge =
        MutableMethod(
            ImmutableMethod(
                owner.type,
                name,
                listOf(ImmutableMethodParameter(OBJECT_DESCRIPTOR, emptySet(), null)),
                OBJECT_DESCRIPTOR,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                implementation,
            ),
        )
    val bridgeImpl =
        bridge.implementation
            ?: throw PatchException("NewX ExploreTabFilter.$name bridge has no implementation")
    bridgeImpl.removeInstruction(bridgeImpl.instructions.lastIndex)

    val objParam = bridge.p0Register
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        constInt(0, 0)
        ifEqz(objParam, Target.Local("ret_null"))
        move(1, objParam, OBJECT_DESCRIPTOR)
        checkCast(1, field.definingClass)
        iget(0, 1, field)
        label("ret_null")
        returnObject(0)
    }

    owner.methods.remove(placeholder)
    owner.methods.add(bridge)
}

private fun ensurePublicClass(classDef: MutableClass) {
    if (!AccessFlags.PUBLIC.isSet(classDef.accessFlags)) {
        classDef.accessFlags =
            (classDef.accessFlags and AccessFlags.PRIVATE.value.inv() and AccessFlags.PROTECTED.value.inv()) or
                AccessFlags.PUBLIC.value
    }
}

private fun ensurePublicField(owner: MutableClass, fieldRef: FieldReference) {
    val field =
        requireExactlyOne(
            "NewX field declaration $fieldRef",
            owner.fields.filter { it.toString() == fieldRef.toString() },
        )
    if (!AccessFlags.PUBLIC.isSet(field.accessFlags)) {
        field.accessFlags =
            (field.accessFlags and AccessFlags.PRIVATE.value.inv() and AccessFlags.PROTECTED.value.inv()) or
                AccessFlags.PUBLIC.value
    }
}
