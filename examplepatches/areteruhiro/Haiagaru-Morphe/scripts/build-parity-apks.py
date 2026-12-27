"""Apply Haiagaru to local APKs under isolated verification package names."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import subprocess


def main():
    p = argparse.ArgumentParser()
    for name in ("cli", "bundle", "keystore", "apk191", "apk226", "apk242"):
        p.add_argument("--" + name, required=True, type=Path)
    p.add_argument("--optional", action="store_true", help="Include Imgur, video viewer and MEGA")
    args = p.parse_args()
    out = Path("build").resolve()
    out.mkdir(exist_ok=True)
    prefix = "parity-isolated-optional" if args.optional else "parity-isolated-fixed"

    def apply(version):
        source = getattr(args, "apk" + version).resolve()
        command = ["java", "-Xmx1100m", "-jar", str(args.cli.resolve()), "patch",
                   "--exclusive", "-p", str(args.bundle.resolve()), "-e", "Haiagaru", "-e", "Change ChMate package name",
                   "-O", f"packageName=app.haiagaru.verify.parityaudit{version}",
                   "-O", f"appName=Haiagaru Audit {version}"]
        if args.optional:
            for patch in ("Imgurログインアップロード（開発中）", "動画専用ビューア", "MEGAバックアップ・同期"):
                command.extend(("-e", patch))
        command.extend(("--keystore",
                        str(args.keystore.resolve()), "-o", str(out / f"{prefix}-{version}.apk"), str(source)))
        with (out / f"{prefix}-{version}.log").open("w", encoding="utf-8") as log:
            subprocess.run(command, stdout=log, stderr=subprocess.STDOUT, check=True)
        print(version, "applied", flush=True)

    with ThreadPoolExecutor(max_workers=3) as pool:
        list(pool.map(apply, ("191", "226", "242")))


if __name__ == "__main__":
    main()
