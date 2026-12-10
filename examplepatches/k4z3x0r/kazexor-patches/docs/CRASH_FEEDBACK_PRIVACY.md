# Private crash feedback

Aurora keeps crash summaries on-device and redacts them before preview or export. A user explicitly chooses whether to copy, save, email, or open a public issue draft; the app does not silently upload diagnostics or run background telemetry. Exports are local files that the user can inspect before sharing.

The support-center quality gate and `AuroraDesignSystemTest` cover redaction of secrets, identifiers, and local paths. Keep crash artifacts private and short-lived in CI. Never attach raw device logs or screenshots from personal accounts to a public issue; use a dedicated test account and inspect the redacted export first.
