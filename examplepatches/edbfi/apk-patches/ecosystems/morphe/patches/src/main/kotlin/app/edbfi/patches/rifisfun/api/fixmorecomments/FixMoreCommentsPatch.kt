// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.fixmorecomments

import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.matchUserAgent
import app.edbfi.patches.rifisfun.misc.extension.EXTENSION
import app.edbfi.patches.rifisfun.misc.extension.extensionPatch
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.addToClass
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.newMethod
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.parameterList
import app.edbfi.patches.shared.smali
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val MORE_COMMENTS = "$EXTENSION/MoreComments;"
private const val OBJECT = "Ljava/lang/Object;"
private const val URI = "Landroid/net/Uri;"

@Suppress("unused")
val fixMoreCommentsPatch =
    patch(
        name = "Fix load more comments",
        description = "Fixes \"load more comments\" not loading further comments.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            checkFormPair()
            val loader = MoreCommentsFormFingerprint.matchSingle().originalMethod.definingClass
            val requestLoader = superclass(loader)
            val headers = RequestHeadersFingerprint(requestLoader.type).matchSingle().originalMethod
            val loadCanceled = LoadCanceledFingerprint(superclass(requestLoader.type).type).matchSingle().originalMethod
            val parser = MoreCommentsParserFingerprint(loader).matchSingle().method

            val userAgent = matchUserAgent().originalMethod
            // The loader hands its superclass's constructor the endpoint and the form.
            val constructor = MoreCommentsConstructorFingerprint(loader).matchSingle().method
            val calls = constructor.instructions.withIndex().filter { (_, instruction) ->
                instruction.getReference<MethodReference>()?.let {
                    it.definingClass == requestLoader.type && it.name == "<init>" && it.parameterList == "Landroid/content/Context;${URI}Ljava/util/List;"
                } == true
            }
            val send = calls.one("request in $loader's constructor").index
            val call = constructor.getInstruction<FiveRegisterInstruction>(send)
            val (self, endpoint, form) = Triple(call.registerC, call.registerE, call.registerF)

            val request = "$loader->edbfiRequest:$OBJECT"
            val edits = listOf(
                newMethod(
                    loader,
                    headers.name,
                    headers.parameterTypes.map { it.toString() },
                    "V",
                    AccessFlags.PROTECTED.value,
                    locals = 1,
                    """
                        iget-object v0, p0, $request
                        invoke-static { v0, p3, p4 }, $MORE_COMMENTS->sending(${OBJECT}Ljava/lang/String;$URI)V
                        invoke-super { p0, p1, p2, p3, p4 }, ${headers.smali()}
                        return-void
                    """,
                ).addToClass(),
                Edit {
                    val flags = AccessFlags.PRIVATE.value or AccessFlags.SYNTHETIC.value
                    mutableClassDefBy(loader).fields.add(ImmutableField(loader, "edbfiRequest", OBJECT, flags, null, null, null).toMutable())
                },
                // The form's register holds the request until the form is needed. Before its superclass's constructor, a
                // constructor can already write a field of its own class, as those of inner classes do.
                constructor.insert(
                    send,
                    """
                        invoke-static { v$form }, $MORE_COMMENTS->request(Ljava/util/List;)$OBJECT
                        move-result-object v$form
                        iput-object v$form, v$self, $request
                        invoke-static { v$form, v$endpoint }, $MORE_COMMENTS->uri($OBJECT$URI)$URI
                        move-result-object v$endpoint
                        invoke-static { v$form }, $MORE_COMMENTS->form($OBJECT)Ljava/util/List;
                        move-result-object v$form
                    """,
                ),
                parser.insert(
                    0,
                    """
                        iget-object v0, p0, $request
                        invoke-static { }, ${userAgent.smali()}
                        move-result-object v1
                        invoke-static { v0, p0, p1, v1 }, $MORE_COMMENTS->answer($OBJECT${OBJECT}Ljava/io/InputStream;Ljava/lang/String;)Ljava/io/InputStream;
                        move-result-object p1
                    """,
                    locals = 2,
                ),
                fillStandIn(
                    "$MORE_COMMENTS->isLoadCanceled($OBJECT)Z",
                    locals = 0,
                    """
                        check-cast p0, ${loadCanceled.definingClass}
                        invoke-virtual { p0 }, ${loadCanceled.smali()}
                        move-result p0
                        return p0
                    """,
                ),
            )
            edits.forEach { it.apply() }
        }
    }

/** CommentRequest reads the two public fields of rif's R8-renamed AndroidX Pair through a compile-only stub. */
private fun checkFormPair() {
    val pair = classDefByOrNull("Landroidx/core/util/c;") ?: throw PatchException("Missing rif form pair")
    for (name in listOf("a", "b")) {
        val field = pair.instanceFields.singleOrNull { it.name == name }
        if (field?.type != OBJECT || !AccessFlags.PUBLIC.isSet(field.accessFlags)) {
            throw PatchException("Expected public Object $name on rif's form pair")
        }
    }
}

private fun superclass(type: String): ClassDef = classDefByOrNull(type)?.superclass?.let { classDefByOrNull(it) } ?: throw PatchException("No superclass of $type")
