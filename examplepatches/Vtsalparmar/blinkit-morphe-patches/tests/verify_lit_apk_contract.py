"""Check exact Lit APK reflection contracts (defined DEX classes, not mere references)."""
import struct, zipfile, re, sys
from pathlib import Path
def inspect_dex(b):
 U=lambda o:struct.unpack_from('<I',b,o)[0]
 H=lambda o:struct.unpack_from('<H',b,o)[0]
 def leb(p):
  n=0
  for i in range(5):
   v=b[p+i];n|=(v&127)<<(7*i)
   if v<128:return n,p+i+1
  raise ValueError('bad leb')
 strs=[]
 for i in range(U(56)):
  _,p=leb(U(U(60)+4*i));e=b.index(b'\0',p);strs.append(b[p:e].decode('utf-8','replace'))
 ts=[strs[U(U(68)+4*i)] for i in range(U(64))]
 ps=[]
 for i in range(U(72)):
  p=U(76)+12*i;args=U(p+8)
  ps.append((ts[U(p+4)],[ts[H(args+4+2*j)] for j in range(U(args))] if args else []))
 fs=[]
 for i in range(U(80)):
  p=U(84)+8*i;fs.append((ts[H(p)],strs[U(p+4)],ts[H(p+2)]))
 ms=[]
 for i in range(U(88)):
  p=U(92)+8*i;ms.append((ts[H(p)],strs[U(p+4)],*ps[H(p+2)]))
 classes={}
 for i in range(U(96)):
  p=U(100)+32*i;c=ts[U(p)];a=U(p+8);s=ts[a] if a!=0xffffffff else None;data=U(p+24)
  ifaces=U(p+12);ints=[ts[H(ifaces+4+2*j)] for j in range(U(ifaces))] if ifaces else []
  values={'super':s,'interfaces':ints,'fields':[],'methods':[]}
  if data:
   counts=[]
   for j in range(4):v,data=leb(data);counts.append(v)
   for n in counts[:2]:
    idx=0
    for j in range(n):
     v,data=leb(data);idx+=v;acc,data=leb(data);values['fields'].append((*fs[idx][1:],acc))
   for n in counts[2:]:
    idx=0
    for j in range(n):
     v,data=leb(data);idx+=v;acc,data=leb(data);code,data=leb(data);values['methods'].append((*ms[idx][1:],acc))
  classes[c]=values
 return classes

classes={}
with zipfile.ZipFile(sys.argv[1]) as apk:
    for name in apk.namelist():
        if re.fullmatch(r"classes\d*\.dex",name):
            classes.update(inspect_dex(apk.read(name)))
assert classes, "No DEX definitions found"

def descriptor(name):
    return "L"+name.replace(".","/")+";"

def field(owner,name,kind):
    assert any(f[0]==name and f[1]==kind for f in classes[descriptor(owner)]["fields"]), (owner,name,kind)

def method(owner,name,result):
    assert any(m[0]==name and m[1]==result and not m[2] and m[3]&1
               for m in classes[descriptor(owner)]["methods"]), (owner,name,result)

# Exact class-name strings across the Lit extension; ignore package-prefix strings.
source=Path("extensions/extension/src/main/java/dev/vtsal/blinkitlit/extension")
literals={name for path in source.glob("*.java") for name in re.findall(
    r'"((?:com\.blinkit|com\.zomato|androidx|kotlinx|com\.google\.android\.gms\.maps)\.[\w.$]+)"',
    path.read_text()) if not name.endswith(".")}
missing=sorted(name for name in literals if descriptor(name) not in classes)
assert not missing, missing

# Direct reflection contracts used by the live cart reader.
cart="com.blinkit.quickdelivery.base.cart.f"
container="com.blinkit.quickdelivery.service.store.cart.state.models.CartContainer"
item="com.blinkit.commons.core.cart.models.CartItemData"
ui="com.blinkit.commons.core.cart.models.CartItemUiData"
method(cart,"p",descriptor(container))
method(container,"b","Ljava/util/List;")
method(item,"d",descriptor(ui))
for name,result in (("r","D"),("e","I"),("g","I"),("s","I")):
    method(item,name,result)
