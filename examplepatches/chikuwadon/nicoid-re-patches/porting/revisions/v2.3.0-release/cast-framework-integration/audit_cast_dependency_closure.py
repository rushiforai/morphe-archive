"""Audit the complete AndroidX runtime exported by the official Cast Framework build."""
from collections import Counter
from hashlib import sha256
import json
from pathlib import Path
import re
import sys

application, donor, artifacts, output = map(Path, sys.argv[1:])

def classes(root):
    result = {}
    for path in sorted(root.rglob("*.smali")):
        body = path.read_text()
        owner = body.splitlines()[0].split()[-1]
        assert owner not in result
        result[owner] = body
    return result

baseline, sdk = classes(application), classes(donor)
overlap = sorted(set(sdk) & set(baseline))
prefixes = ("Landroidx/", "Landroid/support/")
androidx = {owner for owner in sdk if owner.startswith(prefixes)}
refs = set()
operand_refs = set()
pattern = re.compile(r'L(?:androidx|android/support)/[^;<\s,"}]+;')
for body in sdk.values():
    refs.update(pattern.findall(body))
    without_strings = re.sub(r'"(?:[^"\\]|\\.)*"', '""', body)
    operand_refs.update(pattern.findall(without_strings))
missing = sorted(refs - androidx)
missing_operands = sorted(operand_refs - androidx)

compiled = sorted(owner for owner in sdk if
                  owner.startswith("Lapp/nicoid/castmigration/NicoidCast"))
assert len(compiled) >= 8
runtime = {}
for row in (artifacts / "coordinates.tsv").read_text().splitlines():
    coordinate, name = row.split("\t")
    path = artifacts / name
    record = {"file": name, "sha256": sha256(path.read_bytes()).hexdigest(), "size_bytes": path.stat().st_size}
    assert coordinate not in runtime or runtime[coordinate] == record
    runtime[coordinate] = record
summary = {
    "baseline_classes": len(baseline),
    "sdk_fixture_classes": len(sdk),
    "shared_class_names_by_namespace": dict(Counter("/".join(type_name[1:-1].split("/")[:2])
                                                  for type_name in overlap)),
    "shared_class_names": overlap,
    "androidx_and_support_class_count": len(androidx),
    "androidx_and_support_type_references_unresolved": missing,
    "androidx_and_support_structural_references_unresolved": missing_operands,
    "compiled_bridge": compiled,
    "runtime": runtime,
    "scope": "Descriptor-level closure in standalone APK. This does not establish "
             "app class compatibility, reflection names, manifest or resource XML class resolution.",
}
output.write_text(json.dumps(summary, indent=2) + "\n")
print(f"Resolved dependency graph: {len(runtime)} artifacts, {len(sdk)} DEX classes")
print(f"Overlap with legacy APK: {len(overlap)} classes")
print(f"Standalone AndroidX/support type definitions: {len(androidx)}, "
      f"missing structural type operands: {len(missing_operands)}, metadata-inclusive: {len(missing)}")
