"""Validate the emitted Shorts playback route and keep approved native/normal owners pinned."""
import hashlib,re,sys
from pathlib import Path
parent,candidate,cache,helper,material,native=map(Path,sys.argv[1:])
roots=dict(helper=helper,material=material,native=native)
def require(ok,msg):
 if not ok:raise AssertionError(msg)
pins={'helper': {'e/e/a/FullscreenViewport209$Band': 'e95c1b14e40e4a4d75c6671e20e77ee954482a380d523cb688a9f6906565e0ce', 'e/e/a/PageGlass257': 'f6a62394da454cb385769ae183d2776336d0a56eb18281315c21c8d9881595a1', 'e/e/a/PageGlass257$Band': 'a8af5af72497d9bd6880a28b976eae94c0227e28ae8ae7f84366f3f9c5c4b7a1', 'e/e/a/PlayerFrame202': 'ebe99196d9ac113f980b6735ebf084a275f4a5fff5e88442bb02721288ec8c31', 'e/e/a/PlayerIcons': '5ff41a0c49524bf6a2de08491e0d0da8547529a7f7300a06190f180f3705d737', 'e/e/a/PlayerIcons$Icon': '8024d950627e9febab6afb0e6a23b1ba624bf525654605b8f6baf264ca8c97b5', 'e/e/a/PlaybackMorphOwner265': 'c155405a28ec136427755cd103a8b132a8ca22d9b9750a8a7b467176c4a12cb2', 'e/e/a/PlaybackIconShadow265': 'de388397c19a939bf08c35b4c03ef8112a594bf929ff5c1b2adec48a4353c323', 'e/e/a/PlayerOverlayMotion265': '988a4cb0653d2c7cf4c1561b89a678ab8347e8da6ad51ea5c4635b3aef5f41e5', 'e/e/a/RoundSeek308': '52653ca5bb69cd2785322c683efda2cd8801fb89b7dfb0b536961071bcb9be74', 'e/e/a/SeekFeedback219': 'f0fed69117aa9932f1e115b22b4c1e39050d9412283a5d237bd85a9d835a3e3d', 'e/e/a/SeekFeedback239': '8733a8206f21dec29ffd2180e68e7187f07e87ccccb24b287b2897d7214a9d41', 'e/e/a/PlayerGestures219': 'b9816afe05765c1721dd573c7fee18bdc0fc92bb96f6cf7ea0cf39a34b15326a', 'e/e/a/SocialGlyph265': '2d1a63c8f215e5a2337434e5949e36aa1ff73776ae021db15b3ccaf3a99864bf', 'e/e/a/SocialActions265': 'ddb02002d01463d20a9504e80a03a7c0b807256d69db8ac630567bd99485e6b3', 'e/e/a/VideoDetails$LikeIcon': '2b24f65dc37a95bd38dfd2b9a2828d0538cd2f5d200351a4f487cf526659762f', 'e/e/a/VideoDetails$FollowIcon': '29647afb28565eca152a622211ca8aef4aee37a9549a47bffbe1ea2b88f55828', 'e/e/a/DetailData': '07c87bcbcfc6dad1ca73552c23e90f5f4ef2f9e9b88c3a0f07b8b8ff0b357963', 'e/e/a/PortraitTimeline213$State': '3d0c2bb2b4de133424832b297c1113ab15f34a0f41507db5393f171de10af57d'}, 'material': {'e/e/a/FullscreenComment313': 'bffe110543a2f8992e43f5251dd2a3adb6e69205ccd3d5ac59e559179cf8a639', 'e/e/a/CommentDraft314': '187ad15593dde4da7bfe2e466558cffb0eeadba640797ce08c503c1a5fd9fd0d', 'e/e/a/CommentInput315': 'da98214e189ef9a71f2e58279288a32a548b563f8640b3a0af7e47a78cd69890', 'e/e/a/PlayerPanel310': '6ed98b701e07084d54da07736e29dab331a9b9b4b42c8495cd25f34c702efac4'}, 'native': {'e/e/a/a3': '7fb8dd3f3ecb271ce17a260ff3e405841ad43b7b63ad6906e208cc0f59f16152', 'e/e/a/h1': '6aa8ab8148d851fb2b5f33e570f5fed2500ab460a4ddb8faf7a7dd9f44fe6966', 'e/e/a/x2': 'c54d919c116466bc909e9ae1c80066261834c6c9a697232f27db406371fbc10f', 'com/sauzask/nicoid/NicoidVideoFragment': 'dca36a11c7925da3f0120b2e69d4c63c1004c6f4d8952794cbfecb7f32dfb149', 'com/sauzask/nicoid/NicoidVideoActivity': '9ff94d5d1c4005b7fb44d081c1c02ffdf0e6bb11cb525999658a5a7b19457725'}}
for kind, owners in pins.items():
 for owner, digest in owners.items():
  p=roots[kind]/(owner+'.smali')
  require(hashlib.sha256(p.read_bytes()).hexdigest()==digest,'normal/reference owner changed: '+kind+':'+owner)
