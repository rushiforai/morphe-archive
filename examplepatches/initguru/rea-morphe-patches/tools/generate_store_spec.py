#!/usr/bin/env -S uv run --script
# /// script
# requires-python = ">=3.12,<3.14"
# ///
"""Generate a Store patch spec JSON directly from the verified patch_store.py reference."""

from __future__ import annotations

import argparse
import importlib.util
import json
import re
import sys
import zipfile
from pathlib import Path
from types import ModuleType

sys.dont_write_bytecode = True

STORE_PACKAGE_NAME = "com.skhy.store"
STORE_VERSION_NAME = "1.26.0"
TARGET_DEX_NAME = "classes.dex"
ENTRY_CERT_PREFIX_HEX = "281000000003010014000000"
SECURITY_CHECKER_PATTERN_LABELS = {
    0: "JNI_OnLoad_security_call",
    2: "security_check_body",
}


def load_patch_script(path: Path) -> ModuleType:
    spec = importlib.util.spec_from_file_location("store_patch_reference", path)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Unable to load {path}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def sanitize_identifier(value: str) -> str:
    cleaned = re.sub(r"[^0-9A-Za-z_]+", "_", value).strip("_")
    return cleaned or "x"


def build_target_id(method: object, used: set[str]) -> str:
    class_descriptor = method.class_desc
    simple_class = (
        class_descriptor[1:-1]
        if class_descriptor.startswith("L") and class_descriptor.endswith(";")
        else class_descriptor
    )
    base = (
        f"{sanitize_identifier(simple_class)}_"
        f"{sanitize_identifier(method.name)}_{method.insns_size}"
    )
    candidate = base
    suffix = 2
    while candidate in used:
        candidate = f"{base}_{suffix}"
        suffix += 1
    used.add(candidate)
    return candidate


def build_dex_targets(patch_script: ModuleType, dex_data: bytes) -> list[dict[str, object]]:
    patch_script.require(
        len(patch_script.FIX) == len(patch_script.RULES),
        "FIX and RULES disagree on site count",
    )
    dex = patch_script.DexFile(dex_data)
    preserved = patch_script.select(dex, "database-key-preserved", patch_script.PRESERVED)
    patch_script.require(
        preserved.signature == "La5/b;->b(Landroid/content/Context;)Ljava/lang/String;",
        "unexpected preserved database key method",
    )
    reference_plan = patch_script.plan(dex_data)
    patch_script.require(len(reference_plan) == len(patch_script.FIX), "unexpected plan length")

    targets_by_method: dict[tuple[object, ...], dict[str, object]] = {}
    target_order: list[tuple[object, ...]] = []
    used_ids: set[str] = set()

    for index, ((_, old_hex, reference_new), rule) in enumerate(
        zip(patch_script.FIX, patch_script.RULES)
    ):
        class_descriptor, proto, insns_size, registers_size, *_ = rule
        method = patch_script.select(dex, f"patch-{index}", rule)
        patch_script.require(method.class_desc == class_descriptor, f"patch-{index}: class mismatch")
        patch_script.require(method.proto == proto, f"patch-{index}: proto mismatch")
        patch_script.require(method.insns_size == insns_size, f"patch-{index}: insns size mismatch")
        patch_script.require(
            method.registers_size == registers_size,
            f"patch-{index}: registers size mismatch",
        )

        pattern = old_hex + "14016202127f" if index == 1 else old_hex
        offset = patch_script.find_unique_insn_offset(
            dex, method, f"patch-{index}", pattern=pattern
        )
        plan_offset, plan_old, plan_new = reference_plan[index]
        patch_script.require(offset == plan_offset, f"patch-{index}: offset disagrees with plan")
        patch_script.require(old_hex == plan_old, f"patch-{index}: original bytes disagree with plan")
        patch_script.require(
            not (preserved.insns_off <= offset < preserved.insns_off + 2 * preserved.insns_size),
            f"patch-{index}: overlaps preserved method",
        )

        relative_offset = offset - method.insns_off
        old_size = len(bytes.fromhex(old_hex))
        patch_script.require(
            0 <= relative_offset < 2 * method.insns_size,
            f"patch-{index}: relative offset out of method bounds",
        )
        patch_script.require(
            relative_offset + old_size <= 2 * method.insns_size,
            f"patch-{index}: patch range exceeds method instructions",
        )

        replacement = (
            patch_script.build_entry_new() if index == 15 else patch_script.FIX[index][2]
        )
        patch_script.require(
            replacement == plan_new,
            f"patch-{index}: replacement disagrees with plan",
        )
        patch_script.require(
            len(old_hex) == len(replacement),
            f"patch-{index}: unequal patch widths",
        )

        site: dict[str, object] = {
            "relativeOffset": relative_offset,
            "originalHex": old_hex,
            "replacementHex": replacement,
        }
        if index == 15:
            cert_hex = patch_script.DEFAULT_STORE_CERT_SHA1.lower()
            patch_script.require(
                replacement.startswith(ENTRY_CERT_PREFIX_HEX + cert_hex),
                "entry replacement does not embed the default certificate digest at the expected position",
            )
            site["certificateSha1ByteOffset"] = len(ENTRY_CERT_PREFIX_HEX) // 2

        method_key = (
            method.class_desc,
            method.name,
            method.proto,
            method.insns_size,
            method.registers_size,
        )
        if method_key not in targets_by_method:
            target_order.append(method_key)
            targets_by_method[method_key] = {
                "id": build_target_id(method, used_ids),
                "classDescriptor": method.class_desc,
                "methodName": method.name,
                "prototype": method.proto,
                "instructionsSize": method.insns_size,
                "registersSize": method.registers_size,
                "sites": [],
            }
        sites = targets_by_method[method_key]["sites"]
        assert isinstance(sites, list)
        sites.append(site)

    return [targets_by_method[key] for key in target_order]


