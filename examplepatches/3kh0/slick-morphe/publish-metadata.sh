#!/usr/bin/env bash
# Run only after GitHub has published the bundle.
set -euo pipefail
version="${1:?Missing release version}"
asset="slick-android-$version.mpp"
jq -e --arg v "$version" '.version == $v and (.patches | length > 0)' dist/patches-list.json >/dev/null

gh release view "v$version" --json assets,body,publishedAt,isDraft,isPrerelease |
	jq -e --arg publicKey "$(cat morphe-signing.pub)" \
		--arg sigDigest "sha256:$(sha256sum "dist/$asset.mldsa87" | cut -d' ' -f1)" \
		--arg v "$version" --arg name "$asset" --arg branch "$GITHUB_REF_NAME" \
		--arg digest "sha256:$(sha256sum "dist/$asset" | cut -d' ' -f1)" '
		select(.isDraft == false and .isPrerelease == ($branch == "dev")) |
		select(any(.assets[]; .name == ($name + ".mldsa87") and .digest == $sigDigest)) |
		(.assets[] | select(.name == $name and .digest == $digest)) as $asset |
		{
			created_at: (.publishedAt | sub("Z$"; "")),
			description: .body,
			download_url: $asset.url,
			signature_download_url: "",
			public_key: $publicKey,
			version: $v
		}' >dist/patches-bundle.json

cp dist/patches-{bundle,list}.json .
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git commit -m "chore: release v$version [skip ci]" patches-bundle.json patches-list.json
git push origin "HEAD:refs/heads/$GITHUB_REF_NAME"
