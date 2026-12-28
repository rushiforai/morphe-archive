"""Verify exact AMOLED hook contracts using original APK DEX definitions."""
import struct,zipfile,re,sys
def read_dex(b):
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
     v,data=leb(data);idx+=v;acc,data=leb(data);code,data=leb(data);values['methods'].append((*ms[idx][1:],acc,code))
  classes[c]=values
 return classes,strs,ts,fs,ms
# instruction width for ordinary DEX 035/039 opcodes
W=[1]*256
for op in [0x02,0x05,0x08,0x13,0x15,0x16,0x19,0x1a,0x1c,0x1f,0x20,0x22,0x23,0x29,0xfe,0xff]:W[op]=2
for a,b in [(0x2d,0x3e),(0x44,0x6e),(0x90,0xb0),(0xd0,0xe3)]: 
 for op in range(a,b):W[op]=2
for op in [0x03,0x06,0x09,0x14,0x17,0x1b,0x24,0x25,0x26,0x2a,0x2b,0x2c,0xfc,0xfd]:W[op]=3
for a,b in [(0x6e,0x73),(0x74,0x79)]:
 for op in range(a,b):W[op]=3
W[0x18]=5;W[0xfa]=4;W[0xfb]=4
def insns(b,code):
 if not code:return
 n=struct.unpack_from('<I',b,code+12)[0];p=code+16;v=struct.unpack_from('<%dH'%n,b,p);i=0
 while i<n:
  word=v[i];op=word&255;w=W[op]
  if word==0x0100:w=4+v[i+1]*2
  elif word==0x0200:w=2+v[i+1]*4
  elif word==0x0300:w=4+(v[i+1]*(v[i+2]+(v[i+3]<<16))+1)//2
  if i+w>n:break
  yield i,op,v[i:i+w];i+=w
def ref(op,words,strs,ts,fs,ms):
 if op==0x1a:return strs[words[1]]
 if op==0x1b:return strs[words[1]+(words[2]<<16)]
 if op in (0x1c,0x1f,0x20,0x22,0x23,0x24,0x25):return ts[words[1]]
 if 0x52<=op<=0x6d:return fs[words[1]]
 if 0x6e<=op<=0x72 or 0x74<=op<=0x78:return ms[words[1]]
 return None
def load(apk):
 z=zipfile.ZipFile(apk)
 for n in z.namelist():
  if re.fullmatch(r'classes\d*\.dex',n):
   b=z.read(n);a=read_dex(b);yield n,b,a

