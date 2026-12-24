"""Repository invariant checks that do not need a stock APK.

These catch the hand-maintained drift the bump checklist in AGENTS.md describes:
versions in Constants.kt, the app handbook, verify_fingerprints.py's TARGETS, and the
extension class descriptors embedded in patch sources.
"""

import re
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
TOOLS = ROOT / "tools"
PATCHES = ROOT / "patches" / "src" / "main" / "kotlin" / "dev" / "hyzor" / "patches"
DOCS = ROOT / "docs" / "apps"
EXTENSIONS = ROOT / "extensions"

sys.path.insert(0, str(TOOLS))
import check_updates  # noqa: E402
import verify_fingerprints  # noqa: E402


def strip_comments_and_strings(text: str) -> str:
    """Blank comments and string literals, keeping newlines and brace positions."""
    out = []
    i = 0
    n = len(text)
    while i < n:
        if text.startswith("//", i):
            j = text.find("\n", i)
            i = n if j < 0 else j
        elif text.startswith("/*", i):
            j = text.find("*/", i + 2)
            end = n if j < 0 else j + 2
            out.append("".join(ch if ch == "\n" else " " for ch in text[i:end]))
            i = end
        elif text.startswith('"""', i):
            j = text.find('"""', i + 3)
            end = n if j < 0 else j + 3
            out.append("".join(ch if ch == "\n" else " " for ch in text[i:end]))
            i = end
        elif text[i] in ('"', "'"):
            quote = text[i]
            j = i + 1
            while j < n:
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == quote:
                    j += 1
                    break
                j += 1
            out.append("".join(ch if ch == "\n" else " " for ch in text[i:j]))
            i = j
        else:
            out.append(text[i])
            i += 1
    return "".join(out)


class ConstantsDriftTest(unittest.TestCase):
    def test_verify_fingerprints_targets_match_constants(self):
        apps = check_updates.discover_apps()
        names = {app.name for app in apps}
        targets = set(verify_fingerprints.TARGETS)
        self.assertEqual(
            names,
            targets,
            f"verify_fingerprints.py TARGETS differs from Constants.kt apps: "
            f"missing={sorted(names - targets)} extra={sorted(targets - names)}",
        )

    def test_handbook_names_every_supported_target(self):
        failures = []
        for app in check_updates.discover_apps():
            matches = [p for p in DOCS.glob("*.md") if app.package in p.read_text(encoding="utf-8")]
            if len(matches) != 1:
                failures.append(
                    f"{app.folder}: package {app.package} found in {len(matches)} docs under docs/apps"
                )
                continue
            text = matches[0].read_text(encoding="utf-8")
            for version in app.targets:
                candidates = [version]
                parenthesised = re.search(r"\(([^)]+)\)", version)
                if parenthesised:
                    candidates.append(parenthesised.group(1))
                if not any(candidate in text for candidate in candidates):
                    failures.append(
                        f"{matches[0].relative_to(ROOT)} does not mention target {version!r} "
                        f"from {app.folder}/shared/Constants.kt"
                    )
        self.assertTrue(not failures, "\n".join(failures))


