package app.crimera.patches.newx.misc.navbar

import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.newx.misc.drawer.DrawerItemModel
import app.crimera.patches.newx.misc.drawer.mutableMethod
import app.crimera.patches.newx.misc.drawer.resolvedDrawerItemModel
import app.crimera.patches.newx.misc.drawer.toJavaClassName
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.misc.inlineactions.provesParameterValue
import app.crimera.patches.newx.misc.inlineactions.provesValueFromInstruction
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.settings.SettingsRegistrationState
import app.crimera.patches.settings.choice
import app.crimera.patches.newx.settings.newXCustomScreen
import app.crimera.patches.newx.settings.newXMultiChoice
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.NAV_BAR_FILTER_DESCRIPTOR
import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.parameterDescriptors
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.resolveIntegerLiteralOnCurrentPath
import app.crimera.patches.common.scopedMatchAll
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.toInstruction
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val NAV_BAR_REPLACEMENT_DESCRIPTOR =
    "Lapp/morphe/extension/newx/misc/NavBarReplacement;"
private const val NAV_BAR_CATALOG_DESCRIPTOR =
    "Lapp/morphe/extension/newx/misc/NavBarCatalog;"
private const val NAV_BAR_EDITOR_DESCRIPTOR =
    "Lapp/morphe/extension/newx/misc/NavBarEditorFragment;"
private const val FUNCTION0_DESCRIPTOR = "Lkotlin/jvm/functions/Function0;"
private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val INT_DESCRIPTOR = "I"

private const val OPEN_REPLACEMENT_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->openReplacementFor($OBJECT_DESCRIPTOR)Z"
private const val OVERRIDE_ICON_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->overrideIcon($OBJECT_DESCRIPTOR$OBJECT_DESCRIPTOR)$OBJECT_DESCRIPTOR"
private const val OVERRIDE_LABEL_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->overrideLabel($OBJECT_DESCRIPTOR$STRING_DESCRIPTOR)$STRING_DESCRIPTOR"
private const val SHOULD_CLEAR_BADGE_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->shouldClearBadge($OBJECT_DESCRIPTOR)Z"
private const val REGISTER_DESTINATION_DESCRIPTOR =
    "$NAV_BAR_CATALOG_DESCRIPTOR->registerDestination($STRING_DESCRIPTOR$INT_DESCRIPTOR$OBJECT_DESCRIPTOR$INT_DESCRIPTOR)V"
private const val REGISTER_TAB_DESCRIPTOR =
    "$NAV_BAR_CATALOG_DESCRIPTOR->registerTab($STRING_DESCRIPTOR$INT_DESCRIPTOR$STRING_DESCRIPTOR)V"
private const val REGISTER_DESTINATION_ITEM_DESCRIPTOR =
    "$NAV_BAR_CATALOG_DESCRIPTOR->registerDestinationItem($STRING_DESCRIPTOR$STRING_DESCRIPTOR)V"
private const val CAPTURE_ITEM_CLICK_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->captureItemClick($OBJECT_DESCRIPTOR$FUNCTION0_DESCRIPTOR)V"
private const val CAPTURE_LANDING_COMPONENT_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->captureLandingComponent($OBJECT_DESCRIPTOR)V"
private const val REGISTER_DESTINATION_EVENT_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->registerDestinationEvent($STRING_DESCRIPTOR$OBJECT_DESCRIPTOR)V"
private const val DISPATCH_LANDING_EVENT_NAME = "dispatchLandingEvent"
private const val LANDING_SCOPE = "Lcom/x/main/landing/"
private const val LANDING_API_SCOPE = "Lcom/x/main/api/landing/"
private const val INTRINSICS_ARE_EQUAL_DESCRIPTOR =
    "Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z"
private const val APPLY_FEATURE_FLAG_OVERRIDES_DESCRIPTOR =
    "$NAV_BAR_REPLACEMENT_DESCRIPTOR->applyFeatureFlagOverrides()V"
private const val TAB_DATA_FILTER_DESCRIPTOR =
    "$NAV_BAR_FILTER_DESCRIPTOR->filter(Ljava/util/Map;)Ljava/util/Map;"
private const val MAP_DESCRIPTOR = "Ljava/util/Map;"

private val CORE_LANDING_DESTINATION_IDS = setOf("PROFILE", "LISTS", "COMMUNITIES")
private val BOOKMARKS_OR_HISTORY_IDS = setOf("BOOKMARKS", "HISTORY")

