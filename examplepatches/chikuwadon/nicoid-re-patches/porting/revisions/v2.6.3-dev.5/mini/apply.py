"""Apply mini-player overlay to a Google baksmali dev.4 helper tree."""
from pathlib import Path
import tempfile,subprocess,sys,shutil
here=Path(__file__).resolve().parent
tree,tools=map(lambda x:Path(x).resolve(),sys.argv[1:])
ui=tree/'e/e/a'
G='Le/e/a/MiniGeometry263;'
P='Le/e/a/MiniPolicy263;'
V='Le/e/a/VideoMiniPlayer$Gestures;'
S='Le/e/a/VideoMiniPlayer$Placement;'
F='Landroid/widget/FrameLayout;'
def one(s,a,b):
 if s.count(a)!=1:raise ValueError((a,s.count(a)))
 return s.replace(a,b)
def mod(name,sig,fn):
 f=ui/(name+'.smali');s=f.read_text();a=s.index('.method '+sig);b=s.index('.end method',a)
 f.write_text(s[:a]+fn(s[a:b])+s[b:])
def rep(name,sig,a,b):mod(name,sig,lambda s:one(s,a,b))
def after(name,sig,a,b):rep(name,sig,a,a+'\n    '+b)
prefs='(Landroid/preference/PreferenceActivity;)V'
for sig,r in [('public static apply(','v0'),('public static updateLanguage(','p0')]:
 after('SettingsCategories241',sig,'invoke-static {'+r+'}, Le/e/a/FloatingInertia;->install'+prefs,'invoke-static {'+r+'}, '+G+'->install'+prefs)
anchor='const-string v1, "floating_player_inertia"'
rep('SettingsCategories241','private static locate(',anchor,'''const-string v1, "mini_remember_geometry"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :inertia263
    const/16 v1, 0x9
    const/16 v2, 0xb
    filled-new-array {v1, v2}, [I
    move-result-object v1
    return-object v1
    :inertia263
    '''+anchor)
a='const-string v1, "tab_switch_keep_playing"'
rep('SettingsBackupData','static constructor <clinit>',a,'invoke-static {v0}, '+G+'->register(Ljava/util/Map;)V\n    '+a)
after('VideoMiniPlayer','public static install(','check-cast v1, '+S,'invoke-static {v0, v1}, '+G+'->restore('+F+S+')V')
# flush the trailing preference transaction before a different host/owner is installed.
after('VideoMiniPlayer','public static detachComments(','.registers 5','invoke-static {}, '+G+'->flush()V')
def body(name,sig,code):
 mod(name,sig,lambda s:s.split('\n')[0]+'\n'+code.strip('\n')+'\n')
name='VideoMiniPlayer$Gestures'
body(name,'private clampWidth(',f'''
    .locals 2
    iget-object v0, p0, {V}->panel:{F}
    iget v1, p0, {V}->heightPerWidth:F
    invoke-static {{v0,p1,v1}}, {G}->clamp({F}IF)I
    move-result v0
    return v0''')
body(name,'private translate(',f'''
    .locals 1
    iget-object v0, p0, {V}->panel:{F}
    invoke-static {{v0,p1,p2}}, {G}->drag({F}FF)V
    return-void''')
# mode 0 projects the previous placement. mode 1 is a transient place; mode 2 commits.
geom=f'''    iget-object v0, p0, {V}->panel:{F}
    iget-object v1, p0, {V}->placement:{S}
    iget v2, p0, {V}->heightPerWidth:F
    invoke-static/range {{v0 .. v6}}, {G}->geometry({F}{S}FIIII)Landroid/graphics/Rect;
    move-result-object v0
    if-eqz v0, :done263
    invoke-virtual {{v0}}, Landroid/graphics/Rect;->width()I
    move-result v1
    iput v1, p0, {V}->width:I
    iget v1, v0, Landroid/graphics/Rect;->left:I
    iput v1, p0, {V}->left:I
    iget v1, v0, Landroid/graphics/Rect;->top:I
    iput v1, p0, {V}->top:I
    :done263
    return-void'''
