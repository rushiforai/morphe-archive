# Show usernames in friend lists

**Patch name:** `Show usernames in friend lists` · **Default:** `ON` · **In-App Settings:** `Patch-time only` (under **FEED & PRIVACY**)

Always displays each account's `@username` under their display name in friend search results and contact suggestions instead of hiding it whenever mutual friends exist.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `AddFriendFromContact`)

## How it works

1. Stock Locket only renders the `@username` subtitle inside `AddFriendFromContact` when a contact has zero mutual friends (`mutualFriends == 0`), hiding handles on most suggestions and search rows.
2. `ShowUsernamesInFriendLists` structurally decodes `AddFriendFromContact` using `HbcDecoder` (zero raw hardcoded hex byte arrays) to locate the conditional `JmpFalse` guarding `@username` rendering.
3. Rewrites that branch in-place to unconditionally take the username rendering path and validates the resulting bytecode with `HbcValidator`.
4. Because the branch is patched directly in the Hermes bundle, this patch is **patch-time only** and appears as an applied status row inside **Akira Patches → FEED & PRIVACY**.

## Attribution

Inspired by upstream friend-list `@username` visibility research from [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) and [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0), reimplemented with structural `HbcDecoder` matching.
