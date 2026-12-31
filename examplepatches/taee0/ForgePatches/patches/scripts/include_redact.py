#!/usr/bin/env python3
"""Add unchanged, tested Redact patch classes and assets to the ForgePatches jar."""
import os
import sys
import tempfile
import zipfile

jar, bundle = sys.argv[1:]
index = 'META-INF/morphe/patch-classes'
with zipfile.ZipFile(jar) as base, zipfile.ZipFile(bundle) as redact:
    patch_classes = [line for line in redact.read(index).decode().splitlines()
                     if line and not line.startswith(('version=', 'max-class-file-version='))]
    combined_index = base.read(index).decode().rstrip() + '\n' + '\n'.join(patch_classes) + '\n'
    fd, temp_path = tempfile.mkstemp(dir=os.path.dirname(jar), suffix='.tmp')
    os.close(fd)
    try:
        with zipfile.ZipFile(temp_path, 'w', compression=zipfile.ZIP_DEFLATED) as out:
            seen = set(base.namelist())
            for item in base.infolist():
                out.writestr(item, combined_index.encode() if item.filename == index else base.read(item.filename))
            for item in redact.infolist():
                name = item.filename
                include = (name.startswith('dev/redact/local/patches/') and name.endswith('.class')) or name.startswith('redact-assets/') or name == 'extensions/redact-helpers.mpe'
                if include:
                    if name in seen:
                        raise RuntimeError(f'Duplicate entry: {name}')
                    out.writestr(item, redact.read(name))
        os.replace(temp_path, jar)
    finally:
        if os.path.exists(temp_path):
            os.unlink(temp_path)
