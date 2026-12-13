#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
fixtures="${1:-fixtures}"
bundle="${2:-dist/slick-android-0.0.0-dev.mpp}"
tmp=$(mktemp -d)
trap 'rm -r "$tmp"' EXIT

# Require a fixture for every advertised target, including after a Slack update.
diff -u <(jq -r '.patches[].compatiblePackages[].targets[].version' dist/patches-list.json | sort -u) \
	<(awk '{print $2}' scripts/slack.sha256 | cut -d- -f1 | sort -u)

while read -r digest file; do
	echo "Testing $file"
	gzip -dc "$fixtures/$file.gz" >"$tmp/base.apk"
	sha256sum -c - <<<"$digest  $tmp/base.apk"
	java -Xmx4g -jar work/morphe.jar patch --unsigned -p "$bundle" \
		-o "$tmp/$file" -r "$tmp/$file.json" "$tmp/base.apk" </dev/null
	jq -e --arg version "${file%%-*}" '
		.success and .packageName == "com.Slack" and .packageVersion == $version
		and .appliedPatches == ["Slick Android"] and .failedPatches == []
		and all(.stepResults[]; .success)
	' "$tmp/$file.json"
	unzip -tq "$tmp/$file"
done <scripts/slack.sha256
