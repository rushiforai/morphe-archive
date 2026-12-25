# Zalo 26.12.01 · explicit read receipt safety

Report #398 concerns a different host and earlier bundle. No reproduction or issue closure claimed. In modified sample `00d400e7…` the tracked object comes from a shared map. The message constructor parses a numeric sender and copies the conversation from MessageId. A malformed row could abort the entire search. The host worker holds the manager monitor while staging and requesting each list. Its request calls the outgoing path synchronously for direct and group chats.

Validate the owner and both identifiers before using tracked or constructed entries. Skip host constructor failures on individual rows. Resolve both methods before changing a shared object, serialize the pair, restore the initial flag if staging fails before the host changes it, and recheck the account, selection and exact list before dispatch. The explicit request alone receives the thread-local exception and always clears it. Native staging may have local side effects, so do not claim transactional rollback or remote receipt delivery. No other user interaction triggers a request.

126 focused JVM tests PASS including four new synthetic manager and row cases. Real-device tests remain pending. With consenting test accounts, verify normal chat, bubble, group, mixed system rows, no eligible incoming message, changed accounts and canceled peek. Confirm no extra receipt after the explicit request. Rollback to dev.34.

## Verified dev.35 bundle

Source `a97894b4`, release `b57ed6ff`, feed `30a51eac`. CI 51386603064, CodeQL 51386603082, Release 51386603117 PASS. Downloaded `patches-1.163.0-dev.35.mpp` SHA-256 `7f20f230ca730715520b5d0d11ec1e3cf56914e5c22f049a72ee3ec67a8b9be6` matched the GitHub digest and verified attestation. Both explicit receipt guards present in the extension. 79 matching names, 72 recommended, seven optional, 47 local checklist source commits. Additional 101 Robolectric cases PASS. No live receipt or device verification.
