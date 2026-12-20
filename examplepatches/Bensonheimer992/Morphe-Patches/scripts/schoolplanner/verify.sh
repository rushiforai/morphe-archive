#!/usr/bin/env bash
# Verify the default selection, independent options and the full set on School Planner 9.1.0.
set -euo pipefail
if [[ $# != 3 ]]; then
    echo "Usage: $0 morphe-desktop.jar patches.mpp School-Planner-9.1.0.xapk" >&2
    exit 2
fi

desktop=$1
bundle=$2
xapk=$3
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
unzip -p "$xapk" daldev.android.gradehelper.apk > "$work/base.apk"
echo "0c3b9240d4bd1b753499c42e573988d628fb8cf1ddb8140773949b1073c35abc  $work/base.apk" | sha256sum --check

patch_planner() {
    local output=$1
    shift
    java -jar "$desktop" patch --validate --save-original=OFF -p "$bundle" "$@" -o "$work/$output.apk" "$xapk"
}

patch_planner default
patch_planner startup --exclusive -e "Prevent Play Store redirect"
patch_planner first --exclusive -e "Hide iOS and Mac promotion" -e "Disable Firebase Analytics"
patch_planner second --exclusive -e "Hide rating prompt" -e "Disable automatic crash reports"
patch_planner backup --exclusive -e "Local and WebDAV backups"
patch_planner all -e "Disable Firebase Analytics" -e "Disable automatic crash reports" -e "Local and WebDAV backups"
java -cp "$desktop" "$(dirname "$0")/Verify.java" "$work"
