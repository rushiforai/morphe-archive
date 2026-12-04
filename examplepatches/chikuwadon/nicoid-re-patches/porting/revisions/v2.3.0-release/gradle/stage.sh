#!/usr/bin/env bash
set -euo pipefail
source_dir=$(realpath "$1"); out=$(realpath -m "$2"); work=$(realpath "$3")
tmp=$(mktemp -d); trap 'rm -rf -- "$tmp"' EXIT
version="${4:?patch version required}"
if [[ "$version" == 2.3.2 ]]; then
  repo=$(realpath "$source_dir/../../..")
  bundle="$repo/patches/build/libs/patches-2.3.2.mpp"
  # The separate version-only promotion must have frozen this MPP already.
  # Never construct the obsolete cumulative payload for this version.
  python3 "$repo/.github/scripts/verify-release-mpp.py" check 2.3.2 "$bundle"
  python3 - "$bundle" "$tmp/payload" <<'PY'
import stat, sys
from pathlib import Path, PurePosixPath
from zipfile import ZipFile
dest=Path(sys.argv[2]);dest.mkdir()
with ZipFile(sys.argv[1]) as z:
    assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
    for info in z.infolist():
        name=info.filename
        if not (name.startswith(("nicoid/","META-INF/nicoid-cast/")) or name=="META-INF/java-lame-3.98.4-LGPL-3.0.txt"):
            continue
        p=PurePosixPath(name)
        assert not p.is_absolute() and ".." not in p.parts and "\\" not in name and not stat.S_ISLNK(info.external_attr>>16)
        if not info.is_dir():
            target=dest.joinpath(*p.parts);target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(z.read(info))
    assert (dest/"nicoid/helpers.mpe").is_file() and (dest/"nicoid/cast-sdk.zip").is_file()
PY
else
  python3 "$source_dir/tools/stage.py" "$work/smali" "$tmp/payload" "$version"
fi
mkdir -p "$(dirname "$out")"; if [[ -d "$out" ]]; then rm -rf -- "$out"; fi
mv "$tmp/payload" "$out"
