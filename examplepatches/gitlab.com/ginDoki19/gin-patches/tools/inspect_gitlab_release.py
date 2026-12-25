#!/usr/bin/env python3
"""Read public Gin Patches release state. Never sends credentials or modifies GitLab."""
import argparse
import hashlib
import json
import re
import sys
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

API = 'https://gitlab.com/api/v4/projects/89958166'
METADATA = API + '/repository/files/patches-bundle.json/raw?ref=main'
VERSION = re.compile(r'(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\Z')
MAX_BYTES = 64 * 1024 * 1024


def fetch(url, absent_ok=False):
    request = Request(url, headers={'User-Agent': 'gin-patches-release-inspector/1.0', 'Accept': '*/*'})
    try:
        with urlopen(request, timeout=30) as response:
            body = response.read(MAX_BYTES + 1)
            if len(body) > MAX_BYTES:
                raise ValueError('Response exceeds 64 MiB; stopped')
            return body
    except HTTPError as e:
        if absent_ok and e.code == 404:
            return None
        raise ValueError(f'GitLab returned HTTP {e.code}; state cannot be verified') from e
    except (URLError, TimeoutError, OSError) as e:
        raise ValueError('Could not reach GitLab; state cannot be verified') from e


def read_json(url, absent_ok=False):
    raw = fetch(url, absent_ok=absent_ok)
    if raw is None:
        return None
    try:
        result = json.loads(raw.decode('utf-8'))
    except (ValueError, UnicodeError) as e:
        raise ValueError('GitLab response was not valid JSON') from e
    if not isinstance(result, dict):
        raise ValueError('GitLab response was not a JSON object')
    return result


def inspect(version):
    if not VERSION.fullmatch(version):
        raise ValueError('version must be a stable MAJOR.MINOR.PATCH version')
    project = read_json(API)
    if project.get('id') != 89958166 or project.get('path_with_namespace', '').lower() != 'gindoki19/gin-patches' or project.get('visibility') != 'public':
        raise ValueError('Public project identity could not be verified; stopping')
    branch = read_json(API + '/repository/branches/main')
    main_sha = branch.get('commit', {}).get('id')
    if not isinstance(main_sha, str) or not re.fullmatch('[0-9a-f]{40}', main_sha):
        raise ValueError('Could not verify main commit')
    metadata = read_json(METADATA)
    if not isinstance(metadata.get('version'), str) or not isinstance(metadata.get('download_url'), str):
        raise ValueError('Source metadata is missing version or download URL')
    tag = read_json(API + '/repository/tags/v' + version, absent_ok=True)
    if tag is not None:
        tag_sha = tag.get('commit', {}).get('id')
        if tag.get('name') != 'v' + version or not isinstance(tag_sha, str) or not re.fullmatch('[0-9a-f]{40}', tag_sha):
            raise ValueError('Tag response could not be verified')
        tag_result = {'status': 'present', 'commit': tag_sha}
    else:
        tag_result = {'status': 'absent'}
    release = read_json(API + '/releases/v' + version, absent_ok=True)
    if release is not None:
        release_sha = release.get('commit', {}).get('id')
        links = release.get('assets', {}).get('links')
        if release.get('tag_name') != 'v' + version or not isinstance(release_sha, str) or not re.fullmatch('[0-9a-f]{40}', release_sha) or not isinstance(links, list):
            raise ValueError('Release response could not be verified')
        release_result = {'status': 'present', 'commit': release_sha,
                          'asset_links': [{'name': x.get('name'), 'url': x.get('url')} for x in links if isinstance(x, dict)]}
    else:
        release_result = {'status': 'absent'}
    package_url = API + f'/packages/generic/gin-patches/{version}/patches-{version}.mpp'
    payload = fetch(package_url, absent_ok=True)
    package_result = {'status': 'absent'} if payload is None else {
        'status': 'present', 'sha256': hashlib.sha256(payload).hexdigest(), 'bytes': len(payload)}
    return {'mode': 'read-only', 'project': project['path_with_namespace'], 'main_head': main_sha,
            'version_checked': version, 'tag': tag_result, 'release': release_result,
            'package': package_result,
            'metadata': {'version': metadata['version'], 'download_url': metadata['download_url']},
            'notice': 'Point-in-time observations only. No release, upload, tag, commit or push performed.'}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--version', required=True, help='Stable version to inspect, for example 0.1.1')
    args = parser.parse_args()
    try:
        print(json.dumps(inspect(args.version), indent=2))
        return 0
    except (ValueError, TypeError, AttributeError) as e:
        print('Inspection stopped: ' + str(e), file=sys.stderr)
        return 1


if __name__ == '__main__':
    sys.exit(main())