internal data class ResolvedLandingEventDispatch(
    val componentClass: String,
    val dispatchMethod: MethodReference,
    val eventParameterType: String,
    val destinationEventFields: Map<String, FieldReference>,
)

private data class NavBarDestinationSpec(
    val id: String,
    val titleResourceName: String,
    val optional: Boolean = false,
    val alternateTitleResourceName: String? = null,
)

private val NAV_BAR_DESTINATIONS =
    listOf(
        NavBarDestinationSpec(
            "BOOKMARKS",
            "bookmarks_title",
            alternateTitleResourceName = "drawer_history_title",
        ),
        NavBarDestinationSpec("PROFILE", "drawer_profile_title"),
        NavBarDestinationSpec("LISTS", "drawer_lists"),
        NavBarDestinationSpec(
            "COMMUNITIES",
            "drawer_communities_title",
        ),
        NavBarDestinationSpec(
            "HISTORY",
            "drawer_history_title",
            optional = true,
            alternateTitleResourceName = "bookmarks_title",
        ),
        NavBarDestinationSpec("SPACES", "spaces_tab_name"),
        NavBarDestinationSpec(
            "CREATOR_STUDIO",
            "creator_studio_drawer_menu_title",
        ),
    )

private data class ResolvedNavBarDestination(
    val spec: NavBarDestinationSpec,
    val titleResourceId: Long,
    val iconField: FieldReference,
    val itemType: String,
)

@Suppress("unused")
val customizeNewXNavBarPatch =
    patch(
        name = "NewX: Customize navigation bar",
        description = "Reorder, hide, and replace NewX bottom navigation bar items.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch, featureFlagPatch)

        newXCustomScreen(
            id = "newx.navigation.editor",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_nav_editor"),
            order = 100,
            fragmentClassDescriptor = NAV_BAR_EDITOR_DESCRIPTOR,
            iconResourceName = "ic_vector_bulleted_list",
        )

        newXMultiChoice(
            id = "newx.content.hidden_navbar_badges",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_nav_badges"),
            order = 110,
            defaultValue = emptySet(),
            visible = false,
            options = NAV_BAR_NATIVE_TAB_OPTIONS.map { (name, labelResourceName) -> choice(name, labelResourceName) },
        )

        newXToggle(
            id = "newx.navigation.glass_bottom_nav",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_glass_bottom_nav"),
            order = 115,
            defaultValue = false,
            rebootApp = true,
        )

        newXToggle(
            id = "newx.navigation.persistent_bottom_nav_dm",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_persistent_bottom_nav_dm"),
            order = 120,
            defaultValue = false,
            rebootApp = true,
        )

        execute {
            val tabDataMatches = NewXTabDataFingerprint.scopedMatchAll()
            val tabDataMatch = requireExactlyOne("NewX tabData builder", tabDataMatches)
            val tabData = validateNewXNavBarTabData(tabDataMatch)

            injectNavBarFilter(resolveNewXNavBarFilterTarget(tabDataMatch))

            // Destinations are drawer item classes mapped from DrawerItemModel.
            val itemModel = resolvedDrawerItemModel()
            val destinations =
                NAV_BAR_DESTINATIONS.mapNotNull { spec ->
                    val hasPrimary = hasResourceId(ResourceType.STRING, spec.titleResourceName)
                    val hasAlternate =
                        spec.alternateTitleResourceName?.let { hasResourceId(ResourceType.STRING, it) } == true
                    if (!hasPrimary && !hasAlternate) {
                        if (spec.optional) return@mapNotNull null
                        throw PatchException(
                            "NewX required navigation destination title resource is missing: " +
                                spec.titleResourceName,
                        )
                    }
                    resolveItemNavBarDestination(spec, itemModel)
                }
            val contentTarget = resolveNavBarItemContent(tabData)
            val iconFields = destinations.map { it.iconField } + contentTarget.tabIconFields.values
            val iconDrawables = resolveIconDrawables(iconFields)

            val landingClasses = buildList {
                classDefForEach {
                    if (it.type.startsWith(LANDING_SCOPE) &&
                        !AccessFlags.INTERFACE.isSet(it.accessFlags) &&
                        !AccessFlags.ABSTRACT.isSet(it.accessFlags)
                    ) {
                        add(it)
                    }
                }
            }
            val landingDispatch =
                resolveLandingEventDispatch(
                    landingClasses = landingClasses,
                    destinationItemTypes = destinations.associate { it.spec.id to it.itemType },
                )
            installColdStartLandingDispatch(landingDispatch)

            injectSettingsRegistrations(
                destinations,
                landingDispatch.destinationEventFields,
                contentTarget.tabIconFields,
                iconDrawables,
            )
            injectItemClickCapture(itemModel)

            val tabDataConstructor = resolveTabDataValueConstructor(tabData.tabDataValueType)

            val tabChanges = resolveTabChangeMethods(tabData)
            tabChanges.forEach { it.injectReplacementGuard() }
            val notificationIcon = contentTarget.tabIconFields.getValue("NOTIFICATIONS")
            installDeviceFollowPostsDestination(
                tabChanges,
                notificationIcon,
                iconDrawables.getValue(notificationIcon.toString()),
            )
            contentTarget.injectReplacementOverride(tabDataConstructor)
        }
    }

