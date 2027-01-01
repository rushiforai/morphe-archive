package app.prism.integration.twitter.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.function.Supplier

private const val PRISM_EXTENSION = "extensions/prism-twitter.mpe"
private const val REPLACE_GROK = "replace_grok"
private const val DEDICATED = "dedicated"
private const val INLINE_DISABLED = "disabled"
internal const val PRISM_DRAWABLE = "prism_ic_save"
private const val PRISM_SAVED_DRAWABLE = "prism_ic_saved"
private const val PRISM_LABEL = "prism_save_to_prism"
private const val PRISM_EDIT_LABEL = "prism_capture_edit_action"
internal const val OBJECT = "Ljava/lang/Object;"
internal const val COMPOSER = "Landroidx/compose/runtime/Composer;"
internal const val MODIFIER = "Landroidx/compose/ui/Modifier;"

@Suppress("unused")
val inlineGrokPatch = patch(
    name = "Prism inline action",
    description = "Adds Save to Prism to the NewX post action row or share menu.",
    default = false,
) {
    compatibleWith(
        Compatibility(
            name = "NewX",
            packageName = "com.twitter.android",
            apkFileType = ApkFileType.XAPK,
            targets = listOf(
                AppTarget(
                    version = "12.54.3-prod.01",
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 312543001),
                    isExperimental = true,
                    minSdk = 32,
                ),
                AppTarget(
                    version = "12.53.0-prod.01",
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 312530001),
                    isExperimental = true,
                    minSdk = 32,
                ),
            ),
        ),
    )

    val inlinePlacement by stringOption(
        key = "inlineActionPlacement",
        default = REPLACE_GROK,
        values = mapOf(
            "Replace Grok" to REPLACE_GROK,
            "Add dedicated Prism action (experimental)" to DEDICATED,
            "Disabled" to INLINE_DISABLED,
        ),
        title = "Inline action placement",
        description = "Choose where Save to Prism appears in the post action row.",
        required = true,
    ) { it == REPLACE_GROK || it == DEDICATED || it == INLINE_DISABLED }

    val showInShareMenu by booleanOption(
        key = "showInShareMenu",
        default = false,
        title = "Show in share menu",
        description = "Adds Save to Prism alongside the post's native share actions.",
    )

    extendWithAll {
        if (inlinePlacement == INLINE_DISABLED && showInShareMenu != true) return@extendWithAll emptyList()
        listOf(Supplier {
            object {}.javaClass.getResourceAsStream("/$PRISM_EXTENSION")
                ?: throw PatchException("The Prism bundle is missing $PRISM_EXTENSION")
        })
    }

    execute {
        if (inlinePlacement == INLINE_DISABLED && showInShareMenu != true) return@execute

        val inlineEnabled = inlinePlacement != INLINE_DISABLED
        val stockDrawable = resourceId(ResourceType.DRAWABLE, if (inlineEnabled) "ic_vector_grok_icon" else "ic_vector_share")
        val stockLabelId = resourceId(ResourceType.STRING, if (inlineEnabled) "post_option_ask_grok" else "sharesheet_download")
        val prismId = reserveResourceId("drawable", PRISM_DRAWABLE, stockDrawable.toInt())
        val prismLabelId = reserveResourceId("string", PRISM_LABEL, stockLabelId.toInt())
        installPrismResources()
        installPrismCaptureService()

        if (showInShareMenu == true) installPrismShareMenu(prismId, prismLabelId)
        if (!inlineEnabled) return@execute
        val (iconField, constructor) = findNativeDrawable(stockDrawable)
        val renderer = findInlineGrokRenderer(iconField, stockLabelId)
        val matches = renderer.instructionMatches
        val (unit, stockLabel, _, lookup) = matches
        val transition = matches[5].fieldReference
        if (renderer.originalMethod.instructions.count {
                it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>() == transition
            } != 1
        ) {
            throw PatchException("Multiple Grok shared-transition branches in the NewX icon renderer")
        }
        val iconRead = matches[7]
        val renderCall = matches[8]
        val iconRegister = iconRead.getInstruction<OneRegisterInstruction>().registerA
        if (renderCall.getInstruction<RegisterRangeInstruction>().startRegister != iconRegister) {
            throw PatchException("NewX inline Grok icon register does not reach the Compose renderer")
        }

        val labelRegister = stockLabel.getInstruction<OneRegisterInstruction>().registerA
        if (lookup.getInstruction<FiveRegisterInstruction>().registerD != labelRegister) {
            throw PatchException("NewX inline Grok string ID does not reach the Compose string lookup")
        }

        val prismSavedId = reserveResourceId("drawable", PRISM_SAVED_DRAWABLE, stockDrawable.toInt())
        val prismEditLabelId = reserveResourceId("string", PRISM_EDIT_LABEL, stockLabelId.toInt())
        if (inlinePlacement == DEDICATED) {
            installDedicatedInlineAction(
                renderer.originalMethod, lookup.methodReference, renderCall.methodReference, constructor,
                unit.fieldReference, prismId, prismSavedId, prismLabelId, prismEditLabelId,
            )
            return@execute
        }
        val savedState = replaceInlineGrokAction(unit.fieldReference, prismLabelId, prismEditLabelId,
            lookup.methodReference, renderer.originalMethod.definingClass)

        val method = renderer.method
        // Observe saved state inside the icon composition. NewX still applies sizing and tint.
        method.addInstructions(
            iconRead.index + 1,
            """
                sget-boolean t0, $PRISM_ACTION->enabled:Z
                if-eqz t0, :stock_icon
                move-object/from16 t0, p0
                iget-object t0, t0, $savedState
                invoke-static {t0}, $SAVED_POSTS->isSaved($OBJECT)Z
                move-result t0
                if-eqz t0, :prism_unsaved
                const t0, $prismSavedId
                goto :prism_icon
                :prism_unsaved
                const t0, $prismId
                :prism_icon
                new-instance v$iconRegister, ${iconField.type}
                invoke-direct {v$iconRegister, t0}, $constructor
            """,
            ExternalLabel("stock_icon", iconRead.index + 1),
        )
        method.addInstructions(
            lookup.index,
            """
                sget-boolean t0, $PRISM_ACTION->enabled:Z
                if-eqz t0, :stock_label
                const v$labelRegister, $prismLabelId
            """,
            ExternalLabel("stock_label", lookup),
        )
    }

    finalize {
        if (inlinePlacement != INLINE_DISABLED || showInShareMenu == true) {
            installPikoPrismSettings(inlinePlacement?.takeUnless { it == INLINE_DISABLED })
        }
    }
}

