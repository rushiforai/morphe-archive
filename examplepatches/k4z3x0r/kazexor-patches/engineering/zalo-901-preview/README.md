# Zalo 26.12.01 Lab in the regular Morphe bundle

[Selection evidence](selection-evidence.md) lists implementation references, license categories, direct Android permission references and device status. Regenerate it from the repository root with `python engineering/zalo-901-preview/evidence.py`.

The source catalog includes the 14 Lab selections, the previous 65 entries and six opt-in appearance and accessibility selections. Recommended selects 72 of 85. The [integration record](../zalo-901-dev-ui.md) tracks validation and publication for the six additions.

Use a clean `com.zing.zalo` 26.12.01 input on API 32 or newer. Leave cloning off for the primary package. Enable the desired Lab switches after patching. Eleven Lab selections group existing hooks and shared code. Profile image export and offline OCR add host integrations. The standalone Maps selection writes a user-supplied credential.

| Research entry | Default |
| --- | --- |
| Confirm Calls in Floating Chats | Recommended |
| Sculpted Glass Chat Controls | Recommended |
| Conversation Notification Groups and Quiet Hours | Recommended |
| Highlighted Chat Filter | Recommended |
| Draft Countdown and Text Attachments | Recommended |
| Chat Attachment Audit and PDF Export | Recommended |
| Local OA List and Timed Chat Mute | Recommended |
| Metered Network Photo Rules | Recommended |
| Composer Translation and Checked Copy | Recommended |
| Conversation Tints and Bubble Contrast | Recommended |
| Wristwatch Video Speaker Routing | Opt in |
| Visible Profile Image Export | Recommended |
| Offline Chat Image Text Search | Recommended |
| Personal Maps SDK Credential | Opt in |

Use only one Maps credential option. The personal key is embedded in the output APK and must be restricted to its Android package and certificate. Do not share the key or the resulting APK. The watch route requires a recognized watch and Bluetooth permission. No server-side OA subscription changes or Zen backup import are included.


The standard CI job checks the exported catalog, default selections and embedded DEX. Runtime behavior on a fresh stock input still needs validation. The previous preview is archived in Git at affcf375.
