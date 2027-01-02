"""Fail-closed declaration of source-owned runtime families in the canonical build.

Only the designated Java source is program input. The historical revision and
compile-only ABI remain independently reproducible, not competing owners.
"""
import hashlib
import json
from pathlib import Path
import re


def need(ok, msg):
    if not ok:
        raise ValueError(msg)


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def unique(pairs):
    result = dict(pairs)
    need(len(result) == len(pairs), "duplicate source ownership key")
    return result


def read_json(path):
    return json.loads(path.read_text(), object_pairs_hook=unique)


def path_at(root, rel):
    need(isinstance(rel, str), "invalid source path")
    p = root / rel
    need(p.is_relative_to(root) and p.resolve() == p and p.is_file(),
         "unsafe/missing ownership input: " + str(rel))
    return p


def checked_file(root, row):
    need(set(row) == {"path", "sha256"}, "invalid source input row")
    p = path_at(root, row["path"])
    need(digest(p) == row["sha256"], "source ownership SHA mismatch: " + row["path"])
    return p


def smali_rel(descriptor):
    need(re.fullmatch(r"L[eE]/[eE]/a/[A-Za-z0-9_$]+;", descriptor) is not None,
         "unexpected app-owned descriptor " + str(descriptor))
    return descriptor[1:-1] + ".smali"


def declarations(path):
    rows = []
    for line in path.read_text().splitlines():
        if line.startswith((".class ", ".super ", ".implements ", ".method ", ".field ")):
            rows.append(line)
    return rows


