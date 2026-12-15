package dev.jason.gboardpatches.patches.gboard.features.editingaccesspoints

import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import dev.jason.gboardpatches.patches.gboard.shared.GboardFieldTarget
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass

/** Reviewed target shape. No editor policy belongs in this version adapter. */
internal object GboardEditingAccessPointsTargets {
    // 18.8.1's IME was Lpki; (same class name, but different obfuscation)
    // 18.8.3 release IME: Lpki; - has onStartInputView(EditorInfo, Z)V and lifecycle callbacks
    private const val OWNER_18_8_1 = "Lpki;"
    private const val OWNER_18_8_3_RELEASE = "Lpki;"

    private const val INPUT_METHOD_SERVICE = "Landroid/inputmethodservice/InputMethodService;"
    private const val OBJECT = "Ljava/lang/Object;"

    internal data class OwnerTargets(
        val owner: String,
        val startView: GboardMethodTarget,
        val resetMethods: List<GboardMethodTarget>,
    )

    private val ownerTargets18_8_1 = OwnerTargets(
        owner = OWNER_18_8_1,
        startView = GboardMethodTarget(OWNER_18_8_1, "onStartInputView", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V"),
        resetMethods = listOf(
            GboardMethodTarget(OWNER_18_8_1, "onStartInputView", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V"),
            GboardMethodTarget(OWNER_18_8_1, "onStartInput", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V"),
            GboardMethodTarget(OWNER_18_8_1, "onFinishInputView", listOf("Z"), "V"),
            GboardMethodTarget(OWNER_18_8_1, "onFinishInput", emptyList(), "V"),
            GboardMethodTarget(OWNER_18_8_1, "onWindowHidden", emptyList(), "V"),
            GboardMethodTarget(OWNER_18_8_1, "onDestroy", emptyList(), "V"),
        )
    )

    private val ownerTargets18_8_3_release = OwnerTargets(
        owner = OWNER_18_8_3_RELEASE,
        startView = GboardMethodTarget(OWNER_18_8_3_RELEASE, "onStartInputView", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V"),
        resetMethods = listOf(
            GboardMethodTarget(OWNER_18_8_3_RELEASE, "onStartInputView", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V"),
            GboardMethodTarget(OWNER_18_8_3_RELEASE, "onStartInput", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V"),
            GboardMethodTarget(OWNER_18_8_3_RELEASE, "onFinishInputView", listOf("Z"), "V"),
            GboardMethodTarget(OWNER_18_8_3_RELEASE, "onFinishInput", emptyList(), "V"),
            GboardMethodTarget(OWNER_18_8_3_RELEASE, "onWindowHidden", emptyList(), "V"),
            GboardMethodTarget(OWNER_18_8_3_RELEASE, "onDestroy", emptyList(), "V"),
        )
    )

    internal fun ownerTargets(context: BytecodePatchContext): OwnerTargets {
        // 18.8.3 release has Lmuy as the concrete builder; 18.8.1 has Laadm/Laaej.
        val is1883Release = context.mutableClassDefByOrNull("Lmuy;") != null
        return if (is1883Release) ownerTargets18_8_3_release else ownerTargets18_8_1
    }

    /*
     * The access point descriptor pair, matched by shape.
     *
     * 18.8.1: Laadr; (descriptor) + Laadm; (abstract builder) + Laaej; (concrete builder)
     * 18.8.3 release: Lmvd; (descriptor) + Lmuy; (concrete builder, final)
     *
     * 18.8.1 builder Laadm; was abstract with two Laubf; attribute buckets.
     * 18.8.3 builder Lmuy; is final with two Lwza; attribute buckets (a and b).
     * The label field moved to the concrete builder in both versions:
     *   18.8.1: Laaej;->q (abstract Laadm;->q)
     *   18.8.3: Lmuy;->q (no abstract base)
     *
     * Static factory:
     *   18.8.1: Laadr;->m()Laadm;
     *   18.8.3: Lmvd;->c()Lmuy; (also d()Lmuy; for copying)
     *
     * Controller registration:
     *   18.8.1: Laajh;->g(Laadr;Z)V
     *   18.8.3: Lmuf;->g(Lmvd;Z)V
     */
    internal data class DescriptorTargets(
        val descriptor: String,
        val builder: String,
        val builderImpl: String,
        val labelField: String,
        val staticFactory: GboardMethodTarget,
        val labelSetter: GboardMethodTarget,
        val runnableSetter: GboardMethodTarget,
        val buildMethod: GboardMethodTarget,
        val implBuildMethod: GboardMethodTarget,
        val controllerRegistration: GboardMethodTarget,
        val builderAttributeType: String,
        val builderAttributeNames: List<String>,
    )

    private const val STRING = "Ljava/lang/String;"
    private const val RUNNABLE = "Ljava/lang/Runnable;"

    private val descriptorTargets18_8_1 = DescriptorTargets(
        descriptor = "Laadr;",
        builder = "Laadm;",
        builderImpl = "Laaej;",
        labelField = "q",
        staticFactory = GboardMethodTarget("Laadr;", "m", emptyList(), "Laadm;"),
        labelSetter = GboardMethodTarget("Laaej;", "q", listOf(STRING), "V"),
        runnableSetter = GboardMethodTarget("Laadm;", "v", listOf(RUNNABLE), "V"),
        buildMethod = GboardMethodTarget("Laadm;", "b", emptyList(), "Laadr;"),
        implBuildMethod = GboardMethodTarget("Laaej;", "a", emptyList(), "Laadr;"),
        controllerRegistration = GboardMethodTarget("Laajh;", "g", listOf("Laadr;", "Z"), "V"),
        builderAttributeType = "Laubf;",
        builderAttributeNames = listOf("a", "b"),
    )

    private val descriptorTargets18_8_3_release = DescriptorTargets(
        descriptor = "Lmvd;",
        builder = "Lmuy;",
        builderImpl = "Lmuy;", // final concrete class, no separate impl
        labelField = "q",
        staticFactory = GboardMethodTarget("Lmvd;", "c", emptyList(), "Lmuy;"),
        labelSetter = GboardMethodTarget("Lmuy;", "l", listOf(STRING), "V"), // muy.l(String)V is the label setter
        runnableSetter = GboardMethodTarget("Lmuy;", "q", listOf(RUNNABLE), "V"), // muy.q(Runnable)V
        buildMethod = GboardMethodTarget("Lmuy;", "a", emptyList(), "Lmvd;"),
        implBuildMethod = GboardMethodTarget("Lmuy;", "a", emptyList(), "Lmvd;"),
        controllerRegistration = GboardMethodTarget("Lmuf;", "g", listOf("Lmvd;", "Z"), "V"),
        builderAttributeType = "Lwza;",
        builderAttributeNames = listOf("a", "b"),
    )

    internal fun descriptorTargets(context: BytecodePatchContext): DescriptorTargets {
        // 18.8.3 release has Lmuy as the concrete builder; 18.8.1 has Laadm/Laaej.
        val is1883Release = context.mutableClassDefByOrNull("Lmuy;") != null
        return if (is1883Release) descriptorTargets18_8_3_release else descriptorTargets18_8_1
    }

    internal fun getOwnerTargets(context: BytecodePatchContext): OwnerTargets = ownerTargets(context)

    fun validate(context: BytecodePatchContext) {
        val ot = ownerTargets(context)
        var owner: String? = ot.owner
        val seen = mutableSetOf<String>()
        // Stop at Object as well as at the service: an owner that is not the IME any more leaves the
        // dex above Object, and asking the patcher for it reports "Could not find class:
        // Ljava/lang/Object;" instead of what is actually wrong.
        while (owner != null && owner != INPUT_METHOD_SERVICE && owner != OBJECT && seen.add(owner)) {
            owner = context.mutableClass(owner).superclass
        }
        check(owner == INPUT_METHOD_SERVICE) {
            "Editing buttons lifecycle owner ${ot.owner} must extend InputMethodService, but its " +
                "superclass chain ended at $owner"
        }
        val dt = descriptorTargets(context)
        val is1883Release = dt.builder == "Lmuy;"
        // In 18.8.3 release, the builder is final (no abstract base), so skip the superclass check
        if (!is1883Release) {
            check(context.mutableClass(dt.builderImpl).superclass == dt.builder) {
                "${dt.builderImpl} must stay the concrete builder for ${dt.builder}"
            }
        }
        // The label setter: abstract on builder in 18.8.1, concrete on builder in 18.8.3
        if (!is1883Release) {
            val abstractMethods = listOf(GboardMethodTarget(dt.builder, "q", listOf(STRING), "V"))
            abstractMethods.forEach { target ->
                val method = target.resolve(context)
                check(AccessFlags.ABSTRACT.isSet(method.accessFlags)) { "Expected abstract: ${target.reference}" }
                check(method.implementation == null) { "Abstract method carries a body: ${target.reference}" }
            }
        }
        val descriptorMethods = listOf<Pair<GboardMethodTarget, Boolean>>(
            dt.staticFactory to true,
            dt.labelSetter to false,
            dt.runnableSetter to false,
            dt.buildMethod to false,
            dt.implBuildMethod to false,
            dt.controllerRegistration to false,
        )
        val allMethods: List<Pair<GboardMethodTarget, Boolean>> = descriptorMethods + ot.resetMethods.map { it to false }
        allMethods.forEach { (target, isStatic) ->
            val method = target.resolve(context)
            check(AccessFlags.STATIC.isSet(method.accessFlags) == isStatic) {
                "Unexpected static shape: ${target.reference}"
            }
            check(method.implementation != null) { "Missing body: ${target.reference}" }
        }
        // The label setter must keep storing into the reviewed label field
        val label = GboardFieldTarget(dt.builderImpl, dt.labelField, STRING)
        val labelField = label.resolve(context)
        check(!AccessFlags.STATIC.isSet(labelField.accessFlags)) { "Unexpected label field: ${label.reference}" }
        val setterMethodName = if (dt.builderImpl == dt.builder) "l" else "q"
        val setter = GboardMethodTarget(dt.builderImpl, setterMethodName, listOf(STRING), "V").resolve(context)
        val storesLabel = setter.implementation!!.instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode.name.startsWith("iput") &&
                reference != null &&
                "${reference.definingClass}->${reference.name}:${reference.type}" == label.reference
        }
        check(storesLabel) { "Label setter must store into ${label.reference}" }
        // The builder keeps two attribute buckets. Those are validated for shape only.
        dt.builderAttributeNames.forEach { name: String ->
            val field = GboardFieldTarget(dt.builder, name, dt.builderAttributeType).resolve(context)
            check(!AccessFlags.STATIC.isSet(field.accessFlags)) { "Unexpected builder field: $name" }
        }
    }
}