"""dev.11 registration integration. Rewrite only owned methods (queue lane also edits LocalPlaylists).
Inputs are canonical Google baksmali 3.0.10. Historical payloads, signatures and permissions are untouched."""
from pathlib import Path
import re,sys
OWNED=("LocalPlaylists","AccountLists","BulkVideoActions215")
S='Ljava/lang/String;'
CTX='Landroid/content/Context;'
ACT='Landroid/app/Activity;'
ARR='Ljava/util/ArrayList;'
OBJ='Ljava/lang/Object;'
PK='Le/e/a/'
REG=PK+'Registration265;'
def method(txt,signature):
    found=list(re.finditer(r'^\.method [^\n]* '+re.escape(signature)+r'\n[\s\S]*?^\.end method$',txt,re.M))
    if len(found)!=1:raise ValueError((signature,len(found)))
    return found[0]
def editbody(txt,sig,instructions):
    m=method(txt,sig);return txt[:m.start()]+m[0].split('\n')[0]+'\n'+instructions.rstrip()+'\n.end method'+txt[m.end():]
def onward(name,seq):
    return '    .locals 0\n    invoke-static'+('/range {p0 .. p'+str(seq-1)+'}, ' if seq>5 else ' {'+', '.join('p'+str(n) for n in range(seq))+'}, ')+REG+'->'+name+'\n    return-void'
def once(txt,old,new):
    assert txt.count(old)==1,(old,txt.count(old))
    return txt.replace(old,new)
def append(txt,decl,body):
    assert (' '+decl+'\n') not in txt,decl
    return txt+'\n\n.method static '+decl+'\n'+body.rstrip()+'\n.end method\n'
def worker(txt,owner,field,name):
    return append(txt,name+'(Ljava/lang/Runnable;)V','    .locals 1\n    sget-object v0, '+PK+owner+';->'+field+':Ljava/util/concurrent/ExecutorService;\n    invoke-interface {v0, p0}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V\n    return-void')
def apply(tree):
    base=Path(tree);p=base if (base/'LocalPlaylists.smali').is_file() else base/'e/e/a';out={}
    f=p/'LocalPlaylists.smali';t=f.read_text()
    sig='('+CTX+S*4+OBJ+')V'
    t=editbody(t,'add'+sig,onward('local'+sig,6))
    sig='('+CTX+S+'Ljava/util/function/Consumer;)V'
    t=editbody(t,'choose'+sig,onward('choose'+sig,3))
    t=worker(t,'LocalPlaylists','WRITES','readOnWorker265')
    sig='('+S*5+OBJ+PK+'LocalPlaylistData;)V'
    method(t,'lambda$10'+sig)
    t=append(t,'editForRegistration265'+sig,'    .locals 0\n    invoke-static/range {p0 .. p6}, '+PK+'LocalPlaylists;->lambda$10'+sig+'\n    return-void')
    out[f]=t
    f=p/'AccountLists.smali';t=f.read_text()
    sig='('+OBJ+ARR+S+')V'
    t=editbody(t,'show'+sig,onward('account'+sig,3))
    # The old wrapper used the same data method; extract its existing authentication/URI/exception handling once.
    post='lambda$5('+S*3+ACT+'Landroid/app/AlertDialog;)V'
    old=method(t,post)[0]
    assert old.count(':goto_5d')==2 and old.count('VideoDetails;->request(')==1
    pred,tail=old.split('\n    :goto_5d\n',1)
    req=pred.split('    .line 8',1)[1]+'\n    :goto_5d\n    return v0'
    t=editbody(t,post,'    .locals 2\n    invoke-static {p0, p1, p2}, '+PK+'AccountLists;->post265('+S*3+')Z\n    move-result v0\n'+tail.rsplit('\n.end method',1)[0])
    t=append(t,'post265('+S*3+')Z','    .locals 2\n'+req)
    t=worker(t,'AccountLists','WORK','runOnWorker265')
    # Normal and bulk callback capture owner epoch at scheduling, before authenticated GET.
    sig='load('+OBJ+S+')V'
    m=method(t,sig);a=m[0]
    begin=a.index('    invoke-static {v1}, '+PK+'VideoDetails;->initializeCookies(');end=a.index('    :try_end_32',begin)
    a=a[:begin]+'    invoke-static {p0, v1, p1}, '+REG+'->fetchSingle('+OBJ+ACT+S+')V\n'+a[end:]
    t=t[:m.start()]+a+t[m.end():]
    sig='create('+ACT+PK+'AccountLists$Created;)V'
    m=method(t,sig);hook='    invoke-static {v4}, '+PK+'PlaybackSession;->showForm(Landroid/app/AlertDialog;)V'
    a=once(m[0],hook, '    invoke-static {p0, v4}, '+REG+'->bindCreation('+ACT+'Landroid/app/AlertDialog;)V\n'+hook)
    t=t[:m.start()]+a+t[m.end():]
    sig='lambda$7(Landroid/widget/EditText;'+CTX+'Landroid/widget/CompoundButton;Landroid/app/AlertDialog;'+ACT+PK+'AccountLists$Created;Landroid/view/View;)V'
    m=method(t,sig);hook='    .line 10'
    a=m[0].replace(hook,'    invoke-static {p4, p3}, '+REG+'->allowCreation('+ACT+'Landroid/app/AlertDialog;)Z\n    move-result v0\n    if-nez v0, :reg_epoch_ok\n    invoke-virtual {p3}, Landroid/app/AlertDialog;->dismiss()V\n    return-void\n    :reg_epoch_ok\n'+hook,1);assert a!=m[0]
    t=t[:m.start()]+a+t[m.end():]
    sig='lambda$8('+S+'Z'+ACT+'Landroid/app/AlertDialog;'+PK+'AccountLists$Created;Landroid/widget/EditText;'+CTX+')V'
    m=method(t,sig); assert '    :try_start_' in m[0]
    # Skip remote mutation when the account changed while work was queued; use existing
    # error callback to unlock the form, rather than leaving it stuck disabled.
    pos=m[0].index('    :try_start_')
    a=m[0][:pos]+'    invoke-static {p2, p3}, '+REG+'->allowCreation('+ACT+'Landroid/app/AlertDialog;)Z\n    move-result v0\n    if-nez v0, :reg_submit_ok\n    const-string v0, ""\n    goto :reg_submit_error\n    :reg_submit_ok\n'+m[0][pos:]
    # See explicit failure result and callback construction; fail closed if upstream changes.
    # Existing worker stores the final String in v1 or v2; inject the same empty string
    # as the catch handler via an independent alias (never jump into move-exception).
    tail=re.search(r'(    const-string (?:p|v)\d+, ""\n\n    :goto_[0-9a-f]+)',a)
    assert tail, sig
    a=a[:tail.start()]+'    :reg_submit_error\n'+a[tail.start():];t=t[:m.start()]+a+t[m.end():]
    out[f]=t
    f=p/'BulkVideoActions215.smali';t=f.read_text()
    sig='('+ACT+ARR+')V'
    t=editbody(t,'local'+sig,onward('bulkLocal'+sig,2))
    sig='accountChooser('+ACT+ARR+')V'
    m=method(t,sig);head=m[0].split('    :cond_7')[0].split('\n',1)[1]
    assert '->begin(' in head
    t=editbody(t,sig,head+'    :cond_7\n    invoke-static {p0, p1}, '+REG+'->fetchBulk('+ACT+ARR+')V\n    return-void')
    out[f]=t
    for f,t in out.items():f.write_text(t)
    return [x.name for x in out]
if __name__=='__main__':print(', '.join(apply(sys.argv[1])))