internal fun findNativeDrawable(id: Long): Pair<FieldReference, MethodReference> {
    val initializer = Fingerprint(
        definingClass = "Lcom/x/icons/",
        name = "<clinit>",
        returnType = "V",
        parameters = emptyList(),
        filters = listOf(
            opcode(Opcode.NEW_INSTANCE),
            literal(id, location = MatchAfterImmediately()),
            methodCall(
                name = "<init>",
                parameters = listOf("I"),
                returnType = "V",
                opcode = Opcode.INVOKE_DIRECT,
                location = MatchAfterImmediately(),
            ),
            fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterImmediately()),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX icon initializer for drawable 0x${id.toString(16)}")

    val (allocation, resource, initialization, storage) = initializer.instructionMatches
    if (initializer.originalMethod.instructions.count { (it as? NarrowLiteralInstruction)?.narrowLiteral == id.toInt() } != 1) {
        throw PatchException("Multiple NewX icon initializations use drawable 0x${id.toString(16)}")
    }
    val iconField = storage.fieldReference
    val constructor = initialization.methodReference
    val allocationRegister = allocation.getInstruction<OneRegisterInstruction>().registerA
    val invoke = initialization.getInstruction<FiveRegisterInstruction>()
    if (allocation.instruction.getReference<TypeReference>()?.type != iconField.type ||
        constructor.definingClass != iconField.type || invoke.registerC != allocationRegister ||
        invoke.registerD != resource.getInstruction<OneRegisterInstruction>().registerA ||
        storage.getInstruction<OneRegisterInstruction>().registerA != allocationRegister
    ) throw PatchException("NewX drawable initializer does not construct the expected icon object")
    return iconField to constructor
}

private fun installPrismCaptureService() = resourceXml("AndroidManifest.xml").use { manifest ->
    val permissions = manifest.elements("uses-permission").mapNotNull { it.attribute("android:name") }.toSet()
    if (!permissions.containsAll(listOf("android.permission.RECEIVE_BOOT_COMPLETED", "android.permission.ACCESS_NETWORK_STATE"))) {
        throw PatchException("NewX is missing permissions required for persistent, network-constrained Prism jobs")
    }
    val application = manifest.elements("application").singleOrNull()
        ?: throw PatchException("Expected one NewX application in the manifest")
    application.appendChild("service") {
        setAttribute("android:name", "app.prism.integration.twitter.api.PrismCaptureJob")
        setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
        setAttribute("android:exported", "true")
    }
}

private fun findInlineGrokRenderer(iconField: FieldReference, labelId: Long) = Fingerprint(
    definingClass = "Lcom/x/urt/items/notification/",
    name = "invoke",
    isStatic = false,
    parameters = listOf(OBJECT, OBJECT, OBJECT),
    returnType = OBJECT,
    filters = listOf(
        fieldAccess(definingClass = "Lkotlin/Unit;", type = "Lkotlin/Unit;", opcode = Opcode.SGET_OBJECT),
        literal(labelId),
        opcode(Opcode.PACKED_SWITCH),
        methodCall(
            parameters = listOf(COMPOSER, "I"),
            returnType = "Ljava/lang/String;",
            opcode = Opcode.INVOKE_STATIC,
        ),
        fieldAccess(definingClass = "Lcom/x/compose/theme/", type = "J", opcode = Opcode.IGET_WIDE),
        fieldAccess(
            definingClass = "Lcom/x/sharedtransitions/",
            name = "Grok",
            opcode = Opcode.SGET_OBJECT,
        ),
        fieldAccess(
            definingClass = "Landroidx/compose/ui/unit/",
            type = "F",
            opcode = Opcode.IGET,
            location = MatchAfterWithin(12),
        ),
        fieldAccess(iconField, Opcode.SGET_OBJECT, MatchAfterWithin(12)),
        methodCall(
            parameters = listOf(iconField.type, "Ljava/lang/String;", MODIFIER, "J", "Z", COMPOSER, "I", "I"),
            returnType = "V",
            opcodes = listOf(Opcode.INVOKE_STATIC_RANGE),
            location = MatchAfterWithin(8),
        ),
    ),
).matchAllOrNull()?.singleOrNull()
    ?: throw PatchException("Expected one NewX inline Grok icon renderer with the Grok shared transition")

private fun installPrismResources() {
    for (name in listOf(PRISM_DRAWABLE, PRISM_SAVED_DRAWABLE)) {
        val resourcePath = "drawable/$name.xml"
        val drawable = object {}.javaClass.getResourceAsStream("/prism/newx/$resourcePath")
            ?: throw PatchException("The Prism bundle is missing $resourcePath")

        drawable.use { source ->
            val target = resourceFile("res/$resourcePath", copy = false)
            target.parentFile?.mkdirs()
            target.outputStream().use { source.copyTo(it) }
        }
    }
    val labels = object {}.javaClass.getResourceAsStream("/prism/newx/values/prism_capture.xml")
        ?: throw PatchException("The Prism bundle is missing its capture labels")
    labels.use { readXml(it) }.use { source ->
        resourceXml("res/values/strings.xml").use { strings ->
            source.root.children.forEach { strings.root.appendCopy(it) }
        }
    }
}

private fun reserveResourceId(type: String, name: String, stockId: Int): Int =
    resourceXml("res/values/public.xml").use { publicXml ->
        // Declare the ID before Morphe encodes resources so the bytecode can use it.
        val entries = publicXml.elements("public").filter { it.attribute("type") == type }
        if (entries.any { it.attribute("name") == name }) {
            throw PatchException("NewX already defines $type/$name")
        }
        val lastId = entries.maxOfOrNull {
            it.attribute("id")?.removePrefix("0x")?.toIntOrNull(16)
                ?: throw PatchException("Could not read a NewX $type ID from public.xml")
        } ?: throw PatchException("NewX public.xml has no $type IDs")
        val nextId = lastId + 1
        if (nextId ushr 16 != stockId ushr 16) {
            throw PatchException("Could not allocate $type/$name in the NewX resource table")
        }
        publicXml.root.appendChild("public") {
            setAttribute("type", type)
            setAttribute("name", name)
            setAttribute("id", "0x${nextId.toString(16)}")
        }
        nextId
    }
