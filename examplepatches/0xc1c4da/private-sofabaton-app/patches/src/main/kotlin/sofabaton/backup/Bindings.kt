package sofabaton.backup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.rewriter.DexRewriter
import com.android.tools.smali.dexlib2.rewriter.RewriterModule
import com.android.tools.smali.dexlib2.rewriter.Rewriters
import com.android.tools.smali.dexlib2.rewriter.TypeRewriter

private const val STUB = "Lsofabaton/backup/Host"
private const val LOCAL = "Lorg/local/x2/"
private const val HUB = "${LOCAL}StockHub"
private const val X = "Lwww/romateck/com/x/"
private const val GET = "${X}backup/get/"
private const val STATE = "${X}utils/SocketUtils\$StateListener;"
private const val BEAN = "${X}bean/HubBean;"
private const val LIST = "Ljava/util/List;"

private val getters = listOf("Device", "Activity", "Codes", "Macro", "KeyToKey", "KeySort", "Input")
private val bridge = listOf("$HUB;", "$HUB\$Call;", "$HUB\$Pages;", "$HUB\$Sets;")
private val bindings = buildMap {
    fun bind(name: String, type: String) = put("$STUB\$$name;", type)
    for (name in listOf("p90", "q90", "s10", "d5", "o90", "r90", "d60", "z90")) bind(name, "L$name;")
    bind("HubBean", BEAN)
    bind("StateListener", STATE)
    bind("SocketUtils", "${X}utils/SocketUtils;")
    bind("HexUtils", "${X}utils/HexUtils;")
    bind("JSON", "Lcom/alibaba/fastjson/JSON;")
    bind("Feature", "Lcom/alibaba/fastjson/parser/Feature;")
    bind("XGets", "${GET}XGets;")
    for (name in getters + "PowerState") {
        bind("${name}Gets", "$GET${name}Gets;")
        bind("${name}Sets", "${X}backup/set/${name}Sets;")
    }
    for (name in listOf("Device", "Key", "Source", "Macro", "keySort", "Mapping")) {
        bind("Backup$name", "${X}backup/bean/Backup$name;")
    }
}

private fun invalid(target: String): Nothing = throw PatchException("Backup hub binding: $target")

private fun <T> Iterable<T>.unique(target: String): T =
    singleOrNull() ?: invalid("$target expected one match, found ${count()}")

private fun MethodReference.signature() = "$name(${parameterTypes.joinToString("")})$returnType"

private fun ClassDef.method(signature: String) =
    methods.filter { it.signature() == signature }.unique("$type->$signature")

private fun Method.requireReference(descriptor: String, opcode: Opcode? = null) {
    implementation?.instructions?.filterIsInstance<ReferenceInstruction>()?.filter {
        (opcode == null || opcode == it.opcode) && it.reference.toString() == descriptor
    }?.unique("$this referencing $descriptor") ?: invalid("$this has no implementation")
}

/**
 * Rebind only the four injected classes, including their inheritance, callbacks, fields,
 * array types, catch blocks and invoke operands. Never rename or insert stock classes.
 */
internal fun bindHub() {
    val definitions = mutableMapOf<String, ClassDef>()
    val needed = bindings.values.toSet() + bridge
    classDefForEach { cls ->
        if (cls.type.startsWith(STUB)) invalid("packaged host stub ${cls.type}")
        if (cls.type in needed || cls.type.startsWith(LOCAL)) {
            if (definitions.put(cls.type, cls) != null) invalid("duplicate class ${cls.type}")
        }
    }
    for (type in needed) if (type !in definitions) invalid("missing class $type")
    // Morphe can copy unchanged classes by stripping class_defs, leaving unused
    // host aliases in the copied DEX's type and method tables. Re-emit this
    // payload as a unit so those obsolete references never reach the APK.
    val payload = (definitions.getValue("$HUB;") as? DexBackedClassDef)?.dexFile
    val rewriter = DexRewriter(object : RewriterModule() {
        override fun getTypeRewriter(rewriters: Rewriters) = object : TypeRewriter() {
            override fun rewriteUnwrappedType(value: String): String =
                bindings[value] ?: if (value.startsWith(STUB)) invalid("unknown stub $value") else value
        }
    })
    // Materialize before mutating: dexlib's rewriters expose lazy views of their inputs.
    for (type in bridge) {
        val original = definitions.getValue(type)
        definitions[type] = ImmutableClassDef.of(rewriter.classDefRewriter.rewrite(original))
    }
    validate(definitions)
    for (type in bridge) {
        val bound = MutableClass(definitions.getValue(type))
        mutableClassDefBy(type).apply {
            setSuperClass(bound.superclass)
            interfaces.clear()
            interfaces.addAll(bound.interfaces)
            annotations.clear()
            annotations.addAll(bound.annotations)
            fields.clear()
            fields.addAll(bound.fields)
            methods.clear()
            methods.addAll(bound.methods)
            definitions[type] = this
        }
    }
    validate(definitions)
    payload?.classes?.forEach {
        if (!it.type.startsWith(LOCAL)) invalid("unexpected backup payload class ${it.type}")
        if (it.type !in bridge) mutableClassDefBy(it.type)
    }
}

