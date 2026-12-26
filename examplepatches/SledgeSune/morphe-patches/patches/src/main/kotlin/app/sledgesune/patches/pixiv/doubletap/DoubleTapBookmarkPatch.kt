package app.sledgesune.patches.pixiv.doubletap

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

private const val EXTENSION_CLASS = "Lapp/sledgesune/extension/pixiv/DoubleTapBookmarkPatch;"

/**
 * Builds the intent that opens the work page from a list: `(Context, List works, int position, ...)`.
 * 6.207.0: `d94.a`, 6.203.0: `a54.a`.
 */
private object OpenWorkIntentFingerprint : Fingerprint(
    returnType = "Landroid/content/Intent;",
    strings = listOf("ILLUSTS_POSITION", "LIST_HASH", "NEXT_URL"),
)

@Suppress("unused")
val doubleTapBookmarkPatch = bytecodePatch(
    name = "Double-tap to bookmark",
    description = "Double-tap a picture to like (bookmark) it, with a heart animation: on a work's page, in lists, " +
        "on the home feed and on the Discovery page. A single tap still opens the picture, just a moment later.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXIV)

    extendWith("extensions/pixiv.mpe")

    execute {
        mutableClassDefBy("Ljp/pxv/android/Pixiv;").methods.first { it.name == "onCreate" }.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->install(Landroid/app/Application;)V",
        )

        val openWork = OpenWorkIntentFingerprint.method
        check(openWork.parameterTypes.take(3).map { it.toString() }
            == listOf("Landroid/content/Context;", "Ljava/util/List;", "I")) { "Open-work intent: parameters changed" }
        openWork.addInstructions(
            0,
            "invoke-static/range { p2 .. p3 }, $EXTENSION_CLASS->onOpenWork(Ljava/util/List;I)V",
        )

        // The home feed starts the work page from its fragment; this is where a second tap can still stop it.
        mutableClassDefBy("Landroidx/fragment/app/Fragment;").methods.first {
            it.name == "startActivity" && it.parameterTypes.map(Any::toString) == listOf("Landroid/content/Intent;")
        }.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS->holdLaunch(Ljava/lang/Object;Landroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :start
                return-void
                :start
                nop
            """,
        )
    }
}
