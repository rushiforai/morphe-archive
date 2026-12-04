"""Rephase only a late 60fps callback on a near-120Hz display.

Use the original phase-preserving scheduler for all other rates and normal
callbacks. Never change playback time, positions, overlap, Canvas or ambient.
"""
OWNER="Le/e/a/CommentFrames;"
SIG="doFrame(J)V"
OLD="    invoke-static/range {v1 .. v6}, "+OWNER+"->nextDeadline(JJJ)J"
NEW="    invoke-static/range {v1 .. v7}, "+OWNER+"->nextDeadline279(JJJ"+OWNER+")J"
HELPER="""
.method private static nextDeadline279(JJJLe/e/a/CommentFrames;)J
    .registers 13

    invoke-static/range {p0 .. p5}, Le/e/a/CommentFrames;->nextDeadline(JJJ)J

    move-result-wide v0

    const-wide/32 v2, 0xfe502a

    cmp-long v4, p4, v2

    if-nez v4, :original279

    sub-long v2, v0, p2

    const-wide/32 v4, 0xbebc20

    cmp-long v2, v2, v4

    if-gez v2, :original279

    iget-object v2, p6, Le/e/a/CommentFrames;->view:Landroid/view/TextureView;

    invoke-virtual {v2}, Landroid/view/TextureView;->getDisplay()Landroid/view/Display;

    move-result-object v2

    if-eqz v2, :original279

    invoke-virtual {v2}, Landroid/view/Display;->getRefreshRate()F

    move-result v2

    const/16 v3, 0x77

    int-to-float v3, v3

    cmpl-float v4, v2, v3

    if-ltz v4, :original279

    const/16 v3, 0x79

    int-to-float v3, v3

    cmpg-float v4, v2, v3

    if-gtz v4, :original279

    add-long v0, p2, p4

    :original279
    return-wide v0
.end method
"""
def require(ok,msg):
    if not ok:raise ValueError(msg)
def transform(raw,methods):
    m=methods(raw)
    body=m[SIG]
    require(".registers 10" in body and body.count(OLD)==1,"Exact doFrame register ABI")
    require("iget-wide v1, p0, "+OWNER+"->nextDueNs:J" in body and "iget-wide v5, p0, "+OWNER+"->periodNs:J" in body and "move-wide v3, p1" in body,"Contiguous deadline/current/period/receiver")
    require(body.index(OLD)<body.index("monitor-enter"),"Deadline call must remain outside monitor")
    require("nextDeadline279" not in raw and "nextDeadline(JJJ)J" in m,"Unexpected prior scheduler")
    require("->max(JJ)J" in m["nextDeadline(JJJ)J"] and "div-long/2addr" in m["nextDeadline(JJJ)J"],"Original phase calculation")
    return raw.replace(body,body.replace(OLD,NEW,1),1).rstrip()+"\n\n"+HELPER
def original(d,t,p):
    if not d:return t+p
    n=d+(max(0,(t-d)//p)+1)*p
    return n if n>t else t+p
def proposed(d,t,p,hz):
    n=original(d,t,p)
    return t+p if p==16666666 and n-t<12500000 and hz is not None and 119<=hz<=121 else n
def simulate(hz,fps,missed,fn):
    due=0;period=10**9//fps;draws=[]
    for i in range(1200):
        if i in missed:continue
        t=10**9+round(i*10**9/hz)
        if not due or t+500000>=due:
            draws.append(i)
            due=fn(due,t,period,hz)
    return draws
def test():
    p=16666666
    old=lambda d,t,p,hz:original(d,t,p)
    for hz in (60,90,100,144,165):
        for fps in (24,30,50,60,90,120):
            assert simulate(hz,fps,{5,6,31,59},proposed)==simulate(hz,fps,{5,6,31,59},old)
    for hz in (119.88,120,120.00001):
        for fps in (24,30,50,90,120):
            assert simulate(hz,fps,{5,6,31,59},proposed)==simulate(hz,fps,{5,6,31,59},old)
    normal=simulate(120,60,set(),proposed)
    assert normal==simulate(120,60,set(),old) and len(normal)==600
    missing={2,8,14,15,16,99,100,101,102}
    a=simulate(120,60,missing,old);b=simulate(120,60,missing,proposed)
    gaps=lambda x:[j-i for i,j in zip(x,x[1:])]
    assert 1 in gaps(a) and min(gaps(b))>=2
    assert len(b)<=len(a) and len(b)>=590
    assert proposed(1000000000,1008333333,p,None)==original(1000000000,1008333333,p)
    assert proposed(0,1000000000,p,120)==1000000000+p
    assert proposed(1000000000,999600000,p,120)==1000000000+p
    print("PASS 120Hz/60fps cadence: steady 600 draws; missed-vsync minimum gap old/new",min(gaps(a)),min(gaps(b)),"VSYNC; other rates unchanged")
if __name__=="__main__":test()
