"""Insert the vetted SDK DEX and resources into a rebuilt nicoid patch payload."""
from argparse import ArgumentParser
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

from pack_linkage_apk import LAYOUT, PROPERTY, relocate_toolbar


def write(archive, name, data):
    item = ZipInfo(name, (2026, 11, 27, 0, 0, 0))
    item.compress_type = ZIP_DEFLATED
    item.external_attr = 0o100644 << 16
    archive.writestr(item, data, compresslevel=9)


def stage(payload, sdk_dex, base_res, donor, manifest):
    destination = payload / 'nicoid'
    with ZipFile(destination / 'cast-sdk.zip', 'x') as archive:
        for name in ('entrypoints.dex', 'sdk-1.dex', 'sdk-2.dex', 'sdk-3.dex'):
            write(archive, name, (sdk_dex / name).read_bytes())
    resources = destination / 'resources.zip'
    temp = resources.with_suffix('.zip.tmp')
    with ZipFile(resources) as old, ZipFile(base_res) as merged, ZipFile(donor) as official:
        replacements = {
            'AndroidManifest.xml': manifest.read_bytes(),
            'resources.arsc': merged.read('resources.arsc'),
            LAYOUT: relocate_toolbar(merged.read(LAYOUT)),
        }
        if not replacements.keys() <= set(old.namelist()):
            raise ValueError('Resource input is missing the audited Cast files')
        for name in official.namelist():
            if PROPERTY.fullmatch(name):
                replacements[name] = official.read(name)
        with ZipFile(temp, 'x') as overlay:
            for name in old.namelist():
                write(overlay, name, replacements.pop(name) if name in replacements else old.read(name))
            for name, value in sorted(replacements.items()):
                write(overlay, name, value)
    temp.replace(resources)


if __name__ == '__main__':
    parser = ArgumentParser(description=__doc__)
    for option in ('payload', 'sdk_dex', 'base_res', 'donor', 'manifest'):
        parser.add_argument(option, type=Path)
    args = parser.parse_args()
    stage(args.payload, args.sdk_dex, args.base_res, args.donor, args.manifest)
