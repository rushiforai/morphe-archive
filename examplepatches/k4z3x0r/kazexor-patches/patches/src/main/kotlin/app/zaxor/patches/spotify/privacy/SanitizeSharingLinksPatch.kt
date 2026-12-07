// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/SanitizeSharingLinksPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Dual-layer sharing & clipboard URL sanitizer
// Combines Spicetify ShareResult + ShareLink hooks and Pablobaro ClipData + ShareSheet hooks (GPL-3.0).

package app.zaxor.patches.spotify.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.URL_CLEANER_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.fieldRefOrNull
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import app.zaxor.patches.spotify.shared.stringRefOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val GENERATE_URL_RESPONSE = "Lcom/spotify/share/linkgeneration/api/proto/GenerateUrlResponse;"
private const val STRING_DESC = "Ljava/lang/String;"

private object SpShareLinkBuilderFp : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "L", "Ljava/util/Map;"),
    returnType = "L",
    strings = listOf("si", "context", "utm_source", "utm_medium", "utm_campaign", "Invalid uri "),
)

private object SpShareCopyUrlFp : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("clipboard", "Spotify Link"),
)

private object SpOldShareCopyUrlFp : Fingerprint(
    name = "apply",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("clipboard", "createNewSession failed"),
)

private object SpFormatShareSheetCharFp : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(literal('\n'.code.toLong())),
    custom = { method, classDef ->
        classDef.type.contains("share", ignoreCase = true) ||
            method.parameterTypes.firstOrNull()?.toString()?.contains("Share", ignoreCase = true) == true
    },
)

private object SpFormatShareSheetStringFp : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(string("\n")),
    custom = { method, classDef ->
        classDef.type.contains("share", ignoreCase = true) ||
            method.parameterTypes.firstOrNull()?.toString()?.contains("Share", ignoreCase = true) == true
    },
)

private object SpOldFormatShareSheetFp : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lcom/spotify/share/social/sharedata/ShareData;", "Ljava/lang/String;"),
    filters = listOf(literal('\n'.code.toLong())),
)

private fun findShareResultConstructorOrNull(classes: List<ClassDef>): Method? {
    val response = classes.singleOrNull { it.type == GENERATE_URL_RESPONSE } ?: return null
    val fieldNames = listOf("shareableUrl_", "shareId_", "spotifyUri_", "fullUrl_")
    val getters = fieldNames.map { fieldName ->
        response.methods.singleOrNull { method ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            val read = code.firstOrNull() as? TwoRegisterInstruction
            val field = code.firstOrNull()?.fieldRefOrNull()
            method.parameterTypes.isEmpty() && method.returnType == STRING_DESC &&
                !AccessFlags.STATIC.isSet(method.accessFlags) && code.size == 2 &&
                code[0].opcode == Opcode.IGET_OBJECT && field?.definingClass == response.type &&
                field.name == fieldName && field.type == STRING_DESC &&
                read?.registerB == method.implementation!!.registerCount - 1 &&
                code[1].opcode == Opcode.RETURN_OBJECT &&
                (code[1] as OneRegisterInstruction).registerA == read.registerA
        } ?: return null
    }

    val candidates = mutableListOf<MethodReference>()
    for (clazz in classes) {
        for (method in clazz.methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            for (index in 8 until code.size) {
                val call = code[index] as? FiveRegisterInstruction ?: continue
                val target = code[index].methodRefOrNull() ?: continue
                if (code[index].opcode != Opcode.INVOKE_DIRECT || call.registerCount != 5 ||
                    target.name != "<init>" || target.returnType != "V" ||
                    target.parameterTypes != List(4) { STRING_DESC }
                ) {
                    continue
                }
                val args = listOf(call.registerD, call.registerE, call.registerF, call.registerG)
                val receiver = (code[index - 8] as? FiveRegisterInstruction)?.registerC
                val matches = getters.withIndex().all { (argIdx, getter) ->
                    val invoke = code[index - 8 + argIdx * 2]
                    val result = code[index - 7 + argIdx * 2]
                    val regs = invoke as? FiveRegisterInstruction
                    val ref = invoke.methodRefOrNull()
                    invoke.opcode == Opcode.INVOKE_VIRTUAL && regs?.registerCount == 1 &&
                        regs.registerC == receiver && ref == getter &&
                        result.opcode == Opcode.MOVE_RESULT_OBJECT &&
                        (result as OneRegisterInstruction).registerA == args[argIdx] &&
                        (argIdx == 3 || args[argIdx] != receiver)
                }
                if (matches && args.toSet().size == 4 && call.registerC !in args) candidates += target
            }
        }
    }
    val target = candidates.singleOrNull() ?: return null
    val ctor = classes.singleOrNull { it.type == target.definingClass }?.methods?.singleOrNull { it == target }
        ?: return null
    val code = ctor.implementation?.instructions?.toList().orEmpty()
    val superCall = code.firstOrNull() as? FiveRegisterInstruction
    val superRef = code.firstOrNull()?.methodRefOrNull()
    if (ctor.implementation?.registerCount != 5 || code.size != 6 ||
        !AccessFlags.CONSTRUCTOR.isSet(ctor.accessFlags) ||
        code[0].opcode != Opcode.INVOKE_DIRECT || superCall?.registerCount != 1 ||
        superCall.registerC != 0 || superRef?.definingClass != "Ljava/lang/Object;" ||
        superRef.name != "<init>" || code[5].opcode != Opcode.RETURN_VOID
    ) {
        return null
    }
    val storedFields = mutableSetOf<String>()
    for (arg in 1..4) {
        val store = code[arg] as? TwoRegisterInstruction
        val field = code[arg].fieldRefOrNull()
        if (code[arg].opcode != Opcode.IPUT_OBJECT || store?.registerA != arg ||
            store.registerB != 0 || field?.definingClass != target.definingClass ||
            field.type != STRING_DESC || !storedFields.add(field.name)
        ) {
            return null
        }
    }
    return ctor
}

