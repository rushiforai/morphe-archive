package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
private const val MOD_SETTINGS =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModSettings;"
private const val SCREEN_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModsSettingsScreen;"
private const val HOME_ENTRY_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModsHomeEntry;"
private const val HOME_ENTRY_PREFERENCE_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModsHomeEntry\$Preference;"
private const val HOME_ENTRY_GROUP_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModsHomeEntry\$PreferenceGroup;"

private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val PREFERENCE_GROUP = "Landroidx/preference/PreferenceGroup;"
private const val PREFERENCE_SCREEN = "Landroidx/preference/PreferenceScreen;"
private const val HOME_SCREEN_FRAGMENT = "Lcom/touchtype/materialsettingsx/HomeScreenFragment;"
private const val KEYBOARD_SERVICE = "Lcom/touchtype/KeyboardService;"

// The Mods screen's host: a plain Activity SwiftKey declares but never shows (see ModsSettingsScreen).
// A manifest entry of our own would need the resources decoded.
private object HostActivityOnCreate : Fingerprint(
    definingClass = "Lcom/touchtype/installer/none/NoInstaller;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private fun fieldReferenceOf(instruction: Instruction): FieldReference? =
    (instruction as? ReferenceInstruction)?.reference as? FieldReference

private fun methodReferenceOf(instruction: Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

private fun MutableClass.addAccessor(
    name: String,
    parameterTypes: List<String>,
    returnType: String,
    registers: Int,
    smali: String,
) {
    val method = MutableMethod(
        ImmutableMethod(
            type,
            name,
            parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ),
    ).apply { addInstructions(0, smali) }
    methods.add(method)
}

/**
 * Adds the "Mods" settings screen. The screen itself is built by the extension from platform
 * widgets; this patch only rewires the host activity and the home settings list.
 */
/**
 * Removes the opaque IconBackground plate behind the splash logo in ContainerSplash
 * so Android 12+ / OriginOS dark mode doesn't draw a solid black square behind the SwiftKey icon.
 */
private val fixSplashIconBackgroundPatch = resourcePatch {
    compatibleWith(swiftKeyCompatibility)

    execute {
        for (path in listOf("res/values/styles.xml", "res/values-v31/styles.xml")) {
            val file = get(path)
            if (!file.exists()) continue
            document(path).use { doc ->
                val styles = doc.getElementsByTagName("style")
                for (i in 0 until styles.length) {
                    val style = styles.item(i) as? org.w3c.dom.Element ?: continue
                    if (style.getAttribute("name") != "ContainerSplash") continue
                    val parent = style.getAttribute("parent")
                    if (parent.endsWith("Theme.SplashScreen.IconBackground")) {
                        style.setAttribute("parent", parent.removeSuffix(".IconBackground"))
                    }
                    val items = style.getElementsByTagName("item")
                    val toRemove = mutableListOf<org.w3c.dom.Element>()
                    for (j in 0 until items.length) {
                        val item = items.item(j) as? org.w3c.dom.Element ?: continue
                        val itemName = item.getAttribute("name")
                        if (itemName == "windowSplashScreenIconBackgroundColor" ||
                            itemName == "android:windowSplashScreenIconBackgroundColor"
                        ) {
                            toRemove += item
                        }
                    }
                    for (item in toRemove) {
                        style.removeChild(item)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val exportModScreensDebugPatch = resourcePatch(
    name = "Debug: export mod screens for ADB",
    description = "Debug-only: sets android:exported=\"true\" on NoInstaller so internal Mod Settings, Theme Studio, and Layout Studio screens can be launched via ADB am start during local testing. Keep disabled in release builds.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            var updated = false
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? org.w3c.dom.Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == "com.touchtype.installer.none.NoInstaller" || name.endsWith(".NoInstaller")) {
                    el.setAttribute("android:exported", "true")
                    updated = true
                    break
                }
            }
            if (!updated) throw PatchException("Could not find NoInstaller activity in AndroidManifest.xml")
        }
    }
}

val modsSettingsScreenPatch = bytecodePatch(
    description = "Adds a mod settings screen to SwiftKey settings: toggles for rainbow swipe trail, key ripple, watermark hints, capital I and two-finger input.",
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(modsToolbarPatch, fixSplashIconBackgroundPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        // Scale only Flow's pending movement thresholds, not tap slop or directional swipes.
        // Resolve structurally across SwiftKey versions (Lxc0/g;->k in 9.13.21.4, Lgd0/j;->m in 9.13.22.5).
        val flowMatches = mutableListOf<Triple<String, String, List<Int>>>()
        classDefForEach { cls ->
            for (method in cls.methods) {
                if (method.returnType != "Z" || method.parameterTypes.size != 1) continue
                val param = method.parameterTypes[0].toString()
                if (!param.startsWith("L") || param.startsWith("Landroid/") || param.startsWith("Ljava/")) continue
                val impl = method.implementation ?: continue
                val insns = impl.instructions.toList()
                val reads = insns.indices.filter { idx ->
                    val insn = insns[idx]
                    val field = if (insn.opcode == Opcode.IGET) fieldReferenceOf(insn) else null
                    field?.definingClass == cls.type && field.type == "F" &&
                        insns.getOrNull(idx + 1)?.opcode == Opcode.CMPG_FLOAT
                }
                if (reads.size == 2) {
                    val f0 = fieldReferenceOf(insns[reads[0]])?.name
                    val f1 = fieldReferenceOf(insns[reads[1]])?.name
                    if (f0 != null && f1 != null && f0 != f1) {
                        flowMatches += Triple(cls.type, method.toString(), reads)
                    }
                }
            }
        }
        val (flowType, flowSig, thresholdReads) = flowMatches.singleOrNull()
            ?: throw PatchException("Expected exactly one Flow movement threshold method, found ${flowMatches.size}")
        val flowMove = mutableClassDefBy(flowType).methods.single { it.toString() == flowSig }
        val flowInstructions = flowMove.instructions.toList()
        for (index in thresholdReads.asReversed()) {
            val register = (flowInstructions[index] as OneRegisterInstruction).registerA
            flowMove.addInstructions(index + 1, """
                invoke-static { v$register }, $MOD_SETTINGS->flowThreshold(F)F
                move-result v$register
            """.trimIndent())
        }

        // Load the settings when the keyboard starts, so the hooks read them from the first key press.
        mutableClassDefBy(KEYBOARD_SERVICE)
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static { p0 }, $MOD_SETTINGS->init(Landroid/content/Context;)V")

        // The host builds the Mods screen when started for it, instead of running its own onCreate.
        val hostFingerprintMethod = HostActivityOnCreate.method
        val hostClass = mutableClassDefBy(hostFingerprintMethod.definingClass)
        val hostMethod = hostClass.methods.single { it.toString() == hostFingerprintMethod.toString() }
        val hostImplementation = hostMethod.implementation
            ?: throw PatchException("The host activity onCreate has no implementation")
        if (hostImplementation.registerCount < 3) throw PatchException("No local register in $hostMethod")
        val hostInstructions = hostMethod.instructions.toList()
        val superIndex = hostInstructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER && methodReferenceOf(it)?.name == "onCreate"
        }
        if (superIndex < 0) throw PatchException("No super.onCreate call in $hostMethod")
        if (superIndex + 1 >= hostInstructions.size) throw PatchException("super.onCreate is the last instruction in $hostMethod")
        // Nothing is live yet right after super.onCreate, so v0 is free.
        hostMethod.addInstructionsWithLabels(
            superIndex + 1,
            """
            invoke-static { p0 }, $SCREEN_CLASS_DESCRIPTOR->onCreate(Landroid/app/Activity;)Z
            move-result v0
            if-eqz v0, :host
            return-void
            """,
            ExternalLabel("host", hostInstructions[superIndex + 1]),
        )
        hostMethod.addInstruction(0, "invoke-static { p0 }, $SCREEN_CLASS_DESCRIPTOR->beforeCreate(Landroid/app/Activity;)V")

        // Forward onActivityResult so Mod settings can handle file pickers (e.g. layout import).
        if (hostClass.methods.none { it.name == "onActivityResult" }) {
            val onActivityResultMethod = MutableMethod(
                ImmutableMethod(
                    hostClass.type,
                    "onActivityResult",
                    listOf(
                        ImmutableMethodParameter("I", emptySet(), null),
                        ImmutableMethodParameter("I", emptySet(), null),
                        ImmutableMethodParameter("Landroid/content/Intent;", emptySet(), null),
                    ),
                    "V",
                    AccessFlags.PROTECTED.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList()),
                ),
            ).apply {
                addInstructions(
                    0,
                    """
                        invoke-super { p0, p1, p2, p3 }, Landroid/app/Activity;->onActivityResult(IILandroid/content/Intent;)V
                        invoke-static { p0, p1, p2, p3 }, $SCREEN_CLASS_DESCRIPTOR->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V
                        return-void
                    """.trimIndent(),
                )
            }
            hostClass.methods.add(onActivityResultMethod)
        }

        // Let the extension build the home screen's entry through interfaces instead of obfuscated names.
        val preferenceClass = mutableClassDefBy(PREFERENCE)
        val groupClass = mutableClassDefBy(PREFERENCE_GROUP)

        fun instanceField(cls: MutableClass, description: String, fieldType: String) =
            cls.instanceFields.singleOrNull { it.type.toString() == fieldType }
                ?: throw PatchException("Could not find the ${cls.type} $description field")

        // compareTo orders by the order field, then the title.
        val compareInstructions = preferenceClass.methods.singleOrNull {
            it.name == "compareTo" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
        }?.instructions?.toList() ?: throw PatchException("Could not find the preference's compareTo")

        fun compareField(description: String, opcode: Opcode, fieldType: String) =
            compareInstructions.firstNotNullOfOrNull { instruction ->
                fieldReferenceOf(instruction)?.takeIf { field ->
                    instruction.opcode == opcode && field.definingClass == PREFERENCE && field.type.toString() == fieldType
                }
            } ?: throw PatchException("Could not find the preference's $description field")

        val orderField = compareField("order", Opcode.IGET, "I")
        val titleField = compareField("title", Opcode.IGET_OBJECT, "Ljava/lang/CharSequence;")

        // findPreference(CharSequence) compares each key.
        val keyField = groupClass.methods.singleOrNull {
            it.returnType.toString() == PREFERENCE &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;")
        }?.instructions?.toList()?.firstNotNullOfOrNull { instruction ->
            fieldReferenceOf(instruction)?.takeIf { field ->
                field.definingClass == PREFERENCE && field.type.toString() == "Ljava/lang/String;"
            }
        } ?: throw PatchException("Could not find the preference's key field")

        val iconField = instanceField(preferenceClass, "icon", "Landroid/graphics/drawable/Drawable;")
        val intentField = instanceField(preferenceClass, "intent", "Landroid/content/Intent;")
        val contextField = instanceField(preferenceClass, "context", "Landroid/content/Context;")
        val childrenField = instanceField(groupClass, "children", "Ljava/util/ArrayList;")
        // addPreference: the only (Preference) method whose result R8 dropped.
        val addMethod = groupClass.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType.toString() == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(PREFERENCE)
        } ?: throw PatchException("Could not find the preference group's add method")

        fun FieldReference.smali() = "$definingClass->$name:$type"

        (preferenceClass.interfaces as MutableList<String>).add(HOME_ENTRY_PREFERENCE_INTERFACE)
        preferenceClass.addAccessor(
            "patch_getKey",
            emptyList(),
            "Ljava/lang/String;",
            2,
            """
                iget-object v0, p0, ${keyField.smali()}
                return-object v0
            """,
        )
        preferenceClass.addAccessor(
            "patch_getOrder",
            emptyList(),
            "I",
            2,
            """
                iget v0, p0, ${orderField.smali()}
                return v0
            """,
        )
        preferenceClass.addAccessor(
            "patch_setOrder",
            listOf("I"),
            "V",
            2,
            """
                iput p1, p0, ${orderField.smali()}
                return-void
            """,
        )
        preferenceClass.addAccessor(
            "patch_setUp",
            listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;", "Landroid/graphics/drawable/Drawable;", "Landroid/content/Intent;"),
            "V",
            5,
            """
                iput-object p1, p0, ${keyField.smali()}
                iput-object p2, p0, ${titleField.smali()}
                iput-object p3, p0, ${iconField.smali()}
                iput-object p4, p0, ${intentField.smali()}
                return-void
            """,
        )

        (groupClass.interfaces as MutableList<String>).add(HOME_ENTRY_GROUP_INTERFACE)
        groupClass.addAccessor(
            "patch_getContext",
            emptyList(),
            "Landroid/content/Context;",
            2,
            """
                iget-object v0, p0, ${contextField.smali()}
                return-object v0
            """,
        )
        groupClass.addAccessor(
            "patch_getPreferences",
            emptyList(),
            "Ljava/util/List;",
            2,
            """
                iget-object v0, p0, ${childrenField.smali()}
                return-object v0
            """,
        )
        // The (Context, AttributeSet) constructor the XML inflater uses, so the default preference style applies.
        groupClass.addAccessor(
            "patch_newPreference",
            emptyList(),
            "Ljava/lang/Object;",
            4,
            """
                new-instance v0, $PREFERENCE
                iget-object v1, p0, ${contextField.smali()}
                const/4 v2, 0x0
                invoke-direct { v0, v1, v2 }, $PREFERENCE-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
                return-object v0
            """,
        )
        groupClass.addAccessor(
            "patch_addPreference",
            listOf("Ljava/lang/Object;"),
            "V",
            2,
            """
                check-cast p1, $PREFERENCE
                invoke-virtual { p0, p1 }, $PREFERENCE_GROUP->${addMethod.name}($PREFERENCE)V
                return-void
            """,
        )

        // Add the entry once the home screen's own setup (click handlers, icon tints) is done.
        // In 9.13.19.3 the method is obfuscated (u(String, Bundle)); find it structurally: the
        // only (String, Bundle)-void method of the home fragment that reads the PreferenceScreen.
        val homeClass = mutableClassDefBy(HOME_SCREEN_FRAGMENT)
        val homeCandidates = homeClass.methods.filter { candidate ->
            candidate.returnType.toString() == "V" &&
                candidate.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Landroid/os/Bundle;") &&
                candidate.implementation != null &&
                candidate.instructions.any { fieldReferenceOf(it)?.type.toString() == PREFERENCE_SCREEN }
        }
        val homeMethod = homeCandidates.singleOrNull()
            ?: throw PatchException("Expected exactly one home onCreatePreferences candidate, found ${homeCandidates.size}")
        val homeInstructions = homeMethod.instructions.toList()
        val screenIndex = homeInstructions.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT && fieldReferenceOf(it)?.type.toString() == PREFERENCE_SCREEN
        }
        if (screenIndex < 0) throw PatchException("No PreferenceScreen read in $homeMethod")
        val screenField = fieldReferenceOf(homeInstructions[screenIndex])!!
        val managerIndex = (screenIndex - 1 downTo 0).firstOrNull { index ->
            val instruction = homeInstructions[index]
            instruction.opcode == Opcode.IGET_OBJECT &&
                fieldReferenceOf(instruction)?.type.toString() == screenField.definingClass
        } ?: throw PatchException("No preference manager read before the screen in $homeMethod")
        val managerField = fieldReferenceOf(homeInstructions[managerIndex])!!
        val homeImplementation = homeMethod.implementation
            ?: throw PatchException("The home onCreatePreferences has no implementation")
        if (homeImplementation.registerCount < 4) throw PatchException("No local register in $homeMethod")

        // The return is a branch target: replacing it keeps the branches, so they run the hook too.
        // Every local is dead at the return. p0 can be above v15, which iget can't address.
        val returnIndex = homeInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) throw PatchException("No return-void in $homeMethod")
        homeMethod.replaceInstruction(returnIndex, "move-object/from16 v0, p0")
        homeMethod.addInstructions(
            returnIndex + 1,
            """
                iget-object v0, v0, ${managerField.smali()}
                iget-object v0, v0, ${screenField.smali()}
                invoke-static { v0 }, $HOME_ENTRY_CLASS_DESCRIPTOR->add(Ljava/lang/Object;)V
                return-void
            """,
        )
    }
}
