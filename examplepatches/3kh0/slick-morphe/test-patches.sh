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
		-o "$tmp/patched.apk" -r "$tmp/patched.json" "$tmp/base.apk" </dev/null
	jq -e --arg version "${file%%-*}" '
		.success and .packageName == "com.Slack" and .packageVersion == $version
		and .appliedPatches == ["Slick Android"] and .failedPatches == []
		and all(.stepResults[]; .success)
	' "$tmp/patched.json"
	unzip -tq "$tmp/patched.apk"
done <scripts/slack.sha256

# Exercise selection rules once, using the last clean fixture and its patched output.
expect_selection_error() {
	if java -Xmx4g -jar work/morphe.jar patch --unsigned -p "$bundle" -o "$tmp/conflict.apk" "$@" >"$tmp/conflict.log" 2>&1; then
		echo "Unexpected patch success: $*" >&2
		exit 1
	fi
	grep -E 'Slick cannot be applied twice|Slick Android already includes' "$tmp/conflict.log" || {
		cat "$tmp/conflict.log" >&2
		exit 1
	}
}

cp "$bundle" "$tmp/second.mpp"
expect_selection_error -p "$tmp/second.mpp" "$tmp/base.apk"
expect_selection_error -e 'Silent typing' "$tmp/base.apk"
expect_selection_error "$tmp/patched.apk"
java -Xmx4g -jar work/morphe.jar patch --unsigned --exclusive -p "$bundle" \
	-e 'Silent typing' -e 'Nicknames' -o "$tmp/custom.apk" -r "$tmp/custom.json" "$tmp/base.apk"
jq -e '.success and (.appliedPatches | sort) == ["Nicknames", "Silent typing"]' "$tmp/custom.json"