/**
 * Filters and reorders the tab map before the landing component consumes it. The extension reads
 * the editor-managed order and hidden items from its own settings.
 */
internal fun injectNavBarFilter(target: TabDataFilterTarget) {
    if (target.tabDataRegister > 0xff) {
        throw PatchException(
            "NewX tabData register v${target.tabDataRegister} exceeds the 8-bit " +
                "in-place filter encoding limit",
        )
    }

    target.method.insertHook(
        index = target.insertionIndex,
        relocateBranchTargets = false,
    ) {
        // The map is consumed by the immediately following constructor. Reuse its argument
        // register as the filter's result so dense constructors need no live-range scratch.
        invokeStatic(methodReference(TAB_DATA_FILTER_DESCRIPTOR), target.tabDataRegister)
        moveResult(target.tabDataRegister, MAP_DESCRIPTOR)
        checkCast(target.tabDataRegister, target.resultType)
    }
}

/**
 * Redirects the configured navigation bar item to the captured drawer click. Every other tab
 * keeps the original tab change behavior.
 */
private fun MutableMethod.injectReplacementGuard() {
    if (instructions.isEmpty()) {
        throw PatchException("NewX tab change method has no instructions: $this")
    }
    val receiverRegister = p0Register
    val tabRegister = p0Register + 1
    insertHook(
        index = 0,
        excludedRegisters = listOf(receiverRegister, tabRegister),
        relocateBranchTargets = false,
    ) {
        // `if-eqz` is format 21t, which encodes a byte register, so a byte scratch register is enough.
        val workRegister = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference(OPEN_REPLACEMENT_DESCRIPTOR), tabRegister)
        moveResult(workRegister, "Z")
        ifEqz(workRegister, Target.Original)
        returnVoid()
    }
}

/**
 * Substitutes the rendered icon and label of the configured navigation bar item.
 *
 * The hook must sit at the renderer call: the label switch's internal jump target is the
 * conversion instruction, so any earlier insertion is skipped by every case but the fall-through
 * one. The label is therefore replaced after localization instead of via its resource id.
 *
 * The receiver cannot be read at the render call either: the compiler reuses parameter registers
 * for the icon and label there, so it is preserved in an unused local at method entry.
 */
