"""Verify actual decoded GX tile lists and Stable/Beta ABP payloads against stock."""
import argparse
import gzip
import json
import re
import zipfile


def compare(original, output, variant):
    gx = variant == "gx"
    prefix = "assets/preloadedTopSites/" if gx else "assets/abp_files/op/"

    def read(path):
        result = {}
        with zipfile.ZipFile(path) as apk:
            for info in apk.infolist():
                key = info.filename
                if not key.startswith(prefix) or info.is_dir() or (gx and not key.endswith(".json")):
                    continue
                if key in result:
                    raise ValueError(f"duplicate entry {key}")
                data = apk.read(info)
                result[key] = json.loads(data) if gx else (
                    gzip.decompress(data) if data.startswith(b"\x1f\x8b") else data)
        return result

    before, after = read(original), read(output)
    if not before or before.keys() != after.keys():
        raise ValueError("Missing or unexpected asset files")
    if gx:
        count = kept = 0
        for key, items in before.items():
            wanted = [it for it in items if "realUrl" not in it and
                      not it["url"].startswith("https://operagx.gg/") and
                      not re.search(r"[?&]tag=operagx", it["url"].partition("#")[0])]
            if after[key] != wanted:
                raise ValueError(f"Incorrect tiles or order in {key}")
            count += len(items) - len(wanted)
            kept += len(wanted)
        if (len(before), count, kept) != (24, 77, 38):
            raise ValueError("Unexpected GX snapshot")
        print("PASS 24 GX lists, 77 removed and 38 organic entries preserved in order")
    else:
        empty = before[prefix + "e87a67d80d78d6ad9992c9c4ea0b6aba4e3b66f4c8d3268efa2bc01be7997d65"]
        targets = {k for k, v in before.items() if b"DOCUMENT =" in v and b"BLACK" not in v}
        if len(before) != 12 or len(targets) != 2:
            raise ValueError("Unexpected ABP snapshot")
        for key, value in before.items():
            if after[key] != (empty if key in targets else value):
                raise ValueError(f"Unexpected filter content in {key}")
        print(f"PASS {variant}: 2 allow lists replaced with stock empty payload, 10 unchanged")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("original")
    parser.add_argument("output")
    parser.add_argument("variant", choices=("gx", "stable", "beta"))
    compare(**vars(parser.parse_args()))
