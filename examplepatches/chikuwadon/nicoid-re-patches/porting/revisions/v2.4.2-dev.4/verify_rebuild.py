#!/usr/bin/env python3
"""Compare APKs from the baseline, optimized build and forced cleanup rollback."""
import re
import sys
from pathlib import Path
from zipfile import ZipFile

sys.path.insert(0, str(Path(__file__).resolve().parents[3] / ".github/scripts"))
from audit_predictive_back import Dex, audit
from verify_runtime_inventory import require


def inventory(path):
    definitions, references = set(), set()
    with ZipFile(path) as apk:
        for name in apk.namelist():
            if not re.fullmatch(r"classes(?:[2-9]|[1-9][0-9]+)?\.dex", name):
                continue
            dex = Dex(apk.read(name))
            names = {dex.typ(dex.u32(dex.co + 32 * index)) for index in range(dex.nc)}
            require(len(names) == dex.nc and definitions.isdisjoint(names), "Duplicate APK class")
            definitions.update(names)
            references.update(dex.typ(index).lstrip("[") for index in range(dex.nt))
        for name in ("AndroidManifest.xml", "resources.arsc"):
            require(apk.getinfo(name).file_size > 0, f"Missing {name}")
        manifest = apk.read("AndroidManifest.xml")
        resources = apk.read("resources.arsc")
    require(definitions, "Missing APK classes")
    require(not any(reference.startswith("Le/d/b/b/") for reference in references),
            f"Old Google SDK type remains in {path.name}")
    gms = "Lcom/google/android/gms/"
    require(not {reference for reference in references - definitions if reference.startswith(gms)},
            f"Unresolved Google SDK type in {path.name}")
    return definitions, manifest, resources


def verify(baseline, optimized, fallback, optimized_log, fallback_log):
    original, manifest, resources = inventory(baseline)
    normal, normal_manifest, normal_resources = inventory(optimized)
    retained, fallback_manifest, fallback_resources = inventory(fallback)
    require(original == normal, "Optimized APK class inventory differs from the baseline")
    require(normal < retained and len(retained - normal) == 1132, "Unexpected fallback inventory")
    require(not any(name.startswith(("Lokhttp3/", "Li/", "Lcom/google/android/gms/"))
                    for name in retained - normal), "Unexpected SDK or legacy network class retained")
    require(manifest == normal_manifest == fallback_manifest, "Manifest changed")
    require(resources == normal_resources == fallback_resources, "Resource table changed")
    hooks = [audit(apk)["app_candidates"] for apk in (baseline, optimized, fallback)]
    require(hooks[0] == hooks[1] == hooks[2], "Back hook inventory changed")
    regular = optimized_log.read_text()
    rollback = fallback_log.read_text()
    require("Optimized cleanup verified: 16925 -> 11425" in regular, "Optimized cleanup was not exercised")
    markers = ("Optimized cleanup rolled back: IllegalStateException injected optimized cleanup failure",
               "Retrying with only the required Cast migration cleanup",
               "Required Cast cleanup verified: 16925 -> 12557",
               "Legacy SDK helper relocation verified: profile=reviewed, references=294")
    position = 0
    for marker in markers:
        position = rollback.find(marker, position)
        require(position >= 0, f"Missing fallback milestone: {marker}")
        position += len(marker)
    print(f"PASS: {len(normal)} optimized / {len(retained)} fallback classes, "
          f"{len(hooks[0])} Back hook candidates; Cast types resolve in both APKs")


if __name__ == "__main__":
    if len(sys.argv) != 6:
        raise SystemExit("Usage: verify_rebuild.py <baseline.apk> <optimized.apk> <fallback.apk> <optimized.log> <fallback.log>")
    verify(*map(Path, sys.argv[1:]))
