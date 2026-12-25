package app.knection.patches.yahoomail.ad

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Ads that the mail app loads itself, without Yahoo's ad SDK (see AdDispatcher.kt for that one):
 *
 * - Taboola ads that look like an email in the inbox. The app has its own "TaboolaApiClient".
 * - Ads above mail search results, which come from Yahoo's search service.
 * - Yahoo's own "gift guides" shopping banner at the top of the inbox.
 *
 * All names are obfuscated, so the code is found by text that is not.
 */

private const val MAIL_APP_PACKAGE = "Lcom/yahoo/mail/flux/"
private const val TABOOLA_CLIENT_TEXT = "request type is not supported in TaboolaApiClient"
private const val OKHTTP_PACKAGE = "Lokhttp3/"
private const val SEARCH_ADS_CLASS_TEXT = "SearchAdWrapper(searchAds="
private const val GIFT_BANNER_DISMISSED_FIELD = "WISHLIST_GIFT_GUIDES_BANNER_DISMISSED"

private fun Method.hasString(text: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
} == true

private fun Method.toAdMethod(classDef: ClassDef) = AdMethod(
    classType = classDef.type,
    name = name,
    parameterTypes = parameterTypes.map { it.toString() },
    returnType = returnType,
)

private fun AdMethod.toMutableMethod() = mutableClassDefBy(classType).methods.first {
    it.name == name &&
        it.returnType == returnType &&
        it.parameterTypes.map { type -> type.toString() } == parameterTypes
}

/** Finds the one method in the mail app that matches, or null if there is not exactly one. */
private fun findSingleMethod(matches: (Method) -> Boolean): AdMethod? {
    val found = mutableListOf<AdMethod>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(MAIL_APP_PACKAGE)) return@classDefForEach
        classDef.methods.forEach { if (matches(it)) found += it.toAdMethod(classDef) }
    }
    return found.singleOrNull()
}

/** The method that asks Taboola for ads and reads the answer. */
internal fun findTaboolaClient(): AdMethod? = findSingleMethod { it.hasString(TABOOLA_CLIENT_TEXT) }

/** The method that gives the ads for the current mail search, as a list. */
internal fun findSearchAds(): AdMethod? {
    val wrapperType = findSingleMethod {
        it.name == "toString" && it.hasString(SEARCH_ADS_CLASS_TEXT)
    }?.classType ?: return null

    return findSingleMethod { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == "Ljava/util/List;" &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == wrapperType
            } == true
    }
}

/**
 * The method that decides if the gift guides banner shows in the inbox, Offers and Shopping tabs.
 * It is the only static yes/no method that reads the "banner dismissed" setting.
 */
internal fun findGiftGuidesBanner(): AdMethod? = findSingleMethod { method ->
    AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.returnType == "Z" &&
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == GIFT_BANNER_DISMISSED_FIELD
        } == true
}

/** Makes the app treat the gift guides banner as already dismissed. The wishlist itself is not changed. */
internal fun blockGiftGuidesBanner(banner: AdMethod): Boolean {
    val method = banner.toMutableMethod()
    if (method.implementation == null) return false

    method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """,
    )

    return true
}

private fun Instruction.calledMethod() = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * True for the first call in `client.newCall(request).execute()`.
 *
 * Some builds of the app obfuscate OkHttp, so this looks at the shape of the calls instead of their names.
 */
private fun List<Instruction>.isNewCall(index: Int): Boolean {
    val newCall = this[index].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.calledMethod() ?: return false
    if (!newCall.definingClass.startsWith(OKHTTP_PACKAGE) ||
        !newCall.returnType.startsWith(OKHTTP_PACKAGE) ||
        newCall.returnType == newCall.definingClass || // A builder method.
        newCall.parameterTypes.singleOrNull()?.startsWith(OKHTTP_PACKAGE) != true
    ) return false

    // The instruction in between moves the result of newCall to a register.
    val execute = getOrNull(index + 2)?.calledMethod() ?: return false
    return execute.definingClass == newCall.returnType &&
        execute.parameterTypes.isEmpty() &&
        execute.returnType.startsWith(OKHTTP_PACKAGE)
}

/**
 * Makes the Taboola client fail with a network error just before it sends the request.
 * The app catches that error itself, the same as when the phone has no connection, and shows no ad.
 *
 * Returns false, with nothing changed, if the method does not look as expected.
 */
internal fun blockTaboolaClient(client: AdMethod): Boolean {
    val method = client.toMutableMethod()
    val code = method.implementation ?: return false

    val instructions = code.instructions.toList()
    val index = instructions.indices.singleOrNull { instructions.isNewCall(it) } ?: return false

    // Without a handler for this error around the request, the app would crash.
    val address = instructions.take(index).sumOf { it.codeUnits }
    val isCaught = code.tryBlocks.any { block ->
        address > block.startCodeAddress &&
            address < block.startCodeAddress + block.codeUnitCount &&
            block.exceptionHandlers.any {
                it.exceptionType == null ||
                    it.exceptionType == "Ljava/lang/Exception;" ||
                    it.exceptionType == "Ljava/io/IOException;"
            }
    }
    if (!isCaught) return false

    // The HTTP client and the request are not used after this call, so their registers are free.
    val call = instructions[index] as FiveRegisterInstruction
    val error = call.registerC
    val message = call.registerD
    val firstParameterRegister = code.registerCount - 2
    if (error == message || error >= firstParameterRegister || message >= firstParameterRegister) return false

    method.addInstructions(
        index,
        """
            new-instance v$error, Ljava/io/IOException;
            const-string v$message, "blocked"
            invoke-direct { v$error, v$message }, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
            throw v$error
        """,
    )

    return true
}

/** Makes the app see an empty list of search ads, the same as when Yahoo has no ad for a search. */
internal fun blockSearchAds(searchAds: AdMethod): Boolean {
    val method = searchAds.toMutableMethod()
    if (method.implementation == null) return false

    method.addInstructions(
        0,
        """
            invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v0
            return-object v0
        """,
    )

    return true
}
