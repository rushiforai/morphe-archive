"""Kiểm tra ghi công lịch sử trong tài liệu, kiểm thử và gói Locket."""
import argparse
import hashlib
import json
from pathlib import Path
import re
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
MORPHE_FILES = {
    "licenses/morphe-patches.txt": "640950d68b69f45e1f05b58d796a0b11e818ee1cca69d56b103d6503d2c7047d",
    "licenses/morphe-patcher.txt": "d7622f380f22840b1a812b83acc2e2fcfa6134e59bbda2b19f6ce85cc86d1cf0",
    "licenses/morphe-patches-template.txt": "a22a6e13b1b08b1976a272a5327a7cb1a8d6d45cb45fedc78ab57df593309da4",
    "licenses/morphe-patches-gradle-plugin.txt": "83186a631636d336c4969e4d1c576bcb83088f31edb17a8c89c2ad74c725df72"
}
UPSTREAM_FILES = {
    "licenses/upstream-MrZen287-zensetting-patches.txt": "ab0fc8d5f3cd62199b8c7808bbb03f06496e98f67a2fa6e2cdcea5bfdd1b85ce",
    "licenses/upstream-Nezumi-2711-morphe-patches.txt": "414e1eba01abcced05145c344dbf7e4894e9153e0a791446b171634e0adcb93e",
    "licenses/upstream-PATCoder97-morphe-zalo-tp75.txt": "879c729817ff093ba19ded206928b0c6e9dfc4055dded8722939fe19a8c7f681",
    "licenses/upstream-RyuuseiAkira-locket-patches.txt": "ef78ff50f5d19bc6024c6795ae0acfb8d4e6e473a8b9f911a90c70391be998af",
    "licenses/upstream-ajstrick81-morphe-androidtv-patches.txt": "f8008d5eb5560255538f868f84ff083a5f121b8bc436b61d447d980d082454cd",
    "licenses/upstream-lokesh-sparrow-loki-patches.txt": "3816d90618213fcee5aa530c37d32c54aa3822c6163d4f837b0d421198365766",
    "licenses/upstream-semicoloncolonel-mobile-morphe-patches.txt": "7656e4cf6c3767ffbb7887c8b8afeaa2ef9f9a64da1c9e5648799ce79b18f6fd",
    "licenses/upstream-semicoloncolonel-mobile-morphe-patches-LICENSE.txt": "eff3f09e57772d9b28781518f5ea3f3981b7893b9d971d90f90f6835ef138785",
}
BUNDLE_NOTICES = ("LICENSE", "NOTICE", "THIRD_PARTY_NOTICES.md", "licenses/Liquid-Glass-Android-MIT.txt", *MORPHE_FILES, *UPSTREAM_FILES)
DOCUMENT_CREDITS = (
    "https://github.com/toidicakhia/morphe-app-patches",
    "Copyright (C) 2026 toidicakhia",
    "https://github.com/RyuuseiAkira/locket-patches",
    "Copyright (C) 2026 RyuuseiAkira",
)
LOOKUP_NOTICE = "LocketPatchFeature.java retains the feature lookup from"


def check_documents(root):
    docs = ("NOTICE", "THIRD_PARTY_NOTICES.md", "README.md", "docs/UPSTREAM.md",
            "docs/PROVENANCE.md", "docs/PROVENANCE_AUDIT.md")
    for name in docs:
        text = (root / name).read_text("utf8")
        for credit in DOCUMENT_CREDITS:
            if credit not in text:
                raise ValueError(f"{name} thiếu {credit}")
        if name in ("NOTICE", "THIRD_PARTY_NOTICES.md") and LOOKUP_NOTICE not in text:
            raise ValueError(f"{name} thiếu {LOOKUP_NOTICE}")
    registry = json.loads((root / "docs/provenance-registry.json").read_text("utf8"))
    app = next(a for a in registry["applications"] if a["slug"] == "locket")
    if app["historicalAttribution"]["repository"] != DOCUMENT_CREDITS[0]:
        raise ValueError("Thiếu ghi công lịch sử Locket")
    for base in ("patches/src/test", "extensions/locket/src/test"):
        for path in (root / base).rglob("*"):
            if "locket" not in path.parts or path.suffix not in (".kt", ".java"):
                continue
            text = path.read_text("utf8")
            for expr in re.findall(r"(?i)(?:assertFalse|forbidden\w*\s*=\s*listOf)\s*\((?:[^()]|\([^()]*\))*\)", text):
                if re.search("toidicakhia|RyuuseiAkira", expr, re.I):
                    raise ValueError(f"Kiểm tra phủ định tên nguồn trong {path}")


def check(root, bundle):
    check_documents(root)
    with ZipFile(bundle) as z:
        for source in BUNDLE_NOTICES:
            entry = "META-INF/" + source
            if z.namelist().count(entry) != 1:
                raise ValueError(f"Thiếu hoặc trùng {entry}")
            expected = (root / source).read_bytes()
            if not expected.strip() or z.read(entry) != expected:
                raise ValueError(f"Nội dung {entry} không khớp với tệp nguồn")
        for path, digest in UPSTREAM_FILES.items():
            if hashlib.sha256((root / path).read_bytes()).hexdigest() != digest:
                raise ValueError(f"Sai mã băm thông báo {path}")
        notices = []
        combined = (root / "NOTICE").read_text("utf8")
        for path, digest in MORPHE_FILES.items():
            raw = (root / path).read_bytes()
            if hashlib.sha256(raw).hexdigest() != digest:
                raise ValueError(f"Sai mã băm thông báo {path}")
            if raw.decode("utf8").strip() not in combined:
                raise ValueError(f"NOTICE thiếu nội dung {path}")
            notices.append(raw)
        for app_name in ("locket", "zalo", "photos", "netflix"):
            name = f"extensions/{app_name}.mpe"
            if z.namelist().count(name) != 1:
                raise ValueError(f"Thiếu hoặc trùng {name}")
            data = z.read(name)
            if not data.startswith(b"dex\n"):
                raise ValueError(f"Sai định dạng DEX của {name}")
            if app_name == "photos" and b"Loki Patches by Lokesh Sparrow" not in data:
                raise ValueError("photos.mpe thiếu ghi công Loki Patches")
            for path, raw in zip(MORPHE_FILES, notices):
                if raw not in data:
                    raise ValueError(f"{name} thiếu {path}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("bundle", type=Path, nargs="?")
    parser.add_argument("--docs-only", action="store_true", help="Check source and document credits without a bundle.")
    args = parser.parse_args()
    if args.docs_only:
        check_documents(ROOT)
        print("PASS source and document credits")
        raise SystemExit(0)
    bundle = args.bundle
    if bundle is None:
        version = json.loads((ROOT / "patches-list.json").read_text("utf8"))["version"]
        bundle = ROOT / f"patches/build/libs/patches-{version}.mpp"
    check(ROOT, bundle)
    print("PASS Morphe and Locket credits")
