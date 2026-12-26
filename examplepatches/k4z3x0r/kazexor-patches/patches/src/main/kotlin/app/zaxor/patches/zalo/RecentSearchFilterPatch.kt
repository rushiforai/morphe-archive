/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val RECENT_FILTER = "Lapp/zaxor/extension/zalo/messages/RecentSearchFilter;"
private const val PROFILE = "Lcom/zing/zalo/control/ContactProfile;"
private const val LIST_TYPE = "Ljava/util/List;"

private object RecentSearchMerge : Fingerprint(
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("features@globalsearch@globalsearch_v3@recent_search@contact_shown"),
        string("), OAs ("),
        string("Load searched history: Contacts ("),
    ),
)

private class SearchModel(vararg labels: String) : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    filters = labels.map { string(it) },
)

private val messageResults = SearchModel(", messages=", ", filterData=", "MessageSearchData(query=")
private object CompactMessageOwner : Fingerprint(
    parameters = listOf("L", "I"),
    returnType = "V",
    filters = listOf(string("TEXT_SEARCH"), string("OWNER_UID"), string("OWNER_DISPLAY_NAME")),
)

private val localResults = SearchModel("LocalContactData(query=", ", groups=", ", sortedContacts=", ", hiddenConversation=")
private val remoteResults = SearchModel("RemoteSearchData(query=", ", newOAs=", ", usernameOAs=", ", miniApps=")
private val contactResults = SearchModel("ContactSearchResult(phoneContacts=", ", emailContacts=", ", oaContactByUsername=")