body(name,'private place(','''    .locals 7
    move v3,p1
    move v4,p2
    move v5,p3
    add-int/lit8 v6,p4,1
'''+geom)
body(name,'layout()',f'''    .locals 7
    iget-boolean v0, p0, {V}->moved:Z
    if-nez v0, :done263
    iget-boolean v0, p0, {V}->pinched:Z
    if-nez v0, :done263
    iget-object v0, p0, {V}->resize:Landroid/animation/ValueAnimator;
    if-nez v0, :done263
    const/4 v3, 0
    const/4 v4, 0
    const/4 v5, 0
    const/4 v6, 0
'''+geom)
med=ui/'Media3VideoPlayer.smali'
s=med.read_text()
if 'mayContinue263' in s:raise ValueError('already modified')
med.write_text(s+'''
.method final mayContinue263()Z
    .locals 3
    iget-boolean v0, p0, Le/e/a/Media3VideoPlayer;->released:Z
    if-nez v0, :off263
    iget-object v0, p0, Le/e/a/Media3VideoPlayer;->player:Landroidx/media3/exoplayer/ExoPlayer;
    if-eqz v0, :off263
    invoke-interface {v0}, Landroidx/media3/exoplayer/ExoPlayer;->getPlaybackState()I
    move-result v1
    const/4 v2, 2
    if-eq v1,v2,:intent263
    const/4 v2, 3
    if-ne v1,v2,:off263
    :intent263
    invoke-interface {v0}, Landroidx/media3/exoplayer/ExoPlayer;->getPlaybackSuppressionReason()I
    move-result v1
    if-nez v1,:off263
    invoke-interface {v0}, Landroidx/media3/exoplayer/ExoPlayer;->getPlayWhenReady()Z
    move-result v0
    return v0
    :off263
    const/4 v0, 0
    return v0
.end method
''')
rep('MiniSession225$Session','constructor <init>(', 'Le/e/a/PlaybackState;->isPlaying(Ljava/lang/Object;)Z',P+'->continuing(Ljava/lang/Object;)Z')
# Direct-open is intentionally autoplay, but a late duplicate prepare is not a fresh play request.
# Reject only unsolicited starts on the retained source during first attach. User controls
# explicitly end this tiny transition before toggling; another View/session is never blocked.
a='sget-object v0, Le/e/a/PlaybackTransfer221;->pending:Le/e/a/PlaybackTransfer221$Transfer;'
rep('PlaybackTransfer221','public static allowStart(',a,'''invoke-static {}, Le/e/a/MiniSession225;->access$2()Le/e/a/MiniSession225$Session;
    move-result-object v0
    if-eqz v0, :normal263
    iget-object v1,v0,Le/e/a/MiniSession225$Session;->video:Landroid/view/View;
    if-ne p0,v1,:normal263
    iget-boolean v1,v0,Le/e/a/MiniSession225$Session;->firstResume:Z
    if-eqz v1,:normal263
    iget-boolean v1,v0,Le/e/a/MiniSession225$Session;->directEntry:Z
    if-nez v1,:normal263
    iget-boolean v1,v0,Le/e/a/MiniSession225$Session;->intendedPlaying:Z
    if-nez v1,:normal263
    const/4 v0,0
    return v0
    :normal263
    '''+a)
after('MiniSession225$Session','synthetic lambda$1$e-e-a-MiniSession225$Session(','.registers 7','const/4 v0, 0\n    iput-boolean v0, p0, Le/e/a/MiniSession225$Session;->firstResume:Z')
a='iput-boolean v1, v0, Le/e/a/MiniSession225$Session;->directPrepared:Z'
rep('MiniSession225','public static prepared(',a,'iget-boolean v2, v0, Le/e/a/MiniSession225$Session;->directPrepared:Z\n    '+a)
after('MiniSession225','public static prepared(','invoke-virtual {v0}, Le/e/a/MiniSession225$Session;->update()V','if-nez v2, :cond_62')
# Force the ordinary service completion to consult BOTH the transition snapshot and
# current source state (including focus loss or a later pause), never replay an ended source.
a='invoke-static {p1}, Le/e/a/PlaybackTransfer221;->isPlaying(Ljava/lang/Object;)Z\n\n    move-result p1'
rep('PlaybackTransfer221','public static prepared(',a,'invoke-static {v1,p1}, '+P+'->commit(Ljava/lang/Object;Ljava/lang/Object;)Z\n    move-result p1')
# v7/v8 are not live until the following fresh getPosition result; speed and queue are untouched.
a='const-string p2, "nicoid_playback_transfer"'
rep('PlaybackTransfer221','static serviceIntent(',a,'''if-eqz p2, :mode263
    iget-object v0, p1, Le/e/a/PlaybackTransfer221$Transfer;->sourcePlayer:Ljava/lang/Object;
    invoke-static {p1,v0}, Le/e/a/MiniPolicy263;->capture(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    const-string v1, "nicoid_mini_continue_263"
    invoke-virtual {p0,v1,v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;
    :mode263
    '''+a)
# The no-texture/native fallback with a paused snapshot must not reopen a fresh auto-playing normal Activity.
a='const-string v1, "nicoid_playback_transfer"\n\n    invoke-virtual {p1, v1}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z'
rep('BackgroundEntry233','public static start(',a,'invoke-static {p1}, '+P+'->hasSnapshot(Landroid/content/Intent;)Z')
after('VideoMiniPlayer','public static serviceStarted(','.registers 4','invoke-static {p0,p1}, '+P+'->enter(Landroid/app/Service;Landroid/content/Intent;)V')
a='invoke-static {v0}, Le/e/a/PlaybackSession;->allowRetry(Ljava/lang/Object;)Z'
rep('ModernPopupProbe','public run()',a,'iget-object v2, p0, Le/e/a/ModernPopupProbe;->video:Ljava/lang/String;\n    invoke-static {v0,v2}, '+P+'->retry(Landroid/app/Service;Ljava/lang/String;)Z\n    move-result v2\n    if-eqz v2, :cond_4a\n    '+a)
with tempfile.TemporaryDirectory() as td:
 t=Path(td); c=t/'classes';d=t/'dex';out=t/'smali';c.mkdir();d.mkdir()
 run=lambda *a:subprocess.run(list(map(str,a)),check=True)
 jar=tools/'deps/api28.jar'
 run('java','-jar',tools/'deps/ecj.jar','-nowarn','-proc:none','-1.8','-classpath',jar,'-d',c,here/'Signatures.java',here/'MiniGeometry263.java',here/'MiniPolicy263.java')
 names=['MiniGeometry263','MiniPolicy263']
 run('java','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','19','--lib',jar,'--lib',Path(shutil.which('java')).resolve().parents[1],'--output',d,*[c/'e/e/a'/(n+'.class') for n in names])
 run('java','-cp',tools/'new/*','com.android.tools.smali.baksmali.Main','d','-a','28',d/'classes.dex','-o',out)
 fs=sorted(out.rglob('*.smali'));assert [f.stem for f in fs]==names
 for f in fs:shutil.copy(f,ui/f.name)
