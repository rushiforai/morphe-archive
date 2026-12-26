"""Read-only preflight for an explicitly supplied YouTube APK."""
import argparse
import os
from pathlib import Path
import re
import subprocess
from dataclasses import dataclass


@dataclass(frozen=True)
class Apk:
    package: str
    version: str
    code: int
    minimum: int
    maximum: int | None
    signers: frozenset[str]


def metadata(badging: str, certificates: str) -> Apk:
    package = next((line for line in badging.splitlines() if line.startswith("package: ")), "")
    fields = dict(re.findall(r"(\w+)='([^']*)'", package))
    if "split" in fields or re.search(r"^uses-split:", badging, re.M):
        raise ValueError("Expected a standalone APK, got a split")
    sdk = dict(re.findall(r"^(minSdkVersion|sdkVersion|maxSdkVersion):\s*'([^']*)'", badging, re.M))
    # Build Tools 37 prints minSdkVersion, older versions print sdkVersion.
    minimum = sdk.get("minSdkVersion", sdk.get("sdkVersion", ""))
    maximum = sdk.get("maxSdkVersion")
    # Build Tools 37 includes the signing scheme and sometimes the API range.
    # A Source Stamp identifies a distributor and cannot authorize an app update.
    signers = frozenset(digest.lower() for digest in re.findall(
        r"^(?:Signer #\d+|V\d+(?:\.\d+)? Signer(?: #\d+)?:"
        r"(?: \(minSdkVersion=\d+, maxSdkVersion=\d+\))?)"
        r" certificate SHA-256 digest: ([0-9a-fA-F]{64})$", certificates, re.MULTILINE))
    if (not fields.get("name") or not fields.get("versionName") or not signers
            or not fields.get("versionCode", "").isdecimal() or not minimum.isdecimal()
            or (maximum is not None and not maximum.isdecimal())):
        raise ValueError("Missing or invalid package, SDK or signer information")
    return Apk(fields["name"], fields["versionName"], int(fields["versionCode"]),
               int(minimum), int(maximum) if maximum else None, signers)


def check(candidate: Apk, api: int, previous: Apk | None = None) -> None:
    if candidate.package not in {"com.google.android.youtube", "app.morphe.android.youtube"}:
        raise ValueError("Unexpected YouTube package")
    if candidate.version != "21.35.448":
        raise ValueError("Expected the verified YouTube version 21.35.448")
    if api < max(29, candidate.minimum) or (candidate.maximum is not None and api > candidate.maximum):
        raise ValueError("API level outside the supported patch or APK range")
    if previous:
        if candidate.package != previous.package:
            raise ValueError("Update would change package")
        if candidate.code < previous.code:
            raise ValueError("Update would downgrade versionCode")
        if candidate.signers != previous.signers:
            raise ValueError("Update has a different signer set")


def sdk_home() -> Path:
    root = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    return Path(root or Path.home() / "Android/Sdk")


def build_tools() -> Path:
    tools = sdk_home() / "build-tools"
    versions = [p for p in tools.glob("*") if re.fullmatch(r"\d+\.\d+\.\d+", p.name)
                and (p / "apksigner").is_file() and (p / "aapt2").is_file()]
    if not versions:
        raise ValueError("Set ANDROID_HOME to an SDK with Android Build Tools")
    return max(versions, key=lambda p: tuple(map(int, p.name.split("."))))


def inspect(apk: Path) -> Apk:
    if not apk.is_file():
        raise ValueError("Expected a local APK file")
    directory = build_tools()

    def run(tool, *args):
        result = subprocess.run([directory / tool, *args, apk.absolute()], capture_output=True,
                                text=True, timeout=60)
        if result.returncode:
            raise ValueError(f"{tool} failed for {apk.name}")
        return result.stdout

    certificates = run("apksigner", "verify", "--print-certs")
    return metadata(run("aapt2", "dump", "badging"), certificates)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--previous", type=Path)
    parser.add_argument("--api", type=int, default=36)
    args = parser.parse_args()
    try:
        candidate = inspect(args.apk)
        check(candidate, args.api, inspect(args.previous) if args.previous else None)
    except (OSError, ValueError, subprocess.TimeoutExpired) as error:
        parser.exit(1, f"APK preflight failed: {error}\n")
    print(f"APK preflight passed for {candidate.package} {candidate.version}, API {args.api}")
