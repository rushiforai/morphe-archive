/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.isAppClass
import app.morphe.patches.pinterest.misc.extension.patchLog
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.methodsWithString
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.strings
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

private const val BLOCKED_PEOPLE = "$EXTENSION_PACKAGE/ads/BlockedPeople;"
internal const val BLOCK_CHANGED_HOOK = "$BLOCKED_PEOPLE->changed(Ljava/lang/Object;Ljava/lang/String;I)V"
internal const val BLOCK_REPORTED_HOOK = "$BLOCKED_PEOPLE->reported(Ljava/lang/Object;)V"
internal const val BLOCKED_LIST_HOOK = "$BLOCKED_PEOPLE->listed(Ljava/lang/Object;)V"

/** What Pinterest's block result says about itself in its `toString()`. */
internal val BLOCK_RESULT_STRINGS = listOf("Success(uid=", ", blocked=", ", user=")
internal const val BLOCK_REQUEST_STRING = "BlockReportedUserRequest(creatorId="
internal const val BLOCKED_LIST_PATH = "users/blocked/"
internal const val NETWORK_RESPONSE = "Lcom/pinterest/api/adapter/coroutine/NetworkResponse;"

/** One place a hook goes: before the instruction at [index] of [method], handing it register [register]. */
internal class BlockSite(val method: Method, val index: Int, val register: Int)

/**
 * Where Pinterest says who you've blocked (#65): the constructor of the result it builds once a block
 * or an unblock went through ([result]), each read of the report menu's block request after its block
 * went through ([reported], with the request's class and its creator id field for the stub), and the
 * Blocked accounts list's page as it arrives ([listed]).
 */
internal class BlockedPeopleTargets(
    val result: Method,
    val request: ClassDef,
    val creator: FieldReference,
    val reported: List<BlockSite>,
    val listed: BlockSite,
)

/**
 * Finds every place, or null with a warning when one is missing, so the switch stays out rather than
 * half working.
 *
 * The result is the class whose `toString()` says `Success(uid=`, `, blocked=` and `, user=`, and
 * its constructor takes the user (an app class), the id and whether they're blocked now, in that
 * order (14.46.0: `xke0`, built by `ruc` for a profile's Block and Unblock and the Blocked accounts
 * list's Unblock). The report menu's request says `BlockReportedUserRequest(creatorId=`; its id is
 * the first text field its `toString()` reads and its one boolean says whether to show a toast,
 * which Pinterest reads only once the block went through (14.46.0: `ej4`, read in
 * `q740.invokeSuspend` and `ce0.z`). The list is the one interface method whose path is
 * `users/blocked/`, called from one place, whose answer is cast to Pinterest's network response
 * right after (14.46.0: `yye0.e` in `ll4.K`).
 */
