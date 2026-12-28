"""Verify actual changed load/select/row entry and unchanged reload paths from smali.
Paths are complete e/e/a directories or the small lane output (fallback unchanged owners
to baseline only when --lane is explicitly used). Compatible with assembled disassembly."""
import argparse,re
from pathlib import Path
def method(root,o,sig):
    s=(root/(o+'.smali')).read_text()
    m=re.findall(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',s,re.M)
    assert len(m)==1,(o,sig);return m[0]
def inv(s):return re.findall(r'^    invoke-\S+ \{.*?\}, (\S+)',s,re.M)
def instr(s):return [l.strip() for l in s.splitlines() if l.startswith('    ') and not l.startswith('    .') and not l.startswith('    #') and l.strip()]
def ordered(s,*tokens):
    x=-1
    for tok in tokens:
        x=s.index(tok,x+1)
    return True
KEY='Le/e/a/NicoRepoPrefs265;'
F='FollowFeed';R='FollowFeed$Rows'
LOAD='load(Landroid/app/Activity;)V'
SELECT='select(Landroid/app/Activity;Le/e/a/FollowFeed$State;I)V'
ROW='getView(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;'
def test(base,cand,lane):
    def c(o,sig):return method(base if lane and not (cand/(o+'.smali')).is_file() else cand,o,sig)
    def b(o,sig):return method(base,o,sig)
    load=c(F,LOAD);sel=c(F,SELECT);row=c(R,ROW)
    assert inv(b(F,LOAD))==[i for i in inv(load) if KEY not in i]
    assert inv(b(F,SELECT))==[i for i in inv(sel) if KEY not in i]
    assert inv(b(R,ROW))==inv(row)
    assert [i for i in inv(load) if KEY in i]==[KEY+'->restore(Landroid/content/Context;)I']
    assert [i for i in inv(sel) if KEY in i]==[KEY+'->save(Landroid/content/Context;I)V']
    # Exact register-chain for first request. restore precedes putting root into matching
    # cache position; no select(saved) call, no initial request for wrong default tab.
    assert re.search(r'invoke-static \{p0\}, '+KEY+r'->restore\(Landroid/content/Context;\)I\s+move-result v7\s+iput v7, v0, Le/e/a/FollowFeed\$State;->filter:I\s+aput-object v0, v6, v7', load)
    assert re.search(r'iget v8, v0, Le/e/a/FollowFeed\$State;->filter:I\s+iput v8, v6, Le/e/a/Ui110\$Swipe;->selected:I',load)
    assert ordered(load,'->current:Le/e/a/FollowFeed$State;','->restore(Landroid/content/Context;)I','->swipe:Le/e/a/Ui110$Swipe;', '->rebuild(Landroid/app/Activity;Le/e/a/FollowFeed$State;)V','iget-object v0, v0, Le/e/a/FollowFeed$State;->current:Le/e/a/FollowFeed$State;','invoke-static {p0, v0, v1}, Le/e/a/FollowFeed;->request')
    assert sum('FollowFeed;->request(' in i for i in inv(load))==1
    assert sum('FollowFeed;->select(' in i for i in inv(load))==0
    # Actual semantics retained: search mode gate restores swipe and returns; same filter
    # is a no-op; only accepted selection which has changed root.current persists.
    assert ordered(sel,'->search259:Le/e/a/FeedLocalSearch259;', '->selected:I','return-void','if-ne v1, p2','return-void','->pages:[Le/e/a/FollowFeed$State;', 'iput-object v1, p1, Le/e/a/FollowFeed$State;->current:Le/e/a/FollowFeed$State;','invoke-virtual {v0, p2}, Le/e/a/Ui110$Tabs;->select(I)V', 'invoke-static {p0, p2}, '+KEY+'->save','->initialized:Z','->request(')
    # Request and rebuild mapping and no newly introduced callbacks.
    for o,sig in [
        (F,'request(Landroid/app/Activity;Le/e/a/FollowFeed$State;Z)V'),
        (F,'rebuild(Landroid/app/Activity;Le/e/a/FollowFeed$State;)V'),
        (F,'chooseActor(Landroid/app/Activity;Le/e/a/FollowFeed$State;Ljava/lang/String;)V'),
        (F,'filterName(Landroid/content/Context;I)Ljava/lang/String;'),
        (F,'lambda$7(ILjava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;ZLe/e/a/FollowFeed$State;Landroid/app/Activity;)V'),
        (F,'lambda$1(Landroid/app/Activity;Le/e/a/FollowFeed$State;I)V'),
        (F,'lambda$2(Le/e/a/FollowFeed$State;I)V'),
        ('NicoRepoSwipe270','select(I)V'),('Ui110$Tabs','select(I)V'),('FollowFeed$2','onActivityResumed(Landroid/app/Activity;)V'),
    ]:
        baseline=b(o,sig);candidate=c(o,sig)
        # Label names can vary after assembly. Only names of branch targets differ.
        normalize=lambda text:[re.sub(r':[a-z][a-z_0-9]*$',':label',i) for i in instr(text)]
        assert normalize(baseline)==normalize(candidate),(o,sig)
        assert all(KEY not in i for i in inv(candidate))
    req=c(F,'request(Landroid/app/Activity;Le/e/a/FollowFeed$State;Z)V')
    assert re.search(r'iget v4, p1, Le/e/a/FollowFeed\$State;->filter:I[\s\S]*?invoke-direct/range \{v3 \.\. v10\}, Le/e/a/FollowFeed\$\$ExternalSyntheticLambda14;-><init>\(ILjava/lang/String;',req)
    endpoint=c(F,'lambda$7(ILjava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;ZLe/e/a/FollowFeed$State;Landroid/app/Activity;)V')
    assert ordered(endpoint,'const-string v0, "publish"','const-string v1, "video"','const-string v2, "short_video"','const-string v3, "all"','filled-new-array {v0, v1, v2, v3},','aget-object p0, v0, p0')
    # Real header branch: adapter position drives first vs following and lower padding, not
    # event cells/empty/status rows. Interpret the actual six scalar instructions for 100 binds.
    p=row.index('move/from16 v3, p1')
    segment=instr(row[p-4:])
    start=segment.index('move/from16 v3, p1')
    segment=segment[start:segment.index('iget-object v4, v0, Le/e/a/FollowFeed$Rows;->a:Landroid/app/Activity;',start)]
    labels={i:k for k,i in enumerate(segment) if i.startswith(':')}
    def pads(position):
        regs={'p1':position};idx=0
        while idx<len(segment):
            i=segment[idx];idx+=1
            if i.startswith(':'):continue
            if i.startswith('move/from16 '):x,y=i.split()[1:];regs[x.rstrip(',')]=regs[y]
            elif i.startswith('const/16 ') or i.startswith('const/4 '):x,y=i.split()[1:];regs[x.rstrip(',')]=int(y,16)
            elif i.startswith('if-nez '):x,y=i.split()[1:];idx=labels[y]+1 if regs[x.rstrip(',')]!=0 else idx
            elif i.startswith('goto '):idx=labels[i.split()[1]]+1
            else:raise AssertionError(i)
        return regs['v3'],regs['v7']
    for k in range(100):assert pads(k)==(8 if k==0 else 16,8),(k,pads(k))
    assert 'const/16 v4, 0x30' in row  # unchanged empty rows' 48dp vertical padding
    print('PASS accepted tap/swipe path, first request from exact restored category, actor/search/refresh unchanged; 100 header positions from actual branch, first -20dp / later -12dp total')
if __name__=='__main__':
    ap=argparse.ArgumentParser();ap.add_argument('baseline',type=Path);ap.add_argument('candidate',type=Path);ap.add_argument('--lane',action='store_true')
    a=ap.parse_args();test(a.baseline,a.candidate,a.lane)
