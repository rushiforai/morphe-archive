#!/usr/bin/env -S uv run --script
# /// script
# requires-python = ">=3.12,<3.14"
# ///
"""Generate an SSM patch spec JSON directly from the verified patch_ssm.py reference."""

from __future__ import annotations

import argparse
import ast
import importlib.util
import json
import struct
import sys
import zipfile
from pathlib import Path
from types import ModuleType

sys.dont_write_bytecode = True

CERT_REF_TARGET_ID = "cert_signature"
TARGET_DEX_NAME = "classes.dex"
ADDON_DEX_RESOURCE = "ssm/classes3.dex"
CERT_REF_SHORT_OPCODE_HEX = "1a01"
CERT_REF_LONG_OPCODE_HEX = "1b01"


def load_patch_script(path: Path) -> ModuleType:
    spec = importlib.util.spec_from_file_location("ssm_patch_reference", path)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Unable to load {path}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def detect_hmac_algorithm(patch_script: Path) -> str:
    tree = ast.parse(patch_script.read_text(encoding="utf-8"))
    algorithms: set[str] = set()
    for node in ast.walk(tree):
        if not isinstance(node, ast.FunctionDef) or node.name != "_hmac_chain":
            continue
        for child in ast.walk(node):
            if (
                isinstance(child, ast.Attribute)
                and isinstance(child.value, ast.Name)
                and child.value.id == "hashlib"
                and child.attr in {"sha1", "sha256", "sha512"}
            ):
                algorithms.add(child.attr)
    if len(algorithms) != 1:
        raise RuntimeError(f"Expected one hashlib algorithm in _hmac_chain, found {sorted(algorithms)}")
    return {
        "sha1": "HmacSHA1",
        "sha256": "HmacSHA256",
        "sha512": "HmacSHA512",
    }[next(iter(algorithms))]


def manifest_identity(patch_script: ModuleType, source_apk: Path) -> tuple[str, str]:
    with zipfile.ZipFile(source_apk) as apk:
        data = apk.read("AndroidManifest.xml")

    strings, pool_end = patch_script._read_string_pool(data)
    map_type, map_header, map_size = struct.unpack_from("<HHI", data, pool_end)
    if map_type != patch_script.AXML_RESOURCE_MAP or map_header != 8:
        raise RuntimeError("Invalid AndroidManifest.xml resource map")
    android_ns = patch_script._unique_string_index(strings, patch_script.ANDROID_NS_URI)
    elements_start = pool_end + map_size

    for pos, chunk_type, _header_size, size in patch_script._axml_chunks(data, elements_start):
        if chunk_type != patch_script.AXML_START_ELEMENT:
            continue
        tag, _attr_start, attrs = patch_script._parse_start_element(data[pos : pos + size], strings)
        if tag != "manifest":
            continue
        package_name: str | None = None
        version_name: str | None = None
        for ns_idx, name_idx, raw, _value_size, _res0, data_type, value, _raw_bytes in attrs:
            attr_name = strings[name_idx]
            if ns_idx == patch_script.NO_NAMESPACE and attr_name == "package":
                index = raw if raw != patch_script.NO_NAMESPACE else value
                package_name = strings[index]
            elif (
                ns_idx == android_ns
                and attr_name == "versionName"
            ):
                index = raw if raw != patch_script.NO_NAMESPACE else value
                version_name = strings[index]
        if package_name and version_name:
            return package_name, version_name

    raise RuntimeError("source APK manifest does not declare package/versionName")


