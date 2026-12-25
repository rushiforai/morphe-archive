#!/usr/bin/env python3
"""Release only the merge result of a same-project dev-to-main MR."""
import json,os,re,sys
from urllib.error import HTTPError,URLError
from urllib.request import Request,build_opener,HTTPRedirectHandler
from urllib.parse import urlencode
API='https://gitlab.com/api/v4';PROJECT=89958166
SHA=re.compile(r'[a-f0-9]{40}\Z')
class NoRedirect(HTTPRedirectHandler):
 def redirect_request(self,*args):raise ValueError('Unexpected redirect')
def matches(records,sha,source,target):
 if not SHA.fullmatch(sha) or not isinstance(records,list):raise ValueError('Invalid MR evidence')
 found=[]
 for r in records:
  if not isinstance(r,dict):raise ValueError('Invalid MR record')
  if r.get('state')!='merged' or r.get('source_branch')!=source or r.get('target_branch')!=target or r.get('source_project_id')!=PROJECT or r.get('target_project_id')!=PROJECT:continue
  merged=r.get('merge_commit_sha');result=merged if merged is not None else r.get('squash_commit_sha')
  if result==sha:
   if type(r.get('iid')) is not int or r['iid']<1:raise ValueError('Invalid MR ID')
   found.append(r['iid'])
 if len(found)>1:raise ValueError('Ambiguous merge request')
 return found[0] if found else None

def fetch(token,source,target):
 out=[]
 for page in range(1,101):
  qs=urlencode({'state':'merged','scope':'all','source_branch':source,'target_branch':target,'per_page':100,'page':page})
  req=Request(f'{API}/projects/{PROJECT}/merge_requests?{qs}',headers={'JOB-TOKEN':token,'Accept':'application/json'})
  with build_opener(NoRedirect()).open(req,timeout=30) as r:
   data=r.read(2_000_001);nxt=r.headers.get('X-Next-Page')
   if len(data)>2_000_000 or nxt is None:raise ValueError('Incomplete MR response')
   part=json.loads(data)
   if not isinstance(part,list):raise ValueError('Invalid MR response')
   out.extend(part)
   if nxt=='':return out
   if nxt!=str(page+1):raise ValueError('Invalid pagination')
 raise ValueError('MR pagination limit')

def run(env):
 target=env.get('CI_COMMIT_BRANCH');source={'main':'dev','integration/main':'integration/dev'}.get(target)
 if env.get('CI_API_V4_URL')!=API or env.get('CI_PROJECT_ID')!=str(PROJECT) or env.get('CI_COMMIT_REF_PROTECTED')!='true' or env.get('CI_PIPELINE_SOURCE')!='push' or not source or not env.get('CI_JOB_TOKEN'):raise ValueError('Unexpected release context')
 return matches(fetch(env['CI_JOB_TOKEN'],source,target),env.get('CI_COMMIT_SHA',''),source,target)
if __name__=='__main__':
 try:
  iid=run(os.environ)
  if iid is None:print('Not an eligible dev-to-main merge; no release.');sys.exit(10)
  print(f'Eligible merged request !{iid}')
 except (ValueError,OSError,UnicodeError,URLError,HTTPError) as e:print('Merge check failed: '+type(e).__name__,file=sys.stderr);sys.exit(1)
