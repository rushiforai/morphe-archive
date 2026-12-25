package app.morphe.patches.pixiv.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val MUTES = "Lapp/morphe/extension/pixiv/mute/LocalMutes;"

internal fun BytecodePatchContext.patchLocalMutes() {
    mutableClassDefBy("Ljp/pxv/android/Pixiv;").methods.single { it.name == "onCreate" }
        .addInstructions(0, "invoke-static/range {p0 .. p0}, $MUTES->init(Landroid/content/Context;)V")

    val builder = "Lokhttp3/OkHttpClient\$Builder;"
    val client = mutableClassDefBy("Lokhttp3/OkHttpClient;").methods.single {
        it.name == "<init>" && it.parameterTypes.singleOrNull()?.toString() == builder
    }
    val init = client.implementation!!.instructions.indexOfFirst {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Ljava/lang/Object;" && ref.name == "<init>"
    }
    check(init >= 0)
    client.addInstructions(init + 1, "invoke-static {p1}, $MUTES->install($builder)V")

    // Capture the same user ID Pixiv restores from AccountManager and assigns on login.
    // Its backing field changed from a long to a StateFlow in 6.207.0.
    val account = mutableClassDefBy(classDefByStrings("isPremium").single { cls ->
        cls.methods.any { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Landroid/accounts/AccountManager;" }
    })
    val restore = account.methods.single { it.name == "<init>" }
    val login = account.methods.single { it.parameterTypes.lastOrNull()?.toString() == "Ljp/pxv/android/domain/auth/entity/PixivOAuth;" }
    for (method in listOf(restore, login)) {
        val instructions = method.implementation!!.instructions
        val index = instructions.indexOfFirst {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            if (method === restore) {
                call?.definingClass == "Ljava/lang/Long;" && call.name == "valueOf" &&
                    call.parameterTypes.first().toString() == "Ljava/lang/String;"
            } else call?.definingClass == "Ljp/pxv/android/domain/auth/entity/OAuthUser;" && call.name == "getId"
        }
        check(index >= 0) { "Pixiv account ID not found" }
        val register = (instructions[index + 1] as OneRegisterInstruction).registerA
        val call = if (method === restore) {
            "invoke-static/range {v$register .. v$register}, $MUTES->restore(Ljava/lang/Long;)V"
        } else {
            "invoke-static/range {v$register .. v${register + 1}}, $MUTES->select(J)V"
        }
        method.addInstructions(index + 2, call)
    }
    account.methods.single { it.returnType == "V" && it.parameterTypes.isEmpty() && it.name != "<clinit>" }
        .addInstructions(0, "invoke-static {}, $MUTES->signOut()V")

    patchWorkMutes(account.type)
    captureMuteCandidate()
}

// Some lists skip the repository's maps and ask each work directly. Derive the getters
// and model types from the repository's own checks, then cover both paths at the source.
private fun BytecodePatchContext.patchWorkMutes(accountType: String) {
    val repo = classDefBy { cls ->
        cls.fields.count { it.type == "Ljava/util/HashMap;" } == 2 &&
            cls.fields.any { it.type == accountType } &&
            cls.methods.any { m -> m.name == "<init>" && m.parameterTypes.size == 6 }
    }
    val predicate = repo.methods.single { it.returnType == "Z" && it.parameterTypes.size == 1 }
    val workType = predicate.parameterTypes.single().toString()
    val refs = predicate.implementation!!.instructions.filterIsInstance<ReferenceInstruction>().map { it.reference }
    val calls = refs.filterIsInstance<MethodReference>()
    val muted = calls.single { it.returnType == "Z" && it.definingClass in classDefBy(workType).interfaces }
    val tags = calls.single { it.definingClass == workType && it.returnType == "Ljava/util/List;" }
    val user = calls.single { it.definingClass == workType && it != tags }
    val id = refs.filterIsInstance<FieldReference>().single { it.definingClass == user.returnType && it.type == "J" }
    val tagName = refs.filterIsInstance<FieldReference>().single { it.type == "Ljava/lang/String;" }
    val tag = mutableClassDefBy(tagName.definingClass)
    check(tag.methods.any { it.name == "getName" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() })
    tag.interfaces.add("Lapp/morphe/extension/pixiv/mute/MuteTag;")

    val models = mutableListOf<String>()
    classDefForEach { if (workType in it.interfaces) models.add(it.type) }
    check(models.size == 2) { "Expected illustration and novel mute getters" }
    for (type in models) {
        val model = mutableClassDefBy(type)
        val getter = model.methods.single { it.name == muted.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        val code = getter.implementation!!.instructions
        check(code.size == 2 && code[0].opcode == Opcode.IGET_BOOLEAN && code[1].opcode == Opcode.RETURN)
        val flag = (code[0] as ReferenceInstruction).reference
        // The original getter reuses p0 for its result. Allocate scratch registers for the user ID and tags.
        val replacement = MutableMethod(ImmutableMethod(
            type, getter.name, getter.parameters, "Z", getter.accessFlags, getter.annotations,
            getter.hiddenApiRestrictions, MutableMethodImplementation(4)
        ))
        replacement.addInstructionsWithLabels(
            0,
            """
            iget-boolean v0, p0, $flag
            if-nez v0, :done
            invoke-interface {p0}, $user
            move-result-object v1
            if-eqz v1, :done
            iget-wide v0, v1, $id
            invoke-interface {p0}, $tags
            move-result-object v2
            invoke-static {v0, v1, v2}, $MUTES->matches(JLjava/util/List;)Z
            move-result v0
            :done
            return v0
            """.trimIndent()
        )
        model.methods.remove(getter)
        model.methods.add(replacement)
    }
}

// The edit endpoint only receives the ID. Save display information from the candidate row
// so the native list can show the name and avatar after a restart without a profile request.
private fun BytecodePatchContext.captureMuteCandidate() {
    val candidate = mutableClassDefBy(classDefByStrings("MuteCandidateUserSetting(user=").single())
    val ctor = candidate.methods.single { it.name == "<init>" }
    val user = classDefBy(ctor.parameterTypes.first().toString())
    val userCtor = user.methods.single { it.name == "<init>" }
    val impl = userCtor.implementation!!
    val words = userCtor.parameterTypes.sumOf { if (it.toString() in listOf("J", "D")) 2 else 1 }
    val first = impl.registerCount - words - 1
    fun field(slot: Int): FieldReference {
        val write = impl.instructions.single {
            it.opcode in listOf(Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT) &&
                (it as TwoRegisterInstruction).registerA == first + slot
        }
        return (write as ReferenceInstruction).reference as FieldReference
    }
    val id = field(1)
    val name = field(3)
    val images = field(6)
    val medium = classDefBy(images.type).fields.single { it.type == "Ljava/lang/String;" }
    check(id.type == "J" && name.type == "Ljava/lang/String;" && ctor.parameterTypes.size == 3)
    val end = ctor.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    ctor.addInstructionsWithLabels(
        end,
        """
        iget-wide p2, p1, $id
        iget-object p0, p1, $name
        iget-object p1, p1, $images
        if-nez p1, :has_image
        const/4 p1, 0x0
        goto :remember
        :has_image
        iget-object p1, p1, $medium
        :remember
        invoke-static {p2, p3, p0, p1}, $MUTES->remember(JLjava/lang/String;Ljava/lang/String;)V
        """.trimIndent()
    )
}
