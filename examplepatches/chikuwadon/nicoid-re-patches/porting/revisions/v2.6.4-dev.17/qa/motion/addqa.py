from pathlib import Path
p=Path("qa/probe.py");s=p.read_text()
s=s.replace('.field public mounted:Z','.field public fragment:Ljava/lang/Object;\n.field public static activePlayer:Ljava/lang/Object;\n.field public static lookups:I\n.field public mounted:Z')
s=s.replace('.method private live()Z','''.method public static switchPlayer248(Landroid/app/Activity;)Ljava/lang/Object;
 .registers 2
 sget v0,Le/e/a/VideoTabInlineController248;->lookups:I
 add-int/lit8 v0,v0,1
 sput v0,Le/e/a/VideoTabInlineController248;->lookups:I
 sget-object v0,Le/e/a/VideoTabInlineController248;->activePlayer:Ljava/lang/Object;
 return-object v0
.end method
.method private live()Z''');p.write_text(s)
q=Path('qa/Probe.java');s=q.read_text(); l='  // Glass: pending panel'
payload='''  // Playback is route 0. Move only the owned selected title: never touch renderer.
  c.registerBack248();back=(OnBackAnimationCallback)c.platformBack248[1];
  c.active.videoHistory248.entry.page=0;
  Object own=new Object();c.fragment=own;VideoTabInlineController248.activePlayer=own;
  VideoTabInlineController248.lookups=0;int before=a.commits;
  start(back,1);step(back,.5f,1);eq(title.x,-8);eq(title.alpha,.925f);eq(other.x,0);
  step(back,.75f,1);step(back,.25f,1);eq(title.x,-4);check(VideoTabInlineController248.lookups==1);
  back.onBackCancelled();eq(title.x,0);eq(title.alpha,1);check(a.commits==before && title.hooks.isEmpty());
  start(back,0);step(back,.25f,0);eq(title.x,4);back.onBackInvoked();check(a.commits==++before);eq(title.x,0);
  start(back,0);step(back,.75f,0);c.host.generation++;step(back,.25f,0);eq(title.x,0);back.onBackInvoked();check(a.commits==before);
  // The wrong/missing player, fullscreen, disabled, secure or invalid edge may
  // not acquire the new playback token nor block ordinary Back after a tab change.
  for(int i=0;i<7;i++){
   VideoTabInlineController248.activePlayer=i==0?null:i==1?new Object():own;
   c.fullscreen=i==2;a.window.p.flags=i==3?8192:0;a.motion=i!=4;chip.selected=i!=5;
   start(back,i==6?2:0);step(back,.9f,0);eq(title.x,0);eq(title.alpha,1);
   c.host.generation++;back.onBackInvoked();check(a.commits==++before&&title.hooks.isEmpty());
  }
  c.fullscreen=false;a.window.p.flags=0;a.motion=chip.selected=true;
  VideoTabInlineController248.activePlayer=own;c.unregisterBack248();c.active.videoHistory248.entry.page=1;
'''
assert l in s;q.write_text(s.replace(l,payload+l))