def f(n,kind='helper'):return (roots[kind]/('e/e/a/'+n+'.smali')).read_text()
def body(n,method,kind='helper'):
 hits=[x for x in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',f(n,kind)) if (' '+method+'(') in x.splitlines()[0]]
 require(len(hits)==1,'ambiguous or absent method '+n+'.'+method);return hits[0]
def has(n,method,*calls):
 m=body(n,method)
 for c in calls:require(c in m,'missing '+n+'.'+method+' -> '+c)
normal_pins={'bindGlass255': 'b74c9fee9f7f5d97ca470edbd6466a9717003de0d03eea166f929947216c11d9', 'glassPreferenceChanged255': 'c8f509791220d8119df8cbeb736dc9cd64583fa81b8de7a7cec584e0e091a6d2', 'glassAfterLayout255': '91df94eae5be305128ffbc000a9e9bf7be87c64e504c82e7397ed1118d421de5', 'nativeBackground253': 'ad3195e7727651168c66a2ac72fc0df7d649ffddadcbaaa83e0dd15e3056d04d', 'nativeColor253': '497a90dcfc104ea5f4c02737e2e9ef49d3b695fadf4871bfbd6ba5ca537029b8', 'nativeDrawable253': '2df755cf830e06b0d5a4a110ad1faf8e128679d64c7db41bc3269f9b02919a13', 'addGlassPanel253': '43d53fbcc75f48eaec4bfe74604900cd21f45c1bc751251d7b1e6515790845fc', 'ownedGlass253': '194481c2b534381bfc54438bbf2c8d445b275ec7f8d58d8f4f236349dbefbc38', 'removeGlassPanel253': '4d57a429d11cc598174ec3cc8ffed88575ed11625941a8015020bbcaeeb3f035', 'restoreGlass253': '00fa66b7248d768ac78e32e87a3711f452b7edc7cb97a110e84dbc3a795116a3'}
for method,d in normal_pins.items():
 require(hashlib.sha256(body('NormalVideoInsets',method).encode()).hexdigest()==d,'normal method changed '+method)
has('ModernShorts','install','ShortsPlayer276;->install(','Review181;->shortOverlay','setOnClickListener')
has('ModernShorts','liftController','ShortsPlayer276;->layout(')
has('ModernShorts','icon','ShortsPlayer276;->icon(')
has('Review181','compose','ShortsPlayer276;->openComment(')
has('Review181$2','run','DetailData;->matchesWatch','ShortsPlayer276;->social(')
has('ShortsPlayer276','openComment','->isEnabled()Z','->hasOnClickListeners()Z','->performClick()Z')
has('ShortsPlayer276$Layout','frame','nicoid_glass_normal_controls','->bindGlass()V','NormalVideoInsets;->syncShortPanel276')
has('ShortsPlayer276$Layout','resolveOwner','PlayerGestures219;->owner','NormalVideoInsets;->nativeShortRoot276')
has('PlayerGestures219','owner','"v"','PlayerGestures219;->get')
has('ShortsPlayer276$Layout','bindGlass','NormalVideoInsets;->bindGlass255','NormalVideoInsets;->applyShortGlass276')
has('ShortsPlayer276$Layout','update','PlayerFrame202;->normal','NormalVideoInsets;->syncShortPanel276')
has('ShortsPlayer276$Layout','close','NormalVideoInsets;->clearShortPanel276','->removeView(')
has('PlaybackPresentation','normalShort','ShortsPlayer276;->exit','->removeOnGlobalLayoutListener')
has('ShortsPlayer276$Layout','onViewDetachedFromWindow','NormalVideoInsets;->applyShortGlass276','NormalVideoInsets;->clearShortPanel276')
has('NormalVideoInsets','nativeShortRoot276','NicoidVideoFragment;->x1')
has('NormalVideoInsets','bindGlass255','NicoidVideoFragment;->x1','NormalVideoInsets;->glassPreferenceChanged255')
has('NormalVideoInsets','glassPreferenceChanged255','NicoidVideoFragment;->H1','nicoid_glass_normal_controls','NormalVideoInsets;->updateGlass253','NormalVideoInsets;->restoreGlass253')
has('NormalVideoInsets','updateGlass253','NormalVideoInsets;->applyPanels276')
has('NormalVideoInsets','applyShortGlass276','NormalVideoInsets;->applyPanels276','NormalVideoInsets;->restoreGlass253')
has('NormalVideoInsets','applyPanels276','titlebar','topmenulay','controller','PlayerButtons192;->host','NormalVideoInsets;->addGlassPanel253')
has('NormalVideoInsets','addGlassPanel253','FullscreenViewport209$Band;-><init>')
has('FullscreenViewport209$Band','drawPanel253','->drawGlass15')
has('FullscreenViewport209$Band','drawGlass15','PageGlass257;->band')
has('ShortsPlayer276','social','VideoDetails;->addLike','VideoDetails;->bindOwner')

# Normal originally invokes addLike(LinearLayout,JSONObject). The only new
# branch is whether to add the pre-existing advertising UI; all normal calls
# use true, Shorts uses false, existing like action owner and artwork pinned.
vd=f('VideoDetails')
normal_overload=next(m for m in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',vd) if 'addLike(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V' in m.splitlines()[0])
short_overload=next(m for m in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',vd) if 'addLike(Landroid/widget/LinearLayout;Lorg/json/JSONObject;Z)V' in m.splitlines()[0])
require('const/4 v0, 0x1' in normal_overload and 'VideoDetails;->addLike(Landroid/widget/LinearLayout;Lorg/json/JSONObject;Z)V' in normal_overload,'normal addLike not forwarded with ads enabled')
require('if-eqz p2' in short_overload and 'Nicoad190;->attach' in short_overload and 'SocialActions265;->bindLike' in short_overload,'Shorts/no-ad condition or native social callback changed')
has('ShortsPlayer276','social','nicoid_like','VideoDetails;->addLike','VideoDetails;->bindOwner')
has('ShortsPlayer276','metadata','PlayerPanel310;->face')
has('ShortsPlayer276','fallbackInput','PlayerPanel310;->face','CommentInput315;->configure')
require('setStroke' not in body('Review181','shortOverlay'),'old Shorts input outline')
require('ShortsPlayer276;->metadata' in body('Review181','shortOverlay'),'new shared input styling absent')
require('FullscreenComment313;->show' in f('h1','native') and 'FullscreenComment313;->show' in f('x2','native'),'native composer callbacks lost')
require('PlayerPanel310;->composer' in f('FullscreenComment313','material') and 'CommentDraft314;->bind' in f('FullscreenComment313','material'),'native composer styling/draft lost')
print('PASS actual emitted Shorts native controls/shared normal selector/cleanup/input and unchanged 28 reference owners, 10 normal methods')
