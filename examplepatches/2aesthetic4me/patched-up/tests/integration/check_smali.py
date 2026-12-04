"""Structural checks of the patched smali produced by "Filter Notifications".

Usage: python -I check_smali.py <decoded_smali_root> <mode>
  mode = full        -> displayer filter + Braze patch expected (default options)
  mode = braze-only  -> displayer untouched, Braze patch expected

Prints PASS/FAIL lines and exits non-zero on any FAIL.
"""
import pathlib
import re
import sys

BLOCKED_DEFAULT = [
    "SAVED_SEARCH", "FOLLOW_AD", "FOLLOW_AD_LIVE_SINCE_14_DAYS",
    "FOLLOW_AD_DESCRIPTION_CHANGED", "FOLLOW_AD_IMAGE_ADDED", "FOLLOW_USER",
]
NOTIFY = "Landroidx/core/app/NotificationManagerCompat;->a(Ljava/lang/String;ILandroid/app/Notification;)V"
LABEL = re.compile(r"^:\w+$")
results = []


def check(name, ok, detail=""):
    results.append(ok)
    print(("PASS " if ok else "FAIL ") + name + (f"  [{detail}]" if detail and not ok else ""))


def method_body(path, signature_prefix):
    lines, inside = [], False
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if line.startswith(".method") and signature_prefix in line:
            inside = True
            continue
        if inside and line == ".end method":
            return lines
        if inside and line and not line.startswith(".line") and not line.startswith("#"):
            lines.append(line)
    return None


def find_file(root, rel_suffix, needle):
    for path in root.rglob(pathlib.Path(rel_suffix).name):
        if path.as_posix().endswith(rel_suffix) and needle in path.read_text(encoding="utf-8"):
            return path
    return None


def branch_targets(line):
    return re.findall(r":\w+", line.split(",")[-1]) if re.match(r"^(if-|goto)", line) else []


def check_displayer(root, expect_filter):
    path = find_file(root, "ebk/core/notifications/displayer/f.smali", "NOTIFICATION_CHANNEL_ID_LOW_PRIO")
    check("displayer class found", path is not None)
    if path is None:
        return
    body = method_body(path, "a(Landroid/content/Context;")
    check("displayer method found", body is not None)
    if body is None:
        return
    has_filter = any('"MorpheNotifFilter"' in l for l in body)
    if not expect_filter:
        check("displayer untouched when all app filters and logging are off",
              not has_filter and not any('"SAVED_SEARCH"' in l or '"/empfehlungen"' in l for l in body))
        return
    check("filter present in displayer", has_filter)
    if not has_filter:
        return
    first_log = next(i for i, l in enumerate(body) if '"MorpheNotifFilter"' in l)
    start = max(i for i in range(first_log) if body[i].startswith("iget-object"))
    check("filter is preceded by label-carrying nop", body[start - 1] == "nop" and LABEL.match(body[start - 2] or ""),
          f"{body[start - 2:start]}")
    suppressed = next(i for i, l in enumerate(body) if '"suppressed"' in l)
    exit_goto = next(i for i in range(suppressed, len(body)) if body[i].startswith("goto"))
    exit_label = branch_targets(body[exit_goto])[0]
    notify_idx = max(i for i, l in enumerate(body) if NOTIFY in l)
    after_notify = []
    for l in body[notify_idx + 1:]:
        if not LABEL.match(l):
            break
        after_notify.append(l)
    check("block path jumps directly behind the notify call", exit_label in after_notify, f"{exit_label} vs {after_notify}")
    check("block path ends in Unit return", any("Lkotlin/b1;->a" in l or "sget-object" in l for l in body[notify_idx + 1:notify_idx + 5]))

    original = next(i for i in range(exit_goto + 1, len(body)) if not LABEL.match(body[i]))
    check("pass path continues with original activity read", body[original].startswith("iget-object"), body[original])
    pass_labels = [l for l in body[exit_goto + 1:original] if LABEL.match(l)]
    outside_refs = [
        (i, l) for i, l in enumerate(body)
        if not (start <= i <= exit_goto) and any(t in pass_labels for t in branch_targets(l))
    ]
    check("no jump from outside the filter bypasses it", not outside_refs, str(outside_refs[:3]))
    filter_code = "\n".join(body[start:exit_goto])
    for t in BLOCKED_DEFAULT:
        check(f"blocks {t} by exact equals", f'"{t}"' in filter_code)
    for t in ["CONVERSATION", "CONVERSATION_RELOAD", "TRANSACTION_RATING_REVIEW"]:
        check(f"never blocks {t}", f'"{t}"' not in filter_code)
    check("recommendation check (GENERIC_PUSH + /empfehlungen)",
          '"GENERIC_PUSH"' in filter_code and '"/empfehlungen"' in filter_code)


