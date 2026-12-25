#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../../extensions/i18n"
dest=$1
mkdir -p "$dest"
cmp <(cut -d '|' -f 1 common.psv) <(cut -d '|' -f 1 drive.psv) || { echo 'Language lists differ' >&2; exit 1; }
make_labels() {
  LC_ALL=C awk -v className="$1" -v keys="$2" -f ../../scripts/lib/labels.awk "$3.psv" > "$dest/$1.java"
}
make_labels DriveText 'browse,stock,read,missing,recent,root,shared,stars,search,more,attach,loading,error,empty,hold' drive
make_labels AccountText 'access,missing,disabled,update,install,info,later' common
make_labels PairText 'unknown,old,patch' common
make_labels HapticText vibration,hideIcon,hideFeed,amoled,amoledShort,apps,appsInfo,original,absent common
cmp <(cut -d '|' -f 1 common.psv) <(cut -d '|' -f 1 video.psv) || { echo 'Video language list differs' >&2; exit 1; }
make_labels VideoText all,style,celebration,fun,creator,narrative video
