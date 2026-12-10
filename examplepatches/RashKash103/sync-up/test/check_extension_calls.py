# /// script
# requires-python = ">=3.10"
# dependencies = ["androguard==4.1.4"]
# ///
"""
Resolve every call a patched APK makes into this bundle's extension classes.

A call is resolved by its exact descriptor, so a patch naming a parameter after the type of
the register it hands over rather than after the type the extension declares asks for a method
that is not there. Nothing else catches that: it compiles, it patches, it verifies, and it
throws NoSuchMethodError the first time the instruction runs, on a device — where, being an
Error rather than an Exception, it is not even logged by the app's own handlers.

Usage:  uv run test/check_extension_calls.py <patched.apk>

Exits non-zero where anything is unresolved. Eleven findings are expected and benign: the
compiler's generated values() on each enum calls clone(), which java.lang.Enum declares.
"""

import re
import sys

from loguru import logger

logger.remove()

from androguard.misc import AnalyzeAPK  # noqa: E402  (after the logger is quietened)

OURS = "Lapp/morphe/extension/"

# The compiler writes values() as a clone() of the backing array, and Enum declares clone().
BENIGN = re.compile(r"^clone\(\)Ljava/lang/Object;$")


def main(path: str) -> int:
    _, dexes, _ = AnalyzeAPK(path)

    declared: dict[str, set[str]] = {}
    supers: dict[str, str] = {}
    for dex in dexes:
        for klass in dex.get_classes():
            name = klass.get_name()
            supers[name] = klass.get_superclassname()
            if not name.startswith(OURS):
                continue
            declared[name] = {
                method.get_name() + method.get_descriptor().replace(" ", "")
                for method in klass.get_methods()
            }

    def resolves(owner: str, signature: str) -> bool:
        """Walk our own hierarchy only. Leaving it means the method is not ours to declare."""
        seen: set[str] = set()
        while owner and owner.startswith(OURS) and owner not in seen:
            seen.add(owner)
            if signature in declared.get(owner, set()):
                return True
            owner = supers.get(owner, "")
        return False

    call = re.compile(r"(L[\w/$;]+;)->([\w<>$]+)\(([^)]*)\)(\S+)")
    unresolved, checked, benign = [], 0, 0

    for dex in dexes:
        for klass in dex.get_classes():
            for method in klass.get_methods():
                code = method.get_code()
                if code is None:
                    continue
                for instruction in code.get_bc().get_instructions():
                    if not instruction.get_name().startswith("invoke"):
                        continue
                    found = call.search(instruction.get_output())
                    if not found:
                        continue
                    owner, named, parameters, returns = found.groups()
                    if not owner.startswith(OURS):
                        continue
                    checked += 1
                    signature = f"{named}({parameters.replace(' ', '')}){returns}"
                    if resolves(owner, signature):
                        continue
                    if BENIGN.match(signature):
                        benign += 1
                        continue
                    unresolved.append(
                        (klass.get_name(), method.get_name(), owner, signature)
                    )

    print(f"checked {checked} calls into {OURS}* ({benign} benign Enum.clone)")
    if not unresolved:
        print("all resolved")
        return 0

    print(f"UNRESOLVED: {len(unresolved)}")
    for where, inside, owner, signature in sorted(set(unresolved)):
        near = [
            each
            for each in declared.get(owner, set())
            if each.split("(")[0] == signature.split("(")[0]
        ]
        print(f"  {where}->{inside}")
        print(f"    calls {owner}->{signature}")
        print(f"    declared with that name: {near or 'NONE'}")
    return 1


if __name__ == "__main__":
    if len(sys.argv) != 2:
        print(__doc__)
        raise SystemExit(2)
    raise SystemExit(main(sys.argv[1]))