private fun validate(classes: Map<String, ClassDef>) {
    fun resolve(type: String) = classes[type] ?: invalid("unresolved type $type")
    fun validateType(descriptor: String): ClassDef? {
        val type = descriptor.trimStart('[')
        if (type.length == 1 || type.startsWith("Ljava/") || type.startsWith("Landroid/")) return null
        val cls = resolve(type)
        if (!type.startsWith(LOCAL) && !AccessFlags.PUBLIC.isSet(cls.accessFlags)) invalid("non-public $type")
        return cls
    }
    for (type in bridge) {
        val cls = resolve(type)
        cls.superclass?.let(::validateType)
        cls.interfaces.forEach(::validateType)
        cls.fields.forEach { validateType(it.type) }
        for (method in cls.methods) {
            validateType(method.returnType)
            method.parameterTypes.forEach { validateType(it.toString()) }
            val instructions = method.implementation?.instructions ?: invalid("missing implementation $method")
            for (insn in instructions.filterIsInstance<ReferenceInstruction>()) {
                when (val ref = insn.reference) {
                    is TypeReference -> validateType(ref.type)
                    is FieldReference -> {
                        val owner = validateType(ref.definingClass) ?: continue
                        val field = owner.fields.filter { it == ref }.unique("$method referencing $ref")
                        val static = insn.opcode.toString().startsWith("S")
                        if (static != AccessFlags.STATIC.isSet(field.accessFlags) ||
                            (!owner.type.startsWith(LOCAL) && !AccessFlags.PUBLIC.isSet(field.accessFlags))
                        ) invalid("inaccessible or wrong storage: $ref")
                    }
                    is MethodReference -> {
                        val owner = validateType(ref.definingClass) ?: continue
                        val target = owner.method(ref.signature())
                        val static = insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE
                        val viaInterface = insn.opcode == Opcode.INVOKE_INTERFACE ||
                            insn.opcode == Opcode.INVOKE_INTERFACE_RANGE
                        if (static != AccessFlags.STATIC.isSet(target.accessFlags) ||
                            viaInterface != AccessFlags.INTERFACE.isSet(owner.accessFlags) ||
                            (!owner.type.startsWith(LOCAL) && !AccessFlags.PUBLIC.isSet(target.accessFlags))
                        ) invalid("inaccessible or wrong invoke: $ref")
                    }
                }
            }
        }
    }

    val hub = resolve("$HUB;")
    val call = resolve("$HUB\$Call;")
    val pages = resolve("$HUB\$Pages;")
    if ("${LOCAL}HubPort;" !in hub.interfaces || STATE !in call.interfaces ||
        call.superclass != "Ld60;" || pages.superclass != "Lz90;" ||
        "Lo90;" !in resolve("Ld60;").interfaces
    ) invalid("incompatible HubPort, listener or page assembler")
    if (!AccessFlags.PUBLIC.isSet(hub.method("<init>()V").accessFlags)) invalid("StockHub constructor")
    for ((api, implementor) in listOf("${LOCAL}HubPort;" to hub, STATE to call)) {
        for (method in resolve(api).virtualMethods) {
            val implementation = implementor.method(method.signature())
            if (!AccessFlags.PUBLIC.isSet(implementation.accessFlags)) invalid("non-public $implementation")
        }
    }
    for ((base, child) in listOf(resolve("Ld60;") to call, resolve("Lz90;") to pages)) {
        if (AccessFlags.FINAL.isSet(base.accessFlags)) invalid("final listener ${base.type}")
        for (method in child.virtualMethods.filter { it.name.startsWith("on") }) {
            val parent = base.method(method.signature())
            if (AccessFlags.FINAL.isSet(parent.accessFlags) || AccessFlags.STATIC.isSet(parent.accessFlags))
                invalid("invalid callback $parent")
        }
    }
    for (name in getters) {
        val getter = resolve("$GET${name}Gets;")
        if ("${GET}XGets;" !in getter.interfaces) invalid("not an XGets: ${getter.type}")
        for (method in resolve("${GET}XGets;").virtualMethods) getter.method(method.signature())
    }
    resolve("Ls10;").method("OooOOOO()Z").apply {
        requireReference("Ls10;->OooO0OO:Ljava/lang/Object;", Opcode.IGET_OBJECT)
        requireReference(BEAN, Opcode.CHECK_CAST)
        requireReference("$BEAN->hardware_version:I", Opcode.IGET)
    }
    hub.method("identity()Ljava/lang/String;").apply {
        requireReference("Lp90;->OooO00o:Lq90;")
        requireReference("Lq90;->OooO0Oo:Z")
        requireReference("Ld5;->OooO00o:Ls10;")
        requireReference("Ls10;->OooOOOO()Z")
        requireReference(BEAN, Opcode.CHECK_CAST)
    }
    hub.method("sync(${LOCAL}HubPort\$Reply;)V").requireReference("${X}utils/SocketUtils;->snyAll($STATE)V")
    hub.method("read(Ljava/lang/String;I${LOCAL}HubPort\$Reply;)V").apply {
        requireReference("${GET}PowerStateGets;->get(Ljava/lang/Integer;)$LIST")
        requireReference("${GET}XGets;->get(Ljava/lang/Object;)$LIST")
    }
    pages.method("onReceives($LIST)V").requireReference("${GET}XGets;->parse($LIST)Ljava/lang/Object;")
    call.method("done(Ljava/lang/String;)V").requireReference("${LOCAL}HubPort\$Reply;->done(Ljava/lang/String;)V")
    call.method("fail()V").requireReference("${LOCAL}HubPort\$Reply;->failed(Ljava/lang/String;)V")
    resolve("$HUB\$Sets;").method("encode(Ljava/lang/String;Ljava/lang/String;)$LIST").apply {
        requireReference("${LOCAL}X2Frames;->input(${LIST}Ljava/lang/String;)$LIST")
        // Both edit cases may share a common invoke after DEX optimization.
        if (implementation!!.instructions.filterIsInstance<ReferenceInstruction>().count {
                it.reference.toString() == "${LOCAL}X2Frames;->edit(${LIST}Z)$LIST"
            } !in 1..2) invalid("$this: missing or ambiguous edit encoder")
    }
}
