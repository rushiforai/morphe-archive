#!/usr/bin/env python3
"""Checks that the classes the "Block ad slot requests" patch relies on look the way the patch expects.

Usage:  python3 -I scripts/verify_ad_slots.py DIR VERSION   (VERSION is 9.2.4.2644 or 9.2.8.2982)

DIR holds the classes*.dex files of the stock Spotify 9.2.4.2644 base.apk (unzip base.apk, or unzip the .apkm and
then base.apk). Needs `pip install androguard`. This mirrors the structural checks in AdSlotsPatch.kt, so run it
against a new Spotify version before trying to patch it. It reads the dex files only; it does not run Spotify.
Exit status is 0 when every check passes.
"""
import glob
import os
import sys

from loguru import logger

logger.remove()
from androguard.core.dex import DEX  # noqa: E402  (androguard logs through loguru, so silence it first)

# Per build: dispatcher, slot, action, no-ad value, result interface callers cast to, request job, continuation type.
BUILDS = {
    "9.2.4.2644": ("Lp/e5d1;", "Lp/hx0;", "Lp/v3d1;", "Lp/x3d1;", "Lp/y3d1;", "Lp/kdr0;", "Lp/gnn;"),
    "9.2.8.2982": ("Lp/zze1;", "Lp/jx0;", "Lp/rye1;", "Lp/tye1;", "Lp/uye1;", "Lp/pre1;", "Lp/j5o;"),
}
DISPATCHER = SLOT = ACTION = NO_AD = RESULT = JOB = EXPECTED_PARAMS = None
EXPECTED_ACTIONS = {"now", "fetch", "clear", "clear_all"}
failures = []


def check(ok, message):
    print(("PASS  " if ok else "FAIL  ") + message)
    if not ok:
        failures.append(message)


def params_of(descriptor):
    """Split '(Lp/a; Lp/b; I)Ljava/lang/Object;' into its parameter types."""
    inner = descriptor[descriptor.index("(") + 1:descriptor.index(")")]
    return inner.split()


def main(directory, version):
    global DISPATCHER, SLOT, ACTION, NO_AD, RESULT, JOB, EXPECTED_PARAMS
    DISPATCHER, SLOT, ACTION, NO_AD, RESULT, JOB, continuation = BUILDS[version]
    EXPECTED_PARAMS = [DISPATCHER, SLOT, ACTION, "Ljava/util/Map;", continuation, "I"]
    files = sorted(glob.glob(os.path.join(directory, "classes*.dex")))
    if not files:
        sys.exit("No classes*.dex files in " + directory)
    found = {}  # class name -> list of (file, class)
    wanted = {DISPATCHER, SLOT, ACTION, NO_AD, RESULT, JOB}
    for path in files:
        with open(path, "rb") as handle:
            dex = DEX(handle.read())
        for cls in dex.get_classes():
            if cls.get_name() in wanted:
                found.setdefault(cls.get_name(), []).append((os.path.basename(path), cls))

    for name in sorted(wanted):
        check(len(found.get(name, [])) == 1, "%s exists exactly once" % name)
    if failures:
        sys.exit("Missing classes. This is not the Spotify build the patch was written for.")

    def only(name):
        return found[name][0][1]

    def field(cls, name):
        return next((f for f in cls.get_fields() if f.get_name() == name), None)

    for owner in (SLOT, ACTION):
        f = field(only(owner), "a")
        check(f is not None and f.get_descriptor() == "Ljava/lang/String;", "%s has a String field a" % owner)

    no_ad = field(only(NO_AD), "a")
    check(no_ad is not None and no_ad.get_descriptor() == NO_AD and "static" in no_ad.get_access_flags_string(),
          "%s has a static field a of its own type" % NO_AD)
    check(RESULT in (only(NO_AD).get_interfaces() or []), "%s implements %s, the type callers cast results to"
          % (NO_AD, RESULT))

    # The four action strings, read from the enum's static initializer.
    strings = set()
    for m in only(ACTION).get_methods():
        if m.get_name() == "<clinit>" and m.get_code():
            for ins in m.get_code().get_bc().get_instructions():
                if ins.get_name().startswith("const-string"):
                    strings.add(ins.get_output().split('"')[1])
    check(EXPECTED_ACTIONS <= strings, "%s holds the actions %s" % (ACTION, sorted(EXPECTED_ACTIONS)))

    dispatcher = [m for m in only(DISPATCHER).get_methods() if m.get_name() == "a"]
    check(len(dispatcher) == 1, "%s has exactly one method named a" % DISPATCHER)
    method = dispatcher[0]
    descriptor = method.get_descriptor()
    check("static" in method.get_access_flags_string(), "%s->a is static" % DISPATCHER)
    check(params_of(descriptor) == EXPECTED_PARAMS and descriptor.endswith(")Ljava/lang/Object;"),
          "%s->a has the expected parameters and returns Object" % DISPATCHER)

    code = method.get_code()
    instructions = list(code.get_bc().get_instructions())
    outputs = [i.get_output() for i in instructions]
    check(instructions[0].get_name() == "and-int/lit8", "first instruction applies default arguments (and-int/lit8)")
    check(any('"sponsored_context_switch"' in o for o in outputs), "builds the request with sponsored_context_switch")
    check(any(i.get_name() == "new-instance" and o.endswith(JOB) for i, o in zip(instructions, outputs)),
          "creates the %s request job" % JOB)
    # The hook writes v0 and v1 first, so they must be locals rather than parameters.
    check(code.get_registers_size() - code.get_ins_size() >= 2,
          "has at least two local registers for the hook (registers=%d, parameters=%d)"
          % (code.get_registers_size(), code.get_ins_size()))

    # The request job must be able to return the no-ad value, which is what the hook returns. In 9.2.4.2644 that is
    # the job's method g; in 9.2.8.2982 the job is a shared coroutine class, so any of its methods may do it.
    returns_no_ad = False
    for m in only(JOB).get_methods():
        if (version != "9.2.4.2644" or m.get_name() == "g") and m.get_code():
            returns_no_ad = returns_no_ad or any(
                i.get_name() == "sget-object" and i.get_output().endswith(NO_AD + "->a " + NO_AD)
                for i in m.get_code().get_bc().get_instructions()
            )
    check(returns_no_ad, "%s returns %s->a when no ad is prepared" % (JOB, NO_AD))

    print()
    print("%d check(s) failed" % len(failures) if failures else "All checks passed")
    return 1 if failures else 0


if __name__ == "__main__":
    if len(sys.argv) != 3 or sys.argv[2] not in BUILDS:
        sys.exit(__doc__ + "\nVersions: " + ", ".join(BUILDS))
    sys.exit(main(sys.argv[1], sys.argv[2]))
