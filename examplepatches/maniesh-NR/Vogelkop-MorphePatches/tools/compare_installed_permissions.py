"""Compare Android dumpsys package output on disposable stock and patched installs."""
from pathlib import Path
import re
import sys

ADS = {
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
}
EXTRA = {"android.permission.READ_BASIC_PHONE_STATE",
         "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA"}


def read(path):
    data = path.read_text()
    version = re.search(r"^\s*versionName=(\S+)", data, re.M)
    name = re.search(r"Package \[([^\]]+)\]", data)
    match = re.search(r"^    requested permissions:\n((?:      \S+\n)+)", data, re.M)
    if not (version and name and match):
        raise ValueError(f"{path}: incomplete package dump")
    return (name[1], version[1]), set(match[1].split())


def compare(stock, candidate):
    old_id, old = read(stock)
    new_id, new = read(candidate)
    if old_id != new_id:
        raise ValueError(f"Different package or version: {old_id} and {new_id}")
    targets = ADS if old_id[0] == "com.opera.mini.native" else ADS | EXTRA
    if not old & targets or new != old - targets:
        raise ValueError(f"{old_id}: unexpected removed={old-new-targets}, added={new-old}, retained={new&targets}")
    print(*old_id, "PASS", len(old-new), "removed,", len(new), "preserved")


if __name__ == "__main__":
    compare(Path(sys.argv[1]), Path(sys.argv[2]))
