package app.lchanc3.patches.jptt.clone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * `ImageUploadUtil.dispatchTakePictureIntent()`, which passes a hardcoded
 * FileProvider authority instead of deriving it from the package name.
 *
 * The call it hands the authority to is `FileProvider.getUriForFile()`, matched
 * by its signature alone: from 3.9.8 on JPTT obfuscates androidx, which keeps
 * the FileProvider class its manifest names but renames the method.
 */
internal object DispatchTakePictureIntentFingerprint : Fingerprint(
    definingClass = "Lcom/joshua/jptt/picupload/ImageUploadUtil;",
    name = "dispatchTakePictureIntent",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "I"),
    filters = listOf(
        string("com.joshua.jptt.provider"),
        methodCall(
            definingClass = "Landroidx/core/content/FileProvider;",
            parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/io/File;"),
            returnType = "Landroid/net/Uri;",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately(),
        ),
    ),
)
