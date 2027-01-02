package app.lowmist.patches.telegramx.downloads

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/downloads/SaveFilesPatch;"

@Suppress("unused")
val reliableFileSavingPatch = patch(
    name = "Reliable file saving",
    description = "Fixes saving music and other files, which sometimes does nothing and shows no error."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addStrings("lowmist_save_failed" to "Could not save the file")
        addSetting(
            key = "lowmist_reliable_file_saving",
            title = "Reliable file saving",
            summary = "Saves music and files also if the name is already used or not valid, and tells you if it fails"
        )

        SaveToDownloadsFingerprint.method.apply {
            val downloadedFile = mutableClassDefBy(parameterTypes.single().toString())

            // The names of the fields are obfuscated, but each has a different type.
            fun field(type: String) = downloadedFile.fields.single { it.type == type }.also {
                it.accessFlags = (it.accessFlags and AccessFlags.PRIVATE.value.inv()) or AccessFlags.PUBLIC.value
            }

            addInstructions(
                0,
                $$"""
                    invoke-static { }, $$EXTENSION_CLASS->replaceSaving()Z
                    move-result t0
                    if-eqz t0, :original
                    iget-object t0, p0, $${field($$"Lorg/drinkless/tdlib/TdApi$File;")}
                    iget-object t1, p0, $${field("Ljava/lang/String;")}
                    iget-object t2, p0, $${field($$"Lorg/drinkless/tdlib/TdApi$FileType;")}
                    invoke-static { t0, t1, t2 }, $$EXTENSION_CLASS->saveFile(Lorg/drinkless/tdlib/TdApi$File;Ljava/lang/String;Lorg/drinkless/tdlib/TdApi$FileType;)Ljava/io/File;
                    move-result-object t0
                    return-object t0
                    :original
                    nop
                """
            )
        }
    }
}
