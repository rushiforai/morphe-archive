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
assert "Paint.Style.STROKE" not in glow and "Math.hypot(" in glow
assert "v.getOverlay().remove(halo)" not in glow
assert "now-lastComposeDraw>1000" in glow
assert "ValueAnimator.areAnimatorsEnabled()" in glow
assert "CartPillGlow.bindLegacy(view)" in cart
assert "snapshot.amount!=null&&snapshot.quantity>0&&!old.equals(snapshot)" in cart
assert "NATIVE_PILL_ID=0x7f0b05aa" in glow and "owner.findViewById(NATIVE_PILL_ID)" in glow
assert 'pill="r"' not in glow and 'pill="d"' not in glow
assert "Outer halo drawn" in glow and "Outer modifier failed:" in glow
assert "HALO_DP=48f" in glow and "c.clipOutPath(" not in glow
assert "dark?DARK_HALO:LIGHT_HALO" in glow and "tone(palette" in glow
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
print("Cart soft glow drawing, exact modifier, lifecycle and bounded pulse source guards passed")

# Raw instruction words re-read from target 18.44.0 original APK.
# Both have the same method reference; only the earlier call belongs to pill.
fixture=[(499,[0x2071,0x4f91,0x0083,0x030c]),(949,[0x2071,0x4f91,0x006e,0x060c])]
def clip_match(entry):
    offset,(opcode,method,args,result)=entry
    return offset<543 and opcode==0x2071 and method==0x4f91 and (args&15)==3 and ((args>>4)&15)==8 and (result&255)==0x0c and (result>>8)==3
assert [offset for offset,words in fixture if clip_match((offset,words))]==[499]
print("Original APK duplicate clip operand fixture passed")

# Diffuse lights share the measured edge and use independent smooth motion.
assert "FLOW_MS" not in glow and "angle+dt" not in glow and "blend(hues,i)" in glow
assert "drift(time" in glow and "texture.setPixels" in glow and "rim.setStrokeWidth" not in glow
assert glow.count("Bitmap.createBitmap")==1 and "if(texture==null)" in glow
assert "postFrameCallbackDelayed" in glow and "FRAME_DELAY_MS=24L" in glow
assert "now-lastComposeDraw>1000||!flowEnabled()" in glow
assert "scheduleSelf(tick,now+FRAME_DELAY_MS)" in glow and "bloom.stopFrames()" in glow
assert "CartPillGlow.resumed(a)" in cart and "CartPillGlow.paused(a)" in cart
assert "foreground.get()!=null&&LiveCartValue.glowEnabled()&&ValueAnimator.areAnimatorsEnabled()" in glow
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
print("scoped missing-tab cart rendering and native checkout contracts passed")

for ns in ("blinkit","blinkitlit"):
    folder=base.parent.parent/ns/"extension"
    source=(folder/"CartPillGlow.java").read_text()
    assert "c.clipOutPath(" not in source and "c.drawBitmap(texture" in source
    assert "if(lastRatio==ratio)return;" in source
    gate=(folder/"VibrationGate.java").read_text()
    for event in ("onScrollProgress","onScrollLimit","onSnapToItem"):
        assert "if(!RuntimePreferences.haptics())provider."+event in gate
order=(base/"OrderHistoryNavigation.java").read_text()
assert "LocalCartStrip.attachHistoryController(a,controller)" in order
assert 'Object root=field(controller,"b"),bar=field(controller,"d")' in local
assert 'getMethod("getCurrentSelectedTab").invoke(bar)' in local
assert 'return "Order Again".equalsIgnoreCase(name)' in local
assert "historyBindings" in local and "if(existing!=null)existing.dispose()" in local
assert "Cart pill mounted" in local and "Waiting for visible selected history tab" in local
print("Seamless edge feather and native controller-based Order Again cart guards passed")


    

# Execute the production pixel packer for both apps against opaque palette input.
import re, tempfile, subprocess
from pathlib import Path
for package in ("blinkit", "blinkitlit"):
    code = Path(f"extensions/extension/src/main/java/dev/vtsal/{package}/extension/CartPillGlow.java").read_text()
    assert "pixels[k]=glowPixel(rgb[i],(int)fade);" in code
    method = re.search(r"private static int glowPixel\([^}]+}", code).group()
    with tempfile.TemporaryDirectory() as folder:
        test = Path(folder)/"GlowPixelTest.java"
        test.write_text("class GlowPixelTest {"+method+"""
            public static void main(String[] args){
                for(int color:new int[]{0xff19ffcf,0xff3eff43,0xffffdd26,0xff00c696,0xff00b531,0xfff0a700})
                    for(int a=0;a<=255;a++){
                        int pixel=glowPixel(color,a);
                        if((pixel>>>24)!=a || ((pixel^color)&0xffffff)!=0)
                            throw new AssertionError("Wrong alpha or RGB at "+a);
                    }
            }
        }""")
        subprocess.run(["java",str(test)],check=True)
    assert "power[i]=power[N+i]=" in code and "rgb[i]=rgb[i+N]=" in code
    assert "Math.cos(" not in code and "blend(widths,i)" in code
print("Both cart renderers preserved all 256 alpha levels across dark and light palettes")

for folder in [base,Path(str(base).replace("/blinkit/","/blinkitlit/"))]:
    code=(folder/"CartPillGlow.java").read_text()
    assert "AmoledTheme.currentNight()" in (folder/"SettingsStyle.java").read_text()


    assert code.count("drawContent.invoke(draw)")==1
    assert "finally{drawContent.invoke(draw);}" in code
    for replacement in ("add(skin)", "face(", "drawText(", "setLayoutParams(", "setPadding(", "c.scale(", "fullW", "oldThumbs"):
        assert replacement not in code, replacement
    assert "dark?.60f:.73f" in code and "1f+x*24f" in code
    assert "border(c,v.getWidth(),v.getHeight()" in code
    assert "CartValuePolicy.label(" in (folder/"LiveCartValue.java").read_text()
print("Both variants retain native content, native bounds and live price")