def check_braze(root):
    path = find_file(root, "com/braze/push/BrazePushReceiver$Companion.smali", "appboy_notification")
    check("Braze receiver found", path is not None)
    if path is None:
        return
    body = method_body(path, "handlePushNotificationPayload(")
    check("Braze payload method found", body is not None)
    if body is None:
        return
    perm = next(i for i, l in enumerate(body) if '"android.permission.POST_NOTIFICATIONS"' in l)
    move = body[perm + 2]
    reg = move.split()[-1]
    check("Braze permission result forced to DENIED", move.startswith("move-result") and body[perm + 3] == f"const/16 {reg}, -0x1",
          f"{body[perm + 1:perm + 4]}")
    check("Braze wakeScreen removed", not any("wakeScreenIfAppropriate" in l for l in body))
    check("Braze received broadcast kept", any("sendPushMessageReceivedBroadcast" in l for l in body))


def check_entry(root, expect_filter):
    path = find_file(root, "com/google/firebase/messaging/FirebaseMessagingService.smali", "handleIntent")
    check("Firebase entry class found", path is not None)
    if path is None:
        return
    body = method_body(path, "handleIntent(Landroid/content/Intent;)V")
    check("Firebase handleIntent found", body is not None)
    if body is None:
        return
    has_filter = any('"activity"' in l for l in body)
    if not expect_filter:
        check("entry untouched without app filters", not has_filter)
        return
    # apktool renames the inline labels (:entry_pass -> :cond_N etc.), so match on structure, not label names.
    body = [l for l in body if not l.startswith(".")]  # drop .locals/.param/.end param directives
    check("entry filter present at method start", has_filter and body[0].startswith("move-object/from16"), body[0])
    # The filter is everything the patch injected before the original method body. The original handleIntent
    # starts by reading the intent extras itself; our block ends at the single injected return-void.
    ret = next((i for i, l in enumerate(body) if l == "return-void"), -1)
    check("entry filter injects a return-void before the original body", ret >= 0)
    code = body[: ret + 1]
    joined = "\n".join(code)
    check("entry filter acts only on notification payloads",
          '"gcm.n.e"' in joined and '"gcm.notification.e"' in joined)
    # The return-void sits in the block branch (possibly after a log call). The branch must be reachable
    # only by an explicit jump: the instruction before its entry label is an unconditional goto/return/throw,
    # so no normal path falls through into the return.
    label_before = max((i for i in range(ret) if LABEL.match(body[i])), default=-1)
    before_label = body[label_before - 1] if label_before >= 1 else ""
    check("entry return-void is reached only via an explicit jump",
          label_before >= 1 and re.match(r"^(goto|return|throw)", before_label), before_label)
    for t in BLOCKED_DEFAULT:
        check(f"entry blocks {t}", f'"{t}"' in joined)
    check("entry never blocks CONVERSATION", '"CONVERSATION"' not in joined)
    check("entry Braze fallback inactive while Braze hook applies", '"_ab"' not in joined)


def main():
    root, mode = pathlib.Path(sys.argv[1]), sys.argv[2]
    check_displayer(root, expect_filter=(mode == "full"))
    check_braze(root)
    check_entry(root, expect_filter=(mode == "full"))
    failed = results.count(False)
    print(f"SUMMARY {len(results) - failed}/{len(results)} checks passed")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