private fun NavBarItemContentTarget.injectReplacementOverride(tabDataConstructor: MethodReference) {
    if (tabDataConstructor.parameterTypes.any { it == "J" || it == "D" }) {
        throw PatchException("NewX tab data replacement does not support wide parameters")
    }

    val paramTypes = tabDataConstructor.parameterTypes.map(CharSequence::toString)
    method.insertHook(
        index = rendererCallIndex,
        excludedRegisters = listOf(iconRegister, labelRegister, tabDataValueRegister, navigationRegister),
        // The label switch jumps straight at the renderer call, so every case has to run the hook.
        relocateBranchTargets = true,
    ) {
        val instanceRegister = scratchRegister()
        val workRegister = scratchRegister()

        // Captured content keeps its receiver in a high local; direct content keeps the tab itself.
        move(workRegister, navigationRegister, OBJECT_DESCRIPTOR)
        navigationField?.let { iget(workRegister, workRegister, it) }
        invokeStatic(methodReference(OVERRIDE_ICON_DESCRIPTOR), workRegister, iconRegister)
        moveResult(workRegister, iconType)
        checkCast(workRegister, iconType)
        move(iconRegister, workRegister, OBJECT_DESCRIPTOR)

        move(workRegister, navigationRegister, OBJECT_DESCRIPTOR)
        navigationField?.let { iget(workRegister, workRegister, it) }
        invokeStatic(methodReference(OVERRIDE_LABEL_DESCRIPTOR), workRegister, labelRegister)
        moveResult(labelRegister, STRING_DESCRIPTOR)

        move(workRegister, navigationRegister, OBJECT_DESCRIPTOR)
        navigationField?.let { iget(workRegister, workRegister, it) }
        invokeStatic(methodReference(SHOULD_CLEAR_BADGE_DESCRIPTOR), workRegister)
        moveResult(workRegister, "Z")
        ifEqz(workRegister, Target.Original)

        newInstance(instanceRegister, tabDataConstructor.definingClass)
        constInt(workRegister, 0)
        invokeDirect(
            tabDataConstructor,
            instanceRegister,
            *IntArray(paramTypes.size) { workRegister },
        )
        move(tabDataValueRegister, instanceRegister, OBJECT_DESCRIPTOR)
    }

    // Preserve the receiver before the compiler reuses the parameter registers for the icon and
    // the resolved label. Inserted last so the renderer call index above stayed valid.
    if (navigationField != null) {
        method.insertHook(index = 0, relocateBranchTargets = false) {
            move(navigationRegister, method.p0Register, OBJECT_DESCRIPTOR)
        }
    }
}

/**
 * Item-model destination: the single item class whose title mapper branch loads the
 * destination title (or its alternate), with that item's static icon.
 */
private fun resolveItemNavBarDestination(
    spec: NavBarDestinationSpec,
    model: DrawerItemModel,
): ResolvedNavBarDestination? {
    val primaryTitleResourceId =
        if (hasResourceId(ResourceType.STRING, spec.titleResourceName)) {
            resourceId(ResourceType.STRING, spec.titleResourceName)
        } else {
            null
        }
    val alternateTitleResourceId =
        spec.alternateTitleResourceName
            ?.takeIf { hasResourceId(ResourceType.STRING, it) }
            ?.let { resourceId(ResourceType.STRING, it) }
    val titleResourceId =
        primaryTitleResourceId
            ?: alternateTitleResourceId
            ?: throw PatchException(
                "NewX required navigation destination title resource is missing: ${spec.titleResourceName}",
            )
    val titleResourceIds = listOfNotNull(primaryTitleResourceId, alternateTitleResourceId).map(Long::toInt).distinct()
    val branches = titleResourceIds.flatMap(model::branchesWithTitle).distinctBy { it.itemType }
    if (branches.isEmpty()) {
        val nested = titleResourceIds.flatMap(model::branchesWithNestedTitle).distinctBy { it.itemType }
        // Builds with a native History row no longer expose a separate Bookmarks drawer action.
        if (spec.id == "BOOKMARKS" && nested.isEmpty() && hasResourceId(ResourceType.STRING, "drawer_history_title") &&
            model.branchesWithTitle(resourceId(ResourceType.STRING, "drawer_history_title").toInt()).size == 1
        ) return null
        throw PatchException(
            "NewX drawer item for ${spec.titleResourceName} is not dispatched by its own class" +
                (if (nested.isEmpty()) "" else "; it is nested in ${nested.joinToString { it.itemType }}") +
                ", so its click cannot be attributed to one destination",
        )
    }
    val branch = requireExactlyOne("NewX drawer item for ${spec.titleResourceName}", branches) { it.itemType }
    val iconField =
        branch.iconField
            ?: throw PatchException("NewX drawer item ${branch.itemType} for ${spec.titleResourceName} has no static icon")
    return ResolvedNavBarDestination(
        spec = spec,
        titleResourceId = titleResourceId,
        iconField = iconField,
        itemType = branch.itemType,
    )
}

/**
 * Captures (item, click) at the item renderer entry. The extension maps the item class to the
 * registered destinations. Entry registers are all free, so four-bit scratch registers suffice
 * for the non-range invoke.
 */
