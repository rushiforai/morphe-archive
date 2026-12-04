#!/usr/bin/env python3
"""Inventory supplied APKs without executing them or publishing their contents.

Requires androguard. Certificate extraction is not cryptographic APK verification;
the separate apksig result must be attached before claiming a verified signature.
"""
import argparse
import collections
import hashlib
import json
from pathlib import Path
import struct
import zipfile

from loguru import logger
logger.disable("androguard")
from androguard.core.apk import APK
from androguard.core.axml import AXMLPrinter

ANDROID = "{http://schemas.android.com/apk/res/android}"


def sha(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def attrs(element):
    return {key.removeprefix(ANDROID): value for key, value in element.attrib.items()}


def elf_identity(data, path):
    if len(data) < 20 or data[:4] != b"\x7fELF":
        return {"elf_valid_header": False}
    byte_order = "<" if data[5] == 1 else ">"
    machine = struct.unpack_from(byte_order + "H", data, 18)[0]
    abi = path.split("/")[1]
    expected = {"arm64-v8a": (2, 183), "armeabi-v7a": (1, 40), "armeabi": (1, 40),
                "x86": (1, 3), "x86_64": (2, 62), "mips": (1, 8), "mips64": (2, 8)}.get(abi)
    return {"elf_valid_header": True, "elf_class_bits": {1: 32, 2: 64}.get(data[4]),
            "elf_machine": machine, "elf_matches_abi_directory": (data[4], machine) == expected if expected else None}


def network_security(apk, application_attributes):
    reference = application_attributes.get("networkSecurityConfig")
    result = {"resource_reference": reference, "manifest_uses_cleartext_traffic": application_attributes.get("usesCleartextTraffic"), "decoded": []}
    if not reference:
        return result
    try:
        resources = apk.get_android_resources()
        for config, name in resources.get_resolved_res_configs(int(reference.removeprefix("@"), 16)):
            data = apk.get_file(name)
            def tree(node):
                return {"tag": node.tag, "attributes": dict(node.attrib), "text": node.text.strip() if node.text else None,
                        "children": [tree(child) for child in node]}
            result["decoded"].append({"file": name, "sha256": hashlib.sha256(data).hexdigest(), "xml": tree(AXMLPrinter(data).get_xml_obj())})
    except Exception as error:
        result["decode_error"] = str(error)
    return result


def inspect(path):
    apk = APK(str(path))
    manifest = apk.get_android_manifest_xml()
    if manifest is None:
        raise ValueError(f"No decodable manifest: {path.name}")
    app = manifest.find("application")
    components, metadata = [], []
    if app is not None:
        for node in app:
            if node.tag in {"activity", "activity-alias", "service", "receiver", "provider"}:
                data = attrs(node)
                data["kind"] = node.tag
                data["intent_actions"] = sorted(set(node.xpath("./intent-filter/action/@android:name", namespaces={"android": ANDROID[1:-1]})))
                components.append(data)
            elif node.tag == "meta-data":
                value = node.get(ANDROID + "value")
                resource = node.get(ANDROID + "resource")
                item = {"name": node.get(ANDROID + "name"), "resource": resource}
                if value in {"true", "false"}:
                    item["boolean_value"] = value == "true"
                elif value is not None:
                    item["value_kind"] = "resource_reference" if value.startswith("@") else "string_or_number"
                    item["value_sha256"] = hashlib.sha256(value.encode()).hexdigest()
                metadata.append(item)
    certs = []
    for certificate in apk.get_certificates():
        certs.append(hashlib.sha256(certificate.dump()).hexdigest())
    dex, native, asset_markers = [], [], []
    with zipfile.ZipFile(path) as archive:
        crc_error = archive.testzip()
        for item in archive.infolist():
            if item.filename.startswith("classes") and item.filename.endswith(".dex") and "/" not in item.filename:
                data = archive.read(item)
                dex.append({"name": item.filename, "size_bytes": len(data), "sha256": hashlib.sha256(data).hexdigest(),
                            "header_file_size": struct.unpack_from("<I", data, 32)[0], "magic": data[:8].decode("ascii", errors="replace")})
            elif item.filename.startswith("lib/") and item.filename.endswith(".so"):
                data = archive.read(item)
                native.append({"name": item.filename, "size_bytes": item.file_size, "sha256": hashlib.sha256(data).hexdigest(),
                               "compression_method": item.compress_type, **elf_identity(data, item.filename)})
            elif item.filename.startswith("assets/") and any(token in item.filename.lower() for token in ["flutter", "react", "hermes", "appcenter", "appmetrica", "sentry", "security", "protect"]):
                asset_markers.append(item.filename)
    return {
        "file": path.name, "size_bytes": path.stat().st_size, "sha256": sha(path),
        "package": apk.get_package(), "version_name": apk.get_androidversion_name(), "version_code": apk.get_androidversion_code(),
        "min_sdk": apk.get_min_sdk_version(), "target_sdk": apk.get_target_sdk_version(),
        "split": manifest.get("split"), "manifest_attributes": attrs(manifest),
        "application_attributes": attrs(app) if app is not None else {},
        "network_security_configuration": network_security(apk, attrs(app)) if app is not None else None,
        "uses_split": [attrs(node) for node in manifest.findall("uses-split")],
        "uses_features": [attrs(node) for node in manifest.findall("uses-feature")],
        "permissions": sorted(apk.get_permissions()), "defined_permissions": [attrs(node) for node in manifest.findall("permission")],
        "components": components, "metadata": metadata,
        "native_abis": sorted({lib["name"].split("/")[1] for lib in native}), "native_libraries": native,
        "dex": dex, "dex_count": len(dex), "native_count": len(native), "asset_markers": asset_markers,
        "certificate_sha256": sorted(set(certs)),
        "signature_schemes_present": {"v1": apk.is_signed_v1(), "v2": apk.is_signed_v2(), "v3": apk.is_signed_v3(), "v31": apk.is_signed_v31()},
        "signature_verified": None, "signature_note": "Certificates extracted; cryptographic APK signature verification is a separate required step.",
        "zip_crc_valid": crc_error is None, "zip_crc_error": crc_error,
        "execution_performed": False,
    }


def summarize(rows):
    groups = collections.defaultdict(list)
    for row in rows:
        groups[(row["package"], row["version_code"])].append(row)
    result = []
    for (package, code), members in sorted(groups.items()):
        base = [item for item in members if not item["split"]]
        splits = [item for item in members if item["split"]]
        versions = sorted({item["version_name"] for item in members if item["version_name"]})
        version = versions[0] if len(versions) == 1 else None
        issues = []
        if len(versions) > 1:
            issues.append("version_name_mismatch")
        if not base:
            issues.append("base_apk_missing")
        if len(base) > 1:
            issues.append("multiple_base_apks")
        cert_sets = {tuple(item["certificate_sha256"]) for item in members}
        if len(cert_sets) > 1:
            issues.append("split_certificate_mismatch")
        if len({item["sha256"] for item in members}) != len(members):
            issues.append("duplicate_file_bytes")
        present = {item["split"] for item in splits}
        for item in members:
            for requirement in item["uses_split"]:
                if requirement.get("name") not in present:
                    issues.append("required_split_missing:" + str(requirement.get("name")))
        result.append({"package": package, "version_name": version, "version_code": code,
                       "files": [item["file"] for item in members], "base_files": [item["file"] for item in base],
                       "splits": sorted(present), "native_abis": sorted({abi for item in members for abi in item["native_abis"]}),
                       "issues": sorted(set(issues)),
                       "completeness_note": "No missing declared dependency detected" if not issues else "Input set needs the listed issues resolved; do not treat as installable"})
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--inputs", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--resume", action="store_true", help="Reuse an existing row only when the file SHA-256 still matches")
    args = parser.parse_args()
    args.output.parent.mkdir(parents=True, exist_ok=True)
    previous = {row["file"]: row for row in json.loads(args.output.read_text()).get("apks", [])} if args.resume and args.output.exists() else {}
    rows = []
    for path in sorted(args.inputs.glob("*.apk")):
        candidate = previous.get(path.name)
        row = candidate if candidate is not None and candidate["sha256"] == sha(path) else inspect(path)
        rows.append(row)
        result = {"schema_version": 1, "date": "2026-12-02", "stage": "static_inventory", "apks": rows, "applications": summarize(rows)}
        args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n")
        print(json.dumps({key: row[key] for key in ["file", "package", "version_name", "version_code", "split", "native_abis", "dex_count", "signature_schemes_present"]}), flush=True)


if __name__ == "__main__":
    main()
