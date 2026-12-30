"""The shared status vocabulary. Discovery, acquisition and verification are separate fields and never merged:
a newer version seen is not an APK in hand, an APK in hand is not a verified one, applied is not runtime."""
from .targets import verified_target
from .versions import compare, sort_key

# Discovery
CURRENT = "CURRENT"
SOURCE_BEHIND = "SOURCE_BEHIND"      # the source itself shows an older build: it cannot say whether the target is current
NEWER_REPORTED = "NEWER_REPORTED"    # one mirror says newer
NEWER_CONFIRMED = "NEWER_CONFIRMED"  # the developer's channel, or two independent sources, say newer
AMBIGUOUS = "AMBIGUOUS"
UNKNOWN = "UNKNOWN"
PROVIDER_FAILED = "PROVIDER_FAILED"
EXCLUDED = "EXCLUDED"
DISCOVERY = (NEWER_CONFIRMED, NEWER_REPORTED, AMBIGUOUS, PROVIDER_FAILED, UNKNOWN, SOURCE_BEHIND, CURRENT, EXCLUDED)
DEVELOPER_SOURCES = ("github", "play")  # every other source is a mirror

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
           "note": None, "sources": seen, "verified": target["version"], "verifiedCode": target["versionCode"],
           "listed": next((r["listed"] for r in lookups if r.get("listed")), None),
           "unread": any(r.get("miss") for r in lookups)}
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
        r, status, note = max(dev, key=lambda j: (j[1] == "NEWER", sort_key(j[0]["version"])))
        mapped = {"NEWER": NEWER_CONFIRMED, "CURRENT": CURRENT, "OLDER-ON-PLAY": SOURCE_BEHIND}.get(status, status)
        if status == "OLDER-ON-PLAY":
            note = f"{r['source']} lists {r['version']}, older than the verified target: it cannot show a newer build"
        mapped = mapped if mapped in DISCOVERY else AMBIGUOUS
        out.update(status=mapped, version=r["version"], versionCode=r.get("versionCode"), source=r["source"],
                   confidence=None if mapped == SOURCE_BEHIND else r.get("confidence"), note=note or None)
        if r.get("version_only") and mapped == NEWER_CONFIRMED:
            out["note"] = f"{r['source']} names this version but is not where its APK comes from: see direct_links"
        others = sorted({j[0]["version"] for j in newer if j[0]["source"] != r["source"]} - {r["version"]})
        if others:
            out["note"] = ((out["note"] + "; ") if out["note"] else "") + "other sources list " + ", ".join(others)
        return out

    # Mirrors only.
    if newer:
        versions = {j[0]["version"] for j in newer}
        r = max(newer, key=lambda j: sort_key(j[0]["version"]))[0]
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
    out.update(status=SOURCE_BEHIND, version=r["version"], source=r["source"], confidence=None,
               note=f"{r['source']} lists {r['version']}, older than the verified target (mirror lag)")
    return out


def rejudge(entry, app):
    """The stored answer judged against today's target, without a request: a target may be bumped, and rules may
    change, long before the app is due again. Returns a new result, or None when nothing changes."""
    if app.get("status") not in (CURRENT, SOURCE_BEHIND, NEWER_REPORTED, NEWER_CONFIRMED) or not app.get("version"):
        return None
    developer = app.get("source") in DEVELOPER_SOURCES
    new = discovery(entry, [{"kind": "ok", "source": app.get("source"), "version": app["version"], "developer": developer,
                             "versionCode": app.get("versionCode"), "confidence": app.get("confidence")}])
    if app["status"] == NEWER_CONFIRMED and new["status"] == NEWER_REPORTED:
        new.update(status=NEWER_CONFIRMED, note=app.get("note"), confidence=app.get("confidence"))  # two mirrors agreed
    if all(new.get(k) == app.get(k) for k in ("status", "verified", "verifiedCode")):
        return None
    return new


def keep_known(app, result, asked=None):
    """A newer version that was seen stays known until the target reaches it or the channel that named it takes it back
    (it answers with the target itself). A failed check, a lagging page, a mirror or the developer's other channel
    cannot un-see it. asked: the sources of this check without those that have no
    stable release left at all; a channel that has nothing any more, or is no longer asked, cannot hold it."""
    if not app or app.get("status") not in (NEWER_CONFIRMED, NEWER_REPORTED) or not app.get("version"):
        return result
    if result.get("status") in (EXCLUDED, NEWER_CONFIRMED, NEWER_REPORTED) or \
            result.get("status") == CURRENT and result.get("source") in DEVELOPER_SOURCES and (
                app.get("source") not in DEVELOPER_SOURCES or app["source"] in (result.get("sources") or {})
                or asked is not None and app["source"] not in asked):
        return result
    if app["status"] == NEWER_REPORTED and result.get("version") and result.get("source") == app.get("source"):
        return result  # the mirror that said so has taken it back itself
    if any(app.get(k) != result.get(k) for k in ("verified", "verifiedCode")):
        return result  # another target: judged afresh by rejudge()
    said = result.get("note") or f"{result.get('source')} lists {result.get('version')}"
    return dict(result, note=f"seen earlier; the last check could not confirm it ({said})"[:300],
                **{k: app.get(k) for k in ("status", "version", "versionCode", "source", "confidence")})


def mirror_only(app):
    """CURRENT only because a mirror lists the target: mirrors lag, so an update may exist."""
    return app.get("status") == CURRENT and app.get("source") not in DEVELOPER_SOURCES


def notification_fingerprint(record):
    """What a user-visible notification is about; unchanged fingerprint -> no new comment."""
    status = record.get("status")
    if status in (CURRENT, SOURCE_BEHIND):  # the target has reached or passed this version: its cloud result is old news
        return None
    if status not in ACTIONABLE and (record.get("verify") or {}).get("status") not in ACTIONABLE:
        return None
    verify = record.get("verify") or {}
    return f"{status}|{record.get('version')}|{verify.get('status')}"
