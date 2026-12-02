"""Augment the dated APK/host inventory with the verified Cast resolution."""
from argparse import ArgumentParser
from hashlib import file_digest
import json
from pathlib import Path
from urllib.parse import quote
from zipfile import ZipFile

parser = ArgumentParser(description=__doc__)
for option in ('prior_sbom', 'apk', 'runtime', 'output'):
    parser.add_argument(option, type=Path)
args = parser.parse_args()
doc = json.loads(args.prior_sbom.read_text())
doc['version'] += 1
doc['metadata']['component']['version'] = '2.3.0'
doc['metadata']['properties'] = [
    {'name': 'nicoid:audited_apk_sha256', 'value': file_digest(args.apk.open('rb'), 'sha256').hexdigest()},
    {'name': 'nicoid:inventory_scope', 'value': 'Prior app and host observations plus Cast runtime resolution and direct APK marker checks. Transitives denote build inputs, not per-class reachability.'},
]
components = doc['components']
removed = {item['bom-ref'] for item in components if item.get('group') == 'com.google.android.gms'}
components[:] = [item for item in components if item.get('bom-ref') not in removed]
refs = {item['bom-ref']: item for item in components}
app_ref = 'nicoid-re@2.3.0'
doc['metadata']['component']['bom-ref'] = app_ref
source_files = {tuple(line.split('\t')) for line in (args.runtime / 'coordinates.tsv').read_text().splitlines()}
sdk_refs = []
with ZipFile(args.apk) as archive:
    root = set(archive.namelist())
    for coordinate, path in sorted(source_files):
        group, name, version = coordinate.split(':')
        package = f'pkg:maven/{quote(group)}/{quote(name)}@{quote(version)}'
        ref = package + '#cast-runtime'
        sdk_refs.append(ref)
        evidence = 'Gradle releaseRuntimeClasspath export'
        if f'{name}.properties' in root and group == 'com.google.android.gms':
            contents = archive.read(f'{name}.properties').decode()
            assert f'version={version}' in contents.splitlines()
            evidence += '; APK root marker matched'
        with (args.runtime / path).open('rb') as stream:
            digest = file_digest(stream, 'sha256').hexdigest()
        components.append({'bom-ref': ref, 'type': 'library', 'group': group, 'name': name,
                           'version': version, 'purl': package, 'hashes': [{'alg': 'SHA-256', 'content': digest}],
                           'properties': [{'name': 'nicoid:origin', 'value': evidence}]})
for entry in doc.get('dependencies', []):
    entry['dependsOn'] = [ref for ref in entry.get('dependsOn', []) if ref not in removed]
doc['dependencies'] = [entry for entry in doc.get('dependencies', []) if entry['ref'] not in removed]
doc['dependencies'].append({'ref': app_ref, 'dependsOn': sorted(sdk_refs)})
args.output.write_text(json.dumps(doc, ensure_ascii=False, indent=2) + '\n')
