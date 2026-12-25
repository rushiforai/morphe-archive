#!/usr/bin/env python3
"""Plan a hypothetical ordered release queue from supplied snapshots. No GitLab writes."""
import argparse
import json
import re
import sys
from pathlib import Path

SHA = re.compile(r'[a-f0-9]{40}\Z')
HASH = re.compile(r'[a-f0-9]{64}\Z')
VERSION = re.compile(r'(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\Z')


def version(s):
    if not isinstance(s, str) or not VERSION.fullmatch(s):
        raise ValueError('invalid stable version')
    return tuple(map(int, s.split('.')))


def validate(snapshot):
    if not isinstance(snapshot, dict) or snapshot.get('evidence_complete') is not True:
        raise ValueError('complete trusted evidence is required')
    events = snapshot.get('events')
    if not isinstance(events, list): raise ValueError('events must be a list')
    seen_iids = set(); seen_commits = set(); prev_seq = 0; prev_version = None
    pending_seen = False
    for e in events:
        if not isinstance(e, dict): raise ValueError('invalid event')
        iid, seq, sha = e.get('iid'), e.get('sequence'), e.get('merge_commit')
        if type(iid) is not int or iid < 1 or iid in seen_iids: raise ValueError('duplicate or invalid MR IID')
        if type(seq) is not int or seq <= prev_seq: raise ValueError('events must have unique increasing sequence')
        if not isinstance(sha, str) or not SHA.fullmatch(sha) or sha in seen_commits: raise ValueError('duplicate or invalid merge commit')
        seen_iids.add(iid); seen_commits.add(sha); prev_seq = seq
        if e.get('eligible') is not True: raise ValueError('all queue events must be verified eligible')
        state = e.get('state')
        if state not in ('pending', 'prepared', 'partial', 'complete', 'conflict'):
            raise ValueError('invalid release state')
        if pending_seen and state != 'pending':
            raise ValueError('later release started before earlier release finished')
        if state == 'pending':
            pending_seen = True
            if e.get('version') is not None or e.get('bundle_sha256') is not None:
                raise ValueError('pending event must not have a prepared artifact')
            continue
        if state in ('prepared', 'partial', 'conflict'):
            pending_seen = True
        v = version(e.get('version'))
        if prev_version is not None and v <= prev_version: raise ValueError('versions must increase')
        prev_version = v
        if not isinstance(e.get('bundle_sha256'), str) or not HASH.fullmatch(e['bundle_sha256']):
            raise ValueError('prepared event requires preserved bundle hash')
        if not isinstance(e.get('prepared_commit'), str) or not SHA.fullmatch(e['prepared_commit']):
            raise ValueError('prepared event requires preserved commit')
    return events


def plan(snapshot):
    events = validate(snapshot)
    for e in events:
        state = e['state']
        if state == 'complete': continue
        if state == 'conflict': action = 'stop_for_manual_investigation'
        elif state == 'partial': action = 'reconcile_existing_release_before_resuming'
        elif state == 'prepared': action = 'verify_preserved_candidate_before_resuming'
        else: action = 'prepare_oldest_pending_merge'
        return {'mode': 'fixture-only queue simulation', 'action': action, 'merge_request_iid': e['iid'],
                'merge_commit': e['merge_commit'], 'blocked_later_events': len(events) - events.index(e) - 1,
                'notice': 'Supplied snapshots and completeness are not independently verified. No queue, lock, release or GitLab write was created.'}
    return {'mode': 'fixture-only queue simulation', 'action': 'nothing_pending',
            'notice': 'Supplied snapshots and completeness are not independently verified. No queue, lock, release or GitLab write was created.'}


def main():
    p=argparse.ArgumentParser(description=__doc__); p.add_argument('snapshot', type=Path); a=p.parse_args()
    try:
        print(json.dumps(plan(json.loads(a.snapshot.read_text(encoding='utf-8'))), indent=2)); return 0
    except (ValueError, OSError, UnicodeError) as exc:
        print('Queue simulation failed: '+str(exc), file=sys.stderr); return 1

if __name__ == '__main__': sys.exit(main())
