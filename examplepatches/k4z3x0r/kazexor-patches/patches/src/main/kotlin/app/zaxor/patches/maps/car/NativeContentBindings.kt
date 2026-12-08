package app.zaxor.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.ClassDef

private const val CONTENT = "Lpatches/maps/gearslip/NativeCarContent;"

/**
 * Guard the native recents and search-result models that the host keyboard's rows read,
 * and their genuine row callbacks, independently of visible row count.
 */
internal fun validateMapsNativeContent(classBy: (String) -> ClassDef) {
    fun field(owner: String, name: String, type: String) {
        check(classBy(owner).fields.count { it.name == name && it.type == type } == 1) { "Maps native content field changed: $owner->$name" }
    }
    fun method(owner: String, name: String, parameters: List<String>, result: String) {
        check(classBy(owner).methods.count { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == result } == 1) { "Maps native content method changed: $owner->$name" }
    }
    // 26.49: windows qhh/qfk (Context at d / r), interfaces qgs/qff, row item qgt, footer qfl,
    // search item qfh (a:Lqeo;), consumer prg, binders qfq/qfb/qgl implementing Lbhza; with a(Lbhys;)Object.
    val is2649 = runCatching { classBy("Lqfq;").interfaces.contains("Lbhza;") }.getOrDefault(false)
    if (is2649) {
        for (owner in listOf("Lqfq;", "Lqfb;", "Lqgl;")) {
            check(classBy(owner).methods.count {
                it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Lbhys;") &&
                    it.returnType == "Ljava/lang/Object;"
            } == 1) { "Maps native content binder changed: $owner" }
        }
        field("Lqhh;", "b", "Lbhwx;")
        field("Lqhh;", "d", "Landroid/content/Context;")
        field("Lqfk;", "b", "Lbhwx;")
        field("Lqfk;", "r", "Landroid/content/Context;")
        method("Lqgs;", "e", emptyList(), "Lcom/google/common/collect/ImmutableList;")
        method("Lqff;", "c", emptyList(), "Lcom/google/common/collect/ImmutableList;")
        method("Lqff;", "b", emptyList(), "Lbhys;")
        for (name in listOf("g", "h", "i")) method("Lqgt;", name, emptyList(), "Ljava/lang/String;")
        method("Lqgt;", "j", emptyList(), "V")
        field("Lqfh;", "a", "Lqeo;")
        for (name in listOf("d", "e")) method("Lqeo;", name, emptyList(), "Ljava/lang/CharSequence;")
        field("Lqfl;", "a", "Ljava/lang/CharSequence;")
        method("Lprg;", "<init>", listOf("I"), "V")
        method("Lprg;", "accept", listOf("Ljava/lang/Object;"), "V")
        return
    }
    // 26.47: the windows are qfp/qdu, the row interfaces qfa/qdo, the row item qfb, the footer qdv,
    // and the three row binders implement Lbhuq; with a(Lbhui;)Object.
    val is2647 = runCatching { classBy("Lqeh;").interfaces.contains("Lbhuq;") }.getOrDefault(false)
    if (is2647) {
        for (owner in listOf("Lqeh;", "Lpyg;", "Lqeu;")) {
            check(classBy(owner).methods.count {
                it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Lbhui;") &&
                    it.returnType == "Ljava/lang/Object;"
            } == 1) { "Maps native content binder changed: $owner" }
        }
        field("Lqfp;", "b", "Lbhsn;")
        field("Lqfp;", "d", "Landroid/content/Context;")
        field("Lqdu;", "b", "Lbhsn;")
        field("Lqdu;", "p", "Landroid/content/Context;")
        method("Lqfa;", "e", emptyList(), "Lcom/google/common/collect/ImmutableList;")
        method("Lqdo;", "c", emptyList(), "Lcom/google/common/collect/ImmutableList;")
        method("Lqdo;", "b", emptyList(), "Lbhui;")
        for (name in listOf("g", "h", "i")) method("Lqfb;", name, emptyList(), "Ljava/lang/String;")
        method("Lqfb;", "j", emptyList(), "V")
        field("Lqdr;", "a", "Lqcx;")
        for (name in listOf("d", "e")) method("Lqcx;", name, emptyList(), "Ljava/lang/CharSequence;")
        field("Lqdv;", "a", "Ljava/lang/CharSequence;")
        method("Lpqg;", "<init>", listOf("I"), "V")
        method("Lpqg;", "accept", listOf("Ljava/lang/Object;"), "V")
        return
    }
    // 26.44: recents (qdf) and search (qbn) models, binders qca/qbc/snk with Lbhhr;.
    field("Lqdf;", "b", "Lbhfu;")
    field("Lqdf;", "c", "Landroid/content/Context;")
    field("Lqbn;", "b", "Lbhfu;")
    field("Lqbn;", "p", "Landroid/content/Context;")
    method("Lqcq;", "d", emptyList(), "Lcom/google/common/collect/ImmutableList;")
    method("Lqbh;", "c", emptyList(), "Lcom/google/common/collect/ImmutableList;")
    method("Lqbh;", "b", emptyList(), "Lbhhr;")
    for (name in listOf("g", "h", "i")) method("Lqcr;", name, emptyList(), "Ljava/lang/String;")
    method("Lqcr;", "j", emptyList(), "V")
    field("Lqbj;", "a", "Lqaq;")
    for (name in listOf("d", "e")) method("Lqaq;", name, emptyList(), "Ljava/lang/CharSequence;")
    field("Lqbo;", "a", "Ljava/lang/CharSequence;")
    method("Lpoe;", "<init>", listOf("I"), "V")
    method("Lpoe;", "accept", listOf("Ljava/lang/Object;"), "V")
    for (owner in listOf("Lqca;", "Lqbc;", "Lsnk;")) method(owner, "a", listOf("Lbhhr;"), "Ljava/lang/Object;")
}

internal fun bindMapsNativeContent(
    classBy: (String) -> ClassDef,
    mutableMethod: (String, String, List<String>, String) -> MutableMethod,
) {
    validateMapsNativeContent(classBy)
    val is2649 = runCatching { classBy("Lqfq;").interfaces.contains("Lbhza;") }.getOrDefault(false)
    val is2647 = runCatching { classBy("Lqeh;").interfaces.contains("Lbhuq;") }.getOrDefault(false)
    val binders = when {
        is2649 -> listOf("Lqfq;", "Lqfb;", "Lqgl;")
        is2647 -> listOf("Lqeh;", "Lpyg;", "Lqeu;")
        else -> listOf("Lqca;", "Lqbc;", "Lsnk;")
    }
    val rowType = when {
        is2649 -> "Lbhys;"
        is2647 -> "Lbhui;"
        else -> "Lbhhr;"
    }
    for (owner in binders) {
        mutableMethod(owner, "a", listOf(rowType), "Ljava/lang/Object;")
            .addInstructions(0, "invoke-static/range {p1 .. p1}, $CONTENT->capture(Ljava/lang/Object;)V")
    }
}
