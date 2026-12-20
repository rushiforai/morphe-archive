package app.bin0culars.patches.reddit.layout.snapscroll

import app.bin0culars.patches.reddit.layout.volumekeynav.fillBridge
import app.bin0culars.patches.reddit.layout.volumekeynav.volumeKeyCommentNavPatch
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.FEED_REFRESH
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SNAP_EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/SnapFeedScrollPatch;"
private const val SNAP_FLING_LAMBDA_CLASS =
    "Landroidx/compose/foundation/gestures/snapping/SnapFlingBehavior\$performFling\$1;"
private const val DEFAULT_FLING_LAMBDA_CLASS =
    "Landroidx/compose/foundation/gestures/DefaultFlingBehavior\$performFling\$2;"

@Suppress("unused")
val snapFeedScrollPatch = patch(
    name = "Snap feed scrolling",
    description = "Each flick on the feed glides to the next or previous post. Turn it on in Settings → bin0culars mods.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(PatchCategory.FEED)
    dependsOn(binocularsModsSettingsPatch, volumeKeyCommentNavPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Phase 1 (read-only): resolve all types, fields, and instructions before any mutation.
        val flingOriginalMethod = FlingAnimationInvokeSuspendFingerprint.originalMethod
        val flingInstructions = flingOriginalMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Missing implementation for ${flingOriginalMethod.name}")
        val flingInvokeIndex = flingInstructions.indexOfFirst { instr ->
            instr.opcode == Opcode.INVOKE_INTERFACE &&
                ((instr as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.returnType == "Ljava/lang/Object;" &&
                        ref.parameterTypes.size == 3 &&
                        ref.parameterTypes[0].toString().startsWith("L") &&
                        ref.parameterTypes[1].toString() == "F" &&
                        ref.parameterTypes[2].toString().startsWith("L")
                } == true
        }
        if (flingInvokeIndex == -1) {
            throw PatchException("Could not find performFling invoke-interface in ${flingOriginalMethod.name}")
        }
        val flingInvokeInstr = flingInstructions[flingInvokeIndex] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected performFling instruction format in ${flingOriginalMethod.name}")
        val flingInvokeRef = (flingInstructions[flingInvokeIndex] as ReferenceInstruction).reference as MethodReference
        val behaviorReg = flingInvokeInstr.registerC
        val floatReg = flingInvokeInstr.registerE
        val lambdaReg = flingInvokeInstr.registerF
        if (behaviorReg >= 16 || floatReg >= 16 || lambdaReg >= 16) {
            throw PatchException(
                "Registers out of range in ${flingOriginalMethod.name}: behavior=v$behaviorReg, float=v$floatReg, lambda=v$lambdaReg",
            )
        }

        val lambdaClass = FlingAnimationInvokeSuspendFingerprint.classDef
        val lambdaType = lambdaClass.type
        val this0Field = lambdaClass.fields.firstOrNull { it.name == "this\$0" }
            ?: throw PatchException("Could not find this\$0 field in $lambdaType")
        val scrollingLogicType = this0Field.type
        val this0FieldRef = "$lambdaType->${this0Field.name}:$scrollingLogicType"

        val scrollingLogicClass = classDefBy(scrollingLogicType)
        val scrollingLogicInit = scrollingLogicClass.methods.firstOrNull { method ->
            method.name == "<init>" &&
                !AccessFlags.SYNTHETIC.isSet(method.accessFlags) &&
                method.parameterTypes.isNotEmpty() &&
                method.implementation != null
        } ?: throw PatchException("Could not find <init> in $scrollingLogicType")
        val firstParamReg = scrollingLogicInit.p0Register + 1
        val stateField = scrollingLogicInit.implementation!!.instructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .firstOrNull { instr ->
                val twoReg = instr as? TwoRegisterInstruction ?: return@firstOrNull false
                val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstOrNull false
                twoReg.registerA == firstParamReg && ref.definingClass == scrollingLogicType
            }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("Could not find scrollable state field in $scrollingLogicType.<init>")
        val stateFieldRef = "$scrollingLogicType->${stateField.name}:${stateField.type}"

        val snapPerformFlingClass = classDefByOrNull(SNAP_FLING_LAMBDA_CLASS)
            ?: throw PatchException("Could not find $SNAP_FLING_LAMBDA_CLASS")
        val snapFlingType = snapPerformFlingClass.fields.firstOrNull { it.name == "this\$0" }?.type
            ?: throw PatchException("Could not find this\$0 field in $SNAP_FLING_LAMBDA_CLASS")
        val snapFlingClass = classDefBy(snapFlingType)
        val snapFlingInits = snapFlingClass.methods.filter { method ->
            method.name == "<init>" &&
                !AccessFlags.SYNTHETIC.isSet(method.accessFlags) &&
                method.parameterTypes.size == 3
        }
        val snapFlingInit = snapFlingInits.singleOrNull()
            ?: throw PatchException("Expected single 3-arg <init> in $snapFlingType, found ${snapFlingInits.size}")
        val providerIface = snapFlingInit.parameterTypes[0].toString()
        val decayIface = snapFlingInit.parameterTypes[1].toString()
        val snapSpecIface = snapFlingInit.parameterTypes[2].toString()

        val defaultPerformFlingClass = classDefByOrNull(DEFAULT_FLING_LAMBDA_CLASS)
            ?: throw PatchException("Could not find $DEFAULT_FLING_LAMBDA_CLASS")
        val defaultFlingType = defaultPerformFlingClass.fields.firstOrNull { it.name == "this\$0" }?.type
            ?: throw PatchException("Could not find this\$0 field in $DEFAULT_FLING_LAMBDA_CLASS")
        val defaultFlingClass = classDefBy(defaultFlingType)
        val decayFields = defaultFlingClass.instanceFields.filter { it.type == decayIface }.toList()
        val decayField = decayFields.singleOrNull()
            ?: throw PatchException("Expected single $decayIface field in $defaultFlingType, found ${decayFields.size}")
        val decayFieldRef = "$defaultFlingType->${decayField.name}:${decayField.type}"

        val springSpecParams = listOf("F", "F", "Ljava/lang/Object;")
        val springSpecMatches = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            val hasInit = classDef.directMethods.any { method ->
                method.name == "<init>" &&
                    method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == springSpecParams
            }
            if (!hasInit) return@classDefForEach
            val fieldTypes = classDef.instanceFields.map { it.type }
            if (fieldTypes.size != 3 ||
                fieldTypes.count { it == "F" } != 2 ||
                fieldTypes.count { it == "Ljava/lang/Object;" } != 1
            ) {
                return@classDefForEach
            }
            val implementsSnapSpec = classDef.interfaces.any { iface ->
                iface == snapSpecIface ||
                    classDefByOrNull(iface)?.interfaces?.contains(snapSpecIface) == true
            }
            if (implementsSnapSpec) {
                springSpecMatches.add(classDef)
            }
        }
        val springSpecType = springSpecMatches.singleOrNull()?.type
            ?: throw PatchException(
                "Expected single SpringSpec class for $snapSpecIface, found ${springSpecMatches.size}",
            )

        // Phase 2: apply all bytecode and resource mutations after classDefForEach completes.
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "snap_feed_scroll",
                section = BinocularsModsSection.FEED,
                title = "Snap scrolling: one post per flick",
                summary = "Each flick glides to the top of the next or previous post. Slow drags scroll as usual. Not in the tablet grid feed.",
                aiHint = "Lock scrolling so each swipe lands cleanly on the next card",
                default = false,
                group = FEED_REFRESH,
            ),
        )

        FlingAnimationInvokeSuspendFingerprint.method.addInstructions(
            flingInvokeIndex,
            """
                invoke-static { v$lambdaReg, v$behaviorReg, v$floatReg }, $SNAP_EXTENSION_CLASS->adjustFlingBehavior(Ljava/lang/Object;Ljava/lang/Object;F)Ljava/lang/Object;
                move-result-object v$behaviorReg
                check-cast v$behaviorReg, ${flingInvokeRef.definingClass}
            """.trimIndent(),
        )

        ensurePublicClass(lambdaType)
        ensurePublicField(lambdaType, this0Field.name, scrollingLogicType)
        ensurePublicClass(scrollingLogicType)
        ensurePublicField(scrollingLogicType, stateField.name, stateField.type)
        ensurePublicClass(providerIface)
        ensurePublicClass(defaultFlingType)
        ensurePublicField(defaultFlingType, decayField.name, decayField.type)
        ensurePublicClass(springSpecType)
        ensurePublicInit(springSpecType, springSpecParams)
        ensurePublicClass(snapFlingType)
        ensurePublicInit(snapFlingType, listOf(providerIface, decayIface, snapSpecIface))

        fillBridge(
            "flingScrollableState",
            locals = 1,
            smali = """
                check-cast p0, $lambdaType
                iget-object v0, p0, $this0FieldRef
                iget-object v0, v0, $stateFieldRef
                return-object v0
            """,
            extensionClass = SNAP_EXTENSION_CLASS,
        )

        fillBridge(
            "snapProviderInterface",
            locals = 1,
            smali = """
                const-class v0, $providerIface
                return-object v0
            """,
            extensionClass = SNAP_EXTENSION_CLASS,
        )

        fillBridge(
            "isDefaultFling",
            locals = 1,
            smali = """
                instance-of v0, p0, $defaultFlingType
                return v0
            """,
            extensionClass = SNAP_EXTENSION_CLASS,
        )

        fillBridge(
            "newSnapFling",
            locals = 3,
            smali = """
                check-cast p0, $providerIface
                check-cast p1, $defaultFlingType
                iget-object v0, p1, $decayFieldRef
                new-instance v1, $springSpecType
                const/4 v2, 0x0
                invoke-direct { v1, p2, p3, v2 }, $springSpecType-><init>(FFLjava/lang/Object;)V
                new-instance v2, $snapFlingType
                invoke-direct { v2, p0, v0, v1 }, $snapFlingType-><init>($providerIface$decayIface$snapSpecIface)V
                return-object v2
            """,
            extensionClass = SNAP_EXTENSION_CLASS,
        )

        val extensionClassDef = mutableClassDefBy(SNAP_EXTENSION_CLASS)
        for (bridgeName in listOf("flingScrollableState", "snapProviderInterface", "isDefaultFling", "newSnapFling")) {
            val bridgeMethod = extensionClassDef.methods.firstOrNull { it.name == bridgeName }
                ?: throw PatchException("Bridge $bridgeName was not filled")
            val instructions = bridgeMethod.implementation?.instructions?.toList().orEmpty()
            // Stubs start with const/4 v0, 0x0; filled snapProviderInterface/isDefaultFling are also 2 instructions.
            if (instructions.isEmpty() || instructions.first().opcode == Opcode.CONST_4) {
                throw PatchException("Bridge $bridgeName was not filled")
            }
        }
    }
}

