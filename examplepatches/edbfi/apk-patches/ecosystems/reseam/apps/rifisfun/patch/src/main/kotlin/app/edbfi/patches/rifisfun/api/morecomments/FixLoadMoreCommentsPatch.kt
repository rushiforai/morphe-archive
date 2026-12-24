// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.api.morecomments

import app.edbfi.extension.rifisfun.bindings.MoreComments
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.api.spoofclient.userAgent
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.Type
import app.reseam.patch.addMethod
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.reserveLocal
import app.reseam.patch.types.NewField

private const val URI = "android.net.Uri"
private const val INPUT_STREAM = "java.io.InputStream"

private val requestArguments = method("morechildren request arguments") {
    strings("link_id", "api_type", "children", "sort")
    returns("java.util.ArrayList")
    paramCount(4)
    param(0, "com.andrewshu.android.reddit.things.objects.ThreadThing")
    param(1, Type.String)
    param(2, "[Ljava/lang/String;")
}

private val requestConstructor = method("morechildren loader constructor") {
    name("<init>")
    calls(requestArguments)
    paramCount(4)
}

// The loader's call of its request superclass's constructor with the endpoint and the form.
private val sendRequest = requestConstructor.points("initialize morechildren request") {
    invokeDirect {
        name("<init>")
        params("android.content.Context", URI, "java.util.List")
    }
}.single().captureArgumentAs("endpoint", 2).captureArgumentAs("form", 3)

private val moreCommentsLoader = classTarget("rif more comments loader") { requestConstructor.method.classDef }
private val requestLoader = classTarget("rif request loader") {
    klass(checkNotNull(moreCommentsLoader.classDef.superclass)).classDef
}
private val asyncLoader = classTarget("rif AsyncTaskLoader") {
    klass(checkNotNull(requestLoader.classDef.superclass)).classDef
}

// The request loader's hook that adds the token to each request its engine builds, with the token and the URI after
// the engine moved it to oauth.reddit.com. A loader may override it; it calls the engine's own.
private val requestHeaders = method("rif request loader headers") {
    inClass(requestLoader)
    flags(AccessFlags.PROTECTED)
    returns(Type.Void)
    paramCount(4)
    param(2, Type.String)
    param(3, URI)
}

// AndroidX's AsyncTaskLoader.isLoadInBackgroundCanceled(), renamed: rif cancels a load without interrupting it.
private val loadCanceled = method("rif loader load canceled") {
    inClass(asyncLoader)
    flags(AccessFlags.PUBLIC)
    params()
    returns(Type.Boolean)
}

private val parseReply = method("Parse more comments reply") {
    inClass(moreCommentsLoader)
    params(INPUT_STREAM)
    returns("java.util.List")
    calls { owner("com.andrewshu.android.reddit.comments.more.MoreCommentsResponseJsonData") }
}

private const val REQUEST = "edbfiRequest"

val fixLoadMoreComments = patch(RifPatchStrings.fixLoadMoreComments) {
    description(RifPatchStrings.fixLoadMoreCommentsDescription)
    compatibleWith(rifIsFun)
    execute {
        // CommentRequest reads the two public fields of rif's R8-renamed AndroidX Pair through a compile-only stub.
        val pair = klass("androidx.core.util.c").classDef
        for (name in listOf("a", "b")) {
            val field = pair.instanceFields.singleOrNull { it.name == name }
            check(field?.fieldType == Type.Object && (field.accessFlags.toInt() and AccessFlags.PUBLIC) != 0) {
                "Expected public Object $name on rif's form pair"
            }
        }
        val loader = moreCommentsLoader.classDef
        check(loader.method(requestHeaders.name, requestHeaders.proto) == null) {
            "rif's more comments loader already overrides its request headers"
        }
        check(loader.field(REQUEST) == null) { "rif's more comments loader already has a field $REQUEST" }
        loader.addField(NewField(REQUEST, Type.Object, (AccessFlags.PRIVATE or AccessFlags.SYNTHETIC).toUInt(), null))
        val requestField = field(moreCommentsLoader.descriptor, REQUEST, Type.Object)

        // The loader's constructor runs this before its superclass's, so the request is kept on the loader once it
        // exists.
        val request = requestConstructor.reserveLocal("request", Type.Object)
        sendRequest.before {
            local(request).assign(MoreComments.request(capture("form")))
            capture("endpoint").assign(MoreComments.uri(local(request), capture("endpoint")))
            capture("form").assign(MoreComments.form(local(request)))
        }
        sendRequest.after { thisObject.set(requestField, local(request)) }
        // rif's engine calls this for every request it builds, retries included, with the token it sends and where.
        moreCommentsLoader.addMethod(requestHeaders.name, requestHeaders.proto, accessFlags = AccessFlags.PROTECTED) {
            MoreComments.sending(thisObject.field(requestField), param(2), param(3))
            thisObject.callSuper(requestLoader.descriptor, requestHeaders.name, requestHeaders.proto,
                param(0), param(1), param(2), param(3))
            returnVoid()
        }
        MoreComments.isLoadCanceled.implement {
            returnValue(param(0).cast(asyncLoader.descriptor).call(loadCanceled))
        }
        parseReply.before {
            param(0).assign(MoreComments.answer(thisObject.field(requestField), thisObject, param(0), call(userAgent)))
        }
    }
}
