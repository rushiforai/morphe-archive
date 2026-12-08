package org.fdroid.install

sealed interface PreApprovalResult {
    data object NotSupported : PreApprovalResult
}