internal fun BytecodePatchContext.blockedPeopleOrNull(what: String): BlockedPeopleTargets? {
    fun missing(part: String): BlockedPeopleTargets? {
        patchLog.warning("$what: $part wasn't found, so pins from people you've blocked stay")
        return null
    }
    val resultClass = methodsWithString(BLOCK_RESULT_STRINGS[0]).filter { method ->
        method.name == "toString" && method.parameterTypes.isEmpty() && method.strings().containsAll(BLOCK_RESULT_STRINGS)
    }.map { it.definingClass }.distinct().singleOrNull() ?: return missing("the block result")
    val result = classDefBy(resultClass).methods.singleOrNull { method ->
        val types = method.parameterTypes.map { it.toString() }
        method.name == "<init>" && method.implementation != null && types.size == 3 &&
            isAppClass(types[0]) && types[1] == "Ljava/lang/String;" && types[2] == "Z"
    } ?: return missing("the block result's constructor")

    val requestClass = methodsWithString(BLOCK_REQUEST_STRING).filter { it.name == "toString" && it.parameterTypes.isEmpty() }
        .map { it.definingClass }.distinct().singleOrNull() ?: return missing("the report menu's block request")
    val request = classDefBy(requestClass)
    val describe = request.methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }
    val creator = describe.instructions().firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
        ((instruction as ReferenceInstruction).reference as FieldReference).takeIf {
            it.definingClass == requestClass && it.type == "Ljava/lang/String;"
        }
    } ?: return missing("the block request's creator id")
    val toast = request.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z" }.singleOrNull()
        ?: return missing("the block request's toast flag")
    // The stub reads the id off the request from the extension's own package.
    val creatorField = request.fields.single { it.name == creator.name && it.type == creator.type }
    if (!AccessFlags.PUBLIC.isSet(request.accessFlags) || !AccessFlags.PUBLIC.isSet(creatorField.accessFlags)) {
        return missing("a public creator id on the block request")
    }

    val lists = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT) || !AccessFlags.INTERFACE.isSet(owner.accessFlags)) return@classDefForEach
        owner.methods.filterTo(lists) { method ->
            method.annotations.any { annotation ->
                annotation.elements.any { (it.value as? StringEncodedValue)?.value == BLOCKED_LIST_PATH }
            }
        }
    }
    val list = lists.singleOrNull() ?: return missing("the Blocked accounts list's request")

    val reported = mutableListOf<BlockSite>()
    val listCalls = mutableListOf<BlockSite>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT) || owner.type == requestClass) return@classDefForEach
        for (method in owner.methods) {
            val body = method.instructions()
            body.forEachIndexed { at, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                if (instruction.opcode == Opcode.IGET_BOOLEAN && reference is FieldReference &&
                    reference.definingClass == requestClass && reference.name == toast.name && reference.type == "Z"
                ) {
                    reported += BlockSite(method, at, (instruction as TwoRegisterInstruction).registerB)
                }
                if (reference is MethodReference && reference.definingClass == list.definingClass &&
                    reference.name == list.name && reference.parameterTypes.map { it.toString() } == list.parameterTypes.map { it.toString() }
                ) {
                    // The answer is cast to Pinterest's network response a few instructions on.
                    val cast = (at + 1 until minOf(body.size, at + 8)).firstOrNull { next ->
                        body[next].opcode == Opcode.CHECK_CAST && "${(body[next] as ReferenceInstruction).reference}" == NETWORK_RESPONSE
                    }
                    if (cast != null) listCalls += BlockSite(method, cast + 1, (body[cast] as OneRegisterInstruction).registerA)
                }
            }
        }
    }
    if (reported.isEmpty()) return missing("a read of the block request once its block went through")
    val listed = listCalls.singleOrNull() ?: return missing("the Blocked accounts list's page")
    requireStub(BLOCKED_PEOPLE, "creatorOf")
    // By method and place, so the hooks go in the same way every time this build is patched.
    val sorted = reported.sortedWith(compareBy({ "${it.method.definingClass}->${it.method.name}" }, { it.index }))
    return BlockedPeopleTargets(result, request, creator, sorted, listed)
}

/**
 * Has the block result hand its user, id and new state to the extension first thing in its
 * constructor, each read of the block request hand the request over, and the Blocked accounts list
 * hand over each page's response; writes the stub that reads the creator's id off the request.
 * Goes in once.
 */
internal fun BytecodePatchContext.installBlockedPeople(targets: BlockedPeopleTargets) = with(targets) {
    writeStub(
        BLOCKED_PEOPLE, "creatorOf", 2,
        """
        instance-of v0, p0, ${request.type}
        if-eqz v0, :hush_no_request
        check-cast p0, ${request.type}
        iget-object v0, p0, $creator
        return-object v0
        :hush_no_request
        const/4 v0, 0x0
        return-object v0
        """.trimIndent(),
    )
    val built = mutable(result)
    if (built.calls().none { it.definingClass == BLOCKED_PEOPLE }) {
        // The user, the id and the boolean are p1 to p3; a boolean is an int to the hook.
        built.addInstructions(0, "invoke-static/range { p1 .. p3 }, $BLOCK_CHANGED_HOOK")
    }
    val sites = reported.map { it to BLOCK_REPORTED_HOOK } + (listed to BLOCKED_LIST_HOOK)
    for ((_, inMethod) in sites.groupBy { (site, _) -> "${site.method.definingClass}->${site.method.name}${site.method.parameterTypes}" }) {
        val method = mutable(inMethod.first().first.method)
        if (method.calls().any { it.definingClass == BLOCKED_PEOPLE }) continue
        // The last site goes in first, so the earlier indices still hold.
        for ((site, hook) in inMethod.sortedByDescending { it.first.index }) {
            method.addInstructionsAtControlFlowLabel(
                site.index,
                "invoke-static/range { v${site.register} .. v${site.register} }, $hook",
            )
        }
    }
}
