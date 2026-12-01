package app.bin0culars.patches.reddit.layout.textsize

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/TextSizePatch;"

internal object TextSizeStepsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        literal(0x3fa66666),
        literal(0x3fc00000),
        literal(0x3fe66666),
        literal(0x40000000),
        methodCall(definingClass = "Ljava/util/Arrays;", name = "asList"),
        methodCall(definingClass = "Ljava/util/List;", name = "size"),
    ),
)

internal object OpenFontSizeScreenFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Lcom/reddit/accessibility/screens/FontSizeSettingsScreen;", name = "<init>"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/Context;", "Lcom/reddit/screen/BaseScreen;", "L"),
            returnType = "V",
            location = MatchAfterWithin(2),
        ),
    ),
)
