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
    // 18.6.3's IME was Lpbk;, which on 18.8.1 is an unrelated class: the service is Lafae;. It is the
    // only InputMethodService subclass carrying both input callbacks, which is how the field
    // adaptation patch finds it too.
    private const val OWNER = "Lafae;"

    private const val INPUT_METHOD_SERVICE = "Landroid/inputmethodservice/InputMethodService;"
    private const val OBJECT = "Ljava/lang/Object;"
    val startView = lifecycle("onStartInputView", "Landroid/view/inputmethod/EditorInfo;", "Z")
    val resetMethods = listOf(
        startView,
        lifecycle("onStartInput", "Landroid/view/inputmethod/EditorInfo;", "Z"),
        lifecycle("onFinishInputView", "Z"),
        lifecycle("onFinishInput"),
        lifecycle("onWindowHidden"),
        lifecycle("onDestroy"),
    )
    private fun lifecycle(name: String, vararg parameters: String) =
        GboardMethodTarget(OWNER, name, parameters.toList(), "V")

    /*
     * The access point descriptor pair, matched by shape against the 18.6.3 build.
     *
     * 18.6.3 had Lmmm; (the built descriptor, holding the View the point belongs to) and Lmmh;
     * (its builder). On 18.8.1 that pair is Laadr; and Laadm;.
     *
     * Which factory the keyboard path takes was resolved through the registration entry rather
     * than by counting callers. Laajh;->g(Laadr;Z)V is the controller registration: it puts the
     * descriptor into its own map under Laadr;->A()Ljava/lang/String;, adds that name to the
     * Laaia->e set, then inserts it with Laagb;->e(Ljava/lang/String;)V. Its only caller is
     * Laajx;->b()V, which forwards a descriptor read back out of that same map, so g() cannot be
     * the construction site - it re-registers a descriptor built elsewhere.
     *
     * The construction sites sit one level up. Lkej; is the text-editing action factory (it
     * implements Laaev; and builds its descriptors in f() and g(Ljava/lang/String;Z)), and both
     * start with Laadr;->m()Laadm;, set the label with Laadm;->q(Ljava/lang/String;)V, then finish
     * with Laadm;->b()Laadr;. Every other keyboard-side builder reads the same way - Labfe;->k/l,
     * Lafqq;->d/e/f, Laihz;->g, Llhq;->t, Lkvv;->G, Lpsq;->b, Lstz;->t - so m() is the static
     * factory the keyboard path takes. Of the instance factories, n() copies an existing
     * descriptor into a fresh builder (its only callers are the update paths Lppx;->e/i,
     * Lnbq;->a and Lvuk;->a) and calls the abstract l(), which has no other caller.
     *
     * The builder also stopped being one concrete class: Laadm; is abstract (flags 0x401) and
     * Laaej; is its only subclass. The label moved with it: Laadm;->q(String) is abstract and
     * Laaej;->q(String) is the only implementation, null-checking its argument and storing it in
     * the Laaej;->q:Ljava/lang/String; field, so that field is the label field. Builds go through
     * Laadm;->b()Laadr;, which flattens the two Laubf; attribute buckets and then calls the
     * concrete Laaej;->a()Laadr;. v(Runnable), the only Runnable setter, kept its body in the
     * base. The 18.6.3 i(I) setter is deliberately absent: the 18.8.1 builder has six (I)V
     * setters and nothing injects into any of them, so picking one would be a guess.
     */
    private const val DESCRIPTOR = "Laadr;"
    private const val BUILDER = "Laadm;"
    private const val BUILDER_IMPL = "Laaej;"
    private const val LABEL_FIELD = "q"
    private const val STRING = "Ljava/lang/String;"

    private val descriptorMethods = listOf(
        GboardMethodTarget(DESCRIPTOR, "m", emptyList(), BUILDER) to true,
        GboardMethodTarget(BUILDER_IMPL, "q", listOf(STRING), "V") to false,
        GboardMethodTarget(BUILDER, "v", listOf("Ljava/lang/Runnable;"), "V") to false,
        GboardMethodTarget(BUILDER, "b", emptyList(), DESCRIPTOR) to false,
        GboardMethodTarget(BUILDER_IMPL, "a", emptyList(), DESCRIPTOR) to false,
        GboardMethodTarget("Laajh;", "g", listOf(DESCRIPTOR, "Z"), "V") to false,
    )

    // The label setter is declared but not implemented on the abstract builder; its single
    // implementation is the row above, and this row pins the abstract declaration in place.
    private val abstractMethods = listOf(GboardMethodTarget(BUILDER, "q", listOf(STRING), "V"))

    fun validate(context: BytecodePatchContext) {
        var owner: String? = OWNER
        val seen = mutableSetOf<String>()
        // Stop at Object as well as at the service: an owner that is not the IME any more leaves the
        // dex above Object, and asking the patcher for it reports "Could not find class:
        // Ljava/lang/Object;" instead of what is actually wrong.
        while (owner != null && owner != INPUT_METHOD_SERVICE && owner != OBJECT && seen.add(owner)) {
            owner = context.mutableClass(owner).superclass
        }
        check(owner == INPUT_METHOD_SERVICE) {
            "Editing buttons lifecycle owner $OWNER must extend InputMethodService, but its " +
                "superclass chain ended at $owner"
        }
        check(context.mutableClass(BUILDER_IMPL).superclass == BUILDER) {
            "$BUILDER_IMPL must stay the concrete builder for $BUILDER"
        }
        abstractMethods.forEach { target ->
            val method = target.resolve(context)
            check(AccessFlags.ABSTRACT.isSet(method.accessFlags)) { "Expected abstract: ${target.reference}" }
            check(method.implementation == null) { "Abstract method carries a body: ${target.reference}" }
        }
        (descriptorMethods + resetMethods.map { it to false }).forEach { (target, isStatic) ->
            val method = target.resolve(context)
            check(AccessFlags.STATIC.isSet(method.accessFlags) == isStatic) {
                "Unexpected static shape: ${target.reference}"
            }
            check(method.implementation != null) { "Missing body: ${target.reference}" }
        }
        // The label setter must keep storing into the reviewed label field: a builder that moved the
        // label somewhere else would leave the label target pointing at a dead slot.
        val label = GboardFieldTarget(BUILDER_IMPL, LABEL_FIELD, STRING)
        val labelField = label.resolve(context)
        check(!AccessFlags.STATIC.isSet(labelField.accessFlags)) { "Unexpected label field: ${label.reference}" }
        val setter = GboardMethodTarget(BUILDER_IMPL, "q", listOf(STRING), "V").resolve(context)
        val storesLabel = setter.implementation!!.instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode.name.startsWith("iput") &&
                reference != null &&
                "${reference.definingClass}->${reference.name}:${reference.type}" == label.reference
        }
        check(storesLabel) { "Label setter must store into ${label.reference}" }
        // The builder no longer keeps the label in a value bucket; it keeps two Laubf; attribute
        // buckets. Those are validated for shape only.
        listOf("a", "b").forEach { name ->
            val field = GboardFieldTarget(BUILDER, name, "Laubf;").resolve(context)
            check(!AccessFlags.STATIC.isSet(field.accessFlags)) { "Unexpected builder field: $name" }
        }
    }
}
