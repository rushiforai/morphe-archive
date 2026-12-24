package dev.rea.morphe.patches.common

import java.util.Collections

internal enum class SelectionStatus { KNOWN_PINNED, KNOWN_PORTABLE, UNVERIFIED_PORTABLE }

internal data class SpecRegistration<T>(
    val id: String,
    val packageName: String,
    val signerPolicyId: String,
    val mode: SpecMode,
    val knownVersions: Set<String>,
    val payload: T,
)

internal data class SpecSelection<T>(
    val registration: SpecRegistration<T>,
    val status: SelectionStatus,
    val versionVerified: Boolean,
)

internal class SpecRegistry<T>(registrations: List<SpecRegistration<T>>) {
    private val portable = HashMap<Pair<String, String>, SpecRegistration<T>>()
    private val pinned = HashMap<Triple<String, String, String>, SpecRegistration<T>>()

    init {
        if (registrations.any { registration ->
            registration.id.isBlank() || registration.packageName.isBlank() ||
                registration.signerPolicyId.isBlank() || registration.knownVersions.any { it.isBlank() } ||
                registration.mode == SpecMode.PINNED && registration.knownVersions.isEmpty()
        }) reject(DiagnosticCode.INVALID_VALUE, "spec registration")

        val ids = HashSet<String>()
        if (registrations.any { !ids.add(it.id) }) {
            reject(DiagnosticCode.SELECTION_DUPLICATE, "spec registration")
        }

        for (registration in registrations.sortedBy { it.id }) {
            val spec = registration.copy(knownVersions = Collections.unmodifiableSet(registration.knownVersions.toSortedSet()))
            when (spec.mode) {
                SpecMode.PORTABLE -> if (portable.putIfAbsent(spec.packageName to spec.signerPolicyId, spec) != null) {
                    reject(DiagnosticCode.SELECTION_DUPLICATE, "spec ownership")
                }
                SpecMode.PINNED -> for (version in spec.knownVersions) {
                    if (pinned.putIfAbsent(Triple(spec.packageName, spec.signerPolicyId, version), spec) != null) {
                        reject(DiagnosticCode.SELECTION_DUPLICATE, "spec ownership")
                    }
                }
            }
        }
    }

    fun select(
        packageName: String,
        signerPolicyId: String,
        versionName: String,
        allowUnverifiedVersion: Boolean = false,
    ): SpecSelection<T> {
        pinned[Triple(packageName, signerPolicyId, versionName)]?.let {
            return SpecSelection(it, SelectionStatus.KNOWN_PINNED, versionVerified = true)
        }
        val spec = portable[packageName to signerPolicyId]
            ?: reject(DiagnosticCode.SELECTION_NONE, "no matching spec")
        if (versionName in spec.knownVersions) {
            return SpecSelection(spec, SelectionStatus.KNOWN_PORTABLE, versionVerified = true)
        }
        if (!allowUnverifiedVersion) reject(DiagnosticCode.SELECTION_UNVERIFIED, "unverified version")
        return SpecSelection(spec, SelectionStatus.UNVERIFIED_PORTABLE, versionVerified = false)
    }

    private fun reject(code: DiagnosticCode, detail: String): Nothing =
        failDiagnostic(ValidationPhase.SELECTION, code, detail = detail)
}