private fun injectItemClickCapture(model: DrawerItemModel) {
    val method = model.itemRenderer.mutableMethod()
    val parameterWidths = method.parameterTypes.map { if (it == "J" || it == "D") 2 else 1 }
    val firstParameterRegister = method.p0Register
    val itemRegister = firstParameterRegister + parameterWidths.take(model.itemParameterIndex).sum()
    val clickRegister = firstParameterRegister + parameterWidths.take(model.clickParameterIndex).sum()
    method.insertHook(
        index = 0,
        excludedRegisters = listOf(itemRegister, clickRegister),
        relocateBranchTargets = false,
    ) {
        val item = scratchRegister(RegisterLimit.FOUR_BIT)
        val click = scratchRegister(RegisterLimit.FOUR_BIT)
        move(item, itemRegister, OBJECT_DESCRIPTOR)
        move(click, clickRegister, FUNCTION0_DESCRIPTOR)
        invokeStatic(methodReference(CAPTURE_ITEM_CLICK_DESCRIPTOR), item, click)
    }
}

private fun injectSettingsRegistrations(
    destinations: List<ResolvedNavBarDestination>,
    destinationEventFields: Map<String, FieldReference>,
    tabIconFields: Map<String, FieldReference>,
    iconDrawables: Map<String, Int>,
) {
    val registerDestination = methodReference(REGISTER_DESTINATION_DESCRIPTOR)
    val registerTab = methodReference(REGISTER_TAB_DESCRIPTOR)
    val registerDestinationItem = methodReference(REGISTER_DESTINATION_ITEM_DESCRIPTOR)
    val registerDestinationEvent = methodReference(REGISTER_DESTINATION_EVENT_DESCRIPTOR)
    SettingsRegistrationState.inject {
        destinations.forEach { destination ->
            constString(0, destination.spec.id)
            constInt(1, destination.titleResourceId.toInt())
            sget(2, destination.iconField)
            constInt(3, iconDrawables.getValue(destination.iconField.toString()))
            invokeStatic(registerDestination, 0, 1, 2, 3)
            constString(0, destination.spec.id)
            constString(1, destination.itemType.toJavaClassName())
            invokeStatic(registerDestinationItem, 0, 1)
            destinationEventFields[destination.spec.id]?.let { eventField ->
                constString(0, destination.spec.id)
                sget(1, eventField)
                invokeStatic(registerDestinationEvent, 0, 1)
            }
        }
        NAV_BAR_NATIVE_TAB_OPTIONS.forEach { (name, labelResourceName) ->
            constString(0, name)
            constInt(1, iconDrawables.getValue(tabIconFields.getValue(name).toString()))
            constString(2, labelResourceName)
            invokeStatic(registerTab, 0, 1, 2)
        }
        invokeStatic(methodReference(APPLY_FEATURE_FLAG_OVERRIDES_DESCRIPTOR))
    }
}

/**
 * Resolves the main landing component's drawer-event dispatch method (which takes the sealed
 * landing event hierarchy and dispatches singleton drawer item destinations) so replaced nav bar
 * tabs can navigate immediately on cold start before the drawer is ever opened.
 */
internal fun resolveLandingEventDispatch(
    landingClasses: List<ClassDef>,
    destinationItemTypes: Map<String, String>,
): ResolvedLandingEventDispatch {
    val requiredCoreIds =
        CORE_LANDING_DESTINATION_IDS.filter { it in destinationItemTypes }
    val bookmarksOrHistoryIds =
        BOOKMARKS_OR_HISTORY_IDS.filter { it in destinationItemTypes }
    if (requiredCoreIds.isEmpty() && bookmarksOrHistoryIds.isEmpty()) {
        throw PatchException("NewX landing event dispatch has no core navigation destinations to match")
    }

    val candidates = mutableListOf<ResolvedLandingEventDispatch>()
    landingClasses.forEach { classDef ->
        if (!classDef.type.startsWith(LANDING_SCOPE) ||
            AccessFlags.INTERFACE.isSet(classDef.accessFlags) ||
            AccessFlags.ABSTRACT.isSet(classDef.accessFlags)
        ) {
            return@forEach
        }
        classDef.methods.forEach { method ->
            if (method.implementation == null ||
                method.name == "<init>" ||
                AccessFlags.STATIC.isSet(method.accessFlags) ||
                AccessFlags.PRIVATE.isSet(method.accessFlags) ||
                method.returnType != "V" ||
                method.parameterTypes.size != 1
            ) {
                return@forEach
            }
            val eventParamType = method.parameterTypes[0].toString()
            if (!eventParamType.startsWith(LANDING_API_SCOPE)) return@forEach

            val singletonsByType = extractLandingEventSingletons(method)
            if (singletonsByType.isEmpty()) return@forEach

            val matchedDestinations = linkedMapOf<String, FieldReference>()
            destinationItemTypes.forEach { (destinationId, itemType) ->
                singletonsByType[itemType]?.let { field ->
                    matchedDestinations[destinationId] = field
                }
            }

            val hasAllCore = requiredCoreIds.all { it in matchedDestinations }
            val hasBookmarksOrHistory =
                bookmarksOrHistoryIds.isEmpty() || bookmarksOrHistoryIds.any { it in matchedDestinations }
            if (!hasAllCore || !hasBookmarksOrHistory) return@forEach

            candidates +=
                ResolvedLandingEventDispatch(
                    componentClass = classDef.type,
                    dispatchMethod =
                        ImmutableMethodReference(
                            classDef.type,
                            method.name,
                            listOf(eventParamType),
                            "V",
                        ),
                    eventParameterType = eventParamType,
                    destinationEventFields = matchedDestinations,
                )
        }
    }

    return requireExactlyOne("NewX landing drawer event dispatcher", candidates) {
        it.dispatchMethod.toString()
    }
}

