#!/usr/bin/env python3
"""Host-only test scaffold for the RD.3 updater-hardening requirements
(AB.5-AB.8).

The real AB.5-AB.8 patches are smali edits against Opera's `f9`, `cv2` and
`lj3` classes (classes3.dex). They cannot be developed or validated here
because the target Opera Beta 104 dex is not available in this environment
(see docs/updater-hardening-spec.md, "Blocker"). What CAN be validated
without the dex is the *data and policy* the patches would consume:

  - AB.5 scope map: a hash -> maintainer-URL map with case-insensitive
    membership, where mapped hashes allow a content/manifest hash mismatch
    and unmapped hashes keep the stock strict SHA-256 gate.
  - AB.7 URL swap: the Estonia entry must point at the byte-verified
    canonical GitHub raw URL, NOT the live cross-host-redirecting
    adblock.ee URL.
  - AB.8 redirect policy: a "no redirects" OkHttp client config is
    representable and forbids both plain and SSL redirects.

This test validates those three data/policy invariants against the CURRENT
state of the repository (AB.1-AB.4 DISABLED, AB.5-AB.8 NOT implemented) and
against the pure-Python reference implementations of the AB.5 scope-map and
AB.8 redirect-policy logic. It is GREEN today because it asserts the current
(not-yet-hardened) state honestly; once AB.5-AB.8 are implemented, the
"NOT implemented" assertions flip and the reference-logic assertions stay
GREEN.

Result accounting (Execution 8, C1/C3):
  Every printed verdict is exactly one of:
    PASS - an enforced assertion about implemented functionality held.
    INFO - an informational status observation of the current (unimplemented)
           state. It is NOT a passing assertion and is never counted as one.
    FAIL - an enforced assertion did not hold (the run exits 1).
  Some INFO lines are still guarded by failure conditions: if the state they
  describe is violated (e.g. the AB registry no longer contains exactly
  AB.1-AB.4), the same check prints FAIL regardless of its normal INFO
  output. An INFO therefore never masks a broken state, and the PASS total
  never counts an unimplemented feature. Totals are computed automatically
  and printed as: Result accounting: PASS=n FAIL=n INFO=n.
  Current expected accounting on the committed state: PASS=6 FAIL=0 INFO=2.

Run:  python3 test_updater_hardening.py
Exit 0 = current state correctly characterised + reference logic sound.
Exit 1 = at least one enforced assertion failed.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
MAP_PATH = os.path.join(HERE, "..", "patches", "adblock", "updater_map.json")

# The AB.7 target URL (GRAY-verified byte-identical to adblock.ee's content).
AB7_ESTONIA_URL = "https://raw.githubusercontent.com/sander85/uBO-et/master/list.txt"
AB7_ESTONIA_HASH = "5d0dd56b62d99225a21b56e3e64d0120fb50a782a369ea825c5860c13452ecdf"

# Automatic verdict accounting (C3): PASS / FAIL / INFO totals.
RESULTS = {"PASS": 0, "FAIL": 0, "INFO": 0}
FAILURES = []


def record(kind, message):
    """Print a verdict line and count it. kind is PASS, INFO or FAIL."""
    if kind not in RESULTS:
        raise ValueError(f"unknown verdict kind: {kind!r}")
    RESULTS[kind] += 1
    print(f"{kind}  {message}")


def load_map():
    with open(MAP_PATH, encoding="utf-8") as f:
        return json.load(f)


# ---- AB.5 reference: scoped checksum gate (pure data structure) ----

class ScopeMap:
    """Reference for f9.w(hash)Z: case-insensitive membership in the
    maintainer-URL map. Mapped hash -> mismatch allowed (AB.4's unconditional
    bypass is scoped to ONLY these). Unmapped -> strict SHA-256 restored."""

    def __init__(self, hash_to_url):
        self._hashes = {h.lower() for h in hash_to_url}

    def allows_mismatch(self, manifest_hash):
        return manifest_hash.lower() in self._hashes


# ---- AB.8 reference: redirect policy (pure config) ----

class RedirectPolicy:
    """Reference for the blocklist OkHttp client config: followRedirects=False
    and followSslRedirects=False. Any 3xx becomes a loud per-list failure."""

    def __init__(self):
        self.follow_redirects = False
        self.follow_ssl_redirects = False

    def would_follow(self, status_code):
        if 300 <= status_code < 400:
            return self.follow_redirects or self.follow_ssl_redirects
        return False


def main():
    m = load_map()

    # --- AB.7: Estonia URL swap status ---
    est = m.get(AB7_ESTONIA_HASH)
    if est and est.get("id") == "regional_estonia":
        url = est["url"]
        if url == AB7_ESTONIA_URL:
            record("PASS", "AB.7 Estonia URL already swapped to the canonical GitHub raw URL")
        else:
            record("INFO", f"AB.7 NOT implemented: Estonia URL is still {url!r} (cross-host redirect); "
                           f"target is {AB7_ESTONIA_URL!r}")
            print("      (this is the current, honestly-reported state, not a regression)")
    else:
        FAILURES.append("AB.7: Estonia entry not found in updater_map.json")
        record("FAIL", "AB.7: Estonia entry not found in updater_map.json")

    # --- AB.5: scope-map reference logic ---
    sm = ScopeMap(m)
    # a mapped hash (any in the map) allows a mismatch
    any_mapped = next(iter(m))
    if sm.allows_mismatch(any_mapped):
        record("PASS", "AB.5 scope-map: a mapped hash allows a content mismatch")
    else:
        FAILURES.append("AB.5 scope-map: mapped hash should allow mismatch")
        record("FAIL", "AB.5 scope-map: mapped hash should allow mismatch")
    # an unmapped hash (a CDN-fallback / ADBLOCK_CSS hash) does NOT
    unmapped = "0" * 64
    if not sm.allows_mismatch(unmapped):
        record("PASS", "AB.5 scope-map: an unmapped hash keeps the strict SHA-256 gate")
    else:
        FAILURES.append("AB.5 scope-map: unmapped hash should NOT allow mismatch")
        record("FAIL", "AB.5 scope-map: unmapped hash should NOT allow mismatch")
    # case-insensitivity (fixes R7 from the audit)
    if sm.allows_mismatch(any_mapped.upper()):
        record("PASS", "AB.5 scope-map: case-insensitive membership (R7 fixed)")
    else:
        FAILURES.append("AB.5 scope-map: case-insensitive lookup failed")
        record("FAIL", "AB.5 scope-map: case-insensitive lookup failed")

    # --- AB.8: redirect-policy reference logic ---
    rp = RedirectPolicy()
    if not rp.would_follow(301) and not rp.would_follow(302) and not rp.would_follow(307):
        record("PASS", "AB.8 redirect-policy: 3xx responses are NOT followed (loud failure)")
    else:
        FAILURES.append("AB.8 redirect-policy: a 3xx would be followed")
        record("FAIL", "AB.8 redirect-policy: a 3xx would be followed")
    if rp.would_follow(200) is False and rp.would_follow(404) is False:
        record("PASS", "AB.8 redirect-policy: non-3xx responses are unaffected")
    else:
        FAILURES.append("AB.8 redirect-policy: non-3xx handling wrong")
        record("FAIL", "AB.8 redirect-policy: non-3xx handling wrong")

    # --- AB.1-AB.4 / AB.5-AB.8 implementation status (honest characterisation) ---
    # The updater_redirect module sets ENABLED = False; AB.5-AB.8 are not in the
    # registry. We assert the module file exists and reports the disabled state.
    mod_path = os.path.join(HERE, "..", "patches", "adblock", "updater_redirect.py")
    with open(mod_path, encoding="utf-8") as f:
        mod_src = f.read()
    if "ENABLED = False" in mod_src:
        record("PASS", "AB.1-AB.4 are DISABLED in the registry (v13 revert holds)")
    else:
        FAILURES.append("AB.1-AB.4: ENABLED flag not False")
        record("FAIL", "AB.1-AB.4: ENABLED flag not False")
    # AB.5-AB.8 are NOT implemented: no f9.w / no body-size guard / no redirect
    # config patch is registered. Confirm by checking the module registers only
    # AB.1-AB.4. The enforced condition is the registry composition; its success
    # output is an INFO because the characterised state is "not implemented".
    ab_ids = [line.split('"')[1] for line in mod_src.splitlines()
              if line.strip().startswith('"AB.')]
    if set(ab_ids) == {"AB.1", "AB.2", "AB.3", "AB.4"}:
        record("INFO", "AB.5-AB.8 NOT implemented: only AB.1-AB.4 are registered "
                       "(all disabled); hardening pack is deferred (see spec doc)")
    else:
        FAILURES.append(f"AB registry unexpected: {ab_ids}")
        record("FAIL", f"AB registry unexpected: {ab_ids}")

    print(f"\nResult accounting: PASS={RESULTS['PASS']}  FAIL={RESULTS['FAIL']}  INFO={RESULTS['INFO']}")
    if FAILURES:
        print("\n" + str(len(FAILURES)) + " failure(s):")
        for f in FAILURES:
            print("  -", f)
        print("Updater-hardening: enforced assertion(s) FAILED.")
        sys.exit(1)
    print("Updater-hardening reference logic sound; current state correctly characterised.")
    sys.exit(0)


if __name__ == "__main__":
    main()
