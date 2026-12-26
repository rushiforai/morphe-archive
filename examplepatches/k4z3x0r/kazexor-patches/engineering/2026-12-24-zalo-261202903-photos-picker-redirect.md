# Zalo 261202903 — Photos Picker Redirect

Input: `26.12.02` ARM64 stock base SHA-256
`2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444`.
Read-only SDK disassembly in `classes5.dex` shows two distinct
`QuickPickerView` consumers of the stock Photos package:

- Launch at `0x7543c0`: action `GET_CONTENT`, MIME `*/*`, `OPENABLE`,
  `ALLOW_MULTIPLE=true`. `startActivityForResult` at `0x75448e` consumes
  the request literal `11116` from the immediately preceding instruction.
- Menu creation at `0x754dd4`: a single package lookup at `0x754e6e`
  consumes the value from the stock Photos package literal.

The preview scopes changes to those methods and one manifest package
query. Launch uses the request code read from the original method, not a
build-specific constant. Only a unique exported, enabled, unprotected
handler in the configured package is considered. Failure to resolve or
launch continues into the original method. The patch does not add URI
grants or modify provider authorities, returned content, or permissions.

Acceptance: check menu with target missing, ambiguous, disabled, or
non-exported; confirm original picker remains usable. With an eligible
target, verify cancel returns normally and a user-picked image opens
through Zalo's original URI flow. Confirm stock picker remains selected
when the patch is not applied. A clone with nonstandard returned URI
behavior is not assumed to be compatible. Synthetic resolver and
manifest cases were authored but not run; no MPP or device test.
