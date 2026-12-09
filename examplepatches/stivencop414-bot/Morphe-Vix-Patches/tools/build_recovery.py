#!/usr/bin/env python3
"""
PatchLab Build Recovery & Checkpoint Manager (Section 13).
Saves and verifies phase checkpoints with SHA-256 digests in Google Drive so interrupted
Colab sessions resume cleanly without repeating valid build stages.
"""
import argparse, datetime, hashlib, json, os, sys


def sha256_file(path: str) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def save_checkpoint(ckpt_dir: str, phase: str, status: str, artifacts: list):
    os.makedirs(ckpt_dir, exist_ok=True)
    art_records = []
    for p in artifacts:
        if os.path.isfile(p):
            art_records.append({"path": p, "size": os.path.getsize(p), "sha256": sha256_file(p)})
    payload = {
        "phase": phase,
        "status": status,
        "timestamp": datetime.datetime.now(datetime.timezone.utc).isoformat(),
        "artifacts": art_records,
    }
    out = os.path.join(ckpt_dir, f"{phase}.json")
    with open(out, "w") as f:
        json.dump(payload, f, indent=2)
    print(f"Saved checkpoint: {out} ({len(art_records)} artifacts verified)")


def inspect_checkpoints(ckpt_dir: str):
    if not os.path.isdir(ckpt_dir):
        print("No checkpoint directory found:", ckpt_dir)
        return 1
    files = sorted(f for f in os.listdir(ckpt_dir) if f.endswith(".json"))
    all_ok = True
    for fn in files:
        data = json.load(open(os.path.join(ckpt_dir, fn)))
        arts = data.get("artifacts", [])
        broken = 0
        for a in arts:
            p = a.get("path", "")
            if not os.path.isfile(p) or sha256_file(p) != a.get("sha256"):
                broken += 1
                all_ok = False
        print(f"  [{data.get('status')}] {fn} (artifacts={len(arts)}, broken={broken})")
    return 0 if all_ok else 1


def main():
    ap = argparse.ArgumentParser(description="PatchLab Build Recovery")
    sub = ap.add_subparsers(dest="cmd", required=True)
    s1 = sub.add_parser("save")
    s1.add_argument("--dir", required=True)
    s1.add_argument("--phase", required=True)
    s1.add_argument("--status", default="COMPLETED")
    s1.add_argument("--artifact", action="append", default=[])
    s2 = sub.add_parser("verify")
    s2.add_argument("--dir", required=True)
    args = ap.parse_args()
    if args.cmd == "save":
        save_checkpoint(args.dir, args.phase, args.status, args.artifact)
        sys.exit(0)
    else:
        sys.exit(inspect_checkpoints(args.dir))


if __name__ == "__main__":
    main()
