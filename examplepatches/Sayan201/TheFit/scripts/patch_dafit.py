#!/usr/bin/env python3
"""
Automated Ad-Removal Patcher for Da Fit (com.crrepa.band.dafit).

Two ad architectures are supported, auto-detected from the decompiled tree:

A) v2.9.25+ / v2.9.26.x  (AdConfig architecture, obfuscated UI classes)
   1. smali*/com/crrepa/band/my/ad/a.smali (AdConfig singleton):
      - isShowAd(), showOpenAd(), showColdOpenAd(), showDeviceBannerAD(),
        showTodayBannerAD(), showWatchFaceBannerAD(), useAdquantaSdk() -> false
      - prepareOpenAd(), updateConfig() -> return-void
   2. smali*/com/crrepa/band/my/ad/AdInitializationManager.smali:
      - canLoadGoogleAds(...) -> false
      - initialize(...), initializeAfterDelay(...), startMobileAds() -> return-void
   3. smali*/com/crrepa/band/my/model/band/provider/BandExtendProvider.smali:
      - getExtendList() -> null (callers null-check it)
   4. smali*/com/moyoung/dafit/module/common/adbanner/c.smali (classes12.dex):
      - loadInto(String, BannerView) -> hide the view and return (Home > Training,
        User Settings, watch face list promo banners)
   5. com/crrepa/band/my/device/watchface/StoreWatchFaceDetailActivity.smali:
      - renderAdView() -> return-void
   6. Device Settings fragment (obfuscated class):
      - renderAdView(RequestCreator, String) -> return-void
      - renderGoogleAdView(boolean) -> force parameter to false
   7. Today fragment (obfuscated class):
      - renderAdView(boolean) -> force parameter to false
   8. AndroidManifest.xml: strips com.google.android.gms.permission.AD_ID permission.

B) Legacy v2.8.4 (15983) architecture, targeted via DEX & resource analysis
   1. smali/a8/a.smali -> d()V:
      Neutralizes the presenter method that queries BandExtendProvider for ExtendMenuModel.AD
      (type=4), fetches the banner image via Picasso, and invokes Lb8/a;->X(...). Instead it
      immediately invokes Lb8/a;->i0()V to keep the ad banner hidden (View.GONE).
   2. smali_classes2/com/crrepa/band/my/home/device/BandSettingFragment.smali
      -> X(Lcom/squareup/picasso/t;Ljava/lang/String;)V:
      Neutralizes the view method that sets ivAdPreview to View.VISIBLE and attaches the ad URL
      click listener, redirecting it to call i0()V (View.GONE).
   3. smali_classes2/com/crrepa/band/my/model/band/provider/BandExtendProvider.smali
      -> getExtendList()Ljava/util/List;:
      Forces getExtendList() to return null.
   4. res/layout/fragment_band_setting.xml -> @id/iv_ad_preview:
      Collapses the 120dp ad banner ImageView to 0dp width/height and visibility="gone".
   5. AndroidManifest.xml:
      Strips com.google.android.gms.permission.AD_ID permission.

Usage:
    python3 scripts/patch_dafit.py <apktool-decompiled-dir>

Notes:
    - Rewarded video ads (premium watch face unlock) are intentionally NOT removed; they are
      user-initiated and their removal would disable the premium watch face flow.
    - Works on a full `apktool d` tree or an `apktool d -r` (raw resources) tree.
"""

import re
import sys
from pathlib import Path


# --------------------------------------------------------------------------------------
# Shared smali helpers
# --------------------------------------------------------------------------------------

def replace_smali_method_body(smali_text: str, method_header_regex: str, new_body_lines: list[str]) -> tuple[str, int]:
    """
    Finds a smali .method ... .end method block matching `method_header_regex`,
    preserves the .method declaration line and any .annotation ... .end annotation blocks,
    and replaces the executable body with `new_body_lines`.
    """
    pattern = re.compile(
        r"(^[ \t]*\.method\s+" + method_header_regex + r"[ \t]*\r?\n)(.*?)(^[ \t]*\.end method\b)",
        re.MULTILINE | re.DOTALL,
    )

    def _repl(match: re.Match) -> str:
        header = match.group(1)
        inner = match.group(2)
        footer = match.group(3)
        annotations = re.findall(
            r"([ \t]*\.annotation\b.*?\.end annotation[ \t]*\r?\n)",
            inner,
            flags=re.DOTALL,
        )
        body_str = "\n".join(f"    {line}" if line else "" for line in new_body_lines) + "\n"
        return header + "".join(annotations) + body_str + footer

    return pattern.subn(_repl, smali_text)


