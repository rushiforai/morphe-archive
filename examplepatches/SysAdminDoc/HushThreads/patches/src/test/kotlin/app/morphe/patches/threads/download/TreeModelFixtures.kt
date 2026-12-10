/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.download

import app.morphe.FixtureDex
import app.morphe.PerBuild
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.io.File

/**
 * The post's and user's live tree models of a build and the classes holding their data, read apart
 * from the patches: each model is the class answering its type name whose constructor takes a tree,
 * and its data's class is what that constructor takes after the session. Tests that patch against
 * the models load these into their contexts.
 */
internal object TreeModelFixtures {
    class Models(val post: String, val user: String, val classes: Map<String, ClassDef>) {
        /** The class holding [model]'s data. */
        fun holder(model: String): String = classes.getValue(model).methods.first { it.isTreeModelConstructor() }
            .parameterTypes[3].toString()

        /** [model]'s field holding its data, as `Lmodel;->name:Lholder;`. */
        fun data(model: String): String = classes.getValue(model).fields
            .single { it.type == holder(model) && !AccessFlags.STATIC.isSet(it.accessFlags) }
            .let { "$model->${it.name}:${it.type}" }

        /**
         * The field of [model]'s data that the model hands out for the server's field [name]: what
         * each case for the hash of [name] in the model's `Object`-answering readers reads off the
         * data. Every case has to read the same one.
         */
        fun field(model: String, name: String): FieldReference {
            val data = data(model)
            val reads = classes.getValue(model).methods.filter { it.returnType == "Ljava/lang/Object;" }.flatMap { method ->
                val body = method.implementation?.instructions?.toList().orEmpty()
                cases(method, name.hashCode()).mapNotNull { at ->
                    val first = body.getOrNull(at)?.takeIf { it.opcode == Opcode.IGET_OBJECT } as? ReferenceInstruction
                    val second = body.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT } as? ReferenceInstruction
                    if (first?.reference?.toString() == data) second?.reference as? FieldReference else null
                }
            }
            return reads.distinctBy { it.toString() }.single()
        }
    }

    private val read = PerBuild<Models>()

    fun of(build: File): Models = read.getOrPut(build) {
        val models = FixtureDex.classesWhere(build, { true }) { it.isTreeModelConstructor() }
            .filter { it.isTreeModel(POST_TYPE_NAME) || it.isTreeModel(USER_TYPE_NAME) }
        val post = models.single { it.isTreeModel(POST_TYPE_NAME) }
        val user = models.single { it.isTreeModel(USER_TYPE_NAME) }
        val holders = models.flatMap { model ->
            model.methods.filter { it.isTreeModelConstructor() }.map { it.parameterTypes[3].toString() }
        }.toSet()
        Models(post.type, user.type, models.associateBy { it.type } + FixtureDex.classes(build, holders))
    }

    /** The index of each instruction a switch in [method] jumps to for [key]. */
    fun cases(method: Method, key: Int): List<Int> {
        val body = method.implementation?.instructions?.toList().orEmpty()
        val starts = IntArray(body.size + 1)
        body.forEachIndexed { i, instruction -> starts[i + 1] = starts[i] + instruction.codeUnits }
        fun at(address: Int) = starts.indexOf(address).takeIf { it in body.indices }
        return body.indices.filter { body[it].opcode == Opcode.SPARSE_SWITCH || body[it].opcode == Opcode.PACKED_SWITCH }
            .flatMap { switch ->
                val payload = at(starts[switch] + (body[switch] as OffsetInstruction).codeOffset)?.let { body[it] } as? SwitchPayload
                payload?.switchElements.orEmpty().filter { it.key == key }.mapNotNull { at(starts[switch] + it.offset) }
            }
    }
}
