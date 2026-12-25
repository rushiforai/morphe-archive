"""Source-only scope: five existing method-delta types, three helper types, two new Java-derived helpers."""
from pathlib import Path
import hashlib,re,sys,shutil
D,H,NEW=map(Path,sys.argv[1:4]);HERE=Path(__file__).resolve().parent
K="Le/e/a/LegacyRelay9;"
def once(s,a,b):
    assert s.count(a)==1,(a[:100],s.count(a))
    return s.replace(a,b)
def change(s,sig,fn):
    pat=r"(?ms)^\.method [^\n]* "+re.escape(sig)+r"\n.*?^\.end method"
    m=list(re.finditer(pat,s));assert len(m)==1,(sig,len(m))
    old=m[0][0];new=fn(old);assert old!=new
    return s[:m[0].start()]+new+s[m[0].end():]
def file(p,fn):
    old=p.read_text();new=fn(old);assert old!=new
    p.write_text(new)
# O2 actual constructors already exist in stock; replace only these bodies, no added fields/methods.
p=D/'e/e/a/o2.smali';s=p.read_text()
ctors=(HERE/'o2-constructors.smali.inc').read_text()
assert s.count(".method public constructor <init>")==0
needle="    invoke-static {p3}, Le/e/a/v0;->a(Lorg/apache/http/client/CookieStore;)Ljava/lang/String;"
assert ctors.count(needle)==2
ctors=ctors.replace(needle,f"    invoke-static {{p0, p3}}, {K}->rememberCookies(Ljava/lang/Object;Lorg/apache/http/client/CookieStore;)V\n\n"+needle)
s=s.replace("# direct methods\n","# direct methods\n"+ctors+"\n",1)
# One independent stop state per relay; preserve static v writes/ABI for the unrelated cache download consumer.
s,n=re.subn(r"(?m)^    sget-boolean (\w+), Le/e/a/o2;->v:Z$",rf"    invoke-static/range {{p0 .. p0}}, {K}->isStopped(Ljava/lang/Object;)Z\n\n    move-result \1",s)
assert n==12,n
def listener(m):
    old="""    new-instance v0, Ljava/net/ServerSocket;

    const v1, 0xce7e

    invoke-direct {v0, v1}, Ljava/net/ServerSocket;-><init>(I)V"""
    new=f"""    iget-object v0, p0, Le/e/a/o2;->n:Le/e/a/l3/m;

    instance-of v0, v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;

    invoke-static {{v0}}, {K}->listen(Z)Ljava/net/ServerSocket;

    move-result-object v0"""
    m=once(m,old,new)
    m=once(m,"    :cond_3a\n",f"    :cond_3a\n    invoke-static {{p0}}, {K}->isStopped(Ljava/lang/Object;)Z\n\n    move-result v0\n\n    if-nez v0, :cond_86\n\n")
    m=once(m,"    :goto_e5\n    return-void",f"    :goto_e5\n    invoke-static {{p0}}, {K}->forget(Ljava/lang/Object;)V\n\n    return-void")
    return m
s=change(s,"run()V",listener)
s=change(s,"b()V",lambda m:once(m,"    iput-boolean v0, p0, Le/e/a/o2;->stopRequested116:Z",f"    iput-boolean v0, p0, Le/e/a/o2;->stopRequested116:Z\n\n    invoke-static {{p0}}, {K}->forget(Ljava/lang/Object;)V"))
def incoming(m):
    anchor="    move-object/from16 v8, p0\n\n    monitor-enter p0"
    m=once(m,anchor,f"""    invoke-static/range {{p0 .. p1}}, {K}->legacyPeer(Ljava/lang/Object;Ljava/net/Socket;)Z

    move-result v0

    if-nez v0, :relay9_peer_ok

    move-object/from16 v8, p0

    const/4 v0, 0x0

    iput-boolean v0, v8, Le/e/a/o2;->k:Z

    return-void

    :relay9_peer_ok
"""+anchor)
    m=once(m,"    invoke-virtual {v11}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;",f"    invoke-static {{v11}}, {K}->readLine(Ljava/io/BufferedReader;)Ljava/lang/String;")
    m=once(m,"    :goto_df\n    const-string v1, \"http\"",f"    :goto_df\n    invoke-static {{v8, v3, v6}}, {K}->resolve(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n\n    move-result-object v3\n\n    const-string v1, \"http\"")
    m=once(m,"    :goto_243\n    iput-boolean v9",f"    :goto_243\n    invoke-static/range {{p0 .. p1}}, {K}->closePeer(Ljava/lang/Object;Ljava/net/Socket;)V\n\n    iput-boolean v9")
    m=once(m,"    :goto_247\n    monitor-exit p0",f"    :goto_247\n    invoke-static/range {{p0 .. p1}}, {K}->closePeer(Ljava/lang/Object;Ljava/net/Socket;)V\n\n    iput-boolean v9, v8, Le/e/a/o2;->k:Z\n\n    monitor-exit p0")
    return m
