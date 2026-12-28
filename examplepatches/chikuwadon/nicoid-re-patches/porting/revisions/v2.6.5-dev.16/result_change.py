"""Guarded edits of real result owners. No shared file replacement or native type addition."""
from pathlib import Path
import re
OWNED=('Registration265','ModernPosting','ModernPosting$$ExternalSyntheticLambda1','CommentDraft314$Binding','Mp3Save214','DownloadJobs115','DownloadUi115$FolderPicker','com/sauzask/nicoid/NicoidVideoFragment','com/sauzask/nicoid/NicoidVideoFragment$w')
PARTS={'helper':OWNED[:3]+OWNED[4:7],'tls':(OWNED[3],),'native':OWNED[7:]}
R='Le/e/a/ResultMotion265;->'
N='Lcom/sauzask/nicoid/NicoidVideoFragment'
def rep(s,a,b,n=1):
    if s.count(a)!=n: raise ValueError(f'anchor count {s.count(a)} expected {n}: {a}')
    return s.replace(a,b)
def after(s,a,b,n=1):return rep(s,a,a+'\n\n    '+b,n)
def method(s,signature,fn):
    pat=r'^\.method [^\n]*'+re.escape(signature)+r'\n.*?^\.end method'
    matches=list(re.finditer(pat,s,re.M|re.S))
    if len(matches)!=1:raise ValueError(f'{signature}: {len(matches)}')
    m=matches[0]
    return s[:m.start()]+fn(m.group())+s[m.end():]
def hook(s,reg,owner,role,context=False):
    if context:
        return after(s,owner,f'const/16 v4, 0x{role:x}\n\n    invoke-static {{{reg}, v0, v4, p1}}, {R}wrapContext(Landroid/content/DialogInterface$OnClickListener;Landroid/content/Context;ILjava/lang/String;)Landroid/content/DialogInterface$OnClickListener;\n\n    move-result-object {reg}')
    spare='v6' if role==9 else 'v4'
    nr=7 if role==9 else 5
    s=rep(s,f'.registers {nr}',f'.registers {nr+1}')
    return after(s,owner,f'const/16 {spare}, 0x{role:x}\n\n    invoke-static {{{reg}, p0, {spare}}}, {R}wrap(Landroid/content/DialogInterface$OnClickListener;Ljava/lang/Object;I)Landroid/content/DialogInterface$OnClickListener;\n\n    move-result-object {reg}')
