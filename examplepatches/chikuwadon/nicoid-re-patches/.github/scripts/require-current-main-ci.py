"""Read-only publication preflight. Never dispatch a workflow or write to GitHub."""
import json
import os
import re
import subprocess

WORKFLOWS=('verify-main.yml','verify-release-mpp.yml','codeql-advanced.yml','dependency-submission.yml')
REPOSITORY='chikuwadon/nicoid-re-patches'

def verify(env,read):
    sha=env.get('GITHUB_SHA','')
    if env.get('GITHUB_REF')!='refs/heads/main' or env.get('GITHUB_EVENT_NAME')!='workflow_dispatch' or env.get('GITHUB_REPOSITORY')!=REPOSITORY or not re.fullmatch('[0-9a-f]{40}',sha):
        raise ValueError('A manual main-branch release on the reviewed repository and SHA is required')
    for workflow in WORKFLOWS:
        path=f'repos/{REPOSITORY}/actions/workflows/{workflow}/runs?branch=main&event=push&head_sha={sha}&per_page=1'
        # The newest matching run must itself have completed successfully. Do not
        # filter successes first: a newer failure/cancellation must block release.
        rows=read(path)['workflow_runs']
        if len(rows)!=1 or not all(rows[0].get(k)==v for k,v in {
            'head_branch':'main','head_sha':sha,'event':'push',
            'status':'completed','conclusion':'success'}.items()):
            raise ValueError(f'No current successful main push match: {workflow}')

if __name__=='__main__':
    verify(os.environ,lambda path: json.loads(subprocess.run(['gh','api',path],check=True,capture_output=True,text=True).stdout))