// One shared dependency so either selection works independently of the contacts grid.
internal val recentSearchFilterPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        check(RecentSearchMerge.matchAll(1..1).size == 1)
        val method = RecentSearchMerge.method
        val code = checkNotNull(method.implementation).instructions.toList()
        val merge = code.indices.single { i ->
            val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
            code[i].opcode == Opcode.INVOKE_STATIC && ref?.returnType == "Ljava/util/ArrayList;" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/Collection;", "Ljava/lang/Iterable;")
        }
        val call = code[merge] as FiveRegisterInstruction
        fun source(index: Int, destination: Int, cast: String): Int {
            val move = code[index] as TwoRegisterInstruction
            val conversion = code[index + 1]
            check(move.opcode == Opcode.MOVE_OBJECT && move.registerA == destination)
            check(conversion.opcode == Opcode.CHECK_CAST && (conversion as OneRegisterInstruction).registerA == destination)
            check((conversion as ReferenceInstruction).reference.toString() == cast)
            return move.registerB
        }
        val contacts = source(merge - 4, call.registerC, "Ljava/util/Collection;")
        val accounts = source(merge - 2, call.registerD, "Ljava/lang/Iterable;")
        check(contacts != accounts)
        val cast = code[merge - 5]
        check(cast.opcode == Opcode.CHECK_CAST && (cast as OneRegisterInstruction).registerA == accounts &&
            (cast as ReferenceInstruction).reference.toString() == LIST_TYPE)
        check(code.drop(merge).any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>" &&
                ref.parameterTypes.map { t -> t.toString() } == listOf(LIST_TYPE, LIST_TYPE) &&
                (it as FiveRegisterInstruction).registerE == accounts
        })
        val ctor = classDefBy(PROFILE).methods.single {
            it.name == "<init>" && it.parameterTypes.map { t -> t.toString() } == listOf("Lorg/json/JSONObject;")
        }
        val body = checkNotNull(ctor.implementation).instructions.toList()
        fun profileField(key: String) = body.indices.mapNotNull { i ->
            if (((body[i] as? ReferenceInstruction)?.reference as? StringReference)?.string != key) return@mapNotNull null
            val getter = (body.getOrNull(i + 1) as? ReferenceInstruction)?.reference as? MethodReference
            val result = body.getOrNull(i + 2) as? OneRegisterInstruction ?: return@mapNotNull null
            val store = body.getOrNull(i + 3) as? TwoRegisterInstruction ?: return@mapNotNull null
            if (getter?.definingClass != "Lorg/json/JSONObject;" || getter.name != "optString" ||
                result.opcode != Opcode.MOVE_RESULT_OBJECT || store.opcode != Opcode.IPUT_OBJECT ||
                store.registerA != result.registerA) return@mapNotNull null
            ((store as ReferenceInstruction).reference as FieldReference).takeIf {
                it.definingClass == PROFILE && it.type == "Ljava/lang/String;"
            }?.name
        }.single()
        bakeStringStub(RECENT_FILTER, "profileUidField", profileField("uid"))
        bakeStringStub(RECENT_FILTER, "profileNameField", profileField("dpn"))

        // Cross-check the ordered list fields printed by each data class against the
        // actual constructor stores. Never edit the input list, query or storage calls.
        fun installModel(model: SearchModel, vararg handlers: String?) {
            check(model.matchAll(1..1).size == 1)
            val owner = model.originalMethod.definingClass
            val fields = checkNotNull(model.originalMethod.implementation).instructions.mapNotNull { ins ->
                if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                ((ins as ReferenceInstruction).reference as FieldReference).takeIf {
                    it.definingClass == owner && it.type == LIST_TYPE
                }?.name
            }
            check(fields.size == handlers.size && fields.distinct().size == fields.size)
            val constructor = mutableClassDefBy(owner).methods.single { candidate ->
                candidate.name == "<init>" && candidate.parameterTypes.count { it.toString() == LIST_TYPE } == fields.size
            }
            val implementation = checkNotNull(constructor.implementation)
            val instructions = implementation.instructions.toList()
            val parameterTypes = constructor.parameterTypes.map { it.toString() }
            val receiver = implementation.registerCount - 1 - parameterTypes.sumOf { type ->
                if (type == "J" || type == "D") 2.toInt() else 1.toInt()
            }
            var nextParameter = receiver + 1
            val listArguments = parameterTypes.mapNotNull { type ->
                val register = nextParameter
                nextParameter += if (type == "J" || type == "D") 2 else 1
                register.takeIf { type == LIST_TYPE }
            }
            val init = instructions.indices.single { i ->
                val call = instructions[i] as? FiveRegisterInstruction ?: return@single false
                instructions[i].opcode == Opcode.INVOKE_DIRECT && call.registerC == receiver &&
                    (instructions[i] as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/Object;-><init>()V"
            }
            val stores = instructions.indices.filter { index ->
                val ins = instructions[index]
                ins.opcode == Opcode.IPUT_OBJECT && ((ins as ReferenceInstruction).reference as FieldReference).type == LIST_TYPE
            }
            check(stores.size == fields.size)
            for (i in stores.indices.reversed()) {
                val index = stores[i]
                val store = instructions[index]
                val field = (store as ReferenceInstruction).reference as FieldReference
                check(field.definingClass == owner && field.name == fields[i])
                val assignment = store as TwoRegisterInstruction
                check(index > init && assignment.registerB == receiver && assignment.registerA == listArguments[i]) {
                    "Search list field is not initialized directly from its stock argument"
                }
                val handler = handlers[i] ?: continue
                val register = assignment.registerA
                assertRegistersNotWritten(instructions.take(index), intArrayOf(receiver, register), "Search list constructor")
                constructor.addInstructions(index, """
                    invoke-static/range {v$register .. v$register}, $RECENT_FILTER->$handler($LIST_TYPE)$LIST_TYPE
                    move-result-object v$register
                """.trimIndent())
            }
        }
        // Follow the exact field chain used when opening a compact search result.
        // The sender of a group message is not the owner of that conversation.
        check(CompactMessageOwner.matchAll(1..1).size == 1)
        val opener = CompactMessageOwner.originalMethod
        val reads = checkNotNull(opener.implementation).instructions.toList()
        val key = reads.indices.single { i ->
            ((reads[i] as? ReferenceInstruction)?.reference as? StringReference)?.string == "OWNER_UID"
        }
        val write = reads[key + 2] as FiveRegisterInstruction
        val put = (write as ReferenceInstruction).reference as MethodReference
        check(put.name == "putString" && put.definingClass == "Landroid/os/BaseBundle;" &&
            write.registerD == (reads[key] as OneRegisterInstruction).registerA)
        fun read(index: Int): FieldReference {
            val ins = reads[index]
            check(ins.opcode == Opcode.IGET_OBJECT)
            return (ins as ReferenceInstruction).reference as FieldReference
        }
        val owner = read(key + 1)
        val ownerRead = reads[key + 1] as TwoRegisterInstruction
        check(ownerRead.registerA == write.registerE && owner.type == "Ljava/lang/String;")
        val pair = (0 until key - 1).single { i ->
            if (reads[i].opcode != Opcode.IGET_OBJECT || reads[i + 1].opcode != Opcode.IGET_OBJECT) return@single false
            val first = reads[i] as TwoRegisterInstruction
            val next = reads[i + 1] as TwoRegisterInstruction
            read(i).definingClass == opener.parameterTypes.first().toString() && read(i).type == read(i + 1).definingClass &&
                first.registerA == next.registerB && next.registerA == ownerRead.registerB && read(i + 1).type == owner.definingClass
        }
        bakeStringStub(RECENT_FILTER, "messageOwnerPath", listOf(read(pair), read(pair + 1), owner).joinToString(",") { it.name })
        installModel(messageResults, "typedMessages")
        // Local utilities, OA ad cards and mini apps have different models and stay intact.
        installModel(localResults, "typedContacts", "typedContacts", "typedContacts", null, "typedContacts", "typedContacts")
        installModel(remoteResults, "typedAccounts", "typedAccounts", null, null)
        installModel(contactResults, "typedContacts", "typedContacts", "typedAccounts")
        // Only replace the two in-memory inputs, after coroutine resumption and before sorting.
        method.addInstructions(merge - 4, """
            invoke-static/range {v$contacts .. v$contacts}, $RECENT_FILTER->contacts($LIST_TYPE)$LIST_TYPE
            move-result-object v$contacts
            invoke-static/range {v$accounts .. v$accounts}, $RECENT_FILTER->accounts($LIST_TYPE)$LIST_TYPE
            move-result-object v$accounts
        """.trimIndent())
    }
}