def build_spec(
    patch_script: ModuleType,
    patch_script_path: Path,
    source_apk: Path,
    in_place_version_code: int,
) -> dict[str, object]:
    if len(patch_script.TARGETS) != len(patch_script.DEX_PATCHES):
        raise RuntimeError("TARGETS and DEX_PATCHES disagree on target methods")
    missing_patch_targets = set(patch_script.TARGETS) - set(patch_script.DEX_PATCHES)
    if missing_patch_targets:
        raise RuntimeError(f"TARGETS without DEX_PATCHES: {sorted(missing_patch_targets)}")
    if CERT_REF_TARGET_ID not in patch_script.TARGETS:
        raise RuntimeError(f"Missing certificate target {CERT_REF_TARGET_ID}")

    package_name, version_name = manifest_identity(patch_script, source_apk)

    dex_targets: list[dict[str, object]] = []
    for target_id, (class_name, method_name, proto, insns_size, registers_size) in patch_script.TARGETS.items():
        sites = [
            {
                "relativeOffset": relative,
                "originalHex": old_hex,
                "replacementHex": new_hex,
            }
            for relative, old_hex, new_hex in patch_script.DEX_PATCHES[target_id]
        ]
        dex_targets.append(
            {
                "id": target_id,
                "classDescriptor": f"Lcom/sktelecom/ssm/{class_name};",
                "methodName": method_name,
                "prototype": proto,
                "instructionsSize": insns_size,
                "registersSize": registers_size,
                "sites": sites,
            }
        )

    cert_ref_relative, cert_ref_old = patch_script.CERT_REF_SITE
    native_patches: list[dict[str, object]] = []
    for entry, sites in patch_script.NATIVE_PATCHES.items():
        native_patches.append(
            {
                "entry": entry,
                "sites": [
                    {
                        "symbol": symbol,
                        "offset": offset,
                        "originalHex": old_hex,
                        "replacementHex": new_hex,
                    }
                    for symbol, offset, old_hex, new_hex in sites
                ],
            }
        )

    dex_site_count = sum(len(target["sites"]) for target in dex_targets) + 1
    native_site_count = sum(len(library["sites"]) for library in native_patches)

    return {
        "schemaVersion": 1,
        "packageName": package_name,
        "versionName": version_name,
        "db": {
            "entry": patch_script.DB_ENTRY,
            "packerLibrary": patch_script.DB_BLOWFISH_LIBRARY,
            "blowfishOffset": patch_script.DB_BLOWFISH_OFFSET,
            "blowfishLength": patch_script.DB_BLOWFISH_BYTES,
            "blockHeaderSize": patch_script.DB_BLOCK_HEADER,
            "hmacAlgorithm": detect_hmac_algorithm(patch_script_path),
            "maskHex": patch_script.DB_MASK.hex(),
            "keySeedHex": patch_script.DB_KEY_SEED.hex(),
            "hmacMessageHex": patch_script.DB_HMAC_MESSAGE.hex(),
            "innerDexNames": list(patch_script.INNER_DEX_NAMES),
        },
        "dexPatches": {
            "targetDex": TARGET_DEX_NAME,
            "targets": dex_targets,
            "certificateReference": {
                "targetId": CERT_REF_TARGET_ID,
                "relativeOffset": cert_ref_relative,
                "originalHex": cert_ref_old,
                "shortOpcodeHex": CERT_REF_SHORT_OPCODE_HEX,
                "longOpcodeHex": CERT_REF_LONG_OPCODE_HEX,
                "defaultCertificateSha1": patch_script.DEFAULT_SSM_CERT_SHA1,
            },
        },
        "addonDex": {
            "resource": ADDON_DEX_RESOURCE,
            "outputName": patch_script.ADDON_DEX_NAME,
        },
        "nativePatches": native_patches,
        "manifest": {
            "applicationClassName": {
                "from": patch_script.APPLICATION_CLASS_OLD,
                "to": patch_script.APPLICATION_CLASS_NEW,
            },
            "decoyAttribute": {
                "name": patch_script.DECOY_ATTR_NAME,
                "lookupKey": ":" + patch_script.DECOY_ATTR_NAME,
            },
            "removedPermissions": sorted(patch_script.REMOVED_PERMISSIONS),
            "removedServices": sorted(patch_script.REMOVED_SERVICES),
            "scrubStrings": sorted(patch_script.SCRUB_STRINGS),
            "compileSdkVersion": patch_script.MANIFEST_SDK_ATTRIBUTES["compileSdkVersion"],
            "compileSdkVersionCodename": patch_script.COMPILE_SDK_CODENAME_NEW,
            "platformBuildVersionCode": patch_script.MANIFEST_SDK_ATTRIBUTES["platformBuildVersionCode"],
            "platformBuildVersionName": patch_script.MANIFEST_SDK_ATTRIBUTES["platformBuildVersionName"],
            "targetSdkVersion": patch_script.TARGET_SDK_VERSION,
            "inPlaceVersionCode": in_place_version_code,
        },
        "deletedEntries": sorted(patch_script.PACKER_ENTRIES),
        "counts": {
            "dexSites": dex_site_count,
            "nativeSites": native_site_count,
        },
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--patch-script", type=Path, required=True, help="Path to the verified patch_ssm.py")
    parser.add_argument("--source-apk", type=Path, required=True, help="Source APK used to read package/version")
    parser.add_argument("--in-place-version-code", type=int, required=True)
    parser.add_argument("--output", type=Path, required=True, help="Destination JSON spec path")
    args = parser.parse_args()

    patch_script = load_patch_script(args.patch_script.resolve())
    spec = build_spec(
        patch_script,
        args.patch_script.resolve(),
        args.source_apk.resolve(),
        args.in_place_version_code,
    )
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(spec, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(
        f"Wrote {args.output}: {spec['packageName']} {spec['versionName']}, "
        f"{spec['counts']['dexSites']} DEX sites, {spec['counts']['nativeSites']} native sites, "
        f"{len(spec['deletedEntries'])} deleted entries"
    )


if __name__ == "__main__":
    main()