def insert_smali_instructions(
    smali_text: str,
    method_header_regex: str,
    new_body_lines: list[str],
) -> tuple[str, int]:
    """
    Inserts instructions immediately after the .locals/.registers directive of a method that
    matches `method_header_regex`, leaving the rest of the body intact.
    """
    pattern = re.compile(
        r"(^[ \t]*\.method\s+" + method_header_regex + r"[ \t]*\r?\n)(.*?)(^[ \t]*\.end method\b)",
        re.MULTILINE | re.DOTALL,
    )

    def _repl(match: re.Match) -> str:
        header = match.group(1)
        inner = match.group(2)
        footer = match.group(3)
        registers = re.search(r"^[ \t]*\.(?:locals|registers)\s+\d+[ \t]*\r?\n", inner, re.MULTILINE)
        insert_at = registers.end() if registers else 0
        body_str = "".join(f"    {line}\n" for line in new_body_lines)
        return header + inner[:insert_at] + body_str + inner[insert_at:] + footer

    return pattern.subn(_repl, smali_text)


def smali_dirs(root: Path) -> list[Path]:
    return sorted(root.glob("smali*"))


def iter_smali_files(root: Path):
    for smali_dir in smali_dirs(root):
        yield from smali_dir.rglob("*.smali")


def find_smali_file(root: Path, relative_path: str) -> Path:
    """Locate a smali file across smali, smali_classes2, smali_classes3, etc."""
    for smali_dir in smali_dirs(root):
        candidate = smali_dir / relative_path
        if candidate.is_file():
            return candidate
    raise FileNotFoundError(f"Could not find {relative_path} under any smali* directory in {root}")


def find_smali_file_optional(root: Path, relative_path: str) -> Path | None:
    try:
        return find_smali_file(root, relative_path)
    except FileNotFoundError:
        return None


def find_method_file(root: Path, method_header_regex: str, required_literals: list[str] | None = None) -> Path:
    """
    Find the single smali file that declares a method matching `method_header_regex` and whose
    source contains every literal in `required_literals` (used to pick the concrete implementation
    class when an interface declares the same signature).
    """
    header = re.compile(r"^[ \t]*\.method\s+" + method_header_regex + r"[ \t]*$", re.MULTILINE)
    required = required_literals or []
    matches: list[Path] = []

    for path in iter_smali_files(root):
        try:
            text = path.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue
        if ".method" not in text:
            continue
        if not header.search(text):
            continue
        if all(literal in text for literal in required):
            matches.append(path)

    if not matches:
        raise FileNotFoundError(
            f"No smali file declares a method matching {method_header_regex!r} "
            f"with literals {required!r}"
        )
    if len(matches) > 1:
        raise RuntimeError(
            f"Method {method_header_regex!r} is ambiguous across {len(matches)} classes: "
            + ", ".join(str(m.relative_to(root)) for m in matches)
        )
    return matches[0]


def patch_method_with_body(root: Path, relative_path: str, method_header_regex: str, body: list[str], label: str) -> None:
    target = find_smali_file(root, relative_path)
    text = target.read_text(encoding="utf-8")
    new_text, count = replace_smali_method_body(text, method_header_regex, body)
    if count != 1:
        raise RuntimeError(
            f"Expected to patch 1 occurrence of {method_header_regex} in {target}, patched {count}"
        )
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} ({label})")


def patch_method_in_file(target: Path, root: Path, method_header_regex: str, body: list[str], label: str) -> None:
    text = target.read_text(encoding="utf-8")
    new_text, count = replace_smali_method_body(text, method_header_regex, body)
    if count != 1:
        raise RuntimeError(
            f"Expected to patch 1 occurrence of {method_header_regex} in {target}, patched {count}"
        )
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} ({label})")