if __name__ == "__main__":
    # This is a structural check against definitions and bytecode, not a device test.
    # Usage: python3 tests/verify_amoled_apk_contract.py BASE_APK lit|regular
    assert len(sys.argv)==3 and sys.argv[2] in ("lit","regular")
    variant=sys.argv[2]
    wanted={
        "Lcom/blinkit/BlinkitApplication;",
        "Lcom/blinkit/consumerapp/ui/base/ViewBindingBottomSheetFragment;",
        "Lcom/blinkit/consumerapp/ui/screens/address/searchAddress/view/SearchAddressBottomSheet;",
        "Lcom/zomato/ui/atomiclib/utils/"+("u0" if variant=="lit" else "v0")+";",
        "Lcom/zomato/ui/atomiclib/utils/g;",
        "Lcom/blinkit/blink/config/compose/theme/context/a;",
        "Lcom/blinkit/blink/config/compose/color/resolver/a;",
        "Lcom/blinkit/blink/config/core/color/spec/b;",
        "Landroidx/compose/ui/graphics/u;",
        "Lcom/zomato/ui/atomiclib/AppThemeType;",
        "Lcom/blinkit/blink/config/core/appearance/BlinkAppearance;",
    }
    defined={}
    for _,b,(cl,st,ts,fs,ms) in load(sys.argv[1]):
        for name in wanted & cl.keys():
            assert name not in defined,name
            defined[name]=(cl[name],b,st,ts,fs,ms)
    assert wanted==defined.keys(),wanted-defined.keys()

    def check_field(owner,name,typ,flags):
        assert (name,typ,flags) in defined[owner][0]["fields"],(owner,name,typ)
    def check_method(owner,name,ret,params,flags,registers):
        cls,b,st,ts,fs,ms=defined[owner]
        hits=[x for x in cls["methods"] if x[:3]==(name,ret,params)]
        assert len(hits)==1,(owner,name,hits)
        _,_,_,acc,offset=hits[0]
        assert acc==flags and struct.unpack_from("<H",b,offset)[0]==registers,(owner,name)
        return [(op,words,ref(op,words,st,ts,fs,ms)) for _,op,words in insns(b,offset)]
    native="Lcom/zomato/ui/atomiclib/utils/"+("u0" if variant=="lit" else "v0")+";"
    ops=check_method(native,"Q","I",["Landroid/content/Context;","I"],25,2)
    assert [x[0] for x in ops]==[0x6e,0x71,0x0a,0x0f]
    assert ops[1][2][2:]==("I",["Landroid/content/Context;","I"])
    assert tuple(ops[2][1])==(0x000a,) and tuple(ops[3][1])==(0x000f,)
    app=check_method("Lcom/blinkit/BlinkitApplication;","f","V",[],17,20 if variant=="lit" else 16)
    assert app[0][0]==(0x08 if variant=="lit" else 0x62)
    context="Lcom/blinkit/blink/config/compose/theme/context/a;"
    resolver="Lcom/blinkit/blink/config/compose/color/resolver/a;"
    spec="Lcom/blinkit/blink/config/core/color/spec/b;"
    opacity="Lcom/blinkit/blink/config/core/opacity/spec/c;"
    mode="Lcom/blinkit/blink/config/core/appearance/BlinkAppearance;"
    check_field(context,"b",resolver,17)
    check_field(resolver,"b",mode,17)
    check_field(spec,"a","Ljava/lang/String;",17)
    check_field(spec,"b",opacity,17)
    check_field(spec,"c",opacity,17)
    check_field("Lcom/zomato/ui/atomiclib/utils/g;","a","Lcom/zomato/ui/atomiclib/AppThemeType;",9)
    color="Landroidx/compose/ui/graphics/u;"
    assert any(m[:3]==("<init>","V",["J"]) and m[3]&1 for m in defined[color][0]["methods"])
    check_field(color,"a","J",17)
    compose=check_method(context,"a",color,["Lcom/blinkit/blink/config/core/color/spec/d;"],17,9 if variant=="lit" else 3)
    assert compose[0][0]==0x6e and compose[0][2][:2]==("Ljava/lang/Object;","getClass")
    if variant=="lit":assert any(x[0]==0x62 and x[2]==(mode,"DARK",mode) for x in compose)
    else:assert any(x[0]==0x6e and x[2][:2]==(resolver,"p") for x in compose)
    assert any(x[0]==0x70 and x[2]==(color,"<init>","V",["J"]) for x in compose)
    sheet="Lcom/blinkit/consumerapp/ui/base/ViewBindingBottomSheetFragment;"
    picker="Lcom/blinkit/consumerapp/ui/screens/address/searchAddress/view/SearchAddressBottomSheet;"
    assert defined[picker][0]["super"]=="Lcom/blinkit/consumerapp/ui/base/BaseBottomSheetFragment;"
    lifecycle_name="m3" if variant=="lit" else "y3"
    lifecycle=check_method(sheet,lifecycle_name,"V",["Landroid/view/View;","Landroid/os/Bundle;"],17,3)
    assert [op[0] for op in lifecycle]==[0x6e,0x6f,0x6e,0x0e]
    assert lifecycle[0][2][:2]==("Ljava/lang/Object;","getClass")
    assert lifecycle[1][2]==("Lcom/blinkit/commons/ui/base/ui/bottomsheet/BaseBottomSheetFragment;",lifecycle_name,"V",["Landroid/view/View;","Landroid/os/Bundle;"])
    assert lifecycle[2][2][0]==sheet and lifecycle[2][2][2:]==("V",[])
    print(f"{variant}: address picker lifecycle verified.")
    print(f"{variant}: exact native color, Compose token/appearance/opacity, boxed color and early startup contracts verified.")
