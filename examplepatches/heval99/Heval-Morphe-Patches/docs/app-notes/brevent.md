# Brevent

`me.piebridge.brevent`, `COMPATIBILITY_BREVENT`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-14 against me.piebridge.brevent 4.2.31.1 (versionCode 539, APKPure).
Donationware: donors pay via Play or WeChat/Alipay ("Brefoil"), the server (jianyv.com,
pinned by CON's trust manager) returns a token parsed into fields of the Application
class, and every feature tier reads one count source: the no-arg int getter whose body
holds the 1185657756 XOR mask (decompiled as ui/I.v() = (P() ? mask ^ H : 0) + x()).
Tier gates compare v() + w() against 5 (dynamic GMS + suspend, Q.Y1()) and 3 (further
settings, Q.z4()), both XOR-masked with the same constant. The patch forces that one
getter to 10, lifting every tier; the getter is located structurally (no-arg ()I with
the mask literal), so R8 letter-name rotation cannot break it, and a changed mask fails
loudly.
No PairIP or self-signature check; the adb-started server checks only the calling UID,
so a re-signed build still activates. DONOR CAVEAT: the token parse ties validation to
fields a re-signed build cannot produce, so genuine donors' tokens stop being consulted
(the count is forced); donors who want their donation recognized should use the official
build. Runtime test pending (needs adb activation on the emulator).
Enable Premium (the donor-tier unlock) is a pre-rule exception to the no-licence-bypass
rule that the owner kept (2026-10-19).

## Until 25 December 2026, from inside the entry

2026-12-11: updated to 4.2.32.1 (541, Play arm64-v8a, same signer). The Brefoil XOR mask rotated
to -811809598; BreventSmokeTest 1/0; CLI 1/1 (output
DFA1ECBFBE6611F765FE8726C5A655119FF81A56A182B199E9ECB4A5B0FDF534); independent verification
PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.

## Newer notes