def insert_method_in_file(target: Path, root: Path, method_header_regex: str, body: list[str], label: str) -> None:
    text = target.read_text(encoding="utf-8")
    new_text, count = insert_smali_instructions(text, method_header_regex, body)
    if count != 1:
        raise RuntimeError(
            f"Expected to patch 1 occurrence of {method_header_regex} in {target}, patched {count}"
        )
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} ({label})")


# --------------------------------------------------------------------------------------
# v2.9.25+ / v2.9.26 architecture
# --------------------------------------------------------------------------------------

AD_CONFIG_RETURN_FALSE = [
    ("isShowAd", "isShowAd()Z"),
    ("showOpenAd", "showOpenAd()Z"),
    ("showColdOpenAd", "showColdOpenAd()Z"),
    ("showDeviceBannerAD", "showDeviceBannerAD()Z"),
    ("showTodayBannerAD", "showTodayBannerAD()Z"),
    ("showWatchFaceBannerAD", "showWatchFaceBannerAD()Z"),
    ("useAdquantaSdk", "useAdquantaSdk()Z"),
]

AD_CONFIG_RETURN_VOID = [
    ("prepareOpenAd", "prepareOpenAd()V"),
    ("updateConfig", "updateConfig()V"),
]

FALSE_BODY = [
    ".locals 1",
    "",
    "const/4 v0, 0x0",
    "",
    "return v0",
]

VOID_BODY = [
    ".locals 0",
    "",
    "return-void",
]


BANNER_LOADER_BODY = [
    ".locals 0",
    "",
    "if-eqz p2, :thefit_no_banner",
    "",
    "invoke-virtual {p2}, Lcom/moyoung/dafit/module/common/adbanner/BannerView;->hide()V",
    "",
    ":thefit_no_banner",
    "return-void",
]


