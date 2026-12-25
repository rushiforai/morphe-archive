#!/usr/bin/env python3
"""Prepare release metadata locally. This tool never uploads or publishes files."""
import argparse
import datetime as dt
import json
import re
import sys
from pathlib import Path
from urllib.parse import urlsplit, unquote
from zipfile import ZipFile, BadZipFile

VERSION = re.compile(r"(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)(?:-[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?(?:\+[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?\Z")


def bundle_version(path):
    with ZipFile(path) as archive:
        raw = archive.read('META-INF/MANIFEST.MF').decode('utf-8')
    # A manifest continuation begins with one space. Only use main attributes.
    main = raw.replace('\r\n', '\n').split('\n\n', 1)[0].replace('\n ', '')
    values = [line[9:] for line in main.splitlines() if line.startswith('Version: ')]
    if len(values) != 1 or not VERSION.fullmatch(values[0]):
        raise ValueError('Bundle must contain exactly one valid Version manifest attribute')
    return values[0]


def prepare(bundle, url, description, created_at):
    path = Path(bundle)
    version = bundle_version(path)
    if path.name != f'patches-{version}.mpp':
        raise ValueError('Bundle filename must match its manifest version (patches-VERSION.mpp)')
    u = urlsplit(url)
    if u.scheme != 'https' or u.hostname != 'gitlab.com' or u.username or u.password or u.port not in (None, 443) or u.query or u.fragment:
        raise ValueError('Download URL must be an HTTPS gitlab.com URL without credentials, query or fragment')
    expected_tail = f'/-/releases/v{version}/downloads/{path.name}'
    decoded_path = unquote(u.path)
    release_url = (decoded_path.endswith(expected_tail) and
                   len(decoded_path[:-len(expected_tail)].strip('/').split('/')) >= 2)
    package_url = re.fullmatch(
        rf'/api/v4/projects/[^/]+(?:/[^/]+)+/packages/generic/[^/]+/{re.escape(version)}/{re.escape(path.name)}',
        decoded_path,
    ) is not None
    if not (release_url or package_url):
        raise ValueError('Download URL must match the versioned GitLab release asset or generic package file')
    try:
        timestamp = dt.datetime.fromisoformat(created_at.replace('Z', '+00:00'))
    except ValueError as exc:
        raise ValueError('created_at must be an ISO 8601 date and time') from exc
    if timestamp.tzinfo is None or timestamp.utcoffset() is None:
        raise ValueError('created_at must include a timezone, such as Z')
    if not description.strip():
        raise ValueError('Release description must not be empty')
    return {'created_at': timestamp.astimezone(dt.timezone.utc).replace(tzinfo=None).isoformat(timespec='seconds'),
            'description': description, 'download_url': url, 'signature_download_url': '', 'version': version}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--bundle', required=True, help='Local compiled .mpp file')
    parser.add_argument('--download-url', required=True, help='GitLab permanent release asset URL')
    parser.add_argument('--created-at', required=True, help='Release time in ISO 8601 with timezone')
    parser.add_argument('--notes', required=True, help='UTF-8 release notes file')
    args = parser.parse_args()
    try:
        data = prepare(args.bundle, args.download_url, Path(args.notes).read_text(encoding='utf-8'), args.created_at)
    except (OSError, KeyError, ValueError, UnicodeError, BadZipFile) as exc:
        print(f'Error: {exc}', file=sys.stderr)
        return 1
    print(json.dumps(data, ensure_ascii=False, indent=2))
    return 0


if __name__ == '__main__':
    sys.exit(main())
