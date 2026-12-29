package app.charlesattend.patches.bereal.savepost

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Sends the uploaded post to the server: createPost(corePost, pathBuckets, continuation).
 * The app uses the string only for errors.
 */
internal object CreatePostFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        // if (error != null) goto error
        opcode(Opcode.IF_NEZ),
        string("postService.createPost"),
    ),
)