def patch_ad_config(root: Path) -> None:
    target = find_smali_file(root, "com/crrepa/band/my/ad/a.smali")
    text = target.read_text(encoding="utf-8")

    for label, signature in AD_CONFIG_RETURN_FALSE:
        text, count = replace_smali_method_body(text, r"public\s+" + re.escape(signature), FALSE_BODY)
        if count != 1:
            raise RuntimeError(f"Expected 1 {label} in {target}, patched {count}")

    for label, signature in AD_CONFIG_RETURN_VOID:
        text, count = replace_smali_method_body(text, r"public\s+" + re.escape(signature), VOID_BODY)
        if count != 1:
            raise RuntimeError(f"Expected 1 {label} in {target}, patched {count}")

    target.write_text(text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (AdConfig flags, open-ad prep, config fetch)")


def patch_ad_initialization(root: Path) -> None:
    target = find_smali_file(root, "com/crrepa/band/my/ad/AdInitializationManager.smali")
    text = target.read_text(encoding="utf-8")

    text, count = replace_smali_method_body(
        text,
        r"public\s+canLoadGoogleAds\(Landroid/content/Context;Ljava/lang/String;\)Z",
        FALSE_BODY,
    )
    if count != 1:
        raise RuntimeError(f"Expected 1 canLoadGoogleAds in {target}, patched {count}")

    for signature in (
        r"public\s+initialize\(Landroid/content/Context;\)V",
        r"public\s+initializeAfterDelay\(Landroid/content/Context;J\)V",
        r"private\s+startMobileAds\(\)V",
    ):
        text, count = replace_smali_method_body(text, signature, VOID_BODY)
        if count != 1:
            raise RuntimeError(f"Expected 1 occurrence of {signature} in {target}, patched {count}")

    target.write_text(text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (Google MobileAds init disabled)")


def patch_banner_loader(root: Path) -> None:
    target = find_smali_file_optional(root, "com/moyoung/dafit/module/common/adbanner/c.smali")
    if target is None:
        print("[i] Skipping adbanner/c.smali (BannerView loader not present in this build)")
        return
    text = target.read_text(encoding="utf-8")
    text, count = replace_smali_method_body(
        text,
        r"public\s+loadInto\(Ljava/lang/String;Lcom/moyoung/dafit/module/common/adbanner/BannerView;\)V",
        BANNER_LOADER_BODY,
    )
    if count != 1:
        raise RuntimeError(f"Expected 1 loadInto in {target}, patched {count}")
    target.write_text(text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (BannerView promotional loader disabled)")


def patch_store_watchface_render(root: Path) -> None:
    target = find_smali_file_optional(
        root, "com/crrepa/band/my/device/watchface/StoreWatchFaceDetailActivity.smali"
    )
    if target is None:
        print("[i] Skipping StoreWatchFaceDetailActivity (not present)")
        return
    patch_method_in_file(target, root, r"public\s+renderAdView\(\)V", VOID_BODY, "watch face store banner disabled")


def patch_device_setting_renders(root: Path) -> None:
    target = find_method_file(
        root,
        r"public\s+renderAdView\(Lcom/squareup/picasso/RequestCreator;Ljava/lang/String;\)V",
        required_literals=["setOnClickListener"],
    )
    patch_method_in_file(target, root, r"public\s+renderAdView\(Lcom/squareup/picasso/RequestCreator;Ljava/lang/String;\)V",
                         VOID_BODY, "device settings promo banner disabled")

    target = find_method_file(
        root,
        r"public\s+renderGoogleAdView\(Z\)V",
        required_literals=["canLoadGoogleAds"],
    )
    insert_method_in_file(target, root, r"public\s+renderGoogleAdView\(Z\)V",
                          ["const/4 p1, 0x0"], "device settings banner forced hidden")


def patch_today_render(root: Path) -> None:
    target = find_method_file(
        root,
        r"public\s+renderAdView\(Z\)V",
        required_literals=["setAdUnitId"],
    )
    insert_method_in_file(target, root, r"public\s+renderAdView\(Z\)V",
                          ["const/4 p1, 0x0"], "today banner forced hidden")


# --------------------------------------------------------------------------------------
# Legacy v2.8.4 architecture
# --------------------------------------------------------------------------------------

def patch_presenter_a8_a(root: Path) -> None:
    target = find_smali_file(root, "a8/a.smali")
    text = target.read_text(encoding="utf-8")
    new_text, count = replace_smali_method_body(
        text,
        r"[^\r\n]*?\bd\(\)V",
        [
            ".locals 1",
            "",
            "iget-object v0, p0, La8/a;->a:Lb8/a;",
            "",
            "if-eqz v0, :cond_0",
            "",
            "invoke-interface {v0}, Lb8/a;->i0()V",
            "",
            ":cond_0",
            "return-void",
        ],
    )
    if count != 1:
        raise RuntimeError(f"Expected to patch 1 occurrence of La8/a;->d()V in {target}, patched {count}")
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (La8/a;->d()V)")


def patch_band_setting_fragment(root: Path) -> None:
    target = find_smali_file(root, "com/crrepa/band/my/home/device/BandSettingFragment.smali")
    text = target.read_text(encoding="utf-8")
    new_text, count = replace_smali_method_body(
        text,
        r"[^\r\n]*?\bX\(Lcom/squareup/picasso/t;Ljava/lang/String;\)V",
        [
            ".locals 0",
            "",
            "invoke-virtual {p0}, Lcom/crrepa/band/my/home/device/BandSettingFragment;->i0()V",
            "",
            "return-void",
        ],
    )
    if count != 1:
        raise RuntimeError(
            f"Expected to patch 1 occurrence of BandSettingFragment->X(...)V in {target}, patched {count}"
        )
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (BandSettingFragment->X(...)V)")


def patch_band_extend_provider(root: Path) -> None:
    target = find_smali_file(root, "com/crrepa/band/my/model/band/provider/BandExtendProvider.smali")
    text = target.read_text(encoding="utf-8")
    new_text, count = replace_smali_method_body(
        text,
        r"[^\r\n]*?\bgetExtendList\(\)Ljava/util/List;",
        [
            ".locals 1",
            "",
            "const/4 v0, 0x0",
            "",
            "return-object v0",
        ],
    )
    if count != 1:
        raise RuntimeError(
            f"Expected to patch 1 occurrence of BandExtendProvider->getExtendList() in {target}, patched {count}"
        )
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (BandExtendProvider->getExtendList())")


def patch_band_setting_layout(root: Path) -> None:
    target = root / "res/layout/fragment_band_setting.xml"
    if not target.is_file():
        print("[i] Skipping res/layout/fragment_band_setting.xml (not present in -r mode; iv_ad_preview is already visibility=gone by default)")
        return
    raw = target.read_bytes()
    if raw[:4] == b"\x03\x00\x08\x00":
        print("[i] Skipping res/layout/fragment_band_setting.xml (binary XML in -r mode; iv_ad_preview is already visibility=gone by default)")
        return
    text = raw.decode("utf-8")

    # Collapse the iv_ad_preview ImageView height/width to 0.0dip and keep visibility="gone"
    def _collapse_ad_view(match: re.Match) -> str:
        tag = match.group(0)
        tag = re.sub(r'android:layout_width="[^"]*"', 'android:layout_width="0.0dip"', tag)
        tag = re.sub(r'android:layout_height="[^"]*"', 'android:layout_height="0.0dip"', tag)
        tag = re.sub(r'android:visibility="[^"]*"', 'android:visibility="gone"', tag)
        return tag

    new_text, count = re.subn(
        r"<ImageView\b[^>]*android:id=\"@(?:\+id|id)/iv_ad_preview\"[^>]*/>",
        _collapse_ad_view,
        text,
    )
    if count != 1:
        raise RuntimeError(f"Expected to patch 1 iv_ad_preview ImageView in {target}, patched {count}")
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (@id/iv_ad_preview collapsed to 0dp & gone)")


def patch_manifest(root: Path) -> None:
    target = root / "AndroidManifest.xml"
    if not target.is_file():
        return
    raw = target.read_bytes()
    if raw[:4] == b"\x03\x00\x08\x00":
        print("[i] Skipping AndroidManifest.xml text patch (binary XML in -r mode)")
        return
    text = raw.decode("utf-8")
    new_text, count = re.subn(
        r'[ \t]*<uses-permission\b[^>]*android:name="com\.google\.android\.gms\.permission\.AD_ID"[^>]*/>\r?\n?',
        "",
        text,
    )
    target.write_text(new_text, encoding="utf-8")
    print(f"[+] Patched {target.relative_to(root)} (removed {count} AD_ID permission declaration(s))")


# --------------------------------------------------------------------------------------
# Entry point
# --------------------------------------------------------------------------------------

def detect_architecture(root: Path) -> str:
    ad_config = find_smali_file_optional(root, "com/crrepa/band/my/ad/a.smali")
    if ad_config is not None and "isShowAd()Z" in ad_config.read_text(encoding="utf-8", errors="ignore"):
        return "modern"
    return "legacy"


def main() -> None:
    if len(sys.argv) != 2:
        print(f"Usage: {sys.argv[0]} <apktool-decompiled-dir>", file=sys.stderr)
        sys.exit(1)

    decompiled_dir = Path(sys.argv[1]).resolve()
    if not decompiled_dir.is_dir():
        raise SystemExit(f"Decompiled directory not found: {decompiled_dir}")

    architecture = detect_architecture(decompiled_dir)
    if architecture == "modern":
        print("[*] Detected v2.9.25+ AdConfig architecture")
        patch_ad_config(decompiled_dir)
        patch_ad_initialization(decompiled_dir)
        patch_band_extend_provider(decompiled_dir)
        patch_banner_loader(decompiled_dir)
        patch_store_watchface_render(decompiled_dir)
        patch_device_setting_renders(decompiled_dir)
        patch_today_render(decompiled_dir)
        patch_manifest(decompiled_dir)
    else:
        print("[*] Detected legacy v2.8.4 architecture")
        patch_presenter_a8_a(decompiled_dir)
        patch_band_setting_fragment(decompiled_dir)
        patch_band_extend_provider(decompiled_dir)
        patch_band_setting_layout(decompiled_dir)
        patch_manifest(decompiled_dir)

    print("[✓] All Da Fit ad-removal patches applied successfully.")


if __name__ == "__main__":
    main()
