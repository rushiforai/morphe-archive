#!/usr/bin/env python3
"""Generate Morphe remote metadata for our offline-build release.
Prefer the official template's release workflow if using semantic release.
"""
from pathlib import Path
from zipfile import ZipFile
import re, json, sys, hashlib, copy
from datetime import datetime, timezone
ROOT=Path(__file__).resolve().parents[1]
if len(sys.argv)!=3: raise SystemExit("Usage: release_metadata.py OWNER/REPO path/to/StressFreeX-v1.0.2.mpp")
repo=sys.argv[1]
if not re.fullmatch(r'[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+', repo): raise SystemExit("Supply the real GitHub OWNER/REPO")
artifact=Path(sys.argv[2])
with ZipFile(artifact) as z:
    assert z.testzip() is None
    manifest=dict(line.split(': ',1) for line in z.read('META-INF/MANIFEST.MF').decode().splitlines() if ': ' in line)
    assert manifest['Name']=='Stress Free X'
version=manifest['Version']
if artifact.name!=f'StressFreeX-v{version}.mpp': raise SystemExit("Unexpected release asset filename")
p=ROOT/'patches-list.json'
data=json.loads(p.read_text())
assert data['version']==version
meta={
    "created_at":datetime.now(timezone.utc).replace(tzinfo=None).isoformat(timespec='seconds'),
    "description":manifest['Description'],
    "download_url":f'https://github.com/{repo}/releases/download/v{version}/{artifact.name}',
    "signature_download_url":"",
    "version":version
}
(ROOT/'patches-bundle.json').write_text(json.dumps(meta,indent=2)+'\n')
print("Created patches-bundle.json. Verify the exact release URL and remote import.")
print("SHA256:",hashlib.sha256(artifact.read_bytes()).hexdigest())
