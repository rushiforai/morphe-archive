// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.api.morecomments

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.MoreComments
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.Type
import app.reseam.patch.addMethod
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.reserveLocal
import app.reseam.patch.types.NewField

private const val REQUEST = "edbfiRequest"

// The loader's call of its request superclass's constructor with the endpoint and the form.
private val sendRequest = RifMembers.MORE_COMMENTS_INIT.target().points("initialize morechildren request") {
    calls(RifMembers.LOADER_INIT.target())
}.single().captureArgumentAs("endpoint", 2).captureArgumentAs("form", 3)

val fixLoadMoreComments = patch(RifPatchStrings.morecomments) {
    description(RifPatchStrings.morecommentsDescription)
    compatibleWith(rifIsFun)
    execute {
        // CommentRequest reads the form's pairs through a compile-only stub.
        RifMembers.PAIR.forEach { it.target().ref }
        val headers = RifMembers.LOADER_HEADERS.target()
        val loader = klass(RifMembers.MORE_COMMENTS_INIT.owner)
        check(loader.classDef.method(headers.name, headers.proto) == null) { "rif's more comments loader already overrides its request headers" }
        check(loader.classDef.field(REQUEST) == null) { "rif's more comments loader already has a field $REQUEST" }
        loader.classDef.addField(NewField(REQUEST, Type.Object, (AccessFlags.PRIVATE or AccessFlags.SYNTHETIC).toUInt(), null))
        val requestField = field(loader.descriptor, REQUEST, Type.Object)

        // The loader's constructor runs this before its superclass's, so the request is kept on the loader once it
        // exists.
        val request = RifMembers.MORE_COMMENTS_INIT.target().reserveLocal("request", Type.Object)
        sendRequest.before {
            local(request).assign(MoreComments.request(capture("form")))
            capture("endpoint").assign(MoreComments.uri(local(request), capture("endpoint")))
            capture("form").assign(MoreComments.form(local(request)))
        }
        sendRequest.after { thisObject.set(requestField, local(request)) }
        // rif's engine calls this for every request it builds, retries included, with the token it sends and where.
        loader.addMethod(headers.name, headers.proto, accessFlags = AccessFlags.PROTECTED) {
            MoreComments.sending(thisObject.field(requestField), param(2), param(3))
            thisObject.callSuper(headers.owner, headers.name, headers.proto,
                param(0), param(1), param(2), param(3))
            returnVoid()
        }
        MoreComments.isLoadCanceled.implement {
            val loadCanceled = RifMembers.LOAD_CANCELED.target()
            returnValue(param(0).cast(loadCanceled.owner).call(loadCanceled))
        }
        RifMembers.PARSE_MORE_COMMENTS.target().before {
            param(0).assign(MoreComments.answer(thisObject.field(requestField), thisObject, param(0), call(RifMembers.USER_AGENT.target())))
        }
    }
}