class Ownership:
    def __init__(self, root, manifest, *, inherited=False):
        self.root = root
        self.manifest = manifest
        data = read_json(manifest)
        need(set(data) == {"schema", "family", "baseline", "source", "historical_source",
                           "compile_only", "types", "overlay_plans", "smali_hooks", "tests"}
             and data["schema"] == 1 and data["family"] == "CommentSearch268",
             "unknown source ownership schema")
        contract = read_json(root / "porting/current-build.json")
        if inherited:
            # A later source recipe may inherit the published, verified family
            # without rebuilding or migrating its Java implementation.
            baseline = data["baseline"]
            need(contract["public_parent"]["version"] == baseline["version"] == manifest.parent.name and
                 contract["public_parent"]["sha256"] == baseline["mpp_sha256"],
                 "inherited source ownership baseline drift")
            contract = {"version": baseline["version"], "sha256": baseline["mpp_sha256"],
                        "public_parent": {"sha256": baseline["parent_sha256"]},
                        "source_owner": (manifest.parent / "source-owner.txt").read_text().strip()}
        need(data["baseline"] == {"version": contract["version"],
                                  "mpp_sha256": contract["sha256"],
                                  "parent_sha256": contract["public_parent"]["sha256"]},
             "source ownership baseline drift")
        self.source = checked_file(root, data["source"])
        self.historical = checked_file(root, data["historical_source"])
        self.stub = checked_file(root, data["compile_only"])
        need(self.source != self.historical and self.source.read_bytes() == self.historical.read_bytes(),
             "phase 1 must preserve the reviewed Java source")
        self.types = data["types"]
        need(set(self.types) == {"Le/e/a/CommentSearch268;", "Le/e/a/CommentSearch268$TextOf;"},
             "unexpected source family inventory")
        for descriptor, row in self.types.items():
            smali_rel(descriptor)
            need(set(row) == {"dex", "mode", "parent_sha256", "final_sha256", "declarations",
                              "registration", "overlays"}
                 and row["dex"] == "helper"
                 and row["mode"] == ("inherited-unchanged" if row["parent_sha256"] == row["final_sha256"] else "replace")
                 and row["registration"] == {"jvm": "inherited", "manager": "inherited"}
                 and row["overlays"] == []
                 and all(re.fullmatch("[0-9a-f]{64}", row[k]) for k in ("parent_sha256", "final_sha256")),
                 "invalid source type owner: " + descriptor)
        self.active_plans = self.find_active_plans(contract["source_owner"])
        self.verify_overlay_plans(data["overlay_plans"])
        print("SOURCE OWNERSHIP", self.source.relative_to(root), digest(self.source), flush=True)

    def find_active_plans(self, source_owner):
        # Phase 1 consumes the cumulative 2.7.1 recipes, not every historical
        # revision in the repository. Match every actual plan of this chain.
        version = re.fullmatch(r"(2\.7\.1)-dev\.([1-9][0-9]*)", source_owner)
        need(version is not None, "unreviewed phase 1 source chain")
        result = set()
        for step in range(2, int(version.group(2)) + 1):
            directory = self.root / "porting/revisions" / f"v{version.group(1)}-dev.{step}"
            need(directory.is_dir(), "missing source ancestor")
            for plan in (*directory.glob("*plan.json"), directory / "changes.json"):
                if plan.is_file():
                    result.add(str(plan.relative_to(self.root)))
        return result

    def reject_competing_plan(self, node):
        # Exact type names and owner filenames are ownership declarations.
        # Recursive inspection covers all current plan field shapes, including
        # metadata-only and additions maps, without ignoring future keys.
        filenames = {name for n in self.types for name in
                     (Path(smali_rel(n)).stem + ext for ext in (".java", ".smali", ".patch"))}
        if isinstance(node, dict):
            for key, value in node.items():
                self.reject_competing_plan(key)
                self.reject_competing_plan(value)
        elif isinstance(node, list):
            for item in node:
                self.reject_competing_plan(item)
        elif isinstance(node, str):
            need(node not in self.types and Path(node).name not in filenames,
                 "Smali/Java overlay on source-owned type: " + node)

    def verify_overlay_plans(self, paths):
        need(len(paths) == len(set(paths)) and set(paths) == self.active_plans,
             "overlay plan inventory differs from active chain")
        for rel in paths:
            self.reject_competing_plan(read_json(path_at(self.root, rel)))

    def compile_search(self, compiler, cache, work, *, javac=None, source_view=None):
        # The accumulated historical view is build-local, never a source of this
        # family's compiled code. Reject drift before removing the inert copy.
        if source_view is not None:
            old = source_view / "java/e/e/a/CommentSearch268.java"
            need(old.is_file() and digest(old) == digest(self.historical),
                 "historical source view drift")
            old.unlink()
        compiled, abi = compiler.compile_search(cache, work, javac=javac,
                                                source=self.source, stub=self.stub)
        classes = {f.relative_to(compiled).as_posix() for f in compiled.rglob("*.class")}
        need(classes == {smali_rel(n).removesuffix(".smali") + ".class" for n in self.types},
             "unexpected program class / stub contamination")
        need({f.relative_to(abi).as_posix() for f in abi.rglob("*.class")}
             == {"e/e/a/FeedLocalSearch259.class"}, "unexpected compile-only class")
        return compiled, abi

    def verify_generated(self, decoded, roots):
        files = {f.relative_to(decoded).as_posix() for f in decoded.rglob("*.smali")}
        need(files == {smali_rel(n) for n in self.types}, "generated family drift")
        for owner, row in self.types.items():
            rel = smali_rel(owner)
            original = roots[row["dex"]][0] / rel
            produced = decoded / rel
            need(digest(original) == row["parent_sha256"], "parent definition drift: " + owner)
            need(digest(produced) == row["final_sha256"] and declarations(produced) == row["declarations"],
                 "generated definition/ABI drift: " + owner)

    def verify_donors(self, trees):
        for owner, row in self.types.items():
            rel = smali_rel(owner)
            found = {k for k, t in trees.items() if (t / rel).exists()}
            want = {row["dex"]} if row["mode"] == "replace" else set()
            need(found == want, "duplicate/unauthorized source-owned donor: " + owner)
            if want:
                need(digest(trees[row["dex"]] / rel) == row["final_sha256"],
                     "source-owned donor overwritten: " + owner)

    def verify_final(self, work):
        for owner, row in self.types.items():
            file = work / ("overlay-" + row["dex"]) / "after" / smali_rel(owner)
            need(digest(file) == row["final_sha256"], "final source ownership drift: " + owner)
        print("PASS source-owned definitions", len(self.types), flush=True)


def load(root, recipe, *, inherited=False):
    root = root.resolve()
    recipe = recipe.resolve()
    need(recipe.parent == root / "porting/canonical", "invalid canonical recipe")
    return Ownership(root, path_at(root, str((recipe / "ownership.json").relative_to(root))), inherited=inherited)