private fun ensurePublicClass(type: String) {
    val classDef = classDefBy(type)
    if (!AccessFlags.PUBLIC.isSet(classDef.accessFlags)) {
        val mutable = mutableClassDefBy(type)
        mutable.accessFlags = makePublic(mutable.accessFlags)
    }
}

private fun ensurePublicField(type: String, name: String, fieldType: String) {
    val field = classDefBy(type).fields.firstOrNull { it.name == name && it.type == fieldType }
        ?: throw PatchException("Could not find field $name:$fieldType in $type")
    if (!AccessFlags.PUBLIC.isSet(field.accessFlags)) {
        val mutableField = mutableClassDefBy(type).fields.firstOrNull {
            it.name == name && it.type == fieldType
        } ?: throw PatchException("Could not find mutable field $name:$fieldType in $type")
        mutableField.accessFlags = makePublic(mutableField.accessFlags)
    }
}

private fun ensurePublicInit(type: String, paramTypes: List<String>) {
    val method = classDefBy(type).directMethods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == paramTypes
    } ?: throw PatchException("Could not find <init>(${paramTypes.joinToString("")}) in $type")
    if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) {
        val mutableMethod = mutableClassDefBy(type).directMethods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == paramTypes
        } ?: throw PatchException("Could not find mutable <init> in $type")
        mutableMethod.accessFlags = makePublic(mutableMethod.accessFlags)
    }
}

private fun makePublic(accessFlags: Int): Int =
    (accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or AccessFlags.PUBLIC.value
