#!/usr/bin/env python3
"""Patch exactly two dev.8 helper classes; no stock/delta/Media3 vendor changes."""
import re,sys
from pathlib import Path
root=Path(sys.argv[1])/'e/e/a'
M='Le/e/a/Media3VideoPlayer;'
C='Le/e/a/CommentClock;'
P='Landroidx/media3/exoplayer/ExoPlayer;'
field=f'{M}->sampledActuallyPlaying:Z'
def replace(s,a,b,n=1):
    if s.count(a)!=n: raise ValueError(f'expected {n} occurrence(s) of {a!r}; got {s.count(a)}')
    return s.replace(a,b)
def method(s,signature,fn):
    pattern=r'^\.method [^\n]*'+re.escape(signature)+r'\n.*?^\.end method'
    m=list(re.finditer(pattern,s,re.M|re.S))
    if len(m)!=1: raise ValueError(signature)
    a=m[0]
    return s[:a.start()]+fn(a.group())+s[a.end():]
p=root/'Media3VideoPlayer.smali'
s=p.read_text()
s=replace(s,'.field private volatile sampledPlaying:Z','.field private volatile sampledPlaying:Z\n\n.field private volatile sampledActuallyPlaying:Z')
s=method(s,'refreshClock()V',lambda x:replace(x,
    f'iput-boolean v1, p0, {M}->sampledPlaying:Z',
    f'''iput-boolean v1, p0, {M}->sampledPlaying:Z

    const/4 v1, 0x0
    iget-boolean v0, p0, {M}->released:Z
    if-nez v0, :comment_clock9_sample
    iget-object v0, p0, {M}->player:{P}
    invoke-interface {{v0}}, {P}->isPlaying()Z
    move-result v1
    :comment_clock9_sample
    iput-boolean v1, p0, {field}'''))
s=method(s,'release()V',lambda x:replace(x,
    f'iput-boolean v1, p0, {M}->sampledPlaying:Z',
    f'iput-boolean v1, p0, {M}->sampledPlaying:Z\n    iput-boolean v1, p0, {field}'))
s=method(s,'setVideoUri(Landroid/net/Uri;)V',lambda x:replace(x,
    f'iput-boolean v0, p0, {M}->pendingSeek:Z',
    f'iput-boolean v0, p0, {M}->pendingSeek:Z\n    iput-boolean v0, p0, {field}'))
s=method(s,'stop(Lcom/devbrackets/android/exomedia/core/video/ClearableSurface;Z)V',lambda x:replace(x,
    f'iput-boolean v0, p0, {M}->pendingSeek:Z',
    f'iput-boolean v0, p0, {M}->pendingSeek:Z\n    iput-boolean v0, p0, {field}'))
for sig,dest in [('pause()V','p0'),('pauseForHandoff()V','v0'),('stopForReplacement()V','p0')]:
    anchor=f'iget-object {dest}, p0, {M}->player:{P}\n'
    s=method(s,sig,lambda x:replace(x,anchor,
        f'const/4 v0, 0x0\n    iput-boolean v0, p0, {field}\n    '+anchor))
# Same thread/looper contract as the existing transport predicate. Actual state is not transport intent.
s += f'''
.method public final commentPlaying9()Z
    .registers 3
    invoke-static {{}}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;
    move-result-object v0
    invoke-static {{}}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
    move-result-object v1
    if-ne v0, v1, :sampled9
    iget-boolean v0, p0, {M}->released:Z
    if-nez v0, :stopped9
    iget-object v0, p0, {M}->player:{P}
    invoke-interface {{v0}}, {P}->isPlaying()Z
    move-result v0
    return v0
    :sampled9
    iget-boolean v0, p0, {field}
    return v0
    :stopped9
    const/4 v0, 0x0
    return v0
.end method
'''
p.write_text(s)
p=root/'CommentClock.smali'
s=p.read_text()
for arg1,arg2,arg3,out,n in [('v2','p0','v5','v5',2),('v1','p0','v2','p0',1)]:
    a=f'''sget-object {arg3}, {C}->NO_ARGS:[Ljava/lang/Object;

    invoke-virtual {{{arg1}, {arg2}, {arg3}}}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Ljava/lang/Boolean;

    invoke-virtual {{p0}}, Ljava/lang/Boolean;->booleanValue()Z

    move-result {out}'''
    b=f'''invoke-static {{{arg2}, {arg1}}}, {C}->playing9(Ljava/lang/Object;Ljava/lang/reflect/Method;)Z

    move-result {out}'''
    s=replace(s,a,b,n)
s+='''
# Do not use n0.c() as the Media3 comment clock predicate: it is a transport
# intent (needed by the popup/normal UI). Existing stock wrapper fields are
# public, so no per-frame reflective lookup or extra timers are introduced.
.method private static playing9(Ljava/lang/Object;Ljava/lang/reflect/Method;)Z
    .registers 5
    instance-of v0, p0, Le/e/a/n0;
    if-eqz v0, :fallback9
    move-object v0, p0
    check-cast v0, Le/e/a/n0;
    iget-object v0, v0, Le/e/a/n0;->a:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;
    if-eqz v0, :fallback9
    iget-object v0, v0, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->videoViewImpl:Lcom/devbrackets/android/exomedia/core/api/VideoViewApi;
    instance-of v1, v0, Lcom/devbrackets/android/exomedia/core/video/exo/ExoTextureVideoView;
    if-eqz v1, :surface9
    check-cast v0, Lcom/devbrackets/android/exomedia/core/video/exo/ExoTextureVideoView;
    iget-object v1, v0, Lcom/devbrackets/android/exomedia/core/video/exo/ExoTextureVideoView;->delegate:Lcom/devbrackets/android/exomedia/core/video/exo/ExoVideoDelegate;
    goto :delegate9
    :surface9
    instance-of v1, v0, Lcom/devbrackets/android/exomedia/core/video/exo/ExoSurfaceVideoView;
    if-eqz v1, :fallback9
    check-cast v0, Lcom/devbrackets/android/exomedia/core/video/exo/ExoSurfaceVideoView;
    iget-object v1, v0, Lcom/devbrackets/android/exomedia/core/video/exo/ExoSurfaceVideoView;->delegate:Lcom/devbrackets/android/exomedia/core/video/exo/ExoVideoDelegate;
    :delegate9
    if-eqz v1, :stopped9
    iget-object v0, v1, Lcom/devbrackets/android/exomedia/core/video/exo/ExoVideoDelegate;->media3Player:Le/e/a/Media3VideoPlayer;
    if-eqz v0, :stopped9
    invoke-virtual {v0}, Le/e/a/Media3VideoPlayer;->commentPlaying9()Z
    move-result v0
    return v0
    :stopped9
    const/4 v0, 0x0
    return v0
    :fallback9
    sget-object v0, Le/e/a/CommentClock;->NO_ARGS:[Ljava/lang/Object;
    invoke-virtual {p1, p0, v0}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/Boolean;
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v0
    return v0
.end method
'''
p.write_text(s)
