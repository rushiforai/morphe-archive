package app.x70ny0.patches.pressreader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.firstMethod
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Google Mobile Ads across all three apps. Removing the auto-init provider alone does nothing: the
// app's own AdsRepository and article view build AdView / AdManagerAdView banners and call loadAd
// on them. Ad loading is gated by the advertisement_display_enabled config flag (its initial value
// comes from the google_advert string resource, and the online config can override it through that
// key). The flag is forced false in both places, so the repository never fetches placements and no
// ad view is created. The auto-init provider is still removed so the SDK never starts on its own.
//
// The config parser and the flag holder are obfuscated to different names per version line
// (TSF 7.4: zl.b / zl.a$b; Jornal de Notícias and O Jogo 7.3: am.d / am.a$b). The parser is
// resolved by whichever pair is present, and the flag class is taken from the parser's own write.
private val adsInitProviderOff = manifestPatch(
    remove = setOf("com.google.android.gms.ads.MobileAdsInitProvider"),
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Stops Google Mobile Ads from starting and from loading banners or " +
        "interstitials in the app.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_PRESSREADER)

    dependsOn(adsInitProviderOff)

    execute {
        // The online config parser's "a(parser, Map)" writes advertisement_display_enabled over the
        // flag. Resolve whichever version line is present.
        val parse = firstMethod(
            { method("Lzl/b;", "a", "V", "Lzl/b;", "Ljava/util/Map;") },
            { method("Lam/d;", "a", "V", "Lam/d;", "Ljava/util/Map;") },
        )
        val adsFlag = if (parse.definingClass == "Lzl/b;") "Lzl/a\$b;" else "Lam/a\$b;"

        // The flag object is built from the google_advert string resource. Its boolean-argument
        // constructor is the one place the value comes in, so clearing it there covers startup.
        method(adsFlag, "<init>", "V", "Z").addInstructions(0, "const/4 p1, 0x0")

        // Put a zero in front of the parser's write so the online value cannot turn ads back on.
        val writeIndex = parse.indexOfOnly("ad flag write") {
            it.opcode == Opcode.IPUT_BOOLEAN && it.accessesField(adsFlag, "a")
        }
        val valueRegister = parse.getInstruction<TwoRegisterInstruction>(writeIndex).registerA
        parse.addInstructions(writeIndex, "const/4 v$valueRegister, 0x0")
    }
}
