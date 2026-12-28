"""Effective Cast hooks: only sender and its listener inside cast-sdk.zip!entrypoints.dex.
Apply to the disassembly of the original 3-class entrypoint payload, never to method-delta.
Input SHA-256: 7818cb2eb5908e923908263b6c114585a56deea57be5d14f3e2c146ce0dfcf9f.
"""
from pathlib import Path
import re
def one(text,needle,with_):
    assert text.count(needle)==1,needle
    return text.replace(needle,with_)
def entry(body,insns):
    m=re.search(r'^    \.(?:registers|locals) \d+\n',body,re.M);assert m
    return body[:m.end()]+'\n'+insns+'\n'+body[m.end():]
NATIVE=('com/sauzask/nicoid/NicoidChormecastSenderService','com/sauzask/nicoid/NicoidChormecastSenderService$a')
def apply(root):
    cast='Le/e/a/CastQueue265;->'
    base='Lcom/sauzask/nicoid/NicoidChormecastSenderService;'
    svc=root/(NATIVE[0]+'.smali');listener=root/(NATIVE[1]+'.smali')
    def run(p,sig,fn):
        b=p.read_text();rx=re.compile(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',re.M);ms=list(rx.finditer(b));assert len(ms)==1,(p,sig)
        m=ms[0];assert cast not in m.group();n=fn(m.group());assert cast in n;p.write_text(b[:m.start()]+n+b[m.end():])
    run(svc,'a(Z)Z',lambda s:entry(s,'    invoke-static {p0, p1}, '+cast+'prepareMove(Ljava/lang/Object;Z)I\n    move-result v0\n    const/4 v1, -0x3\n    if-eq v0, v1, :cast265_stock\n    return v0\n    :cast265_stock'))
    # The effective migrated sender uses trySend, not the discarded legacy CastDiagnostics.sent path.
    # Only send-accepted path reaches this literal; real playing state still waits for receiver feedback.
    def load(s):
        mark='    const-string v5, "Playback load submitted"'
        assert '->trySend(Ljava/lang/String;Ljava/lang/String;)Z' in s[:s.index(mark)]
        return one(s,mark,'    invoke-static {p0}, '+cast+'loading(Ljava/lang/Object;)V\n'+mark)
    run(svc,'e()V',load)
    # Preserve existing modern migration teardown and relay release; never transplant legacy method bodies.
    for name in ('onCastDisconnected()V','onDestroy()V'):
        run(svc,name,lambda s:entry(s,'    invoke-static {p0}, '+cast+'stopped(Ljava/lang/Object;)V'))
    ctor='<init>('+base+')V'
    run(listener,ctor,lambda s:one(s,'    return-void','    invoke-static {p1, p0}, '+cast+'listener(Ljava/lang/Object;Ljava/lang/Object;)V\n    return-void'))
    def message(s):
        a='    move-object v1, p0'
        s=one(s,a,'    iget-object v0, p0, '+base[:-1]+'$a;->a:'+base+'\n    invoke-static {v0, p0}, '+cast+'accepts(Ljava/lang/Object;Ljava/lang/Object;)Z\n    move-result v0\n    if-nez v0, :cast265_valid\n    return-void\n    :cast265_valid\n'+a)
        a='    invoke-static {v0}, Le/e/a/v0;->a(Z)Z';s=one(s,a,'    invoke-static {v1, p0}, '+cast+'ended(Ljava/lang/Object;Ljava/lang/Object;)Z\n    move-result v2\n    if-nez v2, :cast265_end\n    return-void\n    :cast265_end\n'+a)
        a='    sput v0, '+base+'->N:I'
        s=one(s,a,a+'\n    iget-object v2, p0, '+base[:-1]+'$a;->a:'+base+'\n    const-string v0, "videoid"\n    invoke-virtual {v4, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;\n    move-result-object v0\n    invoke-static {v2, p0, v0}, '+cast+'described(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V')
        a='    sput-boolean v0, '+base+'->P:Z'
        return one(s,a,a+'\n    iget-object v2, p0, '+base[:-1]+'$a;->a:'+base+'\n    invoke-static {v2, p0, v0}, '+cast+'status(Ljava/lang/Object;Ljava/lang/Object;Z)V')
    run(listener,'onReceiverMessage(Ljava/lang/String;)V',message)