/**
 * Extracts static singleton fields (`X->f:X`) compared against the single event parameter of a
 * landing event dispatcher via `Intrinsics.areEqual` or reference equality (`if-eq`/`if-ne`).
 */
internal fun extractLandingEventSingletons(method: Method): Map<String, FieldReference> {
    val implementation = method.implementation ?: return emptyMap()
    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.parameterTypes.size != 1) {
        return emptyMap()
    }
    val code = implementation.instructions.toList()
    val paramWidth = if (method.parameterTypes[0].toString() in setOf("J", "D")) 2 else 1
    val eventParamRegister = implementation.registerCount - paramWidth
    val fieldsByType = linkedMapOf<String, MutableSet<FieldReference>>()

    val sgetObjectIndices = buildList {
        code.forEachIndexed { idx, insn ->
            if (insn.opcode == Opcode.SGET_OBJECT) add(idx)
        }
    }
    code.forEachIndexed { index, instruction ->
        val singletonRegister: Int =
            when (instruction.opcode) {
                Opcode.INVOKE_STATIC -> {
                    val ref = instruction.getReference<MethodReference>() ?: return@forEachIndexed
                    if (ref.toSmaliDescriptor() != INTRINSICS_ARE_EQUAL_DESCRIPTOR) return@forEachIndexed
                    val operands = instruction.registersUsed
                    if (operands.size != 2) return@forEachIndexed
                    val (op0, op1) = operands
                    val aIsParam = method.provesParameterValue(index, op0, eventParamRegister)
                    val bIsParam = method.provesParameterValue(index, op1, eventParamRegister)
                    when {
                        aIsParam && !bIsParam -> op1
                        bIsParam && !aIsParam -> op0
                        else -> return@forEachIndexed
                    }
                }
                Opcode.IF_EQ, Opcode.IF_NE -> {
                    val cmp = instruction as TwoRegisterInstruction
                    val aIsParam = method.provesParameterValue(index, cmp.registerA, eventParamRegister)
                    val bIsParam = method.provesParameterValue(index, cmp.registerB, eventParamRegister)
                    when {
                        aIsParam && !bIsParam -> cmp.registerB
                        bIsParam && !aIsParam -> cmp.registerA
                        else -> return@forEachIndexed
                    }
                }
                else -> return@forEachIndexed
            }

        val writerFields = mutableListOf<FieldReference>()
        for (previous in sgetObjectIndices) {
            val candidate = code[previous]
            if (method.provesValueFromInstruction(
                    previous,
                    (candidate as OneRegisterInstruction).registerA,
                    index,
                    singletonRegister,
                )
            ) {
                candidate.getReference<FieldReference>()?.let { writerFields += it }
            }
        }
        if (writerFields.size != 1) return@forEachIndexed
        for (field in writerFields) {
            if (field.definingClass == field.type) {
                fieldsByType.getOrPut(field.type) { linkedSetOf() } += field
            }
        }
    }

    val resolved = linkedMapOf<String, FieldReference>()
    fieldsByType.forEach { (type, fields) ->
        val unique = fields.distinctBy(FieldReference::toString)
        if (unique.size != 1) return@forEach
        for (field in unique) {
            resolved[type] = field
        }
    }
    return resolved
}

