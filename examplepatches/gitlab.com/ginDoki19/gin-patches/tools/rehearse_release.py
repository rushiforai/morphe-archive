#!/usr/bin/env python3
"""Rehearse release checks with live public observations. Never writes or publishes."""
import argparse
import hashlib
import json
import sys
from pathlib import Path
from zipfile import BadZipFile, ZipFile
import inspect_gitlab_release
import plan_release
import simulate_publication
from prepare_release_metadata import bundle_version

PROJECT_URL = 'https://gitlab.com/api/v4/projects/ginDoki19%2Fgin-patches'


def rehearse(bundle, ref='HEAD'):
    plan = plan_release.make_plan(ref)
    version = plan['next_version']
    if not version:
        raise ValueError('No version is planned; nothing to rehearse')
    if plan['tag_already_exists']:
        raise ValueError('Planned tag already exists; stopping')
    path = Path(bundle)
    if path.name != f'patches-{version}.mpp':
        raise ValueError('Preview filename does not match planned version')
    if bundle_version(path) != version:
        raise ValueError('Preview manifest does not match planned version')
    with ZipFile(path) as z:
        if z.testzip() is not None:
            raise ValueError('Preview bundle failed ZIP integrity check')
    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    live = inspect_gitlab_release.inspect(version)
    if live['metadata']['version'] != plan['base_tag'][1:]:
        raise ValueError('Live metadata and planning base tag disagree; stop and investigate')
    ancestry = plan_release.git('merge-base', '--is-ancestor', live['main_head'], plan['head'], check=False)
    if ancestry.returncode != 0:
        raise ValueError('Live main is not an ancestor of this preview; synchronize and replan')
    url = PROJECT_URL + f'/packages/generic/gin-patches/{version}/patches-{version}.mpp'
    release = live['release']
    if release['status'] == 'present':
        matches = [a['url'] for a in release['asset_links'] if a['name'] == f'patches-{version}.mpp']
        if len(matches) != 1:
            raise ValueError('Existing release does not have one matching asset; stop')
        release = {'status': 'present', 'commit': release['commit'], 'package_url': matches[0]}
    # A future merge may have a different commit SHA. These values are hypothetical,
    # not evidence that a main pipeline passed or that release authorization exists.
    scenario = {'version': version, 'commit': plan['head'], 'main_head': plan['head'],
                'bundle_sha256': digest, 'package_url': url,
                'pipeline_succeeded': True, 'release_trigger_approved': True,
                'package': live['package'], 'tag': live['tag'], 'release': release,
                'metadata': {'status': 'present', 'version': live['metadata']['version'],
                             'package_url': live['metadata']['download_url']}}
    decisions = simulate_publication.simulate(scenario)
    return {'mode': 'rehearsal-only', 'version': version, 'preview_commit': plan['head'],
            'actual_main_head_observed': live['main_head'],
            'hypothesis': 'Assumes preview commit becomes main and checks pass; a real merge may have a different SHA.',
            'preview_bundle_sha256': digest, 'baseline_tag': plan['base_tag'],
            'observed_resources': {'tag': live['tag'], 'release': live['release'],
                                   'package': live['package'], 'metadata': live['metadata']},
            'hypothetical_actions': decisions['actions'],
            'notice': 'No authorization granted and no package, tag, release, metadata or push performed. Live state can change.'}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--bundle', required=True, help='Local preview bundle matching the planned version')
    p.add_argument('--ref', default='HEAD', help='Preview commit (default HEAD)')
    args = p.parse_args()
    try:
        print(json.dumps(rehearse(args.bundle, args.ref), indent=2))
        return 0
    except (ValueError, OSError, BadZipFile, KeyError, TypeError) as exc:
        print('Rehearsal stopped: ' + str(exc), file=sys.stderr)
        return 1


if __name__ == '__main__':
    sys.exit(main())