s=change(s,"a(Ljava/net/Socket;)V",incoming)
def raw(m):
    start=m.index('    const-string v5, "https"')
    end=m.index('    :goto_46\n')+len('    :goto_46\n')
    m=m[:start]+f"""    invoke-static {{v1, v0}}, {K}->openSocket(Ljava/lang/Object;Ljava/lang/String;)Ljava/net/Socket;

    move-result-object v5
    :try_end_16
    .catch Ljava/lang/Exception; {{:try_start_c .. :try_end_16}} :catch_23e
    .catchall {{:try_start_c .. :try_end_16}} :catchall_23c

    goto :goto_46

    :catch_2c
    move-exception v0

    goto/16 :goto_240

    :goto_46
    :try_start_2f
"""+m[end:]
    assert m.count("Landroid/net/Uri;->getQuery()Ljava/lang/String;")==2
    assert m.count("Landroid/net/Uri;->getPath()Ljava/lang/String;")==2
    m=m.replace("Landroid/net/Uri;->getQuery()","Landroid/net/Uri;->getEncodedQuery()").replace("Landroid/net/Uri;->getPath()","Landroid/net/Uri;->getEncodedPath()")
    m=once(m,"    iget-object v2, v1, Le/e/a/o2;->a:Ljava/lang/String;",f"    move-object/from16 v2, p2\n\n    invoke-static {{v1, v2}}, {K}->cookie(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;\n\n    move-result-object v2")
    m=once(m,"    invoke-virtual/range {p3 .. p3}, Ljava/lang/String;->getBytes()[B",f"    invoke-static/range {{p3 .. p3}}, {K}->forwardHeaders(Ljava/lang/String;)Ljava/lang/String;\n\n    move-result-object p3\n\n    invoke-virtual/range {{p3 .. p3}}, Ljava/lang/String;->getBytes()[B")
    m=once(m,"    :goto_257\n    monitor-exit p0",f"    :goto_257\n    invoke-static/range {{p0 .. p0}}, {K}->closeUpstream(Ljava/lang/Object;)V\n\n    monitor-exit p0")
    m=once(m,"    :goto_259\n    monitor-exit p0",f"    :goto_259\n    invoke-static/range {{p0 .. p0}}, {K}->closeUpstream(Ljava/lang/Object;)V\n\n    monitor-exit p0")
    return m
s=change(s,"a(Ljava/io/BufferedOutputStream;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;J)Z",raw)
def down(m):
    old="""    const-string v0, "Cookie"

    iget-object v10, v1, Le/e/a/o2;->a:Ljava/lang/String;

    invoke-virtual {v9, v0, v10}, Lorg/apache/http/client/methods/HttpGet;->setHeader(Ljava/lang/String;Ljava/lang/String;)V"""
    new=f"""    move-object/from16 v10, p2

    invoke-static {{v9, v1, v10}}, {K}->downloadCookie(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V"""
    return once(m,old,new)
s=change(s,"nicoidReDownload270(Ljava/io/BufferedOutputStream;Ljava/lang/String;Ljava/lang/Long;)Z",down)
p.write_text(s)
# The old DMC session worker follows only its own server stop; retain its existing network path.
file(D/'e/e/a/o2$b.smali',lambda s:once(s,"    sget-boolean v0, Le/e/a/o2;->v:Z",f"    invoke-static {{v2}}, {K}->isStopped(Ljava/lang/Object;)Z\n\n    move-result v0"))
# Three exact local playback branches. Original remote source fields remain untouched for tab/history restoration.
for cls,field,sig in [
 ("com/sauzask/nicoid/NicoidVideoFragment","v1","b(Ljava/lang/String;)V"),
 ("e/e/a/a3","v1","b(Ljava/lang/String;)V"),
 ("com/sauzask/nicoid/NicoidPopupViewService","J","c(Ljava/lang/String;)V")]:
    old="""    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "http://127.0.0.1:52862/"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1"""
    new=f"""    iget-object v1, p0, L{cls};->{field}:Le/e/a/o2;

    invoke-static {{v1, p1}}, {K}->localUrlFor(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1"""
    # Some actual local branches contain debug ".line"; exact delta disassembly uses --debug-info false.
    file(D/(cls+'.smali'),lambda s:change(s,sig,lambda m:once(m,old,new)))
# Preserve existing runtime CastRelay.prepare/attach/dispatch sequence. Remember legacy destination before HLS token rewrite.
def enter(m,reg,code):
    a=f"    .registers {reg}\n";return once(m,a,a+"\n"+code+"\n")
file(H/'e/e/a/CastRelay.smali',lambda s:change(s,"attach(Ljava/lang/Object;)V",lambda m:enter(m,12,f"    invoke-static {{p0}}, {K}->rememberCastCallback(Ljava/lang/Object;)V")))
file(H/'e/e/a/PlaybackUrls.smali',lambda s:change(s,"directHls(Ljava/lang/String;)Ljava/lang/String;",lambda m:enter(m,6,f"    invoke-static {{p0}}, {K}->unwrapLocalHls(Ljava/lang/String;)Ljava/lang/String;\n\n    move-result-object p0")))
# API detail data can open ordinary browser links, but never arbitrary implicit intent schemes.
def browser(m):
    m=enter(m,5,f"    invoke-static {{p1}}, {K}->browserLink(Ljava/lang/String;)Z\n\n    move-result v0\n\n    if-eqz v0, :relay9_bad_link")
    return once(m,'    move-exception p1\n\n    const-string p1, "Unable to open page"','    move-exception p1\n\n    :relay9_bad_link\n    const-string p1, "Unable to open page"')
file(H/'e/e/a/VideoDetails.smali',lambda s:change(s,"open(Landroid/content/Context;Ljava/lang/String;)V",browser))
for name in ("LegacyRelay9","LegacyRelay9$State"):
    p=H/'e/e/a'/f"{name}.smali";assert not p.exists()
    shutil.copyfile(NEW/'e/e/a'/f"{name}.smali",p)
print("Security overlay: existing delta 5 / existing helpers 3 / new helpers 2; no new stock members")
