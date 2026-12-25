// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.morecomments

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.addToClass
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.find
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.newMethod
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.smali
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private val MORE_COMMENTS = facade("MoreComments")
private const val OBJECT = "Ljava/lang/Object;"

/** The field the loader keeps its CommentRequest in. */
private const val REQUEST = "edbfiRequest"

@Suppress("unused")
val fixMoreCommentsPatch =
    catalogPatch(Catalog.MORECOMMENTS) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // CommentRequest reads the form's pairs through a compile-only stub.
            RifMembers.PAIR.forEach { it.smali() }

            val constructor = RifMembers.MORE_COMMENTS_INIT.mutable()
            val loader = constructor.definingClass
            val request = "$loader->$REQUEST:$OBJECT"
            val loaderClass = mutableClassDefBy(loader)
            if (loaderClass.fields.any { it.name == REQUEST }) throw PatchException("$loader already has a field $REQUEST")
            val flags = AccessFlags.PRIVATE.value or AccessFlags.SYNTHETIC.value
            loaderClass.fields.add(ImmutableField(loader, REQUEST, OBJECT, flags, null, null, null).toMutable())
            val headers = RifMembers.LOADER_HEADERS.find()
            newMethod(
                loader,
                headers.name,
                headers.parameterTypes.map { it.toString() },
                "V",
                AccessFlags.PROTECTED.value,
                locals = 1,
                """
                    iget-object v0, p0, $request
                    invoke-static { v0, p3, p4 }, ${MORE_COMMENTS["sending"]}
                    invoke-super { p0, p1, p2, p3, p4 }, ${headers.smali()}
                    return-void
                """,
            ).addToClass()
            // The loader hands its superclass's constructor the endpoint and the form. The form's register holds the request
            // until the form is needed. Before that constructor, one can already write a field of its own class, as those of
            // inner classes do.
            val send = constructor.only("request", callOf(RifMembers.LOADER_INIT))
            val (self, _, endpoint, form) = constructor.registers(send)
            constructor.insert(
                send,
                """
                    invoke-static { v$form }, ${MORE_COMMENTS["request"]}
                    move-result-object v$form
                    iput-object v$form, v$self, $request
                    invoke-static { v$form, v$endpoint }, ${MORE_COMMENTS["uri"]}
                    move-result-object v$endpoint
                    invoke-static { v$form }, ${MORE_COMMENTS["form"]}
                    move-result-object v$form
                """,
            )
            RifMembers.PARSE_MORE_COMMENTS.mutable().insert(
                0,
                """
                    iget-object v0, p0, $request
                    invoke-static { }, ${RifMembers.USER_AGENT.smali()}
                    move-result-object v1
                    invoke-static { v0, p0, p1, v1 }, ${MORE_COMMENTS["answer"]}
                    move-result-object p1
                """,
                locals = 2,
            )
            fillStandIn(MORE_COMMENTS.method("isLoadCanceled"), RifMembers.LOAD_CANCELED)
        }
    }