private fun installColdStartLandingDispatch(dispatch: ResolvedLandingEventDispatch) {
    val componentClass = mutableClassDefBy(dispatch.componentClass)
    ensurePublicClass(componentClass)
    ensurePublicClass(mutableClassDefBy(dispatch.eventParameterType))
    val dispatchMethod =
        requireExactlyOne(
            "NewX landing event dispatch method ${dispatch.dispatchMethod}",
            componentClass.methods.filter { method ->
                method.name == dispatch.dispatchMethod.name &&
                    method.parameterDescriptors() == listOf(dispatch.eventParameterType) &&
                    method.returnType == "V"
            },
        )
    ensurePublicMethod(dispatchMethod)
    dispatch.destinationEventFields.values
        .distinctBy(FieldReference::toString)
        .forEach { field ->
            val owner = mutableClassDefBy(field.definingClass)
            ensurePublicClass(owner)
            ensurePublicField(owner, field)
        }

    hookLandingComponentCapture(componentClass)
    patchDispatchLandingEventBridge(
        mutableClassDefBy(NAV_BAR_REPLACEMENT_DESCRIPTOR),
        dispatch,
    )
}

/**
 * Captures the landing component immediately after `super.<init>()` in every primary constructor
 * so the instance is initialized, its receiver register is provably live, and it is stored as a
 * weak reference before the drawer is ever opened.
 */
internal fun hookLandingComponentCapture(componentClass: MutableClass) {
    val superclass =
        componentClass.superclass
            ?: throw PatchException("NewX landing component ${componentClass.type} has no superclass")
    var hookedConstructors = 0
    componentClass.methods.forEach { method ->
        if (method.name != "<init>" || method.implementation == null) return@forEach
        val code = method.instructions.toList()
        val superCalls =
            code.indices.filter { index ->
                val instruction = code[index]
                if (instruction.opcode != Opcode.INVOKE_DIRECT &&
                    instruction.opcode != Opcode.INVOKE_DIRECT_RANGE
                ) {
                    return@filter false
                }
                val ref = instruction.getReference<MethodReference>() ?: return@filter false
                if (ref.name != "<init>" || ref.definingClass != superclass) return@filter false
                val receiver = instruction.registersUsed.firstOrNull() ?: return@filter false
                method.provesParameterValue(index, receiver, method.p0Register)
            }
        if (superCalls.isEmpty()) return@forEach
        val superCallIndex =
            requireExactlyOne("NewX landing component super.<init>() in $method", superCalls)
        val receiver =
            code[superCallIndex].registersUsed.firstOrNull()
                ?: throw PatchException("NewX landing component super.<init>() has no receiver in $method")
        method.insertHook(
            index = superCallIndex + 1,
            excludedRegisters = listOf(receiver),
            relocateBranchTargets = true,
        ) {
            invokeStatic(methodReference(CAPTURE_LANDING_COMPONENT_DESCRIPTOR), receiver)
        }
        hookedConstructors++
    }
    if (hookedConstructors == 0) {
        throw PatchException("NewX landing component ${componentClass.type} has no primary constructor")
    }
}

/**
 * Replaces `NavBarReplacement.dispatchLandingEvent(Object, Object)` with direct casts and a
 * virtual invoke to the resolved landing component's event dispatcher.
 */
