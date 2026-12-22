// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.imgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.extension.shared.imgur.bindings.Imgur
import app.edbfi.extension.syncforreddit.imgur.bindings.AlbumRequests
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.VOLLEY_REQUEST
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.layout.glideImageRequestUrl
import app.edbfi.patches.syncforreddit.media.thumbnails.postThumbnail
import app.edbfi.patches.syncforreddit.performRequest
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.stringValue
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.replace

private const val UPLOAD_PROXY = "https://imgur-apiv3.p.rapidapi.com/3/image"
// Sync's link for an album's preview. Imgur.NO_COVER (shared/imgur) hands it back for an album without a cover, and
// ImageServer.PREFIX starts it: keep the three in step.
private const val COVER_PROXY = "https://ap.syncforreddit.com/image?url=imgur-album-"

private val album = klass("Imgur album request") {
    extends("com.android.volley.Request")
    sourceFile("ImgurGalleryRequest.java")
}
private val image = klass("Imgur image request") {
    extends("com.android.volley.Request")
    sourceFile("ImgurSingleImageRequest.java")
}
private val upload = klass("Imgur upload request") {
    extends("com.android.volley.Request")
    sourceFile("UploadImgurRequest.java")
}

private val albumUrl = method("Imgur album URL builder") {
    inClass(album)
    flags(AccessFlags.STATIC)
    params(Type.String)
    returns(Type.String)
}

private val imageUrl = method("Imgur single image URL builder") {
    inClass(image)
    flags(AccessFlags.STATIC)
    params(Type.String)
    returns(Type.String)
}

private val uploadConstructor = method("Imgur upload proxy request constructor") {
    inClass(upload)
    name("<init>")
    strings(UPLOAD_PROXY)
}

private const val REQUEST = VOLLEY_REQUEST
private const val QUEUE = "com.android.volley.RequestQueue"

private val createCall = performRequest.points("Create the cancellable Volley HTTP call") {
    invokeVirtual { owner("okhttp3.OkHttpClient"); name("newCall"); params("okhttp3.Request"); returns("okhttp3.Call") }
}.single().captureArgumentAs("client", 0)

private val uploadManager = klass("Imgur upload dispatcher") { sourceFile("UploadManager.java") }
private val dispatchUpload = method("Queue the editor attachment for upload") {
    inClass(uploadManager)
    flags(AccessFlags.STATIC)
    params("android.content.Context", "android.net.Uri", "com.android.volley.Response\$Listener",
        "com.android.volley.Response\$ErrorListener")
    returns(Type.Void)
    calls(uploadConstructor)
    calls { owner(QUEUE); name("add"); params(REQUEST); returns(REQUEST) }
}
private val uploadQueue = dispatchUpload.field("Sync request queue") { type("Lcom/android/volley/RequestQueue;") }
private val setShouldCache = klass(REQUEST).method("setShouldCache") { params(Type.Boolean); returns(REQUEST) }
private val enqueue = klass(QUEUE).method("add") { params(REQUEST); returns(REQUEST) }

private val commentPreview = method("Imgur comment cover model") {
    strings(COVER_PROXY, "EfficientImageSpan")
    returns(Type.Void)
}

private val imgurHelper = klass("Stock Imgur link helper") {
    sourceFile("ImgurImageHelper.java")
}

// Cuts one path segment of an Imgur link down to the ID; it logs "Error: " if that fails.
private val imgurId = method("Stock Imgur ID cleanup") {
    inClass(imgurHelper)
    flags(AccessFlags.PRIVATE or AccessFlags.STATIC)
    params(Type.String)
    returns(Type.String)
    strings("Error: ")
}

val fixImgur = patch(SyncPatchStrings.fixImgur) {
    description(SyncPatchStrings.fixImgurDescription)
    compatibleWith(syncForReddit)
    dependsOn(imageClient)
    val clientId = stringOption(
        "imgurClientId",
        SyncPatchStrings.imgurClientId,
        SyncPatchStrings.imgurClientIdDescription,
        // RedReader's public Imgur client, as in the Morphe bundle.
        default = "c3713d9e7674477",
        required = true,
    )

    execute {
        val id = ImgurOptions.clientId(options[clientId])

        val headers = listOf(album, image, upload).map { owner ->
            owner.method("getHeaders") {
                params()
                returns("java.util.Map")
            }.also { it.method }
        }
        val uploadMethod = uploadConstructor.method
        createCall.index
        AlbumRequests.forMetadata.target.method
        val albumType = album.descriptor
        val imageType = image.descriptor
        val uploadType = uploadConstructor.owner
        val uploadProto = uploadMethod.proto
        dispatchUpload.method
        uploadQueue.ref
        setShouldCache.method
        enqueue.method
        val commentMethod = commentPreview.method
        check(uploadMethod.instructions.count { it.stringValue == UPLOAD_PROXY } == 1)
        check(commentMethod.instructions.count { it.stringValue == COVER_PROXY } == 1)
        albumUrl.method
        imageUrl.method
        imgurId.method
        postThumbnail.method
        glideImageRequestUrl.index

        // Newer Imgur links put a title before the ID (/a/funny-cat-AbC1234), which the app would cut to "funny".
        imgurId.before { param(0).assign(Imgur.withoutTitle(param(0))) }
        // The app's album and image URLs, also its cache keys, move from its developer's mirror to Imgur's API.
        albumUrl.after { result.assign(AlbumRequests.apiUrl(result)) }
        imageUrl.after { result.assign(AlbumRequests.apiUrl(result)) }
        headers.forEach { target ->
            target.after {
                val url = thisObject.callVirtual("com.android.volley.Request", "getUrl", "()Ljava/lang/String;")
                result.assign(Imgur.headers(url, result, string(id)))
            }
        }
        uploadMethod.replaceAllStrings(UPLOAD_PROXY, "https://api.imgur.com/3/image")
        createCall.before {
            val client = capture("client")
            whenInstanceOf(param(0), albumType) { client.assign(AlbumRequests.forMetadata(client)) } otherwise {
                whenInstanceOf(param(0), imageType) { client.assign(AlbumRequests.forMetadata(client)) }
            }
        }
        // The retired availability request wraps the real upload. Queue the editor's request directly.
        dispatchUpload.replace {
            val attachment = newInstance(uploadType, uploadProto, param(0), param(1), param(2), param(3))
            attachment.call(setShouldCache, bool(false))
            staticField(uploadQueue).call(enqueue, attachment)
            returnVoid()
        }
        // The comment preview of an album, https://imgur.com/a/<id>, becomes its cover's thumbnail as Glide loads it,
        // or without one Sync's own image server link, which the image client fails on the phone.
        commentMethod.replaceAllStrings(COVER_PROXY, "https://imgur.com/a/")
        postThumbnail.after { result.assign(Imgur.postCoverModel(param(0), result)) }
        glideImageRequestUrl.before {
            val url = capture("url")
            url.assign(Imgur.resolveCoverModel(url, string(id)))
        }
    }
}
