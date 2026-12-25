#!/usr/bin/env python3
"""Simulate queue ordering from an order report; assumes all matches are pending."""
import argparse
import json
import sys
from pathlib import Path
from plan_release_queue import plan


def preview(report):
    if not isinstance(report, dict) or report.get('mode') != 'read-only merge order preview':
        raise ValueError('expected a merge order preview')
    events = report.get('eligible_merges')
    if not isinstance(events, list): raise ValueError('invalid event list')
    if any(not isinstance(e, dict) or e.get('state') != 'pending' for e in events):
        raise ValueError('all preview events must be hypothetical pending')
    simulation = plan({'evidence_complete':True,'events':events})
    return {'mode':'hypothetical all-pending queue preview', 'baseline':report.get('baseline'),
            'head':report.get('head'), 'simulation':simulation,
            'unmatched_first_parent_commits':report.get('unmatched_first_parent_commits'),
            'notice':'Hypothetical only: assumes every matched merge is pending; actual release states, pipeline results, cursor, ordering completeness and eligibility are not established. No writes or authorization.'}


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('report',type=Path);a=p.parse_args()
    try: print(json.dumps(preview(json.loads(a.report.read_text(encoding='utf8'))),indent=2));return 0
    except (ValueError,OSError,UnicodeError) as exc: print('Queue preview failed: '+str(exc),file=sys.stderr);return 1
if __name__=='__main__':sys.exit(main())
