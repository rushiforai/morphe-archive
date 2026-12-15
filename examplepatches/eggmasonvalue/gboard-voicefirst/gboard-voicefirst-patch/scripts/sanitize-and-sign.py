#!/usr/bin/env python3
"""
Restores untouched binary XML resources from the stock base APK (avoiding any
ARSCLib re-encoding glitches), 16KB-aligns with zipalign (-P 16), and signs
with apksigner (v2+v3) using our persistent local keystore.
"""
import os
import subprocess
import sys
import tempfile
import zipfile

PRESERVED_XML = {
    "AndroidManifest.xml",
    "res/xml/settings.xml",
    "res/xml/settings_legacy.xml",
    "res/xml/setting_clipboard.xml",
}


def run_tool(cmd, desc):
    res = subprocess.run(cmd, capture_output=True, text=True)
    if res.returncode != 0:
        raise SystemExit(f"{desc} failed:\n{(res.stderr or res.stdout).strip()}")


def main():
    if len(sys.argv) != 7:
        raise SystemExit(
            "Usage: sanitize-and-sign.py <target.apk> <stock.apk> <keystore> <alias> <passfile> <build-tools-dir>"
        )
    target_apk, stock_apk, keystore, alias, passfile, bt_dir = sys.argv[1:]
    zipalign = os.path.join(bt_dir, "zipalign")
    apksigner = os.path.join(bt_dir, "apksigner")
    aapt2 = os.path.join(bt_dir, "aapt2")

    # Resolve obfuscated paths for settings XMLs so we preserve our rewritten intent targetPackage
    preserved = set(PRESERVED_XML)
    # The Rambler settings rows (Cloud/Local selectors, Verbatim Mode switch) live
    # in these two XMLs; if either fails to resolve we must abort loudly instead
    # of silently restoring the stock XML and dropping the patched rows.
    required_settings = {"setting_jetson_voice", "setting_rambler_voice_typing"}
    resolved_settings = set()
    if not os.path.isfile(aapt2):
        raise SystemExit(f"sanitize-and-sign: aapt2 not found at {aapt2}; cannot resolve settings XMLs")
    r = subprocess.run([aapt2, "dump", "resources", stock_apk], capture_output=True, text=True)
    if r.returncode != 0:
        raise SystemExit(f"sanitize-and-sign: aapt2 dump resources failed:\n{(r.stderr or r.stdout).strip()}")
    import re
    match_cur = False
    cur_settings = ()
    for line in r.stdout.splitlines():
        if line.strip().startswith("resource "):
            cur_settings = tuple(re.findall(
                r"xml/(setting_jetson_voice|setting_rambler_voice_typing)\b", line))
            match_cur = bool(cur_settings) or bool(re.search(
                r"xml/(settings|settings_legacy|setting_clipboard)\b", line))
        if match_cur:
            m = re.search(r"\(file\)\s+(\S+\.xml)", line)
            if m:
                preserved.add(m.group(1))
                resolved_settings.update(cur_settings)
    missing_settings = required_settings - resolved_settings
    if missing_settings:
        raise SystemExit(
            "sanitize-and-sign: failed to resolve settings XML(s) via aapt2: "
            + ", ".join(sorted(missing_settings))
            + "; refusing to restore stock settings XMLs")

    to_restore = {}
    with zipfile.ZipFile(stock_apk, "r") as zin, zipfile.ZipFile(target_apk, "r") as zout:
        in_names = set(zin.namelist())
        for name in zout.namelist():
            if not name.endswith(".xml") or name not in in_names or name in preserved:
                continue
            out_data = zout.read(name)
            if b"com.topgboard.voicefirst" in out_data:
                continue
            in_data = zin.read(name)
            if out_data != in_data:
                to_restore[name] = in_data

    with tempfile.TemporaryDirectory(prefix=".vf-apk-", dir=os.path.dirname(os.path.abspath(target_apk))) as work:
        src = target_apk
        if to_restore:
            print(f"==> Restoring {len(to_restore)} untouched stock binary XML(s)")
            src = os.path.join(work, "restored.apk")
            with zipfile.ZipFile(target_apk, "r") as orig, zipfile.ZipFile(src, "w") as dst:
                for info in orig.infolist():
                    data = to_restore.get(info.filename)
                    # Preserve uncompressed storage for .so / resources.arsc
                    zi = zipfile.ZipInfo(info.filename)
                    zi.compress_type = info.compress_type
                    dst.writestr(zi, orig.read(info.filename) if data is None else data)

        aligned = os.path.join(work, "aligned.apk")
        signed = os.path.join(work, "signed.apk")
        with open(passfile, "r", encoding="utf-8") as pf:
            ks_pass = pf.readline().strip()
        sign_env = dict(os.environ)
        sign_env["VF_KS_PASS"] = ks_pass
        run_tool([zipalign, "-P", "16", "-f", "4", src, aligned], "zipalign -P 16")
        res = subprocess.run([
            apksigner, "sign",
            "--ks", keystore,
            "--ks-pass", "env:VF_KS_PASS",
            "--key-pass", "env:VF_KS_PASS",
            "--ks-key-alias", alias,
            "--v2-signing-enabled", "true",
            "--v3-signing-enabled", "true",
            "--out", signed,
            aligned,
        ], capture_output=True, text=True, env=sign_env)
        if res.returncode != 0:
            raise SystemExit(f"apksigner sign failed:\n{(res.stderr or res.stdout).strip()}")
        run_tool([zipalign, "-c", "-P", "16", "4", signed], "zipalign verify")
        run_tool([apksigner, "verify", "--min-sdk-version", "24", signed], "apksigner verify")
        os.replace(signed, target_apk)
        print("==> APK sanitized, 16KB-aligned, and signed successfully.")


if __name__ == "__main__":
    main()