def native_labels(entry: str, specs: list[tuple[str, str, str, str]]) -> list[str]:
    labels: list[str] = []
    for index, (kind, key, _, _) in enumerate(specs):
        if kind == "symbol":
            labels.append(key)
        elif entry.endswith("libzwfeyyadt.so"):
            labels.append(f"zwfeyyadt_site_{index}")
        elif index in SECURITY_CHECKER_PATTERN_LABELS:
            labels.append(SECURITY_CHECKER_PATTERN_LABELS[index])
        else:
            raise RuntimeError(f"Missing label for {entry} site {index}")
    return labels


def build_native_patches(
    patch_script: ModuleType, apk: zipfile.ZipFile
) -> list[dict[str, object]]:
    libraries: list[dict[str, object]] = []
    for entry, raw_plan in patch_script.native_plans().items():
        original = apk.read(entry)
        if entry.endswith("libzwfeyyadt.so"):
            specs = patch_script.ZW_SPECS
        else:
            specs = patch_script.NATIVE_SPECS[entry.split("/")[1]]
        labels = native_labels(entry, specs)
        resolved = patch_script.resolve_native_patches(entry, original)
        patch_script.require(
            len(resolved) == len(specs) == len(raw_plan) == len(labels),
            f"{entry}: native site count mismatch",
        )

        sites: list[dict[str, object]] = []
        for index, (resolved_site, spec, plan_site) in enumerate(
            zip(resolved, specs, raw_plan)
        ):
            offset, old_hex, new_hex = resolved_site
            _, _, spec_old, spec_new = spec
            plan_offset, plan_old, plan_new = plan_site
            patch_script.require(
                offset == plan_offset and old_hex == plan_old and new_hex == plan_new,
                f"{entry}: resolved site {index} disagrees with native plan",
            )
            patch_script.require(
                old_hex == spec_old and new_hex == spec_new,
                f"{entry}: resolved site {index} disagrees with spec entry",
            )
            old_bytes = bytes.fromhex(old_hex)
            patch_script.require(
                len(old_hex) == len(new_hex)
                and original[offset : offset + len(old_bytes)] == old_bytes,
                f"{entry}: site {index} precondition failed",
            )
            sites.append(
                {
                    "symbol": labels[index],
                    "offset": offset,
                    "originalHex": old_hex,
                    "replacementHex": new_hex,
                }
            )
        libraries.append({"entry": entry, "sites": sites})
    return libraries


def build_spec(patch_script: ModuleType, source_apk: Path) -> dict[str, object]:
    with zipfile.ZipFile(source_apk) as apk:
        dex_data = apk.read(TARGET_DEX_NAME)
        dex_targets = build_dex_targets(patch_script, dex_data)
        native_patches = build_native_patches(patch_script, apk)

    dex_site_count = sum(len(target["sites"]) for target in dex_targets)
    native_site_count = sum(len(library["sites"]) for library in native_patches)
    patch_script.require(
        dex_site_count == len(patch_script.FIX) == 16,
        f"expected 16 DEX sites, found {dex_site_count}",
    )
    patch_script.require(
        native_site_count
        == sum(len(plan) for plan in patch_script.native_plans().values())
        == 24,
        f"expected 24 native sites, found {native_site_count}",
    )

    return {
        "schemaVersion": 1,
        "packageName": STORE_PACKAGE_NAME,
        "versionName": STORE_VERSION_NAME,
        "targetDex": TARGET_DEX_NAME,
        "defaultCertificateSha1": patch_script.DEFAULT_STORE_CERT_SHA1.lower(),
        "dexTargets": dex_targets,
        "nativePatches": native_patches,
        "counts": {
            "dexSites": dex_site_count,
            "nativeSites": native_site_count,
        },
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--patch-script", type=Path, required=True, help="Path to the verified patch_store.py")
    parser.add_argument("--source-apk", type=Path, required=True, help="Stock Store APK")
    parser.add_argument("--output", type=Path, required=True, help="Destination JSON spec path")
    args = parser.parse_args()

    patch_script = load_patch_script(args.patch_script.resolve())
    spec = build_spec(patch_script, args.source_apk.resolve())
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(spec, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(
        f"Wrote {args.output}: {spec['packageName']} {spec['versionName']}, "
        f"{spec['counts']['dexSites']} DEX sites, "
        f"{spec['counts']['nativeSites']} native sites, "
        f"{len(spec['dexTargets'])} DEX targets, "
        f"{len(spec['nativePatches'])} native libraries"
    )


if __name__ == "__main__":
    main()
