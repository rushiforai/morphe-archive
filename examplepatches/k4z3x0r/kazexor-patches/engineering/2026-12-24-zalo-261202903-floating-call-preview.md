# Zalo 261202903 — confirm outgoing calls in floating chats

Input: stock `26.12.02` ARM64, base SHA-256
`2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444`.
`classes5.dex` SHA-256
`f7c39e57150d5c93c9d7c0832f8e72da384423552402fa9b7eb8bb8f665dfd0`
matches the ZIP member. Observations are from Android SDK `dexdump`, not execution.

| Contract | Observed in the pinned DEX |
|---|---|
| Action dispatch | One `ChatView` candidate with one reference parameter, `void`, the help URL and `CSC_HEADER`: `Ha`. It has seven registers, two incoming, leaving `v0` local. |
| Dialog host view | One `ChatView(View, Bundle): void` candidate: `J5`. Its first instruction is a same-method super call with `p0`, `p1`, `p2` intact. Bind the original chat and view just after it. |
| Action classifier | The action type derives from `Enum`; its initializer contains the three names for group, voice, and video calls. |
| Settings | Reuses the audited `SettingV2View` entry shared by the other preview selections. |

Only **Confirm Calls in Floating Chats** receives the preview target, not
the broader call/send/sticker selection. Its implementation uses the
existing local view binding, dialog/token checks, and original action
dispatcher. No signature or integrity changes are included in this port.

The pinned-input readback fixture checks original registers, guard branch,
the baked dispatcher name, and the settings hook. It is skipped without
`KZX_ZALO_PREVIEW_STOCK_APK`; CI does not receive the stock APK.

Runtime acceptance: use dedicated test accounts. On normal and floating
chats, start voice/video/group actions, cancel, confirm once, and close or
switch the originating chat while the dialog is open. Cancel and stale
dialogs must not place a call. Verify unrelated header actions and repeat
with the runtime switch off and with the patch omitted. Morphe application
and device acceptance are not yet verified.
