"""The shared status vocabulary. Discovery, acquisition and verification are separate fields and never merged:
a newer version seen is not an APK in hand, an APK in hand is not a verified one, applied is not runtime."""
from .targets import verified_target
from .versions import compare, version_key

# Discovery
CURRENT = "CURRENT"
NEWER_REPORTED = "NEWER_REPORTED"    # one mirror says newer
NEWER_CONFIRMED = "NEWER_CONFIRMED"  # the developer's channel, or two independent sources, say newer
AMBIGUOUS = "AMBIGUOUS"
UNKNOWN = "UNKNOWN"
PROVIDER_FAILED = "PROVIDER_FAILED"
EXCLUDED = "EXCLUDED"
DISCOVERY = (NEWER_CONFIRMED, NEWER_REPORTED, AMBIGUOUS, PROVIDER_FAILED, UNKNOWN, CURRENT, EXCLUDED)

# Acquisition (cloud: developer-distributed APKs only; local: the owner's sources)
ACQUIRED_VERIFIED = "ACQUIRED_VERIFIED"
SIGNER_MISMATCH = "SIGNER_MISMATCH"
ACQUISITION_UNAVAILABLE = "ACQUISITION_UNAVAILABLE"
WRONG_ABI_OR_SPLITS = "WRONG_ABI_OR_SPLITS"

# Verification
APPLIES_CLEAN = "APPLIES_CLEAN"                  # cloud: every patch applied without -f (applied level only)
COMPATIBLE_EQUIVALENT = "COMPATIBLE_EQUIVALENT"  # local: all checks pass and the change signature is unchanged
COMPATIBLE_REVIEW = "COMPATIBLE_REVIEW"          # local: all checks pass, change shape differs -> review
FINGERPRINT_DRIFT = "FINGERPRINT_DRIFT"          # a fingerprint misses or is ambiguous -> engineering
REGRESSION = "REGRESSION"                        # patches fail or smoke fails with unique fingerprints
INCOMPLETE = "INCOMPLETE"                        # a step was blocked, not run or stale
KNOWN_BLOCKER = "KNOWN_BLOCKER"

ACTIONABLE = {NEWER_CONFIRMED, NEWER_REPORTED, SIGNER_MISMATCH, FINGERPRINT_DRIFT, REGRESSION}
EVIDENCE_LEVELS = ("matcher", "applied", "smoke_test", "bytecode_compared", "semantic", "runtime")


def discovery(entry, lookups, excluded_reason=None):
    """Classify one COMPATIBILITY entry from its package's source lookups.
    Returns {"status", "version", "versionCode", "source", "confidence", "note", "sources"}."""
    out = _discovery(entry, lookups, excluded_reason)
    form, abis = entry.get("formFactor") or "MOBILE", entry.get("abis") or []
    if out["status"] != EXCLUDED and (form != "MOBILE" or abis):
        what = f"{form} build" if form != "MOBILE" else f"per-ABI build ({', '.join(abis)})"
        extra = f"{what}: the version seen is the package's; this build's own versionCode is not checked here"
        out["note"] = f"{out['note']}; {extra}" if out.get("note") else extra
        if out["status"] == NEWER_CONFIRMED:
            out["confidence"] = "medium"
    return out


def _discovery(entry, lookups, excluded_reason=None):
    target = verified_target(entry)
    seen = {r["source"]: r.get("version") for r in lookups if r.get("kind") == "ok"}
    out = {"status": UNKNOWN, "version": None, "versionCode": None, "source": None, "confidence": None,
           "note": None, "sources": seen, "verified": target["version"], "verifiedCode": target["versionCode"]}
    if excluded_reason:
        out.update(status=EXCLUDED, note=excluded_reason)
        return out
    if target["any_version"]:
        out.update(status=EXCLUDED, note="any version (version = null)")
        return out
    ok = [r for r in lookups if r.get("kind") == "ok"]
    if not ok:
        failed = [r for r in lookups if r.get("kind") in ("error", "rate-limited")]
        if failed:
            out.update(status=PROVIDER_FAILED, note="; ".join(f"{r['source']}: {r.get('error')}" for r in failed))
        else:
            out["note"] = "; ".join(f"{r['source']}: {r.get('error')}" for r in lookups) or "no public source"
        return out

    judged = []
    for r in ok:
        status, note = compare(target, r["version"], r.get("versionCode"), not r.get("developer"))
        # A mirror's list order is irrelevant: its version is the numeric maximum of everything it lists. One mirror
        # alone only ever reports (NEWER_REPORTED); a scheme mismatch is already AMBIGUOUS in compare().
        judged.append((r, status, note))

    dev = [j for j in judged if j[0].get("developer")]
    newer = [j for j in judged if j[1] == "NEWER"]
    if dev:
        # The developer's channel decides. Prefer the highest version among developer sources.
        r, status, note = max(dev, key=lambda j: (j[1] == "NEWER", version_key(j[0]["version"]) or ()))
        mapped = {"NEWER": NEWER_CONFIRMED, "CURRENT": CURRENT, "OLDER-ON-PLAY": CURRENT}.get(status, status)
        if status == "OLDER-ON-PLAY":
            note = f"{r['source']} lists {r['version']}, older than the verified target (staged rollout or region)"
        mapped = mapped if mapped in DISCOVERY else AMBIGUOUS
        out.update(status=mapped, version=r["version"], versionCode=r.get("versionCode"), source=r["source"],
                   confidence=r.get("confidence"), note=note or None)
        others = sorted({j[0]["version"] for j in newer if j[0]["source"] != r["source"]} - {r["version"]})
        if others:
            out["note"] = ((out["note"] + "; ") if out["note"] else "") + "other sources list " + ", ".join(others)
        return out

    # Mirrors only.
    if newer:
        versions = {j[0]["version"] for j in newer}
        r = max(newer, key=lambda j: version_key(j[0]["version"]) or ())[0]
        if len(newer) >= 2 and len(versions) == 1:
            out.update(status=NEWER_CONFIRMED, note="two independent mirrors agree")
        elif len(versions) > 1:
            out.update(status=AMBIGUOUS, note="mirrors disagree: " + ", ".join(sorted(versions)))
        else:
            out.update(status=NEWER_REPORTED, note=f"only {r['source']} lists it")
        out.update(version=r["version"], versionCode=r.get("versionCode"), source=r["source"],
                   confidence=r.get("confidence"))
        return out
    amb = [j for j in judged if j[1] == "AMBIGUOUS"]
    if amb:
        r, _, note = amb[0]
        out.update(status=AMBIGUOUS, version=r["version"], source=r["source"], confidence="low", note=note)
        return out
    same = [j for j in judged if j[1] == "CURRENT"]
    if same:
        r = same[0][0]
        out.update(status=CURRENT, version=r["version"], source=r["source"], confidence="low",
                   note="only a mirror answered")
        return out
    # Mirrors listing older builds lag (APKPure is often months behind): that says nothing about the store.
    r = judged[0][0]
    out.update(status=UNKNOWN, version=None, source=r["source"], confidence=None,
               note=f"{r['source']} lists {r['version']}, older than the verified target (mirror lag)")
    return out


def notification_fingerprint(record):
    """What a user-visible notification is about; unchanged fingerprint -> no new comment."""
    status = record.get("status")
    if status not in ACTIONABLE and (record.get("verify") or {}).get("status") not in ACTIONABLE:
        return None
    verify = record.get("verify") or {}
    return f"{status}|{record.get('version')}|{verify.get('status')}"
