"""Check local component permissions, provider references and Gemini's share FileProvider in a cloned APK."""

import argparse
import re
import subprocess
from pathlib import Path

ROBIN = "com.google.android.apps.search.assistant.surfaces.voice.robin.fileprovider"


def verify(original, patched, aapt, morphe):
    def dex_references(apk, names):
        tool = Path(__file__).with_name("CloneReferences.java")
        return set(subprocess.check_output(
            ["java", "-Xmx4g", "-cp", morphe, tool, apk, *sorted(names)], text=True,
        ).splitlines())

    def manifest(apk):
        return subprocess.check_output([aapt, "dump", "xmltree", apk, "AndroidManifest.xml"], text=True)

    def names(xml, tag):
        return set(re.findall(rf'E: {tag} \(line=\d+\)\n(?: +A: [^\n]+\n)*? +A: android:name[^=]*="([^"]+)"', xml))

    def authorities(xml):
        return {s for value in re.findall(r'android:authorities[^=]*="([^"]+)"', xml) for s in value.split(";")}

    stock, clone = manifest(original), manifest(patched)
    package = re.search(r'A: package="([^"]+)"', stock)[1]
    renamed = package + ".morphe"
    assert f'A: package="{renamed}"' in clone

    def rename(value):
        return value.replace(package, renamed, 1) if value.startswith(package + ".") else renamed + "_" + value

    providers = authorities(stock)
    if package == "com.google.android.googlequicksearchbox":
        assert ROBIN in providers, "Missing source Gemini provider"
    assert providers and {rename(a) for a in providers} == authorities(clone), "Provider mismatch"
    perms = {s for s in names(stock, "permission") if not s.startswith(".")}
    assert {rename(s) for s in perms} <= names(clone, "permission"), "Missing custom permission"
    blocked = set(re.findall(r'android:(?:readPermission|writePermission|permission)[^=]*="([^"]+)"', clone))
    assert not (perms & (blocked | names(clone, "uses-permission"))), "Stale component permission"

    originals = providers | perms
    code = dex_references(patched, originals | {rename(name) for name in originals})
    if ROBIN in providers:
        assert "PROCESS_NAME_OK" in code, "Process-name fix is missing"
        authority = rename(ROBIN)
        assert authority in code, "No DEX reference to cloned Gemini FileProvider"
        provider = next(s for s in clone.split("E: provider (") if f'"{authority}"' in s).split("\n      E:", 1)[0]
        assert re.search(r"android:exported\([^)]*\)=\(type 0x12\)0x0\b", provider)
        assert re.search(r"android:grantUriPermissions\([^)]*\)=\(type 0x12\)0xffffffff", provider)
        assert "android.support.FILE_PROVIDER_PATHS" in provider
        paths_id = re.search(r"android:resource\([^)]*\)=@(0x[0-9a-f]+)", provider)[1]
        resources = subprocess.check_output([aapt, "dump", "--values", "resources", patched], text=True, errors="replace")
        paths = re.search(rf'resource {paths_id} .*:xml/.*: t=.*\n\s+\(string\d+\) "([^"]+)"', resources)[1]
        xml = subprocess.check_output([aapt, "dump", "xmltree", patched, paths], text=True)
        assert 'path="assistant/export"' in xml and 'path="assistant/attachment"' in xml

    assert not originals.intersection(code), f"Stale provider or permission literals: {originals.intersection(code)}"
    for value in dex_references(original, originals):
        if value.startswith("content://"):
            authority = re.split(r"[/?#]", value[10:], 1)[0]
            expected = value.replace("content://" + authority, "content://" + rename(authority), 1)
            assert value not in code, value
        else:
            expected = rename(value)
        assert expected in code, f"Missing rewritten reference: {expected}"
    print(f"{patched.name}: verified {len(providers)} providers and {len(perms)} app-defined permissions")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("original", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("--aapt", default="aapt")
    parser.add_argument("--morphe", required=True, type=Path, help="Morphe Desktop all-in-one JAR")
    args = parser.parse_args()
    verify(args.original, args.patched, args.aapt, args.morphe)
