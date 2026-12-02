"""Inventory resource and instruction-level AndroidX ABI gaps for an SDK replacement."""
from collections import Counter
import json
from pathlib import Path
import re
import sys
from xml.etree import ElementTree as ET
from zipfile import ZipFile


def classes(root):
    result = {}
    for file in root.rglob("*.smali"):
        content = file.read_text()
        owner = content.splitlines()[0].split()[-1]
        assert owner not in result
        parents = re.findall(r"(?m)^\.(?:super|implements) (L[^;]+;)$", content)
        declarations = set(re.findall(r"(?m)^\.method .* (\S+)$", content))
        declarations.update(re.findall(r"(?m)^\.field .*? (\S+:\S+)(?: .*)?$", content))
        result[owner] = content, parents, declarations
    return result


def available(classes_by_name, owner, member):
    visited = set()
    pending = [owner]
    while pending:
        name = pending.pop()
        if name in visited or name not in classes_by_name:
            continue
        visited.add(name)
        _, parents, members = classes_by_name[name]
        if member in members:
            return True
        if not member.startswith("<init>("):
            pending.extend(parents)
    return False


old_path, sdk_path, input_path, resource_dump, output = map(Path, sys.argv[1:])
bundled, official = classes(old_path), classes(sdk_path)
resources = set(re.findall(r"(?m)^\s+resource 0x[\da-f]+ (\S+)", resource_dump.read_text()))
resource_gaps = {}
pom_edges = {}
for aar in sorted(input_path.glob("*.aar")):
    with ZipFile(aar) as archive:
        rows = archive.read("R.txt").decode().splitlines() if "R.txt" in archive.namelist() else []
    keys = {f"{parts[1]}/{parts[2]}" for row in rows if (parts := row.split())[1] != "styleable"}
    resource_gaps[aar.stem] = sorted(keys.difference(resources))
    pom = ET.parse(aar.with_suffix(".pom"))
    ns = {"m": "http://maven.apache.org/POM/4.0.0"}
    pom_edges[aar.stem] = [":".join(node.findtext("m:" + field, namespaces=ns)
                                  for field in ("groupId", "artifactId", "version"))
                          for node in pom.findall("./m:dependencies/m:dependency", ns)]

incompatibilities = Counter()
for caller, (source, _, _) in official.items():
    for owner, signature in re.findall(r"(Landroidx/[^;]+;)->([^\s,]+)", source):
        if not available(bundled, owner, signature):
            incompatibilities[owner + "->" + signature] += 1

summary = {
    "official_sdk_classes": len(official),
    "same_name_classes": len(bundled.keys() & official.keys()),
    "sdk_to_available_androidx_unresolved_symbols": dict(sorted(incompatibilities.items())),
    "direct_pom_dependencies": pom_edges,
    "missing_existing_resource_names": resource_gaps,
    "scope": "AAR resource names exclude styleable arrays. AndroidX member check uses "
             "currently installed DEX class metadata and app inheritance, before integrating new transitives.",
}
output.write_text(json.dumps(summary, indent=2) + "\n")
print("AndroidX unresolved direct SDK member operands:", len(incompatibilities), sum(incompatibilities.values()))
print("Resource gaps:", {key: len(value) for key, value in resource_gaps.items()})
