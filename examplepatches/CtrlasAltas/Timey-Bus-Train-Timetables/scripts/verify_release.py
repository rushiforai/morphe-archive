"""Verify the explicitly approved, device-tested artifact against its catalog and source."""
import argparse, hashlib, json, re, zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def source_sha():
    paths=sorted([ROOT/'gradle.properties',* (ROOT/'patches/src/main/kotlin/app/aevryn/timey').glob('*.kt'),*(ROOT/'runtime').glob('*.kt'),*(ROOT/'map-assets').glob('*')])
    h=hashlib.sha256()
    for path in paths:
        if path.is_file():
            h.update(path.relative_to(ROOT).as_posix().encode());h.update(b'\0');h.update(bytes.fromhex(sha(path)))
    return h.hexdigest()
def read_json(path):return json.loads(Path(path).read_text(encoding="utf-8"))
def main():
    parser=argparse.ArgumentParser()
    parser.add_argument('--candidate-catalog',type=Path,required=True)
    parser.add_argument('--approved-catalog',type=Path,required=True)
    args=parser.parse_args()
    version=re.search(r'^version\s*=\s*(\d+\.\d+\.\d+)\s*$',(ROOT/'gradle.properties').read_text(),re.M).group(1)
    approved=read_json(ROOT/'release/approved.json')
    assert approved['version']==version
    asset=ROOT/'release'/f'patches-{version}.mpp'
    assert approved['file']==asset.name and approved['sha256']==sha(asset)
    assert approved['source_sha256']==source_sha(),'Source changed after approval. Rebuild and device-test before approving a new release.'
    with zipfile.ZipFile(asset) as z:
        assert z.testzip() is None
        assert f'Version: {version}\r\n' in z.read('META-INF/MANIFEST.MF').decode()
        for f in (ROOT/'map-assets').iterdir():
            if f.is_file():assert z.read('map-assets/'+f.name)==f.read_bytes()
        assert 'aevryn-map.mpe' in z.namelist()
    catalog=read_json(ROOT/'patches-list.json')
    assert read_json(args.approved_catalog)==catalog,'Approved MPP catalog differs'
    assert read_json(args.candidate_catalog)==catalog,'Source-built candidate catalog differs'
    assert catalog['version']==version
    assert {p['name'] for p in catalog['patches']}=={'OpenFreeMap','Remove ads'}
    assert all(p['default'] for p in catalog['patches'])
    metadata=read_json(ROOT/'patches-bundle.json')
    assert metadata['version']==version
    assert metadata['download_url']==f'https://github.com/CtrlasAltas/Timey-Bus-Train-Timetables/releases/download/v{version}/{asset.name}'
    assert (ROOT/'release/SHA256SUMS').read_text().strip()==f'{sha(asset)}  {asset.name}'
    print(f'PASS: exact approved {asset.name}, source digest, catalog, bundle metadata and SHA256SUMS')
if __name__=='__main__':main()
