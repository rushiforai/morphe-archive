# Signing and publishing Vogelkop releases

Use this for the Morphe patch source (Track A). The installed Opera APK uses a separate signing process. A release starts with the existing Ed25519 identity, even in a fresh session.

## Start here after a session reset

For verification only, skip recovery. Use a clean checkout of the release tag, the four downloaded uploads in a fresh directory, and the verification block below. For a new release, follow the full sequence.

1. Read the owner's private recovery repository README. Find it among the owner's private repositories by searching for Vogelkop and recovery. It contains the restore instructions and the offline signing example. Use only authorized access. Keep all recovery files, credentials and private repository paths out of this public project.
2. Check GitHub Releases, including drafts, existing tags and uploaded assets. If the target version already exists, verify that release before resuming. Never move a published tag or overwrite a signed asset. A promotion changes only the release label.
3. Anchor trust to the [v1.6.1 public key](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/v1.6.1/morphe-signing.pub) at commit `f3f175d57fe9d44e84dfcb90f4e3951274bbab23`. Match the candidate's `morphe-signing.pub`, the `public_key` in `patches-bundle.json`, and the public key derived from the encrypted PEM to this same identity.

| Check | Expected value |
| --- | --- |
| Base64 of the raw Ed25519 public key | `e2W/fxtk6DY6cMFuu/UVLreaphn2BImP8ZKsXw8+n9g=` |
| SHA-256 of the 32 decoded bytes | `6c63ee6eaaa21ec22dea01f07c248aaecad41e1a74258825f5ebd98d1ffd02ff` |

**Stop on missing access, failed recovery, a different key or an invalid signature.** Keep the previous stable release live. Record the blocker without secrets. Do not generate a replacement, change the pin to fit a build, or use an older key. Rotation requires a separate owner decision.

## Build in a clean checkout

Use Bash with JDK 21, Android SDK platform 36, Build Tools 37.0.0 and Python 3. Provide GitHub Packages read access via the build environment if needed. The signing key stays off the build host. Keep Actions off unless the owner changes that instruction.

Set `VER` to the approved numeric version without a leading `v`. Use a clean checkout of the reviewed revision. Update `version` in `gradle.properties` and prepare the release notes. Keep the working directory outside any backup mirror that could capture secrets.

```bash
set -euo pipefail
: "${VER:?Set VER to the approved version}"
[[ "$VER" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
repo=maniesh-NR/Vogelkop-MorphePatches
tag="v$VER"
name="patches-$VER"
python3 -m unittest discover -s tools -p 'test_*.py'
java tools/DomRemovalJvmTest.java
bash tools/build_downloads.sh --check
./gradlew --no-daemon clean :patches:generatePatchesList
./gradlew --no-daemon buildAndroid
ls -l "patches/build/libs/$name"{,-sources,-javadoc}.mpp
```

Review the generated catalog diff. Run relevant APK and Manager regressions, including the [Beta checks](v1.6.1-testing.md) when applicable. Record exact inputs, results and untested device cases. If another Gradle task runs, repeat `buildAndroid` last. A later JAR task can silently remove `classes.dex` and the signature.

## Sign once, then freeze the bytes

Transfer the three exact outputs to a trusted local workstation. Compare SHA-256 hashes before and after transfer. Follow the private README to sign the installable `patches-<version>.mpp` offline and stage the two companion archives. If already signed, validate the existing signature and leave the bytes alone. Reject unrecognized comments and wrong keys.

The v1.6.1 sources and Javadoc archives are unsigned companions. The Javadoc archive contains only a manifest. Use SHA-256 for the companions. The main bundle embeds its MorpheSig1 signature in its ZIP comment. Never unzip and repack it. The [repository verifier](../scripts/verify_morphe_sig.py) checks the signed digest. It can fall back to the embedded key when a key file is missing, so always check the pin explicitly first.

In the reviewed checkout, set `OUT` to the absolute path of the isolated staging directory. It should contain only the three final bundles. Keep private material elsewhere.

```bash
: "${OUT:?Set OUT to the public staging directory}"
(cd "$OUT" && sha256sum "$name-javadoc.mpp" "$name-sources.mpp" "$name.mpp" > SHA256SUMS.txt)
cp "$OUT/SHA256SUMS.txt" SHA256SUMS.txt
```

Update `patches-bundle.json` with the version, UTC creation time, release description and exact versioned download URL. Preserve `public_key` and keep `signature_download_url` empty for embedded signatures. Review the catalog, checksums, version, descriptor, changelog and compatibility notes together. Commit only reviewed source and metadata. Do not rebuild after signing. If source or build inputs change, discard the candidate and repeat the build and signing steps.

## Verify before upload and after downloading

Run from the release checkout with Python 3 and `cryptography`. Set `VER` to the numeric version and `OUT` to the directory with the four public uploads. Save this function in the current Bash session. It checks the exact file set, checksum list, version, public identity, Android payload and signature.

