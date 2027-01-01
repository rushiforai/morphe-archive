#!/bin/sh
set -eu

: "${MISE_VERSION:?Missing mise version}"
: "${CRANE_VERSION:?Missing crane version}"
: "${CI_REGISTRY_IMAGE:?Enable the GitLab Container Registry}"

dockerfile=.gitlab/ci/Toolchain.Dockerfile
# Match update-toolchain-pin.py, including checkouts with CRLF endings.
inputs=$(
    for input in "$dockerfile" mise.toml; do
        tr -d '\r' < "$input" | sha256sum | cut -d ' ' -f 1
    done
)
key=$(printf '%s\n%s\n' "$inputs" "$MISE_VERSION" | sha256sum | cut -c1-40)
if [ "${TOOLCHAIN_KEY:-}" != "$key" ]; then
    echo 'Toolchain pin is stale or missing. Run: python .gitlab/ci/update-toolchain-pin.py' >&2
    exit 1
fi

if [ "$CI_PIPELINE_SOURCE" = merge_request_event ]; then
    repository="$CI_REGISTRY_IMAGE/ci-toolchain-candidates"
    tag="mr-$key"
else
    case "${CI_COMMIT_BRANCH:-}:${CI_COMMIT_REF_PROTECTED:-}" in
        main:true|dev:true) ;;
        *) echo 'Only protected main and dev may publish a release toolchain' >&2; exit 1 ;;
    esac
    repository="$CI_REGISTRY_IMAGE/ci-toolchain"
    tag="toolchain-$key"
fi

umask 077
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
export DOCKER_CONFIG="$work/docker"
mkdir -p "$DOCKER_CONFIG" "$work/context"
printf '{"auths":{"%s":{"username":"%s","password":"%s"}}}\n' \
    "$CI_REGISTRY" "$CI_REGISTRY_USER" "$CI_REGISTRY_PASSWORD" > "$DOCKER_CONFIG/config.json"

case "$(uname -m)" in
    x86_64) arch=x86_64 ;;
    aarch64) arch=arm64 ;;
    *) echo 'Unsupported toolchain builder architecture' >&2; exit 1 ;;
esac
archive="go-containerregistry_Linux_$arch.tar.gz"
release="https://github.com/google/go-containerregistry/releases/download/$CRANE_VERSION"
(
    cd "$work"
    wget -q "$release/$archive"
    wget -q "$release/checksums.txt"
    awk -v archive="$archive" '$2 == archive' checksums.txt | sha256sum -c -
    tar -xzf "$archive" crane
)

image_tag="$repository:$tag"
if digest=$("$work/crane" digest "$image_tag" 2> "$work/registry-error"); then
    printf 'Reusing %s\n' "$image_tag"
elif grep -Eq 'MANIFEST_UNKNOWN|NAME_UNKNOWN|404 Not Found' "$work/registry-error"; then
    cp mise.toml "$work/context/"
    cp "$dockerfile" "$work/context/Dockerfile"
    buildctl-daemonless.sh build \
        --frontend dockerfile.v0 --local "context=$work/context" --local "dockerfile=$work/context" \
        --opt "build-arg:MISE_VERSION=$MISE_VERSION" \
        --output "type=image,name=$image_tag,push=true"
    digest=$("$work/crane" digest "$image_tag")
else
    echo 'Registry lookup failed. Refusing to rebuild without a confirmed missing image.' >&2
    exit 1
fi

if ! printf '%s\n' "$digest" | grep -Eq '^sha256:[0-9a-f]{64}$'; then
    echo 'Registry returned an invalid toolchain digest' >&2
    exit 1
fi

image="$repository@$digest"
output=build/toolchain-image
mkdir -p "$output"
printf 'Toolchain key: %s\nToolchain image: %s\n' "$key" "$image"
printf 'TOOLCHAIN_IMAGE=%s\n' "$image" > "$output/image.env"
