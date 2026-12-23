"""Static credential scan of source, reports and nested delivery artifacts."""
from pathlib import Path
from verify_current import ROOT, long_path
import argparse
import io
import json
import re
import zipfile


CREDENTIAL_PATTERNS = (
    re.compile(rb'(?<![\w-])(?:sk-(?:proj-|svcacct-)?[A-Za-z0-9_-]{24,}'
               rb'|gh[pousr]_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{40,})(?![\w-])'),
    re.compile(rb'(?<![A-Z0-9])(?:AKIA|ASIA)[A-Z0-9]{16}(?![A-Z0-9])'),
    re.compile(rb'-----BEGIN (?:RSA |EC |DSA |OPENSSH |ENCRYPTED )?PRIVATE KEY-----'),
    re.compile(rb'(?i)\b(?:api[_-]?key|access[_-]?token|client[_-]?secret|aws_secret_access_key)'
               rb'["\']?\s*[:=]\s*["\'][A-Za-z0-9+/=_-]{24,}["\']'),
)
MAX_BYTES = 64 * 1024 * 1024


def scan(paths):
    matches = []
    files = 0

    def inspect(data, label, depth=0):
        nonlocal files
        files += 1
        if any(pattern.search(data) for pattern in CREDENTIAL_PATTERNS):
            safe_label = label.encode()
            for pattern in CREDENTIAL_PATTERNS:
                safe_label = pattern.sub(b'[credential]', safe_label)
            matches.append(safe_label.decode())
        stream = io.BytesIO(data)
        if depth < 3 and zipfile.is_zipfile(stream):
            with zipfile.ZipFile(stream) as archive:
                for entry in archive.infolist():
                    if not entry.is_dir() and entry.file_size <= MAX_BYTES:
                        inspect(archive.read(entry), label + '::' + entry.filename, depth + 1)

    for path in paths:
        readable_root = long_path(path)
        if readable_root.is_dir():
            candidates = ((p, path / p.relative_to(readable_root)) for p in readable_root.rglob('*'))
        else:
            candidates = ((readable_root, path),)
        for readable, label in candidates:
            if readable.is_file() and readable.stat().st_size <= MAX_BYTES:
                inspect(readable.read_bytes(), str(label))
    return {'files_and_archive_entries': files, 'matches': matches, 'values_printed': False}


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--path', type=Path, action='append', required=True)
    parser.add_argument('--source-manifest', type=Path)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    if args.source_manifest:
        manifest = json.loads(args.source_manifest.read_text(encoding='utf-8'))
        args.path.extend(ROOT / row['path'] for row in manifest['files'])
    result = scan(args.path)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding='utf-8')
    print(json.dumps({'matches': len(result['matches']), 'files_and_archive_entries': result['files_and_archive_entries']}))
    raise SystemExit(bool(result['matches']))