```bash
verify_vogelkop_release() {
  python3 - "$1" "$VER" <<'PY' || return 1
import base64, hashlib, json, sys, zipfile
from pathlib import Path

out, version = Path(sys.argv[1]), sys.argv[2]
def require(ok, why):
    if not ok:
        raise SystemExit(why)

pin = Path("morphe-signing.pub").read_text().strip()
raw = base64.b64decode(pin, validate=True)
require(hashlib.sha256(raw).hexdigest() == "6c63ee6eaaa21ec22dea01f07c248aaecad41e1a74258825f5ebd98d1ffd02ff", "Unexpected signing key")
desc = json.loads(Path("patches-bundle.json").read_text())
catalog = json.loads(Path("patches-list.json").read_text())
require(desc["version"] == catalog["version"] == version, "Version mismatch")
require(desc["public_key"] == pin, "Descriptor key mismatch")
root = "https://github.com/maniesh-NR/Vogelkop-MorphePatches/releases/download"
require(desc["download_url"] == f"{root}/v{version}/patches-{version}.mpp", "Wrong URL")
names = [f"patches-{version}{suffix}.mpp" for suffix in ("-javadoc", "-sources", "")]
require({p.name for p in out.iterdir()} == set(names) | {"SHA256SUMS.txt"}, "Unexpected file set")
lines = []
for name in names:
    p = out / name
    data = p.read_bytes()
    lines.append(f"{hashlib.sha256(data).hexdigest()}  {name}\n")
    with zipfile.ZipFile(p) as z:
        require(z.testzip() is None and len(set(z.namelist())) == len(z.namelist()), "Damaged ZIP")
        require(f"Version: {version}".encode() in z.read("META-INF/MANIFEST.MF").splitlines(), "Wrong bundle version")
        if name == names[-1]:
            require(z.read("classes.dex").startswith(b"dex\n"), "Missing Android bytecode")
            for ext in ("diag", "downloads", "extension"):
                path = "extensions/" + ext + ".mpe"
                require(z.read(path) == (Path("patches/src/main/resources") / path).read_bytes(), path)
            require(z.comment.startswith(b"MorpheSig1 "), "Unsigned installable bundle")
        if z.comment:
            require(data.endswith(z.comment) and data.rfind(b"PK\x05\x06") + 22 + len(z.comment) == len(data), "Unexpected ZIP ending")
            import subprocess
            subprocess.run([sys.executable, "scripts/verify_morphe_sig.py", str(p), "morphe-signing.pub"], check=True)
expected = "".join(lines).encode()
require((out / "SHA256SUMS.txt").read_bytes() == Path("SHA256SUMS.txt").read_bytes() == expected, "Checksum mismatch")
print("Verified release", version)
PY
}
verify_vogelkop_release "$OUT"
```

## Publish without changing the signing identity

Only publish an approved version. Confirm the final commit includes the reviewed build inputs and release metadata. Check the remote tag and draft inventory again. For a new version, create a new tag at that commit and push it without force. Use GitHub Releases or the commands below. The legacy `tools/release.sh` force-updates tags and publishes before uploads finish. Do not use it for this procedure.

```bash
git status --short
git log -1 --oneline
git ls-remote --tags origin "refs/tags/$tag"
gh release list --repo "$repo" --limit 20
```

Proceed only after reviewing those results. Skip creation for an existing matching tag or draft. Download existing assets first and resume only missing uploads after verification. Stop on any mismatch.

```bash
set -euo pipefail
git tag "$tag" HEAD
git push origin "refs/tags/$tag"
python3 -c 'import json; print(json.load(open("patches-bundle.json"))["description"])' |
  gh release create "$tag" --repo "$repo" --verify-tag --draft --title "$tag" --notes-file - \
    "$OUT/$name.mpp" "$OUT/$name-sources.mpp" "$OUT/$name-javadoc.mpp" "$OUT/SHA256SUMS.txt"
```

In GitHub, download all four draft assets into a fresh directory and run `verify_vogelkop_release "$DRAFT_DOWNLOADS"`. Compare names, sizes and SHA-256 digests with the staged files. Review release notes and test limitations. If draft downloads are unavailable, use an owner-approved pre-release for verification. Never mark an unverified upload Latest.

For approved stable publication, select **Latest** on the existing release. Confirm both the tag page and GitHub's latest endpoint, then verify a fresh download.

```bash
gh release edit "$tag" --repo "$repo" --draft=false --prerelease=false --latest
test "$(gh api "repos/$repo/releases/latest" --jq .tag_name)" = "$tag"
gh api "repos/$repo/releases/tags/$tag" --jq '{tag_name,draft,prerelease,assets:[.assets[]|{id,name,size,digest}]}'
fresh=$(mktemp -d)
gh release download "$tag" --repo "$repo" --dir "$fresh"
verify_vogelkop_release "$fresh"
```

GitHub generates two additional source archives. Compare their contents to the tagged commit separately. Do not count them as signed uploads. Record the tag, commit, release URL, asset digests, signature result and outstanding test gaps in the next-session handoff. Remove temporary recovery material and keep the encrypted backups and offline recovery records intact.
