# Sync without sign-in — Lose Weight App for Men

Target: `menloseweight.loseweightappformen.weightlossformen` 2.4.37 (XAPK).

The app only syncs its cloud backup when a Google (Firebase) account is signed in: every
sync path is gated on `S1/c.t()` (obfuscated) — "is a Firebase user signed in" — and the
backup is namespaced by the account id returned by `S1/c.s()`. The sign-in flow can fail
silently, so without an account no sync ever runs, even against a self-hosted server.

The patch replaces both method bodies with full-body rewrites:

- `S1/c.t()Z` becomes `const/4 v0, 0x1` + `return v0` — the signed-in gate is always on,
  which unblocks the upload trigger (`DataSyncHelper$a.c`) and both sync workers
  (`androidx.core.lg.sync.h` `b`/`e`) at once.
- `S1/c.s()Ljava/lang/String;` becomes `const-string v0, "local"` + `return-object v0` —
  the backup lives at `user_data/local/remote_backup.json` regardless of account state.
  `s()` is purely namespacing (cache dirs, storage paths, `sync_status_` keys).

Both methods are matched by a `custom` fingerprint on class type `LS1/c;`, method name and
return type (`t` → `Z`, `s` → `Ljava/lang/String;`, no parameters, public static). Neither
name is overloaded in 2.4.37, so the match is unambiguous.

Forcing the gate on is UI-safe: all twelve `t()` callers tolerate a null Firebase user
(the profile screen shows an empty name, the account rows are hidden, the setters are
nullable store-only). The patch is **off by default** — it changes the sync id to `local`,
which would surprise a Google-sync user. Pair it with **Self-hosted sync**, which points
the storage endpoint at your own server.