#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
set -euo pipefail

action=$1
image=$2
root=${XDG_DATA_HOME:-$HOME/.local/share}
root=${root%/}
name=apk-patches-device
data=$root/apk-patches/devices/primary/data
serial=127.0.0.1:5600
guest_label=app.edbfi.apk-patches.guest
available=$(docker info --format '{{.NCPU}}')

case "$action" in
    guest|remove-guest)
        name=apk-patches-guest
        serial=127.0.0.1:5601
        ;;
    primary|reset)
        # Keep the original device and login on hosts set up before the repository rename.
        if docker container inspect revanced-device >/dev/null 2>&1 || [[ -d "$root/revanced-device" ]]; then
            if docker container inspect "$name" >/dev/null 2>&1 || [[ -d $data ]]; then
                echo "Both primary device locations exist. Check which one to keep." >&2
                exit 1
            fi
            name=revanced-device
            data=$root/revanced-device
        fi
        [[ ! -L $data ]] || { echo "Refusing a symlink at $data." >&2; exit 1; }
        ;;
    *) echo "Unknown device action: $action" >&2; exit 2 ;;
esac

id=$(docker container ls -aq --no-trunc --filter "name=^/${name}$")
if [[ -n $id ]]; then
    if [[ $action == *guest ]]; then
        [[ $(docker inspect -f "{{index .Config.Labels \"$guest_label\"}}" "$id") == true ]] ||
            { echo "Refusing to use an unrelated $name container." >&2; exit 1; }
    else
        mount=$(docker inspect -f '{{range .Mounts}}{{if eq .Destination "/data"}}{{.Source}}{{end}}{{end}}' "$id")
        [[ $mount == "$data" ]] || { echo "Unexpected /data mount on $name." >&2; exit 1; }
    fi
fi

if [[ $action == remove-guest || $action == reset ]]; then
    if [[ -n $id ]]; then
        docker rm -fv "$id" >/dev/null
    fi
    adb disconnect "$serial" >/dev/null 2>&1 || true
    if [[ $action == reset && -d $data ]]; then
        # Android owns the files. Remove the directory from a container instead of using sudo.
        docker run --rm -v "$(dirname "$data"):/parent" \
            alpine:3.24.4@sha256:f59abe656b692d901e184be3445e084786602108599d2a51d229c0f5a48c71bf \
            rm -rf "/parent/$(basename "$data")"
    fi
    exit 0
fi

command -v adb >/dev/null || { echo "Install adb first." >&2; exit 1; }
grep -qw binder /proc/filesystems || { echo "Redroid needs binderfs. Try sudo modprobe binder_linux." >&2; exit 1; }
[[ -e /proc/pressure/memory ]] || { echo "PSI is off: boot the kernel with psi=1." >&2; exit 1; }
# Video needs the GPU: in software it plays black. Only AMD on x86-64 is supported, with a fixed gralloc.
# REDROID_GPU_MODE=guest creates a device without it.
gpu=guest gpu_options=() gpu_mount=()
if [[ $(uname -m) == x86_64 ]]; then
    for node in /sys/class/drm/renderD*; do
        [[ $(cat "$node/device/vendor" 2>/dev/null) == 0x1002 ]] || continue
        gpu=host gpu_options=("androidboot.redroid_gpu_node=/dev/dri/${node##*/}")
        break
    done
fi
case "${REDROID_GPU_MODE:-$gpu}" in
    "$gpu") ;;
    guest) gpu=guest gpu_options=() ;;
    host) echo "REDROID_GPU_MODE=host needs an AMD GPU on x86-64." >&2; exit 1 ;;
    *) echo "REDROID_GPU_MODE must be guest or host." >&2; exit 1 ;;
esac
cpus=3 memory=4g
if [[ $(uname -m) == aarch64 ]]; then cpus=2 memory=3g; fi
if (( available < cpus )); then cpus=$available; fi
limits=(--memory="$memory" --cpus="$cpus")

if [[ -n $id ]]; then
    if [[ $(docker inspect -f '{{json .Args}}' "$id") != *"redroid_gpu_mode=$gpu\""* ]]; then
        echo "$name keeps the GPU mode it was created with, not $gpu." >&2
        if [[ $action == guest ]]; then
            echo "Run just device-guest-remove first to change it." >&2
        else
            echo "It holds the owner's logins. Only when the owner asks: back up $data, then run docker stop $name," \
                "docker rm $name and just device. Never just device-reset, which deletes the logins." >&2
        fi
    fi
    docker update "${limits[@]}" "$id" >/dev/null
    docker start "$id" >/dev/null
    # Docker can restore an older explicit CpuQuota=-1 over NanoCPUs at startup.
    docker update "${limits[@]}" "$id" >/dev/null
else
    if [[ $action == guest ]]; then
        # The anonymous /data volume belongs to this container and is deleted when it stops.
        storage=(--rm --label "$guest_label=true" -v /data)
    else
        (umask 077; mkdir -p "$data")
        storage=(-v "$data:/data")
    fi
    if [[ $gpu == host ]]; then
        work=$(mktemp -d) source=
        trap 'if [[ -n $source ]]; then docker rm -v "$source" >/dev/null || true; fi; rm -rf "$work"' EXIT
        source=$(docker create "$image")
        docker cp -q "$source:/vendor/lib64/hw/gralloc.gbm.so" "$work/original.so"
        python3 "$(dirname "$0")/patch_gralloc.py" "$work/original.so" "$work/fixed.so"
        # Next to the devices' data, as the container needs it after this checkout is gone. Named by its hash, so that
        # a device keeps the library of the image it was created from.
        hash=$(sha256sum "$work/fixed.so")
        gralloc=$root/apk-patches/devices/gralloc.gbm-${hash:0:12}.so
        mkdir -p "$(dirname "$gralloc")"
        cmp -s "$work/fixed.so" "$gralloc" || install -m 644 "$work/fixed.so" "$gralloc"
        gpu_mount=(-v "$gralloc:/vendor/lib64/hw/gralloc.gbm.so:ro")
    fi
    # Avoid a host resolver that filters ad requests during tests.
    docker run -d --name "$name" --privileged "${limits[@]}" "${storage[@]}" "${gpu_mount[@]}" -p "$serial:5555" \
        "$image" androidboot.use_memfd=true "androidboot.redroid_gpu_mode=$gpu" "${gpu_options[@]}" \
        androidboot.redroid_width=1080 androidboot.redroid_height=2400 androidboot.redroid_dpi=420 \
        androidboot.redroid_net_ndns=1 androidboot.redroid_net_dns1=1.1.1.1 >/dev/null
fi

for _ in $(seq 60); do
    adb connect "$serial" >/dev/null 2>&1 || true
    if [[ $(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r') == 1 ]]; then
        adb -s "$serial" shell 'pm disable-user --user 0 com.android.bluetooth >/dev/null
            for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
                settings put global "$scale" 0
            done'
        just _device-webview "$serial"
        echo "ANDROID_SERIAL=$serial"
        exit 0
    fi
    sleep 2
done
echo "Device did not boot within 2 minutes." >&2
docker logs --tail 20 "$name" >&2 || true
exit 1
