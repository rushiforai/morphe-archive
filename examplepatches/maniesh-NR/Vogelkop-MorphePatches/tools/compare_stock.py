"""Compare two stock APK reports from inspect_stock_apk.py for the same variant."""
import argparse
import json
import re
from pathlib import Path

from inspect_stock_apk import EXACT, HOSTS

COUNTS = ("dex_count", "abp_assets", "pure_allow_candidates", "gx_top_sites_files",
          "gx_top_sites_entries", "gx_sponsored_candidates")


def markers(row):
    if not isinstance(row, dict) or row.get("resource_errors") != []:
        raise ValueError("Missing report or resource inspection failed")
    if not re.fullmatch("[a-f0-9]{64}", str(row.get("sha256", ""))):
        raise ValueError("Invalid APK digest")
    abis = row.get("native_abis")
    if not isinstance(abis, list) or not all(isinstance(a, str) and a for a in abis):
        raise ValueError("Invalid ABI list")
    counts = {k: row.get(k) for k in COUNTS}
    for field, keys in (("exact_string_pool_hits", EXACT), ("tracker_string_pool_hits", HOSTS)):
        hits = row.get(field)
        if not isinstance(hits, dict) or set(hits) != set(keys):
            raise ValueError("Different scanner schema")
        counts.update(hits)
    if any(type(v) is not int or v < 0 for v in counts.values()) or not counts["dex_count"]:
        raise ValueError("Invalid scanner counts")
    return {k for k, v in counts.items() if v and k != "dex_count"} | {"abi/" + a for a in abis}


def compare(before, after):
    old, new = markers(before), markers(after)
    if not any(not k.startswith("abi/") for k in old):
        raise ValueError("No baseline markers")
    return {"baseline": before["sha256"], "candidate": after["sha256"],
            "lost": sorted(old - new), "added": sorted(new - old),
            "runtime": "untested"}


def read(path):
    data = json.loads(path.read_text())
    if not isinstance(data, list) or len(data) != 1:
        raise ValueError("Expect one APK per report")
    return data[0]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("baseline", type=Path)
    parser.add_argument("candidate", type=Path)
    args = parser.parse_args()
    try:
        result = compare(read(args.baseline), read(args.candidate))
    except (OSError, ValueError) as error:
        parser.error(str(error))
    print(json.dumps(result, indent=2))
    raise SystemExit(int(bool(result["lost"])))
