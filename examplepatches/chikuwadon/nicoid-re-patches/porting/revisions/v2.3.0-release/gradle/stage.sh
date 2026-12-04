#!/usr/bin/env bash
set -euo pipefail
source_dir=$(realpath "$1"); out=$(realpath -m "$2"); work=$(realpath "$3")
tmp=$(mktemp -d); trap 'rm -rf -- "$tmp"' EXIT
version="${4:?patch version required}"
if [[ "$version" == 2.4.0 || "$version" == 2.3.2 || "$version" == 2.3.3-dev.11 || "$version" == 2.3.3-dev.12 || "$version" == 2.3.3-dev.13 || "$version" == 2.3.3-dev.14 || "$version" == 2.3.3-dev.15 || "$version" == 2.3.3-dev.16 || "$version" == 2.3.3-dev.17 || "$version" == 2.3.3-dev.18 || "$version" == 2.3.3-dev.19 || "$version" == 2.3.3-dev.20 || "$version" == 2.3.3-dev.21 || ( "$version" == 2.3.3-dev.22 || "$version" == 2.3.3-dev.23 || "$version" == 2.3.3-dev.24 || "$version" == 2.3.3-dev.25 || "$version" == 2.3.3-dev.26 || "$version" == 2.3.3-dev.27 || "$version" == 2.3.3-dev.28 || "$version" == 2.3.3-dev.29 || "$version" == 2.3.3-dev.30 || "$version" == 2.3.3-dev.31 || "$version" == 2.3.3-dev.32 || "$version" == 2.3.3-dev.33 || "$version" == 2.3.3-dev.34 || "$version" == 2.3.3-dev.35 || "$version" == 2.3.3-dev.36 || "$version" == 2.3.3-dev.37 || "$version" == 2.3.3-dev.38 || "$version" == 2.3.3-dev.39 || "$version" == 2.3.3-dev.40 || "$version" == 2.3.3-dev.41 || "$version" == 2.3.3-dev.42 || "$version" == 2.3.3-dev.43 || "$version" == 2.3.3-dev.44 || "$version" == 2.3.3-dev.45 || "$version" == 2.3.3-dev.46 || "$version" == 2.3.3-dev.47 || "$version" == 2.3.3-dev.48 || "$version" == 2.3.3-dev.49 || "$version" == 2.3.3-dev.50 || "$version" == 2.3.3-dev.51 || "$version" == 2.3.3-dev.52 || "$version" == 2.3.3-dev.53 || "$version" == 2.4.0-rc.1 ) ]]; then
  repo=$(realpath "$source_dir/../../..")
  if [[ "$version" == 2.4.0 ]]; then
    bundle="$repo/patches/build/libs/patches-2.4.0.mpp"
    python3 "$repo/.github/scripts/verify-release-mpp.py" check 2.4.0 "$bundle"
  elif [[ "$version" == 2.3.2 ]]; then
    bundle="$repo/patches/build/libs/patches-2.3.2.mpp"
    python3 "$repo/.github/scripts/verify-release-mpp.py" check 2.3.2 "$bundle"
  else
    bash "$repo/porting/revisions/v2.3.3-dev.11/build_candidate.sh" "$tmp/candidate" "$work" "$version"
    bundle="$tmp/candidate/delivery/nicoid-re-v$version.mpp"
  fi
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