@Suppress("unused")
val sanitizeSharingLinksPatch = bytecodePatch(
    name = "Sanitize sharing & copied links",
    description = "Strips tracking parameters (si, pi, utm_*, fbclid) from shared and copied Spotify links across ShareResult, link builder, clipboard, and Android Share Sheet while preserving timestamps (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PRIVACY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SANITIZE_SHARING_LINKS)
        val log = Logger.getLogger("SpotifySanitizeLinks")
        var hookedLayers = 0

        // Layer 1 (Spicetify): Server-generated GenerateUrlResponse -> ShareResult.<init>
        val allClasses = mutableListOf<ClassDef>()
        classDefForEach { allClasses += it }
        findShareResultConstructorOrNull(allClasses)?.let { ctor ->
            mutableClassDefBy(ctor.definingClass).methods.single { it == ctor }.addInstructions(
                1,
                """
                    invoke-static/range { p1 .. p1 }, $URL_CLEANER_CLASS->onShareUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                    invoke-static/range { p4 .. p4 }, $URL_CLEANER_CLASS->onShareUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p4
                """.trimIndent(),
            )
            hookedLayers++
            log.info("SanitizeSharingLinks: hooked ShareResult.<init> (${ctor.definingClass})")
        }

        // Layer 2 (Spicetify): Local share URL builder final Uri.toString()
        SpShareLinkBuilderFp.matchAllOrNull()?.singleOrNull()?.method?.let { method ->
            val insns = method.implementation!!.instructions.toList()
            val uriToStringIdx = insns.indexOfLast { insn ->
                val ref = insn.methodRefOrNull()
                ref?.definingClass == "Landroid/net/Uri;" && ref.name == "toString" &&
                    ref.parameterTypes.isEmpty() && ref.returnType == STRING_DESC
            }
            val moveRes = insns.getOrNull(uriToStringIdx + 1)
            if (uriToStringIdx >= 0 && moveRes?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                val reg = (moveRes as OneRegisterInstruction).registerA
                method.addInstructions(
                    uriToStringIdx + 2,
                    """
                        invoke-static/range { v$reg .. v$reg }, $URL_CLEANER_CLASS->onShareUrl(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$reg
                    """.trimIndent(),
                )
                hookedLayers++
                log.info("SanitizeSharingLinks: hooked local share URL builder")
            }
        }

        // Layer 3 (Pablobaro): Copy link ClipData.newPlainText 1-instruction replacement (control-flow safe)
        (SpShareCopyUrlFp.matchOrNull()?.method ?: SpOldShareCopyUrlFp.matchOrNull()?.method)?.let { method ->
            val insns = method.implementation!!.instructions.toList()
            val idx = insns.indexOfFirst { insn ->
                val ref = insn.methodRefOrNull()
                ref?.definingClass == "Landroid/content/ClipData;" && ref.name == "newPlainText" &&
                    ref.parameterTypes.size == 2
            }
            if (idx >= 0) {
                val call = insns[idx]
                val rep = when (call) {
                    is FiveRegisterInstruction ->
                        "invoke-static { v${call.registerC}, v${call.registerD} }, $URL_CLEANER_CLASS->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;"
                    is RegisterRangeInstruction -> {
                        val last = call.startRegister + 1
                        "invoke-static/range { v${call.startRegister} .. v$last }, $URL_CLEANER_CLASS->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;"
                    }
                    else -> null
                }
                if (rep != null) {
                    method.replaceInstruction(idx, rep)
                    hookedLayers++
                    log.info("SanitizeSharingLinks: hooked Copy Link ClipData.newPlainText")
                }
            }
        }

        // Layer 4: Android Share Sheet Intent.putExtra("android.intent.extra.TEXT", ...) 1-instruction sanitizer
        // Works cleanly across every Spotify version without relying on obfuscated Share Sheet class names.
        val extraTextClasses = mutableListOf<String>()
        for (cls in allClasses) {
            if (cls.type.startsWith(EXTENSION_PREFIX)) continue
            val hasExtraText = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        insn.stringRefOrNull() == "android.intent.extra.TEXT"
                } == true
            }
            if (hasExtraText) extraTextClasses += cls.type
        }
        var shareIntentHooks = 0
        for (type in extraTextClasses) {
            for (m in mutableClassDefBy(type).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = insn.methodRefOrNull() ?: continue
                    if (ref.definingClass != "Landroid/content/Intent;" || ref.name != "putExtra" ||
                        ref.returnType != "Landroid/content/Intent;"
                    ) continue
                    val params = ref.parameterTypes.map(CharSequence::toString)
                    val targetSig = when (params) {
                        listOf(STRING_DESC, STRING_DESC) -> "(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"
                        listOf(STRING_DESC, "Ljava/lang/CharSequence;") -> "(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/content/Intent;"
                        else -> null
                    } ?: continue
                    val rep = when (insn) {
                        is FiveRegisterInstruction ->
                            "invoke-static { v${insn.registerC}, v${insn.registerD}, v${insn.registerE} }, $URL_CLEANER_CLASS->putExtra$targetSig"
                        is RegisterRangeInstruction -> {
                            val last = insn.startRegister + 2
                            "invoke-static/range { v${insn.startRegister} .. v$last }, $URL_CLEANER_CLASS->putExtra$targetSig"
                        }
                        else -> null
                    }
                    if (rep != null) {
                        m.replaceInstruction(idx, rep)
                        shareIntentHooks++
                    }
                }
            }
        }
        if (shareIntentHooks > 0) {
            hookedLayers++
            log.info("SanitizeSharingLinks: hooked $shareIntentHooks Share Sheet Intent.putExtra(EXTRA_TEXT) sites")
        }

        // Legacy Share Sheet URL formatter fallback (strict singleOrNull match only)
        val sheetMethod = SpFormatShareSheetCharFp.matchAllOrNull()?.singleOrNull()?.method
            ?: SpFormatShareSheetStringFp.matchAllOrNull()?.singleOrNull()?.method
            ?: SpOldFormatShareSheetFp.matchAllOrNull()?.singleOrNull()?.method
        if (sheetMethod != null) {
            val urlParam = if (AccessFlags.STATIC.isSet(sheetMethod.accessFlags)) "p1" else "p2"
            sheetMethod.addInstructions(
                0,
                """
                    invoke-static/range { $urlParam .. $urlParam }, $URL_CLEANER_CLASS->onShareUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object $urlParam
                """.trimIndent(),
            )
            hookedLayers++
            log.info("SanitizeSharingLinks: hooked Android Share Sheet URL formatter")
        }

        if (hookedLayers == 0) {
            throw PatchException("Spotify: Could not locate any sharing link hook layer on this APK.")
        }
    }
}