def apply(root):
    root=Path(root)
    def edit(owner,changes):
        p=root/((owner if '/' in owner else 'e/e/a/'+owner)+'.smali'); s=p.read_text()
        for sig,fn in changes:s=method(s,sig,fn)
        p.write_text(s)
    c='Le/e/a/Registration265;-><init>(Landroid/content/Context;Z)V'
    edit('Registration265',[
      ('fetchSingle(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/String;)V',lambda s:after(s,'invoke-direct {v0, p1, v1}, '+c,'const/4 v1, 0x5\n\n    invoke-static {v0, p1, v1, p2}, '+R+'capture(Ljava/lang/Object;Landroid/content/Context;ILjava/lang/String;)V')),
      ('local(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V',lambda s:after(s,'invoke-direct {v0, p0, v1}, '+c,'const/4 v1, 0x7\n\n    invoke-static {v0, p0, v1, p1}, '+R+'capture(Ljava/lang/Object;Landroid/content/Context;ILjava/lang/String;)V')),
      ('lambda$12$e-e-a-Registration265(Landroid/app/Activity;[ILjava/lang/Object;)V',lambda s:after(s,'    :cond_3b\n','invoke-static {p0}, '+R+'complete(Ljava/lang/Object;)V')),
      ('lambda$14$e-e-a-Registration265(Ljava/util/ArrayList;Ljava/lang/String;)V',lambda s:after(s,'if-eqz v0, :cond_3e','invoke-static {p0}, '+R+'complete(Ljava/lang/Object;)V'))])
    edit('com/sauzask/nicoid/NicoidVideoFragment',[
      ('q()V',lambda s:hook(s,'v2','invoke-direct {v2, p0}, '+N+'$w;-><init>('+N+';)V',9)),
      ('s()V',lambda s:hook(s,'v3','invoke-direct {v3, p0}, '+N+'$s;-><init>('+N+';)V',6))])
    def copy(s):
        a='Le/e/a/v0;->a(Ljava/lang/String;Landroid/content/Context;)V'
        return after(after(s,'invoke-static {p1, p2}, '+a,'const/16 p1, 0x9\n\n    invoke-static {p1}, '+R+'scopeSuccess(I)V',2),'invoke-static {p2, p1}, '+a,'const/16 p1, 0x9\n\n    invoke-static {p1}, '+R+'scopeSuccess(I)V')
    edit('com/sauzask/nicoid/NicoidVideoFragment$w',[('onClick(Landroid/content/DialogInterface;I)V',copy)])
    def submit(s):
        # Capture before refresh disables accepted SEND; no animation before validation.
        a='if-nez v2, :cond_d3\n\n    .line 83'
        s=rep(s,a,'if-nez v2, :cond_d3\n\n    iget-object v2, p0, Le/e/a/CommentDraft314$Binding;->send:Ljava/lang/ref/WeakReference;\n\n    invoke-static {v1, v2}, '+R+'commentBegin(Ljava/lang/Object;Ljava/lang/ref/WeakReference;)V\n\n    .line 83')
        return rep(s,'Le/e/a/ModernPosting;->comment(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V',R+'submitComment(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V')
    edit('CommentDraft314$Binding',[('submit()V',submit)])
    # Result from exact worker key (not a UI guess); write success after existing authoritative result.
    edit('ModernPosting',[
      ('comment(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V',lambda s:after(s,'invoke-direct {v4}, Le/e/a/NetworkTask;-><init>()V','invoke-static {p0, v4}, '+R+'commentAttach(Ljava/lang/Object;Ljava/lang/Object;)V')),
      ('lambda$0(Ljava/lang/Object;Ljava/lang/String;Le/e/a/NetworkTask;Ljava/lang/String;Ljava/lang/String;JLandroid/app/Activity;)V',lambda s:after(s,'invoke-static {v1, v2}, Le/e/a/CommentDraft314;->finish(Ljava/lang/Object;Z)V','move-object/from16 v3, p2\n\n    invoke-static {v3, v2}, '+R+'finish(Ljava/lang/Object;Z)V')),
      ('later(Ljava/lang/Object;Ljava/lang/String;)V',lambda s:hook(s,'v3','invoke-direct {v3, v0, p0, p1}, Le/e/a/ModernPosting$$ExternalSyntheticLambda4;-><init>(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/String;)V',6,True)),
      ('lambda$2(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/String;Landroid/content/DialogInterface;I)V',lambda s:rep(s,'invoke-interface {p3, p4}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V','invoke-static {p4}, '+R+'attachScope(Ljava/lang/Object;)V\n\n    invoke-interface {p3, p4}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V')),
      ('lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;)V',lambda s:after(rep(rep(s,'lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;)V','lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;Ljava/lang/Object;)V'),'.registers 6','.registers 7'),'invoke-static {p1, v0, v2, v1}, Le/e/a/VideoDetails;->request(Ljava/lang/String;Ljava/lang/String;ZLe/e/a/NetworkTask;)Lorg/json/JSONObject;','invoke-static {p3}, '+R+'complete(Ljava/lang/Object;)V'))])
    edit('ModernPosting$$ExternalSyntheticLambda1',[('run()V',lambda s:rep(s,'invoke-static {v0, v1, v2}, Le/e/a/ModernPosting;->lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;)V','invoke-static {v0, v1, v2, p0}, Le/e/a/ModernPosting;->lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;Ljava/lang/Object;)V'))])
    save_anchor='invoke-direct/range {v7 .. v12}, Le/e/a/Mp3Save214$3;-><init>(Landroid/widget/Spinner;Landroid/widget/Spinner;Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;)V'
    def exported(s):
        a=r'(iput-object p2, p1, Le/e/a/DownloadJobs115\$Job;->phase:Ljava/lang/String;\n    :try_end_[a-f0-9]+\n    \.catchall [^\n]+\n\n)(    return-void)'
        # Exactly the successful savedAt/phase epilogue (no catch path).
        matches=list(re.finditer(a,s))
        if len(matches)!=1 or '->savedAt:J' not in s[max(0,matches[0].start()-350):matches[0].start()]:raise ValueError('export epilogue')
        return re.sub(a,r'\1    invoke-static {p1}, '+R+'complete(Ljava/lang/Object;)V\n\n'+r'\2',s)
    edit('Mp3Save214',[
      ('chooseFormat(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;)V',lambda s:after(s,save_anchor,'const/16 v12, 0xb\n\n    invoke-static {v7, v10, v12, v11}, '+R+'wrapContext(Landroid/content/DialogInterface$OnClickListener;Landroid/content/Context;ILjava/lang/String;)Landroid/content/DialogInterface$OnClickListener;\n\n    move-result-object v7')),
      ('export(Landroid/content/Context;Le/e/a/DownloadJobs115$Job;Ljava/io/File;)V',exported)])
    edit('DownloadJobs115',[
      ('submit(Landroid/content/Context;Le/e/a/DownloadJobs115$Job;)V',lambda s:after(s,'.registers 5','invoke-static {p1}, '+R+'attachScope(Ljava/lang/Object;)V')),
      ('export(Landroid/content/Context;Le/e/a/DownloadJobs115$Job;Ljava/io/File;)V',exported)])
    edit('DownloadUi115$FolderPicker',[
      ('pick(Ljava/lang/String;Ljava/lang/String;I)V',lambda s:after(after(s,'    :cond_5\n','invoke-static {p0}, '+R+'attachScope(Ljava/lang/Object;)V'),'    :catch_40\n','invoke-static {p0}, '+R+'discard(Ljava/lang/Object;)V')),
      ('onActivityResult(IILandroid/content/Intent;)V',lambda s:rep(s,'invoke-static {p1, p2, p3, v1}, Le/e/a/DownloadUi115;->enqueue(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;I)V','invoke-static {p0, p1, p2, p3, v1}, '+R+'enqueueFolder(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;I)V'))])
if __name__=='__main__':
    import sys;apply(sys.argv[1])