class ExtensionDescriptorTest(unittest.TestCase):
    def _resolved_sources(self):
        """Yield each patch source with extension string constants substituted."""
        for app_dir in sorted(p for p in PATCHES.iterdir() if p.is_dir()):
            files = list(app_dir.rglob("*.kt"))
            consts = {}
            for source in files:
                text = source.read_text(encoding="utf-8")
                for match in re.finditer(
                    r'(?:private\s+|internal\s+|public\s+)?const\s+val\s+(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"',
                    text,
                ):
                    value = match.group(2).replace('\\"', '"')
                    consts[match.group(1)] = value
                    consts[f"Constants.{match.group(1)}"] = value
            for _ in range(6):
                for name, value in list(consts.items()):
                    for key, replacement in sorted(consts.items(), key=lambda item: -len(item[0])):
                        value = re.sub(
                            r"\$\{?" + re.escape(key) + r"\}?",
                            lambda _match, value=replacement: value,
                            value,
                        )
                    consts[name] = value
            extension_consts = {
                name: value
                for name, value in consts.items()
                if "Ldev/hyzor/extension/" in value and "." not in name
            }
            for source in files:
                text = source.read_text(encoding="utf-8")
                resolved = re.sub(
                    r"\$\{?([A-Za-z_][A-Za-z0-9_]*)\}?",
                    lambda match, extension_consts=extension_consts: extension_consts.get(
                        match.group(1), match.group(0)
                    ),
                    text,
                )
                yield source.relative_to(ROOT).as_posix(), resolved

    def _extension_descriptors(self):
        found = set()
        for source, resolved in self._resolved_sources():
            for match in re.finditer(r"(Ldev/hyzor/extension/[A-Za-z0-9_/$]+);", resolved):
                found.add((source, match.group(1)))
        return found

    def _extension_method_references(self):
        found = set()
        for source, resolved in self._resolved_sources():
            for match in re.finditer(
                r"(Ldev/hyzor/extension/[A-Za-z0-9_/$]+;)->([A-Za-z_][A-Za-z0-9_]*)\s*\(",
                resolved,
            ):
                found.add((source, match.group(1), match.group(2)))
        return found

    def _java_file(self, descriptor):
        app = descriptor.split("/")[3]
        path = "/".join(descriptor.split("/")[4:]).rstrip(";")
        outer, _, nested = path.partition("$")
        java = (
            EXTENSIONS
            / app
            / "src"
            / "main"
            / "java"
            / "dev"
            / "hyzor"
            / "extension"
            / app
            / f"{outer}.java"
        )
        return java, nested

    def test_every_extension_descriptor_exists(self):
        descriptors = self._extension_descriptors()
        self.assertTrue(descriptors, "no extension descriptors found in patch sources")
        failures = []
        for source, descriptor in sorted(descriptors):
            java, nested = self._java_file(descriptor)
            if not java.is_file():
                failures.append(f"{source}: {descriptor} has no class file {java.relative_to(ROOT)}")
                continue
            if nested:
                java_text = java.read_text(encoding="utf-8")
                if not re.search(rf"\b(?:class|interface|enum|record)\s+{re.escape(nested)}\b", java_text):
                    failures.append(
                        f"{source}: nested class {descriptor} not found in {java.relative_to(ROOT)}"
                    )
        self.assertTrue(not failures, "\n".join(failures))

    def test_every_extension_method_reference_exists(self):
        references = self._extension_method_references()
        self.assertTrue(references, "no extension method references found in patch sources")
        failures = []
        for source, descriptor, method in sorted(references):
            java, _nested = self._java_file(descriptor)
            if not java.is_file():
                failures.append(f"{source}: {descriptor}->{method} has no class file {java.relative_to(ROOT)}")
                continue
            java_text = java.read_text(encoding="utf-8")
            if not re.search(rf"\b{re.escape(method)}\s*\(", java_text):
                failures.append(
                    f"{source}: {descriptor}->{method} has no method {method} in {java.relative_to(ROOT)}"
                )
        self.assertTrue(not failures, "\n".join(failures))

    def test_extension_file_constants_match_extension_modules(self):
        failures = []
        for constants in sorted(PATCHES.glob("*/shared/Constants.kt")):
            text = constants.read_text(encoding="utf-8")
            for extension in re.findall(r'EXTENSION_FILE\s*=\s*"extensions/([^"]+)\.mpe"', text):
                module = EXTENSIONS / extension
                if not (module / "build.gradle.kts").is_file():
                    failures.append(
                        f"{constants.relative_to(ROOT)}: EXTENSION_FILE extensions/{extension}.mpe "
                        f"has no module at {module.relative_to(ROOT)}"
                    )
                if not (module / "src" / "main" / "java").is_dir():
                    failures.append(
                        f"{constants.relative_to(ROOT)}: extension module {module.relative_to(ROOT)} has no Java sources"
                    )
        self.assertTrue(not failures, "\n".join(failures))


class MutableClassGuardTest(unittest.TestCase):
    def test_no_mutable_class_inside_class_def_for_each(self):
        failures = []
        for source in sorted(PATCHES.rglob("*.kt")):
            code = strip_comments_and_strings(source.read_text(encoding="utf-8"))
            for match in re.finditer(r"\bclassDefForEach\s*(?:\([^)]*\))?\s*\{", code):
                start = match.end() - 1
                depth = 0
                end = len(code)
                for index in range(start, len(code)):
                    if code[index] == "{":
                        depth += 1
                    elif code[index] == "}":
                        depth -= 1
                        if depth == 0:
                            end = index
                            break
                if "mutableClassDefBy" in code[start:end]:
                    line = code.count("\n", 0, match.start()) + 1
                    failures.append(
                        f"{source.relative_to(ROOT)}:{line}: mutableClassDefBy inside classDefForEach "
                        "(collect the class first, then make only that class mutable)"
                    )
        self.assertTrue(not failures, "\n".join(failures))


if __name__ == "__main__":
    unittest.main()
