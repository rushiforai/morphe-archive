#!/usr/bin/env python3
"""Read-only full ZIP payload audit of build_apk_corpus input sets and outputs.

Uses Python's standard library. Reads and hashes every non-directory ZIP entry
except root AndroidManifest.xml/resources.arsc/classes*.dex and exact JAR
signature filenames. Other META-INF entries, SDK data, properties and proto
files are included. No APK, build receipt, source input or signing key is edited.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import re
import sys
import zipfile


ART_PROFILES = {
    'assets/art-profile/baseline.prof': b'pro\0',
    'assets/dexopt/baseline.prof': b'pro\0',
    'assets/dexopt/baseline.profm': b'prm\0',
}
SPLIT_INDEX = 'res/xml/splits0.xml'
MORPHE_SHA256 = '273abfc788ea82aaab682827c9c7d79de9366d7b9dff5d57b2bcaf94c574b8b4'
EMPTY_PROFILE_WARNING = 'WARN: Leaving out the baseline profile, which has nothing left for the patched DEX files'
AUDITOR_SHA256 = hashlib.sha256(Path(__file__).read_bytes()).hexdigest()


def sha(path):
    with Path(path).open('rb') as source:
        return hashlib.file_digest(source, 'sha256').hexdigest()


def exclusion(name):
    if name == 'AndroidManifest.xml':
        return 'binary_manifest_outside_payload_audit'
    if name == 'resources.arsc':
        return 'resource_table_outside_payload_audit'
    if re.fullmatch(r'classes\d*\.dex', name):
        return 'root_dex_outside_payload_audit'
    if name == 'META-INF/MANIFEST.MF' or re.fullmatch(r'META-INF/[^/]+\.(?:SF|RSA|DSA|EC)', name):
        return 'exact_jar_signature_entry'
    return None


def scan(path):
    entries, excluded = {}, {}
    with zipfile.ZipFile(path) as archive:
        infos = archive.infolist()
        if len(infos) != len({item.filename for item in infos}):
            raise ValueError('Duplicate ZIP entry names in ' + path.name)
        for item in infos:
            name = item.filename
            if item.is_dir():
                continue
            reason = exclusion(name)
            if reason:
                excluded[name] = reason
                continue
            digest = hashlib.sha256()
            size = 0
            header = b''
            with archive.open(item) as source:
                while chunk := source.read(1024 * 1024):
                    if not header:
                        header = chunk[:8]
                    digest.update(chunk)
                    size += len(chunk)
            if size != item.file_size:
                raise ValueError('ZIP entry size mismatch: ' + name)
            entries[name] = {'sha256': digest.hexdigest(), 'size_bytes': size}
            if name in ART_PROFILES:
                entries[name]['profile_header_hex'] = header.hex()
    return entries, excluded


def payload_index_sha256(entries):
    digest = hashlib.sha256()
    for name in sorted(entries):
        row = [name, entries[name]['size_bytes'], entries[name]['sha256']]
        digest.update((json.dumps(row, ensure_ascii=False, separators=(',', ':')) + '\n').encode())
    return digest.hexdigest()


def previously_checked(name):
    return name.startswith(('res/', 'assets/')) or (name.startswith('lib/') and name.endswith('.so'))


def verified_split_index_removal(folder, receipt, input_hashes):
    """Require the prior manifest-bound ARSC proof, not just a filename match."""
    summary = receipt.get('merge_resource_values', {})
    if SPLIT_INDEX not in receipt.get('merge_removed_manifest_bound_split_indexes', []):
        return False
    path = folder / 'merge-resource-values.json'
    if not path.is_file() or sha(path) != summary.get('private_report_sha256'):
        return False
    evidence = json.loads(path.read_text())
    if {x['sha256'] for x in evidence['original_inputs']} != input_hashes:
        return False
    if evidence['patched_input']['sha256'] != receipt.get('patch_input_sha256'):
        return False
    if evidence['source_conflicts'] or evidence['changed'] or evidence['added']:
        return False
    missing = evidence['missing']
    return bool(missing) and len(missing) == summary.get('removed_manifest_bound_splits0_configurations') and all(
        x['entry']['name'] == 'splits0' and x['entry']['value'] == ['scalar', 3, SPLIT_INDEX]
        for x in missing
    )


def audit_one(spec, build_root):
    identifier = spec['id']
    if not re.fullmatch(r'[A-Za-z0-9._-]+', identifier):
        raise ValueError('Invalid input set identifier')
    folder = build_root / identifier
    receipt_path = folder / 'validation.json'
    if not receipt_path.is_file():
        return {'id': identifier, 'status': 'not_ready', 'reason': 'No build receipt'}
    receipt = json.loads(receipt_path.read_text())
    if receipt.get('status') != 'static_pass':
        return {'id': identifier, 'status': 'not_ready', 'build_status': receipt.get('status')}
    output_name = receipt['output']['file']
    if Path(output_name).name != output_name:
        raise ValueError('Output filename is not a basename')
    output = folder / output_name
    if sha(output) != receipt['output']['sha256']:
        raise ValueError('Output SHA differs from build receipt')

    original, input_rows, exclusions, conflicts = {}, [], {}, []
    for row in spec['inputs']:
        path = Path(row['path'])
        digest = sha(path)
        if digest != row['sha256'] or path.stat().st_size != row['size_bytes']:
            raise ValueError('Original input identity changed: ' + path.name)
        input_rows.append({'file': path.name, 'sha256': digest, 'size_bytes': path.stat().st_size})
        entries, excluded = scan(path)
        exclusions[path.name] = excluded
        for name, value in entries.items():
            previous = original.setdefault(name, value)
            if previous != value:
                conflicts.append({'path': name, 'first': previous, 'other': value, 'input': path.name})

    patched, excluded = scan(output)
    exclusions[output.name] = excluded
    common = original.keys() & patched.keys()
    unchanged = {name: original[name] for name in common if original[name] == patched[name]}
    missing = original.keys() - patched.keys()
    added = patched.keys() - original.keys()
    changed = {name for name in common if original[name] != patched[name]}
    split_proof = verified_split_index_removal(folder, receipt, {x['sha256'] for x in input_rows})
    patch_log = folder / 'patch.log'
    empty_profile_observed = (receipt.get('morphe_sha256') == MORPHE_SHA256 and patch_log.is_file()
                              and EMPTY_PROFILE_WARNING in patch_log.read_text().splitlines())
    known, unexpected = [], {'missing': [], 'added': [], 'changed': []}
    for kind, names in (('missing', missing), ('added', added), ('changed', changed)):
        for name in sorted(names):
            change = {'path': name, 'kind': kind, 'before': original.get(name), 'after': patched.get(name)}
            if name == SPLIT_INDEX and kind == 'missing' and len(input_rows) > 1 and split_proof:
                known.append({**change, 'reason': 'Removed split index with manifest-bound ARSC proof',
                              'arsc_report_sha256': receipt['merge_resource_values']['private_report_sha256']})
            elif name in ART_PROFILES and kind != 'missing' and all(
                value is None or bytes.fromhex(value.get('profile_header_hex', '')).startswith(ART_PROFILES[name])
                for value in (original.get(name), patched.get(name))
            ):
                known.append({**change, 'reason': 'Exact ART optimization profile path and validated profile magic'})
            elif (kind == 'missing' and name in {'assets/dexopt/baseline.prof', 'assets/dexopt/baseline.profm'}
                  and empty_profile_observed
                  and bytes.fromhex(original[name].get('profile_header_hex', '')).startswith(ART_PROFILES[name])):
                known.append({**change, 'reason': 'Morphe explicitly omitted an empty post-patch ART optimization profile',
                              'tool_warning': EMPTY_PROFILE_WARNING, 'patch_log_sha256': sha(patch_log)})
            else:
                unexpected[kind].append(change)

    old_extra = {n: v for n, v in original.items() if not previously_checked(n)}
    new_extra = {n: v for n, v in patched.items() if not previously_checked(n)}
    return {
        'id': identifier, 'package': spec['package'], 'version_name': spec['version_name'],
        'version_code': spec['version_code'], 'inputs': input_rows,
        'output': {'file': output.name, 'sha256': receipt['output']['sha256'], 'size_bytes': output.stat().st_size},
        'source_commit': receipt.get('source_commit'), 'bundle_sha256': receipt.get('bundle_sha256'),
        'build_receipt_sha256': sha(receipt_path), 'build_validator_sha256': receipt.get('validator_sha256'),
        'source_payload_entries': len(original), 'output_payload_entries': len(patched),
        'byte_identical_entries': len(unchanged), 'source_conflicts': conflicts,
        'source_payload_index_sha256': payload_index_sha256(original),
        'output_payload_index_sha256': payload_index_sha256(patched),
        'preserved_payload_index_sha256': payload_index_sha256(unchanged),
        'previously_unchecked_sdk_payload': {
            'source_entries': len(old_extra), 'output_entries': len(new_extra),
            'byte_identical_entries': sum(n in new_extra and v == new_extra[n] for n, v in old_extra.items()),
            'source_index_sha256': payload_index_sha256(old_extra),
            'output_index_sha256': payload_index_sha256(new_extra), 'all_preserved': old_extra == new_extra,
        },
        'known_changes': known, 'unexpected_changes': unexpected, 'excluded_entries': exclusions,
        'status': 'pass' if not conflicts and not any(unexpected.values()) else 'failed',
        'runtime_tested_by_this_audit': False,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--inputs', type=Path, required=True)
    parser.add_argument('--build-root', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--only', action='append')
    args = parser.parse_args()
    specs = json.loads(args.inputs.read_text())['sets']
    if args.only:
        unknown = set(args.only) - {s['id'] for s in specs}
        if unknown:
            parser.error('Unknown set IDs: ' + ', '.join(sorted(unknown)))
        specs = [s for s in specs if s['id'] in args.only]
    results = []
    for spec in specs:
        try:
            row = audit_one(spec, args.build_root)
        except Exception as error:
            row = {'id': spec['id'], 'status': 'error', 'error': str(error)}
        results.append(row)
        print(row['status'].upper(), row['id'], row.get('error', ''), flush=True)
    report = {
        'schema_version': 1, 'auditor_sha256': AUDITOR_SHA256,
        'scope': 'Every non-directory ZIP payload entry except exact exclusions; streaming SHA-256 comparison of source union to signed output',
        'payload_index_encoding': 'Sorted path order; UTF-8 compact JSON [path,size_bytes,sha256] plus newline per entry',
        'status': 'pass' if all(r['status'] == 'pass' for r in results) else 'incomplete_or_failed',
        'counts': {s: sum(r['status'] == s for r in results) for s in ('pass', 'failed', 'not_ready', 'error')},
        'applications': results,
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    print(json.dumps(report['counts']))
    if report['status'] != 'pass':
        sys.exit(1)


if __name__ == '__main__':
    main()
