#!/usr/bin/env python3
"""Read-only CI status summary; no polling or release actions."""
import argparse
import json
import re
import subprocess

def summarize(runs, sha):
    if any(r.get('headSha') != sha for r in runs):
        raise ValueError('unexpected head SHA')
    return {'sha': sha, 'runs': [{k:r.get(k) for k in ('databaseId','name','status','conclusion','url')} for r in runs], 'all_returned_success': bool(runs) and all(r.get('status')=='completed' and r.get('conclusion')=='success' for r in runs), 'required_checks_verified': False}

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('sha')
    p.add_argument('--repo', default='chikuwadon/nicoid-re-patches')
    a=p.parse_args()
    if not re.fullmatch(r'[0-9a-f]{40}',a.sha):
        p.error('full SHA required')
    runs=json.loads(subprocess.check_output(['gh','run','list','--repo',a.repo,'--commit',a.sha,'--limit','100','--json','databaseId,name,status,conclusion,url,headSha'],text=True,timeout=60))
    report=summarize(runs,a.sha)
    report['possibly_truncated']=len(runs)>=100
    print(json.dumps(report,indent=2))
    return 0 if report['all_returned_success'] and not report['possibly_truncated'] else 1

if __name__=='__main__':
    raise SystemExit(main())
