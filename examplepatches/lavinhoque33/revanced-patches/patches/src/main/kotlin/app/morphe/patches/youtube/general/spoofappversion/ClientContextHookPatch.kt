/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-04.
 */

package app.morphe.patches.youtube.general.spoofappversion

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.shared.spoof.guide.BuildClientContextBodyFingerprint
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.cloneMutableAndPreserveParameters
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.fingerprint.matchSingle
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.lang.ref.WeakReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private lateinit var clientInfoField: FieldReference
private lateinit var clientVersionField: FieldReference
private lateinit var messageLiteBuilderField: FieldReference
private lateinit var messageLiteBuilderMethod: MethodReference
private lateinit var osNameFieldRef: WeakReference<FieldReference>
private var contextHookInitialized = false

internal enum class Endpoint(
    vararg val parentFingerprints: Fingerprint,
    var smaliInstructions: String = "",
) {
    GET_WATCH(
        GetWatchEndpointConstructorPrimaryFingerprint,
        GetWatchEndpointConstructorSecondaryFingerprint,
    ),
    NEXT(NextEndpointParentFingerprint),
    REEL(
        ReelCreateItemsEndpointConstructorFingerprint,
        ReelItemWatchEndpointConstructorFingerprint,
        ReelWatchSequenceEndpointConstructorFingerprint,
    ),

    /**
     * Shorts feed requests only. Unlike [REEL] it leaves out "reel/create_reel_items",
     * which is the Shorts upload request and not part of the feed.
     */
    REEL_FEED(
        ReelItemWatchEndpointConstructorFingerprint,
        ReelWatchSequenceEndpointConstructorFingerprint,
    ),
}

/**
 * Provides endpoint-specific hooks for fields shared by InnerTube request bodies.
 *
 * Shorts use their own OS-name hook so a whitelisted regular channel cannot enable Shorts feed ads.
 * The version hook also selects the modern Shorts overlay on YouTube 21.05 and newer.
 */
internal val clientContextHookPatch = bytecodePatch(
    description = "Hooks the context body of InnerTube endpoints.",
) {
    dependsOn(sharedExtensionPatch, versionCheckPatch)

    execute {
        contextHookInitialized = false
        Endpoint.entries.forEach { it.smaliInstructions = "" }

        BuildDummyClientContextBodyFingerprint.let {
            it.method.apply {
                val clientInfoIndex = it.instructionMatches.last().index
                val clientVersionIndex = it.instructionMatches[2].index
                val messageLiteBuilderIndex = it.instructionMatches.first().index

                clientInfoField =
                    getInstruction<ReferenceInstruction>(clientInfoIndex).reference as FieldReference
                clientVersionField =
                    getInstruction<ReferenceInstruction>(clientVersionIndex).reference as FieldReference
                messageLiteBuilderField =
                    getInstruction<ReferenceInstruction>(messageLiteBuilderIndex).reference as FieldReference
            }
        }

        AuthenticationChangeListenerFingerprint.method.apply {
            val messageLiteBuilderIndex =
                indexOfMessageLiteBuilderReference(this, messageLiteBuilderField.definingClass)

            messageLiteBuilderMethod =
                getInstruction<ReferenceInstruction>(messageLiteBuilderIndex).reference as MethodReference
        }

        osNameFieldRef = WeakReference(
            BuildClientContextBodyFingerprint.method.getInstruction<ReferenceInstruction>(
                BuildClientContextBodyFingerprint.instructionMatches[1].index
            ).reference as FieldReference
        )

        contextHookInitialized = true
    }

    finalize {
        if (!contextHookInitialized) return@finalize

        smaliByParentFingerprint().forEach { (parentFingerprint, smaliInstructions) ->
            // YouTube 21.39 removed the "reel/create_reel_items"
            // endpoint class, so a parent that no longer matches is skipped instead of failing.
            // The app no longer sends that request, and the remaining Shorts endpoints are still hooked.
            val endpointClassDef = runCatching { parentFingerprint.originalClassDef }.getOrNull()
                ?: return@forEach

            endpointRequestBodyFingerprint(parentFingerprint).match(endpointClassDef).let { match ->
                // 21.05+ clobbers the p0 register while building the request body.
                match.method.cloneMutableAndPreserveParameters(match.classDef).apply {
                    match.classDef.methods.add(
                        ImmutableMethod(
                            definingClass,
                            "patch_setClientContext",
                            emptyList(),
                            "V",
                            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                            annotations,
                            null,
                            // v0 to v4 are scratch registers, and p0 is v5.
                            MutableMethodImplementation(6),
                        ).toMutable().apply {
                            addInstructionsWithLabels(
                                0,
                                """
                                    invoke-virtual { p0 }, $messageLiteBuilderMethod
                                    move-result-object v0
                                    iget-object v0, v0, $messageLiteBuilderField
                                    check-cast v0, ${clientInfoField.definingClass}
                                    iget-object v1, v0, $clientInfoField
                                    if-eqz v1, :ignore
                                    $smaliInstructions
                                    :ignore
                                    return-void
                                """,
                            )
                        },
                    )

                    findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                        addInstructionsAtControlFlowLabel(
                            index,
                            "invoke-direct/range { p0 .. p0 }, " +
                                    "$definingClass->patch_setClientContext()V",
                        )
                    }
                }
            }
        }
    }
}

