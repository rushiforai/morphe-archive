"""File operations for the public Vogelkop mirror. No rsync or token required."""
import fnmatch
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile

LIMIT = 95 * 1024 * 1024
EXCLUDE = {
    ".harness", ".vault", ".git", ".tools", "upload", "skills", "private",
    "node_modules", "__pycache__", ".cache", ".venv", ".next", ".codex",
    ".ssh", ".gnupg", ".config", ".aws", ".netrc", ".git-credentials",
    ".ds_store", ".env", "github.token", "vogelkop access key.txt",
}
PATTERNS = (
    "*.pyc", ".env.*", "*.local", "*.keystore", "*.key", "*.pem", "*.p12",
    "*.jks", "*.apk", "*.apkm", "*.xapk", "*.zip", "*-recovery.txt",
    "*-backup-unlock.txt", "id_rsa", "id_ed25519", "id_ecdsa",
)


def excluded(name):
    name = name.lower()
    return name in EXCLUDE or any(fnmatch.fnmatchcase(name, p) for p in PATTERNS)


def copy_tree(source, target, *, restore=False):
    """Build a filtered mirror off to the side before replacing the old one."""
    if not source.is_dir() or source.is_symlink() or target.is_symlink() or target.parent.is_symlink():
        raise SystemExit("Invalid source or destination")
    token_file = os.getenv("VOGELKOP_TOKEN")
    skip = Path(token_file).resolve() if token_file else None
    sizes = {}
    if not restore and (source / ".harness").is_symlink():
        raise SystemExit("Refusing symlinked harness")

    def visit(src, dst):
        for item in sorted(src.iterdir()):
            if excluded(item.name) or item.is_symlink() or item == skip:
                continue
            dest = dst / item.name
            if dest.is_symlink():
                raise SystemExit("Refusing to restore through a symlink")
            if item.is_dir():
                dest.mkdir(exist_ok=True)
                visit(item, dest)
            elif item.is_file():
                if item.stat().st_size > LIMIT:
                    continue
                if dest.exists() and (not dest.is_file() or dest.stat().st_nlink > 1):
                    raise SystemExit("Unsafe restore destination")
                shutil.copy2(item, dest)
                sizes[item.relative_to(source).as_posix()] = dest.stat().st_size

    if restore:
        visit(source, target)
        print(f"Restored {len(sizes)} files")
        return
    target.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=target.parent) as tmp:
        stage = Path(tmp) / "new"
        stage.mkdir()
        visit(source, stage)
        if not sizes and target.exists() and any(target.iterdir()):
            raise SystemExit("Sandbox empty. Restore the existing mirror before backup.")
        old = Path(tmp) / "old"
        if target.exists():
            target.rename(old)
        try:
            stage.rename(target)
        except OSError:
            if old.exists():
                old.rename(target)
            raise
    # Excluded names can themselves be sensitive. Record only mirrored files.
    manifest = target.parents[1] / "state" / "MANIFEST.txt"
    manifest.parent.mkdir(parents=True, exist_ok=True)
    manifest.write_text("".join(f"{sizes[p]:10}  ./{p}\n" for p in sorted(sizes)))


def git(*args):
    return subprocess.check_output(["git", *args])


def guard(root, base):
    """Inspect the actual index and each pending commit, including retry pushes."""
    paths = [root / ".vault/github.token", root / "upload/Vogelkop access key.txt"]
    if os.getenv("VOGELKOP_TOKEN"):
        paths.append(Path(os.environ["VOGELKOP_TOKEN"]))
    secrets = {os.getenv(k, "").encode() for k in ("GH_TOKEN", "GITHUB_TOKEN")}
    secrets.update(p.read_bytes().strip() for p in paths if p.is_file())
    secrets.discard(b"")
    marker = re.compile(rb"gh[pousr]_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{40,}|"
                        rb"-----BEGIN (?:RSA |EC |OPENSSH |ENCRYPTED )?PRIVATE KEY-----")

    def check(data):
        if any(token in data for token in secrets) or marker.search(data):
            print("SECRET GUARD: refusing to publish credential material", file=sys.stderr)
            raise SystemExit(2)

    # Include unchanged tracked content for the legacy literal-token guard.
    checked = set()
    def scan(tree):
        records = git("ls-tree", "-rz", "-l", tree).split(b"\0")
        for record in records:
            if not record:
                continue
            metadata, path = record.split(b"\t", 1)
            mode, kind, oid, size = metadata.split()
            check(path)
            if any(excluded(part) for part in Path(os.fsdecode(path)).parts):
                print("SECRET GUARD: excluded path in checkout", file=sys.stderr)
                raise SystemExit(2)
            if kind != b"blob" or oid in checked:
                continue
            checked.add(oid)
            if int(size) > LIMIT:
                raise SystemExit(3)
            check(git("cat-file", "blob", oid))

    scan(git("write-tree").strip())
    for rev in git("rev-list", base + "..HEAD").splitlines():
        check(git("log", "-1", "--format=%B", rev))
        scan(rev)


if __name__ == "__main__":
    operation, first, second = sys.argv[1:]
    if operation == "guard":
        guard(Path(first), second)
    elif operation in {"mirror", "restore"}:
        copy_tree(Path(first), Path(second), restore=operation == "restore")
    else:
        raise SystemExit("Unknown operation")
