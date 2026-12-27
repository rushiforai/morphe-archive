"""Generate (never publish) metadata after verifying the exact release-note contract."""
import argparse,hashlib,json,re
from datetime import datetime,timezone
from pathlib import Path
from zoneinfo import ZoneInfo
p=argparse.ArgumentParser(description=__doc__);p.add_argument("--output",required=True,type=Path);p.add_argument("--dry",action="store_true");a=p.parse_args()
release=Path("porting/revisions/v2.6.4-release");notes_path=Path(".github/release-notes/v2.6.4.md")
contract=json.loads((release/"notes-contract.json").read_text())
assert contract.keys()=={"date","sha256","lines","publication_authorized"}
assert contract["publication_authorized"] is True or a.dry, "Unapproved notes"
assert re.fullmatch(r"[0-9]{4}-[0-9]{2}-[0-9]{2}",contract["date"])
assert a.dry or datetime.now(ZoneInfo("Asia/Tokyo")).date().isoformat()==contract["date"], "Approval date changed"
notes=notes_path.read_bytes()
assert hashlib.sha256(notes).hexdigest()==contract["sha256"]
text=notes.decode("utf-8")
assert text.startswith("## v2.6.4 ("+contract["date"]+")\n")
assert text.count("- nicoid:")==contract["lines"]
assert Path("CHANGELOG.md").read_bytes().startswith(notes+b"\n")
base="2.6.3";v="2.6.4";url="https://github.com/chikuwadon/nicoid-re-patches/releases/download/"
lm,bm=[json.loads(Path(f).read_text()) for f in ("patches-list.json","patches-bundle.json")]
assert lm["version"]==bm["version"]==base and bm["download_url"]==url+f"v{base}/patches-{base}.mpp"
assert len(lm["patches"])==1 and lm["patches"][0]["name"]=="nicoid Re"
assert any(x["packageName"]=="com.sauzask.nicoid" and x["apkFileType"]=="APK" and any(t["version"]=="6.49" for t in x["targets"]) for x in lm["patches"][0]["compatiblePackages"])
lm["version"]=bm["version"]=v;bm["description"]=text.strip();bm["download_url"]=url+f"v{v}/patches-{v}.mpp";bm["created_at"]=datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")
a.output.mkdir()
for f,x in [("patches-list.json",lm),("patches-bundle.json",bm)]:(a.output/f).write_text(json.dumps(x,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
