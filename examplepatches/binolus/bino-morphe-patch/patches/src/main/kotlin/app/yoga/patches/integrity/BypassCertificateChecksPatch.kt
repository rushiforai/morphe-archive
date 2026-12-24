package app.yoga.patches.integrity

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.yoga.patches.shared.Constants.COMPATIBILITY_YOGA
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Hex of the original signing certificate (DER), as returned by
// Signature.toCharsString(). The app samples substrings of it in dozens of
// anti-tamper checks and kills the process on mismatch.
private const val ORIGINAL_SIGNATURE_HEX =
    "3082037d30820265a003020102020470eb8bd5300d06092a864886f70d01010b0500306e310b3009060355040613025347311230100603550408130953494e4741504f5245311230100603550407130953494e4741504f52453111300f060355040a13084c656170204170703111300f060355040b13084c656170204170703111300f060355040313084c656170204170703020170d3231303231383038353335345a180f32323730313232303038353335345a306e310b3009060355040613025347311230100603550408130953494e4741504f5245311230100603550407130953494e4741504f52453111300f060355040a13084c656170204170703111300f060355040b13084c656170204170703111300f060355040313084c6561702041707030820122300d06092a864886f70d01010105000382010f003082010a0282010100a756ce38114fb7813973afcc8ff32c6793ad4815bb68f333481309b45dfaac6badf1d3715390fb6b17d1643e9fa1929b88d849fb08baa5080306060ee683a7c110ed3ceaa31e6b0ada8041aec4eee72eafaab7b5d31fb0ced5ddfd6ac1615b3d725c27872c2cedd3c5b2ecf7f79eee93c2b35b2b93862dbcaadc83fdb9a1e086d0592cbb0a2aa8c927e0df671d0294cb8deb8118f150299abf4e8b52f86513d6bebdaabfbab3896db50f977bfda5fcd0518b80bf52983660a3eab7d02f9ca79f3dd60872aefba19b5e267d55968206f570ee1aa9a6bf1e93be2134a6262763c32a6bd3588fd170b350665d4971d57ff790470cea4ede82a15329a5a1045a66c70203010001a321301f301d0603551d0e04160414ace72d2d3a3f98d69fbef73a34d57799fb692dee300d06092a864886f70d01010b0500038201010097df3c129c50f4692610053dfc5d49af2c76fd45e3f82c49756647ae70ed2b672529f999726a9fd29245677c21f3ced117c2c5e612a66b42502f409726d95cd7f67c89c474ffab856110416f1284cebc91cb8a1ed26115c1f40eb673c1eff89b81ddaec1e591daa0620dc0dad359d0804add65fb9dde7612e643f39b48ad293fcdaa14ad6adc93aba0d30bb62abf77a6e14f61aac717b7c6d004522857a5562dbd50b7173b7ce8b331b28e7c4351a207a18a71933b3433f00615e6dccd6914d14d8e5bcb70f68691e1af9ad07eae0b837981e38937f68e76468ccf0aa650ae2b24196c2878c50340fb47ef09fab6fbf81b1559f1a613034e6efb98dfc4ae7797"

@Suppress("unused")
internal val bypassCertificateChecksPatch = bytecodePatch(
    name = "Bypass certificate checks",
    description = "Makes the app's signature checks see the original signing certificate.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOGA)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        check(ORIGINAL_SIGNATURE_HEX.length == 1794) { "Original signature hex has wrong length" }

        var replaced = 0
        classDefForEach { classDef ->
            val type = classDef.type
            val isAppClass = type.startsWith("Lyogaworkout/") || '/' !in type
            if (!isAppClass) {
                return@classDefForEach
            }
            for (method in mutableClassDefBy(classDef).methods) {
                val instructions = method.implementation?.instructions ?: continue
                for (index in instructions.indices) {
                    val invoke = instructions[index] as? Instruction35c ?: continue
                    val reference = invoke.reference as? MethodReference ?: continue
                    if (reference.definingClass != "Landroid/content/pm/Signature;" ||
                        reference.name != "toCharsString"
                    ) {
                        continue
                    }
                    val moveResult = instructions.getOrNull(index + 1) as? Instruction11x
                    val destination = moveResult?.registerA ?: invoke.registerC
                    method.replaceInstruction(index, "const-string v$destination, \"$ORIGINAL_SIGNATURE_HEX\"")
                    if (moveResult != null) {
                        method.replaceInstruction(index + 1, "nop")
                    }
                    replaced++
                }
            }
        }
        check(replaced > 0) { "No certificate checks found" }
    }
}
