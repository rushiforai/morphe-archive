#!/usr/bin/env python3
"""Read-only static compatibility reconnaissance for official Opera APK inputs.

Reports aggregate string-pool and resource-layout evidence, not patch execution,
ART verification or runtime compatibility. No proprietary DEX bytes are exported.
"""
import argparse
import gzip
import hashlib
import io
import json
import re
import struct
import zipfile
from pathlib import Path

EXACT = (
    'SELECT * FROM partner_data', 'SELECT * FROM partner_tree LIMIT 1',
    'SELECT * FROM domain_data',
    'com.opera.android.ads.liftoff.LiftoffAdsModuleImpl',
    'com.opera.android.ads.mintegral.MintegralAdsModuleImpl',
    'com.opera.android.ads.pangle.PangleAdsModuleImpl',
    # Required by the Stable save sheet. A string reference alone cannot prove a match.
    'Lcom/opera/android/downloads/DownloadItem;',
    'Lcom/opera/android/downloads/DownloadManagerObserver;',
)
HOSTS = ('app-measurement.com', 'googleadservices.com', 'doubleclick.net',
         'google-analytics.com', 'api.leanplum.com', 'pangle.io',
         'ads.vungle.com', 'appsflyersdk.com', 'crashlytics.com')
LIMIT = 16 * 1024 * 1024


def dex_strings(dex):
    """Yield raw string_data_item payloads; markers are all ASCII.

    Check bounds, reject unsupported compact DEX instead of pretending to scan it.
    A string-pool hit does not imply a const-string instruction or method match.
    """
    if len(dex) < 112 or not re.fullmatch(rb'dex\n\d{3}\x00', dex[:8]):
        raise ValueError('not a standard DEX header')
    file_size, header_size, endian = struct.unpack_from('<III', dex, 32)
    if file_size != len(dex) or header_size != 112 or endian != 0x12345678:
        raise ValueError('unsupported DEX layout')
    count, offset = struct.unpack_from('<II', dex, 56)
    if count and (offset < header_size or offset + count * 4 > len(dex)):
        raise ValueError('invalid string ID table')
    for index in range(count):
        pos, = struct.unpack_from('<I', dex, offset + 4 * index)
        if not header_size <= pos < len(dex):
            raise ValueError('invalid string data offset')
        for _ in range(5):
            if pos >= len(dex):
                raise ValueError('truncated ULEB128')
            byte = dex[pos]; pos += 1
            if not byte & 128:
                break
        else:
            raise ValueError('invalid ULEB128')
        end = dex.find(b'\0', pos)
        if end < 0:
            raise ValueError('unterminated DEX string')
        yield dex[pos:end]


def bounded_read(z, entry):
    if z.getinfo(entry).file_size > LIMIT:
        raise ValueError('resource exceeds analysis limit')
    return z.read(entry)


def inspect(path):
    path = Path(path)
    with path.open('rb') as stream:
        digest = hashlib.file_digest(stream, 'sha256').hexdigest()
    result = {'filename': path.name, 'sha256': digest,
              'dex_count': 0, 'exact_string_pool_hits': dict.fromkeys(EXACT, 0),
              'tracker_string_pool_hits': dict.fromkeys(HOSTS, 0),
              'abp_assets': 0, 'pure_allow_candidates': 0, 'gx_top_sites_files': 0,
              'gx_top_sites_entries': 0, 'gx_sponsored_candidates': 0,
              'resource_errors': []}
    exact = {x.encode(): x for x in EXACT}
    hosts = {x.encode(): x for x in HOSTS}
    with zipfile.ZipFile(path) as z:
        names = z.namelist()
        if len(names) != len(set(names)):
            raise ValueError('duplicate APK entry names')
        if 'AndroidManifest.xml' not in names:
            raise ValueError('missing AndroidManifest.xml')
        result['native_abis'] = sorted({x.split('/')[1] for x in names if re.fullmatch(r'lib/[^/]+/[^/]+\.so', x)})
        for entry in names:
            if re.fullmatch(r'classes(?:[2-9]|[1-9]\d+)?\.dex', entry):
                result['dex_count'] += 1
                for raw in dex_strings(z.read(entry)):
                    if raw in exact:
                        result['exact_string_pool_hits'][exact[raw]] += 1
                    for marker, label in hosts.items():
                        if marker in raw:
                            result['tracker_string_pool_hits'][label] += 1
            elif entry.startswith('assets/abp_files/op/') and not entry.endswith('/'):
                result['abp_assets'] += 1
                try:
                    data = bounded_read(z, entry)
                    if data.startswith(b'\x1f\x8b'):
                        with gzip.GzipFile(fileobj=io.BytesIO(data)) as gz:
                            data = gz.read(LIMIT + 1)
                        if len(data) > LIMIT:
                            raise ValueError('gzip exceeds analysis limit')
                    decoded = data.decode('utf-8')
                    if any(x in decoded for x in ('DOCUMENT =', 'WHITE.PLAIN', 'WHITE.GLOB')) and 'BLACK' not in decoded:
                        result['pure_allow_candidates'] += 1
                except (ValueError, OSError, EOFError) as exc:
                    result['resource_errors'].append({'kind': 'abp', 'error': type(exc).__name__})
            elif entry.startswith('assets/preloadedTopSites/') and entry.endswith('.json'):
                result['gx_top_sites_files'] += 1
                try:
                    items = json.loads(bounded_read(z, entry))
                    if not isinstance(items, list) or not all(isinstance(x, dict) and isinstance(x.get('url'), str) for x in items):
                        raise ValueError('unexpected top sites schema')
                    result['gx_top_sites_entries'] += len(items)
                    result['gx_sponsored_candidates'] += sum('realUrl' in x or x['url'].startswith('https://operagx.gg/') or bool(re.search(r'[?&]tag=operagx', x['url'])) for x in items)
                except (ValueError, OSError, EOFError) as exc:
                    result['resource_errors'].append({'kind': 'gx_top_sites', 'error': type(exc).__name__})
    if result['dex_count'] == 0:
        raise ValueError('APK has no standard DEX entries')
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk', nargs='+', type=Path)
    args = parser.parse_args()
    print(json.dumps([inspect(apk) for apk in args.apk], indent=2))


if __name__ == '__main__':
    main()
