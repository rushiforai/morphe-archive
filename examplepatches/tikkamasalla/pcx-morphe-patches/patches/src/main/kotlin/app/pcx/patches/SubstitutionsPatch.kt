package app.pcx.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SUBS = "Lapp/pcx/ext/PcxSubs;"

private fun Method.hasString(s: String) = instructionList().any {
    it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as? StringReference)?.string == s
}

/** The cart switch "Allow substitutions for this order": the coroutine created once per tap (Kotlin names, not obfuscated). */
internal object SubsToggleCreateFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/cartcheckout/view/CartViewModel\$onAllowSubstitutionsToggled\$1;", name = "create",
)

/** OnlineCartRepository.t(modification): checkNotNull(.., "modification"), then Observable.defer(...).subscribeOn(io). PcxSubs calls it by the name t. */
private fun isRepoSubmit(m: Method) = m.name == "t" && m.returnType == "Lio/reactivex/Observable;" && m.parameterTypes.size == 1 &&
    m.hasString("modification") && m.instructionList().any {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == "Lio/reactivex/internal/operators/observable/ObservableDefer;"
    }

/** Constructor of the cart repository: the class that owns that submit method. */
internal object CartRepositoryInitFingerprint : Fingerprint(
    name = "<init>", returnType = "V",
    custom = { _: Method, c: ClassDef -> c.methods.any(::isRepoSubmit) },
)

/** CartEntrySubstitutionModification(id, fulfillmentType, quantity, substitutionAllowed, comment, selectedSubstitution, storeId) = PcxSubs.MOD_CLASS. */
internal object SubsModificationFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/onlinecart/modifications/i;", name = "toString",
    custom = { m: Method, c: ClassDef ->
        m.hasString("CartEntrySubstitutionModification(id=") && c.methods.any {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Lcom/loblaw/onlinecart/FulfillmentType;",
                "Ljava/math/BigDecimal;", "Ljava/lang/Boolean;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;")
        }
    },
)

@Suppress("unused")
val substitutionsPatch = bytecodePatch(
    name = "Substitutions follow order switch",
    description = "Items added to the cart follow your last \"Allow substitutions for this order\" choice instead of the choice the store saved " +
        "for that product (one extra update right after the add), so the switch no longer turns itself back on. Items already in the cart keep their own setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    extendWith("extensions/pcxsubs.mpe")

    execute {
        // 1. remember every switch tap: right after `iget-boolean vA, p0, ...->$enabled:Z`
        val create = SubsToggleCreateFingerprint.method
        val en = create.instructionList().withIndex().singleOrNull { (_, i) -> i.opcode == Opcode.IGET_BOOLEAN && i.fieldRef()?.name == "\$enabled" }
            ?: throw PatchException("substitutions toggle: \$enabled read not found")
        create.addInstructions(en.index + 1, "invoke-static { v${(en.value as OneRegisterInstruction).registerA} }, $SUBS->remember(Z)V")

        // 2. keep the cart repository instance for the follow-up update
        val repoInit = CartRepositoryInitFingerprint.method
        val ret = repoInit.instructionList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (ret < 0) throw PatchException("cart repository constructor: no return-void")
        repoInit.addInstructions(ret, "invoke-static/range { p0 .. p0 }, $SUBS->repo(Ljava/lang/Object;)V")

        // 3. the class PcxSubs builds by name must still be the per-item substitution update
        SubsModificationFingerprint.method

        // 4. watch cart responses (read only): OkHttpClient(Builder), p1 = the builder; same anchor as the catalogue cache
        // index 1 when the method starts with the builder null check's const-string, which the catalogue cache patch expects to stay first
        val http = OkHttpClientInitFingerprint.method
        val at = if (http.instructionList().firstOrNull()?.opcode == Opcode.CONST_STRING) 1 else 0
        http.addInstructions(at, "invoke-static { p1 }, $SUBS->attach(Ljava/lang/Object;)V")
    }
}
