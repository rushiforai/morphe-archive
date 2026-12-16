#!/usr/bin/env python3
import hashlib,json,os,re,urllib.request
from datetime import datetime,timezone
API=os.environ.get("GITHUB_API_URL","https://api.github.com")
REPO=os.environ["GITHUB_REPOSITORY"]; TOKEN=os.environ["GITHUB_TOKEN"]; EVENT_NAME=os.environ.get("EVENT_NAME","")
EVENT_PATH=os.environ.get("GITHUB_EVENT_PATH","")
EVENT=json.load(open(EVENT_PATH)) if EVENT_PATH and os.path.getsize(EVENT_PATH)>0 else {}
BUG_FIELDS=["App name","Android package name","Morphe patch name","App version installed","Morphe patcher version","Morphe patch bundle version","APK download source and direct link","Android version","Device make and model","What happened?","What should have happened?","Steps to reproduce","Screenshot or screen recording (required)"]
FEATURE_FIELDS=["App name","Android package name","Feature requested","Why is this useful?"]
MEDIA=re.compile(r"https?://(?:github\.com/user-attachments/assets/|user-images\.githubusercontent\.com/|private-user-images\.githubusercontent\.com/|media\.githubusercontent\.com/)[^\s)]+",re.I)
def api(path,method="GET",data=None):
 raw=json.dumps(data).encode() if data is not None else None
 req=urllib.request.Request(API.rstrip("/")+"/repos/"+REPO+path,data=raw,method=method,headers={"Authorization":"Bearer "+TOKEN,"Accept":"application/vnd.github+json","Content-Type":"application/json","User-Agent":"morphe-issue-bot"})
 with urllib.request.urlopen(req,timeout=25) as r:
  raw=r.read(); return json.loads(raw) if raw else {}
def section(body,name):
 m=re.search(r"(?ims)^###\s+"+re.escape(name)+r"\s*\n(.*?)(?=^###\s+|\Z)",body or "")
 if not m:return ""
 v=m.group(1).strip(); return "" if v.lower() in {"_no response_","n/a","none"} else v
def pkg(body):return section(body,"Android package name").strip().lower()
def patch(body):return re.sub(r"\s+"," ",section(body,"Morphe patch name")).strip().lower()
def missing(body,fields=BUG_FIELDS):
 out=[x for x in fields if not section(body,x)]
 if fields==BUG_FIELDS:
  source=section(body,"APK download source and direct link")
  if source and not re.search(r"https?://\S+",source):out.append("A direct URL to the APK source")
  evidence=section(body,"Screenshot or screen recording (required)")
  if not MEDIA.search(body or ""):out.append("A GitHub screenshot/video attachment URL")
 return list(dict.fromkeys(out))
def labels(issue,add=(),remove=()):
 old=[x["name"] for x in issue.get("labels",[])]; new=list(dict.fromkeys([x for x in old if x not in remove]+list(add)))
 if old!=new:api(f"/issues/{issue['number']}","PATCH",{"labels":new})
def comment(n,text):api(f"/issues/{n}/comments","POST",{"body":text})
def kind(issue):
 names={x["name"].lower() for x in issue.get("labels",[])}; title=issue.get("title","").lower()
 if "bug" in names or title.startswith("bug:"):return "bug"
 if "enhancement" in names or title.startswith("feat:"):return "feature"
 if "app-update" in names:return "app-update"
 return "other"
