package app.men.patches.integrity

import app.morphe.patcher.patch.bytecodePatch
import app.men.patches.shared.Constants.COMPATIBILITY_MEN
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ORIGINAL_SIGNATURE_HEX =
    "3082037930820261a00302010202044c70bd31300d06092a864886f70d01010b0500306c310b300906035504061302434e31" +
    "0e300c0603550408130548656e616e31123010060355040713095a68656e675a686f753110300e060355040a130744726f6a" +
    "69616e3110300e060355040b130744726f6a69616e311530130603550403130c44726f6a69616e20536f66743020170d3139" +
    "303232373133343231375a180f32323638313232383133343231375a306c310b300906035504061302434e310e300c060355" +
    "0408130548656e616e31123010060355040713095a68656e675a686f753110300e060355040a130744726f6a69616e311030" +
    "0e060355040b130744726f6a69616e311530130603550403130c44726f6a69616e20536f667430820122300d06092a864886" +
    "f70d01010105000382010f003082010a0282010100c81325c4b271a2611ac72e0da334dfac056942416a880f171d69fbb47f" +
    "7c63223de44f26f91f37fa27d7c3e9b55c7d0a8cc7c08a91dc6e5305dec698742a5e18dc1dfde84e9240f1d62d70ecf89b72" +
    "87f39701cfa1580a49028873a23a7e4ae63af859b87f8a30756518c150a64af7dfb18c904d9df8aa802f28b4f83d343d6fdd" +
    "a6c7bb960987416962c2734699befaed41ddb75ed61515402df3fcfcc7c2d262fa29a77aa936c22b9380ffc2923b75cde8e3" +
    "705e3ff0a46b090a661fe5da7493190a1286b3fa45fb35ea2b7742f9c4a17d0fc3b51faefc915b1aafcd6c71ead084d4ad80" +
    "b3cc108108b8f2007b413624cae3cf7a67303083f7c8a36ef8a88f0203010001a321301f301d0603551d0e04160414d89ca6" +
    "7289f336bcf33e56d5caafecc6e1f80d68300d06092a864886f70d01010b050003820101006b0beb8bb6c88ba27fc7af5447" +
    "21454ea0c09171adb9e361e02d8e496d588a2e47b8ebabaf4ad14fa780c3769b60788f59c11a2bc8f4d95e3c9367ef2b6c0b" +
    "9074dc0b410f8a622e6c4f8f2a783dff122c80f9fea9256fb10e8960e2440d9331ecd299e7a67696d28c21111032ae577ce3" +
    "a10b51a114c9a4e700621fbd0a664fe3cd7dac9c247151a2e239e3d412db8d7bed6f6cc5e608aa61730259bda38664b19241" +
    "706b03be2a119a53bfae3403c94e625eb36290c1bbf19816bd7057d0cff6592416235a7a1f514f5da4d78573ee763f4fda19" +
    "f44e50e409c2dc476d43dcdb815858674506775ee5268289bb8359930954ffbae479f089515554fbc01e30"

@Suppress("unused")
internal val bypassCertificateChecksPatch = bytecodePatch(
    name = "Bypass certificate checks",
    description = "Makes the app's signature checks see the original signing certificate.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEN)

    dependsOn(bypassSignatureCheckPatch)

    execute {
        check(ORIGINAL_SIGNATURE_HEX.length == 1786) { "Original signature hex has wrong length" }

        var replaced = 0
        classDefForEach { classDef ->
            val type = classDef.type
            val isAppClass = type.startsWith("Lmenloseweight/") || '/' !in type || type == "Landroidx/core/content/d;"
            if (!isAppClass) return@classDefForEach
            for (method in mutableClassDefBy(classDef).methods) {
                val instructions = method.implementation?.instructions ?: continue
                for (index in instructions.indices) {
                    val invoke = instructions[index] as? Instruction35c ?: continue
                    val reference = invoke.reference as? MethodReference ?: continue
                    if (reference.definingClass != "Landroid/content/pm/Signature;" || reference.name != "toCharsString") continue
                    val moveResult = instructions.getOrNull(index + 1) as? Instruction11x
                    val destination = moveResult?.registerA ?: invoke.registerC
                    method.replaceInstruction(index, "const-string v$destination, \"$ORIGINAL_SIGNATURE_HEX\"")
                    if (moveResult != null) method.replaceInstruction(index + 1, "nop")
                    replaced++
                }
            }
        }
        check(replaced > 0) { "No certificate checks found" }
    }
}
