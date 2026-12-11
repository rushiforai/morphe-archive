from pathlib import Path
base=Path("extensions/extension/src/main/java/dev/vtsal/blinkit/extension")
glow=(base/"CartPillGlow.java").read_text()
cart=(base/"LiveCartValue.java").read_text()
patch=Path("patches/src/main/kotlin/dev/vtsal/blinkit/patches/LiveCartValuePatch.kt").read_text()
assert "pillCall.startRegister == 2 && pillCall.registerCount == 6" in patch
assert "pillClip.index to glowHook" not in patch
assert "composeModifier" not in patch
assert "clipCall.registerC == 3 && clipCall.registerD == 8" in patch
assert "val clipCandidates = code.withIndex().filter" in patch
assert "index < pillBackground.index" in patch
assert "(clipResult as? OneRegisterInstruction)?.registerA == 3" in patch
assert "check(clipCandidates.size == 1)" in patch
assert "val pillClip = clipCandidates.single()" in patch
assert "val pillClip = code.withIndex().single" not in patch
assert "pillClip.index < pillBackground.index" in patch
assert glow.count("drawContent.invoke(draw)")==1
assert 'getField("a").get(null)' in glow
assert "Paint.Style.STROKE" not in glow and "paint(canvas,w,h" not in glow
assert "dist/1.6" not in glow and "dist+1.0" in glow
assert "float feather=.65f*d" in glow and "edge=edge*edge*(3-2*edge)" in glow
assert "v.getOverlay().remove(halo)" not in glow
assert "now-lastComposeDraw>90" in glow
assert "ValueAnimator.areAnimatorsEnabled()" in glow
assert "CartPillGlow.bindLegacy(view)" in cart
assert "snapshot.amount!=null&&snapshot.quantity>0&&!old.equals(snapshot)" in cart
assert "NATIVE_PILL_ID=0x7f0b05aa" in glow and "owner.findViewById(NATIVE_PILL_ID)" in glow
assert 'pill="r"' not in glow and 'pill="d"' not in glow
assert "Outer halo drawn" in glow and "Outer modifier failed:" in glow
assert "HALO_DP=18f" in glow and "c.clipOutPath(interior)" in glow
assert "dark?DARK_HALO:LIGHT_HALO" in glow and "Math.exp(-.5*dist*dist/49.0)" in glow
assert "c.drawBitmap(bitmap" in glow and "if(dist<=-1.0||dist>=pad)continue" in glow
assert "CartPillGlow.install(app)" in cart and "SettingsStyle.dark(v.getContext())" in glow
assert "outer(c,w,h,d,pulse(now),1f,dark())" in glow
assert "parentCandidates.singleOrNull()" in patch and "composeOuterModifier" in patch
assert "call.registerC == 4 && call.registerD == 3" in patch
assert "return full!=null?full:best" in glow
assert "h.getOverlay().add(bloom)" in glow and "h.getOverlay().remove(bloom)" in glow
assert "tree=null;removeBloom()" in glow and "if(!show){if(haloHost.get()!=null){removeBloom()" in glow
assert "a!=v.getRootView()&&a.getId()!=android.R.id.content" in glow
assert "setClipChildren(" not in glow and "setClipToPadding(" not in glow
assert all(x not in glow for x in ["getDecorView","WindowManager","setBackground(","setPadding(","setLayoutParams("])
print("Cart border-only drawing, exact modifier, lifecycle and bounded pulse source guards passed")

# Raw instruction words re-read from target 18.44.0 original APK.
# Both have the same method reference; only the earlier call belongs to pill.
fixture=[(499,[0x2071,0x4f91,0x0083,0x030c]),(949,[0x2071,0x4f91,0x006e,0x060c])]
def clip_match(entry):
    offset,(opcode,method,args,result)=entry
    return offset<543 and opcode==0x2071 and method==0x4f91 and (args&15)==3 and ((args>>4)&15)==8 and (result&255)==0x0c and (result>>8)==3
assert [offset for offset,words in fixture if clip_match((offset,words))]==[499]
print("Original APK duplicate clip operand fixture passed")

