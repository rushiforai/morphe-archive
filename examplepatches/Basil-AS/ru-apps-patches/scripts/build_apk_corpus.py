#!/usr/bin/env python3
"""Build explicit private APK profiles and retain reproducible static evidence.

No upload is performed. Requires Java 21, androguard 4.1.4 and a verified Morphe
Desktop 2.6.0 JAR. Input paths and the signing key stay outside the repository.
Static checks never set runtime, account, payment or VPN-network tests to passed.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import struct
import subprocess
import sys
import zipfile
import zlib

from loguru import logger
logger.disable('androguard')
from androguard.core.apk import APK

ROOT = Path(__file__).resolve().parents[1]
MORPHE_SHA256 = '273abfc788ea82aaab682827c9c7d79de9366d7b9dff5d57b2bcaf94c574b8b4'
ANDROID = '{http://schemas.android.com/apk/res/android}'
FIREBASE_DELIVERY_KEYS = ('firebase_data_collection_default_enabled', 'firebase_messaging_auto_init_enabled')
# Bind receipts to the code loaded by this process, even if a later edit lands
# on disk while a long corpus build is still running.
MODULE_VALIDATOR_SHA256 = hashlib.sha256(Path(__file__).read_bytes()).hexdigest()


def sha(path):
    with Path(path).open('rb') as source:
        return hashlib.file_digest(source, 'sha256').hexdigest()


def write_json(path, value):
    temporary = path.with_suffix(path.suffix + '.tmp')
    temporary.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n')
    temporary.replace(path)


def command(args, log, timeout=600):
    with log.open('w') as stream:
        result = subprocess.run([str(x) for x in args], stdout=stream, stderr=subprocess.STDOUT,
                                timeout=timeout, cwd=ROOT)
    if result.returncode:
        raise RuntimeError(f'{Path(str(args[0])).name} exit {result.returncode}; see {log.name}')
    return log.read_text()


def json_lines(text):
    # Java VM warnings may share stdout/stderr with the helper's JSON record.
    lines = (line.lstrip('\ufeff \t') for line in text.splitlines())
    return [json.loads(line) for line in lines if line.startswith('{')]


def manifest(path):
    apk = APK(str(path))
    xml = apk.get_android_manifest_xml()
    if xml is None:
        raise ValueError('Missing manifest')
    application = xml.find('application')
    components = {}
    for node in application:
        if node.tag in {'activity', 'activity-alias', 'service', 'receiver', 'provider'}:
            base_key = node.tag + ':' + str(node.get(ANDROID + 'name'))
            key, occurrence = base_key, 1
            # VTB's signed original declares TaxDeductionActivity twice. Retain
            # every occurrence for comparison rather than silently collapsing
            # duplicates or rejecting an unchanged vendor manifest.
            while key in components:
                occurrence += 1
                key = f'{base_key}#occurrence{occurrence}'
            components[key] = dict(node.attrib)
    return {'package': apk.get_package(), 'version_name': apk.get_androidversion_name(),
            'version_code': apk.get_androidversion_code(), 'min_sdk': apk.get_min_sdk_version(),
            'target_sdk': apk.get_target_sdk_version(), 'split': xml.get('split'),
            'application': dict(application.attrib), 'components': components,
            'firebase_delivery_metadata': {key: [dict(node.attrib) for node in application.findall('meta-data')
                                                if node.get(ANDROID + 'name') == key]
                                           for key in FIREBASE_DELIVERY_KEYS},
            'split_metadata_resource_ids': [node.get(ANDROID + 'resource') for node in application.findall('meta-data')
                                            if node.get(ANDROID + 'name') == 'com.android.vending.splits'
                                            and node.get(ANDROID + 'resource')],
            'permissions': sorted(apk.get_permissions()),
            'declared_permissions': sorted((dict(node.attrib) for node in xml.findall('permission')),
                                           key=lambda item: json.dumps(item, sort_keys=True))}


def zip_evidence(path, *, require_dex=True):
    native, resources, dex, art_profiles = {}, {}, [], {}
    with zipfile.ZipFile(path) as archive:
        names = archive.namelist()
        if len(names) != len(set(names)):
            raise ValueError('Duplicate ZIP entry names')
        damaged = archive.testzip()
        if damaged:
            raise ValueError('ZIP CRC mismatch: ' + damaged)
        for item in archive.infolist():
            name = item.filename
            if re.fullmatch(r'classes\d*\.dex', name):
                data = archive.read(item)
                if data[:4] != b'dex\n' or data[7:8] != b'\0':
                    raise ValueError('Unsupported DEX header: ' + name)
                if struct.unpack_from('<I', data, 32)[0] != len(data):
                    raise ValueError('DEX file-size mismatch: ' + name)
                if hashlib.sha1(data[32:]).digest() != data[12:32]:
                    raise ValueError('DEX SHA-1 mismatch: ' + name)
                if zlib.adler32(data[12:]) & 0xffffffff != struct.unpack_from('<I', data, 8)[0]:
                    raise ValueError('DEX checksum mismatch: ' + name)
                dex.append({'file': name, 'size_bytes': len(data), 'sha256': hashlib.sha256(data).hexdigest()})
            elif name.startswith('lib/') and name.endswith('.so'):
                native[name] = hashlib.sha256(archive.read(item)).hexdigest()
            elif name.startswith(('res/', 'assets/')) and not name.endswith('/'):
                if name.startswith('assets/dexopt/') or name == 'assets/art-profile/baseline.prof':
                    # Morphe 2.6.0 adds this exact profile when extending DEX. It
                    # was observed in the real Mir Pay pipeline probe; record it
                    # separately rather than treating it as missing app content.
                    art_profiles[name] = hashlib.sha256(archive.read(item)).hexdigest()
                    continue
                resources[name] = hashlib.sha256(archive.read(item)).hexdigest()
    if require_dex and not dex:
        raise ValueError('Base APK has no DEX')
    return {'native': native, 'resources': resources, 'dex': dex,
            'art_profiles': art_profiles, 'zip_crc_valid': True}


def compare_manifest(before, after, patches=()):
    for key in ('package', 'version_name', 'version_code', 'min_sdk', 'target_sdk', 'split', 'application'):
        if before[key] != after[key]:
            raise ValueError(f'Unexpected manifest change: {key}')
    if before['components'].keys() != after['components'].keys():
        raise ValueError('Unexpected component addition/removal')
    changed = []
    for name, old in before['components'].items():
        new = after['components'][name]
        if old == new:
            continue
        permitted = dict(old)
        permitted[ANDROID + 'enabled'] = 'false'
        permitted[ANDROID + 'exported'] = 'false'
        if ('Disable AppsFlyer' not in patches
                or not name.split(':', 1)[1].startswith('com.appsflyer.') or new != permitted):
            raise ValueError('Unexpected component mutation: ' + name)
        changed.append(name)
    added = set(after['permissions']) - set(before['permissions'])
    removed = set(before['permissions']) - set(after['permissions'])
    if added or removed - {'com.appsflyer.referrer.INSTALL_PROVIDER'}:
        raise ValueError('Unexpected permission mutation')
    declarations = before['declared_permissions']
    credential_removed = 'Fix Yandex credential permission conflict' in patches
    if credential_removed:
        credential = [p for p in declarations if p.get(ANDROID + 'name') == 'com.yandex.permission.READ_CREDENTIALS']
        if (not (before['package'].startswith('ru.yandex.') or before['package'] == 'com.yandex.bank') or len(credential) != 1
                or int(credential[0].get(ANDROID + 'protectionLevel', '-1'), 0) != 2):
            raise ValueError('Unexpected credential permission declaration shape')
        declarations = [p for p in declarations if p is not credential[0]]
    if declarations != after['declared_permissions']:
        raise ValueError('Unexpected declared permission mutation')
    if before['firebase_delivery_metadata'] != after['firebase_delivery_metadata']:
        raise ValueError('Firebase global/FCM delivery metadata changed, including absent/resource forms')
    return {'application_attributes_preserved': True, 'components_preserved': True,
            'disabled_appsflyer_components': changed, 'removed_permissions': sorted(removed),
            'credential_permission_declaration_removed': credential_removed,
            'firebase_delivery_metadata_preserved': True,
            'other_permission_declarations_preserved': True}


def validate_resource_merge(evidence, base_meta, merged_meta):
    """Only a removed, manifest-bound splits0 resource may disappear in a merge."""
    if evidence['source_conflicts'] or evidence['changed'] or evidence['added']:
        raise ValueError('Merge changed, added, or conflicted resolved resource values')
    references = {int(value[1:], 16) for value in base_meta['split_metadata_resource_ids'] if value.startswith('@')}
    for missing in evidence['missing']:
        resource_id = int(missing['key'].split('|', 1)[0], 16)
        if (missing['entry']['name'] != 'splits0' or resource_id not in references
                or merged_meta['split_metadata_resource_ids']):
            raise ValueError('Merge removed a non-splits0 resource configuration: ' + missing['key'])
    return {'original_configuration_count': evidence['original_configuration_count'],
            'merged_configuration_count': evidence['patched_configuration_count'],
            'source_conflicts': 0, 'changed': 0, 'added': 0,
            'removed_manifest_bound_splits0_configurations': len(evidence['missing'])}


def validate_merge_payload(original, merged, resource_evidence):
    """Allow only the payload of the already-validated removed split index."""
    if original['native'] != merged['native']:
        raise ValueError('Merge changed or omitted original native payload')
    allowed_removed = {
        item['entry']['value'][2]
        for item in resource_evidence['missing']
        if item['entry']['name'] == 'splits0'
        and item['entry']['value'] == ['scalar', 3, 'res/xml/splits0.xml']
    }
    before, after = original['resources'], merged['resources']
    removed = before.keys() - after.keys()
    if (removed - allowed_removed or after.keys() - before.keys()
            or any(before[name] != after[name] for name in before.keys() & after.keys())):
        raise ValueError('Merge changed or omitted original resource/asset payload')
    return sorted(removed)


def build_one(spec, args, classes, bundle_sha):
    identifier = spec['id']
    folder = args.output / identifier
    folder.mkdir(parents=True, exist_ok=True)
    report_path = folder / 'validation.json'
    patches = spec['selected_patches']
    sources = [Path(p['path']).resolve() for p in spec['inputs']]
    inputs = [{'file': source.name, 'sha256': sha(source), 'size_bytes': source.stat().st_size,
               'split': row['split']} for source, row in zip(sources, spec['inputs'])]
    for actual, expected in zip(inputs, spec['inputs']):
        if actual['sha256'] != expected['sha256'] or actual['size_bytes'] != expected['size_bytes']:
            raise ValueError('Original input changed: ' + actual['file'])
    if args.resume and report_path.exists():
        existing = json.loads(report_path.read_text())
        output = folder / existing.get('output', {}).get('file', '__missing__')
        if (existing.get('status') == 'static_pass' and existing.get('bundle_sha256') == bundle_sha
                and existing.get('inputs') == inputs and existing.get('selected_patches') == patches
                and existing.get('validator_sha256') == MODULE_VALIDATOR_SHA256
                and existing.get('signer_sha256') == args.expected_signer and output.is_file()
                and sha(output) == existing['output']['sha256']):
            print('REUSE', identifier, flush=True)
            return existing
    report = {'schema_version': 1, 'id': identifier, 'package': spec['package'],
              'version_name': spec['version_name'], 'version_code': spec['version_code'],
              'bundle_sha256': bundle_sha, 'source_commit': args.source_commit,
              'validator_sha256': MODULE_VALIDATOR_SHA256,
              'morphe_sha256': MORPHE_SHA256, 'inputs': inputs, 'selected_patches': patches,
              'forced_version': False, 'runtime_tested': False, 'account_tested': False,
              'payment_tested': False, 'vpn_network_tested': False, 'status': 'in_progress'}
    write_json(report_path, report)
    cp = os.pathsep.join((str(classes), str(args.morphe)))
    def inspect(*values, log):
        return command(['java', '-Xmx2g', '-cp', cp, 'ApkInspection', *values], folder / log)
    try:
        verified = json_lines(inspect('verify', *sources, log='original-signatures.jsonl'))
        if len(verified) != len(sources) or not all(v['verified'] for v in verified):
            raise ValueError('Original signature verification failed')
        signer_sets = {tuple(v['certificates']) for v in verified}
        if len(signer_sets) != 1:
            raise ValueError('Original split signers differ')
        report['original_signatures'] = verified
        for signature, row in zip(verified, spec['inputs']):
            if sorted(signature['certificates']) != sorted(row['certificate_sha256']):
                raise ValueError('Original certificate differs from pinned input inventory')
        for source, row in zip(sources, spec['inputs']):
            meta = manifest(source)
            for key in ('package', 'version_code'):
                if str(meta[key]) != str(spec[key]):
                    raise ValueError('Original identity mismatch: ' + key)
            if (row['split'] is None or meta['version_name'] is not None) and meta['version_name'] != spec['version_name']:
                raise ValueError('Original identity mismatch: version_name')
            if meta['split'] != row['split']:
                raise ValueError('Original split name mismatch')
        if sum(row['split'] is None for row in spec['inputs']) != 1:
            raise ValueError('Exactly one base APK is required')
        input_apk = next(source for source, row in zip(sources, spec['inputs']) if row['split'] is None)
        base_meta = manifest(input_apk)
        if len(sources) > 1:
            split_dir = folder / 'split-inputs'
            split_dir.mkdir(exist_ok=True)
            for old in split_dir.iterdir():
                if old.is_symlink(): old.unlink()
                else: raise ValueError('Unexpected non-symlink in private split directory')
            for source in sources:
                (split_dir / source.name).symlink_to(source)
            input_apk = folder / 'merged-input.apk'
            inspect('merge', split_dir, input_apk, 'false', log='merge.log')
        report['patch_input_sha256'] = sha(input_apk)
        before_meta, before_zip = manifest(input_apk), zip_evidence(input_apk)
        if len(sources) > 1:
            # Compare the merge with original parts, not only patched-vs-merged.
            # Otherwise a merger that silently drops a native/asset entry would
            # be accepted as the baseline of every subsequent check.
            original_payload = {'native': {}, 'resources': {}}
            for source in sources:
                part = zip_evidence(source, require_dex=False)
                for category in original_payload:
                    for name, digest in part[category].items():
                        previous = original_payload[category].setdefault(name, digest)
                        if previous != digest:
                            raise ValueError('Conflicting split payload entry: ' + name)
            resource_report = folder / 'merge-resource-values.json'
            command([sys.executable, ROOT / 'scripts/compare_apk_resources.py',
                     '--original', *sources, '--patched', input_apk, '--output', resource_report],
                    folder / 'merge-resource-values.log', timeout=600)
            resource_evidence = json.loads(resource_report.read_text())
            report['merge_resource_values'] = validate_resource_merge(resource_evidence, base_meta, before_meta)
            report['merge_resource_values']['private_report_sha256'] = sha(resource_report)
            removed_split_indexes = validate_merge_payload(original_payload, before_zip, resource_evidence)
            report['merge_original_payload_preserved'] = True
            report['merge_removed_manifest_bound_split_indexes'] = removed_split_indexes
        if before_meta['split'] is not None:
            raise ValueError('Standalone output still has a split identity')
        unsigned = folder / 'patched-unsigned.apk'
        cli_report = folder / 'patch-result.json'
        work = folder / 'patch-work'
        patch_args = ['java', '-Xmx4g', '-jar', args.morphe, 'patch', '--exclusive', '--unsigned',
                      '--validate', '--save-original', 'OFF', '-p', args.bundle, '-o', unsigned,
                      '-r', cli_report, '-t', work]
        # Preserve every architecture present in the pinned input, including
        # legacy armeabi/mips entries. Morphe's implicit supported-ABI list would
        # otherwise discard those original files (observed in MegaFon 4.71.0).
        original_abis = sorted({name.split('/')[1] for name in before_zip['native']})
        if original_abis:
            patch_args += ['--striplibs=' + ','.join(original_abis)]
        for patch in patches: patch_args += ['-e', patch]
        patch_args.append(input_apk)
        log = command(patch_args, folder / 'patch.log', timeout=900)
        outcome = json.loads(cli_report.read_text(encoding='utf-8-sig'))
        if (not outcome['success'] or outcome['failedPatches']
                or set(outcome['appliedPatches']) != set(patches) or 'ERROR:' in log):
            raise ValueError('Patch selection failed or compatibility validator reported ERROR')
        report['patch_result'] = outcome
        version_file = re.sub(r'[^A-Za-z0-9._-]+', '_', spec['version_name'])
        output = folder / f"{spec['package']}-{version_file}-beta3.apk"
        signed = json_lines(inspect('sign', unsigned, output, args.keystore, args.password_file, log='output-signature.jsonl'))
        if len(signed) != 1 or not signed[0]['verified'] or signed[0]['certificates'] != [args.expected_signer]:
            raise ValueError('Output signer differs from expected private beta certificate')
        report['signature'] = signed[0]
        report['signer_sha256'] = args.expected_signer
        after_meta, after_zip = manifest(output), zip_evidence(output)
        report['manifest_validation'] = compare_manifest(before_meta, after_meta, patches)
        if before_zip['native'] != after_zip['native']:
            raise ValueError('Native libraries changed unexpectedly')
        if before_zip['resources'] != after_zip['resources']:
            raise ValueError('Non-DEX resource or asset bytes changed unexpectedly')
        method_summary = command(['java', '-Xmx3g', '-cp', cp, 'ApkMethodDiff', input_apk, output,
                                  folder / 'method-diff.jsonl'], folder / 'method-summary.json', timeout=600)
        summaries = json_lines(method_summary)
        if len(summaries) != 1:
            raise ValueError('Expected exactly one DEX method comparison summary')
        method_diff = summaries[0]
        if method_diff['removed']:
            raise ValueError('Original DEX methods were removed')
        report['dex_method_changes'] = method_diff
        report['structure'] = {'zip_crc_valid': True, 'dex_headers_valid': True,
                               'native_libraries_preserved': len(after_zip['native']),
                               'native_abis': sorted({name.split('/')[1] for name in after_zip['native']}),
                               'resource_asset_entries_preserved': len(after_zip['resources']),
                               'art_profiles_before': before_zip['art_profiles'],
                               'art_profiles_after': after_zip['art_profiles'],
                               'dex': after_zip['dex']}
        report['output'] = {'file': output.name, 'size_bytes': output.stat().st_size, 'sha256': sha(output)}
        report['status'] = 'static_pass'
        # Retain exact inputs/results and evidence, but discard reproducible intermediates.
        if work.exists(): shutil.rmtree(work)
        unsigned.unlink(missing_ok=True)
    except Exception as error:
        report['status'] = 'failed'
        report['error'] = str(error)
    write_json(report_path, report)
    print(report['status'].upper(), identifier, report.get('error', ''), flush=True)
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for option in ('inputs', 'bundle', 'morphe', 'keystore', 'password-file', 'output'):
        parser.add_argument('--' + option, type=Path, required=True)
    parser.add_argument('--expected-bundle-sha', required=True)
    parser.add_argument('--expected-signer', required=True)
    parser.add_argument('--source-commit', required=True)
    parser.add_argument('--only', action='append', help='Exact set ID; may be supplied more than once')
    parser.add_argument('--resume', action='store_true')
    args = parser.parse_args()
    for name in ('inputs', 'bundle', 'morphe', 'keystore', 'password_file', 'output'):
        setattr(args, name, getattr(args, name).resolve())
    if sha(args.morphe) != MORPHE_SHA256 or sha(args.bundle) != args.expected_bundle_sha:
        raise SystemExit('Tool or bundle digest mismatch')
    args.output.mkdir(mode=0o700, parents=True, exist_ok=True)
    classes = args.output / 'classes'; classes.mkdir(exist_ok=True)
    command(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', '-cp', args.morphe,
             '-d', classes, ROOT / 'scripts/java/ApkInspection.java', ROOT / 'scripts/java/ApkMethodDiff.java'],
            args.output / 'compile-helpers.log')
    specs = json.loads(args.inputs.read_text())['sets']
    if args.only:
        unknown = set(args.only) - {s['id'] for s in specs}
        if unknown: raise SystemExit('Unknown set IDs: ' + ', '.join(sorted(unknown)))
        specs = [s for s in specs if s['id'] in args.only]
    results = []
    for spec in specs:
        print('BUILD', spec['id'], flush=True)
        try:
            results.append(build_one(spec, args, classes, args.expected_bundle_sha))
        except Exception as error:
            results.append({'id': spec['id'], 'status': 'failed', 'error': str(error), 'runtime_tested': False})
            print('FAILED', spec['id'], str(error), flush=True)
        write_json(args.output / 'corpus-validation.json', {'schema_version': 1, 'source_commit': args.source_commit,
                   'bundle_sha256': args.expected_bundle_sha, 'applications': results})
    if any(item['status'] != 'static_pass' for item in results): sys.exit(1)


if __name__ == '__main__':
    main()