/**
 * Smali of every hooked endpoint by parent class. A class that several endpoints share gets one request
 * body hook with all their instructions, because adding the hook method twice would break the class.
 */
internal fun smaliByParentFingerprint(): Map<Fingerprint, String> {
    val smaliByParent = LinkedHashMap<Fingerprint, String>()

    Endpoint.entries.filter { it.smaliInstructions.isNotEmpty() }.forEach { endpoint ->
        endpoint.parentFingerprints.forEach { parentFingerprint ->
            smaliByParent.merge(parentFingerprint, endpoint.smaliInstructions) { merged, added -> merged + added }
        }
    }

    return smaliByParent
}

/** Matches the request body method of an endpoint class. Local because Fingerprint caches its match. */
private fun endpointRequestBodyFingerprint(parentFingerprint: Fingerprint) = Fingerprint(
    classFingerprint = parentFingerprint,
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Whether every parent class of the endpoint exists and has the request body method that gets the hook.
 * Lets a patch skip its hook with a warning, instead of failing the whole patching run when the hooks are added.
 */
internal fun BytecodePatchContext.canHookRequestBodies(endpoint: Endpoint) =
    endpoint.parentFingerprints.all { parentFingerprint ->
        val endpointClassDef = parentFingerprint.originalClassDefOrNull

        endpointClassDef != null &&
                endpointRequestBodyFingerprint(parentFingerprint).matchOrNull(endpointClassDef) != null
    }

/** The incognito flag of the user info of the context, and the context field that holds the user info. */
internal class UserIncognitoFields(val incognito: FieldReference, val userInfo: FieldReference)

/**
 * Finds the fields that [addUserIncognitoHook] reads and writes.
 *
 * @return null when the app code that builds the user info is not found exactly once.
 */
internal fun BytecodePatchContext.resolveUserIncognitoFields(): UserIncognitoFields? {
    val match = runCatching {
        BuildIncognitoUserInfoFingerprint(clientInfoField.definingClass).matchSingle()
    }.getOrNull() ?: return null

    return UserIncognitoFields(
        incognito = match.instructionMatches[1].fieldReference,
        userInfo = match.instructionMatches.last().fieldReference,
    )
}

internal fun addClientVersionHook(endpoint: Endpoint, descriptor: String) {
    endpoint.smaliInstructions += """
        iget-object v2, v1, $clientVersionField
        invoke-static { v2 }, $descriptor
        move-result-object v2
        iput-object v2, v1, $clientVersionField
        """
}

internal fun addOSNameHook(endPoint: Endpoint, descriptor: String) {
    val osNameField = osNameFieldRef.get()!!
    val smaliInstructions = """
        iget-object v2, v1, $osNameField
        invoke-static { v2 }, $descriptor
        move-result-object v2
        iput-object v2, v1, $osNameField
        """

    endPoint.smaliInstructions += smaliInstructions
}

/**
 * Smali of the hook that overrides the incognito flag of the user info of the context.
 * Reads `v0` as the context and `v1` as its client info, and uses `v2` to `v4`.
 * The user info is copied before the flag is changed, because the app reuses the same user info object
 * for requests of other endpoints.
 *
 * The OS name of the client info is only restored in the same branch that changes the flag,
 * so requests that keep their flag keep their client info.
 *
 * @param messageLiteBuilderField The `instance` field of the message builder class.
 * @param clientInfo The context field that holds the client info.
 * @param osName The OS name field of the client info.
 * @param descriptor Method that takes the incognito flag and returns the flag to send.
 * @param osNameDescriptor Method that takes the OS name and returns the OS name to send.
 */
internal fun userIncognitoHookSmali(
    fields: UserIncognitoFields,
    messageLiteBuilderField: FieldReference,
    clientInfo: FieldReference,
    osName: FieldReference,
    descriptor: String,
    osNameDescriptor: String,
): String {
    val messageLiteBuilderClass = messageLiteBuilderField.definingClass
    val messageLiteClass = messageLiteBuilderField.type
    val userInfoClass = fields.userInfo.type

    return """
        iget-object v2, v0, ${fields.userInfo}
        if-eqz v2, :skip_user_incognito
        iget-boolean v3, v2, ${fields.incognito}
        invoke-static { v3 }, $descriptor
        move-result v4
        if-eq v3, v4, :skip_user_incognito
        invoke-virtual { v2 }, $messageLiteClass->toBuilder()$messageLiteBuilderClass
        move-result-object v2
        invoke-virtual { v2 }, $messageLiteBuilderClass->copyOnWrite()V
        iget-object v3, v2, $messageLiteBuilderField
        check-cast v3, $userInfoClass
        iput-boolean v4, v3, ${fields.incognito}
        invoke-virtual { v2 }, $messageLiteBuilderClass->build()$messageLiteClass
        move-result-object v2
        check-cast v2, $userInfoClass
        iput-object v2, v0, ${fields.userInfo}
        ${restoreOsNameSmali(messageLiteBuilderField, clientInfo, osName, osNameDescriptor)}
        :skip_user_incognito
        """
}

/**
 * Smali that sends the OS name that [descriptor] returns. It copies the client info, because the app may reuse
 * it, and only when the returned OS name is another string than the current one.
 * Reads `v0` as the context and `v1` as its client info, and uses `v2` to `v4`.
 */
private fun restoreOsNameSmali(
    messageLiteBuilderField: FieldReference,
    clientInfo: FieldReference,
    osName: FieldReference,
    descriptor: String,
): String {
    val messageLiteBuilderClass = messageLiteBuilderField.definingClass
    val messageLiteClass = messageLiteBuilderField.type
    val clientInfoClass = clientInfo.type

    return """
        iget-object v2, v1, $osName
        invoke-static { v2 }, $descriptor
        move-result-object v3
        if-eq v2, v3, :skip_client_os_name
        invoke-virtual { v1 }, $messageLiteClass->toBuilder()$messageLiteBuilderClass
        move-result-object v2
        invoke-virtual { v2 }, $messageLiteBuilderClass->copyOnWrite()V
        iget-object v4, v2, $messageLiteBuilderField
        check-cast v4, $clientInfoClass
        iput-object v3, v4, $osName
        invoke-virtual { v2 }, $messageLiteBuilderClass->build()$messageLiteClass
        move-result-object v2
        check-cast v2, $clientInfoClass
        iput-object v2, v0, $clientInfo
        :skip_client_os_name
        """
}

/**
 * Overrides the incognito flag of the user info of the context, and restores the OS name of its client info
 * when the flag is changed.
 *
 * @param descriptor Method that takes the incognito flag and returns the flag to send.
 * @param osNameDescriptor Method that takes the OS name and returns the OS name to send.
 *                         It must return the same string it gets when the OS name stays.
 */
internal fun addUserIncognitoHook(
    endpoint: Endpoint,
    fields: UserIncognitoFields,
    descriptor: String,
    osNameDescriptor: String,
) {
    endpoint.smaliInstructions += userIncognitoHookSmali(
        fields,
        messageLiteBuilderField,
        clientInfoField,
        osNameFieldRef.get()!!,
        descriptor,
        osNameDescriptor,
    )
}