for name,result in (("C","I"),("U","Ljava/lang/Double;"),("T","Ljava/lang/Double;"),("Y","Ljava/lang/Integer;"),("v","Ljava/lang/String;")):
    method(ui,name,result)
method("com.blinkit.quickdelivery.service.database.cart.a0","b",descriptor(item))

# Exact field types used by the indicator and order-history integration.
bar="com.blinkit.consumerapp.ui.bottomnavbar.BottomNavBar"
field(bar,"W0","F")
field(bar,"V0","Landroid/graphics/RectF;")
field("com.blinkit.consumerapp.ui.bottomnavbar.i","b","Landroid/widget/FrameLayout;")
field("com.blinkit.consumerapp.ui.bottomnavbar.i","d",descriptor(bar))
params=descriptor("com.blinkit.commons.core.models.ApiParams")
field("com.blinkit.commonwidgetized.compose.screens.viewmodel.ComposeCwViewModel","Z0",params)
field("com.blinkit.commonwidgetized.ui.ui.viewmodel.CwViewModel","u1",params)
field("com.blinkit.commons.core.models.Pagination","nextApiParams",params)
field("com.blinkit.commons.core.models.Pagination","nextUrl","Ljava/lang/String;")
print(f"Verified {len(literals)} Lit class literals and critical cart/history/navigation reflection contracts against {len(classes)} DEX classes.")

# Exact active tracking bind and native response fields.
v2="com.blinkit.commons.ui.ui.snippets.crystalMapSnippetV2."
field(v2+"CrystalMapSnippetV2VH","d","F")
field(v2+"CrystalMapSnippetV2Data","mapData",descriptor("com.blinkit.commons.ui.base.data.MapData"))
for name in ("bCarouselData","mediaCarousel","mediaContent","expanded"):
    assert any(f[0]==name for f in classes[descriptor(v2+"CrystalMapSnippetV2Data")]["fields"]),name
for name in ("items","headerItems"):
    field("com.blinkit.commons.ui.base.data.CrystalResponseV2",name,"Ljava/util/List;")
assert any(m[0]=="setData" and m[1]=="V" and m[2]==[descriptor(v2+"CrystalMapSnippetV2Data")] for m in classes[descriptor(v2+"CrystalMapSnippetV2VH")]["methods"])
print("Tracking model and map binding contracts verified")

# Standalone tracking masthead: verify actual field types in the APK.
pager="com.blinkit.commons.ui.ui.customviews.qdzviewpagerv2.BViewPagerData"
monet="com.blinkit.commons.ui.ui.crystal.monetCarousel.CrystalCarouselData"
card="com.blinkit.commons.ui.ui.snippets.type68.BVImageTextSnippetType68Data"
for owner in (pager,monet): field(owner,"items","Ljava/util/List;")
field(card,"overlayBadgesData","Ljava/util/Map;")
field(card,"bottomOverlayButton",descriptor("com.zomato.ui.atomiclib.data.button.ButtonData"))
field(card,"mediaContent",descriptor("com.zomato.ui.lib.data.media.Media"))
field("com.blinkit.commons.ui.models.OverlayBadgeData","text",descriptor("com.zomato.ui.atomiclib.data.text.TextData"))
field("com.blinkit.commonwidgetized.core.models.snippet.CwBaseSnippetModel","data",descriptor("com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData"))
field("com.blinkit.commonwidgetized.ui.models.page.response.CwPageResponse","response",descriptor("com.blinkit.commonwidgetized.ui.models.response.CwResponse"))
field("com.blinkit.commonwidgetized.ui.models.response.CwResponse","snippets","Ljava/util/List;")
field("com.blinkit.commonwidgetized.core.models.page.response.pagelevel.sticky.CwPageLevelStickyDetails","stickyHeaderSnippets","Ljava/util/List;")
vm="com.blinkit.commonwidgetized.ui.ui.viewmodel.CwViewModel"
track="com.blinkit.quickdelivery.quickDeliveryCrystalPage.view.cwtrackorder.viewmodel.CwTrackOrderViewModel"
assert classes[descriptor(track)]["super"]==descriptor(vm)
print("Verified standalone tracking ad card and CW response contracts")
