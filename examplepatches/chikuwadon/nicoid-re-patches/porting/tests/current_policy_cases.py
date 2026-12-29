"""Existing policy tests, compiled only against the actual candidate DEX projection."""

# Fixture path, run-time owner. Neither a historical Java implementation nor a
# binary from a previous release is copied into the test classpath.
fixtures = {
    "v2.0.0-dev.1": {name: name for name in (
        "ExitBackPolicy", "LiveRecoveryPolicy", "LiveStreamUpdatePolicy",
        "HlsKeyRefreshPolicy", "HlsBlankSegmentPolicy", "HlsFullSegmentPolicy")},
    "v2.0.1-dev.1": {"PlaylistGesturePolicy": "PlaylistGesturePolicy"},
    "v2.0.1-dev.4": {"ScrollRestorePolicy204": "ScrollRestorePolicy204"},
    "v2.0.1-dev.5": {"ScrollRestorePolicy205": "ScrollRestorePolicy205"},
    "v2.0.2-dev.4": {"e/e/a/AppBarLayoutMath202": "AppBarLayoutMath202",
        "e/e/a/NicolivePopupCorner202": "NicolivePopupCorner202", "e/e/a/NicolivePopupTap202": "PopupTouchPolicy125"},
    "v2.0.5-dev.5": {"CommentFlow220": "CommentFlow220"},
    "v2.0.6-dev.5": {"CommentFlow265": "CommentFlow220"},
    "v2.0.6-dev.8": {"ScrollingTimeline267": "ScrollingTimeline267", "PlaybackChoice266": "PlaybackChoice266"},
    "v2.0.6-dev.11": {"PlaybackChoiceOrder270": "PlaybackChoiceOrder270"},
}
owners = {owner for group in fixtures.values() for owner in group.values()}
nested = {"HlsBlankSegmentPolicy": "Result", "HlsFullSegmentPolicy": "Result",
    "PopupTouchPolicy125": "State", "ScrollingTimeline267": "Entry"}


def policy_cases(rev, temp):
    cases = []
    for version, group in fixtures.items():
        for key, owner in group.items():
            src = rev / version / "tests" / (key + "Test.java")
            text = src.read_text(encoding="utf-8")
            name = ("e.e.a." if "package e.e.a;" in text else "") + src.stem
            # JVM projection omits javac InnerClasses metadata. Change only the
            # source spelling of that type to its identical binary name; keep all
            # method calls, conditions and assertion messages unchanged.
            if owner in nested:
                alias = owner + "." + nested[owner]
                if alias not in text:
                    raise ValueError(f"nested test type missing: {name}: {alias}")
                src = temp / src.name
                src.write_text(text.replace(alias, owner + "$" + nested[owner]), encoding="utf-8")
            cases.append((src, name))
    return cases