internal fun patchDispatchLandingEventBridge(
    replacementClass: MutableClass,
    dispatch: ResolvedLandingEventDispatch,
) {
    val placeholder =
        requireExactlyOne(
            "NewX NavBarReplacement.$DISPATCH_LANDING_EVENT_NAME placeholder",
            replacementClass.methods.filter { method ->
                method.name == DISPATCH_LANDING_EVENT_NAME &&
                    method.parameterDescriptors() == listOf(OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR) &&
                    method.returnType == "V"
            },
        )
    val implementation =
        MethodImplementationBuilder(4).apply {
            addInstruction("return-void".toInstruction())
        }.methodImplementation
    val bridge =
        MutableMethod(
            ImmutableMethod(
                replacementClass.type,
                DISPATCH_LANDING_EVENT_NAME,
                listOf(
                    ImmutableMethodParameter(OBJECT_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter(OBJECT_DESCRIPTOR, emptySet(), null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                implementation,
            ),
        )
    val bridgeImpl =
        bridge.implementation
            ?: throw PatchException("NewX NavBarReplacement.$DISPATCH_LANDING_EVENT_NAME bridge has no implementation")
    bridgeImpl.removeInstruction(bridgeImpl.instructions.lastIndex)

    val componentParam = bridge.p0Register
    val eventParam = bridge.p0Register + 1
    bridge.insertHook(index = 0, relocateBranchTargets = false) {
        ifEqz(componentParam, Target.Local("done"))
        ifEqz(eventParam, Target.Local("done"))
        move(0, componentParam, OBJECT_DESCRIPTOR)
        checkCast(0, dispatch.componentClass)
        move(1, eventParam, OBJECT_DESCRIPTOR)
        checkCast(1, dispatch.eventParameterType)
        invokeVirtual(dispatch.dispatchMethod, 0, 1)
        label("done")
        returnVoid()
    }

    replacementClass.methods.remove(placeholder)
    replacementClass.methods.add(bridge)
}

private fun ensurePublicClass(classDef: MutableClass) {
    if (!AccessFlags.PUBLIC.isSet(classDef.accessFlags)) {
        classDef.accessFlags =
            (classDef.accessFlags and AccessFlags.PRIVATE.value.inv() and AccessFlags.PROTECTED.value.inv()) or
                AccessFlags.PUBLIC.value
    }
}

private fun ensurePublicMethod(method: MutableMethod) {
    if (AccessFlags.PRIVATE.isSet(method.accessFlags)) {
        throw PatchException("Cannot expose private method as virtual: $method")
    }
    if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) {
        method.accessFlags =
            (method.accessFlags and AccessFlags.PRIVATE.value.inv() and AccessFlags.PROTECTED.value.inv()) or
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

internal fun resolveIconDrawables(fields: Collection<FieldReference>): Map<String, Int> {
    val drawables = mutableMapOf<String, Int>()
    fields.groupBy { field -> field.definingClass }.forEach { (classType, classFields) ->
        val iconClass = mutableClassDefBy(classType)
        val initializers =
            iconClass.methods.filter { method ->
                method.name == "<clinit>" && method.parameterTypes.isEmpty() && method.returnType == "V"
            }
        val initializer =
            requireExactlyOne("NewX icon initializer for $classType", initializers) { it.toString() }
        val iconTypes = classFields.map { field -> field.type }.distinct()
        val iconType = requireExactlyOne("NewX icon type for $classType", iconTypes)
        val available = initializer.resolveIconDrawableMap(iconType)
        classFields.forEach { field ->
            drawables[field.toString()] =
                available[field.toString()]
                    ?: throw PatchException("NewX icon drawable was not resolved for $field")
        }
    }
    return drawables
}

/** Maps each resolved static icon field to its drawable resource id. */
internal fun MutableMethod.resolveIconDrawableMap(iconType: String): Map<String, Int> {
    val drawables = linkedMapOf<String, Int>()
    var allocationRegister: Int? = null
    var drawableResource: Int? = null
    instructions.forEachIndexed { index, instruction ->
        if (instruction.opcode == Opcode.NEW_INSTANCE &&
            instruction.getReference<TypeReference>()?.toString() == iconType
        ) {
            allocationRegister = (instruction as? OneRegisterInstruction)?.registerA
            drawableResource = null
            return@forEachIndexed
        }
        if (instruction.opcode == Opcode.INVOKE_DIRECT) {
            val reference = instruction.getReference<MethodReference>()
            val registers = instruction.registersUsed
            if (reference?.definingClass == iconType &&
                reference.name == "<init>" &&
                reference.parameterTypes.map { it.toString() } == listOf("I") &&
                registers.size == 2 &&
                registers[0] == allocationRegister
            ) {
                drawableResource = instructions.resolveIntegerLiteralOnCurrentPath(index, registers[1])
            }
            return@forEachIndexed
        }
        if (instruction.opcode != Opcode.SPUT_OBJECT) return@forEachIndexed
        val field = instruction.getReference<FieldReference>()
        val register = (instruction as? OneRegisterInstruction)?.registerA
        val resource = drawableResource
        if (field != null && register != null && resource != null &&
            field.type == iconType && register == allocationRegister
        ) {
            drawables[field.toString()] = resource
            allocationRegister = null
            drawableResource = null
        }
    }
    return drawables
}

