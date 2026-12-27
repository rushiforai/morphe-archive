"""Build the non-publishing dev.11 using a private instance of the dev.10 overlay engine."""
import importlib.util
import sys
import tempfile
import os
from pathlib import Path
from types import SimpleNamespace

HERE = Path(__file__).resolve().parent
BASE = HERE.parent / "v2.6.4-dev.10"
VERSION = "2.6.4-dev.11"
PARENT = "01eca94165d4752ab7b26daaa29dd393ecad4c9cfd2799533c9695a51e6efd21"


def engine():
    spec = importlib.util.spec_from_file_location("candidate311", BASE / "reproduce.py")
    build = importlib.util.module_from_spec(spec)
    sys.path.insert(0, str(BASE))
    try:
        spec.loader.exec_module(build)
    finally:
        sys.path.pop(0)
    # Only existing helper types may change. Preserve the exact parent builder,
    # strict splice implementation, DEX reserve, registration and archive checks.
    build.need(build.VERSION == "2.6.4-dev.10", "wrong parent version")
    build.prev = SimpleNamespace(VERSION=build.VERSION, prev=build.prev.prev)
    build.HERE = HERE
    build.VERSION = VERSION
    build.PARENT = PARENT
    build.LANES = ("refresh", "transition")
    build.DIRS = {(build.H, "replace"): ("deltas", ".json")}
    def parent(cache):
        cache.mkdir(parents=True, exist_ok=True)
        path = cache / "verified-2.6.4-dev.10.mpp"
        if not path.is_file() or build.sha(path) != PARENT:
            with tempfile.TemporaryDirectory(dir=cache) as tmp:
                out = Path(tmp) / "parent.mpp"
                build.run(sys.executable, "-B", spec.origin, "--cache", cache, "--output", out)
                build.need(build.sha(out) == PARENT, "wrong parent digest")
                os.replace(out, path)
        return path

    build.verified_parent = parent
    return build


if __name__ == "__main__":
    engine().main()