# Exterior alpha profile independent of Android hardware mask filters.
import math
for peak in (192,163):
    alpha=lambda d: round(peak*math.exp(-.5*d*d/49)*min(1,(18-d)/4)*220/255) if 0<d<18 else 0
    assert alpha(4)>110 and alpha(8)>60 and alpha(12)>25
    assert alpha(4)>alpha(8)>alpha(12)>alpha(17)>alpha(18)==0
    assert alpha(-1)==0
print("External continuous Gaussian alpha profile passed")

# Flow geometry and the lifecycle-bound scheduler retain the confirmed outer renderer.
assert "FLOW_MS=6400L" in glow and "FLOW_FRAMES=16" in glow
assert "flowWeight(s,phase)" in glow and "perimeter(px,py,w,h)" in glow
assert "c.drawBitmap(movingA" in glow and "c.drawBitmap(movingB" in glow
assert "postFrameCallbackDelayed" in glow and "FRAME_DELAY_MS=24L" in glow
assert "now-lastComposeDraw>90||!flowEnabled()" in glow
assert "scheduleSelf(tick,now+FRAME_DELAY_MS)" in glow and "bloom.stopFrames()" in glow
assert "CartPillGlow.resumed(a)" in cart and "CartPillGlow.paused(a)" in cart
assert "foreground.get()!=null&&LiveCartValue.glowEnabled()&&ValueAnimator.areAnimatorsEnabled()" in glow
# Asymmetric highlights travel around the perimeter, wrap without a seam,
# and never change the Gaussian distance mask or pill interior.
def wave(x,power): return (.5+.5*math.cos(2*math.pi*x))**power
def weight(s,phase): return min(1,wave(s-phase,5)+.38*wave(s-phase-.43,9))
for phase in (0,.15,.5,.85):
    assert weight(phase,phase)>.95
    assert .3<weight(phase+.43,phase)<.5
    assert weight(phase+.72,phase)<.1
    assert abs(weight(.17,phase)-weight(.17,phase+1))<1e-10
assert weight(.1,.1)>weight(.1,.6)
print("Asymmetric flowing glow, seamless cycle and visibility scheduling guards passed")

local=(base/"LocalCartStrip.java").read_text()
nav=(base/"InsightsNavigation.java").read_text()
history=(base/"EmbeddedHistoryInsets.java").read_text()
assert "LocalCartStrip.attachHistory(host,view)" in history
assert "LocalCartStrip.attachInsights(activity,mount,bar,()->active==this)" in nav
assert "localCart.dispose()" in nav and "InsightsNavigation.coveringStockCart()" in glow
assert "stockOrderSelected(bar)" in local and "if(visible(stock))allowed=false" in local
assert "LiveCartValue.localLabel()" in local and "LiveCartValue.localImages()" in local
assert "if(label==null)" in local and "LocalCartStrip.paused(a)" in cart
assert "grofers://cart" in local and 'getMethod("e",Context.class,action)' in local
assert 'getMethod("v").invoke(row)' in cart and 'getMethod("I",ImageView.class)' in local
assert "CartPillGlow.drawLocal(c,pill)" in local and "clearImages()" in local
assert "onViewDetachedFromWindow" in local and "removeView(old)" in local
print("No crisp glow stroke; scoped missing-tab cart rendering and native checkout contracts passed")

# Edge alpha is continuous at the capsule boundary. No hollow ring.
def edge_alpha(d):
    if d<=-1 or d>=18:return 0
    e=min(1,d+1);e=e*e*(3-2*e)
    return round(192*math.exp(-.5*d*d/49)*min(1,(18-d)/4)*e)
assert edge_alpha(0)==192 and edge_alpha(.5)>180
assert edge_alpha(-1)==0 and edge_alpha(-.5)>0
assert edge_alpha(0)>edge_alpha(4)>edge_alpha(8)>edge_alpha(12)>edge_alpha(18)
order=(base/"OrderHistoryNavigation.java").read_text()
assert "LocalCartStrip.attachHistoryController(a,controller)" in order
assert 'Object root=field(controller,"b"),bar=field(controller,"d")' in local
assert 'getMethod("getCurrentSelectedTab").invoke(bar)' in local
assert 'return "Order Again".equalsIgnoreCase(name)' in local
assert "historyBindings" in local and "if(existing!=null)existing.dispose()" in local
assert "Cart pill mounted" in local and "Waiting for visible selected history tab" in local
print("Seamless edge feather and native controller-based Order Again cart guards passed")