def handle(issue):
 t=kind(issue)
 if t in {"other","app-update"}:return
 if t=="feature":
  body=issue.get("body","")
  app=section(body,"App name"); request=section(body,"Feature requested")
  if app and request:
   title="feat: "+app+" — "+request.splitlines()[0][:70]
   if issue.get("title")!=title:api(f"/issues/{issue['number']}","PATCH",{"title":title})
  absent=missing(body,FEATURE_FIELDS)
  if absent:
   labels(issue,["question"],[])
   key=hashlib.sha256("\n".join(absent).encode()).hexdigest()[:12]; marker="<!-- morphe-issue-bot:missing:"+key+" -->"
   comments=api(f"/issues/{issue['number']}/comments?per_page=100")
   if not any(marker in x.get("body","") for x in comments):
    comment(issue["number"],"Please edit this feature request and add the missing information:\n\n"+"\n".join("- "+x for x in absent)+"\n\n"+marker)
  else:
   labels(issue,[],["question"])
  return
 labels(issue,[],[])
 app=section(issue.get("body",""),"App name"); package=pkg(issue.get("body","")); patch_name=patch(issue.get("body",""))
 if app and package and patch_name:
  title="bug: "+app+" — "+patch_name+" ("+package+")"
  if issue.get("title")!=title:api(f"/issues/{issue['number']}","PATCH",{"title":title})
 absent=missing(issue.get("body",""))
 if absent:
  labels(issue,["question"],[])
  key=hashlib.sha256("\n".join(absent).encode()).hexdigest()[:12]; marker=f"<!-- morphe-issue-bot:missing:{key} -->"
  comments=api(f"/issues/{issue['number']}/comments?per_page=100")
  if not any(marker in x.get("body","") for x in comments):
   comment(issue["number"],"Please edit this report and add the missing required information:\n\n"+"\n".join("- "+x for x in absent)+"\n\nIf still incomplete after 7 days, it will be closed automatically.\n\n"+marker)
 else:labels(issue,[],["question"])
 p,pt=pkg(issue.get("body","")),patch(issue.get("body",""))
 if p and pt:
  all_issues=api("/issues?state=all&per_page=100&sort=updated&direction=desc")
  dup=[x for x in all_issues if x["number"]!=issue["number"] and "pull_request" not in x and pkg(x.get("body",""))==p and patch(x.get("body",""))==pt][:3]
  comments=api(f"/issues/{issue['number']}/comments?per_page=100")
  if dup and not any("morphe-issue-bot:duplicate-suggestion" in x.get("body","") for x in comments):
   links="\n".join(f"- #{x['number']}: {x['title']} — {x['html_url']}" for x in dup)
   comment(issue["number"],"Possible duplicates for the same app and patch:\n\n"+links+"\n\nIf one is the same problem, reply /duplicate #NUMBER. Similarity alone never closes an issue.\n\n<!-- morphe-issue-bot:duplicate-suggestion -->")
def confirm(issue,c):
 m=re.fullmatch(r"/duplicate\s+#?(\d+)",c.get("body","").strip(),re.I)
 if not m or c.get("user",{}).get("login")!=issue.get("user",{}).get("login"):return
 n=int(m.group(1))
 if n==issue["number"]:return
 target=api(f"/issues/{n}")
 if pkg(issue.get("body",""))!=pkg(target.get("body","")) or patch(issue.get("body",""))!=patch(target.get("body","")):return
 comment(issue["number"],f"Duplicate confirmed. Continue in #{n}: {target['html_url']}")
 api(f"/issues/{issue['number']}","PATCH",{"state":"closed","state_reason":"duplicate"})
 latest=api(f"/issues/{issue['number']}")
 labels(latest,["duplicate"],["question"])
def confirm_reactions():
 for issue in api("/issues?state=open&per_page=100"):
  if "pull_request" in issue or kind(issue)!="bug":continue
  for item in api(f"/issues/{issue['number']}/comments?per_page=100"):
   if "morphe-issue-bot:duplicate-suggestion" not in item.get("body",""):continue
   reactions=api(f"/issues/comments/{item['id']}/reactions")
   reporter=issue.get("user",{}).get("login")
   if any(r.get("content")=="+1" and r.get("user",{}).get("login")==reporter for r in reactions):
    matches=re.findall(r"(?m)^- #([0-9]+):",item.get("body",""))
    if matches:confirm(issue,{"body":"/duplicate #"+matches[0],"user":{"login":reporter}})
    break
def reconcile_existing():
 for issue in api("/issues?state=open&per_page=100"):
  if "pull_request" not in issue and kind(issue) in {"bug","feature"}:handle(issue)
def stale():
 reconcile_existing()
 confirm_reactions()
 for issue in api("/issues?state=open&labels=question&per_page=100"):
  if "pull_request" in issue or kind(issue)!="bug" or not missing(issue.get("body","")):continue
  updated=datetime.fromisoformat(issue["updated_at"].replace("Z","+00:00"))
  if (datetime.now(timezone.utc)-updated).total_seconds()<604800:continue
  comment(issue["number"],"Closing because the required information was not added within 7 days. Submit a complete report if you still need help.")
  api(f"/issues/{issue['number']}","PATCH",{"state":"closed","state_reason":"not_planned"})
  latest=api(f"/issues/{issue['number']}")
  labels(latest,[],["question"])
def main():
 if EVENT_NAME in {"schedule","workflow_dispatch"}:stale();return
 if EVENT_NAME=="issues":
  i=EVENT["issue"]
  if EVENT.get("action")=="closed":
   labels(i,[],["question"])
  elif EVENT.get("action") in {"opened","edited","reopened"}:handle(i)
 elif EVENT_NAME=="issue_comment":
  i=EVENT["issue"];c=EVENT["comment"]
  if c.get("user",{}).get("login")==i.get("user",{}).get("login"):confirm(i,c)
if __name__=="__main__":main()
