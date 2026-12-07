package app.saurabh.patches.flipkart.ads


import app.saurabh.patches.shared.Constants.AD_FILTER_CLASS
import app.saurabh.patches.flipkart.ads.ResponseConvertFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * Internal patch shared by all three ad-block patches: merges the extension into the app and
 * routes every Gson response reader through AdFilter.filter() before it is parsed.
 */
val adFilterHookPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        // p0 = this, p1 = okhttp3.c0 (response body), p2 = java.io.Reader
        ResponseConvertFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $AD_FILTER_CLASS->filter(Ljava/io/Reader;)Ljava/io/Reader;
                move-result-object p2
            """
        )
    }
}
