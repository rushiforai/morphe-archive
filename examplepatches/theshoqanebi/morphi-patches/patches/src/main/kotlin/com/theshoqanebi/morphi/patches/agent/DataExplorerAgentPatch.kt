package com.theshoqanebi.morphi.patches.agent

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption

internal val allowChanges = booleanOption(
    key = "allowChanges",
    default = true,
    title = "Support changes",
    description = "Lets Data Explorer and ZArchiver change the app's files. " +
        "Each stays read-only until you allow it for the app in Data Explorer.",
    required = true,
)

/** The build of Data Explorer in this workspace. Anyone can read a certificate; it is not a secret. */
private const val DEFAULT_CERTIFICATE = "b5ec3677fc87a543cea495edc58b35e45d8f42b4558ab1629f0b8c6c5bf29b7c"

internal val explorerCertificate = stringOption(
    key = "explorerCertificate",
    default = DEFAULT_CERTIFICATE,
    title = "Data Explorer certificate",
    description = "SHA-256 of the certificate that signed your Data Explorer. Only that build can open files while " +
        "the app is closed, and show them in ZArchiver. Leave empty to connect only while the app is open.",
) { it.isNullOrEmpty() || it.matches(Regex("[0-9a-f]{64}")) }

/**
 * Works with any app, because it depends only on the manifest: Android starts
 * the agent's components itself, whatever the app is written in.
 */
@Suppress("unused")
val dataExplorerAgentPatch = bytecodePatch(
    name = "Data Explorer agent",
    description = "Lets Data Explorer and ZArchiver on the same phone show and change the app's private files.",
    default = false,
) {
    dependsOn(agentManifestPatch)
    extendWith("extensions/extension.mpe")

    allowChanges()
    explorerCertificate()

    execute {
        val factory = originalFactory ?: return@execute
        mutableClassDefBy("L${AGENT.replace('.', '/')}/AgentFactory;")
            .methods.single { it.name == "originalName" }
            .addInstructions(
                0,
                """
                    const-string v0, "$factory"
                    return-object v0
                """,
            )
    }
}
